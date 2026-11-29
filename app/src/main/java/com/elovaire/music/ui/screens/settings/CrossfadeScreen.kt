package elovaire.music.droidbeauty.app.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import elovaire.music.droidbeauty.app.R
import elovaire.music.droidbeauty.app.data.playback.CrossfadeAdvancedSettings
import elovaire.music.droidbeauty.app.data.playback.CrossfadeCurve
import elovaire.music.droidbeauty.app.data.playback.CrossfadeDurationPolicy
import elovaire.music.droidbeauty.app.data.playback.CrossfadeSilencePolicy
import elovaire.music.droidbeauty.app.data.playback.crossfadeEnvelope
import elovaire.music.droidbeauty.app.domain.model.AppLanguage
import elovaire.music.droidbeauty.app.ui.i18n.LocalAppLanguage
import elovaire.music.droidbeauty.app.ui.i18n.appLocale
import elovaire.music.droidbeauty.app.ui.i18n.audiobookSettingsCopy
import elovaire.music.droidbeauty.app.ui.i18n.crossfadeCopy
import elovaire.music.droidbeauty.app.ui.i18n.settingsCopy
import elovaire.music.droidbeauty.app.ui.screens.common.ModuleCard
import elovaire.music.droidbeauty.app.ui.theme.ElovaireRadii
import elovaire.music.droidbeauty.app.ui.theme.ElovaireSpacing
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun CrossfadeScreen(
    durationMs: Long,
    silenceThresholdDb: Float,
    bottomPadding: Dp,
    onBack: () -> Unit,
    onDurationChanged: (Long) -> Unit,
    onSilenceThresholdChanged: (Float) -> Unit,
) {
    val listState = remember { androidx.compose.foundation.lazy.LazyListState() }
    val language = LocalAppLanguage.current
    val copy = crossfadeCopy(language)
    val isPt = language == AppLanguage.Portuguese
    val isEs = language == AppLanguage.Spanish
    val advancedConfig by CrossfadeAdvancedSettings.state.collectAsStateWithLifecycle()

    val minDurationMs = CrossfadeDurationPolicy.SETTINGS_MIN_DURATION_MS
    val maxDurationMs = CrossfadeDurationPolicy.SETTINGS_MAX_DURATION_MS
    val stepMs = CrossfadeDurationPolicy.SETTINGS_STEP_MS
    val durationStepCount = (((maxDurationMs - minDurationMs) / stepMs).toInt() + 1).coerceAtLeast(2)
    val clampedDurationMs = durationMs.coerceIn(minDurationMs, maxDurationMs)
    val durationSeconds = clampedDurationMs / 1_000f
    val durationStep = (((clampedDurationMs - minDurationMs).toFloat() / stepMs.toFloat()).roundToInt())
        .coerceIn(0, durationStepCount - 1)

    val silenceStepCount = (
        (CrossfadeSilencePolicy.MAX_LEVEL_DB - CrossfadeSilencePolicy.MIN_LEVEL_DB) /
            CrossfadeSilencePolicy.LEVEL_STEP_DB
        ).roundToInt() + 1
    val silenceDb = silenceThresholdDb.coerceIn(
        CrossfadeSilencePolicy.MIN_LEVEL_DB,
        CrossfadeSilencePolicy.MAX_LEVEL_DB,
    )
    val silenceStep = (
        (silenceDb - CrossfadeSilencePolicy.MIN_LEVEL_DB) / CrossfadeSilencePolicy.LEVEL_STEP_DB
        ).roundToInt().coerceIn(0, silenceStepCount - 1)

    BoxWithCrossfadeTopBar(
        listState = listState,
        bottomPadding = bottomPadding,
        onBack = onBack,
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .ensureSingleItemRubberBand(listState),
            contentPadding = PaddingValues(
                start = ElovaireSpacing.screenHorizontalPadding,
                top = topBarOccupiedHeight() + 20.dp,
                end = ElovaireSpacing.screenHorizontalPadding,
                bottom = bottomPadding + 20.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(ElovaireSpacing.sectionVerticalGap),
        ) {
            item {
                CrossfadeCurveVisualizerCard(
                    curve = advancedConfig.curve,
                    durationSeconds = durationSeconds,
                    language = language,
                )
            }
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_lucide_squares_intersect),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.92f),
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = copy.fadeLength,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                            ),
                        )
                    }
                    Text(
                        text = copy.fadeLengthExplanation,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium),
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    )
                    Text(
                        text = if (language == AppLanguage.English) {
                            "${formatCrossfadeSeconds(durationSeconds, language)} seconds"
                        } else {
                            "${formatCrossfadeSeconds(durationSeconds, language)}${audiobookSettingsCopy(language).seconds}"
                        },
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    SteppedSlider(
                        selectedIndex = durationStep,
                        stepCount = durationStepCount,
                        onSelectedIndexChanged = { index ->
                            onDurationChanged((minDurationMs + index * stepMs).coerceIn(minDurationMs, maxDurationMs))
                        },
                        modifier = Modifier.fillMaxWidth().testTag("crossfade_duration_slider"),
                    )
                }
            }
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = when {
                            isPt -> "Curva de transição"
                            isEs -> "Curva de transición"
                            else -> "Transition curve"
                        },
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    )
                    Text(
                        text = when {
                            isPt -> "Escolha como o volume da faixa atual e da próxima se encontram"
                            isEs -> "Elige cómo se mezclan el volumen de la pista actual y la siguiente"
                            else -> "Choose how outgoing and incoming track levels blend together"
                        },
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium),
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        CrossfadeCurve.entries.forEach { curve ->
                            val selected = advancedConfig.curve == curve
                            val label = when (curve) {
                                CrossfadeCurve.EqualPower -> when {
                                    isPt -> "Potência igual"
                                    isEs -> "Potencia igual"
                                    else -> "Equal Power"
                                }
                                CrossfadeCurve.SmoothSCurve -> when {
                                    isPt -> "Suave (Curva S)"
                                    isEs -> "Suave (Curva S)"
                                    else -> "Smooth S-Curve"
                                }
                                CrossfadeCurve.Linear -> "Linear"
                                CrossfadeCurve.DjExponential -> "DJ"
                            }
                            Surface(
                                shape = RoundedCornerShape(ElovaireRadii.pill),
                                color = if (selected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                                },
                                modifier = Modifier
                                    .clip(RoundedCornerShape(ElovaireRadii.pill))
                                    .clickable(role = Role.Button) {
                                        CrossfadeAdvancedSettings.setCurve(curve)
                                    },
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                    color = if (selected) {
                                        MaterialTheme.colorScheme.onPrimary
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    },
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                )
                            }
                        }
                    }
                }
            }
            item {
                ModuleCard {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SettingToggleRow(
                            title = when {
                                isPt -> "AutoMix inteligente"
                                isEs -> "AutoMix inteligente"
                                else -> "Smart AutoMix"
                            },
                            subtitle = when {
                                isPt -> "Ajusta o ponto de mixagem conforme o silêncio e o final de cada música"
                                isEs -> "Ajusta el punto de mezcla según el silencio y el final de cada canción"
                                else -> "Adapts mix timing to each track's natural intro and outro"
                            },
                            enabled = advancedConfig.smartAutoMix,
                            onEnabledChanged = CrossfadeAdvancedSettings::setSmartAutoMix,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        SettingToggleRow(
                            title = when {
                                isPt -> "Preservar álbuns contínuos (Gapless)"
                                isEs -> "Preservar álbumes continuos (Gapless)"
                                else -> "Preserve gapless album transitions"
                            },
                            subtitle = when {
                                isPt -> "Mantém faixas consecutivas do mesmo álbum sem sobreposição"
                                isEs -> "Mantiene pistas consecutivas del mismo álbum sin superposición"
                                else -> "Keep consecutive tracks from the same album playing seamlessly without overlap"
                            },
                            enabled = advancedConfig.preserveAlbumGapless,
                            onEnabledChanged = CrossfadeAdvancedSettings::setPreserveAlbumGapless,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_lucide_audio_lines_x),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.92f),
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = copy.silenceDetection,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                            ),
                        )
                    }
                    Text(
                        text = copy.silenceDetectionExplanation,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium),
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    )
                    Text(
                        text = "${silenceDb.toInt()} dB",
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    SteppedSlider(
                        selectedIndex = silenceStep,
                        stepCount = silenceStepCount,
                        onSelectedIndexChanged = { index ->
                            onSilenceThresholdChanged(
                                (CrossfadeSilencePolicy.MIN_LEVEL_DB + index * CrossfadeSilencePolicy.LEVEL_STEP_DB)
                                    .coerceIn(
                                        CrossfadeSilencePolicy.MIN_LEVEL_DB,
                                        CrossfadeSilencePolicy.MAX_LEVEL_DB,
                                    ),
                            )
                        },
                        modifier = Modifier.fillMaxWidth().testTag("crossfade_silence_slider"),
                    )
                }
            }
        }
    }
}

