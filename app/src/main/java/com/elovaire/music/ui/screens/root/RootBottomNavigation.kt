package elovaire.music.droidbeauty.app.ui.screens

import androidx.compose.animation.animateColor
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.ExperimentalHazeApi
import elovaire.music.droidbeauty.app.ui.i18n.LocalAppLanguage
import elovaire.music.droidbeauty.app.ui.i18n.commonUiCopy
import elovaire.music.droidbeauty.app.ui.interaction.consumePointersWithoutSemantics
import elovaire.music.droidbeauty.app.ui.interaction.elovairePressScale
import elovaire.music.droidbeauty.app.ui.interaction.rememberElovaireInteractionSource
import elovaire.music.droidbeauty.app.ui.motion.MotionDuration
import elovaire.music.droidbeauty.app.ui.motion.rememberMotionSpecs
import elovaire.music.droidbeauty.app.ui.theme.ElovaireRadii
import elovaire.music.droidbeauty.app.ui.theme.ElovaireSpacing
import elovaire.music.droidbeauty.app.ui.theme.LocalVersoColors

@OptIn(ExperimentalHazeApi::class)
@Composable
internal fun BottomNavigationBar(
    currentRoute: String,
    suppressEnterAnimation: Boolean,
    destinations: List<TopLevelDestination>,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val navigationInset = navigationBarInsetDp()
    val language = LocalAppLanguage.current
    val copy = remember(language) { commonUiCopy(language) }
    val versoColors = LocalVersoColors.current
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val motionSpecs = rememberMotionSpecs()
    val horizontalPadDp = 8.dp
    val dipDepthDp = 18.dp

    val animatedWeights = destinations.map { destination ->
        val isSelected = currentRoute == destination.route
        androidx.compose.animation.core.animateFloatAsState(
            targetValue = if (isSelected) 1.22f else 1f,
            animationSpec = if (suppressEnterAnimation) {
                motionSpecs.tween(durationMillis = 0)
            } else {
                motionSpecs.spring(dampingRatio = 0.84f, stiffness = 460f)
            },
            label = "BottomNavItemWeight_${destination.route}",
        ).value
    }
    val totalWeight = animatedWeights.sum().coerceAtLeast(1f)
    val selectedIdx = destinations.indexOfFirst { it.route == currentRoute }.coerceAtLeast(0)
    val selectedStartFraction = animatedWeights.take(selectedIdx).sum() / totalWeight
    val selectedEndFraction = animatedWeights.take(selectedIdx + 1).sum() / totalWeight

    val surfaceFill = versoColors.navBarSurface
    val surfaceTopEdge = if (isDark) {
        Color.White.copy(alpha = 0.14f)
    } else {
        versoColors.navBarBorder.copy(alpha = 0.90f)
    }
    val surfaceBottomTint = if (isDark) {
        surfaceFill
    } else {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .consumePointersWithoutSemantics()
            .drawWithCache {
                val padPx = horizontalPadDp.toPx()
                val contentWidth = (size.width - padPx * 2f).coerceAtLeast(1f)
                val dipPx = dipDepthDp.toPx()
                val rawStartX = (padPx + selectedStartFraction * contentWidth).coerceIn(0f, size.width)
                val rawEndX = (padPx + selectedEndFraction * contentWidth).coerceIn(rawStartX, size.width)
                val tabCenterX = (rawStartX + rawEndX) * 0.5f
                val cradleHalfWidth = 28.dp.toPx()
                val transitionWidth = 22.dp.toPx()
                val topCornerRadius = 16.dp.toPx()

                val cradleStartX = (tabCenterX - cradleHalfWidth).coerceIn(transitionWidth, size.width - transitionWidth)
                val cradleEndX = (tabCenterX + cradleHalfWidth).coerceIn(cradleStartX, size.width - transitionWidth)
                val leftLead = (cradleStartX - transitionWidth).coerceAtLeast(0f)
                val rightEnd = (cradleEndX + transitionWidth).coerceAtMost(size.width)
                val hasLeftFlatCorner = leftLead >= topCornerRadius * 1.25f
                val hasRightFlatCorner = (size.width - rightEnd) >= topCornerRadius * 1.25f
                val leftSpan = (cradleStartX - leftLead).coerceAtLeast(1f)
                val rightSpan = (rightEnd - cradleEndX).coerceAtLeast(1f)

                val fillPath = Path().apply {
                    if (hasLeftFlatCorner) {
                        moveTo(0f, topCornerRadius)
                        quadraticTo(0f, 0f, topCornerRadius, 0f)
                        lineTo(leftLead, 0f)
                    } else {
                        moveTo(0f, 0f)
                        if (leftLead > 0f) lineTo(leftLead, 0f)
                    }
                    cubicTo(
                        leftLead + leftSpan * 0.52f, 0f,
                        cradleStartX - leftSpan * 0.52f, dipPx,
                        cradleStartX, dipPx,
                    )
                    lineTo(cradleEndX, dipPx)
                    cubicTo(
                        cradleEndX + rightSpan * 0.52f, dipPx,
                        rightEnd - rightSpan * 0.52f, 0f,
                        rightEnd, 0f,
                    )
                    if (hasRightFlatCorner) {
                        lineTo(size.width - topCornerRadius, 0f)
                        quadraticTo(size.width, 0f, size.width, topCornerRadius)
                    } else {
                        if (rightEnd < size.width) lineTo(size.width, 0f)
                    }
                    lineTo(size.width, size.height)
                    lineTo(0f, size.height)
                    close()
                }
                val strokeY = 0.5.dp.toPx()
                val topStrokePath = Path().apply {
                    if (hasLeftFlatCorner) {
                        moveTo(0f, topCornerRadius)
                        quadraticTo(0f, strokeY, topCornerRadius, strokeY)
                        lineTo(leftLead, strokeY)
                    } else {
                        moveTo(0f, strokeY)
                        if (leftLead > 0f) lineTo(leftLead, strokeY)
                    }
                    cubicTo(
                        leftLead + leftSpan * 0.52f, strokeY,
                        cradleStartX - leftSpan * 0.52f, dipPx,
                        cradleStartX, dipPx,
                    )
                    lineTo(cradleEndX, dipPx)
                    cubicTo(
                        cradleEndX + rightSpan * 0.52f, dipPx,
                        rightEnd - rightSpan * 0.52f, strokeY,
                        rightEnd, strokeY,
                    )
                    if (hasRightFlatCorner) {
                        lineTo(size.width - topCornerRadius, strokeY)
                        quadraticTo(size.width, strokeY, size.width, topCornerRadius)
                    } else {
                        if (rightEnd < size.width) lineTo(size.width, strokeY)
                    }
                }
                val fillBrush = Brush.verticalGradient(
                    colors = listOf(surfaceFill, surfaceBottomTint),
                )
                onDrawBehind {
                    drawPath(path = fillPath, brush = fillBrush)
                    drawPath(
                        path = topStrokePath,
                        color = surfaceTopEdge,
                        style = Stroke(width = 1.dp.toPx()),
                    )
                }
            }
            .padding(
                start = horizontalPadDp,
                end = horizontalPadDp,
                top = 6.dp,
                bottom = navigationInset + 4.dp,
            ),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 54.dp)
                .selectableGroup(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            destinations.forEachIndexed { index, destination ->
                val isSelected = currentRoute == destination.route
                val nextSelected = destinations.getOrNull(index + 1)?.route == currentRoute
                val label = when (destination.route) {
                    HOME_ROUTE -> copy.home
                    ALBUMS_ROUTE -> copy.library
                    PLAYLISTS_ROUTE -> copy.playlists
                    SEARCH_ROUTE -> copy.search
                    else -> destination.contentDescription
                }
                val itemWeight = animatedWeights[index]
                BottomNavigationItemButton(
                    iconResId = destination.iconResId,
                    label = label,
                    contentDescription = label,
                    suppressEnterAnimation = suppressEnterAnimation,
                    selected = isSelected,
                    testTag = "bottom_nav_${destination.route}",
                    onClickAction = { onNavigate(destination.route) },
                    modifier = Modifier.weight(itemWeight),
                )
                if (index < destinations.lastIndex && !isSelected && !nextSelected) {
                    Box(
                        modifier = Modifier
                            .padding(bottom = 6.dp)
                            .width(1.dp)
                            .height(22.dp)
                            .background(versoColors.divider.copy(alpha = 0.42f)),
                    )
                }
            }
        }
    }
}

