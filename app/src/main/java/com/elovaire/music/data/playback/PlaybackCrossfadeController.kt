package elovaire.music.droidbeauty.app.data.playback

import android.content.Context
import android.os.Handler
import android.os.SystemClock
import android.util.Log
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DataSource
import androidx.media3.exoplayer.ExoPlayer
import elovaire.music.droidbeauty.app.BuildConfig
import elovaire.music.droidbeauty.app.core.AndroidAppClock
import elovaire.music.droidbeauty.app.core.AppClock
import elovaire.music.droidbeauty.app.data.playback.crossmix.CrossmixAnalysisRepository
import elovaire.music.droidbeauty.app.data.playback.crossmix.CrossmixDirector
import elovaire.music.droidbeauty.app.data.playback.crossmix.CrossmixLength
import elovaire.music.droidbeauty.app.data.playback.crossmix.CrossmixSettings
import elovaire.music.droidbeauty.app.data.playback.crossmix.CrossmixTempoMatch
import elovaire.music.droidbeauty.app.data.playback.crossmix.CrossmixTransitionAudioProcessor
import elovaire.music.droidbeauty.app.domain.model.AppLanguage
import elovaire.music.droidbeauty.app.domain.model.Song
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

internal enum class CrossfadeState {
    Idle,
    Analyzing,
    WaitingForPrewarm,
    PreparingNext,
    Ready,
    Fading,
    PromotingNext,
    Cancelled,
    Failed,
    Released,
}

internal object CrossfadeSilencePolicy {
    const val BASE_LEVEL_DB = -48f
    const val MIN_LEVEL_DB = -60f
    const val MAX_LEVEL_DB = -30f
    const val LEVEL_STEP_DB = 2f

    fun sanitizeLevelDb(levelDb: Float): Float =
        if (levelDb.isFinite()) levelDb.coerceIn(MIN_LEVEL_DB, MAX_LEVEL_DB) else BASE_LEVEL_DB
}

internal fun equalPowerCrossfadeEnvelope(progress: Float): Pair<Float, Float> {
    val angle = progress.coerceIn(0f, 1f) * (PI.toFloat() / 2f)
    return cos(angle).coerceIn(0f, 1f) to sin(angle).coerceIn(0f, 1f)
}

internal fun crossfadeEnvelope(
    progress: Float,
    curve: CrossfadeCurve = CrossfadeCurve.EqualPower,
): Pair<Float, Float> {
    val t = progress.coerceIn(0f, 1f)
    return when (curve) {
        CrossfadeCurve.EqualPower -> equalPowerCrossfadeEnvelope(t)
        CrossfadeCurve.SmoothSCurve -> {
            val s = 0.5f * (1f - cos(t * PI.toFloat()))
            val angle = s * (PI.toFloat() / 2f)
            cos(angle).coerceIn(0f, 1f) to sin(angle).coerceIn(0f, 1f)
        }
        CrossfadeCurve.Linear -> (1f - t) to t
        CrossfadeCurve.DjExponential -> {
            val outGain = (1f - t * t).coerceIn(0f, 1f)
            val inGain = kotlin.math.sqrt(t).coerceIn(0f, 1f)
            outGain to inGain
        }
    }
}

internal fun shouldSkipCrossfadeForAlbumTransition(
    outgoing: Song,
    incoming: Song,
    preserveAlbumGapless: Boolean,
): Boolean {
    if (!preserveAlbumGapless) return false
    val sameAlbumId = outgoing.albumId > 0L && outgoing.albumId == incoming.albumId
    val sameAlbumName = outgoing.album.isNotBlank() &&
        outgoing.album.equals(incoming.album, ignoreCase = true) &&
        outgoing.artist.equals(incoming.artist, ignoreCase = true)
    if (!sameAlbumId && !sameAlbumName) return false
    if (outgoing.trackNumber <= 0 || incoming.trackNumber <= 0) return false
    val sameDisc = outgoing.discNumber == incoming.discNumber
    return sameDisc && incoming.trackNumber == outgoing.trackNumber + 1
}