@Composable
private fun CrossfadeCurveVisualizerCard(
    curve: CrossfadeCurve,
    durationSeconds: Float,
    language: AppLanguage,
) {
    val primary = MaterialTheme.colorScheme.primary
    val onSurface = MaterialTheme.colorScheme.onSurface
    val surfaceVariant = MaterialTheme.colorScheme.surfaceVariant
    val isPt = language == AppLanguage.Portuguese
    val isEs = language == AppLanguage.Spanish
    val outLabel = when {
        isPt -> "Faixa atual"
        isEs -> "Pista actual"
        else -> "Outgoing"
    }
    val inLabel = when {
        isPt -> "Próxima"
        isEs -> "Siguiente"
        else -> "Incoming"
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(ElovaireRadii.card))
            .background(surfaceVariant.copy(alpha = 0.42f))
            .border(1.dp, onSurface.copy(alpha = 0.08f), RoundedCornerShape(ElovaireRadii.card))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = outLabel,
                style = MaterialTheme.typography.labelMedium,
                color = onSurface.copy(alpha = 0.65f),
            )
            Text(
                text = "${formatCrossfadeSeconds(durationSeconds, language)}s",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = primary,
            )
            Text(
                text = inLabel,
                style = MaterialTheme.typography.labelMedium,
                color = primary,
            )
        }
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(84.dp),
        ) {
            val w = size.width
            val h = size.height
            val padY = 6.dp.toPx()
            val usableH = (h - padY * 2f).coerceAtLeast(1f)
            val steps = 48

            // Subtle midline guide
            drawLine(
                color = onSurface.copy(alpha = 0.10f),
                start = Offset(0f, h / 2f),
                end = Offset(w, h / 2f),
                strokeWidth = 1.dp.toPx(),
            )

            val outPath = Path()
            val inPath = Path()
            val inFill = Path()
            for (i in 0..steps) {
                val t = i.toFloat() / steps.toFloat()
                val (outGain, inGain) = crossfadeEnvelope(t, curve)
                val x = t * w
                val outY = padY + (1f - outGain) * usableH
                val inY = padY + (1f - inGain) * usableH
                if (i == 0) {
                    outPath.moveTo(x, outY)
                    inPath.moveTo(x, inY)
                    inFill.moveTo(x, h)
                    inFill.lineTo(x, inY)
                } else {
                    outPath.lineTo(x, outY)
                    inPath.lineTo(x, inY)
                    inFill.lineTo(x, inY)
                }
            }
            inFill.lineTo(w, h)
            inFill.close()

            drawPath(
                path = inFill,
                brush = Brush.verticalGradient(
                    colors = listOf(primary.copy(alpha = 0.22f), primary.copy(alpha = 0.0f)),
                ),
            )
            drawPath(
                path = outPath,
                color = onSurface.copy(alpha = 0.55f),
                style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round),
            )
            drawPath(
                path = inPath,
                color = primary,
                style = Stroke(width = 2.8.dp.toPx(), cap = StrokeCap.Round),
            )
        }
    }
}

@Composable
private fun BoxWithCrossfadeTopBar(
    listState: androidx.compose.foundation.lazy.LazyListState,
    bottomPadding: Dp,
    onBack: () -> Unit,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        content()
        PinnedBackTopBar(
            title = settingsCopy(LocalAppLanguage.current).crossfadeTitle,
            onBack = onBack,
            modifier = Modifier.align(Alignment.TopCenter),
        )
        FastScrollbar(
            state = listState,
            topInset = topBarOccupiedHeight() + 8.dp,
            bottomInset = bottomPadding + buttonNavigationScrollBoost(),
        )
    }
}

internal fun formatCrossfadeSeconds(value: Float, language: AppLanguage): String =
    java.text.NumberFormat.getNumberInstance(language.appLocale()).apply {
        maximumFractionDigits = 3
        isGroupingUsed = false
    }.format(value)
