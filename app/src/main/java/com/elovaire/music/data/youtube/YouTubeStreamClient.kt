package elovaire.music.droidbeauty.app.data.youtube

import android.content.Context
import com.verso.innertube.MetrolistInnerTubeClient
import com.verso.innertube.auth.SessionManager
import com.verso.innertube.auth.YouTubeAuthUtils
import com.verso.innertube.catalog.LegacyMusicCatalogDataSource
import com.verso.innertube.catalog.MetrolistMusicCatalogDataSource
import com.verso.innertube.catalog.MusicCatalogDataSource
import com.verso.innertube.legacy.MusicBrowse
import com.verso.innertube.legacy.MusicPlaylists
import com.verso.innertube.legacy.MusicSearch
import com.verso.innertube.legacy.NewPipeGateway
import com.verso.innertube.stream.AudioPreference
import com.verso.innertube.stream.AudioResolution
import com.verso.innertube.stream.AudioStreamResolver
import com.verso.innertube.transport.MusicAccountActions
import com.verso.innertube.transport.MusicApi
import com.verso.innertube.transport.YouTubeHttp
import java.io.IOException
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient

internal data class YouTubeResolvedStreamFormat(
    val format: String,
    val quality: String?,
)

internal fun isEditableYouTubePlaylistId(playlistId: String): Boolean {
    val cleanId = playlistId.removePrefix("VL").trim()
    return cleanId.isNotBlank() &&
        !cleanId.equals("LM", ignoreCase = true) &&
        !cleanId.equals("VLLM", ignoreCase = true)
}

internal fun canMutateYouTubePlaylist(isLoggedIn: Boolean, playlistId: String): Boolean =
    isLoggedIn && isEditableYouTubePlaylistId(playlistId)

/**
 * Coordinates InnerTube catalog browsing and stream URL resolution/caching for
 * YouTube streaming inside Elovaire's playback and data layers.
 */
