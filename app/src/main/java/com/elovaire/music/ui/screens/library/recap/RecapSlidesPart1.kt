package elovaire.music.droidbeauty.app.ui.screens.library.recap

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import elovaire.music.droidbeauty.app.R
import elovaire.music.droidbeauty.app.data.youtube.RecapHistoryStatus
import elovaire.music.droidbeauty.app.data.youtube.RecapReport
import elovaire.music.droidbeauty.app.domain.model.AppLanguage
import elovaire.music.droidbeauty.app.ui.interaction.elovaireClickable
import elovaire.music.droidbeauty.app.ui.theme.ElovaireRadii
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val StrongEaseOut = CubicBezierEasing(0.16f, 1f, 0.3f, 1f)
private val EncoreElectricYellow = Color(0xFFF2FF49)
private val EncoreCoralRed = Color(0xFFFF4545)
private val EncorePitchBlack = Color(0xFF08080A)
private val EncoreViolet = Color(0xFF8B2CF5)

/**
 * Screen 0 — Opening (Deezer Encore Poster)
 * Full-bleed vivid chromatic poster with glossy sculptural orbs, monumental stacked
 * "VERSO / ENCORE" display typography, and animated rotated year digits.
 */
@Composable
internal fun Slide00Opening(
    isActive: Boolean,
    report: RecapReport,
    copy: RecapCopy,
    palette: RecapSlidePalette,
    isSmallScreen: Boolean,
    reduceMotion: Boolean,
) {
    val yearDigits = remember(report.year) { report.year.toString().toList() }
    val orbExpand = remember { Animatable(0f) }
    val subtitleAlpha = remember { Animatable(0f) }

    LaunchedEffect(isActive, reduceMotion) {
        if (reduceMotion) {
            orbExpand.snapTo(1f)
            subtitleAlpha.snapTo(1f)
        } else if (isActive) {
            orbExpand.snapTo(0.25f)
            subtitleAlpha.snapTo(0f)
            launch { orbExpand.animateTo(1f, spring(dampingRatio = 0.70f, stiffness = 95f)) }
            launch {
                delay(560L)
                subtitleAlpha.animateTo(1f, tween(300, easing = LinearEasing))
            }
        }
    }

    val floatPhase = if (reduceMotion) {
        0f
    } else {
        rememberInfiniteTransition(label = "opening_orbs").animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 8000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "orb_phase",
        ).value
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.posterGround),
        contentAlignment = Alignment.Center,
    ) {
        // Glossy sculptural floating spheres around edges (inspired by Deezer poster)
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val p = orbExpand.value
            val orbSpecs = listOf(
                Triple(Offset(w * 0.08f, h * 0.24f + sin(floatPhase) * 14f), size.minDimension * 0.20f * p, 0.95f),
                Triple(Offset(w * 0.92f, h * 0.14f + cos(floatPhase) * 12f), size.minDimension * 0.15f * p, 0.85f),
                Triple(Offset(w * 0.90f, h * 0.44f - sin(floatPhase) * 12f), size.minDimension * 0.14f * p, 0.90f),
                Triple(Offset(w * 0.50f, h * 0.88f + cos(floatPhase) * 10f), size.minDimension * 0.24f * p, 0.92f),
            )
            val highlight = lerp(palette.posterGround, Color.White, 0.72f)
            val shadow = lerp(palette.posterGround, Color.Black, 0.55f)
            orbSpecs.forEach { (center, radius, alpha) ->
                if (radius > 2f) {
                    val lightOrigin = Offset(center.x - radius * 0.32f, center.y - radius * 0.34f)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(highlight.copy(alpha = alpha), palette.posterGround, shadow),
                            center = lightOrigin,
                            radius = radius * 1.35f,
                        ),
                        radius = radius,
                        center = center,
                    )
                    // Specular rim highlight
                    drawCircle(
                        color = Color.White.copy(alpha = 0.28f),
                        radius = radius,
                        center = center,
                        style = Stroke(width = 1.5.dp.toPx()),
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = copy.openingBrandTop,
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = recapGiantFontSize(68f, isSmallScreen),
                    lineHeight = recapGiantFontSize(62f, isSmallScreen),
                    fontWeight = FontWeight.Black,
                    letterSpacing = (-3).sp,
                ),
                color = Color.White,
                textAlign = TextAlign.Center,
            )
            Text(
                text = copy.openingBrandBottom,
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = recapGiantFontSize(74f, isSmallScreen),
                    lineHeight = recapGiantFontSize(68f, isSmallScreen),
                    fontWeight = FontWeight.Black,
                    letterSpacing = (-3).sp,
                ),
                color = Color.White,
                textAlign = TextAlign.Center,
            )

            Spacer(Modifier.height(6.dp))

            // Year digits entering one by one with rotation + spring
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                yearDigits.forEachIndexed { idx, ch ->
                    val digitAnim = remember(idx) { Animatable(0f) }
                    LaunchedEffect(isActive, reduceMotion) {
                        if (reduceMotion) {
                            digitAnim.snapTo(1f)
                        } else if (isActive) {
                            digitAnim.snapTo(0f)
                            delay(100L + idx * 90L)
                            digitAnim.animateTo(1f, RecapChoreography.coverSpring)
                        }
                    }
                    val t = digitAnim.value
                    val startAngle = if (idx % 2 == 0) -12f else 12f
                    Text(
                        text = ch.toString(),
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = recapGiantFontSize(96f, isSmallScreen),
                            lineHeight = recapGiantFontSize(92f, isSmallScreen),
                            fontWeight = FontWeight.Black,
                            letterSpacing = (-4).sp,
                            fontFeatureSettings = "tnum",
                        ),
                        color = palette.posterTintText,
                        modifier = Modifier.graphicsLayer {
                            alpha = t.coerceIn(0f, 1f)
                            scaleX = 0.72f + 0.28f * t
                            scaleY = 0.72f + 0.28f * t
                            rotationZ = startAngle * (1f - t)
                            translationY = (1f - t) * 36f
                        },
                    )
                }
            }

            Spacer(Modifier.height(18.dp))

            Text(
                text = copy.openingSubtitle,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    lineHeight = 24.sp,
                ),
                color = Color.White.copy(alpha = 0.90f),
                textAlign = TextAlign.Center,
                modifier = Modifier.graphicsLayer { alpha = subtitleAlpha.value },
            )

            if (report.historyStatus == RecapHistoryStatus.REDUCED) {
                Spacer(Modifier.height(22.dp))
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.graphicsLayer { alpha = subtitleAlpha.value },
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(ElovaireRadii.pill))
                            .background(EncorePitchBlack)
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = copy.reducedBadge.uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp,
                            ),
                            color = Color.White,
                        )
                    }
                    if (report.minutesNeededForFull > 0L) {
                        Text(
                            text = copy.reducedRemainingHours(report.minutesNeededForFull),
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.85f),
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Screen 1 — Total Listening Time + Second-Act Peak Day
 */
@Composable
internal fun Slide01TotalTime(
    isActive: Boolean,
    report: RecapReport,
    copy: RecapCopy,
    palette: RecapSlidePalette,
    language: AppLanguage,
    isSmallScreen: Boolean,
    reduceMotion: Boolean,
) {
    val countAnim = remember { Animatable(0f) }
    val scaleAnim = remember { Animatable(0.85f) }
    val supportAlpha = remember { Animatable(0f) }
    var showSecondAct by remember { mutableStateOf(false) }

    LaunchedEffect(isActive, report.totalMinutes, reduceMotion) {
        if (reduceMotion) {
            countAnim.snapTo(report.totalMinutes.toFloat())
            scaleAnim.snapTo(1f)
            supportAlpha.snapTo(1f)
            showSecondAct = true
        } else if (isActive) {
            countAnim.snapTo(0f)
            scaleAnim.snapTo(0.85f)
            supportAlpha.snapTo(0f)
            showSecondAct = false
            launch {
                countAnim.animateTo(
                    targetValue = report.totalMinutes.toFloat(),
                    animationSpec = tween(durationMillis = 1200, easing = StrongEaseOut),
                )
            }
            launch { scaleAnim.animateTo(1f, RecapChoreography.giantNumberSpring) }
            launch {
                delay(600L)
                supportAlpha.animateTo(1f, tween(300, easing = LinearEasing))
            }
            launch {
                delay(2000L)
                showSecondAct = true
            }
        }
    }

    val wavePhase = if (reduceMotion) {
        0.5f
    } else {
        rememberInfiniteTransition(label = "eq_wave").animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 5200, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "wave_phase",
        ).value
    }

    val wavePath = remember { Path() }
    val locale = remember(language) {
        when (language) {
            AppLanguage.Portuguese -> Locale.forLanguageTag("pt-BR")
            AppLanguage.Spanish -> Locale.forLanguageTag("es")
            AppLanguage.French -> Locale.forLanguageTag("fr")
            else -> Locale.ENGLISH
        }
    }
    val peakDayText = remember(report.peakDay, locale) {
        report.peakDay?.date?.format(DateTimeFormatter.ofPattern("d MMM", locale)) ?: ""
    }
    val fullDays = report.totalMinutes / (24L * 60L)
    val moviesEquivalent = (report.totalMinutes / 120L).coerceAtLeast(1L)

    Box(modifier = Modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stripes = 5
            val w = size.width
            val h = size.height
            for (i in 0 until stripes) {
                wavePath.reset()
                val baseY = h * (0.28f + i * 0.11f)
                val amp = (14f + i * 5f) * density
                val freq = 2.2f + i * 0.35f
                val step = w / 28f
                var x = 0f
                var first = true
                while (x <= w + step) {
                    val norm = x / w
                    val y = baseY + sin(norm * freq * PI.toFloat() + wavePhase + i * 0.8f) * amp
                    if (first) {
                        wavePath.moveTo(x, y)
                        first = false
                    } else {
                        wavePath.lineTo(x, y)
                    }
                    x += step
                }
                drawPath(
                    path = wavePath,
                    color = palette.vibrant.copy(alpha = 0.16f - i * 0.015f),
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round),
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.Center,
        ) {
            val formattedNumber = remember(countAnim.value.toLong()) {
                String.format(Locale.US, "%,d", countAnim.value.toLong()).replace(',', ' ')
            }
            val digitsLen = report.totalMinutes.toString().length
            val baseSp = when {
                digitsLen <= 3 -> 168f
                digitsLen == 4 -> 136f
                else -> 108f
            }
            Text(
                text = formattedNumber,
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = recapGiantFontSize(baseSp, isSmallScreen),
                    lineHeight = recapGiantFontSize(baseSp * 0.94f, isSmallScreen),
                    fontWeight = FontWeight.Black,
                    letterSpacing = (-4).sp,
                    fontFeatureSettings = "tnum",
                ),
                color = palette.onColor,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier
                    .offset(x = (-6).dp)
                    .graphicsLayer {
                        scaleX = scaleAnim.value
                        scaleY = scaleAnim.value
                    },
            )

            Text(
                text = copy.minutesUnit,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontSize = 32.sp,
                    fontWeight = FontWeight.ExtraBold,
                ),
                color = palette.vibrant,
            )

            Spacer(Modifier.height(16.dp))

            Text(
                text = copy.daysAndMoviesComparison(fullDays, moviesEquivalent),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Medium,
                    lineHeight = 26.sp,
                ),
                color = palette.onColor.copy(alpha = 0.85f),
                modifier = Modifier.graphicsLayer { alpha = supportAlpha.value },
            )

            Spacer(Modifier.height(32.dp))

            if (report.peakDay != null) {
                AnimatedVisibility(
                    visible = showSecondAct,
                    enter = if (reduceMotion) {
                        fadeIn(tween(150))
                    } else {
                        fadeIn(tween(420)) + slideInVertically(
                            initialOffsetY = { it / 2 },
                            animationSpec = spring(dampingRatio = 0.78f, stiffness = 260f),
                        )
                    },
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(EncoreElectricYellow)
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = peakDayText.uppercase(),
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontWeight = FontWeight.Black,
                                letterSpacing = (-0.5).sp,
                            ),
                            color = EncorePitchBlack,
                        )
                        Text(
                            text = copy.peakDayHighlight(peakDayText, report.peakDay.minutes),
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                lineHeight = 22.sp,
                            ),
                            color = EncorePitchBlack.copy(alpha = 0.82f),
                        )
                    }
                }
            }
        }
    }
}

