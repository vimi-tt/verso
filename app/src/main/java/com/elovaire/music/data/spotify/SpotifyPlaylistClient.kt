package elovaire.music.droidbeauty.app.data.spotify

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import android.webkit.CookieManager
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import elovaire.music.droidbeauty.app.data.settings.BackupTrackRef
import elovaire.music.droidbeauty.app.data.settings.PlaylistLinkImporter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject

internal data class SpotifyPlaylistSummary(
    val id: String,
    val name: String,
    val owner: String,
    val trackCount: Int,
    val coverUrl: String?,
)

internal enum class SpotifyImportStage {
    FetchingTracks,
    MatchingTracks,
    Saving,
}

internal data class SpotifyImportProgress(
    val playlistId: String,
    val playlistName: String,
    val stage: SpotifyImportStage,
    val current: Int = 0,
    val total: Int = 0,
    val matched: Int = 0,
)

internal data class SpotifyPlaylistsUiState(
    val isLoggedIn: Boolean = false,
    val isLoading: Boolean = false,
    val playlists: List<SpotifyPlaylistSummary> = emptyList(),
    val error: String? = null,
    val importProgress: SpotifyImportProgress? = null,
)

internal data class SpotifyPlaylistsPage(
    val items: List<SpotifyPlaylistSummary>,
    val nextUrl: String?,
)

internal data class SpotifyTracksPage(
    val tracks: List<BackupTrackRef>,
    val nextUrl: String?,
    val total: Int?,
)

/**
 * Handles Spotify web session authentication (session cookie and access token stored encrypted
 * via Android Keystore EncryptedSharedPreferences; passwords are never seen or persisted)
 * strictly for reading the user's playlists.
 */
