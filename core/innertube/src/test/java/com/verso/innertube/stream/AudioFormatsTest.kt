package com.verso.innertube.stream

import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AudioFormatsTest {

    @Test
    fun `pickAudio selects bitrate according to AudioPreference`() {
        val streamingData = JSONObject().put(
            "adaptiveFormats",
            JSONArray()
                .put(audioFormat(itag = 249, bitrate = 50_000, mime = "audio/webm; codecs=\"opus\"", url = "https://ex/249"))
                .put(audioFormat(itag = 140, bitrate = 128_000, mime = "audio/mp4; codecs=\"mp4a.40.2\"", url = "https://ex/140"))
                .put(audioFormat(itag = 251, bitrate = 160_000, mime = "audio/webm; codecs=\"opus\"", url = "https://ex/251", loudnessDb = -3.2f)),
        )

        val lowest = pickAudio(streamingData, AudioPreference.LOWEST)
        assertEquals("https://ex/249", lowest?.url)
        assertEquals(249, lowest?.itag)
        assertFalse(lowest?.muxed ?: true)

        val balanced = pickAudio(streamingData, AudioPreference.BALANCED)
        assertEquals("https://ex/140", balanced?.url)
        assertEquals("m4a", balanced?.containerFormat)

        val highest = pickAudio(streamingData, AudioPreference.HIGHEST)
        assertEquals("https://ex/251", highest?.url)
        assertEquals("opus", highest?.containerFormat)
        assertEquals(-3.2f, highest?.loudnessDb)
    }

    @Test
    fun `pickAudio falls back to muxed format when no audio-only format exists`() {
        val streamingData = JSONObject().put(
            "formats",
            JSONArray().put(
                JSONObject()
                    .put("itag", 18)
                    .put("bitrate", 500_000)
                    .put("mimeType", "video/mp4")
                    .put("url", "https://ex/18"),
            ),
        )

        val pick = pickAudio(streamingData, AudioPreference.HIGHEST)
        assertNotNull(pick)
        assertEquals("https://ex/18", pick?.url)
        assertTrue(pick?.muxed == true)
    }

    @Test
    fun `formatLoudnessDb returns null when key is missing`() {
        val format = JSONObject().put("itag", 251)
        assertNull(formatLoudnessDb(format))
    }

    @Test
    fun `pickRawAudioStream selects highest bitrate over hardcoded itag and respects lowest`() {
        val streamingData = JSONObject().put(
            "adaptiveFormats",
            JSONArray()
                .put(audioFormat(itag = 249, bitrate = 44_000, mime = "audio/webm; codecs=\"opus\"", url = "https://ex/249"))
                .put(audioFormat(itag = 140, bitrate = 128_000, mime = "audio/mp4; codecs=\"mp4a.40.2\"", url = "https://ex/140"))
                .put(audioFormat(itag = 251, bitrate = 160_000, mime = "audio/webm; codecs=\"opus\"", url = "https://ex/251"))
                .put(audioFormat(itag = 141, bitrate = 256_000, mime = "audio/mp4; codecs=\"mp4a.40.2\"", url = "https://ex/141")),
        )

        val highest = pickRawAudioStream(streamingData, AudioPreference.HIGHEST)
        assertEquals("https://ex/141", highest?.url)
        assertEquals(256_000, highest?.bitrate)

        val balanced = pickRawAudioStream(streamingData, AudioPreference.BALANCED)
        assertEquals("https://ex/140", balanced?.url)

        val lowest = pickRawAudioStream(streamingData, AudioPreference.LOWEST)
        assertEquals("https://ex/249", lowest?.url)
        assertEquals(44_000, lowest?.bitrate)
    }

    @Test
    fun `pickRawAudioStream falls back to known itag bitrate when bitrate field is absent`() {
        val streamingData = JSONObject().put(
            "adaptiveFormats",
            JSONArray()
                .put(JSONObject().put("itag", 249).put("mimeType", "audio/webm; codecs=\"opus\"").put("url", "https://ex/249"))
                .put(JSONObject().put("itag", 251).put("mimeType", "audio/webm; codecs=\"opus\"").put("url", "https://ex/251")),
        )

        val highest = pickRawAudioStream(streamingData, AudioPreference.HIGHEST)
        assertEquals("https://ex/251", highest?.url)
        assertEquals(160_000, highest?.bitrate)
    }

    private fun audioFormat(
        itag: Int,
        bitrate: Int,
        mime: String,
        url: String,
        loudnessDb: Float? = null,
    ): JSONObject = JSONObject()
        .put("itag", itag)
        .put("bitrate", bitrate)
        .put("mimeType", mime)
        .put("url", url)
        .apply { if (loudnessDb != null) put("loudnessDb", loudnessDb.toDouble()) }
}
