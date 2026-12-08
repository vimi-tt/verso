package elovaire.music.droidbeauty.app.ui.screens.library.recap

import android.os.Build
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import elovaire.music.droidbeauty.app.R
import elovaire.music.droidbeauty.app.data.youtube.RecapListenerArchetype
import elovaire.music.droidbeauty.app.data.youtube.RecapRankedArtist
import elovaire.music.droidbeauty.app.data.youtube.RecapReport
import elovaire.music.droidbeauty.app.ui.components.ArtworkImage
import elovaire.music.droidbeauty.app.ui.interaction.elovaireClickable
import elovaire.music.droidbeauty.app.ui.theme.ElovaireRadii
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val StrongOutEasing = CubicBezierEasing(0.16f, 1f, 0.3f, 1f)

/**
 * Screen 6 — Top 5 Artists (Podium Layout)
 * #1 centered & largest, #2 & #3 flanking smaller on sides, #4 & #5 in row below.
 * Circular images with vibrant ring, revealed in cascade from 5th to 1st.
 */
@Composable
internal fun Slide06TopArtists(
    isActive: Boolean,
    report: RecapReport,
    copy: RecapCopy,
    palette: RecapSlidePalette,
    isSmallScreen: Boolean,
    reduceMotion: Boolean,
) {
    val artists = report.topArtists.take(5)
    val total = artists.size
    val anims = remember(total) { List(5) { Animatable(0f) } }

    LaunchedEffect(isActive, reduceMotion, total) {
        if (reduceMotion) {
            anims.forEach { it.snapTo(1f) }
        } else if (isActive) {
            anims.forEach { it.snapTo(0f) }
            // Cascade from 5th (index 4) up to 1st (index 0)
            for (rankIdx in (total - 1) downTo 0) {
                val step = (total - 1) - rankIdx
                launch {
                    delay(180L + step * 360L + if (rankIdx == 0) 220L else 0L)
                    anims[rankIdx].animateTo(1f, RecapChoreography.coverSpring)
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = copy.topArtistsTitle,
            style = MaterialTheme.typography.displaySmall.copy(
                fontSize = if (isSmallScreen) 34.sp else 40.sp,
                fontWeight = FontWeight.ExtraBold,
            ),
            color = palette.onColor,
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(28.dp))

        // Top podium row: #2 (left) — #1 (center elevated) — #3 (right)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.Bottom,
        ) {
            // #2
            artists.getOrNull(1)?.let { artist ->
                PodiumArtistNode(
                    rank = 2,
                    artist = artist,
                    avatarSize = if (isSmallScreen) 76.dp else 88.dp,
                    progress = anims[1].value,
                    palette = palette,
                    isLead = false,
                    modifier = Modifier.weight(1f).padding(bottom = 8.dp),
                )
            } ?: Spacer(Modifier.weight(1f))

            // #1
            artists.getOrNull(0)?.let { artist ->
                PodiumArtistNode(
                    rank = 1,
                    artist = artist,
                    avatarSize = if (isSmallScreen) 108.dp else 128.dp,
                    progress = anims[0].value,
                    palette = palette,
                    isLead = true,
                    modifier = Modifier.weight(1.25f).padding(bottom = 28.dp),
                )
            }

            // #3
            artists.getOrNull(2)?.let { artist ->
                PodiumArtistNode(
                    rank = 3,
                    artist = artist,
                    avatarSize = if (isSmallScreen) 72.dp else 82.dp,
                    progress = anims[2].value,
                    palette = palette,
                    isLead = false,
                    modifier = Modifier.weight(1f),
                )
            } ?: Spacer(Modifier.weight(1f))
        }

        Spacer(Modifier.height(24.dp))

        // Lower row: #4 & #5
        if (artists.size > 3) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                artists.drop(3).forEachIndexed { subIdx, artist ->
                    val idx = subIdx + 3
                    val t = anims[idx].value
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .graphicsLayer {
                                alpha = t.coerceIn(0f, 1f)
                                translationY = (1f - t) * 28.dp.toPx()
                            }
                            .clip(RoundedCornerShape(20.dp))
                            .background(palette.onColor.copy(alpha = 0.08f))
                            .border(1.dp, palette.onColor.copy(alpha = 0.12f), RoundedCornerShape(20.dp))
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(contentAlignment = Alignment.BottomEnd) {
                            RecapCoverArt(
                                uri = artist.artUri,
                                title = artist.artist,
                                vibrant = palette.vibrant,
                                dominant = palette.dominant,
                                cornerRadius = 999.dp,
                                circular = true,
                                showColoredShadow = false,
                                modifier = Modifier
                                    .size(48.dp)
                                    .border(1.5.dp, palette.vibrant.copy(alpha = 0.7f), CircleShape),
                            )
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(palette.vibrant),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "${idx + 1}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                                    color = RecapBaseDark,
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = artist.artist,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = palette.onColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${artist.minutes} min",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.vibrant,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PodiumArtistNode(
    rank: Int,
    artist: RecapRankedArtist,
    avatarSize: Dp,
    progress: Float,
    palette: RecapSlidePalette,
    isLead: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.graphicsLayer {
            alpha = progress.coerceIn(0f, 1f)
            val s = 0.72f + 0.28f * progress
            scaleX = s
            scaleY = s
            translationY = (1f - progress) * 32.dp.toPx()
        },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(contentAlignment = Alignment.BottomCenter) {
            RecapCoverArt(
                uri = artist.artUri,
                title = artist.artist,
                vibrant = palette.vibrant,
                dominant = palette.dominant,
                cornerRadius = 999.dp,
                circular = true,
                showColoredShadow = isLead,
                modifier = Modifier
                    .size(avatarSize)
                    .border(
                        width = if (isLead) 3.dp else 2.dp,
                        color = if (isLead) palette.vibrant else palette.vibrant.copy(alpha = 0.7f),
                        shape = CircleShape,
                    ),
            )
            Box(
                modifier = Modifier
                    .offset(y = 8.dp)
                    .clip(RoundedCornerShape(ElovaireRadii.pill))
                    .background(palette.vibrant)
                    .padding(horizontal = 10.dp, vertical = 2.dp),
            ) {
                Text(
                    text = "#$rank",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Black,
                        fontFeatureSettings = "tnum",
                    ),
                    color = RecapBaseDark,
                )
            }
        }

        Spacer(Modifier.height(4.dp))

        Text(
            text = artist.artist,
            style = if (isLead) {
                MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold)
            } else {
                MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
            },
            color = palette.onColor,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = "${artist.minutes} min",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = palette.vibrant,
        )
    }
}

/**
 * Screen 7 — Top 5 Albums
 * Starts as a fanned stack (-12° to +12° with #1 in front).
 * On tap or after 3 seconds, smoothly opens into a detailed list showing distinct tracks heard.
 */
@Composable
internal fun Slide07TopAlbums(
    isActive: Boolean,
    report: RecapReport,
    copy: RecapCopy,
    palette: RecapSlidePalette,
    isSmallScreen: Boolean,
    reduceMotion: Boolean,
) {
    val albums = report.topAlbums.take(5)
    var isExpanded by remember(isActive) { mutableStateOf(reduceMotion) }

    LaunchedEffect(isActive, reduceMotion) {
        if (reduceMotion) {
            isExpanded = true
        } else if (isActive) {
            isExpanded = false
            delay(3000L)
            isExpanded = true
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = copy.topAlbumsTitle,
            style = MaterialTheme.typography.displaySmall.copy(
                fontSize = if (isSmallScreen) 34.sp else 40.sp,
                fontWeight = FontWeight.ExtraBold,
            ),
            color = palette.onColor,
        )

        Spacer(Modifier.height(22.dp))

        AnimatedContent(
            targetState = isExpanded,
            transitionSpec = {
                (fadeIn(tween(360)) + scaleIn(initialScale = 0.94f, animationSpec = spring(dampingRatio = 0.8f)))
                    .togetherWith(fadeOut(tween(220)))
            },
            label = "albums_fan_to_list",
        ) { expanded ->
            if (!expanded) {
                // Fanned cover stack (-12° to +12°, #1 on top)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .elovaireClickable { isExpanded = true },
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(270.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        val fanAngles = listOf(0f, -7f, 7f, -12f, 12f)
                        val fanOffsetsX = listOf(0f, -34f, 34f, -64f, 64f)
                        val fanOffsetsY = listOf(0f, 10f, 10f, 22f, 22f)

                        // Draw from back (#5) to front (#1)
                        for (idx in (albums.size - 1) downTo 0) {
                            val album = albums[idx]
                            val angle = fanAngles.getOrElse(idx) { 0f }
                            val dx = fanOffsetsX.getOrElse(idx) { 0f }
                            val dy = fanOffsetsY.getOrElse(idx) { 0f }
                            val sizeDp = if (idx == 0) 204.dp else (188 - idx * 8).dp

                            RecapCoverArt(
                                uri = album.artUri,
                                title = album.album,
                                vibrant = palette.vibrant,
                                dominant = palette.dominant,
                                cornerRadius = if (idx == 0) 28.dp else 20.dp,
                                showColoredShadow = idx == 0,
                                modifier = Modifier
                                    .size(sizeDp)
                                    .zIndex((albums.size - idx).toFloat())
                                    .graphicsLayer {
                                        rotationZ = angle
                                        translationX = dx.dp.toPx()
                                        translationY = dy.dp.toPx()
                                    }
                                    .border(
                                        width = if (idx == 0) 1.5.dp else 1.dp,
                                        color = palette.onColor.copy(alpha = if (idx == 0) 0.4f else 0.16f),
                                        shape = RoundedCornerShape(if (idx == 0) 28.dp else 20.dp),
                                    ),
                            )
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    albums.firstOrNull()?.let { lead ->
                        Text(
                            text = lead.album,
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = palette.onColor,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "${lead.artist} • ${copy.albumDistinctTracks(lead.distinctTracksCount)}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.vibrant,
                            textAlign = TextAlign.Center,
                        )
                    }

                    Spacer(Modifier.height(14.dp))

                    Text(
                        text = copy.albumsTapHint,
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.onColor.copy(alpha = 0.6f),
                    )
                }
            } else {
                // Expanded ranked list
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    albums.forEachIndexed { idx, album ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .background(
                                    if (idx == 0) palette.vibrant.copy(alpha = 0.16f)
                                    else palette.onColor.copy(alpha = 0.06f),
                                )
                                .border(
                                    width = if (idx == 0) 1.2.dp else 0.dp,
                                    color = if (idx == 0) palette.vibrant.copy(alpha = 0.55f) else Color.Transparent,
                                    shape = RoundedCornerShape(20.dp),
                                )
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Text(
                                text = "${idx + 1}",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontWeight = FontWeight.Black,
                                    fontFeatureSettings = "tnum",
                                ),
                                color = palette.vibrant,
                                modifier = Modifier.width(28.dp),
                            )
                            RecapCoverArt(
                                uri = album.artUri,
                                title = album.album,
                                vibrant = palette.vibrant,
                                dominant = palette.dominant,
                                cornerRadius = 16.dp,
                                showColoredShadow = false,
                                modifier = Modifier.size(56.dp),
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = album.album,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = palette.onColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = album.artist,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.onColor.copy(alpha = 0.72f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = copy.albumDistinctTracks(album.distinctTracksCount),
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = palette.vibrant,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Screen 8 — Genres (Conditional: >= 70% plays have genre)
 * Proportional floating bubbles, largest centered with top genre name,
 * and headline "Você viveu de [gênero]".
 */
@Composable
internal fun Slide08Genres(
    isActive: Boolean,
    report: RecapReport,
    copy: RecapCopy,
    palette: RecapSlidePalette,
    isSmallScreen: Boolean,
    reduceMotion: Boolean,
) {
    val genres = report.genres.take(5)
    val leadGenre = genres.firstOrNull() ?: return

    val entryAnim = remember { Animatable(0f) }
    LaunchedEffect(isActive, reduceMotion) {
        if (reduceMotion) {
            entryAnim.snapTo(1f)
        } else if (isActive) {
            entryAnim.snapTo(0f)
            entryAnim.animateTo(1f, RecapChoreography.coverSpring)
        }
    }

    val floatPhase = if (reduceMotion) {
        0f
    } else {
        rememberInfiniteTransition(label = "genre_bubbles").animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 7000, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "bubble_float",
        ).value
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = copy.genresLeadLine(leadGenre.genre),
            style = MaterialTheme.typography.displaySmall.copy(
                fontSize = if (isSmallScreen) 32.sp else 38.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = (-1).sp,
            ),
            color = palette.onColor,
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(24.dp))

        // Floating proportional bubbles cluster
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(310.dp),
            contentAlignment = Alignment.Center,
        ) {
            val offsets = listOf(
                0f to 0f,
                -96f to -78f,
                98f to -64f,
                -86f to 88f,
                94f to 84f,
            )
            val sizes = listOf(154.dp, 98.dp, 90.dp, 82.dp, 76.dp)

            genres.forEachIndexed { idx, genre ->
                val (bx, by) = offsets.getOrElse(idx) { 0f to 0f }
                val bubbleSize = sizes.getOrElse(idx) { 74.dp }
                val isLead = idx == 0
                val bobY = if (reduceMotion) 0f else sin(floatPhase + idx * 1.4f) * (if (isLead) 6f else 9f)
                val bobX = if (reduceMotion) 0f else cos(floatPhase * 0.8f + idx) * 4f
                val t = entryAnim.value

                Box(
                    modifier = Modifier
                        .size(bubbleSize)
                        .graphicsLayer {
                            val s = (0.6f + 0.4f * t).coerceIn(0f, 1.15f)
                            scaleX = s
                            scaleY = s
                            alpha = t.coerceIn(0f, 1f)
                            translationX = (bx + bobX).dp.toPx()
                            translationY = (by + bobY).dp.toPx()
                        }
                        .clip(CircleShape)
                        .background(
                            if (isLead) {
                                Brush.radialGradient(
                                    listOf(palette.vibrant, palette.vibrant.copy(alpha = 0.72f)),
                                )
                            } else {
                                Brush.radialGradient(
                                    listOf(
                                        palette.vibrant.copy(alpha = 0.34f),
                                        palette.onColor.copy(alpha = 0.12f),
                                    ),
                                )
                            },
                        )
                        .border(
                            width = if (isLead) 2.dp else 1.dp,
                            color = if (isLead) palette.onColor.copy(alpha = 0.45f) else palette.vibrant.copy(alpha = 0.45f),
                            shape = CircleShape,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(8.dp),
                    ) {
                        Text(
                            text = genre.genre,
                            style = if (isLead) {
                                MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black)
                            } else {
                                MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                            },
                            color = if (isLead && palette.vibrant.luminance() > 0.5f) RecapBaseDark else palette.onColor,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "${genre.sharePercent}%",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Black,
                                fontFeatureSettings = "tnum",
                            ),
                            color = if (isLead && palette.vibrant.luminance() > 0.5f) {
                                RecapBaseDark.copy(alpha = 0.78f)
                            } else {
                                palette.onColor.copy(alpha = 0.85f)
                            },
                        )
                    }
                }
            }
        }
    }
}

/**
 * Screen 9 — Monthly Evolution
 * Cascading monthly bars (Jan..Nov), peak month highlighted in vibrant (others at 35%)
 * with floating label and miniature monthly top-track cover perched above bars.
 */
@Composable
internal fun Slide09MonthlyEvolution(
    isActive: Boolean,
    report: RecapReport,
    copy: RecapCopy,
    palette: RecapSlidePalette,
    isSmallScreen: Boolean,
    reduceMotion: Boolean,
) {
    val points = report.monthlyEvolution
    val maxMin = points.maxOfOrNull { it.minutes }?.coerceAtLeast(1L) ?: 1L
    val peakMonth = points.maxByOrNull { it.minutes }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = copy.monthlyTitle,
            style = MaterialTheme.typography.displaySmall.copy(
                fontSize = if (isSmallScreen) 34.sp else 40.sp,
                fontWeight = FontWeight.ExtraBold,
            ),
            color = palette.onColor,
        )

        if (peakMonth != null && peakMonth.minutes > 0L) {
            Spacer(Modifier.height(10.dp))
            val peakShort = copy.monthShorts.getOrElse(peakMonth.month - 1) { "${peakMonth.month}" }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(ElovaireRadii.pill))
                    .background(palette.vibrant.copy(alpha = 0.18f))
                    .border(1.dp, palette.vibrant.copy(alpha = 0.5f), RoundedCornerShape(ElovaireRadii.pill))
                    .padding(horizontal = 14.dp, vertical = 6.dp),
            ) {
                Text(
                    text = copy.monthlyPeakLabel(peakShort, peakMonth.minutes),
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Black,
                        fontFeatureSettings = "tnum",
                    ),
                    color = palette.vibrant,
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
                .clip(RoundedCornerShape(26.dp))
                .background(palette.onColor.copy(alpha = 0.06f))
                .border(1.dp, palette.onColor.copy(alpha = 0.12f), RoundedCornerShape(26.dp))
                .padding(horizontal = 12.dp, vertical = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            points.forEachIndexed { idx, pt ->
                val barAnim = remember(idx) { Animatable(0f) }
                LaunchedEffect(isActive, reduceMotion) {
                    if (reduceMotion) {
                        barAnim.snapTo(1f)
                    } else if (isActive) {
                        barAnim.snapTo(0f)
                        delay(120L + idx * 55L)
                        barAnim.animateTo(1f, RecapChoreography.listItemSpring)
                    }
                }

                val isPeak = peakMonth != null && pt.month == peakMonth.month && pt.minutes > 0L
                val ratio = (pt.minutes.toFloat() / maxMin).coerceIn(0.06f, 1f)

                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom,
                ) {
                    // Miniature cover above bar if available (or peak dot)
                    if (pt.topTrackArtUri != null && pt.minutes > 0L) {
                        RecapCoverArt(
                            uri = pt.topTrackArtUri,
                            title = pt.topTrackTitle.orEmpty(),
                            vibrant = palette.vibrant,
                            dominant = palette.dominant,
                            cornerRadius = 6.dp,
                            showColoredShadow = false,
                            modifier = Modifier
                                .size(if (isPeak) 24.dp else 18.dp)
                                .graphicsLayer { alpha = barAnim.value.coerceIn(0f, 1f) },
                        )
                        Spacer(Modifier.height(6.dp))
                    } else if (isPeak) {
                        Text(
                            text = "${pt.minutes}m",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Black,
                                fontFeatureSettings = "tnum",
                            ),
                            color = palette.vibrant,
                            maxLines = 1,
                        )
                        Spacer(Modifier.height(4.dp))
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.76f)
                            .fillMaxHeight((ratio * 0.72f * barAnim.value).coerceIn(0.04f, 0.88f))
                            .clip(RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp, bottomStart = 4.dp, bottomEnd = 4.dp))
                            .background(
                                if (isPeak) palette.vibrant
                                else palette.onColor.copy(alpha = 0.35f),
                            ),
                    )

                    Spacer(Modifier.height(8.dp))

                    Text(
                        text = copy.monthShorts.getOrElse(pt.month - 1) { "" }.take(1),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (isPeak) FontWeight.Black else FontWeight.Medium,
                        ),
                        color = if (isPeak) palette.vibrant else palette.onColor.copy(alpha = 0.65f),
                    )
                }
            }
        }
    }
}

