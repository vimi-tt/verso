package elovaire.music.droidbeauty.app.ui.screens.library.recap

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import android.net.Uri
import android.os.Build
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.palette.graphics.Palette
import elovaire.music.droidbeauty.app.data.artwork.loadArtworkBitmapAwaitingAdmission
import elovaire.music.droidbeauty.app.ui.LocalBackendResourceTracker
import elovaire.music.droidbeauty.app.ui.components.ArtworkImage
import elovaire.music.droidbeauty.app.ui.components.contrastRatio
import elovaire.music.droidbeauty.app.ui.theme.BrandBlueDark
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal val RecapBaseDark = Color(0xFF0B0B0F)

internal enum class RecapSlideKind {
    OPENING,
    TOTAL_TIME,
    QUIZ_NUMBER_ONE,
    NUMBER_ONE_TRACK_REVEAL,
    TOP_TRACKS,
    TOP_ARTIST,
    TOP_ARTISTS,
    TOP_ALBUMS,
    GENRES,
    MONTHLY_EVOLUTION,
    MUSICAL_AGE,
    LISTENER_PROFILE,
    FINAL_SUMMARY,
}

internal data class RecapSlidePalette(
    val dominant: Color,
    val vibrant: Color,
    val onColor: Color,
    val bgTop: Color,
    val bgBottom: Color,
    val posterGround: Color,
    val posterTintText: Color,
)

internal object RecapChoreography {
    val giantNumberSpring = spring<Float>(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessLow,
    )
    val titleSpring = spring<Float>(
        dampingRatio = 0.78f,
        stiffness = Spring.StiffnessMediumLow,
    )
    val coverSpring = spring<Float>(
        dampingRatio = 0.58f,
        stiffness = Spring.StiffnessMediumLow,
    )
    val listItemSpring = spring<Float>(
        dampingRatio = 0.74f,
        stiffness = Spring.StiffnessMedium,
    )
    const val EXIT_DURATION_MS = 250
    const val COLOR_TRANSITION_MS = 600
}

internal fun recapGiantFontSize(baseSp: Float, isSmallScreen: Boolean): TextUnit {
    val adjusted = if (isSmallScreen) baseSp * 0.80f else baseSp
    return adjusted.sp
}

internal fun fallbackPaletteForSlide(kind: RecapSlideKind): RecapSlidePalette {
    val (dom, vib) = when (kind) {
        RecapSlideKind.OPENING -> Color(0xFF7B2AE8) to Color(0xFF9D4DFF)
        RecapSlideKind.TOTAL_TIME -> Color(0xFF0E4A6B) to Color(0xFF38BDF8)
        RecapSlideKind.QUIZ_NUMBER_ONE -> Color(0xFF1A102E) to Color(0xFFA78BFA)
        RecapSlideKind.NUMBER_ONE_TRACK_REVEAL -> Color(0xFF6B1A3C) to Color(0xFFFF4E79)
        RecapSlideKind.TOP_TRACKS -> Color(0xFF5C1A8C) to Color(0xFFEEFF41)
        RecapSlideKind.TOP_ARTIST -> Color(0xFF101014) to Color(0xFFFF4545)
        RecapSlideKind.TOP_ARTISTS -> Color(0xFF662244) to Color(0xFFFB7185)
        RecapSlideKind.TOP_ALBUMS -> Color(0xFF63420D) to Color(0xFFFBBF24)
        RecapSlideKind.GENRES -> Color(0xFF0E533F) to Color(0xFF34D399)
        RecapSlideKind.MONTHLY_EVOLUTION -> Color(0xFF0F4D44) to Color(0xFF2EE6A6)
        RecapSlideKind.MUSICAL_AGE -> Color(0xFF693B0E) to Color(0xFFFF9F1C)
        RecapSlideKind.LISTENER_PROFILE -> Color(0xFF2B2D7A) to Color(0xFF818CF8)
        RecapSlideKind.FINAL_SUMMARY -> Color(0xFF7B2AE8) to Color(0xFF9D4DFF)
    }
    return buildContrastSafePalette(dominant = dom, vibrant = vib)
}

