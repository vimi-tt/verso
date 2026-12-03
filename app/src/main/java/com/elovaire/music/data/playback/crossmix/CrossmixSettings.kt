package elovaire.music.droidbeauty.app.data.playback.crossmix

enum class CrossmixLength(val scale: Float) {
    SHORT(0.6f),
    MEDIUM(1f),
    LONG(1.5f),
}

enum class CrossmixTempoMatch(val maxSpeedUp: Float) {
    OFF(0.006f),
    GENTLE(0.04f),
    FULL(0.10f),
}

enum class TransportEffect {
    NONE,
    SPINBACK,
    ECHO_OUT,
    WASH,
    CUT,
}

/**
 * Listener choices for how Mochy Crossmix plans transitions.
 */
data class CrossmixSettings(
    val length: CrossmixLength = CrossmixLength.MEDIUM,
    val tempoMatch: CrossmixTempoMatch = CrossmixTempoMatch.FULL,
    val style: CrossmixStyle? = null,
    val stunts: Boolean = true,
    val alwaysMix: Boolean = true,
    val stretches: Boolean = true,
) {
    companion object {
        val Default = CrossmixSettings()
    }
}
