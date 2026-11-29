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
 * Renders edge-to-edge from y = 0 behind the translucent top bar, applies GPU-accelerated scroll
 * parallax and atmospheric melt into [MaterialTheme.colorScheme.background] with no hard lower edge.
 */
@Composable
internal fun AppleStyleMediaHero(
    listState: LazyListState,
    artworkUri: Uri?,
    title: String,
    modifier: Modifier = Modifier,
    heroHeight: Dp = 420.dp,
    topScrimAlpha: Float = 0.36f,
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
            .clipToBounds()
            .background(bgColor),
    ) {
        // Parallax & scale artwork layer (GPU-only graphicsLayer, zero relayout during scroll)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val scrollPx = if (listState.firstVisibleItemIndex == 0) {
                        listState.firstVisibleItemScrollOffset.toFloat()
                    } else {
                        heroHeightPx
                    }
                    val clampedProgress = (scrollPx / heroHeightPx).coerceIn(0f, 1f)
                    translationY = scrollPx * 0.45f
                    val scale = 1f + clampedProgress * 0.06f
                    scaleX = scale
                    scaleY = scale
                    alpha = (1f - clampedProgress * 0.25f).coerceIn(0.65f, 1f)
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
                        0.42f to Color.Transparent,
                        0.68f to meltColor.copy(alpha = 0.58f),
                        0.86f to bgColor.copy(alpha = 0.90f),
                        1.0f to bgColor,
                    ),
                ),
        )

        overlayContent()
    }
}