/**
 * Screen 2 — Interactive Quiz on Pitch-Black Stage (Deezer Screen 5 aesthetic)
 */
@Composable
internal fun Slide02QuizNumberOne(
    isActive: Boolean,
    report: RecapReport,
    copy: RecapCopy,
    palette: RecapSlidePalette,
    reduceMotion: Boolean,
    onQuizAnswered: (wasCorrect: Boolean) -> Unit,
) {
    val quiz = report.quiz ?: return
    val haptic = LocalHapticFeedback.current
    var pickedIndex by remember(quiz) { mutableStateOf<Int?>(null) }
    val confettiProgress = remember { Animatable(0f) }

    val confettiParticles = remember {
        List(26) { i ->
            val angle = (i * 137.5f) * (PI.toFloat() / 180f)
            val speed = 0.45f + (i % 5) * 0.16f
            Triple(angle, speed, i % 3)
        }
    }

    LaunchedEffect(pickedIndex) {
        val picked = pickedIndex ?: return@LaunchedEffect
        val correct = picked == quiz.correctIndex
        haptic.performHapticFeedback(
            if (correct) HapticFeedbackType.LongPress else HapticFeedbackType.TextHandleMove,
        )
        if (correct && !reduceMotion) {
            confettiProgress.snapTo(0f)
            launch {
                confettiProgress.animateTo(1f, tween(durationMillis = 1200, easing = StrongEaseOut))
            }
        }
        onQuizAnswered(correct)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(EncorePitchBlack),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = copy.quizQuestion,
                style = MaterialTheme.typography.displaySmall.copy(
                    fontSize = 36.sp,
                    lineHeight = 40.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = (-1).sp,
                ),
                color = Color.White,
            )

            Spacer(Modifier.height(24.dp))

            val rows = remember(quiz.options) { quiz.options.chunked(2) }
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                rows.forEachIndexed { rowIdx, rowSongs ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        rowSongs.forEachIndexed { colIdx, song ->
                            val idx = rowIdx * 2 + colIdx
                            val isSelected = pickedIndex == idx
                            val isCorrect = idx == quiz.correctIndex
                            val answered = pickedIndex != null

                            val cardScale by animateFloatAsState(
                                targetValue = when {
                                    !answered -> 1f
                                    isCorrect -> 1.04f
                                    isSelected -> 0.96f
                                    else -> 0.92f
                                },
                                animationSpec = if (reduceMotion) tween(120) else RecapChoreography.coverSpring,
                                label = "quiz_card_scale_$idx",
                            )
                            val cardAlpha by animateFloatAsState(
                                targetValue = when {
                                    !answered -> 1f
                                    isCorrect -> 1f
                                    isSelected -> 0.55f
                                    else -> 0.25f
                                },
                                animationSpec = tween(if (reduceMotion) 120 else 320),
                                label = "quiz_card_alpha_$idx",
                            )
                            val borderColor = when {
                                answered && isCorrect -> EncoreElectricYellow
                                answered && isSelected -> EncoreCoralRed
                                else -> Color.White.copy(alpha = 0.14f)
                            }

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .graphicsLayer {
                                        scaleX = cardScale
                                        scaleY = cardScale
                                        alpha = cardAlpha
                                    }
                                    .clip(RoundedCornerShape(22.dp))
                                    .background(Color(0xFF16161B))
                                    .border(
                                        width = if (answered && isCorrect) 2.5.dp else 1.dp,
                                        color = borderColor,
                                        shape = RoundedCornerShape(22.dp),
                                    )
                                    .semantics {
                                        role = Role.Button
                                        selected = isSelected
                                        contentDescription = "${song.title} — ${song.artist}"
                                    }
                                    .elovaireClickable {
                                        if (pickedIndex == null) pickedIndex = idx
                                    }
                                    .padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Box(modifier = Modifier.fillMaxWidth().aspectRatio(1f)) {
                                    RecapCoverArt(
                                        uri = song.artUri,
                                        title = song.title,
                                        vibrant = palette.vibrant,
                                        dominant = palette.dominant,
                                        cornerRadius = 16.dp,
                                        showColoredShadow = answered && isCorrect,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                    if (answered && isCorrect) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(8.dp)
                                                .size(28.dp)
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(EncoreElectricYellow),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(
                                                painter = painterResource(id = R.drawable.ic_lucide_check),
                                                contentDescription = null,
                                                tint = EncorePitchBlack,
                                                modifier = Modifier.size(16.dp),
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = song.title,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = song.artist,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.70f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        if (rowSongs.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            AnimatedVisibility(visible = pickedIndex != null, enter = fadeIn(tween(220))) {
                val isCorrect = pickedIndex == quiz.correctIndex
                Text(
                    text = if (isCorrect) copy.quizCorrect else copy.quizWrong,
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black),
                    color = if (isCorrect) EncoreElectricYellow else EncoreCoralRed,
                )
            }
        }

        if (confettiProgress.value > 0f && confettiProgress.value < 1f) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val p = confettiProgress.value
                val cx = size.width / 2f
                val cy = size.height * 0.45f
                val maxDist = size.minDimension * 0.55f
                val alpha = (1f - p).coerceIn(0f, 1f) * 0.90f
                confettiParticles.forEach { (angle, speed, shapeType) ->
                    val dist = maxDist * speed * p
                    val x = cx + cos(angle) * dist
                    val y = cy + sin(angle) * dist + p * p * 180f
                    val color = when (shapeType) {
                        0 -> EncoreElectricYellow.copy(alpha = alpha)
                        1 -> palette.posterGround.copy(alpha = alpha)
                        else -> Color.White.copy(alpha = alpha)
                    }
                    rotate(degrees = p * 220f * speed, pivot = Offset(x, y)) {
                        when (shapeType) {
                            0 -> drawCircle(color = color, radius = 6.dp.toPx(), center = Offset(x, y))
                            1 -> drawRect(color = color, topLeft = Offset(x - 5.dp.toPx(), y - 5.dp.toPx()), size = Size(10.dp.toPx(), 10.dp.toPx()))
                            else -> drawRoundRect(color = color, topLeft = Offset(x - 8.dp.toPx(), y - 3.dp.toPx()), size = Size(16.dp.toPx(), 6.dp.toPx()))
                        }
                    }
                }
            }
        }
    }
}

/**
 * Screen 3 — #1 Song Reveal
 */
@Composable
internal fun Slide03NumberOneTrackReveal(
    isActive: Boolean,
    report: RecapReport,
    copy: RecapCopy,
    palette: RecapSlidePalette,
    isSmallScreen: Boolean,
    reduceMotion: Boolean,
) {
    val topTrack = report.topTracks.firstOrNull() ?: return
    val haptic = LocalHapticFeedback.current
    val coverAnim = remember { Animatable(0f) }
    val titleAnim = remember { Animatable(0f) }
    val playsAnim = remember { Animatable(0f) }

    LaunchedEffect(isActive, topTrack.song.id, reduceMotion) {
        if (isActive) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
        if (reduceMotion) {
            coverAnim.snapTo(1f)
            titleAnim.snapTo(1f)
            playsAnim.snapTo(topTrack.playCount.toFloat())
        } else if (isActive) {
            coverAnim.snapTo(0f)
            titleAnim.snapTo(0f)
            playsAnim.snapTo(0f)
            launch {
                delay(180L)
                coverAnim.animateTo(1f, RecapChoreography.coverSpring)
            }
            launch {
                delay(140L)
                titleAnim.animateTo(1f, RecapChoreography.titleSpring)
            }
            launch {
                delay(320L)
                playsAnim.animateTo(
                    targetValue = topTrack.playCount.toFloat(),
                    animationSpec = tween(1000, easing = StrongEaseOut),
                )
            }
        }
    }

    val pulse = if (reduceMotion) {
        0.5f
    } else {
        rememberInfiniteTransition(label = "soundwave_rings").animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 3600, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "ring_pulse",
        ).value
    }

    Box(modifier = Modifier.fillMaxSize()) {
        RecapBlurredHeroBackdrop(
            uri = topTrack.song.artUri,
            title = topTrack.song.title,
            dominant = palette.dominant,
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            val coverSize = if (isSmallScreen) 196.dp else 236.dp
            Box(
                modifier = Modifier.size(coverSize + 64.dp),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val baseR = coverSize.toPx() / 2f
                    for (i in 0..2) {
                        val phase = (pulse + i / 3f) % 1f
                        val r = baseR + phase * 68.dp.toPx()
                        val alpha = (1f - phase) * 0.44f
                        drawCircle(
                            color = palette.vibrant.copy(alpha = alpha),
                            radius = r,
                            center = center,
                            style = Stroke(width = 2.5.dp.toPx()),
                        )
                    }
                }

                val t = coverAnim.value
                RecapCoverArt(
                    uri = topTrack.song.artUri,
                    title = topTrack.song.title,
                    vibrant = palette.vibrant,
                    dominant = palette.dominant,
                    cornerRadius = 28.dp,
                    modifier = Modifier
                        .size(coverSize)
                        .graphicsLayer {
                            val s = 0.80f + 0.20f * t
                            scaleX = s
                            scaleY = s
                            rotationZ = 4f * (1f - t)
                            alpha = t.coerceIn(0f, 1f)
                        },
                )
            }

            Spacer(Modifier.height(22.dp))

            Text(
                text = topTrack.song.title,
                style = MaterialTheme.typography.displayMedium.copy(
                    fontSize = if (isSmallScreen) 36.sp else 44.sp,
                    lineHeight = if (isSmallScreen) 40.sp else 48.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = (-1).sp,
                ),
                color = palette.onColor,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.graphicsLayer {
                    translationY = (1f - titleAnim.value) * 32.dp.toPx()
                    alpha = titleAnim.value.coerceIn(0f, 1f)
                },
            )

            Spacer(Modifier.height(6.dp))

            Text(
                text = topTrack.song.artist,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Medium,
                ),
                color = palette.onColor.copy(alpha = 0.85f),
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            Spacer(Modifier.height(18.dp))

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(ElovaireRadii.pill))
                    .background(EncoreElectricYellow)
                    .padding(horizontal = 20.dp, vertical = 10.dp),
            ) {
                Text(
                    text = "${copy.numberOneLabel} • ${copy.playsCount(playsAnim.value.toInt().coerceAtLeast(1))}",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Black,
                        fontFeatureSettings = "tnum",
                    ),
                    color = EncorePitchBlack,
                )
            }
        }
    }
}

