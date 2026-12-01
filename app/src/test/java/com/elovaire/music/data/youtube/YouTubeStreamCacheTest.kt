package elovaire.music.droidbeauty.app.data.youtube

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class YouTubeStreamCacheTest {
    @Test
    fun `returns cached url before ttl expires`() {
        var now = 1_000L
        val cache = YouTubeStreamCache(maxSize = 4, ttlMs = 5_000L, nowMs = { now })

        cache.put("vid1", "https://example.com/stream1")
        assertEquals("https://example.com/stream1", cache.get("vid1"))

        now += 4_999L
        assertEquals("https://example.com/stream1", cache.get("vid1"))

        now += 1L
        assertNull(cache.get("vid1"))
    }

    @Test
    fun `invalidateAll bumps generation and rejects stale writes`() {
        val cache = YouTubeStreamCache(maxSize = 4, ttlMs = 5_000L, nowMs = { 1_000L })
        val staleGen = cache.generation()

        cache.invalidateAll()
        cache.put("vid1", "https://example.com/stale", generation = staleGen)

        assertNull(cache.get("vid1"))
    }

    @Test
    fun `uses url expire query parameter with safety margin when present`() {
        var now = 1_000_000L
        val expireSec = 2_000L // 2_000_000ms
        val cache = YouTubeStreamCache(maxSize = 4, ttlMs = 30L * 60L * 1000L, nowMs = { now })

        val url = "https://rr1.googlevideo.com/videoplayback?itag=251&expire=$expireSec"
        cache.put("vid2", url)
        assertEquals(url, cache.get("vid2"))

        // 2_000_000ms - 5 min (300_000ms) = 1_700_000ms
        now = 1_699_999L
        assertEquals(url, cache.get("vid2"))

        now = 1_700_000L
        assertNull(cache.get("vid2"))
    }
}
