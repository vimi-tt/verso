package com.elovaire.kizzy

import com.elovaire.kizzy.entities.Activity
import com.elovaire.kizzy.entities.Assets
import com.elovaire.kizzy.entities.Presence
import com.elovaire.kizzy.entities.Timestamps
import com.elovaire.kizzy.gateway.DiscordWebSocket
import com.elovaire.kizzy.rpc.DiscordExternalAssetResolver
import com.elovaire.kizzy.rpc.KizzyRPC
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import okhttp3.OkHttpClient
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class KizzyRpcTest {

    @Test
    fun `parseExternalAssetPath prefixes mp when needed`() {
        val body = """[{"url":"https://img.example/a.jpg","external_asset_path":"external/abc123/https/img.example/a.jpg"}]"""
        assertEquals(
            "mp:external/abc123/https/img.example/a.jpg",
            DiscordExternalAssetResolver.parseExternalAssetPath(body),
        )
        assertNull(DiscordExternalAssetResolver.parseExternalAssetPath("[]"))
    }

    @Test
    fun `parseUserInfoJson extracts username, global name, and avatar url`() {
        val body = """{"id":"12345","username":"vimi","global_name":"Vimi","avatar":"a_ff00"}"""
        val user = KizzyRPC.parseUserInfoJson(body)
        assertNotNull(user)
        assertEquals("12345", user?.id)
        assertEquals("vimi", user?.username)
        assertEquals("Vimi", user?.globalName)
        assertEquals("https://cdn.discordapp.com/avatars/12345/a_ff00.gif?size=128", user?.avatarUrl)
    }

    @Test
    fun `buildPresenceFrame serializes op 3 listening activity`() {
        val ws = DiscordWebSocket(
            token = "test-token",
            httpClient = OkHttpClient(),
            scope = CoroutineScope(Dispatchers.Unconfined),
        )
        val frame = ws.buildPresenceFrame(
            Presence(
                activities = listOf(
                    Activity(
                        name = "Verso",
                        details = "Instant Crush",
                        state = "Daft Punk",
                        type = Activity.TYPE_LISTENING,
                        timestamps = Timestamps(start = 1_000L, end = 240_000L),
                        assets = Assets(largeImage = "mp:external/xyz", largeText = "Random Access Memories"),
                        applicationId = KizzyRPC.DEFAULT_APPLICATION_ID,
                    ),
                ),
            ),
        )
        assertTrue(frame.contains(""""op":3"""))
        assertTrue(frame.contains(""""type":2"""))
        assertTrue(frame.contains(""""details":"Instant Crush""""))
        assertTrue(frame.contains(""""state":"Daft Punk""""))
        assertTrue(frame.contains(""""large_image":"mp:external/xyz""""))
    }
}
