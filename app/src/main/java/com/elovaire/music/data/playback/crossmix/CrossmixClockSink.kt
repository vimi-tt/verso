package elovaire.music.droidbeauty.app.data.playback.crossmix

import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.audio.AudioSink
import androidx.media3.exoplayer.audio.ForwardingAudioSink
import java.nio.ByteBuffer

/**
 * Adapted from Mochy Music's CrossmixClockSink.
 * Feeds each audio buffer's presentation timestamp and stream offset into
 * [CrossmixTransitionAudioProcessor] so sample-accurate DSP transitions stay locked to the track.
 */
@UnstableApi
internal class CrossmixClockSink(
    delegate: AudioSink,
    private val processor: CrossmixTransitionAudioProcessor,
) : ForwardingAudioSink(delegate) {
    private var lastTimestampUs = Long.MIN_VALUE

    override fun handleBuffer(
        buffer: ByteBuffer,
        presentationTimeUs: Long,
        encodedAccessUnitCount: Int,
    ): Boolean {
        if (presentationTimeUs != lastTimestampUs) {
            lastTimestampUs = presentationTimeUs
            processor.onInputTimestamp(presentationTimeUs)
        }
        return super.handleBuffer(buffer, presentationTimeUs, encodedAccessUnitCount)
    }

    override fun flush() {
        lastTimestampUs = Long.MIN_VALUE
        super.flush()
    }

    override fun setOutputStreamOffsetUs(outputStreamOffsetUs: Long) {
        processor.onStreamOffset(outputStreamOffsetUs)
        super.setOutputStreamOffsetUs(outputStreamOffsetUs)
    }
}
