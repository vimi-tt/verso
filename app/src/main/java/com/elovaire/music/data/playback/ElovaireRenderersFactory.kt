package elovaire.music.droidbeauty.app.data.playback

import android.content.Context
import androidx.media3.common.audio.AudioProcessor
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.audio.AudioSink
import androidx.media3.exoplayer.audio.DefaultAudioSink
import elovaire.music.droidbeauty.app.data.playback.crossmix.CrossmixClockSink
import elovaire.music.droidbeauty.app.data.playback.crossmix.CrossmixTransitionAudioProcessor

@UnstableApi
internal class ElovaireRenderersFactory(
    context: Context,
    private val audioProcessors: Array<AudioProcessor>,
    private val crossmixProcessor: CrossmixTransitionAudioProcessor? = null,
) : DefaultRenderersFactory(context) {
    override fun buildAudioSink(
        context: Context,
        enableFloatOutput: Boolean,
        enableAudioOutputPlaybackParameters: Boolean,
    ): AudioSink {
        val effectiveProcessors = if (crossmixProcessor != null) {
            audioProcessors + crossmixProcessor
        } else {
            audioProcessors
        }
        val sink = DefaultAudioSink.Builder(context)
            .setAudioProcessors(effectiveProcessors)
            .setEnableFloatOutput(enableFloatOutput)
            .setEnableAudioOutputPlaybackParameters(
                enableAudioOutputPlaybackParameters && effectiveProcessors.isNotEmpty(),
            )
            .build()
        return if (crossmixProcessor != null) {
            CrossmixClockSink(sink, crossmixProcessor)
        } else {
            sink
        }
    }
}