/**
 * Screen 4 — Top 5 Songs (Deezer Acid-Yellow Editorial Poster Style)
 * Full-bleed high-contrast yellow poster, huge display title, hairline-divided list
 * revealing 5th -> 1st with right-aligned play-count pills.
 */
@Composable
internal fun Slide04TopTracks(
    isActive: Boolean,
    report: RecapReport,
    copy: RecapCopy,
    palette: RecapSlidePalette,
    isSmallScreen: Boolean,
    reduceMotion: Boolean,
) {
    val tracks = report.topTracks.take(5)
    val total = tracks.size
    val headingAccent = remember(palette.posterGround) {
        lerp(palette.posterGround, Color(0xFFB535FF), 0.35f)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(EncoreElectricYellow)
            .padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = copy.topTracksTitle,
            style = MaterialTheme.typography.displayLarge.copy(
                fontSize = recapGiantFontSize(52f, isSmallScreen),
                lineHeight = recapGiantFontSize(50f, isSmallScreen),
                fontWeight = FontWeight.Black,
                letterSpacing = (-2).sp,
            ),
            color = headingAccent,
            maxLines = 1,
        )

        Spacer(Modifier.height(20.dp))

        Column {
            tracks.forEachIndexed { idx, item ->
                val reverseOrder = (total - 1 - idx).coerceAtLeast(0)
                val rowAnim = remember(idx, total) { Animatable(0f) }
                val coverPop = remember(idx, total) { Animatable(0f) }

                LaunchedEffect(isActive, reduceMotion, total) {
                    if (reduceMotion) {
                        rowAnim.snapTo(1f)
                        coverPop.snapTo(1f)
                    } else if (isActive) {
                        rowAnim.snapTo(0f)
                        coverPop.snapTo(0f)
                        val delayMs = 180L + reverseOrder * 380L + if (idx == 0) 200L else 0L
                        delay(delayMs)
                        launch { rowAnim.animateTo(1f, RecapChoreography.listItemSpring) }
                        launch {
                            delay(60L)
                            coverPop.animateTo(1f, RecapChoreography.coverSpring)
                        }
                    }
                }

                val isFirst = idx == 0
                val artSize = if (isFirst) 68.dp else 52.dp

                Column(
                    modifier = Modifier.graphicsLayer {
                        alpha = rowAnim.value.coerceIn(0f, 1f)
                        translationY = (1f - rowAnim.value) * 24.dp.toPx()
                    },
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(
                                if (isFirst) {
                                    Modifier
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(EncorePitchBlack)
                                        .padding(horizontal = 14.dp, vertical = 14.dp)
                                } else {
                                    Modifier.padding(vertical = 12.dp, horizontal = 4.dp)
                                },
                            ),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = "${idx + 1}",
                            style = MaterialTheme.typography.displaySmall.copy(
                                fontSize = if (isFirst) 44.sp else 32.sp,
                                fontWeight = FontWeight.Black,
                                fontFeatureSettings = "tnum",
                            ),
                            color = if (isFirst) EncoreElectricYellow else EncorePitchBlack,
                            modifier = Modifier
                                .width(if (isFirst) 34.dp else 28.dp)
                                .graphicsLayer {
                                    translationX = -(1f - rowAnim.value) * 24.dp.toPx()
                                },
                        )

                        RecapCoverArt(
                            uri = item.song.artUri,
                            title = item.song.title,
                            vibrant = palette.vibrant,
                            dominant = palette.dominant,
                            cornerRadius = 14.dp,
                            showColoredShadow = false,
                            modifier = Modifier
                                .size(artSize)
                                .graphicsLayer {
                                    val s = 0.72f + 0.28f * coverPop.value
                                    scaleX = s
                                    scaleY = s
                                },
                        )

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = item.song.title,
                                style = if (isFirst) {
                                    MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black)
                                } else {
                                    MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold)
                                },
                                color = if (isFirst) Color.White else EncorePitchBlack,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = item.song.artist,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                color = if (isFirst) Color.White.copy(alpha = 0.74f) else EncorePitchBlack.copy(alpha = 0.68f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(ElovaireRadii.pill))
                                .background(
                                    if (isFirst) EncoreElectricYellow
                                    else EncorePitchBlack.copy(alpha = 0.10f),
                                )
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                        ) {
                            Text(
                                text = "${item.playCount}×",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Black,
                                    fontFeatureSettings = "tnum",
                                ),
                                color = EncorePitchBlack,
                            )
                        }
                    }

                    if (!isFirst && idx < tracks.lastIndex) {
                        HorizontalDivider(
                            thickness = 1.dp,
                            color = EncorePitchBlack.copy(alpha = 0.16f),
                        )
                    } else if (isFirst) {
                        Spacer(Modifier.height(6.dp))
                    }
                }
            }
        }
    }
}

