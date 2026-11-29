package com.elovaire.kizzy.rpc

import android.util.Log
import java.util.Collections
import java.util.LinkedHashMap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject

/**
 * Resolves external image URLs (e.g., YouTube Music / album artwork) to Discord's `mp:external/...`
 * proxy format using Discord's `external-assets` endpoint, matching Kizzy's image resolution pipeline.
 */
class DiscordExternalAssetResolver(
    private val httpClient: OkHttpClient,
    private val tokenProvider: () -> String,
) {
    private val cache = Collections.synchronizedMap(
        object : LinkedHashMap<String, String>(MAX_CACHE_SIZE, 0.75f, true) {
            override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, String>?): Boolean {
                return size > MAX_CACHE_SIZE
            }
        },
    )

    suspend fun resolve(applicationId: String, imageUrl: String?): String? {
        val cleanUrl = imageUrl?.trim()?.takeIf { it.isNotBlank() } ?: return null
        if (cleanUrl.startsWith("mp:")) return cleanUrl
        if (!cleanUrl.startsWith("http://") && !cleanUrl.startsWith("https://")) return null

        val cacheKey = "$applicationId|$cleanUrl"
        cache[cacheKey]?.let { return it }

        val token = tokenProvider().trim()
        if (token.isBlank()) return null

        return withContext(Dispatchers.IO) {
            runCatching {
                val payload = JSONObject()
                    .put("urls", JSONArray().put(cleanUrl))
                    .toString()
                val request = Request.Builder()
                    .url("https://discord.com/api/v9/applications/$applicationId/external-assets")
                    .header("Authorization", token)
                    .header("Content-Type", "application/json")
                    .post(payload.toRequestBody(JSON_MEDIA_TYPE))
                    .build()
                httpClient.newCall(request).execute().use { resp ->
                    if (!resp.isSuccessful) return@use null
                    val body = resp.body?.string().orEmpty()
                    parseExternalAssetPath(body)?.also { resolved ->
                        cache[cacheKey] = resolved
                    }
                }
            }.onFailure { err ->
                Log.w(TAG, "Failed to resolve Discord external asset", err)
            }.getOrNull()
        }
    }

    fun clearCache() {
        cache.clear()
    }

    companion object {
        private const val TAG = "KizzyExternalAsset"
        private const val MAX_CACHE_SIZE = 128
        private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()

        internal fun parseExternalAssetPath(responseBody: String): String? {
            if (responseBody.isBlank()) return null
            return runCatching {
                val arr = JSONArray(responseBody)
                val first = arr.optJSONObject(0) ?: return@runCatching null
                val path = first.optString("external_asset_path").trim()
                if (path.isBlank()) {
                    null
                } else if (path.startsWith("mp:")) {
                    path
                } else {
                    "mp:$path"
                }
            }.getOrNull()
        }
    }
}
