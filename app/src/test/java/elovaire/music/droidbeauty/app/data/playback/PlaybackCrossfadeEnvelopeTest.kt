package elovaire.music.droidbeauty.app.data.playback

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PlaybackCrossfadeEnvelopeTest {
    @Test
    fun equalPowerCrossfadeEnvelope_preservesUnityEnergy() {
        val (outStart, inStart) = equalPowerCrossfadeEnvelope(0f)
        assertEquals(1f, outStart, 1e-4f)
        assertEquals(0f, inStart, 1e-4f)

        val (outMid, inMid) = equalPowerCrossfadeEnvelope(0.5f)
        assertEquals(1f, outMid * outMid + inMid * inMid, 1e-4f)

        val (outEnd, inEnd) = equalPowerCrossfadeEnvelope(1f)
        assertEquals(0f, outEnd, 1e-4f)
        assertEquals(1f, inEnd, 1e-4f)
    }

    @Test
    fun equalPowerCrossfadeEnvelope_isMonotonicFromStartToEnd() {
        var prevOut = 1.1f
        var prevIn = -0.1f
        for (step in 0..20) {
            val p = step / 20f
            val (outGain, inGain) = equalPowerCrossfadeEnvelope(p)
            assertTrue("outGain should be in [0,1]", outGain in 0f..1f)
            assertTrue("inGain should be in [0,1]", inGain in 0f..1f)
            assertTrue("outGain should be non-increasing", outGain <= prevOut + 1e-5f)
            assertTrue("inGain should be non-decreasing", inGain >= prevIn - 1e-5f)
            prevOut = outGain
            prevIn = inGain
        }
    }

    @Test
    fun durationAndSilencePolicies_clampOutOfRangeValues() {
        assertEquals(CrossfadeDurationPolicy.MIN_DURATION_MS, CrossfadeDurationPolicy.sanitize(0L))
        assertEquals(CrossfadeDurationPolicy.MAX_DURATION_MS, CrossfadeDurationPolicy.sanitize(99_000L))
        assertEquals(5_500L, CrossfadeDurationPolicy.sanitizeSettingsDuration(5_400L))
        assertEquals(CrossfadeSilencePolicy.MIN_LEVEL_DB, CrossfadeSilencePolicy.sanitizeLevelDb(-100f))
        assertEquals(CrossfadeSilencePolicy.MAX_LEVEL_DB, CrossfadeSilencePolicy.sanitizeLevelDb(0f))
        assertEquals(CrossfadeSilencePolicy.BASE_LEVEL_DB, CrossfadeSilencePolicy.sanitizeLevelDb(Float.NaN))
    }
}
