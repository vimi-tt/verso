package com.vimi.k7.innertube.transport

import com.vimi.k7.innertube.auth.SessionManager
import com.vimi.k7.innertube.auth.YouTubeAuthUtils
import com.vimi.k7.innertube.stream.PlayerClients
import com.vimi.k7.innertube.util.KLog
import java.util.concurrent.ConcurrentHashMap
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject

/**
 * Authenticated InnerTube account mutations (playlists, likes, subscriptions) and
 * playback history / watchtime reporting.
 */
class MusicAccountActions(
    private val musicApi: MusicApi,
    private val sessionManager: SessionManager,
    private val okHttpClient: OkHttpClient,
    private val visitorDataProvider: () -> String?,
) {
    private data class PlaybackTrackingUrls(
        val playbackUrl: String,
        val watchtimeUrl: String,
    )

    private val authenticatedTrackingCache = ConcurrentHashMap<String, PlaybackTrackingUrls>()
    @Volatile
    private var cachedSignatureTimestamp: Int? = null
    @Volatile
    private var cachedSignatureTimestampAtMs: Long = 0L

    fun renamePlaylist(playlistId: String, newName: String): Boolean {
        val cleanName = newName.trim()
        if (cleanName.isBlank()) return false
        val action = JSONObject()
            .put("action", "ACTION_SET_PLAYLIST_NAME")
            .put("playlistName", cleanName)
        return editPlaylist(playlistId, JSONArray().put(action))
    }

    fun addVideoToPlaylist(playlistId: String, videoId: String): Boolean {
        if (videoId.isBlank()) return false
        val action = JSONObject()
            .put("action", "ACTION_ADD_VIDEO")
            .put("addedVideoId", videoId)
        return editPlaylist(playlistId, JSONArray().put(action))
    }

    fun removeVideoFromPlaylist(playlistId: String, videoId: String): Boolean {
        if (videoId.isBlank()) return false
        val action = JSONObject()
            .put("action", "ACTION_REMOVE_VIDEO_BY_VIDEO_ID")
            .put("removedVideoId", videoId)
        return editPlaylist(playlistId, JSONArray().put(action))
    }

    fun setPlaylistDescription(playlistId: String, description: String): Boolean {
        val action = JSONObject()
            .put("action", "ACTION_SET_PLAYLIST_DESCRIPTION")
            .put("playlistDescription", description.trim())
        return editPlaylist(playlistId, JSONArray().put(action))
    }

    fun moveVideoInPlaylist(
        playlistId: String,
        setVideoId: String,
        successorSetVideoId: String?,
    ): Boolean {
        if (setVideoId.isBlank()) return false
        val action = JSONObject()
            .put("action", "ACTION_MOVE_VIDEO_BEFORE")
            .put("setVideoId", setVideoId)
            .apply {
                if (!successorSetVideoId.isNullOrBlank()) {
                    put("movedSetVideoIdSuccessor", successorSetVideoId)
                }
            }
        return editPlaylist(playlistId, JSONArray().put(action))
    }

    fun setPlaylistThumbnail(playlistId: String, imageBytes: ByteArray): Boolean {
        if (imageBytes.isEmpty() || !sessionManager.isLoggedIn()) return false
        val blobId = musicApi.uploadMusicPlaylistThumbnail(imageBytes) ?: return false
        val imageKey = JSONObject()
            .put("type", "PLAYLIST_IMAGE_TYPE_CUSTOM_THUMBNAIL")
            .put("name", "studio_square_thumbnail")
        val addedCustomThumbnail = JSONObject()
            .put("imageKey", imageKey)
            .put("playlistScottyEncryptedBlobId", blobId)
        val action = JSONObject()
            .put("action", "ACTION_SET_CUSTOM_THUMBNAIL")
            .put("addedCustomThumbnail", addedCustomThumbnail)
        return editPlaylist(playlistId, JSONArray().put(action))
    }

    fun removePlaylistThumbnail(playlistId: String): Boolean {
        if (!sessionManager.isLoggedIn()) return false
        val deletedCustomThumbnail = JSONObject()
            .put("type", "PLAYLIST_IMAGE_TYPE_CUSTOM_THUMBNAIL")
            .put("name", "studio_square_thumbnail")
        val action = JSONObject()
            .put("action", "ACTION_REMOVE_CUSTOM_THUMBNAIL")
            .put("deletedCustomThumbnail", deletedCustomThumbnail)
        return editPlaylist(playlistId, JSONArray().put(action))
    }

    fun deletePlaylist(playlistId: String): Boolean {
        val cleanId = playlistId.removePrefix("VL").trim()
        if (cleanId.isBlank() || !sessionManager.isLoggedIn()) return false
        val body = JSONObject()
            .put("context", webRemixClientContext())
            .put("playlistId", cleanId)
        return musicApi.postMusicApi("playlist/delete", body) != null
    }

    fun createPlaylist(
        title: String,
        description: String = "",
        privacyStatus: String = "PRIVATE",
        videoIds: List<String> = emptyList(),
    ): String? {
        val cleanTitle = title.trim()
        if (cleanTitle.isBlank() || !sessionManager.isLoggedIn()) return null
        val initialBatch = videoIds.take(50)
        val body = JSONObject()
            .put("context", webRemixClientContext())
            .put("title", cleanTitle)
            .put("privacyStatus", privacyStatus)
            .apply {
                if (description.isNotBlank()) put("description", description.trim())
                if (initialBatch.isNotEmpty()) put("videoIds", JSONArray(initialBatch))
            }
        val raw = musicApi.postMusicApi("playlist/create", body) ?: return null
        val createdId = runCatching {
            JSONObject(raw).optString("playlistId").takeIf { it.isNotBlank() }
        }.getOrNull() ?: return null
        val remaining = videoIds.drop(50)
        if (remaining.isNotEmpty()) {
            val actions = JSONArray().apply {
                remaining.forEach { vid ->
                    put(
                        JSONObject()
                            .put("action", "ACTION_ADD_VIDEO")
                            .put("addedVideoId", vid),
                    )
                }
            }
            editPlaylist(createdId, actions)
        }
        return createdId
    }

    fun editPlaylist(playlistId: String, actions: JSONArray): Boolean {
        val cleanId = playlistId.removePrefix("VL").trim()
        if (cleanId.isBlank() || !sessionManager.isLoggedIn()) return false
        val body = JSONObject()
            .put("context", musicApi.musicContext())
            .put("playlistId", cleanId)
            .put("actions", actions)
        val response = musicApi.postMusicApi("browse/edit_playlist", body) ?: return false
        val status = runCatching { JSONObject(response).optString("status") }.getOrDefault("")
        return status.isBlank() || status.equals("STATUS_SUCCEEDED", ignoreCase = true)
    }

    fun setVideoLikeStatus(videoId: String, liked: Boolean): Boolean {
        if (videoId.isBlank() || !sessionManager.isLoggedIn()) return false
        val body = JSONObject()
            .put("context", webRemixClientContext())
            .put("target", JSONObject().put("videoId", videoId))
        val endpoint = if (liked) "like/like" else "like/removelike"
        return musicApi.postMusicApi(endpoint, body) != null
    }

    fun setArtistSubscription(channelId: String, subscribed: Boolean): Boolean {
        val cleanId = channelId.trim()
        if (cleanId.isBlank() || !sessionManager.isLoggedIn()) return false
        val body = JSONObject()
            .put("context", webRemixClientContext())
            .put("channelIds", JSONArray().put(cleanId))
        val endpoint = if (subscribed) "subscription/subscribe" else "subscription/unsubscribe"
        return musicApi.postMusicApi(endpoint, body) != null
    }

    fun reportPlaybackHistory(
        videoId: String,
        playedSeconds: Int,
        durationSeconds: Int,
    ) {
        val cookies = sessionManager.getCookies()?.takeIf { it.isNotBlank() } ?: return
        val authHeader = YouTubeAuthUtils.getAuthorizationHeader(cookies, "https://music.youtube.com")
        val visitorData = visitorDataProvider()
        runCatching {
            val tracking = fetchAuthenticatedTrackingUrls(
                videoId = videoId,
                cookies = cookies,
                authHeader = authHeader,
                visitorData = visitorData,
            ) ?: run {
                KLog.w(HISTORY_TAG, "No authenticated playbackTracking URLs for $videoId")
                return
            }

            val cpn = buildString(16) {
                val chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789-_"
                repeat(16) { append(chars.random()) }
            }
            val playbackBaseUrl = tracking.playbackUrl.replace("https://s.youtube.com/", "https://music.youtube.com/")
            val watchtimeBaseUrl = tracking.watchtimeUrl.replace("https://s.youtube.com/", "https://music.youtube.com/")
            val len = durationSeconds.coerceAtLeast(playedSeconds).coerceAtLeast(1)

            fun Request.Builder.applyYouTubeMusicAuth(): Request.Builder = this
                .header("User-Agent", BROWSER_USER_AGENT)
                .header("Cookie", cookies)
                .header("Origin", "https://music.youtube.com")
                .header("Referer", "https://music.youtube.com/")
                .header("X-Youtube-Client-Name", "67")
                .header("X-Youtube-Client-Version", WEB_REMIX_VERSION)
                .apply {
                    if (!visitorData.isNullOrBlank()) {
                        header("X-Goog-Visitor-Id", visitorData)
                    }
                    if (authHeader != null) {
                        header("Authorization", authHeader)
                        header("X-Goog-AuthUser", "0")
                    }
                }

            if (playbackBaseUrl.isNotBlank()) {
                val sep = if ('?' in playbackBaseUrl) '&' else '?'
                val ping = Request.Builder()
                    .url("${playbackBaseUrl}${sep}ver=2&c=WEB_REMIX&cver=$WEB_REMIX_VERSION&cpn=$cpn&el=detailpage&cmt=0&len=$len&state=playing&volume=100&muted=0")
                    .applyYouTubeMusicAuth()
                    .get()
                    .build()
                okHttpClient.newCall(ping).execute().use { resp ->
                    if (resp.isSuccessful) {
                        KLog.i(HISTORY_TAG, "Playback ping HTTP ${resp.code} for $videoId")
                    } else {
                        KLog.w(HISTORY_TAG, "Playback ping HTTP ${resp.code} for $videoId")
                    }
                }
            }
            if (watchtimeBaseUrl.isNotBlank()) {
                val sep = if ('?' in watchtimeBaseUrl) '&' else '?'
                val watch = Request.Builder()
                    .url(
                        "${watchtimeBaseUrl}${sep}ver=2&c=WEB_REMIX&cver=$WEB_REMIX_VERSION&cpn=$cpn&el=detailpage&cmt=$playedSeconds&st=0&et=$playedSeconds&rt=$playedSeconds&len=$len&state=playing&volume=100&muted=0&final=1",
                    )
                    .applyYouTubeMusicAuth()
                    .get()
                    .build()
                okHttpClient.newCall(watch).execute().use { resp ->
                    if (resp.isSuccessful) {
                        KLog.i(HISTORY_TAG, "Watchtime ping HTTP ${resp.code} for $videoId (${playedSeconds}s)")
                    } else {
                        KLog.w(HISTORY_TAG, "Watchtime ping HTTP ${resp.code} for $videoId")
                    }
                }
            }
        }.onFailure { err ->
            KLog.w(HISTORY_TAG, "Failed to report playback history for $videoId: ${err.message}")
        }
    }

    private fun webRemixClientContext(): JSONObject = JSONObject().put(
        "client",
        JSONObject()
            .put("clientName", "WEB_REMIX")
            .put("clientVersion", WEB_REMIX_VERSION),
    )

    private fun extractPlaybackTracking(root: JSONObject): PlaybackTrackingUrls? {
        val pt = root.optJSONObject("playbackTracking") ?: return null
        val playbackUrl = pt.optJSONObject("videostatsPlaybackUrl")?.optString("baseUrl").orEmpty()
        val watchtimeUrl = pt.optJSONObject("videostatsWatchtimeUrl")?.optString("baseUrl").orEmpty()
        if (playbackUrl.isBlank() && watchtimeUrl.isBlank()) return null
        return PlaybackTrackingUrls(playbackUrl = playbackUrl, watchtimeUrl = watchtimeUrl)
    }

    private fun resolveSignatureTimestamp(): Int {
        val now = System.currentTimeMillis()
        cachedSignatureTimestamp?.takeIf { now - cachedSignatureTimestampAtMs < SIGNATURE_TIMESTAMP_TTL_MS }?.let { return it }
        val resolved = runCatching {
            val homeReq = Request.Builder()
                .url("https://music.youtube.com/")
                .header("User-Agent", BROWSER_USER_AGENT)
                .get()
                .build()
            val html = okHttpClient.newCall(homeReq).execute().use { resp ->
                if (!resp.isSuccessful) return@use ""
                resp.body?.string().orEmpty()
            }
            val playerJsPath = Regex("""(/s/player/[^"']+/base\.js)""").find(html)?.groupValues?.get(1)
                ?: return@runCatching null
            val jsReq = Request.Builder()
                .url("https://music.youtube.com$playerJsPath")
                .header("User-Agent", BROWSER_USER_AGENT)
                .get()
                .build()
            val js = okHttpClient.newCall(jsReq).execute().use { resp ->
                if (!resp.isSuccessful) return@use ""
                resp.body?.string().orEmpty()
            }
            Regex("""signatureTimestamp:(\d+)""").find(js)?.groupValues?.get(1)?.toIntOrNull()
        }.getOrNull()
        val finalSts = resolved ?: DEFAULT_SIGNATURE_TIMESTAMP
        if (resolved != null) {
            cachedSignatureTimestamp = resolved
            cachedSignatureTimestampAtMs = now
        }
        return finalSts
    }

    private fun fetchAuthenticatedTrackingUrls(
        videoId: String,
        cookies: String,
        authHeader: String?,
        visitorData: String?,
    ): PlaybackTrackingUrls? {
        authenticatedTrackingCache[videoId]?.let { return it }
        val jsonMediaType = "application/json".toMediaType()
        val hl = java.util.Locale.getDefault().language.takeIf { it.isNotBlank() } ?: "pt"
        val gl = java.util.Locale.getDefault().country.takeIf { it.isNotBlank() && it.length == 2 } ?: "BR"
        val sts = resolveSignatureTimestamp()

        val webPayload = JSONObject().apply {
            put("videoId", videoId)
            put(
                "context",
                JSONObject().put(
                    "client",
                    JSONObject().apply {
                        put("clientName", "WEB_REMIX")
                        put("clientVersion", WEB_REMIX_VERSION)
                        put("hl", hl)
                        put("gl", gl)
                        if (!visitorData.isNullOrBlank()) put("visitorData", visitorData)
                    },
                ),
            )
            put(
                "playbackContext",
                JSONObject().put(
                    "contentPlaybackContext",
                    JSONObject()
                        .put("signatureTimestamp", sts)
                        .put("html5Preference", "HTML5_PREF_WANTS"),
                ),
            )
            put("contentCheckOk", true)
            put("racyCheckOk", true)
        }.toString()
        val webReq = Request.Builder()
            .url("https://music.youtube.com/youtubei/v1/player?prettyPrint=false")
            .header("User-Agent", BROWSER_USER_AGENT)
            .header("Cookie", cookies)
            .header("Origin", "https://music.youtube.com")
            .header("Referer", "https://music.youtube.com/")
            .header("X-Youtube-Client-Name", "67")
            .header("X-Youtube-Client-Version", WEB_REMIX_VERSION)
            .apply {
                if (!visitorData.isNullOrBlank()) header("X-Goog-Visitor-Id", visitorData)
                if (authHeader != null) {
                    header("Authorization", authHeader)
                    header("X-Goog-AuthUser", "0")
                }
            }
            .post(webPayload.toRequestBody(jsonMediaType))
            .build()
        val webTracking = runCatching {
            okHttpClient.newCall(webReq).execute().use { resp ->
                if (!resp.isSuccessful) {
                    KLog.w(HISTORY_TAG, "WEB_REMIX player HTTP ${resp.code} for $videoId")
                    return@use null
                }
                val body = resp.body?.string().orEmpty()
                if (body.isBlank()) return@use null
                val json = JSONObject(body)
                extractPlaybackTracking(json).also {
                    if (it == null) {
                        val status = json.optJSONObject("playabilityStatus")?.optString("status")
                        KLog.w(HISTORY_TAG, "WEB_REMIX player had no playbackTracking (status=$status) for $videoId")
                    }
                }
            }
        }.getOrNull()
        if (webTracking != null) {
            KLog.i(HISTORY_TAG, "Resolved playbackTracking via WEB_REMIX for $videoId")
            authenticatedTrackingCache[videoId] = webTracking
            return webTracking
        }

        val iosClient = PlayerClients.IOS
        val iosPayload = JSONObject().apply {
            put("videoId", videoId)
            put(
                "context",
                JSONObject().put(
                    "client",
                    JSONObject().apply {
                        put("clientName", iosClient.name)
                        put("clientVersion", iosClient.version)
                        put("hl", hl)
                        put("gl", gl)
                        if (!visitorData.isNullOrBlank()) put("visitorData", visitorData)
                        iosClient.fields.forEach { (k, v) -> put(k, v) }
                    },
                ),
            )
            put("contentCheckOk", true)
            put("racyCheckOk", true)
        }.toString()
        val iosReq = Request.Builder()
            .url("https://music.youtube.com/youtubei/v1/player?prettyPrint=false")
            .header("User-Agent", iosClient.userAgent)
            .header("X-Youtube-Client-Name", iosClient.id.toString())
            .header("X-Youtube-Client-Version", iosClient.version)
            .apply {
                if (!visitorData.isNullOrBlank()) header("X-Goog-Visitor-Id", visitorData)
            }
            .post(iosPayload.toRequestBody(jsonMediaType))
            .build()
        val iosTracking = runCatching {
            okHttpClient.newCall(iosReq).execute().use { resp ->
                if (!resp.isSuccessful) {
                    KLog.w(HISTORY_TAG, "IOS player HTTP ${resp.code} for $videoId")
                    return@use null
                }
                val body = resp.body?.string().orEmpty()
                if (body.isBlank()) return@use null
                extractPlaybackTracking(JSONObject(body))
            }
        }.getOrNull()
        if (iosTracking != null) {
            KLog.i(HISTORY_TAG, "Resolved playbackTracking via IOS fallback for $videoId")
            authenticatedTrackingCache[videoId] = iosTracking
        }
        return iosTracking
    }

    private companion object {
        const val HISTORY_TAG = "YouTubeHistory"
        const val DEFAULT_SIGNATURE_TIMESTAMP = 20774
        const val SIGNATURE_TIMESTAMP_TTL_MS = 24L * 60L * 60L * 1000L
    }
}
