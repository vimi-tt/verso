package elovaire.music.droidbeauty.app.data.playback

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

internal enum class CrossfadeCurve {
    EqualPower,
    SmoothSCurve,
    Linear,
    DjExponential,
}

internal data class CrossfadeAdvancedConfig(
    val curve: CrossfadeCurve = CrossfadeCurve.EqualPower,
    val smartAutoMix: Boolean = true,
    val preserveAlbumGapless: Boolean = true,
    val manualSkipFade: Boolean = false,
)

/**
 * Persists advanced crossfade preferences (curve, Smart AutoMix, album gapless protection,
 * and smooth manual skip fade) with reactive StateFlow updates.
 */
internal object CrossfadeAdvancedSettings {
    private const val PREFS_NAME = "verso_crossfade_advanced"
    private const val KEY_CURVE = "curve"
    private const val KEY_SMART_AUTOMIX = "smart_automix"
    private const val KEY_ALBUM_GAPLESS = "album_gapless"
    private const val KEY_MANUAL_SKIP_FADE = "manual_skip_fade"

    private val _state = MutableStateFlow(CrossfadeAdvancedConfig())
    val state: StateFlow<CrossfadeAdvancedConfig> = _state.asStateFlow()

    @Volatile
    private var appContext: Context? = null

    fun init(context: Context) {
        if (appContext != null) return
        val ctx = context.applicationContext
        appContext = ctx
        val prefs = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val curveName = prefs.getString(KEY_CURVE, CrossfadeCurve.EqualPower.name)
        val curve = runCatching { CrossfadeCurve.valueOf(curveName.orEmpty()) }
            .getOrDefault(CrossfadeCurve.EqualPower)
        _state.value = CrossfadeAdvancedConfig(
            curve = curve,
            smartAutoMix = prefs.getBoolean(KEY_SMART_AUTOMIX, true),
            preserveAlbumGapless = prefs.getBoolean(KEY_ALBUM_GAPLESS, true),
            manualSkipFade = prefs.getBoolean(KEY_MANUAL_SKIP_FADE, false),
        )
    }

    fun setCurve(curve: CrossfadeCurve) {
        _state.update { it.copy(curve = curve) }
        appContext?.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            ?.edit()?.putString(KEY_CURVE, curve.name)?.apply()
    }

    fun setSmartAutoMix(enabled: Boolean) {
        _state.update { it.copy(smartAutoMix = enabled) }
        appContext?.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            ?.edit()?.putBoolean(KEY_SMART_AUTOMIX, enabled)?.apply()
    }

    fun setPreserveAlbumGapless(enabled: Boolean) {
        _state.update { it.copy(preserveAlbumGapless = enabled) }
        appContext?.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            ?.edit()?.putBoolean(KEY_ALBUM_GAPLESS, enabled)?.apply()
    }

    fun setManualSkipFade(enabled: Boolean) {
        _state.update { it.copy(manualSkipFade = enabled) }
        appContext?.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            ?.edit()?.putBoolean(KEY_MANUAL_SKIP_FADE, enabled)?.apply()
    }
}