/**
 * Screen 10 — Musical Age
 * Giant 200-220sp age number, decade dot chart with predominant decade highlighted,
 * and transparent weighted-median explanation.
 */
@Composable
internal fun Slide10MusicalAge(
    isActive: Boolean,
    report: RecapReport,
    copy: RecapCopy,
    palette: RecapSlidePalette,
    isSmallScreen: Boolean,
    reduceMotion: Boolean,
) {
    val age = report.musicalAge ?: return
    val ageCount = remember { Animatable(0f) }
    val scaleAnim = remember { Animatable(0.85f) }

    LaunchedEffect(isActive, age.estimatedAgeYears, reduceMotion) {
        if (reduceMotion) {
            ageCount.snapTo(age.estimatedAgeYears.toFloat())
            scaleAnim.snapTo(1f)
        } else if (isActive) {
            ageCount.snapTo(0f)
            scaleAnim.snapTo(0.85f)
            launch {
                ageCount.animateTo(
                    targetValue = age.estimatedAgeYears.toFloat(),
                    animationSpec = tween(1200, easing = StrongOutEasing),
                )
            }
            launch {
                scaleAnim.animateTo(1f, RecapChoreography.giantNumberSpring)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = copy.musicalAgeTitle,
            style = MaterialTheme.typography.headlineMedium.copy(
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
            ),
            color = palette.vibrant,
        )

        Spacer(Modifier.height(4.dp))

        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = "${ageCount.value.toInt()}",
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = recapGiantFontSize(188f, isSmallScreen),
                    lineHeight = recapGiantFontSize(176f, isSmallScreen),
                    fontWeight = FontWeight.Black,
                    letterSpacing = (-6).sp,
                    fontFeatureSettings = "tnum",
                ),
                color = palette.onColor,
                modifier = Modifier
                    .offset(x = (-8).dp)
                    .graphicsLayer {
                        scaleX = scaleAnim.value
                        scaleY = scaleAnim.value
                    },
            )
            Text(
                text = copy.musicalAgeYearsLabel,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                ),
                color = palette.vibrant,
                modifier = Modifier.padding(bottom = 26.dp),
            )
        }

        Spacer(Modifier.height(20.dp))

        // Decade dot chart
        if (age.decades.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(palette.onColor.copy(alpha = 0.06f))
                    .border(1.dp, palette.onColor.copy(alpha = 0.12f), RoundedCornerShape(22.dp))
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.Bottom,
                ) {
                    val maxShare = age.decades.maxOfOrNull { it.sharePercent }?.coerceAtLeast(1) ?: 1
                    age.decades.forEach { dec ->
                        val dots = ((dec.sharePercent.toFloat() / maxShare) * 6f).toInt().coerceIn(1, 6)
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            repeat(dots) {
                                Box(
                                    modifier = Modifier
                                        .size(if (dec.isPredominant) 12.dp else 9.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (dec.isPredominant) palette.vibrant
                                            else palette.onColor.copy(alpha = 0.35f),
                                        ),
                                )
                            }
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "${dec.decade}s",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (dec.isPredominant) FontWeight.Black else FontWeight.Medium,
                                    fontFeatureSettings = "tnum",
                                ),
                                color = if (dec.isPredominant) palette.vibrant else palette.onColor.copy(alpha = 0.72f),
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }

        // Transparent formula caption
        Text(
            text = copy.musicalAgeFormula(age.weightedReleaseYear),
            style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp),
            color = palette.onColor.copy(alpha = 0.78f),
        )
    }
}