@Composable
private fun BottomNavigationItemButton(
    iconResId: Int,
    label: String,
    contentDescription: String,
    suppressEnterAnimation: Boolean,
    selected: Boolean,
    testTag: String,
    onClickAction: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val versoColors = LocalVersoColors.current
    val isDark = colorScheme.background.luminance() < 0.5f
    val motionSpecs = rememberMotionSpecs()
    val interactionSource = rememberElovaireInteractionSource()
    val transitionDuration = if (suppressEnterAnimation) 0 else MotionDuration.Fast
    val selectionTransition = updateTransition(
        targetState = selected,
        label = "BottomNavItemSelection",
    )
    val activeTint = colorScheme.primary
    val iconTint by selectionTransition.animateColor(
        transitionSpec = { motionSpecs.tween(durationMillis = transitionDuration) },
        label = "BottomNavItemIconTint",
    ) { isSelected ->
        if (isSelected) activeTint else versoColors.navInactiveContent
    }
    val pillBackground by selectionTransition.animateColor(
        transitionSpec = { motionSpecs.tween(durationMillis = transitionDuration) },
        label = "BottomNavPillBg",
    ) { isSelected ->
        when {
            !isSelected -> Color.Transparent
            isDark -> activeTint.copy(alpha = 0.16f)
            else -> colorScheme.surface
        }
    }
    val pillBorderColor by selectionTransition.animateColor(
        transitionSpec = { motionSpecs.tween(durationMillis = transitionDuration) },
        label = "BottomNavPillBorder",
    ) { isSelected ->
        when {
            !isSelected -> Color.Transparent
            isDark -> activeTint.copy(alpha = 0.28f)
            else -> versoColors.navBarBorder.copy(alpha = 0.65f)
        }
    }

    Box(
        modifier = modifier
            .heightIn(min = 50.dp)
            .elovairePressScale(
                pressedScale = 0.95f,
                animationSpec = motionSpecs.chromeRelease(),
                interactionSource = interactionSource,
                label = "${contentDescription}_bottom_nav_scale",
            )
            .clip(RoundedCornerShape(ElovaireRadii.pill))
            .selectable(
                selected = selected,
                interactionSource = interactionSource,
                indication = ripple(bounded = true, color = colorScheme.primary),
                role = Role.Tab,
                onClick = onClickAction,
            )
            .semantics(mergeDescendants = true) {
                this.contentDescription = contentDescription
                this.testTag = testTag
                testTagsAsResourceId = true
            },
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = Modifier
                .padding(
                    start = 8.dp,
                    end = 8.dp,
                    top = if (selected) 16.dp else 6.dp,
                    bottom = if (selected) 2.dp else 10.dp,
                ),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(id = iconResId),
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(22.dp),
            )
        }
    }
}