internal object CrossfadeDurationPolicy {
    const val MIN_DURATION_MS = 1_000L
    const val DEFAULT_DURATION_MS = 3_000L
    const val MAX_DURATION_MS = 12_000L
    const val SETTINGS_MIN_DURATION_MS = 1_000L
    const val SETTINGS_MAX_DURATION_MS = 12_000L
    const val SETTINGS_STEP_MS = 500L

    fun sanitize(durationMs: Long): Long = durationMs.coerceIn(MIN_DURATION_MS, MAX_DURATION_MS)

    fun sanitizeSettingsDuration(durationMs: Long): Long {
        val bounded = durationMs.coerceIn(SETTINGS_MIN_DURATION_MS, SETTINGS_MAX_DURATION_MS)
        return ((bounded - SETTINGS_MIN_DURATION_MS + SETTINGS_STEP_MS / 2L) / SETTINGS_STEP_MS * SETTINGS_STEP_MS + SETTINGS_MIN_DURATION_MS)
            .coerceIn(SETTINGS_MIN_DURATION_MS, SETTINGS_MAX_DURATION_MS)
    }
}

/**
 * Mochy Music-inspired dual-player crossfade & Crossmix controller.
 *
 * - When [smartAutoMix] is enabled, [CrossmixDirector] analyses tracks and runs beat-matched
 *   DSP transitions via [CrossmixTransitionAudioProcessor] and [CrossmixClockSink].
 * - For standard crossfade (or whenever Crossmix declines/isn't ready in time), runs Mochy's
 *   immediate-swap + `heardMs`-tracked equal-power/curved volume ramp so tracks always overlap
 *   smoothly with zero silence gaps.
 */