/**
 * Screen 11 — Listener Profile
 * Large editorial card with profile name, procedural geometric illustration,
 * 3 defining traits, and transparent concrete criterion.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun Slide11ListenerProfile(
    isActive: Boolean,
    report: RecapReport,
    copy: RecapCopy,
    palette: RecapSlidePalette,
    isSmallScreen: Boolean,
    reduceMotion: Boolean,
) {
    val profile = report.listenerProfile ?: return
    val profileCopy = remember(profile, copy) { copy.profileFor(profile) }
    val cardAnim = remember { Animatable(0f) }

    LaunchedEffect(isActive, reduceMotion) {
        if (reduceMotion) {
            cardAnim.snapTo(1f)
        } else if (isActive) {
            cardAnim.snapTo(0f)
            cardAnim.animateTo(1f, RecapChoreography.coverSpring)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = copy.profileTitle,
            style = MaterialTheme.typography.headlineMedium.copy(
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
            ),
            color = palette.vibrant,
        )

        Spacer(Modifier.height(16.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    val t = cardAnim.value
                    alpha = t.coerceIn(0f, 1f)
                    scaleX = 0.90f + 0.10f * t
                    scaleY = 0.90f + 0.10f * t
                }
                .clip(RoundedCornerShape(28.dp))
                .background(palette.onColor.copy(alpha = 0.08f))
                .border(1.5.dp, palette.vibrant.copy(alpha = 0.55f), RoundedCornerShape(28.dp))
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            // Shape-generated procedural illustration unique to each archetype
            ListenerArchetypeIllustration(
                archetype = profile.archetype,
                vibrant = palette.vibrant,
                onColor = palette.onColor,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp),
            )

            Text(
                text = profileCopy.name,
                style = MaterialTheme.typography.displayMedium.copy(
                    fontSize = if (isSmallScreen) 38.sp else 46.sp,
                    fontWeight = FontWeight.Black,
                ),
                color = palette.onColor,
            )

            // 3 defining traits
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                profileCopy.traits.forEach { trait ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(ElovaireRadii.pill))
                            .background(palette.vibrant.copy(alpha = 0.18f))
                            .border(1.dp, palette.vibrant.copy(alpha = 0.45f), RoundedCornerShape(ElovaireRadii.pill))
                            .padding(horizontal = 14.dp, vertical = 7.dp),
                    ) {
                        Text(
                            text = trait,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = palette.onColor,
                        )
                    }
                }
            }

            Text(
                text = profileCopy.criterion,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = 16.sp,
                    lineHeight = 22.sp,
                ),
                color = palette.onColor.copy(alpha = 0.84f),
            )
        }
    }
}

@Composable
private fun ListenerArchetypeIllustration(
    archetype: RecapListenerArchetype,
    vibrant: Color,
    onColor: Color,
    modifier: Modifier = Modifier,
) {
    val wavePath = remember { Path() }
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = size.minDimension * 0.40f
        when (archetype) {
            RecapListenerArchetype.NIGHT_OWL -> {
                // Crescent moon + orbital stars
                drawCircle(color = vibrant, radius = r, center = Offset(cx - r * 0.15f, cy))
                drawCircle(color = RecapBaseDark.copy(alpha = 0.9f), radius = r * 0.82f, center = Offset(cx + r * 0.28f, cy - r * 0.16f))
                drawCircle(color = onColor.copy(alpha = 0.85f), radius = 4.dp.toPx(), center = Offset(cx + r * 1.3f, cy - r * 0.45f))
                drawCircle(color = vibrant.copy(alpha = 0.7f), radius = 3.dp.toPx(), center = Offset(cx - r * 1.4f, cy + r * 0.35f))
                drawCircle(color = onColor.copy(alpha = 0.55f), radius = 2.5.dp.toPx(), center = Offset(cx + r * 1.0f, cy + r * 0.55f))
            }
            RecapListenerArchetype.LOOP_DEVOTEE -> {
                // Concentric vinyl loop rings
                for (i in 1..4) {
                    drawCircle(
                        color = if (i == 2) vibrant else onColor.copy(alpha = 0.32f),
                        radius = r * (0.28f * i),
                        center = Offset(cx, cy),
                        style = Stroke(width = if (i == 2) 4.dp.toPx() else 2.dp.toPx()),
                    )
                }
                drawCircle(color = vibrant, radius = 6.dp.toPx(), center = Offset(cx, cy))
            }
            RecapListenerArchetype.MARATHONER -> {
                // Continuous rhythmic endurance wave
                wavePath.reset()
                val w = size.width * 0.86f
                val startX = (size.width - w) / 2f
                val steps = 36
                for (i in 0..steps) {
                    val t = i.toFloat() / steps
                    val x = startX + w * t
                    val y = cy + sin(t * 4f * PI.toFloat()) * (r * 0.7f)
                    if (i == 0) wavePath.moveTo(x, y) else wavePath.lineTo(x, y)
                }
                drawPath(wavePath, color = vibrant, style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round))
                drawCircle(color = onColor, radius = 6.dp.toPx(), center = Offset(startX + w, cy))
            }
            RecapListenerArchetype.ALBUM_EXPLORER, RecapListenerArchetype.DISCOVERY_CURATOR -> {
                // Geometric compass star / diamond prism
                val diamond = Path().apply {
                    moveTo(cx, cy - r)
                    lineTo(cx + r * 0.85f, cy)
                    lineTo(cx, cy + r)
                    lineTo(cx - r * 0.85f, cy)
                    close()
                }
                drawPath(diamond, color = vibrant.copy(alpha = 0.25f))
                drawPath(diamond, color = vibrant, style = Stroke(width = 3.dp.toPx()))
                drawCircle(color = onColor, radius = r * 0.24f, center = Offset(cx, cy))
            }
            RecapListenerArchetype.STEADY_LISTENER -> {
                // Balanced vertical bars cadence
                val heights = listOf(0.45f, 0.75f, 1f, 0.75f, 0.45f)
                val barW = 12.dp.toPx()
                val gap = 14.dp.toPx()
                val totalW = heights.size * barW + (heights.size - 1) * gap
                val startX = cx - totalW / 2f
                heights.forEachIndexed { idx, hRatio ->
                    val bh = size.height * 0.78f * hRatio
                    drawRoundRect(
                        color = if (idx == 2) vibrant else onColor.copy(alpha = 0.45f),
                        topLeft = Offset(startX + idx * (barW + gap), cy - bh / 2f),
                        size = Size(barW, bh),
                    )
                }
            }
        }
    }
}

/**
 * Screen 12 — Final Summary / Encore Poster (Deezer Year 2024 Overview Style)
 * Full-bleed vivid chromatic poster with monumental 2-line background display lettering,
 * centered overlapping hero #1 cover art, crisp 2-column Top 5 Artists & Top 5 Tracks with
 * white rounded-square rank badges, bottom Minutes + Top Genre/Profile stats, and a centered
 * pitch-black Share pill + compact Save / Playlist / Replay actions.
 */
