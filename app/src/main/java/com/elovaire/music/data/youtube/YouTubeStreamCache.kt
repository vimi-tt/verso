package elovaire.music.droidbeauty.app.data.youtube

import com.verso.innertube.stream.AudioPreference
import java.util.concurrent.atomic.AtomicLong
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull

/**
 * In-memory LRU cache with TTL and generation-based invalidation for resolved
 * YouTube stream URLs (`googlevideo.com` URLs expire after a few hours).
 */
internal class YouTubeStreamCache(
    private val maxSize: Int = DEFAULT_MAX_SIZE,
    private val ttlMs: Long = DEFAULT_TTL_MS,
    private val nowMs: () -> Long,
) {
    private class Entry(val url: String, val expiresAtMs: Long)

    private val lock = Any()
    private val generationCounter = AtomicLong(0L)

    private val entries = object : LinkedHashMap<String, Entry>(64, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, Entry>?): Boolean =
            size > maxSize
    }

    fun get(
        videoId: String,
        preference: AudioPreference = AudioPreference.HIGHEST,
    ): String? = synchronized(lock) {
        val key = cacheKey(videoId, preference)
        val entry = entries[key] ?: return null
        if (entry.expiresAtMs <= nowMs()) {
            entries.remove(key)
            return null
        }
        entry.url
    }

    fun put(
        videoId: String,
        url: String,
        preference: AudioPreference = AudioPreference.HIGHEST,
        generation: Long? = null,
    ) {
        if (videoId.isBlank() || url.isBlank()) return
        val now = nowMs()
        val expiresAtMs = resolveExpiresAtMs(url, now)
        synchronized(lock) {
            if (generation != null && generation != generationCounter.get()) {
                return
            }
            entries[cacheKey(videoId, preference)] = Entry(url, expiresAtMs)
        }
    }

    fun put(videoId: String, url: String, generation: Long?) {
        put(videoId, url, AudioPreference.HIGHEST, generation)
    }

    private fun resolveExpiresAtMs(url: String, nowMs: Long): Long {
        val expireSeconds = url.toHttpUrlOrNull()
            ?.queryParameter("expire")
            ?.toLongOrNull()
            ?.takeIf { it > 0L }
            ?: return nowMs + ttlMs
        val expireMs = expireSeconds * 1_000L
        return (expireMs - EXPIRE_SAFETY_MARGIN_MS).coerceAtLeast(nowMs)
    }

    fun invalidate(videoId: String) {
        val prefix = "$videoId:"
        synchronized(lock) {
            entries.keys.removeAll { it.startsWith(prefix) }
        }
    }

    private fun cacheKey(videoId: String, preference: AudioPreference): String =
        "$videoId:${preference.name}"

    fun invalidateAll() {
        synchronized(lock) {
            entries.clear()
            generationCounter.incrementAndGet()
        }
    }

    fun generation(): Long = generationCounter.get()

    companion object {
        const val DEFAULT_MAX_SIZE = 64
        const val DEFAULT_TTL_MS = 30L * 60L * 1000L
        const val EXPIRE_SAFETY_MARGIN_MS = 5L * 60L * 1000L
    }
}
