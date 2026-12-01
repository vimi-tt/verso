package com.vimi.k7.innertube.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PlayerAnswerTest {

    @Test
    fun `readPlayerAnswer returns Playable when status is OK and streamingData is present`() {
        val body = """
            {
              "playabilityStatus": { "status": "OK" },
              "streamingData": { "adaptiveFormats": [] }
            }
        """.trimIndent()

        val answer = readPlayerAnswer(200, body)
        assertTrue(answer is PlayerAnswer.Playable)
    }

    @Test
    fun `readPlayerAnswer returns IdentityRefused on LOGIN_REQUIRED`() {
        val body = """
            {
              "playabilityStatus": {
                "status": "LOGIN_REQUIRED",
                "reason": "Sign in to confirm you're not a bot"
              }
            }
        """.trimIndent()

        val answer = readPlayerAnswer(200, body)
        assertTrue(answer is PlayerAnswer.IdentityRefused)
        assertEquals("Sign in to confirm you're not a bot", (answer as PlayerAnswer.IdentityRefused).reason)
    }

    @Test
    fun `readPlayerAnswer returns IdentityRefused when OK has no streamingData`() {
        val body = """
            {
              "playabilityStatus": { "status": "OK" },
              "captions": {}
            }
        """.trimIndent()

        val answer = readPlayerAnswer(200, body)
        assertTrue(answer is PlayerAnswer.IdentityRefused)
        val refused = answer as PlayerAnswer.IdentityRefused
        assertNull(refused.reason)
        assertTrue(refused.root != null)
    }

    @Test
    fun `readPlayerAnswer returns Unplayable on non-OK non-login status`() {
        val body = """
            {
              "playabilityStatus": {
                "status": "UNPLAYABLE",
                "reason": "Video unavailable"
              }
            }
        """.trimIndent()

        val answer = readPlayerAnswer(200, body)
        assertTrue(answer is PlayerAnswer.Unplayable)
        val unplayable = answer as PlayerAnswer.Unplayable
        assertEquals("UNPLAYABLE", unplayable.status)
        assertEquals("Video unavailable", unplayable.reason)
    }

    @Test
    fun `readPlayerAnswer returns Failed on non-2xx or malformed JSON`() {
        val httpError = readPlayerAnswer(500, "{}")
        assertTrue(httpError is PlayerAnswer.Failed)
        assertEquals(500, (httpError as PlayerAnswer.Failed).httpCode)

        val emptyBody = readPlayerAnswer(200, "")
        assertTrue(emptyBody is PlayerAnswer.Failed)

        val malformed = readPlayerAnswer(200, "not-json")
        assertTrue(malformed is PlayerAnswer.Failed)
    }
}
