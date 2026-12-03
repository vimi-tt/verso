package elovaire.music.droidbeauty.app.ui.screens
import elovaire.music.droidbeauty.app.ui.i18n.LocalAppLanguage
import elovaire.music.droidbeauty.app.ui.i18n.pauseLabel
import elovaire.music.droidbeauty.app.ui.i18n.playLabel
import elovaire.music.droidbeauty.app.ui.i18n.localizedArtistName

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.MarqueeAnimationMode
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableFloatState
import androidx.compose.runtime.MutableLongState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import elovaire.music.droidbeauty.app.R
import elovaire.music.droidbeauty.app.data.playback.PlaybackProgressConsumer
import elovaire.music.droidbeauty.app.domain.model.Song
import elovaire.music.droidbeauty.app.domain.model.AudioMediaKind
import elovaire.music.droidbeauty.app.domain.model.NowPlayingBarStyle
import elovaire.music.droidbeauty.app.ui.components.rememberArtworkBitmap
import elovaire.music.droidbeauty.app.ui.components.rememberArtworkGradient
import elovaire.music.droidbeauty.app.ui.components.ArtworkPaletteShadow
import elovaire.music.droidbeauty.app.ui.interaction.CompactBarGestureActions
import elovaire.music.droidbeauty.app.ui.interaction.compactBarGestures
import elovaire.music.droidbeauty.app.ui.interaction.elovairePressScale
import elovaire.music.droidbeauty.app.ui.interaction.rememberElovaireInteractionSource
import elovaire.music.droidbeauty.app.ui.motion.ElovaireAnimatedVisibility
import elovaire.music.droidbeauty.app.ui.motion.LocalMotionRuntime
import elovaire.music.droidbeauty.app.ui.motion.MotionDuration
import elovaire.music.droidbeauty.app.ui.motion.rememberMotionSpecs
import elovaire.music.droidbeauty.app.ui.motion.rememberMotionTransitions
import elovaire.music.droidbeauty.app.ui.theme.ElovaireRadii
import elovaire.music.droidbeauty.app.ui.theme.ElovaireSpacing
import elovaire.music.droidbeauty.app.ui.theme.ForceDarkColorScheme
import elovaire.music.droidbeauty.app.ui.theme.InkText
import kotlinx.coroutines.delay

private data class PlayerArtworkFrame(
    val songId: Long,
    val bitmap: ImageBitmap?,
)

