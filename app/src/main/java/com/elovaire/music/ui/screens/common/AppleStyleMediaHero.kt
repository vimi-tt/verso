package elovaire.music.droidbeauty.app.ui.screens

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import elovaire.music.droidbeauty.app.ui.components.ArtworkImage
import elovaire.music.droidbeauty.app.ui.components.rememberArtworkPaletteAccent

/**
 * Full-bleed Apple Music–inspired editorial hero backdrop for Album, Playlist, and Artist screens.
 *
 * When [pinnedAsBackground] is true (used when placed as a full-bleed background sibling behind a
 * padded [LazyColumn]), the entire hero (artwork + scrims) glides upward with parallax and fades
 * out cleanly as the list scrolls so no background artifact remains behind scrolled track rows.
 *
 * When [pinnedAsBackground] is false (used inside item 0 of a [LazyColumn]), the container scrolls
 * naturally with the list while the inner artwork applies subtle clipped upward parallax.
 */
@Composable
internal fun AppleStyleMediaHero(
    listState: LazyListState,
    artworkUri: Uri?,
    title: String,
    modifier: Modifier = Modifier,
    heroHeight: Dp = 420.dp,
    topScrimAlpha: Float = 0.36f,
    pinnedAsBackground: Boolean = false,
    artworkContent: (@Composable BoxScope.() -> Unit)? = null,
    overlayContent: @Composable BoxScope.() -> Unit = {},
) {
    val bgColor = MaterialTheme.colorScheme.background
    val paletteAccent by rememberArtworkPaletteAccent(artworkUri)
    val meltColor = (paletteAccent ?: MaterialTheme.colorScheme.primary)
        .copy(alpha = 0.42f)
        .compositeOver(bgColor)
    val density = LocalDensity.current
    val heroHeightPx = with(density) { heroHeight.toPx().coerceAtLeast(1f) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(heroHeight)
            .graphicsLayer {
                if (pinnedAsBackground) {
                    val scrollPx = if (listState.firstVisibleItemIndex == 0) {
                        listState.firstVisibleItemScrollOffset.toFloat().coerceAtLeast(0f)
                    } else {
                        heroHeightPx * 1.5f
                    }
                    val progress = (scrollPx / heroHeightPx).coerceIn(0f, 1f)
                    translationY = -scrollPx * 0.65f
                    alpha = (1f - progress * 1.18f).coerceIn(0f, 1f)
                }
            }
            .clipToBounds()
            .background(bgColor),
    ) {
        // Artwork layer with GPU-only scroll motion (zero relayout during scroll)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val scrollPx = if (listState.firstVisibleItemIndex == 0) {
                        listState.firstVisibleItemScrollOffset.toFloat().coerceAtLeast(0f)
                    } else {
                        heroHeightPx
                    }
                    val progress = (scrollPx / heroHeightPx).coerceIn(0f, 1f)
                    if (!pinnedAsBackground) {
                        translationY = scrollPx * 0.35f
                    }
                    val scale = 1f + progress * 0.04f
                    scaleX = scale
                    scaleY = scale
                },
        ) {
            if (artworkContent != null) {
                artworkContent()
            } else {
                ArtworkImage(
                    uri = artworkUri,
                    title = title,
                    modifier = Modifier.fillMaxSize(),
                    cornerRadius = 0.dp,
                    showArtworkGlow = false,
                )
            }
        }

        // Top protection scrim for status bar & floating circular back/action buttons
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .background(
                    Brush.verticalGradient(
                        0.0f to Color.Black.copy(alpha = topScrimAlpha),
                        0.55f to Color.Black.copy(alpha = topScrimAlpha * 0.35f),
                        1.0f to Color.Transparent,
                    ),
                ),
        )

        // Seamless Apple Music–style atmospheric bottom melt into screen background
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color.Transparent,
                        0.38f to Color.Transparent,
                        0.66f to meltColor.copy(alpha = 0.62f),
                        0.85f to bgColor.copy(alpha = 0.92f),
                        1.0f to bgColor,
                    ),
                ),
        )

        overlayContent()
    }
}