/**
 * Screen 5 — #1 Artist (Deezer Bento Color-Block Style on Pitch Black)
 * Centered artist portrait + bold artist name over an asymmetric 2-column grid of
 * vivid solid color blocks (Coral Red, Electric Yellow, Crisp White).
 */
@Composable
internal fun Slide05TopArtist(
    isActive: Boolean,
    report: RecapReport,
    copy: RecapCopy,
    palette: RecapSlidePalette,
    language: AppLanguage,
    isSmallScreen: Boolean,
    reduceMotion: Boolean,
) {
    val spotlight = report.topArtistSpotlight ?: return
    val headerAnim = remember { Animatable(0f) }
    val bentoAnim = remember { Animatable(0f) }

    LaunchedEffect(isActive, reduceMotion) {
        if (reduceMotion) {
            headerAnim.snapTo(1f)
            bentoAnim.snapTo(1f)
        } else if (isActive) {
            headerAnim.snapTo(0f)
            bentoAnim.snapTo(0f)
            launch {
                delay(120L)
                headerAnim.animateTo(1f, RecapChoreography.titleSpring)
            }
            launch {
                delay(360L)
                bentoAnim.animateTo(1f, RecapChoreography.coverSpring)
            }
        }
    }

    val locale = remember(language) {
        when (language) {
            AppLanguage.Portuguese -> Locale.forLanguageTag("pt-BR")
            AppLanguage.Spanish -> Locale.forLanguageTag("es")
            AppLanguage.French -> Locale.forLanguageTag("fr")
            else -> Locale.ENGLISH
        }
    }
    val firstHeardText = remember(spotlight.firstHeardAtMs, locale) {
        Instant.ofEpochMilli(spotlight.firstHeardAtMs)
            .atZone(ZoneId.systemDefault())
            .toLocalDate()
            .format(DateTimeFormatter.ofPattern("d MMM", locale))
    }
    val peakMonthShort = copy.monthShorts.getOrElse(spotlight.peakMonth - 1) { "${spotlight.peakMonth}" }
    val hours = spotlight.minutes / 60L
    val remMins = spotlight.minutes % 60L
    val durationFormatted = if (hours > 0L) "${hours}h\n${remMins}m" else "${spotlight.minutes}\nmin"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(EncorePitchBlack)
            .padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Artist portrait + header
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.graphicsLayer {
                alpha = headerAnim.value.coerceIn(0f, 1f)
                translationY = (1f - headerAnim.value) * 24.dp.toPx()
            },
        ) {
            RecapCoverArt(
                uri = spotlight.artUri,
                title = spotlight.artist,
                vibrant = palette.vibrant,
                dominant = palette.dominant,
                cornerRadius = 22.dp,
                showColoredShadow = false,
                modifier = Modifier.size(if (isSmallScreen) 92.dp else 112.dp),
            )
            Spacer(Modifier.height(14.dp))
            Text(
                text = copy.topArtistSubtitle(report.year),
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = Color.White.copy(alpha = 0.72f),
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = spotlight.artist,
                style = MaterialTheme.typography.displayMedium.copy(
                    fontSize = if (isSmallScreen) 34.sp else 42.sp,
                    lineHeight = if (isSmallScreen) 38.sp else 46.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = (-1.5).sp,
                ),
                color = Color.White,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Spacer(Modifier.height(24.dp))

        // Asymmetric Bento Grid of vivid solid color blocks
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
                .graphicsLayer {
                    val t = bentoAnim.value
                    alpha = t.coerceIn(0f, 1f)
                    scaleX = 0.92f + 0.08f * t
                    scaleY = 0.92f + 0.08f * t
                },
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Left tall Coral-Red card: Time spent together
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(22.dp))
                    .background(EncoreCoralRed)
                    .padding(18.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = copy.metricTimeTogether,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = Color.White.copy(alpha = 0.90f),
                )
                Spacer(Modifier.height(28.dp))
                Text(
                    text = durationFormatted,
                    style = MaterialTheme.typography.displayMedium.copy(
                        fontSize = if (isSmallScreen) 40.sp else 48.sp,
                        lineHeight = if (isSmallScreen) 40.sp else 48.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = (-2).sp,
                        fontFeatureSettings = "tnum",
                    ),
                    color = Color.White,
                )
            }

            // Right stacked cards: Peak Month (Electric Yellow) + Distinct Tracks / First Heard (Crisp White)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(EncoreElectricYellow)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = copy.metricPeakMonth,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = EncorePitchBlack.copy(alpha = 0.72f),
                    )
                    Text(
                        text = "$peakMonthShort ${report.year}",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = (-1).sp,
                        ),
                        color = EncorePitchBlack,
                        maxLines = 1,
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(Color(0xFFF6F6FA))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Column {
                        Text(
                            text = copy.metricDistinctTracks,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = EncorePitchBlack.copy(alpha = 0.65f),
                        )
                        Text(
                            text = "${spotlight.distinctTracksCount}",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontWeight = FontWeight.Black,
                                fontFeatureSettings = "tnum",
                            ),
                            color = EncorePitchBlack,
                        )
                    }
                    Column {
                        Text(
                            text = copy.metricFirstHeard,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = EncorePitchBlack.copy(alpha = 0.65f),
                        )
                        Text(
                            text = firstHeardText,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = EncoreViolet,
                        )
                    }
                }
            }
        }
    }
}