internal class SpotifyPlaylistClient(
    context: Context,
) {
    private val appContext = context.applicationContext
    private val httpClient = OkHttpClient()

    private val encryptedPrefs: SharedPreferences? by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        // Remove any legacy unencrypted preferences if present.
        runCatching { appContext.deleteSharedPreferences(LEGACY_PLAINTEXT_PREFS_NAME) }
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
            Log.e(TAG, "EncryptedSharedPreferences unavailable for Spotify", error)
        }.getOrNull()
    }

    private val _state = MutableStateFlow(loadInitialState())
    val state: StateFlow<SpotifyPlaylistsUiState> = _state.asStateFlow()

    fun updateImportProgress(progress: SpotifyImportProgress?) {
        _state.update { it.copy(importProgress = progress) }
    }

    private fun loadInitialState(): SpotifyPlaylistsUiState {
        val prefs = encryptedPrefs ?: return SpotifyPlaylistsUiState()
        val loggedIn = !prefs.getString(KEY_SP_DC, null).isNullOrBlank()
        if (!loggedIn) return SpotifyPlaylistsUiState(isLoggedIn = false)
        val cached = deserializePlaylists(prefs.getString(KEY_CACHED_PLAYLISTS, null).orEmpty())
        return SpotifyPlaylistsUiState(
            isLoggedIn = true,
            playlists = cached,
        )
    }

    fun isLoggedIn(): Boolean = !encryptedPrefs?.getString(KEY_SP_DC, null).isNullOrBlank()

    fun saveSession(
        spDc: String,
        accessToken: String? = null,
        expiresAtMs: Long = 0L,
        clientToken: String? = null,
        playlists: List<SpotifyPlaylistSummary>? = null,
    ) {
        val prefs = encryptedPrefs ?: return
        val cleanCookie = spDc.trim()
        if (cleanCookie.isBlank()) return
        prefs.edit()
            .putString(KEY_SP_DC, cleanCookie)
            .apply {
                if (!accessToken.isNullOrBlank()) {
                    putString(KEY_ACCESS_TOKEN, accessToken.trim())
                    putLong(KEY_EXPIRES_AT_MS, expiresAtMs)
                }
                if (!clientToken.isNullOrBlank()) {
                    putString(KEY_CLIENT_TOKEN, clientToken.trim())
                }
                if (playlists != null) {
                    putString(KEY_CACHED_PLAYLISTS, serializePlaylists(playlists))
                }
            }
            .apply()
        _state.update { current ->
            current.copy(
                isLoggedIn = true,
                isLoading = false,
                playlists = playlists ?: current.playlists,
                error = null,
            )
        }
    }

    suspend fun enrichMissingTrackCounts() {
        val current = _state.value.playlists
        val missing = current.filter { it.trackCount <= 0 }
        if (missing.isEmpty()) return
        val updates = withContext(Dispatchers.IO) {
            val map = java.util.concurrent.ConcurrentHashMap<String, Pair<Int, String?>>()
            coroutineScope {
                for (chunk in missing.chunked(4)) {
                    chunk.map { item ->
                        async {
                            val embed = PlaylistLinkImporter.fetchSpotifyEmbedPlaylist(item.id)
                            if (embed != null && embed.tracks.isNotEmpty()) {
                                map[item.id] = embed.tracks.size to embed.coverArtUrl
                            }
                        }
                    }.forEach { it.await() }
                }
            }
            map
        }
        if (updates.isEmpty()) return
        val enriched = _state.value.playlists.map { item ->
            val info = updates[item.id] ?: return@map item
            item.copy(
                trackCount = info.first,
                coverUrl = item.coverUrl ?: info.second,
            )
        }
        encryptedPrefs?.edit()
            ?.putString(KEY_CACHED_PLAYLISTS, serializePlaylists(enriched))
            ?.apply()
        _state.update { it.copy(playlists = enriched) }
    }

    private fun serializePlaylists(list: List<SpotifyPlaylistSummary>): String {
        val arr = org.json.JSONArray()
        for (p in list) {
            arr.put(
                JSONObject()
                    .put("id", p.id)
                    .put("name", p.name)
                    .put("owner", p.owner)
                    .put("trackCount", p.trackCount)
                    .put("coverUrl", p.coverUrl.orEmpty()),
            )
        }
        return arr.toString()
    }

    private fun deserializePlaylists(raw: String): List<SpotifyPlaylistSummary> {
        if (raw.isBlank()) return emptyList()
        return runCatching {
            val arr = org.json.JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val id = obj.optString("id").trim()
                    val name = obj.optString("name").trim()
                    if (id.isBlank() || name.isBlank()) continue
                    add(
                        SpotifyPlaylistSummary(
                            id = id,
                            name = name,
                            owner = obj.optString("owner").trim(),
                            trackCount = obj.optInt("trackCount", 0),
                            coverUrl = obj.optString("coverUrl").takeIf { it.isNotBlank() },
                        ),
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun signOut() {
        encryptedPrefs?.edit()?.clear()?.apply()
        runCatching {
            CookieManager.getInstance().apply {
                setCookie("https://open.spotify.com", "sp_dc=; Max-Age=0; Path=/; Secure")
                setCookie("https://accounts.spotify.com", "sp_dc=; Max-Age=0; Path=/; Secure")
                flush()
            }
        }
        _state.value = SpotifyPlaylistsUiState(isLoggedIn = false)
    }

    suspend fun syncPlaylists(force: Boolean = false) {
        if (!isLoggedIn()) {
            _state.value = SpotifyPlaylistsUiState(isLoggedIn = false)
            return
        }
        val current = _state.value
        if (current.isLoading) return
        if (!force && current.playlists.isNotEmpty()) return

        _state.update { it.copy(isLoading = true, error = null) }
        val result = withContext(Dispatchers.IO) {
            runCatching {
                val token = resolveValidAccessToken()
                    ?: error("Session expired")
                fetchPlaylistsWithToken(token)
            }
        }
        result.fold(
            onSuccess = { list ->
                _state.update {
                    it.copy(
                        isLoggedIn = true,
                        isLoading = false,
                        playlists = list,
                        error = null,
                    )
                }
            },
            onFailure = { err ->
                _state.update {
                    it.copy(
                        isLoading = false,
                        error = err.message ?: "Unable to load Spotify playlists",
                    )
                }
            },
        )
    }

    suspend fun fetchPlaylistTracks(
        playlistId: String,
        playlistName: String = "",
        expectedTrackCount: Int = 0,
    ): List<BackupTrackRef> = withContext(Dispatchers.IO) {
        val reportProgress: (Int, Int?) -> Unit = { fetched, total ->
            updateImportProgress(
                SpotifyImportProgress(
                    playlistId = playlistId,
                    playlistName = playlistName,
                    stage = SpotifyImportStage.FetchingTracks,
                    current = fetched,
                    total = (total ?: expectedTrackCount).coerceAtLeast(fetched),
                ),
            )
        }
        reportProgress(0, expectedTrackCount.takeIf { it > 0 })

        // 1. When logged in, prefer paginated authenticated Web API so playlists with >100 tracks
        //    and private playlists are fetched completely (embed HTML caps at 100 tracks).
        val token = runCatching { resolveValidAccessToken() }.getOrNull()
        if (!token.isNullOrBlank()) {
            val fromApi = runCatching {
                fetchTracksWithToken(
                    playlistId = playlistId,
                    initialToken = token,
                    onPageLoaded = reportProgress,
                )
            }.getOrDefault(emptyList())
            if (fromApi.isNotEmpty()) {
                return@withContext fromApi
            }

            // 2. Fallback to Spotify's internal Pathfinder GraphQL API (works for algorithmic /
            //    Spotify-owned editorial playlists like Discover Weekly & Daily Mix that return 404 on v1).
            val fromPathfinder = runCatching {
                fetchTracksViaPathfinder(
                    playlistId = playlistId,
                    token = token,
                    onPageLoaded = reportProgress,
                )
            }.getOrDefault(emptyList())
            if (fromPathfinder.isNotEmpty()) {
                return@withContext fromPathfinder
            }
        }

        // 3. Public embed HTML fallback (works without login, capped at 100 tracks by Spotify).
        val fromEmbed = PlaylistLinkImporter.fetchSpotifyEmbedPlaylist(playlistId)?.tracks.orEmpty()
        if (fromEmbed.isNotEmpty()) {
            reportProgress(fromEmbed.size, fromEmbed.size)
        }
        fromEmbed
    }

    private fun resolveValidAccessToken(): String? {
        val prefs = encryptedPrefs ?: return null
        val now = System.currentTimeMillis()
        val cached = prefs.getString(KEY_ACCESS_TOKEN, null)
        val expiresAt = prefs.getLong(KEY_EXPIRES_AT_MS, 0L)
        if (!cached.isNullOrBlank() && expiresAt > now + 60_000L) {
            return cached
        }
        val spDc = prefs.getString(KEY_SP_DC, null)?.takeIf { it.isNotBlank() } ?: return null
        // 1. Try reading session script directly from open.spotify.com HTML.
        val htmlRequest = Request.Builder()
            .url("https://open.spotify.com/")
            .header("Cookie", "sp_dc=$spDc")
            .header("User-Agent", WEB_USER_AGENT)
            .header("Accept", "text/html,application/xhtml+xml")
            .get()
            .build()
        val htmlToken = runCatching {
            httpClient.newCall(htmlRequest).execute().use { resp ->
                if (!resp.isSuccessful) return@use null
                val html = resp.body?.string().orEmpty()
                val match = Regex("""<script[^>]*id="session"[^>]*>(.*?)</script>""", setOf(RegexOption.DOT_MATCHES_ALL))
                    .find(html)
                val sessionJson = match?.groupValues?.getOrNull(1)?.let { runCatching { JSONObject(it) }.getOrNull() }
                    ?: return@use null
                if (sessionJson.optBoolean("isAnonymous", false)) return@use null
                val token = sessionJson.optString("accessToken").takeIf { it.isNotBlank() } ?: return@use null
                val exp = sessionJson.optLong("accessTokenExpirationTimestampMs", now + 3_300_000L)
                prefs.edit()
                    .putString(KEY_ACCESS_TOKEN, token)
                    .putLong(KEY_EXPIRES_AT_MS, exp)
                    .apply()
                token
            }
        }.getOrNull()
        if (!htmlToken.isNullOrBlank()) return htmlToken

        // 2. Fallback to get_access_token endpoint.
        val request = Request.Builder()
            .url("https://open.spotify.com/get_access_token?reason=transport&productType=web_player")
            .header("Cookie", "sp_dc=$spDc")
            .header("User-Agent", WEB_USER_AGENT)
            .header("Accept", "application/json")
            .get()
            .build()
        return httpClient.newCall(request).execute().use { resp ->
            if (!resp.isSuccessful) return@use null
            val body = resp.body?.string().orEmpty()
            val json = runCatching { JSONObject(body) }.getOrNull() ?: return@use null
            if (json.optBoolean("isAnonymous", false)) return@use null
            val token = json.optString("accessToken").takeIf { it.isNotBlank() } ?: return@use null
            val exp = json.optLong("accessTokenExpirationTimestampMs", now + 3_300_000L)
            prefs.edit()
                .putString(KEY_ACCESS_TOKEN, token)
                .putLong(KEY_EXPIRES_AT_MS, exp)
                .apply()
            token
        }
    }

    private fun Request.Builder.applySpotifyWebHeaders(token: String): Request.Builder {
        val clientToken = encryptedPrefs?.getString(KEY_CLIENT_TOKEN, null)?.takeIf { it.isNotBlank() }
        header("Authorization", "Bearer $token")
        header("Accept", "application/json")
        header("User-Agent", WEB_USER_AGENT)
        header("Origin", "https://open.spotify.com")
        header("Referer", "https://open.spotify.com/")
        header("app-platform", "WebPlayer")
        if (clientToken != null) {
            header("client-token", clientToken)
        }
        return this
    }

    private fun invalidateCachedAccessToken() {
        encryptedPrefs?.edit()
            ?.remove(KEY_ACCESS_TOKEN)
            ?.remove(KEY_EXPIRES_AT_MS)
            ?.apply()
    }

    private fun executeWithRetry(
        url: String,
        tokenProvider: () -> String?,
        allowTokenRefresh: Boolean = true,
    ): Pair<Int, String> {
        var currentToken = tokenProvider() ?: return 401 to ""
        var refreshedOnce = false
        for (attempt in 0 until MAX_HTTP_ATTEMPTS) {
            val request = Request.Builder()
                .url(url)
                .applySpotifyWebHeaders(currentToken)
                .get()
                .build()
            httpClient.newCall(request).execute().use { resp ->
                when (resp.code) {
                    in 200..299 -> return resp.code to resp.body?.string().orEmpty()
                    429 -> {
                        val retrySec = resp.header("Retry-After")?.toLongOrNull()
                            ?.coerceIn(1L, MAX_RETRY_AFTER_SEC)
                            ?: (attempt + 1L)
                        Thread.sleep(retrySec * 1000L)
                    }
                    401 -> {
                        if (allowTokenRefresh && !refreshedOnce) {
                            refreshedOnce = true
                            invalidateCachedAccessToken()
                            currentToken = resolveValidAccessToken() ?: return 401 to ""
                        } else {
                            return 401 to ""
                        }
                    }
                    in 500..599 -> {
                        Thread.sleep((attempt + 1L) * 600L)
                    }
                    else -> return resp.code to resp.body?.string().orEmpty()
                }
            }
        }
        return 429 to ""
    }

    private fun fetchPlaylistsWithToken(initialToken: String): List<SpotifyPlaylistSummary> {
        val collected = ArrayList<SpotifyPlaylistSummary>()
        val seenIds = HashSet<String>()
        var nextUrl: String? = "https://api.spotify.com/v1/me/playlists?limit=50"
        var pageCount = 0
        var activeToken = initialToken

        while (!nextUrl.isNullOrBlank() && pageCount < MAX_PLAYLIST_PAGES) {
            val (code, body) = executeWithRetry(
                url = nextUrl,
                tokenProvider = { activeToken },
            )
            if (code !in 200..299) {
                if (collected.isNotEmpty()) break
                error("HTTP $code")
            }
            val page = parsePlaylistsPageJson(body)
            for (item in page.items) {
                if (seenIds.add(item.id)) {
                    collected.add(item)
                }
            }
            nextUrl = page.nextUrl
            pageCount += 1
            activeToken = encryptedPrefs?.getString(KEY_ACCESS_TOKEN, activeToken) ?: activeToken
        }
        return collected
    }

    private fun fetchTracksWithToken(
        playlistId: String,
        initialToken: String,
        onPageLoaded: ((fetched: Int, total: Int?) -> Unit)? = null,
    ): List<BackupTrackRef> {
        val collected = ArrayList<BackupTrackRef>()
        var nextUrl: String? =
            "https://api.spotify.com/v1/playlists/$playlistId/tracks?limit=100&additional_types=track"
        var pageCount = 0
        var activeToken = initialToken
        var reportedTotal: Int? = null

        while (!nextUrl.isNullOrBlank() && pageCount < MAX_TRACK_PAGES) {
            val (code, body) = executeWithRetry(
                url = nextUrl,
                tokenProvider = { activeToken },
            )
            if (code !in 200..299) {
                break
            }
            val page = parseTracksPageJson(body)
            if (page.total != null && page.total > 0) {
                reportedTotal = page.total
            }
            collected.addAll(page.tracks)
            onPageLoaded?.invoke(collected.size, reportedTotal)
            nextUrl = page.nextUrl
            pageCount += 1
            activeToken = encryptedPrefs?.getString(KEY_ACCESS_TOKEN, activeToken) ?: activeToken
        }
        return collected
    }

    private fun fetchTracksViaPathfinder(
        playlistId: String,
        token: String,
        onPageLoaded: ((fetched: Int, total: Int?) -> Unit)? = null,
    ): List<BackupTrackRef> {
        val collected = ArrayList<BackupTrackRef>()
        var offset = 0
        var totalCount: Int? = null
        var pageCount = 0

        while (pageCount < MAX_TRACK_PAGES) {
            val variables = JSONObject()
                .put("uri", "spotify:playlist:$playlistId")
                .put("offset", offset)
                .put("limit", PATHFINDER_PAGE_SIZE)
                .put("enableWatchFeedEntrypoint", false)
            val extensions = JSONObject().put(
                "persistedQuery",
                JSONObject()
                    .put("version", 1)
                    .put("sha256Hash", PATHFINDER_PLAYLIST_CONTENTS_HASH),
            )
            val encodedVars = java.net.URLEncoder.encode(variables.toString(), "UTF-8")
            val encodedExt = java.net.URLEncoder.encode(extensions.toString(), "UTF-8")
            val url = "https://api-partner.spotify.com/pathfinder/v1/query" +
                "?operationName=fetchPlaylistContents&variables=$encodedVars&extensions=$encodedExt"

            val (code, body) = executeWithRetry(
                url = url,
                tokenProvider = { token },
            )
            if (code !in 200..299) break
            val page = parsePathfinderTracksPageJson(body)
            if (page.total != null && page.total > 0) {
                totalCount = page.total
            }
            if (page.tracks.isEmpty()) break
            collected.addAll(page.tracks)
            onPageLoaded?.invoke(collected.size, totalCount)
            offset += PATHFINDER_PAGE_SIZE
            pageCount += 1
            if (totalCount != null && offset >= totalCount) break
        }
        return collected
    }

    companion object {
        private const val TAG = "SpotifyPlaylistClient"
        private const val LEGACY_PLAINTEXT_PREFS_NAME = "verso_spotify_session"
        private const val ENCRYPTED_PREFS_NAME = "spotify_session_encrypted"
        private const val KEY_SP_DC = "sp_dc"
        private const val KEY_ACCESS_TOKEN = "access_token"
        private const val KEY_CLIENT_TOKEN = "client_token"
        private const val KEY_EXPIRES_AT_MS = "expires_at_ms"
        private const val KEY_CACHED_PLAYLISTS = "cached_playlists"
        private const val MAX_HTTP_ATTEMPTS = 4
        private const val MAX_RETRY_AFTER_SEC = 10L
        private const val MAX_PLAYLIST_PAGES = 40 // up to 2,000 playlists
        private const val MAX_TRACK_PAGES = 100 // up to 10,000 tracks
        private const val PATHFINDER_PAGE_SIZE = 100
        private const val PATHFINDER_PLAYLIST_CONTENTS_HASH =
            "346811f856fb0b7e4f6589f2e4d82e0b6200b7683e9f440f9705779540a57f9a"
        private const val WEB_USER_AGENT =
            "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Mobile Safari/537.36"

        internal fun parsePlaylistsPageJson(body: String): SpotifyPlaylistsPage {
            val json = runCatching { JSONObject(body) }.getOrNull()
                ?: return SpotifyPlaylistsPage(emptyList(), null)
            val items = json.optJSONArray("items")
                ?: return SpotifyPlaylistsPage(emptyList(), null)
            val list = buildList {
                for (i in 0 until items.length()) {
                    val obj = items.optJSONObject(i) ?: continue
                    val id = obj.optString("id").trim()
                    val name = obj.optString("name").trim()
                    if (id.isBlank() || name.isBlank()) continue
                    val owner = obj.optJSONObject("owner")?.optString("display_name").orEmpty().trim()
                    val total = obj.optJSONObject("tracks")?.optInt("total", 0) ?: 0
                    val coverUrl = obj.optJSONArray("images")
                        ?.optJSONObject(0)
                        ?.optString("url")
                        ?.takeIf { it.isNotBlank() }
                    add(
                        SpotifyPlaylistSummary(
                            id = id,
                            name = name,
                            owner = owner,
                            trackCount = total,
                            coverUrl = coverUrl,
                        ),
                    )
                }
            }
            val nextUrl = json.optString("next")
                .takeIf { it.isNotBlank() && !it.equals("null", ignoreCase = true) }
            return SpotifyPlaylistsPage(items = list, nextUrl = nextUrl)
        }

        internal fun parseTracksPageJson(body: String): SpotifyTracksPage {
            val json = runCatching { JSONObject(body) }.getOrNull()
                ?: return SpotifyTracksPage(emptyList(), null, null)
            val items = json.optJSONArray("items")
                ?: return SpotifyTracksPage(emptyList(), null, null)
            val total = json.optInt("total", -1).takeIf { it >= 0 }
            val tracks = buildList {
                for (i in 0 until items.length()) {
                    val entry = items.optJSONObject(i) ?: continue
                    val track = entry.optJSONObject("track") ?: continue
                    val title = track.optString("name").trim()
                    if (title.isBlank()) continue
                    val artistsArr = track.optJSONArray("artists")
                    val artist = buildString {
                        if (artistsArr != null) {
                            for (a in 0 until artistsArr.length()) {
                                val aName = artistsArr.optJSONObject(a)?.optString("name").orEmpty().trim()
                                if (aName.isNotBlank()) {
                                    if (isNotEmpty()) append(", ")
                                    append(aName)
                                }
                            }
                        }
                    }
                    val album = track.optJSONObject("album")?.optString("name").orEmpty().trim()
                    add(
                        BackupTrackRef(
                            title = title,
                            artist = artist,
                            album = album,
                        ),
                    )
                }
            }
            val nextUrl = json.optString("next")
                .takeIf { it.isNotBlank() && !it.equals("null", ignoreCase = true) }
            return SpotifyTracksPage(tracks = tracks, nextUrl = nextUrl, total = total)
        }

        internal fun parsePathfinderTracksPageJson(body: String): SpotifyTracksPage {
            val root = runCatching { JSONObject(body) }.getOrNull()
                ?: return SpotifyTracksPage(emptyList(), null, null)
            val content = root.optJSONObject("data")
                ?.optJSONObject("playlistV2")
                ?.optJSONObject("content")
                ?: return SpotifyTracksPage(emptyList(), null, null)
            val total = content.optInt("totalCount", -1).takeIf { it >= 0 }
            val items = content.optJSONArray("items")
                ?: return SpotifyTracksPage(emptyList(), null, total)
            val tracks = buildList {
                for (i in 0 until items.length()) {
                    val itemV2 = items.optJSONObject(i)?.optJSONObject("itemV2") ?: continue
                    val data = itemV2.optJSONObject("data") ?: continue
                    val title = data.optString("name").trim()
                    if (title.isBlank()) continue
                    val artistsItems = data.optJSONObject("artists")?.optJSONArray("items")
                    val artist = buildString {
                        if (artistsItems != null) {
                            for (a in 0 until artistsItems.length()) {
                                val aName = artistsItems.optJSONObject(a)
                                    ?.optJSONObject("profile")
                                    ?.optString("name")
                                    .orEmpty()
                                    .trim()
                                if (aName.isNotBlank()) {
                                    if (isNotEmpty()) append(", ")
                                    append(aName)
                                }
                            }
                        }
                    }
                    val album = data.optJSONObject("albumOfTrack")?.optString("name").orEmpty().trim()
                    add(
                        BackupTrackRef(
                            title = title,
                            artist = artist,
                            album = album,
                        ),
                    )
                }
            }
            return SpotifyTracksPage(tracks = tracks, nextUrl = null, total = total)
        }
    }
}
