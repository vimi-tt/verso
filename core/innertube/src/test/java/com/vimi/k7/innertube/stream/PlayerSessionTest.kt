package com.vimi.k7.innertube.stream

import com.vimi.k7.innertube.auth.VolatileSharedPreferences
import kotlinx.coroutines.runBlocking
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import okio.Buffer
import org.json.JSONArray
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class PlayerSessionTest {

    @Before
    fun setUp() {
        BotCheckVerdict.clearOnSuccess()
        VisitorIdentity.resetForTest()
    }

    @After
    fun tearDown() {
        BotCheckVerdict.clearOnSuccess()
        VisitorIdentity.resetForTest()
    }

    @Test
    fun `visionOsVetted replaces token when probe rejects last byte and vets good token`() = runBlocking {
        var mintCounter = 0
        val playerTokens = mutableListOf<String>()
        val probeTokens = mutableListOf<String>()

        val http = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val req = chain.request()
                val url = req.url.toString()
                when {
                    url.contains("visitor_id") -> {
                        mintCounter += 1
                        val token = "token_$mintCounter"
                        jsonResponse(req, 200, """{"responseContext":{"visitorData":"$token"}}""")
                    }
                    url.contains("/youtubei/v1/player") -> {
                        val bodyBuffer = Buffer()
                        req.body?.writeTo(bodyBuffer)
                        val reqJson = JSONObject(bodyBuffer.readUtf8())
                        val token = reqJson.getJSONObject("context").getJSONObject("client").optString("visitorData")
                        playerTokens += token
                        val streamUrl = "https://rr1.googlevideo.com/videoplayback?itag=251&clen=1000&dur=180.0&tok=$token"
                        val payload = JSONObject()
                            .put("playabilityStatus", JSONObject().put("status", "OK"))
                            .put(
                                "streamingData",
                                JSONObject().put(
                                    "adaptiveFormats",
                                    JSONArray().put(
                                        JSONObject()
                                            .put("itag", 251)
                                            .put("mimeType", "audio/webm")
                                            .put("bitrate", 160_000)
                                            .put("url", streamUrl),
                                    ),
                                ),
                            )
                        jsonResponse(req, 200, payload.toString())
                    }
                    url.contains("googlevideo.com") -> {
                        val tok = req.url.queryParameter("tok").orEmpty()
                        probeTokens += tok
                        val code = if (tok == "token_1") 403 else 206
                        jsonResponse(req, code, "")
                    }
                    else -> jsonResponse(req, 404, "")
                }
            }
            .build()

        val identity = VisitorIdentity(
            prefs = VolatileSharedPreferences(),
            quickHttp = http,
            pageHttp = http,
            webClientVersion = "2.20260903.01.00",
            browserUserAgent = "TestAgent",
            region = { "US" },
        )
        val session = PlayerSession(
            identity = identity,
            api = PlayerApi(http, "test_key"),
            probe = StreamProbe(http, "TestAgent"),
        )

        val outcome = session.visionOsVetted("vid_1") { streamingData ->
            pickAudio(streamingData, AudioPreference.HIGHEST)?.url
        }

        assertNotNull(outcome.answer)
        assertEquals("token_2", outcome.visitorData)
        assertEquals(listOf("token_1", "token_2"), playerTokens)
        assertEquals(listOf("token_1", "token_2"), probeTokens)
        assertTrue(identity.isVetted("token_2"))

        // Subsequent call reuses vetted token without re-probing googlevideo.
        val second = session.visionOsVetted("vid_2") { streamingData ->
            pickAudio(streamingData, AudioPreference.HIGHEST)?.url
        }
        assertEquals("token_2", second.visitorData)
        assertEquals(2, probeTokens.size)
    }

    @Test
    fun `nativeFallback queries clients sequentially and stops at first playable`() = runBlocking {
        val calledClients = mutableListOf<String>()
        val http = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val req = chain.request()
                val url = req.url.toString()
                if (url.contains("visitor_id")) {
                    return@addInterceptor jsonResponse(req, 200, """{"responseContext":{"visitorData":"tok_seq"}}""")
                }
                val bodyBuffer = Buffer()
                req.body?.writeTo(bodyBuffer)
                val clientName = JSONObject(bodyBuffer.readUtf8())
                    .getJSONObject("context")
                    .getJSONObject("client")
                    .getString("clientName")
                calledClients += clientName
                if (clientName == "IOS") {
                    val payload = JSONObject()
                        .put("playabilityStatus", JSONObject().put("status", "OK"))
                        .put("streamingData", JSONObject().put("adaptiveFormats", JSONArray()))
                    jsonResponse(req, 200, payload.toString())
                } else {
                    jsonResponse(req, 200, """{"playabilityStatus":{"status":"UNPLAYABLE","reason":"no"}}""")
                }
            }
            .build()

        val identity = VisitorIdentity(
            prefs = VolatileSharedPreferences(),
            quickHttp = http,
            pageHttp = http,
            webClientVersion = "2.20260903.01.00",
            browserUserAgent = "TestAgent",
            region = { "US" },
        )
        val session = PlayerSession(
            identity = identity,
            api = PlayerApi(http, "test_key"),
            probe = StreamProbe(http, "TestAgent"),
        )

        val playable = session.nativeFallback("vid_seq")
        assertNotNull(playable)
        assertEquals(listOf("ANDROID_VR", "IOS"), calledClients)
    }

    @Test
    fun `replaceAfterPlaybackFailure rotates token that signed failed URL`() = runBlocking {
        var mintCounter = 0
        val http = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val req = chain.request()
                val url = req.url.toString()
                if (url.contains("visitor_id")) {
                    mintCounter += 1
                    jsonResponse(req, 200, """{"responseContext":{"visitorData":"tok_$mintCounter"}}""")
                } else {
                    val bodyBuffer = Buffer()
                    req.body?.writeTo(bodyBuffer)
                    val tok = JSONObject(bodyBuffer.readUtf8())
                        .getJSONObject("context")
                        .getJSONObject("client")
                        .getString("visitorData")
                    val streamUrl = "https://rr1.googlevideo.com/videoplayback?id=abc.1&tok=$tok"
                    val payload = JSONObject()
                        .put("playabilityStatus", JSONObject().put("status", "OK"))
                        .put(
                            "streamingData",
                            JSONObject().put(
                                "adaptiveFormats",
                                JSONArray().put(JSONObject().put("itag", 251).put("url", streamUrl)),
                            ),
                        )
                    jsonResponse(req, 200, payload.toString())
                }
            }
            .build()

        val identity = VisitorIdentity(
            prefs = VolatileSharedPreferences(),
            quickHttp = http,
            pageHttp = http,
            webClientVersion = "2.20260903.01.00",
            browserUserAgent = "TestAgent",
            region = { "US" },
        )
        val session = PlayerSession(
            identity = identity,
            api = PlayerApi(http, "test_key"),
            probe = StreamProbe(http, "TestAgent"),
        )

        val outcome = session.visionOs("vid_fail")
        val failedUrl = outcome.answer!!.streamingData.getJSONArray("adaptiveFormats").getJSONObject(0).getString("url")
        assertEquals("tok_1", identity.current())

        session.replaceAfterPlaybackFailure(failedUrl)
        assertNotEquals("tok_1", identity.current())
        assertEquals("tok_2", identity.current())
    }

    private fun jsonResponse(request: okhttp3.Request, code: Int, body: String): Response =
        Response.Builder()
            .request(request)
            .protocol(Protocol.HTTP_1_1)
            .code(code)
            .message("OK")
            .body(body.toResponseBody("application/json".toMediaType()))
            .build()
}