@UnstableApi
internal class PlaybackCrossfadeController(
    context: Context,
    private val handler: Handler,
    private val scope: CoroutineScope,
    dataSourceFactory: DataSource.Factory,
    private val createPlayer: () -> ExoPlayer,
    private val processorFor: (Player) -> CrossmixTransitionAudioProcessor?,
    private val releasePlayer: (ExoPlayer) -> Unit,
    private val onPromote: (outgoing: ExoPlayer, incoming: ExoPlayer) -> Unit,
    private val onFadeCompleted: () -> Unit,
    private val currentPlayerProvider: () -> ExoPlayer,
    private val targetGainProvider: () -> Float,
    private val crossfadeBlockerProvider: () -> String? = { null },
    private val lyricsProvider: suspend (MediaItem) -> String? = { null },
    private val clock: AppClock = AndroidAppClock,
    private val language: () -> AppLanguage = { AppLanguage.English },
) {
    var state: CrossfadeState = CrossfadeState.Idle
        private set

    internal val hasSecondaryPlayer: Boolean
        get() = fadingPlayer != null || crossmixDirector.isArmingOrRunning

    private val analysisRepository = CrossmixAnalysisRepository(context) { dataSourceFactory }
    private var learnedStartLatencyMs: Double? = null

    private var outgoingCandidate: ExoPlayer? = null
    private var fadingPlayer: ExoPlayer? = null
    private var activeIncomingPlayer: ExoPlayer? = null
    private var queue: List<Song> = emptyList()
    private var nextQueueIndex = -1
    private var outgoingSong: Song? = null
    private var incomingSong: Song? = null
    private var outgoingGain = 1f
    private var incomingGain = 1f
    private var configuredFadeDurationMs = CrossfadeDurationPolicy.DEFAULT_DURATION_MS
    private var configuredSilenceLevelDb = CrossfadeSilencePolicy.BASE_LEVEL_DB
    private var configuredCurve: CrossfadeCurve = CrossfadeCurve.EqualPower
    private var configuredSmartAutoMix: Boolean = true
    private var fadeJob: Job? = null
    private var transitionToken = 0L
    private var monitorActive = false

    private val crossmixHost = object : CrossmixDirector.Host {
        override val currentPlayer: ExoPlayer
            get() = currentPlayerProvider()

        override fun processorFor(player: Player): CrossmixTransitionAudioProcessor? =
            this@PlaybackCrossfadeController.processorFor(player)

        override fun createIncoming(index: Int, positionMs: Long, parameters: PlaybackParameters): ExoPlayer {
            val primary = currentPlayer
            val incoming = createPlayer()
            runCatching {
                incoming.setTrackSelectionParameters(
                    incoming.trackSelectionParameters.buildUpon()
                        .setAudioOffloadPreferences(PlaybackOffloadPolicy.Disabled.toAudioOffloadPreferences())
                        .build(),
                )
            }
            val lang = language()
            val items = queue.map { it.toPlaybackMediaItem(lang) }
            if (items.isNotEmpty() && index in items.indices) {
                incoming.setMediaItems(items, index, positionMs.coerceAtLeast(0L))
            } else {
                val playerItems = (0 until primary.mediaItemCount).map { primary.getMediaItemAt(it) }
                incoming.setMediaItems(playerItems, index, positionMs.coerceAtLeast(0L))
            }
            incoming.repeatMode = primary.repeatMode
            incoming.shuffleModeEnabled = primary.shuffleModeEnabled
            incoming.playbackParameters = parameters
            incoming.volume = incomingGain
            incoming.playWhenReady = false
            return incoming
        }

        override fun promote(incoming: ExoPlayer, outgoing: ExoPlayer) {
            fadingPlayer = outgoing
            activeIncomingPlayer = incoming
            state = CrossfadeState.Fading
            outgoing.pauseAtEndOfMediaItems = true
            onPromote(outgoing, incoming)
        }

        override fun release(outgoing: ExoPlayer) {
            if (fadingPlayer === outgoing) {
                fadingPlayer = null
            }
            runCatching {
                outgoing.volume = 0f
                outgoing.pause()
                outgoing.playWhenReady = false
                releasePlayer(outgoing)
            }
            if (state == CrossfadeState.Fading && !crossmixDirector.isTransitioning) {
                state = CrossfadeState.Idle
            }
            onFadeCompleted()
        }

        override fun discard(incoming: ExoPlayer) {
            runCatching {
                incoming.stop()
                releasePlayer(incoming)
            }
        }

        override fun crossmixBlocker(hasCustomTransition: Boolean): String? {
            if (!configuredSmartAutoMix) return "Smart AutoMix disabled"
            if (fadeJob?.isActive == true || fadingPlayer != null) return "Plain crossfade is running"
            return crossfadeBlockerProvider()
        }

        override fun nextIndex(): Int = currentPlayer.nextMediaItemIndex

        override suspend fun lyrics(item: MediaItem): String? = lyricsProvider(item)

        override fun baseParameters(): PlaybackParameters = currentPlayer.playbackParameters

        override fun onMixingChanged(mixing: Boolean) {
            if (!mixing && fadeJob == null && fadingPlayer == null) {
                state = CrossfadeState.Idle
            }
        }

        override fun onStatus(status: String) {
            logDebug("crossmix_status: $status")
        }

        override fun albumOf(index: Int): String? = queue.getOrNull(index)?.album?.takeIf { it.isNotBlank() }

        override fun settings(): CrossmixSettings {
            val length = when {
                configuredFadeDurationMs <= 3_500L -> CrossmixLength.SHORT
                configuredFadeDurationMs <= 7_500L -> CrossmixLength.MEDIUM
                else -> CrossmixLength.LONG
            }
            return CrossmixSettings(
                length = length,
                tempoMatch = CrossmixTempoMatch.FULL,
                stunts = true,
                alwaysMix = true,
                stretches = true,
            )
        }

        override fun learnedStartLatencyMs(): Double? = learnedStartLatencyMs

        override fun onStartLatencyLearned(ms: Double) {
            learnedStartLatencyMs = ms
        }
    }

    private val crossmixDirector: CrossmixDirector = CrossmixDirector(scope, crossmixHost, analysisRepository)

    private val monitorRunnable = object : Runnable {
        override fun run() {
            if (!monitorActive || state == CrossfadeState.Released) return
            if (fadeJob?.isActive == true || crossmixDirector.isTransitioning) return
            val primary = outgoingCandidate ?: return
            if (primary !== currentPlayerProvider()) return
            if (!primary.isPlaying || primary.repeatMode == Player.REPEAT_MODE_ONE) {
                handler.postDelayed(this, MONITOR_INTERVAL_MS)
                return
            }
            val durationMs = primary.duration
            val targetIdx = nextQueueIndex
            if (durationMs > configuredFadeDurationMs && targetIdx in queue.indices) {
                val remainingMs = durationMs - primary.currentPosition
                if (remainingMs in 1L..configuredFadeDurationMs) {
                    if (crossmixDirector.isArmingOrRunning) {
                        // Crossmix already has an armed player ready; let it execute if close,
                        // otherwise fall back cleanly to plain crossfade.
                        if (remainingMs <= min(configuredFadeDurationMs, 1_500L) && !crossmixDirector.isTransitioning) {
                            crossmixDirector.onItemChanged()
                            startPlainCrossfade(
                                primary = primary,
                                targetIndex = targetIdx,
                                durationMs = remainingMs.coerceAtLeast(300L),
                                curve = configuredCurve,
                            )
                            return
                        }
                    } else {
                        startPlainCrossfade(
                            primary = primary,
                            targetIndex = targetIdx,
                            durationMs = configuredFadeDurationMs,
                            curve = configuredCurve,
                        )
                        return
                    }
                }
            }
            handler.postDelayed(this, MONITOR_INTERVAL_MS)
        }
    }

    fun prepare(
        primary: ExoPlayer,
        queue: List<Song>,
        nextQueueIndex: Int,
        outgoingSong: Song,
        incomingSong: Song,
        outgoingGain: Float,
        incomingGain: Float,
        fadeDurationMs: Long = CrossfadeDurationPolicy.DEFAULT_DURATION_MS,
        silenceLevelDb: Float = CrossfadeSilencePolicy.BASE_LEVEL_DB,
        curve: CrossfadeCurve = CrossfadeCurve.EqualPower,
        smartAutoMix: Boolean = true,
    ) {
        if (state == CrossfadeState.Released) return
        if (fadeJob?.isActive == true || crossmixDirector.isTransitioning) return
        if (queue.isEmpty() || nextQueueIndex !in queue.indices) return
        if (primary.pauseAtEndOfMediaItems) return

        configuredFadeDurationMs = CrossfadeDurationPolicy.sanitize(fadeDurationMs)
        configuredSilenceLevelDb = CrossfadeSilencePolicy.sanitizeLevelDb(silenceLevelDb)
        configuredCurve = curve
        configuredSmartAutoMix = smartAutoMix

        val sameTarget = outgoingCandidate === primary &&
            this.nextQueueIndex == nextQueueIndex &&
            this.outgoingSong?.id == outgoingSong.id &&
            this.incomingSong?.id == incomingSong.id &&
            state != CrossfadeState.Idle

        outgoingCandidate = primary
        this.queue = queue.toList()
        this.nextQueueIndex = nextQueueIndex
        this.outgoingSong = outgoingSong
        this.incomingSong = incomingSong
        this.outgoingGain = outgoingGain.coerceIn(0f, 1f)
        this.incomingGain = incomingGain.coerceIn(0f, 1f)

        if (!sameTarget) {
            state = CrossfadeState.WaitingForPrewarm
            if (configuredSmartAutoMix) {
                crossmixDirector.schedule()
            }
        }
        startMonitor()
    }

    fun manualSkipFade(
        primary: ExoPlayer,
        queue: List<Song>,
        targetQueueIndex: Int,
        outgoingSong: Song,
        incomingSong: Song,
        outgoingGain: Float,
        incomingGain: Float,
        fadeDurationMs: Long = CrossfadeDurationPolicy.DEFAULT_DURATION_MS,
        curve: CrossfadeCurve = configuredCurve,
    ): Boolean {
        if (state == CrossfadeState.Released || targetQueueIndex !in queue.indices) return false
        if (fadeJob?.isActive == true || crossmixDirector.isTransitioning) return false
        this.queue = queue.toList()
        this.nextQueueIndex = targetQueueIndex
        this.outgoingSong = outgoingSong
        this.incomingSong = incomingSong
        this.outgoingGain = outgoingGain.coerceIn(0f, 1f)
        this.incomingGain = incomingGain.coerceIn(0f, 1f)
        this.configuredCurve = curve
        crossmixDirector.onItemChanged()
        startPlainCrossfade(
            primary = primary,
            targetIndex = targetQueueIndex,
            durationMs = CrossfadeDurationPolicy.sanitize(fadeDurationMs),
            curve = curve,
        )
        return true
    }

    private fun startPlainCrossfade(
        primary: ExoPlayer,
        targetIndex: Int,
        durationMs: Long,
        curve: CrossfadeCurve,
    ) {
        if (fadeJob?.isActive == true || state == CrossfadeState.Released) return
        stopMonitor()
        val token = ++transitionToken
        val nextPlayer = try {
            createPlayer()
        } catch (err: RuntimeException) {
            logDebug("createPlayer failed: ${err.message}")
            state = CrossfadeState.Idle
            return
        }

        val lang = language()
        val items = queue.map { it.toPlaybackMediaItem(lang) }
        try {
            if (items.isNotEmpty() && targetIndex in items.indices) {
                nextPlayer.setMediaItems(items, targetIndex, 0L)
            } else {
                val currentItems = (0 until primary.mediaItemCount).map { primary.getMediaItemAt(it) }
                nextPlayer.setMediaItems(currentItems, targetIndex, 0L)
            }
        } catch (err: RuntimeException) {
            releasePlayer(nextPlayer)
            state = CrossfadeState.Idle
            return
        }

        nextPlayer.playbackParameters = primary.playbackParameters
        nextPlayer.volume = 0f
        nextPlayer.repeatMode = primary.repeatMode
        nextPlayer.shuffleModeEnabled = primary.shuffleModeEnabled
        nextPlayer.prepare()
        nextPlayer.playWhenReady = true

        // Mochy immediate swap: promote nextPlayer immediately, lock outgoing at end of track
        fadingPlayer = primary
        activeIncomingPlayer = nextPlayer
        state = CrossfadeState.Fading
        primary.pauseAtEndOfMediaItems = true
        onPromote(primary, nextPlayer)

        val startVolume = runCatching { primary.volume }.getOrDefault(outgoingGain).coerceIn(0f, 1f)
        fadeJob = scope.launch {
            try {
                // Hold outgoing steady until incoming actually starts producing audio (no silence gap)
                val started = withTimeoutOrNull(CROSSFADE_START_WAIT_MS) {
                    while (currentCoroutineContext().isActive && !nextPlayer.isPlaying) {
                        delay(FRAME_INTERVAL_MS)
                    }
                    true
                }
                if (started != true || token != transitionToken) return@launch

                var heardMs = 0L
                var lastClock = SystemClock.elapsedRealtime()
                var lastPosition = nextPlayer.currentPosition.coerceAtLeast(0L)
                while (currentCoroutineContext().isActive && token == transitionToken && heardMs < durationMs) {
                    delay(FRAME_INTERVAL_MS)
                    val now = SystemClock.elapsedRealtime()
                    val pos = nextPlayer.currentPosition.coerceAtLeast(0L)
                    val wallMs = (now - lastClock).coerceAtLeast(0L)
                    val movedMs = pos - lastPosition
                    val speed = nextPlayer.playbackParameters.speed.takeIf { it > 0f } ?: 1f
                    heardMs += when {
                        movedMs in 0..(wallMs * 4 + 250) -> (movedMs / speed).toLong()
                        nextPlayer.isPlaying -> wallMs
                        else -> 0L
                    }
                    lastClock = now
                    lastPosition = pos

                    val progress = (heardMs.toFloat() / durationMs.coerceAtLeast(1L)).coerceIn(0f, 1f)
                    val (outEnv, inEnv) = crossfadeEnvelope(progress, curve)
                    val targetIn = targetGainProvider().coerceIn(0f, 1f)
                    runCatching {
                        nextPlayer.volume = (targetIn * inEnv).coerceIn(0f, 1f)
                        primary.volume = (startVolume * outEnv).coerceIn(0f, 1f)
                    }
                }
            } finally {
                runCatching {
                    primary.volume = 0f
                    primary.pause()
                    primary.playWhenReady = false
                    if (fadingPlayer === primary) {
                        fadingPlayer = null
                    }
                    releasePlayer(primary)
                }
                if (activeIncomingPlayer === nextPlayer) {
                    runCatching { nextPlayer.volume = targetGainProvider().coerceIn(0f, 1f) }
                    activeIncomingPlayer = null
                }
                if (fadeJob != null) {
                    fadeJob = null
                }
                if (state != CrossfadeState.Released) {
                    state = CrossfadeState.Idle
                    onFadeCompleted()
                }
            }
        }
    }

    fun syncPauseResume(isPlaying: Boolean) {
        val fading = fadingPlayer ?: return
        if (state != CrossfadeState.Fading) return
        if (isPlaying) {
            val finished = fading.playbackState == Player.STATE_ENDED ||
                (fading.duration > 0L && fading.currentPosition >= fading.duration - 250L)
            if (!finished && !fading.playWhenReady) {
                fading.play()
            }
        } else {
            fading.pause()
        }
    }

    fun onUserSeek() {
        crossmixDirector.onUserSeek()
        if (fadeJob?.isActive == true) {
            cancelActiveFade()
        }
    }

    fun updateSettings(
        primary: ExoPlayer,
        fadeDurationMs: Long,
        silenceLevelDb: Float,
    ) {
        if (state == CrossfadeState.Released) return
        configuredFadeDurationMs = CrossfadeDurationPolicy.sanitize(fadeDurationMs)
        configuredSilenceLevelDb = CrossfadeSilencePolicy.sanitizeLevelDb(silenceLevelDb)
        if (configuredSmartAutoMix) {
            crossmixDirector.onSettingsChanged()
        }
    }

    fun updateAdvancedConfig(curve: CrossfadeCurve, smartAutoMix: Boolean) {
        configuredCurve = curve
        val changed = configuredSmartAutoMix != smartAutoMix
        configuredSmartAutoMix = smartAutoMix
        if (changed) {
            crossmixDirector.onSettingsChanged()
        }
    }

    fun refresh(primary: ExoPlayer, outgoingGain: Float) {
        if (primary === outgoingCandidate || primary === fadingPlayer) {
            this.outgoingGain = outgoingGain.coerceIn(0f, 1f)
        }
    }

    fun cancel() {
        if (state == CrossfadeState.Released) return
        transitionToken += 1L
        stopMonitor()
        crossmixDirector.onItemChanged()
        cancelActiveFade()
        outgoingCandidate = null
        queue = emptyList()
        nextQueueIndex = -1
        outgoingSong = null
        incomingSong = null
        state = CrossfadeState.Idle
    }

    private fun cancelActiveFade() {
        fadeJob?.cancel()
        fadeJob = null
        fadingPlayer?.let { fading ->
            fadingPlayer = null
            runCatching {
                fading.volume = 0f
                fading.pause()
                fading.playWhenReady = false
                releasePlayer(fading)
            }
        }
        activeIncomingPlayer?.let { incoming ->
            activeIncomingPlayer = null
            runCatching { incoming.volume = targetGainProvider().coerceIn(0f, 1f) }
        }
    }

    fun release() {
        if (state == CrossfadeState.Released) return
        cancel()
        crossmixDirector.release()
        state = CrossfadeState.Released
    }

    fun handleOutgoingAutoTransition(outgoingPlayer: ExoPlayer, reason: Int): Boolean {
        return outgoingPlayer === fadingPlayer &&
            reason == Player.MEDIA_ITEM_TRANSITION_REASON_AUTO &&
            state == CrossfadeState.Fading
    }

    fun onOutgoingQueueAppended(updatedQueue: List<Song>) {
        if (state == CrossfadeState.Idle || state == CrossfadeState.Released) return
        queue = updatedQueue.toList()
    }

    private fun startMonitor() {
        if (monitorActive) return
        monitorActive = true
        handler.removeCallbacks(monitorRunnable)
        handler.post(monitorRunnable)
    }

    private fun stopMonitor() {
        monitorActive = false
        handler.removeCallbacks(monitorRunnable)
    }

    private fun logDebug(message: String) {
        if (BuildConfig.DEBUG) Log.d(TAG, message)
    }

    private companion object {
        const val MONITOR_INTERVAL_MS = 150L
        const val FRAME_INTERVAL_MS = 16L
        const val CROSSFADE_START_WAIT_MS = 15_000L
        const val TAG = "MochyCrossfade"
    }
}