@Composable
internal fun Slide12FinalSummary(
    report: RecapReport,
    copy: RecapCopy,
    palette: RecapSlidePalette,
    isSmallScreen: Boolean,
    onShare: () -> Unit,
    onSaveImage: () -> Unit,
    onCreatePlaylist: () -> Unit,
    onReplay: () -> Unit,
) {
    val profileCopy = remember(report.listenerProfile, copy) {
        report.listenerProfile?.let { copy.profileFor(it) }
    }
    val heroArtUri = report.topArtistSpotlight?.artUri
        ?: report.topTracks.firstOrNull()?.song?.artUri
    val heroTitle = report.topArtistSpotlight?.artist
        ?: report.topTracks.firstOrNull()?.song?.title
        ?: "Verso"

    val topGenre = report.genres.firstOrNull()?.genre
    val secondaryStatLabel = if (topGenre != null) copy.summaryTopGenreLabel else copy.summaryProfileLabel
    val secondaryStatValue = (topGenre ?: profileCopy?.name ?: "${report.year}").uppercase()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.posterGround)
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        // Upper 46%: Monumental stacked poster lettering + overlapping hero artwork square
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.Center,
        ) {
            // Monumental tall display backdrop text ("VERSO" / "ENCORE 2026")
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(if (isSmallScreen) 34.dp else 44.dp),
            ) {
                Text(
                    text = copy.openingBrandTop,
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = recapGiantFontSize(88f, isSmallScreen),
                        lineHeight = recapGiantFontSize(82f, isSmallScreen),
                        fontWeight = FontWeight.Black,
                        letterSpacing = (-4).sp,
                    ),
                    color = palette.posterTintText,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.graphicsLayer {
                        scaleY = 1.48f
                    },
                )
                Text(
                    text = "${copy.openingBrandBottom} ${report.year}",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = recapGiantFontSize(58f, isSmallScreen),
                        lineHeight = recapGiantFontSize(56f, isSmallScreen),
                        fontWeight = FontWeight.Black,
                        letterSpacing = (-3).sp,
                        fontFeatureSettings = "tnum",
                    ),
                    color = palette.posterTintText,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.graphicsLayer {
                        scaleY = 1.52f
                    },
                )
            }

            // Overlapping hero square artwork dead-center over the typography
            val artSize = if (isSmallScreen) 154.dp else 184.dp
            RecapCoverArt(
                uri = heroArtUri,
                title = heroTitle,
                vibrant = Color.Black,
                dominant = palette.dominant,
                cornerRadius = 22.dp,
                showColoredShadow = true,
                modifier = Modifier
                    .size(artSize)
                    .zIndex(2f),
            )
        }

        // Lower section: Two-column Top 5 Artists & Top 5 Tracks directly on poster ground
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Left column: Top 5 Artists
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = copy.summaryTopArtists,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = Color.White.copy(alpha = 0.92f),
                    )
                    Spacer(Modifier.height(2.dp))
                    report.topArtists.take(5).forEachIndexed { idx, artist ->
                        EncorePosterRankRow(
                            rank = idx + 1,
                            label = artist.artist,
                            badgeTextColor = palette.posterGround,
                        )
                    }
                }

                // Right column: Top 5 Tracks
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = copy.summaryTopTracks,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = Color.White.copy(alpha = 0.92f),
                    )
                    Spacer(Modifier.height(2.dp))
                    report.topTracks.take(5).forEachIndexed { idx, track ->
                        EncorePosterRankRow(
                            rank = idx + 1,
                            label = track.song.title.uppercase(),
                            badgeTextColor = palette.posterGround,
                        )
                    }
                }
            }

            // Bottom stat pair: Minutes listened + Top genre / Profile
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = copy.summaryMinutesLabel,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = Color.White.copy(alpha = 0.90f),
                    )
                    Text(
                        text = "${report.totalMinutes}",
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontSize = if (isSmallScreen) 26.sp else 30.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = (-1).sp,
                            fontFeatureSettings = "tnum",
                        ),
                        color = Color.White,
                        maxLines = 1,
                    )
                }

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = secondaryStatLabel,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = Color.White.copy(alpha = 0.90f),
                    )
                    Text(
                        text = secondaryStatValue,
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontSize = if (isSmallScreen) 24.sp else 28.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = (-0.8).sp,
                        ),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            // Bottom centered black Share pill + compact Save, Playlist & Replay icon pills
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 6.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                EncoreIconActionCircle(
                    iconResId = R.drawable.ic_lucide_download,
                    contentDescription = copy.saveImageLabel,
                    onClick = onSaveImage,
                )
                Spacer(Modifier.width(10.dp))
                Row(
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF0A0A0D))
                        .semantics {
                            role = Role.Button
                            contentDescription = copy.shareLabel
                        }
                        .elovaireClickable(onClick = onShare)
                        .padding(horizontal = 24.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_lucide_share_2),
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = copy.shareLabel,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                    )
                }
                Spacer(Modifier.width(10.dp))
                EncoreIconActionCircle(
                    iconResId = R.drawable.ic_lucide_list_plus,
                    contentDescription = copy.createPlaylistLabel,
                    onClick = onCreatePlaylist,
                )
                Spacer(Modifier.width(8.dp))
                EncoreIconActionCircle(
                    iconResId = R.drawable.ic_lucide_rotate_ccw,
                    contentDescription = copy.replayLabel,
                    onClick = onReplay,
                )
            }
        }
    }
}

