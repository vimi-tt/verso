package com.elovaire.kizzy.gateway

import android.util.Log
import com.elovaire.kizzy.entities.Identify
import com.elovaire.kizzy.entities.Presence
import com.elovaire.kizzy.entities.ResumePayload
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import kotlin.random.Random
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import org.json.JSONObject

/**
 * Lightweight Discord Gateway v10 WebSocket client modeled after Kizzy's `DiscordWebSocketImpl`.
 * Handles Identify, Heartbeat with jitter, Resume/Reconnect with backoff, and Presence Updates (op=3).
 */
class DiscordWebSocket(
    private val token: String,
    private val httpClient: OkHttpClient,
    private val scope: CoroutineScope,
    private val onConnectionStateChanged: (Boolean) -> Unit = {},
) {
    private val json = Json {
        encodeDefaults = true
        ignoreUnknownKeys = true
        explicitNulls = false
    }

    @Volatile
    private var webSocket: WebSocket? = null

    @Volatile
    private var sessionId: String? = null

    @Volatile
    private var resumeGatewayUrl: String? = null

    @Volatile
    private var pendingPresencePayload: String? = null

    private val lastSeq = AtomicInteger(-1)
    private val isConnected = AtomicBoolean(false)
    private val isClosedByClient = AtomicBoolean(false)
    private var heartbeatJob: Job? = null
    private var reconnectJob: Job? = null
    private var reconnectAttempt = 0

    fun connect() {
        if (token.isBlank()) return
        isClosedByClient.set(false)
        reconnectJob?.cancel()
        openSocket(resumeGatewayUrl ?: DEFAULT_GATEWAY_URL)
    }

    fun sendActivity(presence: Presence) {
        val payload = buildPresenceFrame(presence)
        pendingPresencePayload = payload
        val ws = webSocket
        if (ws != null && isConnected.get()) {
            ws.send(payload)
        } else if (!isClosedByClient.get()) {
            connect()
        }
    }

    fun close() {
        isClosedByClient.set(true)
        isConnected.set(false)
        heartbeatJob?.cancel()
        heartbeatJob = null
        reconnectJob?.cancel()
        reconnectJob = null
        pendingPresencePayload = null
        webSocket?.close(1000, "Client closed")
        webSocket = null
        onConnectionStateChanged(false)
    }

    internal fun buildPresenceFrame(presence: Presence): String {
        val dJson = json.encodeToString(presence)
        return """{"op":3,"d":$dJson}"""
    }

    private fun openSocket(url: String) {
        heartbeatJob?.cancel()
        webSocket?.cancel()
        val request = Request.Builder()
            .url(url)
            .build()
        webSocket = httpClient.newWebSocket(request, SocketListener())
    }

    private fun sendIdentifyOrResume(ws: WebSocket) {
        val sid = sessionId
        val seq = lastSeq.get()
        if (!sid.isNullOrBlank() && seq >= 0) {
            val dJson = json.encodeToString(ResumePayload(token = token, sessionId = sid, seq = seq))
            ws.send("""{"op":6,"d":$dJson}""")
        } else {
            val dJson = json.encodeToString(Identify(token = token))
            ws.send("""{"op":2,"d":$dJson}""")
        }
    }

    private fun startHeartbeat(intervalMs: Long) {
        heartbeatJob?.cancel()
        heartbeatJob = scope.launch(Dispatchers.IO) {
            val jitterDelay = (intervalMs * Random.nextDouble(0.1, 0.9)).toLong().coerceAtLeast(1_000L)
            delay(jitterDelay)
            while (!isClosedByClient.get()) {
                val seq = lastSeq.get().takeIf { it >= 0 }
                val seqJson = seq?.toString() ?: "null"
                webSocket?.send("""{"op":1,"d":$seqJson}""")
                delay(intervalMs.coerceAtLeast(5_000L))
            }
        }
    }

    private fun scheduleReconnect(resetSession: Boolean = false) {
        if (isClosedByClient.get()) return
        isConnected.set(false)
        onConnectionStateChanged(false)
        heartbeatJob?.cancel()
        if (resetSession) {
            sessionId = null
            resumeGatewayUrl = null
            lastSeq.set(-1)
        }
        reconnectJob?.cancel()
        val backoffMs = (2_000L * (1 shl reconnectAttempt.coerceAtMost(4))).coerceAtMost(30_000L)
        reconnectAttempt += 1
        reconnectJob = scope.launch(Dispatchers.IO) {
            delay(backoffMs)
            if (!isClosedByClient.get()) {
                openSocket(resumeGatewayUrl ?: DEFAULT_GATEWAY_URL)
            }
        }
    }

    private inner class SocketListener : WebSocketListener() {
        override fun onMessage(webSocket: WebSocket, text: String) {
            val root = runCatching { JSONObject(text) }.getOrNull() ?: return
            if (!root.isNull("s")) {
                val s = root.optInt("s", -1)
                if (s >= 0) lastSeq.set(s)
            }
            when (val op = root.optInt("op", -1)) {
                10 -> { // Hello
                    val intervalMs = root.optJSONObject("d")?.optLong("heartbeat_interval", 41_250L) ?: 41_250L
                    startHeartbeat(intervalMs)
                    sendIdentifyOrResume(webSocket)
                }
                0 -> { // Dispatch
                    val event = root.optString("t")
                    if (event == "READY") {
                        val d = root.optJSONObject("d")
                        sessionId = d?.optString("session_id")?.takeIf { it.isNotBlank() }
                        resumeGatewayUrl = d?.optString("resume_gateway_url")
                            ?.takeIf { it.isNotBlank() }
                            ?.let { base ->
                                if (base.contains("?")) base else "$base/?v=10&encoding=json"
                            }
                        reconnectAttempt = 0
                        isConnected.set(true)
                        onConnectionStateChanged(true)
                        pendingPresencePayload?.let { webSocket.send(it) }
                    } else if (event == "RESUMED") {
                        reconnectAttempt = 0
                        isConnected.set(true)
                        onConnectionStateChanged(true)
                        pendingPresencePayload?.let { webSocket.send(it) }
                    }
                }
                7 -> { // Reconnect
                    scheduleReconnect(resetSession = false)
                }
                9 -> { // Invalid Session
                    val resumable = root.optBoolean("d", false)
                    scheduleReconnect(resetSession = !resumable)
                }
                1 -> { // Heartbeat request
                    val seq = lastSeq.get().takeIf { it >= 0 }
                    val seqJson = seq?.toString() ?: "null"
                    webSocket.send("""{"op":1,"d":$seqJson}""")
                }
                else -> {
                    if (op != 11) {
                        Log.d(TAG, "Unhandled Discord gateway opcode=$op")
                    }
                }
            }
        }

        override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
            webSocket.close(1000, null)
            if (code == 4004) {
                // Authentication failed — do not reconnect loop
                close()
            } else {
                scheduleReconnect(resetSession = code in NON_RESUMABLE_CLOSE_CODES)
            }
        }

        override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
            Log.w(TAG, "Discord gateway failure: ${t.message}")
            scheduleReconnect(resetSession = false)
        }
    }

    companion object {
        private const val TAG = "KizzyGateway"
        private const val DEFAULT_GATEWAY_URL = "wss://gateway.discord.gg/?v=10&encoding=json"
        private val NON_RESUMABLE_CLOSE_CODES = setOf(4003, 4004, 4007, 4009, 4010, 4011, 4012, 4013, 4014)
    }
}
