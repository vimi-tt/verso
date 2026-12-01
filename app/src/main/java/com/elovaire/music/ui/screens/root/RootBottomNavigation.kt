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
import androidx.compose.ui.graphics.Color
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

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                start = ElovaireSpacing.md,
                end = ElovaireSpacing.md,
                bottom = navigationInset + ElovaireSpacing.xs,
            ),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 64.dp)
                .consumePointersWithoutSemantics(),
            shape = RoundedCornerShape(ElovaireRadii.pill),
            color = versoColors.navBarSurface,
            tonalElevation = 4.dp,
            shadowElevation = if (isDark) 6.dp else 4.dp,
            border = BorderStroke(
                width = 1.dp,
                color = if (isDark) {
                    Color.White.copy(alpha = 0.08f)
                } else {
                    versoColors.navBarBorder.copy(alpha = 0.85f)
                },
            ),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp)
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
                    val itemWeight by androidx.compose.animation.core.animateFloatAsState(
                        targetValue = if (isSelected) 1.85f else 1f,
                        animationSpec = if (suppressEnterAnimation) {
                            motionSpecs.tween(durationMillis = 0)
                        } else {
                            motionSpecs.spring(dampingRatio = 0.84f, stiffness = 480f)
                        },
                        label = "BottomNavItemWeight_${destination.route}",
                    )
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
                                .width(1.dp)
                                .height(20.dp)
                                .background(versoColors.divider.copy(alpha = 0.45f)),
                        )
                    }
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

    Surface(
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
        shape = RoundedCornerShape(ElovaireRadii.pill),
        color = pillBackground,
        shadowElevation = if (selected && !isDark) 2.dp else 0.dp,
        border = if (selected) BorderStroke(1.dp, pillBorderColor) else null,
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = if (selected) 12.dp else 6.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(id = iconResId),
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(20.dp),
            )
            if (selected) {
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = activeTint,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