internal fun buildContrastSafePalette(
    dominant: Color,
    vibrant: Color,
): RecapSlidePalette {
    // Background gradient: dominant darkened to 55% at top -> 90% darkened at bottom (toward #0B0B0F)
    var topBg = lerp(dominant, RecapBaseDark, 0.55f)
    var bottomBg = lerp(dominant, RecapBaseDark, 0.90f)

    // Choose onColor with >= 4.5:1 contrast; if failing, darken topBg in 10% steps until passing
    var onColor = Color(0xFFF8F8FC)
    var step = 0
    while (contrastRatio(onColor, topBg) < 4.5f && step < 8) {
        topBg = lerp(topBg, RecapBaseDark, 0.10f)
        bottomBg = lerp(bottomBg, RecapBaseDark, 0.10f)
        step++
    }
    if (contrastRatio(onColor, topBg) < 4.5f) {
        onColor = Color.White
    }

    // Ensure vibrant accent is legible against topBg (>= 4.5:1)
    var safeVibrant = vibrant
    val hsv = FloatArray(3)
    AndroidColor.colorToHSV(safeVibrant.toArgb(), hsv)
    if (hsv[1] < 0.12f) {
        safeVibrant = BrandBlueDark
        AndroidColor.colorToHSV(safeVibrant.toArgb(), hsv)
    }
    var vStep = 0
    while (contrastRatio(safeVibrant, topBg) < 4.5f && vStep < 10) {
        hsv[2] = (hsv[2] + 0.08f).coerceAtMost(0.98f)
        hsv[1] = (hsv[1] * 0.94f).coerceAtLeast(0.35f)
        safeVibrant = Color(AndroidColor.HSVToColor(hsv))
        vStep++
    }

    // Vivid full-bleed poster ground (Deezer Encore style) with guaranteed >= 4.5:1 contrast for crisp white text
    val posterHsv = FloatArray(3)
    AndroidColor.colorToHSV(vibrant.toArgb(), posterHsv)
    if (posterHsv[1] < 0.18f) {
        // Fallback electric Encore violet when artwork is near-grayscale
        AndroidColor.colorToHSV(Color(0xFF8B2CF5).toArgb(), posterHsv)
    } else {
        posterHsv[1] = posterHsv[1].coerceIn(0.72f, 0.90f)
        posterHsv[2] = posterHsv[2].coerceIn(0.68f, 0.90f)
    }
    var posterGround = Color(AndroidColor.HSVToColor(posterHsv))
    var pStep = 0
    while (contrastRatio(Color.White, posterGround) < 4.5f && pStep < 12) {
        posterHsv[2] = (posterHsv[2] - 0.06f).coerceAtLeast(0.28f)
        posterGround = Color(AndroidColor.HSVToColor(posterHsv))
        pStep++
    }
    val posterTintText = lerp(posterGround, Color.White, 0.44f)

    return RecapSlidePalette(
        dominant = dominant,
        vibrant = safeVibrant,
        onColor = onColor,
        bgTop = topBg,
        bgBottom = bottomBg,
        posterGround = posterGround,
        posterTintText = posterTintText,
    )
}

internal object RecapPaletteCache {
    private val cache = ConcurrentHashMap<String, RecapSlidePalette>()

    fun get(uri: Uri?): RecapSlidePalette? = uri?.toString()?.let { cache[it] }

    fun put(uri: Uri, palette: RecapSlidePalette) {
        cache[uri.toString()] = palette
    }

    fun extractFromBitmap(bitmap: Bitmap): RecapSlidePalette {
        val palette = Palette.from(bitmap).maximumColorCount(16).generate()
        val swatchesBySaturation = palette.swatches
            .sortedByDescending { swatch ->
                val hsv = swatch.hsl
                hsv[1] * (1f - kotlin.math.abs(hsv[2] - 0.5f))
            }

        val mostSaturated = swatchesBySaturation.firstOrNull()
        val dominantSwatch = palette.dominantSwatch ?: palette.darkMutedSwatch ?: mostSaturated

        val rawDominant = dominantSwatch?.rgb?.let(::Color) ?: Color(0xFF173B7A)
        val rawVibrant = if (mostSaturated != null && mostSaturated.hsl[1] >= 0.14f) {
            Color(mostSaturated.rgb)
        } else {
            // Near-gray cover: use Verso brand accent as vibrant
            BrandBlueDark
        }
        return buildContrastSafePalette(dominant = rawDominant, vibrant = rawVibrant)
    }
}