@Composable
internal fun CompactNowPlayingDockHost(
    viewModel: NowPlayingViewModel,
    song: Song,
    style: NowPlayingBarStyle,
    transportShowsPause: Boolean,
    visible: Boolean,
    suppressEnterAnimation: Boolean,
    onOpenPlayer: (NowPlayingTransitionSnapshot?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val motionRuntime = LocalMotionRuntime.current
    var keepProgressActive by remember(song.id) { mutableStateOf(visible) }
    val progressState = remember(song.id) { mutableFloatStateOf(0f) }
    val remainingMsState = remember(song.id) { mutableLongStateOf(song.durationMs.coerceAtLeast(0L)) }

    LaunchedEffect(visible, song.id, motionRuntime.reduceMotion) {
        if (visible) {
            keepProgressActive = true
        } else {
            delay(
                motionRuntime.duration(MotionDuration.Standard.toLong())
                    .coerceAtLeast(if (motionRuntime.reduceMotion) 0L else 120L),
            )
            keepProgressActive = false
        }
    }
    DisposableEffect(viewModel, keepProgressActive) {
        viewModel.setProgressConsumerActive(PlaybackProgressConsumer.CompactDock, keepProgressActive)
        onDispose {
            viewModel.setProgressConsumerActive(PlaybackProgressConsumer.CompactDock, false)
        }
    }

    if (keepProgressActive) {
        LaunchedEffect(viewModel, song.id) {
            viewModel.progressState().collect { playbackProgress ->
                progressState.floatValue = if (playbackProgress.durationMs > 0L) {
                    (playbackProgress.displayPositionMs.toFloat() / playbackProgress.durationMs.toFloat()).coerceIn(0f, 1f)
                } else {
                    0f
                }
                val totalMs = playbackProgress.durationMs.takeIf { it > 0L } ?: song.durationMs
                remainingMsState.longValue = (totalMs - playbackProgress.displayPositionMs).coerceAtLeast(0L)
            }
        }
    }

    StandaloneNowPlayingDock(
        song = song,
        style = style,
        isPlaying = transportShowsPause,
        progressState = progressState,
        remainingMsState = remainingMsState,
        visible = visible,
        suppressEnterAnimation = suppressEnterAnimation,
        onOpenPlayer = onOpenPlayer,
        onTogglePlayback = viewModel::togglePlayback,
        onSkipPrevious = viewModel::skipPrevious,
        onSkipNext = viewModel::skipNext,
        modifier = modifier,
    )
}

@Composable
private fun StandaloneNowPlayingDock(
    song: Song,
    style: NowPlayingBarStyle,
    isPlaying: Boolean,
    progressState: MutableFloatState,
    remainingMsState: MutableLongState,
    visible: Boolean,
    suppressEnterAnimation: Boolean,
    onOpenPlayer: (NowPlayingTransitionSnapshot?) -> Unit,
    onTogglePlayback: () -> Unit,
    onSkipPrevious: () -> Unit,
    onSkipNext: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (style == NowPlayingBarStyle.Compact) {
        CompactNowPlayingBar(
            song = song,
            isPlaying = isPlaying,
            progressState = progressState,
            visible = visible,
            suppressEnterAnimation = suppressEnterAnimation,
            onOpenPlayer = onOpenPlayer,
            onTogglePlayback = onTogglePlayback,
            onSkipPrevious = onSkipPrevious,
            onSkipNext = onSkipNext,
            modifier = modifier,
        )
        return
    }
    val motionTransitions = rememberMotionTransitions()
    val artwork = rememberArtworkBitmap(song.artUri, size = 256)
    val gradient = rememberArtworkGradient(song.artUri).value
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val baseTint = elovaire.music.droidbeauty.app.ui.theme.LocalVersoColors.current.miniPlayerBase
    val albumTint = gradient.first().copy(alpha = if (isDark) 0.34f else 0.16f)
    val resolvedSurface = albumTint.compositeOver(baseTint)
    val contentColor = if (resolvedSurface.luminance() > 0.48f) InkText else Color.White
    val dockShape = RoundedCornerShape(ElovaireRadii.pill)
    ElovaireAnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = motionTransitions.compactBarEnter(suppressEnterAnimation),
        exit = motionTransitions.compactBarExit(),
        label = "CompactNowPlayingDockVisibility",
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp, bottom = 2.dp),
            contentAlignment = Alignment.Center,
        ) {
            androidx.compose.material3.Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = dockShape,
                color = baseTint,
                shadowElevation = if (isDark) 8.dp else 6.dp,
                border = androidx.compose.foundation.BorderStroke(
                    width = 1.dp,
                    color = if (isDark) Color.White.copy(alpha = 0.12f) else Color.White.copy(alpha = 0.84f),
                ),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(dockShape),
                ) {
                    val artworkBitmap = artwork.value
                    if (artworkBitmap != null) {
                        Image(
                            bitmap = artworkBitmap,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .matchParentSize()
                                .blur(48.dp),
                            alpha = if (isDark) 0.55f else 0.24f,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(albumTint),
                    )
                }
            }
            NowPlayingBar(
                song = song,
                isPlaying = isPlaying,
                progressState = progressState,
                remainingMsState = remainingMsState,
                visible = visible,
                contentColor = contentColor,
                onOpenPlayer = onOpenPlayer,
                onTogglePlayback = onTogglePlayback,
                onSkipPrevious = onSkipPrevious,
                onSkipNext = onSkipNext,
            )
        }
    }
}

