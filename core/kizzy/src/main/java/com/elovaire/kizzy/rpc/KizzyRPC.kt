package com.elovaire.kizzy.rpc

import com.elovaire.kizzy.entities.Activity
import com.elovaire.kizzy.entities.Assets
import com.elovaire.kizzy.entities.DiscordUserInfo
import com.elovaire.kizzy.entities.Metadata
import com.elovaire.kizzy.entities.Presence
import com.elovaire.kizzy.entities.Timestamps
import com.elovaire.kizzy.gateway.DiscordWebSocket
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject

/**
 * High-level KizzyRPC client for broadcasting music playback as Discord Rich Presence.
 */
class KizzyRPC(
    private val token: String,
    private val httpClient: OkHttpClient,
    private val scope: CoroutineScope,
    private val applicationId: String = DEFAULT_APPLICATION_ID,
    private val onConnectionStateChanged: (Boolean) -> Unit = {},
) {
    private val gateway = DiscordWebSocket(
        token = token,
        httpClient = httpClient,
        scope = scope,
        onConnectionStateChanged = onConnectionStateChanged,
    )
    private val assetResolver = DiscordExternalAssetResolver(
        httpClient = httpClient,
        tokenProvider = { token },
    )

    suspend fun setActivity(
        name: String,
        details: String?,
        state: String?,
        type: Int = Activity.TYPE_LISTENING,
        startTimestampMs: Long? = null,
        endTimestampMs: Long? = null,
        largeImageUrl: String? = null,
        largeText: String? = null,
        smallImageUrl: String? = null,
        smallText: String? = null,
        buttons: List<Pair<String, String>> = emptyList(),
        status: String = "online",
    ) {
        val resolvedLarge = assetResolver.resolve(applicationId, largeImageUrl)
        val resolvedSmall = assetResolver.resolve(applicationId, smallImageUrl)
        val cleanButtons = buttons
            .filter { (label, url) -> label.isNotBlank() && url.isNotBlank() }
            .take(2)

        val activity = Activity(
            name = name.take(128),
            details = details?.trim()?.takeIf { it.isNotBlank() }?.take(128),
            state = state?.trim()?.takeIf { it.isNotBlank() }?.take(128),
            type = type,
            timestamps = if (startTimestampMs != null || endTimestampMs != null) {
                Timestamps(start = startTimestampMs, end = endTimestampMs)
            } else {
                null
            },
            assets = if (resolvedLarge != null || resolvedSmall != null || !largeText.isNullOrBlank() || !smallText.isNullOrBlank()) {
                Assets(
                    largeImage = resolvedLarge,
                    largeText = largeText?.trim()?.takeIf { it.isNotBlank() }?.take(128),
                    smallImage = resolvedSmall,
                    smallText = smallText?.trim()?.takeIf { it.isNotBlank() }?.take(128),
                )
            } else {
                null
            },
            buttons = cleanButtons.takeIf { it.isNotEmpty() }?.map { it.first.take(32) },
            metadata = cleanButtons.takeIf { it.isNotEmpty() }?.let { Metadata(buttonUrls = it.map { b -> b.second }) },
            applicationId = applicationId,
        )

        gateway.sendActivity(
            Presence(
                activities = listOf(activity),
                afk = false,
                since = startTimestampMs ?: System.currentTimeMillis(),
                status = status,
            ),
        )
    }

    fun clearActivity() {
        gateway.sendActivity(
            Presence(
                activities = emptyList(),
                afk = false,
                since = null,
                status = "online",
            ),
        )
    }

    fun close() {
        assetResolver.clearCache()
        gateway.close()
    }

    companion object {
        // Default Kizzy-compatible Music RPC Application ID (user-overridable in settings).
        const val DEFAULT_APPLICATION_ID = "1271273225120125040"

        suspend fun fetchUserInfo(
            httpClient: OkHttpClient,
            token: String,
        ): DiscordUserInfo? = withContext(Dispatchers.IO) {
            val cleanToken = token.trim()
            if (cleanToken.isBlank()) return@withContext null
            runCatching {
                val request = Request.Builder()
                    .url("https://discord.com/api/v9/users/@me")
                    .header("Authorization", cleanToken)
                    .get()
                    .build()
                httpClient.newCall(request).execute().use { resp ->
                    if (!resp.isSuccessful) return@use null
                    parseUserInfoJson(resp.body?.string().orEmpty())
                }
            }.getOrNull()
        }

        internal fun parseUserInfoJson(body: String): DiscordUserInfo? {
            if (body.isBlank()) return null
            return runCatching {
                val json = JSONObject(body)
                val id = json.optString("id").trim()
                val username = json.optString("username").trim()
                if (id.isBlank() || username.isBlank()) return@runCatching null
                val globalName = json.optString("global_name")
                    .takeIf { it.isNotBlank() && !it.equals("null", ignoreCase = true) }
                val avatarHash = json.optString("avatar")
                    .takeIf { it.isNotBlank() && !it.equals("null", ignoreCase = true) }
                val avatarUrl = avatarHash?.let { hash ->
                    val ext = if (hash.startsWith("a_")) "gif" else "png"
                    "https://cdn.discordapp.com/avatars/$id/$hash.$ext?size=128"
                }
                DiscordUserInfo(
                    id = id,
                    username = username,
                    globalName = globalName,
                    avatarUrl = avatarUrl,
                )
            }.getOrNull()
        }
    }
}