@Composable
internal fun rememberRecapSlidePalette(
    uri: Uri?,
    slideKind: RecapSlideKind,
): State<RecapSlidePalette> {
    val context = LocalContext.current
    val resourceTracker = LocalBackendResourceTracker.current
    val fallback = remember(slideKind) { fallbackPaletteForSlide(slideKind) }
    val cached = remember(uri) { RecapPaletteCache.get(uri) }

    return produceState(
        initialValue = cached ?: fallback,
        key1 = uri,
        key2 = slideKind,
    ) {
        if (uri == null || slideKind == RecapSlideKind.OPENING) {
            value = fallback
            return@produceState
        }
        RecapPaletteCache.get(uri)?.let {
            value = it
            return@produceState
        }
        val extracted = withContext(Dispatchers.IO) {
            runCatching {
                val bmp = loadArtworkBitmapAwaitingAdmission(
                    context = context,
                    uri = uri,
                    targetPx = 256,
                    resourceTracker = resourceTracker,
                )
                bmp?.let {
                    withContext(Dispatchers.Default) {
                        RecapPaletteCache.extractFromBitmap(it).also { pal ->
                            RecapPaletteCache.put(uri, pal)
                        }
                    }
                }
            }.getOrNull()
        }
        value = extracted ?: fallback
    }
}

internal suspend fun preloadRecapArtworkAndPalette(
    context: Context,
    uris: List<Uri?>,
) {
    withContext(Dispatchers.IO) {
        uris.filterNotNull().distinct().forEach { uri ->
            if (RecapPaletteCache.get(uri) == null) {
                runCatching {
                    val bmp = loadArtworkBitmapAwaitingAdmission(
                        context = context,
                        uri = uri,
                        targetPx = 256,
                    )
                    if (bmp != null) {
                        val pal = RecapPaletteCache.extractFromBitmap(bmp)
                        RecapPaletteCache.put(uri, pal)
                    }
                }
            }
        }
    }
}

/**
 * Cached 128x128 procedural monochrome grain tile (4% opacity film texture, 0 alloc per draw).
 */
private object RecapGrainCache {
    @Volatile
    private var tile: ImageBitmap? = null

    fun getOrCreate(): ImageBitmap {
        tile?.let { return it }
        val size = 128
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val pixels = IntArray(size * size)
        var seed = 0x5F3759DF
        for (i in pixels.indices) {
            seed = seed xor (seed shl 13)
            seed = seed xor (seed ushr 17)
            seed = seed xor (seed shl 5)
            val v = (seed and 0xFF)
            // Subtle 4% alpha grain
            pixels[i] = (0x0A shl 24) or (v shl 16) or (v shl 8) or v
        }
        bmp.setPixels(pixels, 0, size, 0, 0, size, size)
        return bmp.asImageBitmap().also { tile = it }
    }
}

/**
 * Animated organic background:
 * - #0B0B0F base + vertical dominant gradient (55% -> 90%)
 * - 4 large organic shapes (circles, pills, blobs) in vibrant at 25-40% alpha
 * - Slow continuous drift (20-40s), reacts to slide advance by shifting 120dp in direction
 * - Modifier.blur on Android 12+ (API 31+); soft radial-gradient fallback below API 31
 * - Subtle 4% film grain overlay
 */