@Composable
@Suppress("LongMethod")
private fun CompactNowPlayingBar(
    song: Song,
    isPlaying: Boolean,
    progressState: MutableFloatState,
    visible: Boolean,
    suppressEnterAnimation: Boolean,
    onOpenPlayer: (NowPlayingTransitionSnapshot?) -> Unit,
    onTogglePlayback: () -> Unit,
    onSkipPrevious: () -> Unit,
    onSkipNext: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val motionTransitions = rememberMotionTransitions()
    val motionSpecs = rememberMotionSpecs()
    val artwork = rememberArtworkBitmap(song.artUri, size = 192)
    val barGradient = rememberArtworkGradient(song.artUri).value
    val darkTheme = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val baseTint = elovaire.music.droidbeauty.app.ui.theme.LocalVersoColors.current.miniPlayerBase
    val albumTint = barGradient.first().copy(alpha = 0.5f)
    val controlBaseTint = if (darkTheme) {
        barGradient.last().copy(alpha = 0.28f).compositeOver(Color.Black.copy(alpha = 0.16f))
    } else {
        barGradient.last().copy(alpha = 0.22f).compositeOver(Color.White.copy(alpha = 0.16f))
    }
    val controlIconTint by animateColorAsState(
        targetValue = if (controlBaseTint.luminance() > 0.42f) InkText else Color.White,
        animationSpec = motionSpecs.tween(durationMillis = MotionDuration.Fast),
        label = "MiniPlayerButtonIconTint",
    )
    val contentColor = controlIconTint
    val secondaryContentColor = controlIconTint.copy(alpha = 0.72f)
    val interactionSource = rememberElovaireInteractionSource()

    ForceDarkColorScheme {
        ElovaireAnimatedVisibility(
            visible = visible,
            modifier = modifier,
            enter = motionTransitions.compactBarEnter(suppressEnterAnimation),
            exit = motionTransitions.compactBarExit(),
            label = "CompactNowPlayingDockVisibility",
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .background(baseTint),
            ) {
                val artworkBitmap = artwork.value
                if (artworkBitmap != null) {
                    Image(
                        bitmap = artworkBitmap,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp)
                            .blur(48.dp),
                        alpha = 1f,
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp)
                        .background(albumTint),
                )
                LinearProgressIndicator(
                    progress = { progressState.floatValue.coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.5.dp),
                    color = controlIconTint,
                    trackColor = controlIconTint.copy(alpha = 0.18f),
                    strokeCap = StrokeCap.Butt,
                    gapSize = 0.dp,
                    drawStopIndicator = {},
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp)
                        .padding(horizontal = ElovaireSpacing.md),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp)
                            .padding(end = 92.dp)
                            .compactBarGestures(
                                enabled = visible,
                                actions = CompactBarGestureActions(
                                    onTap = { onOpenPlayer(null) },
                                    onSwipePrevious = {},
                                    onSwipeNext = {},
                                ),
                            ),
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(ElovaireSpacing.md),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(
                                    MaterialTheme.colorScheme.surfaceVariant,
                                    RoundedCornerShape(ElovaireRadii.artworkSmall),
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            AnimatedContent(
                                targetState = PlayerArtworkFrame(song.id, artwork.value),
                                contentKey = { it.songId },
                                transitionSpec = {
                                    (
                                        fadeIn(
                                            animationSpec = motionSpecs.tween(
                                                durationMillis = MotionDuration.Standard,
                                                easing = FastOutSlowInEasing,
                                            ),
                                        ) togetherWith fadeOut(
                                            animationSpec = motionSpecs.tween(
                                                durationMillis = MotionDuration.Quick,
                                                easing = FastOutSlowInEasing,
                                            ),
                                        )
                                    ).using(SizeTransform(clip = false))
                                },
                                label = "compact_player_artwork_transition",
                            ) { frame ->
                                val artworkBitmap = frame.bitmap
                                if (artworkBitmap != null) {
                                    Box(Modifier.fillMaxSize()) {
                                        ArtworkPaletteShadow(
                                            cornerRadius = ElovaireRadii.artworkSmall,
                                            tint = barGradient.first(),
                                            blurRadius = 10.dp,
                                            verticalOffset = 3.dp,
                                        )
                                        Image(
                                            bitmap = artworkBitmap,
                                            contentDescription = elovaire.music.droidbeauty.app.ui.i18n.localizedExternalAudioText(song.title, song.id, LocalAppLanguage.current),
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .size(40.dp)
                                                .align(Alignment.Center)
                                                .clip(RoundedCornerShape(ElovaireRadii.artworkSmall)),
                                        )
                                    }
                                } else {
                                    Icon(
                                        painter = painterResource(id = if (song.mediaKind == AudioMediaKind.Audiobook) R.drawable.ic_lucide_book_headphones else R.drawable.ic_lucide_music),
                                        contentDescription = elovaire.music.droidbeauty.app.ui.i18n.localizedExternalAudioText(song.title, song.id, LocalAppLanguage.current),
                                        tint = contentColor.copy(alpha = 0.72f),
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(ElovaireSpacing.mediaTextStackGap),
                        ) {
                            Text(
                                text = elovaire.music.droidbeauty.app.ui.i18n.localizedExternalAudioText(song.title, song.id, LocalAppLanguage.current),
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                                maxLines = 1,
                                color = contentColor,
                                overflow = TextOverflow.Clip,
                                modifier = Modifier.basicMarquee(
                                    iterations = Int.MAX_VALUE,
                                    animationMode = MarqueeAnimationMode.Immediately,
                                    repeatDelayMillis = 2500,
                                    initialDelayMillis = 2500,
                                    velocity = 24.dp,
                                ),
                            )
                            Text(
                                text = localizedArtistName(song.artist, LocalAppLanguage.current),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium),
                                color = secondaryContentColor,
                                maxLines = 1,
                            )
                        }
                        IconButton(
                            onClick = onTogglePlayback,
                            enabled = visible,
                            interactionSource = interactionSource,
                            modifier = Modifier
                                .size(48.dp)
                                .elovairePressScale(
                                    enabled = visible,
                                    pressedScale = 0.88f,
                                    animationSpec = motionSpecs.chromeRelease(),
                                    interactionSource = interactionSource,
                                    label = "CompactMiniPlayerButtonScale",
                                ),
                        ) {
                            AnimatedContent(
                                targetState = isPlaying,
                                transitionSpec = {
                                    (
                                        fadeIn(animationSpec = motionSpecs.fadeIn(MotionDuration.ScreenFade)) +
                                            scaleIn(
                                                initialScale = 0.9f,
                                                animationSpec = motionSpecs.spring(
                                                    dampingRatio = 0.82f,
                                                    stiffness = 560f,
                                                ),
                                            )
                                        ) togetherWith (
                                        fadeOut(animationSpec = motionSpecs.fadeOut(MotionDuration.Quick)) +
                                            scaleOut(
                                                targetScale = 1.04f,
                                                animationSpec = motionSpecs.fadeOut(MotionDuration.Quick),
                                            )
                                        )
                                },
                                label = "compact_mini_player_play_pause_icon",
                            ) { playing ->
                                Icon(
                                    painter = painterResource(
                                        id = if (playing) R.drawable.ic_lucide_pause else R.drawable.ic_lucide_play,
                                    ),
                                    contentDescription = if (playing) pauseLabel(LocalAppLanguage.current) else playLabel(LocalAppLanguage.current),
                                    tint = contentColor,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }
                        val nextInteraction = rememberElovaireInteractionSource()
                        IconButton(
                            onClick = onSkipNext,
                            enabled = visible,
                            interactionSource = nextInteraction,
                            modifier = Modifier
                                .size(44.dp)
                                .elovairePressScale(
                                    enabled = visible,
                                    pressedScale = 0.88f,
                                    animationSpec = motionSpecs.chromeRelease(),
                                    interactionSource = nextInteraction,
                                    label = "CompactMiniPlayerNextButtonScale",
                                ),
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_elovaire_forward_filled),
                                contentDescription = elovaire.music.droidbeauty.app.ui.i18n.playbackNavigationAccessibilityCopy(LocalAppLanguage.current).next,
                                tint = contentColor,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NowPlayingBar(
    song: Song,
    isPlaying: Boolean,
    progressState: MutableFloatState,
    remainingMsState: MutableLongState,
    visible: Boolean,
    contentColor: Color,
    onOpenPlayer: (NowPlayingTransitionSnapshot?) -> Unit,
    onTogglePlayback: () -> Unit,
    onSkipPrevious: () -> Unit,
    onSkipNext: () -> Unit,
) {
    val motionSpecs = rememberMotionSpecs()
    val artwork = rememberArtworkBitmap(song.artUri, size = 192)
    val barGradient = rememberArtworkGradient(song.artUri).value
    val resolvedPrimaryTextColor = contentColor
    val resolvedSecondaryTextColor = contentColor.copy(alpha = 0.68f)
    val compactControlBackground = contentColor.copy(alpha = 0.11f)
    val accentPrimary = MaterialTheme.colorScheme.primary
    val accentOnPrimary = MaterialTheme.colorScheme.onPrimary
    val interactionSource = rememberElovaireInteractionSource()
    var dragOffsetX by remember(song.id) { mutableFloatStateOf(0f) }
    var isDragging by remember(song.id) { mutableStateOf(false) }
    var barBounds by remember(song.id) { mutableStateOf<androidx.compose.ui.geometry.Rect?>(null) }
    var artworkBounds by remember(song.id) { mutableStateOf<androidx.compose.ui.geometry.Rect?>(null) }
    val animatedDragOffsetX by animateFloatAsState(
        targetValue = if (isDragging) dragOffsetX else 0f,
        animationSpec = motionSpecs.spring(
            dampingRatio = 0.82f,
            stiffness = 380f,
        ),
        label = "MiniPlayerDragOffsetX",
    )
    val dockShape = RoundedCornerShape(ElovaireRadii.pill)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .onGloballyPositioned { barBounds = it.boundsInRoot() }
            .background(Color.Transparent),
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(end = 104.dp)
                .compactBarGestures(
                    enabled = visible,
                    actions = CompactBarGestureActions(
                        onTap = {
                            val validSnapshot = if (
                                barBounds != null &&
                                artworkBounds != null &&
                                barBounds!!.isValidTransitionBounds &&
                                artworkBounds!!.isValidTransitionBounds
                            ) {
                                NowPlayingTransitionSnapshot(
                                    songId = song.id,
                                    barBounds = barBounds!!,
                                    artworkBounds = artworkBounds!!,
                                )
                            } else {
                                null
                            }
                            onOpenPlayer(validSnapshot)
                        },
                        onSwipePrevious = onSkipPrevious,
                        onSwipeNext = onSkipNext,
                        onDragStarted = { isDragging = true },
                        onDragDelta = { delta -> dragOffsetX = (dragOffsetX + delta).coerceIn(-64f, 64f) },
                        onGestureFinished = {
                            isDragging = false
                            dragOffsetX = 0f
                        },
                    ),
                ),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(ElovaireSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .graphicsLayer {
                        translationX = (if (isDragging) dragOffsetX else animatedDragOffsetX) * 0.18f
                    },
                horizontalArrangement = Arrangement.spacedBy(ElovaireSpacing.md),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .graphicsLayer { translationY = -5.dp.toPx() }
                        .onGloballyPositioned { artworkBounds = it.boundsInRoot() }
                        .shadow(elevation = 10.dp, shape = RoundedCornerShape(14.dp), clip = false),
                    contentAlignment = Alignment.Center,
                ) {
                    AnimatedContent(
                        targetState = PlayerArtworkFrame(song.id, artwork.value),
                        contentKey = { it.songId },
                        transitionSpec = {
                            (
                                fadeIn(
                                    animationSpec = motionSpecs.tween(
                                        durationMillis = MotionDuration.Standard,
                                        easing = FastOutSlowInEasing,
                                    ),
                                ) togetherWith fadeOut(
                                    animationSpec = motionSpecs.tween(
                                        durationMillis = MotionDuration.Quick,
                                        easing = FastOutSlowInEasing,
                                    ),
                                )
                            ).using(SizeTransform(clip = false))
                        },
                        label = "mini_player_artwork_transition",
                    ) { frame ->
                        val artworkBitmap = frame.bitmap
                        if (artworkBitmap != null) {
                            Box(Modifier.fillMaxSize()) {
                                ArtworkPaletteShadow(
                                    cornerRadius = 14.dp,
                                    tint = barGradient.first(),
                                    blurRadius = 12.dp,
                                    verticalOffset = 4.dp,
                                )
                                Image(
                                    bitmap = artworkBitmap,
                                    contentDescription = elovaire.music.droidbeauty.app.ui.i18n.localizedExternalAudioText(song.title, song.id, LocalAppLanguage.current),
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(14.dp)),
                                )
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    painter = painterResource(id = if (song.mediaKind == AudioMediaKind.Audiobook) R.drawable.ic_lucide_book_headphones else R.drawable.ic_lucide_music),
                                    contentDescription = elovaire.music.droidbeauty.app.ui.i18n.localizedExternalAudioText(song.title, song.id, LocalAppLanguage.current),
                                    tint = contentColor.copy(alpha = 0.72f),
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }
                    }
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(ElovaireSpacing.mediaTextStackGap),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = elovaire.music.droidbeauty.app.ui.i18n.localizedExternalAudioText(song.title, song.id, LocalAppLanguage.current),
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                            maxLines = 1,
                            color = resolvedPrimaryTextColor,
                            overflow = TextOverflow.Clip,
                            modifier = Modifier
                                .weight(1f, fill = false)
                                .basicMarquee(
                                    iterations = Int.MAX_VALUE,
                                    animationMode = MarqueeAnimationMode.Immediately,
                                    repeatDelayMillis = 2500,
                                    initialDelayMillis = 2500,
                                    velocity = 24.dp,
                                ),
                        )
                        if (song.isExplicit) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(contentColor.copy(alpha = 0.14f))
                                    .padding(horizontal = 4.dp, vertical = 1.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "E",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = resolvedSecondaryTextColor,
                                )
                            }
                        }
                    }
                    Text(
                        text = localizedArtistName(song.artist, LocalAppLanguage.current),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium),
                        color = resolvedSecondaryTextColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            val nextInteraction = rememberElovaireInteractionSource()
            val nextCd = elovaire.music.droidbeauty.app.ui.i18n.playbackNavigationAccessibilityCopy(LocalAppLanguage.current).next
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .elovairePressScale(
                        enabled = visible,
                        pressedScale = 0.92f,
                        animationSpec = motionSpecs.chromeRelease(),
                        interactionSource = nextInteraction,
                        label = "MiniPlayerNextButtonScale",
                    )
                    .clip(CircleShape)
                    .background(contentColor.copy(alpha = 0.05f))
                    .border(
                        width = 1.dp,
                        color = contentColor.copy(alpha = 0.14f),
                        shape = CircleShape,
                    )
                    .semantics {
                        role = Role.Button
                        contentDescription = nextCd
                    }
                    .clickable(
                        enabled = visible,
                        interactionSource = nextInteraction,
                        indication = null,
                        onClick = onSkipNext,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    val strokeWidth = 2.6.dp.toPx()
                    val arcInset = strokeWidth / 2f + 4.dp.toPx()
                    drawArc(
                        color = contentColor.copy(alpha = 0.16f),
                        startAngle = 135f,
                        sweepAngle = 270f,
                        useCenter = false,
                        topLeft = Offset(arcInset, arcInset),
                        size = Size(size.width - (arcInset * 2f), size.height - (arcInset * 2f)),
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                    )
                    drawArc(
                        color = contentColor.copy(alpha = 0.56f),
                        startAngle = 135f,
                        sweepAngle = 270f * progressState.floatValue.coerceIn(0f, 1f),
                        useCenter = false,
                        topLeft = Offset(arcInset, arcInset),
                        size = Size(size.width - (arcInset * 2f), size.height - (arcInset * 2f)),
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                    )
                }
                Text(
                    text = "-${formatDuration(remainingMsState.longValue)}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFeatureSettings = "tnum",
                    ),
                    color = resolvedPrimaryTextColor.copy(alpha = 0.78f),
                    maxLines = 1,
                )
            }
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .elovairePressScale(
                        enabled = visible,
                        pressedScale = 0.92f,
                        animationSpec = motionSpecs.chromeRelease(),
                        interactionSource = interactionSource,
                        label = "MiniPlayerPlayButtonScale",
                    )
                    .shadow(elevation = 4.dp, shape = CircleShape, clip = false)
                    .clip(CircleShape)
                    .background(accentPrimary)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.24f),
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.10f),
                            ),
                        ),
                    )
                    .border(
                        width = 1.dp,
                        color = Color.White.copy(alpha = 0.28f),
                        shape = CircleShape,
                    )
                    .clickable(
                        enabled = visible,
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = onTogglePlayback,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                AnimatedContent(
                    targetState = isPlaying,
                    transitionSpec = {
                        fadeIn(animationSpec = motionSpecs.fadeIn(MotionDuration.Fast)) togetherWith
                            fadeOut(animationSpec = motionSpecs.fadeOut(MotionDuration.Quick))
                    },
                    label = "mini_player_play_pause_icon",
                ) { playing ->
                    Icon(
                        painter = painterResource(
                            id = if (playing) R.drawable.ic_lucide_pause else R.drawable.ic_lucide_play,
                        ),
                        contentDescription = if (playing) pauseLabel(LocalAppLanguage.current) else playLabel(LocalAppLanguage.current),
                        tint = accentOnPrimary,
                        modifier = Modifier.size(19.dp),
                    )
                }
            }
        }
    }
}
