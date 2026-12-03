package elovaire.music.droidbeauty.app.data.playback

import elovaire.music.droidbeauty.app.data.playback.crossmix.CrossmixLength
import elovaire.music.droidbeauty.app.data.playback.crossmix.CrossmixPlanner
import elovaire.music.droidbeauty.app.data.playback.crossmix.CrossmixSettings
import elovaire.music.droidbeauty.app.data.playback.crossmix.CrossmixTempoMatch
import elovaire.music.droidbeauty.app.data.playback.crossmix.CrossmixTrackInput
import kotlin.math.abs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PlaybackCrossfadeEnvelopeTest {
    @Test
    fun equalPowerCrossfadeEnvelope_preservesUnityEnergyAcrossCurves() {
        val (outStart, inStart) = crossfadeEnvelope(0f, CrossfadeCurve.EqualPower)
        assertEquals(1f, outStart, 1e-4f)
        assertEquals(0f, inStart, 1e-4f)

        val (outMid, inMid) = crossfadeEnvelope(0.5f, CrossfadeCurve.EqualPower)
        assertEquals(1f, outMid * outMid + inMid * inMid, 1e-4f)

        val (outEnd, inEnd) = crossfadeEnvelope(1f, CrossfadeCurve.EqualPower)
        assertEquals(0f, outEnd, 1e-4f)
        assertEquals(1f, inEnd, 1e-4f)
    }

    @Test
    fun allCurves_areMonotonicFromStartToEnd() {
        for (curve in CrossfadeCurve.entries) {
            var prevOut = 1.1f
            var prevIn = -0.1f
            for (step in 0..20) {
                val p = step / 20f
                val (outGain, inGain) = crossfadeEnvelope(p, curve)
                assertTrue("outGain should be in [0,1] for $curve", outGain in 0f..1f)
                assertTrue("inGain should be in [0,1] for $curve", inGain in 0f..1f)
                assertTrue("outGain should be non-increasing for $curve", outGain <= prevOut + 1e-5f)
                assertTrue("inGain should be non-decreasing for $curve", inGain >= prevIn - 1e-5f)
                prevOut = outGain
                prevIn = inGain
            }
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

    @Test
    fun crossmixPlanner_producesValidPlanWithoutAnalysisFallback() {
        val plan = CrossmixPlanner.plan(
            outgoing = CrossmixTrackInput(
                mediaId = "out_1",
                durationMs = 180_000L,
                analysis = null,
                lyrics = null,
            ),
            incoming = CrossmixTrackInput(
                mediaId = "in_1",
                durationMs = 200_000L,
                analysis = null,
                lyrics = null,
            ),
            settings = CrossmixSettings(
                length = CrossmixLength.MEDIUM,
                tempoMatch = CrossmixTempoMatch.FULL,
            ),
        )
        assertTrue(plan.outStartMs > 0L)
        assertTrue(plan.outStartMs < 180_000L)
        assertTrue(plan.outBeatMs > 0.0)
        assertTrue(abs(plan.inSpeed) in 0.5f..2.0f)
    }
}