@Composable
internal fun RecapAnimatedBackground(
    bgTop: Color,
    bgBottom: Color,
    vibrant: Color,
    slideIndex: Int,
    advanceDirection: Int,
    reduceMotion: Boolean,
    isPaused: Boolean,
    modifier: Modifier = Modifier,
) {
    // 120dp reactive parallax shift on slide transition
    val shiftPx = remember { Animatable(0f) }
    LaunchedEffect(slideIndex, reduceMotion) {
        if (!reduceMotion && advanceDirection != 0) {
            shiftPx.snapTo(advanceDirection * 120f)
            shiftPx.animateTo(
                targetValue = 0f,
                animationSpec = spring(dampingRatio = 0.82f, stiffness = 140f),
            )
        } else {
            shiftPx.snapTo(0f)
        }
    }

    val driftA: Float
    val driftB: Float
    if (reduceMotion) {
        driftA = 0.25f
        driftB = 0.65f
    } else {
        val infinite = rememberInfiniteTransition(label = "recap_bg_drift")
        driftA = infinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 26_000, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "drift_a",
        ).value
        driftB = infinite.animateFloat(
            initialValue = 1f,
            targetValue = 0f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 36_000, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "drift_b",
        ).value
    }

    val grainBrush = remember {
        ShaderBrush(ImageShader(RecapGrainCache.getOrCreate(), TileMode.Repeated, TileMode.Repeated))
    }
    val blobPath = remember { Path() }
    val supportsHardwareBlur = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(RecapBaseDark)
            .background(Brush.verticalGradient(listOf(bgTop, bgBottom))),
    ) {
        // Organic shapes layer (max 4 shapes, 0 allocations inside draw)
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (supportsHardwareBlur && !reduceMotion) {
                        Modifier.blur(56.dp)
                    } else {
                        Modifier
                    },
                ),
        ) {
            if (size.minDimension <= 1f) return@Canvas
            val w = size.width
            val h = size.height
            val dx = shiftPx.value * density
            val phase = (slideIndex % 5) * 0.14f

            // Shape 1: Top-left organic circle
            val c1 = Offset(
                x = w * (0.18f + 0.34f * driftA + phase * 0.4f) + dx,
                y = h * (0.18f + 0.12f * driftB),
            )
            val r1 = size.minDimension * 0.48f
            if (supportsHardwareBlur && !reduceMotion) {
                drawCircle(color = vibrant.copy(alpha = 0.32f), radius = r1, center = c1)
            } else {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(vibrant.copy(alpha = 0.36f), vibrant.copy(alpha = 0.12f), Color.Transparent),
                        center = c1,
                        radius = r1 * 1.35f,
                    ),
                    radius = r1 * 1.35f,
                    center = c1,
                )
            }

            // Shape 2: Bottom-right rotating pill
            val c2 = Offset(
                x = w * (0.82f - 0.28f * driftB) + dx * 0.8f,
                y = h * (0.76f - 0.14f * driftA),
            )
            val pillW = size.minDimension * 0.65f
            val pillH = size.minDimension * 0.32f
            if (supportsHardwareBlur && !reduceMotion) {
                rotate(degrees = -22f + driftA * 28f, pivot = c2) {
                    drawRoundRect(
                        color = vibrant.copy(alpha = 0.28f),
                        topLeft = Offset(c2.x - pillW / 2f, c2.y - pillH / 2f),
                        size = Size(pillW, pillH),
                        cornerRadius = CornerRadius(pillH / 2f, pillH / 2f),
                    )
                }
            } else {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(vibrant.copy(alpha = 0.28f), Color.Transparent),
                        center = c2,
                        radius = pillW * 0.8f,
                    ),
                    radius = pillW * 0.8f,
                    center = c2,
                )
            }

            // Shape 3: Mid-right organic blob (reused Path, 0 alloc)
            val c3 = Offset(
                x = w * (0.75f - 0.22f * driftA) + dx * 0.6f,
                y = h * (0.38f + 0.16f * driftB),
            )
            val blobR = size.minDimension * 0.30f
            blobPath.reset()
            val pts = 6
            for (i in 0 until pts) {
                val angle = (i.toFloat() / pts) * (2f * PI.toFloat()) + driftB * 1.2f
                val wobble = 1f + 0.18f * sin(angle * 2f + driftA * 3f)
                val px = c3.x + cos(angle) * blobR * wobble
                val py = c3.y + sin(angle) * blobR * wobble
                if (i == 0) blobPath.moveTo(px, py) else blobPath.lineTo(px, py)
            }
            blobPath.close()
            if (supportsHardwareBlur && !reduceMotion) {
                drawPath(path = blobPath, color = vibrant.copy(alpha = 0.26f))
            } else {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(vibrant.copy(alpha = 0.22f), Color.Transparent),
                        center = c3,
                        radius = blobR * 1.4f,
                    ),
                    radius = blobR * 1.4f,
                    center = c3,
                )
            }

            // Shape 4: Subtle lower-left anchor glow
            val c4 = Offset(
                x = w * (0.14f + 0.18f * driftB) + dx * 0.5f,
                y = h * (0.86f - 0.10f * driftA),
            )
            val r4 = size.minDimension * 0.36f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(bgTop.copy(alpha = 0.35f), Color.Transparent),
                    center = c4,
                    radius = r4,
                ),
                radius = r4,
                center = c4,
            )
        }

        // Film grain overlay (4% opacity)
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(brush = grainBrush)
        }
    }
}