@Composable
private fun EncorePosterRankRow(
    rank: Int,
    label: String,
    badgeTextColor: Color,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .size(20.dp)
                .clip(RoundedCornerShape(5.dp))
                .background(Color.White),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "$rank",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    fontFeatureSettings = "tnum",
                ),
                color = badgeTextColor,
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
            ),
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun EncoreIconActionCircle(
    iconResId: Int,
    contentDescription: String,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF0A0A0D).copy(alpha = 0.65f))
            .semantics {
                role = Role.Button
                this.contentDescription = contentDescription
            }
            .elovaireClickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(id = iconResId),
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(18.dp),
        )
    }
}

@Composable
internal fun RecapInsufficientHistoryView(
    year: Int,
    copy: RecapCopy,
    palette: RecapSlidePalette,
    playsNeeded: Int,
    isSmallScreen: Boolean,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "$year",
            style = MaterialTheme.typography.displayLarge.copy(
                fontSize = recapGiantFontSize(120f, isSmallScreen),
                fontWeight = FontWeight.Black,
                letterSpacing = (-4).sp,
                fontFeatureSettings = "tnum",
            ),
            color = palette.vibrant,
        )
        Spacer(Modifier.height(14.dp))
        Text(
            text = copy.insufficientTitle,
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
            color = palette.onColor,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = copy.insufficientBody(playsNeeded),
            style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 24.sp),
            color = palette.onColor.copy(alpha = 0.80f),
            textAlign = TextAlign.Center,
        )
    }
}
