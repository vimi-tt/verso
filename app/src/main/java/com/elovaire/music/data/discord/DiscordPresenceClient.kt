package elovaire.music.droidbeauty.app.data.discord

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.elovaire.kizzy.entities.Activity
import com.elovaire.kizzy.rpc.KizzyRPC
import elovaire.music.droidbeauty.app.data.youtube.YouTubeUri
import elovaire.music.droidbeauty.app.domain.model.Song
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient

internal data class DiscordRpcAccountState(
    val isLoggedIn: Boolean = false,
    val isSigningIn: Boolean = false,
    val isConnected: Boolean = false,
    val username: String = "",
    val displayName: String = "",
    val avatarUrl: String? = null,
    val rpcEnabled: Boolean = true,
    val showTimestamps: Boolean = true,
    val showButtons: Boolean = true,
    val showWhenPaused: Boolean = false,
    val customApplicationId: String = "",
    val errorMessage: String? = null,
)

/**
 * Manages Discord Rich Presence via `:core:kizzy` (KizzyRPC architecture).
 * User token is persisted exclusively in Android Keystore `EncryptedSharedPreferences`.
 */
internal class DiscordPresenceClient(
    context: Context,
    private val okHttpClient: OkHttpClient,
    private val scope: CoroutineScope,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val nowMs: () -> Long = System::currentTimeMillis,
) {
    private val appContext = context.applicationContext

    private val encryptedPrefs: SharedPreferences? by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        runCatching {
            val masterKey = MasterKey.Builder(appContext)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build()
            EncryptedSharedPreferences.create(
                appContext,
                ENCRYPTED_PREFS_NAME,
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
            )
        }.onFailure { error ->
            Log.e(TAG, "EncryptedSharedPreferences unavailable for Discord RPC", error)
        }.getOrNull()
    }

    private val _state = MutableStateFlow(loadInitialState())
    val state: StateFlow<DiscordRpcAccountState> = _state.asStateFlow()

    @Volatile
    private var rpcClient: KizzyRPC? = null
    private var updateJob: Job? = null
    private var lastSnapshot: PlaybackRpcSnapshot? = null
    private var lastDispatchedKey: String? = null

    private data class PlaybackRpcSnapshot(
        val song: Song?,
        val isPlaying: Boolean,
        val positionMs: Long,
        val durationMs: Long,
    )

    private fun loadInitialState(): DiscordRpcAccountState {
        val prefs = encryptedPrefs ?: return DiscordRpcAccountState()
        val token = prefs.getString(KEY_TOKEN, null)?.trim().orEmpty()
        if (token.isBlank()) return DiscordRpcAccountState()
        return DiscordRpcAccountState(
            isLoggedIn = true,
            username = prefs.getString(KEY_USERNAME, "").orEmpty(),
            displayName = prefs.getString(KEY_DISPLAY_NAME, "").orEmpty(),
            avatarUrl = prefs.getString(KEY_AVATAR_URL, null)?.takeIf { it.isNotBlank() },
            rpcEnabled = prefs.getBoolean(KEY_RPC_ENABLED, true),
            showTimestamps = prefs.getBoolean(KEY_SHOW_TIMESTAMPS, true),
            showButtons = prefs.getBoolean(KEY_SHOW_BUTTONS, true),
            showWhenPaused = prefs.getBoolean(KEY_SHOW_WHEN_PAUSED, false),
            customApplicationId = prefs.getString(KEY_CUSTOM_APP_ID, "").orEmpty(),
        )
    }

    fun clearError() {
        _state.update { it.copy(errorMessage = null) }
    }

    fun signInWithToken(rawToken: String) {
        val cleanToken = rawToken.trim().removeSurrounding("\"")
        if (cleanToken.isBlank()) {
            _state.update { it.copy(errorMessage = "Invalid token") }
            return
        }
        if (_state.value.isSigningIn) return
        _state.update { it.copy(isSigningIn = true, errorMessage = null) }
        scope.launch(ioDispatcher) {
            val userInfo = KizzyRPC.fetchUserInfo(okHttpClient, cleanToken)
            if (userInfo == null) {
                _state.update {
                    it.copy(
                        isSigningIn = false,
                        errorMessage = "Authentication failed",
                    )
                }
                return@launch
            }
            encryptedPrefs?.edit()
                ?.putString(KEY_TOKEN, cleanToken)
                ?.putString(KEY_USERNAME, userInfo.username)
                ?.putString(KEY_DISPLAY_NAME, userInfo.globalName.orEmpty())
                ?.putString(KEY_AVATAR_URL, userInfo.avatarUrl.orEmpty())
                ?.putBoolean(KEY_RPC_ENABLED, true)
                ?.apply()
            _state.update { current ->
                current.copy(
                    isLoggedIn = true,
                    isSigningIn = false,
                    username = userInfo.username,
                    displayName = userInfo.globalName.orEmpty(),
                    avatarUrl = userInfo.avatarUrl,
                    rpcEnabled = true,
                    errorMessage = null,
                )
            }
            rebuildClientAndSync()
        }
    }

    fun setRpcEnabled(enabled: Boolean) {
        encryptedPrefs?.edit()?.putBoolean(KEY_RPC_ENABLED, enabled)?.apply()
        _state.update { it.copy(rpcEnabled = enabled) }
        if (!enabled) {
            rpcClient?.clearActivity()
            rpcClient?.close()
            rpcClient = null
            lastDispatchedKey = null
            _state.update { it.copy(isConnected = false) }
        } else {
            rebuildClientAndSync()
        }
    }

    fun setShowTimestamps(enabled: Boolean) {
        encryptedPrefs?.edit()?.putBoolean(KEY_SHOW_TIMESTAMPS, enabled)?.apply()
        _state.update { it.copy(showTimestamps = enabled) }
        lastDispatchedKey = null
        scheduleSync(immediate = true)
    }

    fun setShowButtons(enabled: Boolean) {
        encryptedPrefs?.edit()?.putBoolean(KEY_SHOW_BUTTONS, enabled)?.apply()
        _state.update { it.copy(showButtons = enabled) }
        lastDispatchedKey = null
        scheduleSync(immediate = true)
    }

    fun setShowWhenPaused(enabled: Boolean) {
        encryptedPrefs?.edit()?.putBoolean(KEY_SHOW_WHEN_PAUSED, enabled)?.apply()
        _state.update { it.copy(showWhenPaused = enabled) }
        lastDispatchedKey = null
        scheduleSync(immediate = true)
    }

    fun setCustomApplicationId(appId: String) {
        val clean = appId.trim().filter(Char::isDigit)
        encryptedPrefs?.edit()?.putString(KEY_CUSTOM_APP_ID, clean)?.apply()
        _state.update { it.copy(customApplicationId = clean) }
        rebuildClientAndSync()
    }

    fun signOut() {
        updateJob?.cancel()
        rpcClient?.clearActivity()
        rpcClient?.close()
        rpcClient = null
        lastDispatchedKey = null
        encryptedPrefs?.edit()?.clear()?.apply()
        _state.value = DiscordRpcAccountState()
    }

    fun updatePlayback(
        song: Song?,
        isPlaying: Boolean,
        positionMs: Long,
        durationMs: Long,
    ) {
        val previous = lastSnapshot
        val next = PlaybackRpcSnapshot(
            song = song,
            isPlaying = isPlaying,
            positionMs = positionMs.coerceAtLeast(0L),
            durationMs = durationMs.coerceAtLeast(0L),
        )
        lastSnapshot = next

        val currentState = _state.value
        if (!currentState.isLoggedIn || !currentState.rpcEnabled) return

        val songChanged = previous?.song?.id != next.song?.id
        val playStateChanged = previous?.isPlaying != next.isPlaying
        // Only trigger on seek if position jumped by > 4 seconds from expected progression
        val significantSeek = previous != null &&
            !songChanged &&
            !playStateChanged &&
            kotlin.math.abs(next.positionMs - previous.positionMs) > SEEK_THRESHOLD_MS

        if (songChanged || playStateChanged || significantSeek || lastDispatchedKey == null) {
            scheduleSync(immediate = songChanged || playStateChanged)
        }
    }

    fun release() {
        updateJob?.cancel()
        rpcClient?.clearActivity()
        rpcClient?.close()
        rpcClient = null
    }

    private fun rebuildClientAndSync() {
        rpcClient?.close()
        rpcClient = null
        lastDispatchedKey = null
        val currentState = _state.value
        if (!currentState.isLoggedIn || !currentState.rpcEnabled) return
        val token = encryptedPrefs?.getString(KEY_TOKEN, null)?.trim().orEmpty()
        if (token.isBlank()) return
        val appId = currentState.customApplicationId.ifBlank { KizzyRPC.DEFAULT_APPLICATION_ID }
        rpcClient = KizzyRPC(
            token = token,
            httpClient = okHttpClient,
            scope = scope,
            applicationId = appId,
            onConnectionStateChanged = { connected ->
                _state.update { it.copy(isConnected = connected) }
            },
        )
        scheduleSync(immediate = true)
    }

    private fun scheduleSync(immediate: Boolean) {
        updateJob?.cancel()
        updateJob = scope.launch(ioDispatcher) {
            if (!immediate) {
                delay(DEBOUNCE_MS)
            }
            val currentState = _state.value
            if (!currentState.isLoggedIn || !currentState.rpcEnabled) return@launch
            val client = rpcClient ?: run {
                val token = encryptedPrefs?.getString(KEY_TOKEN, null)?.trim().orEmpty()
                if (token.isBlank()) return@launch
                val appId = currentState.customApplicationId.ifBlank { KizzyRPC.DEFAULT_APPLICATION_ID }
                KizzyRPC(
                    token = token,
                    httpClient = okHttpClient,
                    scope = scope,
                    applicationId = appId,
                    onConnectionStateChanged = { connected ->
                        _state.update { it.copy(isConnected = connected) }
                    },
                ).also { rpcClient = it }
            }

            val snapshot = lastSnapshot
            val song = snapshot?.song
            if (song == null || (!snapshot.isPlaying && !currentState.showWhenPaused)) {
                if (lastDispatchedKey != CLEARED_KEY) {
                    client.clearActivity()
                    lastDispatchedKey = CLEARED_KEY
                }
                return@launch
            }

            val effectiveDurationMs = snapshot.durationMs.takeIf { it > 0L } ?: song.durationMs.coerceAtLeast(0L)
            val now = nowMs()
            val startTs = if (currentState.showTimestamps && snapshot.isPlaying) {
                (now - snapshot.positionMs).coerceAtLeast(0L)
            } else {
                null
            }
            val endTs = if (startTs != null && effectiveDurationMs > 0L) {
                startTs + effectiveDurationMs
            } else {
                null
            }

            val videoId = YouTubeUri.videoId(song.uri)
            val buttons = if (currentState.showButtons && !videoId.isNullOrBlank()) {
                listOf("Listen on YouTube Music" to "https://music.youtube.com/watch?v=$videoId")
            } else {
                emptyList()
            }

            val artworkUrl = song.artUri?.toString()
                ?.takeIf { it.startsWith("http://") || it.startsWith("https://") }
            val dispatchKey = "${song.id}|${snapshot.isPlaying}|${startTs?.div(2000L)}|${currentState.showTimestamps}|${currentState.showButtons}"
            if (dispatchKey == lastDispatchedKey) return@launch

            val artistName = song.artist.trim().ifBlank { "Verso" }
            val stateBase = song.album.trim().ifBlank { artistName }
            val stateText = if (snapshot.isPlaying) {
                stateBase
            } else {
                "$stateBase (Paused)"
            }
            client.setActivity(
                name = artistName,
                details = song.title,
                state = stateText,
                type = Activity.TYPE_LISTENING,
                startTimestampMs = startTs,
                endTimestampMs = endTs,
                largeImageUrl = artworkUrl,
                largeText = song.album.takeIf { it.isNotBlank() } ?: song.title,
                smallText = "Verso",
                buttons = buttons,
            )
            lastDispatchedKey = dispatchKey
        }
    }

    companion object {
        private const val TAG = "DiscordPresenceClient"
        private const val ENCRYPTED_PREFS_NAME = "discord_rpc_encrypted"
        private const val KEY_TOKEN = "discord_token"
        private const val KEY_USERNAME = "discord_username"
        private const val KEY_DISPLAY_NAME = "discord_display_name"
        private const val KEY_AVATAR_URL = "discord_avatar_url"
        private const val KEY_RPC_ENABLED = "discord_rpc_enabled"
        private const val KEY_SHOW_TIMESTAMPS = "discord_show_timestamps"
        private const val KEY_SHOW_BUTTONS = "discord_show_buttons"
        private const val KEY_SHOW_WHEN_PAUSED = "discord_show_when_paused"
        private const val KEY_CUSTOM_APP_ID = "discord_custom_app_id"
        private const val DEBOUNCE_MS = 600L
        private const val SEEK_THRESHOLD_MS = 4_000L
        private const val CLEARED_KEY = "__cleared__"
    }
}