/**
 * Enlarged, blurred, darkened cover backdrop for #1 Track and #1 Artist screens.
 */
@Composable
internal fun RecapBlurredHeroBackdrop(
    uri: Uri?,
    title: String,
    dominant: Color,
    modifier: Modifier = Modifier,
) {
    if (uri == null) return
    Box(modifier = modifier.fillMaxSize()) {
        ArtworkImage(
            uri = uri,
            title = title,
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        Modifier.blur(48.dp)
                    } else {
                        Modifier
                    },
                )
                .alpha(0.32f),
            cornerRadius = 0.dp,
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to dominant.copy(alpha = 0.35f),
                        0.5f to RecapBaseDark.copy(alpha = 0.62f),
                        1f to RecapBaseDark.copy(alpha = 0.92f),
                    ),
                ),
        )
    }
}

/**
 * Cover artwork with:
 * - 20dp (list) or 28dp (protagonist) rounded corners
 * - Vibrant colored shadow (35% alpha, 40dp radius, 16dp y-offset)
 * - Clean initial-over-gradient placeholder when artUri is null
 */
@Composable
internal fun RecapCoverArt(
    uri: Uri?,
    title: String,
    vibrant: Color,
    dominant: Color,
    cornerRadius: Dp,
    modifier: Modifier = Modifier,
    circular: Boolean = false,
    showColoredShadow: Boolean = true,
) {
    val initial = remember(title) {
        title.trim().firstOrNull { it.isLetterOrDigit() }?.uppercaseChar()?.toString() ?: "V"
    }
    val shape = if (circular) CircleShape else RoundedCornerShape(cornerRadius)

    Box(
        modifier = modifier
            .then(
                if (showColoredShadow) {
                    Modifier.drawBehind {
                        val shadowRadius = (size.maxDimension * 0.62f) + 20.dp.toPx()
                        if (shadowRadius <= 1f) return@drawBehind
                        val shadowCenter = Offset(size.width / 2f, size.height / 2f + 16.dp.toPx())
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    vibrant.copy(alpha = 0.35f),
                                    vibrant.copy(alpha = 0.12f),
                                    Color.Transparent,
                                ),
                                center = shadowCenter,
                                radius = shadowRadius,
                            ),
                            radius = shadowRadius,
                            center = shadowCenter,
                        )
                    }
                } else {
                    Modifier
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (uri != null) {
            ArtworkImage(
                uri = uri,
                title = title,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(shape),
                cornerRadius = if (circular) 999.dp else cornerRadius,
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(shape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                vibrant.copy(alpha = 0.85f),
                                lerp(dominant, RecapBaseDark, 0.35f),
                            ),
                        ),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = initial,
                    style = MaterialTheme.typography.displayMedium.copy(
                        fontWeight = FontWeight.Black,
                    ),
                    color = if (vibrant.luminance() > 0.55f) RecapBaseDark else Color.White,
                )
            }
        }
    }
}