internal class YouTubeStreamClient(
    private val context: Context,
    nowMs: () -> Long,
) {
    val qualityPreferences: YouTubeQualityPreferences = YouTubeQualityPreferences(context)
    private val resolvedFormats = ConcurrentHashMap<String, YouTubeResolvedStreamFormat>()
    private val resolvedLoudnessDb = ConcurrentHashMap<String, Float>()
    private val inFlightResolutions = ConcurrentHashMap<Pair<String, AudioPreference>, CompletableDeferred<String>>()
    private val resolvedFormatSeq = java.util.concurrent.atomic.AtomicLong(0L)
    private val _resolvedFormatUpdates = MutableStateFlow(0L)
    val resolvedFormatUpdates: StateFlow<Long> = _resolvedFormatUpdates.asStateFlow()
    private val sessionManager by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        SessionManager(context)
    }

    private val youTubeHttp by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        YouTubeHttp(context, sessionManager)
    }

    private val newPipeGateway by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        NewPipeGateway(youTubeHttp, sessionManager)
    }

    private val musicApi by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        MusicApi(youTubeHttp, sessionManager)
    }

    private val accountActions by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        MusicAccountActions(
            musicApi = musicApi,
            sessionManager = sessionManager,
            okHttpClient = youTubeHttp.okHttpClient,
            visitorDataProvider = { youTubeHttp.visitorIdentity.cachedOrNull() },
        )
    }

    private val streamResolver by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        AudioStreamResolver.create(
            http = youTubeHttp,
            newPipeGateway = newPipeGateway,
            onLoudness = { videoId, loudnessDb ->
                if (loudnessDb.isFinite()) {
                    resolvedLoudnessDb[videoId] = loudnessDb
                }
            },
        )
    }

    val streamCache: YouTubeStreamCache = YouTubeStreamCache(nowMs = nowMs)

    val okHttpClient: OkHttpClient
        get() = youTubeHttp.okHttpClient

    val catalog: MusicCatalogDataSource by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        val search = MusicSearch(musicApi, newPipeGateway)
        val playlists = MusicPlaylists(musicApi, sessionManager)
        val browse = MusicBrowse(youTubeHttp, musicApi, search, playlists, sessionManager)
        val legacy = LegacyMusicCatalogDataSource(search, browse, playlists)
        val metrolist = MetrolistInnerTubeClient(musicApi)
        MetrolistMusicCatalogDataSource(metrolistClient = metrolist, legacy = legacy)
    }

    suspend fun resolvePlaybackUrl(
        videoId: String,
        preference: AudioPreference = qualityPreferences.currentStreamingPreference(),
    ): String {
        streamCache.get(videoId, preference)?.let { return it }
        val key = videoId to preference
        while (true) {
            val existing = inFlightResolutions[key]
            if (existing != null) {
                return existing.await()
            }
            val created = CompletableDeferred<String>()
            val raced = inFlightResolutions.putIfAbsent(key, created)
            if (raced != null) {
                return raced.await()
            }
            return try {
                val resolved = resolvePlaybackUrlUncached(videoId, preference)
                created.complete(resolved)
                resolved
            } catch (error: Throwable) {
                created.completeExceptionally(error)
                throw error
            } finally {
                inFlightResolutions.remove(key, created)
            }
        }
    }

    suspend fun resolveDownloadStream(
        videoId: String,
        preference: AudioPreference = qualityPreferences.state.value.downloadQuality,
    ): AudioResolution.Resolved =
        when (val resolution = streamResolver.forRawDownload(videoId, preference)) {
            is AudioResolution.Resolved -> {
                recordResolvedFormat(videoId, resolution)
                resolution
            }
            AudioResolution.Unresolved -> {
                throw IOException("Unable to resolve YouTube download stream for $videoId")
            }
        }

    private suspend fun resolvePlaybackUrlUncached(
        videoId: String,
        preference: AudioPreference,
    ): String {
        streamCache.get(videoId, preference)?.let { return it }
        val generation = streamCache.generation()
        return when (val resolution = streamResolver.forPlayback(videoId, preference)) {
            is AudioResolution.Resolved -> {
                recordResolvedFormat(videoId, resolution)
                streamCache.put(videoId, resolution.url, preference, generation)
                resolution.url
            }
            AudioResolution.Unresolved -> {
                throw IOException("Unable to resolve YouTube audio stream for $videoId")
            }
        }
    }

    private fun recordResolvedFormat(videoId: String, resolution: AudioResolution.Resolved) {
        val formatLabel = when {
            resolution.mimeType?.contains("opus", ignoreCase = true) == true ||
                resolution.containerFormat.equals("opus", ignoreCase = true) -> "OPUS"
            resolution.mimeType?.contains("mp4", ignoreCase = true) == true ||
                resolution.containerFormat.equals("m4a", ignoreCase = true) -> "AAC"
            else -> resolution.containerFormat.uppercase()
        }
        val qualityLabel = resolution.bitrate?.takeIf { it > 0 }?.let { "${it / 1000} kbps" }
        resolvedFormats[videoId] = YouTubeResolvedStreamFormat(
            format = formatLabel,
            quality = qualityLabel,
        )
        _resolvedFormatUpdates.value = resolvedFormatSeq.incrementAndGet()
    }

    fun resolvedStreamFormat(videoId: String): YouTubeResolvedStreamFormat? = resolvedFormats[videoId]

    fun resolvedLoudnessDb(videoId: String): Float? = resolvedLoudnessDb[videoId]

    fun resolvePlaybackUrlBlocking(
        videoId: String,
        preference: AudioPreference = qualityPreferences.currentStreamingPreference(),
    ): String = runBlocking {
        resolvePlaybackUrl(videoId, preference)
    }

    fun invalidateStream(videoId: String) {
        streamCache.invalidate(videoId)
    }

    suspend fun replaceTokenAfterPlaybackFailure(failedUrl: String?) {
        streamResolver.session.replaceAfterPlaybackFailure(failedUrl)
    }

    fun replaceTokenAfterPlaybackFailureBlocking(failedUrl: String?) = runBlocking {
        replaceTokenAfterPlaybackFailure(failedUrl)
    }

    fun clearStreamCache() {
        streamCache.invalidateAll()
        resolvedFormats.clear()
    }

    fun isLoggedIn(): Boolean = sessionManager.isLoggedIn()

    fun activeAccountName(): String? = sessionManager.getUserName()

    fun activeAccountHandle(): String? = sessionManager.getUserHandle()

    fun activeAccountAvatar(): String? = sessionManager.getUserAvatar()

    fun startSession(cookies: String) {
        sessionManager.startSession(cookies)
        streamCache.invalidateAll()
    }

    fun signOut() {
        sessionManager.clearSession()
        streamCache.invalidateAll()
    }

    fun renameYouTubePlaylist(playlistId: String, newName: String): Boolean {
        if (!canMutateYouTubePlaylist(isLoggedIn(), playlistId)) return false
        return accountActions.renamePlaylist(playlistId, newName)
    }

    fun addVideoToYouTubePlaylist(playlistId: String, videoId: String): Boolean {
        if (!canMutateYouTubePlaylist(isLoggedIn(), playlistId)) return false
        return accountActions.addVideoToPlaylist(playlistId, videoId)
    }

    fun removeVideoFromYouTubePlaylist(playlistId: String, videoId: String): Boolean {
        if (!canMutateYouTubePlaylist(isLoggedIn(), playlistId)) return false
        return accountActions.removeVideoFromPlaylist(playlistId, videoId)
    }

    fun setYouTubePlaylistDescription(playlistId: String, description: String): Boolean {
        if (!canMutateYouTubePlaylist(isLoggedIn(), playlistId)) return false
        return accountActions.setPlaylistDescription(playlistId, description)
    }

    fun moveVideoInYouTubePlaylist(
        playlistId: String,
        setVideoId: String,
        successorSetVideoId: String?,
    ): Boolean {
        if (!canMutateYouTubePlaylist(isLoggedIn(), playlistId)) return false
        return accountActions.moveVideoInPlaylist(playlistId, setVideoId, successorSetVideoId)
    }

    fun setYouTubePlaylistThumbnail(playlistId: String, imageBytes: ByteArray): Boolean {
        if (!canMutateYouTubePlaylist(isLoggedIn(), playlistId)) return false
        return accountActions.setPlaylistThumbnail(playlistId, imageBytes)
    }

    fun removeYouTubePlaylistThumbnail(playlistId: String): Boolean {
        if (!canMutateYouTubePlaylist(isLoggedIn(), playlistId)) return false
        return accountActions.removePlaylistThumbnail(playlistId)
    }

    fun deleteYouTubePlaylist(playlistId: String): Boolean {
        return accountActions.deletePlaylist(playlistId)
    }

    fun createYouTubePlaylist(
        title: String,
        description: String = "",
        privacyStatus: String = "PRIVATE",
        videoIds: List<String> = emptyList(),
    ): String? {
        return accountActions.createPlaylist(title, description, privacyStatus, videoIds)
    }

    fun setVideoLikeStatus(videoId: String, liked: Boolean): Boolean {
        return accountActions.setVideoLikeStatus(videoId, liked)
    }

    fun setArtistSubscription(channelId: String, subscribed: Boolean): Boolean {
        return accountActions.setArtistSubscription(channelId, subscribed)
    }

    fun fetchAndStoreAccountProfile(): Triple<String?, String?, String?> {
        val profile = musicApi.fetchAccountProfile() ?: return Triple(
            activeAccountName(),
            activeAccountHandle(),
            activeAccountAvatar(),
        )
        sessionManager.updateAccountProfile(
            name = profile.name,
            avatarUrl = profile.avatarUrl,
            handle = profile.handle,
        )
        return Triple(
            profile.name.takeIf { it.isNotBlank() },
            profile.handle,
            profile.avatarUrl,
        )
    }

    fun reportPlaybackHistory(
        videoId: String,
        playedSeconds: Int,
        durationSeconds: Int,
    ) {
        if (!qualityPreferences.state.value.syncPlaybackHistoryToYouTube) return
        accountActions.reportPlaybackHistory(
            videoId = videoId,
            playedSeconds = playedSeconds,
            durationSeconds = durationSeconds,
        )
    }
}
