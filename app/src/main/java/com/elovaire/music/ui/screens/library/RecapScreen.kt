package elovaire.music.droidbeauty.app.ui.screens

import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import elovaire.music.droidbeauty.app.BuildConfig
import elovaire.music.droidbeauty.app.R
import elovaire.music.droidbeauty.app.data.youtube.ListeningStatEvent
import elovaire.music.droidbeauty.app.data.youtube.ListeningStatsSnapshot
import elovaire.music.droidbeauty.app.data.youtube.RecapAggregator
import elovaire.music.droidbeauty.app.data.youtube.RecapDebugFixtures
import elovaire.music.droidbeauty.app.data.youtube.RecapHistoryStatus
import elovaire.music.droidbeauty.app.data.youtube.RecapReport
import elovaire.music.droidbeauty.app.domain.model.Song
import elovaire.music.droidbeauty.app.ui.i18n.LocalAppLanguage
import elovaire.music.droidbeauty.app.ui.interaction.elovaireClickable
import elovaire.music.droidbeauty.app.ui.screens.library.recap.RecapAnimatedBackground
import elovaire.music.droidbeauty.app.ui.screens.library.recap.RecapBaseDark
import elovaire.music.droidbeauty.app.ui.screens.library.recap.RecapChoreography
import elovaire.music.droidbeauty.app.ui.screens.library.recap.RecapExportCache
import elovaire.music.droidbeauty.app.ui.screens.library.recap.RecapInsufficientHistoryView
import elovaire.music.droidbeauty.app.ui.screens.library.recap.RecapSlideKind
import elovaire.music.droidbeauty.app.ui.screens.library.recap.RecapSlidePalette
import elovaire.music.droidbeauty.app.ui.screens.library.recap.Slide00Opening
import elovaire.music.droidbeauty.app.ui.screens.library.recap.Slide01TotalTime
import elovaire.music.droidbeauty.app.ui.screens.library.recap.Slide02QuizNumberOne
import elovaire.music.droidbeauty.app.ui.screens.library.recap.Slide03NumberOneTrackReveal
import elovaire.music.droidbeauty.app.ui.screens.library.recap.Slide04TopTracks
import elovaire.music.droidbeauty.app.ui.screens.library.recap.Slide05TopArtist
import elovaire.music.droidbeauty.app.ui.screens.library.recap.Slide06TopArtists
import elovaire.music.droidbeauty.app.ui.screens.library.recap.Slide07TopAlbums
import elovaire.music.droidbeauty.app.ui.screens.library.recap.Slide08Genres
import elovaire.music.droidbeauty.app.ui.screens.library.recap.Slide09MonthlyEvolution
import elovaire.music.droidbeauty.app.ui.screens.library.recap.Slide10MusicalAge
import elovaire.music.droidbeauty.app.ui.screens.library.recap.Slide11ListenerProfile
import elovaire.music.droidbeauty.app.ui.screens.library.recap.Slide12FinalSummary
import elovaire.music.droidbeauty.app.ui.screens.library.recap.preloadRecapArtworkAndPalette
import elovaire.music.droidbeauty.app.ui.screens.library.recap.recapCopy
import elovaire.music.droidbeauty.app.ui.screens.library.recap.rememberRecapSlidePalette
import elovaire.music.droidbeauty.app.ui.screens.library.recap.renderRecapSlideTo1080x1920
import elovaire.music.droidbeauty.app.ui.screens.library.recap.saveRecapBitmapToGallery
import elovaire.music.droidbeauty.app.ui.screens.library.recap.shareRecapBitmap
import elovaire.music.droidbeauty.app.ui.theme.ElovaireRadii
import java.time.ZoneId
import java.util.Calendar
import kotlin.math.absoluteValue
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
internal fun VersoOption1Icon(
    size: Dp = 28.dp,
    modifier: Modifier = Modifier,
) {
    Image(
        painter = painterResource(id = R.drawable.ic_verso_app_icon),
        contentDescription = "Verso",
        modifier = modifier.size(size),
    )
}

@Composable
internal fun VersoBrandMark(size: Dp = 28.dp) {
    VersoOption1Icon(
        size = size,
        modifier = Modifier.clip(RoundedCornerShape((size.value * 0.24f).dp)),
    )
}

@Composable
internal fun RecapScreen(
    stats: ListeningStatsSnapshot,
    events: List<ListeningStatEvent> = emptyList(),
    initialWasPlaying: Boolean = true,
    onClose: () -> Unit,
    onStartBackgroundSong: (Song) -> Unit,
    onPauseAudio: () -> Unit = {},
    onRestorePreviousQueue: () -> Unit = {},
    onSetMuted: (Boolean) -> Unit,
    onPlayTopTracks: (List<Song>) -> Unit = {},
    onCreateTopPlaylist: (String, List<Song>) -> Unit = { _, _ -> },
) {
    val context = LocalContext.current
    val language = LocalAppLanguage.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    val targetYear = remember(stats.selectedYear) {
        stats.selectedYear ?: Calendar.getInstance().get(Calendar.YEAR)
    }
    val targetMonth = stats.selectedMonth?.takeIf { it in 0..11 }?.let { it + 1 }

    var useDebugFixtures by rememberSaveable { mutableStateOf(BuildConfig.DEBUG) }
    val activeEvents = remember(events, useDebugFixtures, targetYear) {
        if (useDebugFixtures) {
            RecapDebugFixtures.buildDebugEvents(year = targetYear)
        } else {
            events
        }
    }
    val report = remember(activeEvents, targetYear, targetMonth) {
        RecapAggregator.aggregate(
            events = activeEvents,
            year = targetYear,
            month = targetMonth,
            zoneId = ZoneId.systemDefault(),
        )
    }
    val copy = remember(language, targetYear) { recapCopy(language, targetYear) }

    val reduceMotion = remember(context) {
        val scale = runCatching {
            Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
        }.getOrDefault(1f)
        scale == 0f
    }

    // Build slide sequence honestly: skip screens with missing data; 4-screen reduced mode if < 5h
    val slideKinds = remember(report) {
        when (report.historyStatus) {
            RecapHistoryStatus.INSUFFICIENT -> listOf(RecapSlideKind.OPENING)
            RecapHistoryStatus.REDUCED -> buildList {
                add(RecapSlideKind.OPENING)
                add(RecapSlideKind.TOTAL_TIME)
                if (report.topTracks.isNotEmpty()) add(RecapSlideKind.NUMBER_ONE_TRACK_REVEAL)
                add(RecapSlideKind.FINAL_SUMMARY)
            }
            RecapHistoryStatus.FULL -> buildList {
                add(RecapSlideKind.OPENING)
                add(RecapSlideKind.TOTAL_TIME)
                if (report.quiz != null) add(RecapSlideKind.QUIZ_NUMBER_ONE)
                if (report.topTracks.isNotEmpty()) add(RecapSlideKind.NUMBER_ONE_TRACK_REVEAL)
                if (report.topTracks.size >= 2) add(RecapSlideKind.TOP_TRACKS)
                if (report.topArtistSpotlight != null) add(RecapSlideKind.TOP_ARTIST)
                if (report.topArtists.size >= 2) add(RecapSlideKind.TOP_ARTISTS)
                if (report.topAlbums.isNotEmpty()) add(RecapSlideKind.TOP_ALBUMS)
                if (report.genres.isNotEmpty()) add(RecapSlideKind.GENRES)
                if (report.monthlyEvolution.any { it.minutes > 0L }) add(RecapSlideKind.MONTHLY_EVOLUTION)
                if (report.musicalAge != null) add(RecapSlideKind.MUSICAL_AGE)
                if (report.listenerProfile != null) add(RecapSlideKind.LISTENER_PROFILE)
                add(RecapSlideKind.FINAL_SUMMARY)
            }
        }
    }

    // HorizontalPager with native swipe gestures disabled; controlled by our state machine
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { slideKinds.size })
    val currentPage = pagerState.currentPage.coerceIn(0, (slideKinds.size - 1).coerceAtLeast(0))
    val currentKind = slideKinds.getOrElse(currentPage) { RecapSlideKind.OPENING }

    var advanceDirection by remember { mutableIntStateOf(0) }
    var isMuted by rememberSaveable { mutableStateOf(!initialWasPlaying) }
    var manualAdvance by rememberSaveable { mutableStateOf(false) }
    var isHolding by remember { mutableStateOf(false) }
    var skipQueueRestore by remember { mutableStateOf(false) }
    var verticalDragOffset by remember { mutableFloatStateOf(0f) }
    val slideExportLayer = rememberGraphicsLayer()

    fun goToPage(target: Int) {
        val bounded = target.coerceIn(0, slideKinds.lastIndex)
        if (bounded == currentPage) return
        advanceDirection = if (bounded > currentPage) 1 else -1
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        scope.launch {
            if (reduceMotion) {
                pagerState.scrollToPage(bounded)
            } else {
                pagerState.animateScrollToPage(
                    page = bounded,
                    animationSpec = tween(durationMillis = RecapChoreography.EXIT_DURATION_MS),
                )
            }
        }
    }

    BackHandler {
        if (currentPage > 0) {
            goToPage(currentPage - 1)
        } else {
            onClose()
        }
    }

    // Audio playback: play featured track on screens 3 (#1 Reveal), 4 (Top 5 Tracks), and 5 (#1 Artist)
    val featuredSong = report.topTracks.firstOrNull()?.song
    val shouldPlayAudioOnSlide = currentKind == RecapSlideKind.NUMBER_ONE_TRACK_REVEAL ||
        currentKind == RecapSlideKind.TOP_TRACKS ||
        currentKind == RecapSlideKind.TOP_ARTIST

    LaunchedEffect(shouldPlayAudioOnSlide, isMuted, isHolding, featuredSong?.id) {
        if (shouldPlayAudioOnSlide && !isMuted && !isHolding && featuredSong != null) {
            onSetMuted(false)
            onStartBackgroundSong(featuredSong)
        } else if (isHolding || isMuted || !shouldPlayAudioOnSlide) {
            onPauseAudio()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            onSetMuted(false)
            RecapExportCache.clear()
            if (!skipQueueRestore) {
                onRestorePreviousQueue()
            }
        }
    }

    // Preload artwork & palettes for the next 2 screens
    LaunchedEffect(currentPage, slideKinds, report) {
        val nextUris = (1..2).mapNotNull { offset ->
            slideKinds.getOrNull(currentPage + offset)?.let { kind ->
                protagonistArtUriForSlide(kind, report)
            }
        }
        if (nextUris.isNotEmpty()) {
            preloadRecapArtworkAndPalette(context, nextUris)
        }
    }

    // Cover-derived 3-color palette interpolated smoothly in 600ms
    val activeArtUri = remember(currentKind, report) {
        protagonistArtUriForSlide(currentKind, report)
    }
    val targetPalette by rememberRecapSlidePalette(uri = activeArtUri, slideKind = currentKind)
    val colorDur = if (reduceMotion) 0 else RecapChoreography.COLOR_TRANSITION_MS

    val animDominant by animateColorAsState(targetPalette.dominant, tween(colorDur), label = "recap_dom")
    val animVibrant by animateColorAsState(targetPalette.vibrant, tween(colorDur), label = "recap_vib")
    val animOnColor by animateColorAsState(targetPalette.onColor, tween(colorDur), label = "recap_on")
    val animBgTop by animateColorAsState(targetPalette.bgTop, tween(colorDur), label = "recap_top")
    val animBgBottom by animateColorAsState(targetPalette.bgBottom, tween(colorDur), label = "recap_bot")
    val animPosterGround by animateColorAsState(targetPalette.posterGround, tween(colorDur), label = "recap_poster")
    val animPosterTint by animateColorAsState(targetPalette.posterTintText, tween(colorDur), label = "recap_poster_tint")

    val animatedPalette = remember(
        animDominant,
        animVibrant,
        animOnColor,
        animBgTop,
        animBgBottom,
        animPosterGround,
        animPosterTint,
    ) {
        RecapSlidePalette(
            dominant = animDominant,
            vibrant = animVibrant,
            onColor = animOnColor,
            bgTop = animBgTop,
            bgBottom = animBgBottom,
            posterGround = animPosterGround,
            posterTintText = animPosterTint,
        )
    }

    // Auto-advance segmented progress bar
    val slideDurationMs = durationMsForSlide(currentKind)
    val slideProgress = remember { Animatable(0f) }

    LaunchedEffect(currentPage, slideKinds.size) {
        slideProgress.snapTo(0f)
    }

    LaunchedEffect(currentPage, currentKind, isHolding, manualAdvance, slideKinds.size, reduceMotion) {
        val canAutoAdvance = report.historyStatus != RecapHistoryStatus.INSUFFICIENT &&
            slideDurationMs > 0 &&
            currentPage < slideKinds.lastIndex &&
            !isHolding &&
            !manualAdvance
        if (canAutoAdvance) {
            val remainingMs = ((1f - slideProgress.value) * slideDurationMs).toInt().coerceAtLeast(1)
            slideProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = remainingMs, easing = LinearEasing),
            )
            if (slideProgress.value >= 0.999f && currentPage < slideKinds.lastIndex) {
                goToPage(currentPage + 1)
            }
        }
    }

    suspend fun captureCurrentSlide1080x1920(): android.graphics.Bitmap? = runCatching {
        val cacheKey = "${targetYear}_${currentKind.name}_${useDebugFixtures}"
        val raw = slideExportLayer.toImageBitmap().asAndroidBitmap()
        if (raw.width <= 0 || raw.height <= 0) return@runCatching null
        val exportTop = when (currentKind) {
            RecapSlideKind.OPENING, RecapSlideKind.FINAL_SUMMARY -> animatedPalette.posterGround.toArgb()
            RecapSlideKind.TOP_TRACKS -> Color(0xFFF2FF49).toArgb()
            RecapSlideKind.QUIZ_NUMBER_ONE, RecapSlideKind.TOP_ARTIST -> Color(0xFF08080A).toArgb()
            else -> animatedPalette.bgTop.toArgb()
        }
        val exportBottom = when (currentKind) {
            RecapSlideKind.OPENING, RecapSlideKind.FINAL_SUMMARY -> animatedPalette.posterGround.toArgb()
            RecapSlideKind.TOP_TRACKS -> Color(0xFFF2FF49).toArgb()
            RecapSlideKind.QUIZ_NUMBER_ONE, RecapSlideKind.TOP_ARTIST -> Color(0xFF08080A).toArgb()
            else -> animatedPalette.bgBottom.toArgb()
        }
        val exportInk = if (currentKind == RecapSlideKind.TOP_TRACKS) Color(0xFF08080A).toArgb() else animatedPalette.onColor.toArgb()
        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            renderRecapSlideTo1080x1920(
                source = raw,
                bgTopArgb = exportTop,
                bgBottomArgb = exportBottom,
                onColorArgb = exportInk,
                watermarkText = copy.watermark,
            )
        }.also { RecapExportCache.put(cacheKey, it) }
    }.getOrNull()

    // Swipe-down dismiss transform (shrinks toward bottom-right corner and fades)
    val dismissFraction = (verticalDragOffset / 600f).coerceIn(0f, 1f)

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(RecapBaseDark)
            .graphicsLayer {
                val s = 1f - dismissFraction * 0.22f
                scaleX = s
                scaleY = s
                translationY = verticalDragOffset.coerceAtLeast(0f)
                translationX = dismissFraction * 36f
                alpha = (1f - dismissFraction * 0.65f).coerceIn(0.35f, 1f)
            }
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onDragEnd = {
                        if (verticalDragOffset > 200f) {
                            onClose()
                        } else {
                            verticalDragOffset = 0f
                        }
                    },
                    onDragCancel = { verticalDragOffset = 0f },
                    onVerticalDrag = { _, dragAmount ->
                        verticalDragOffset = (verticalDragOffset + dragAmount).coerceAtLeast(0f)
                    },
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        val isSmallScreen = maxWidth < 360.dp
        val isLargeScreen = maxWidth > 520.dp

        // Full-viewport background (seamless edge-to-edge poster color on poster slides)
        when (currentKind) {
            RecapSlideKind.OPENING, RecapSlideKind.FINAL_SUMMARY -> {
                Box(modifier = Modifier.fillMaxSize().background(animatedPalette.posterGround))
            }
            RecapSlideKind.TOP_TRACKS -> {
                Box(modifier = Modifier.fillMaxSize().background(Color(0xFFF2FF49)))
            }
            RecapSlideKind.QUIZ_NUMBER_ONE, RecapSlideKind.TOP_ARTIST -> {
                Box(modifier = Modifier.fillMaxSize().background(Color(0xFF08080A)))
            }
            else -> {
                RecapAnimatedBackground(
                    bgTop = animatedPalette.bgTop,
                    bgBottom = animatedPalette.bgBottom,
                    vibrant = animatedPalette.vibrant,
                    slideIndex = currentPage,
                    advanceDirection = advanceDirection,
                    reduceMotion = reduceMotion,
                    isPaused = isHolding,
                )
            }
        }

        // Centered phone-ratio container on tablets/foldables; full width on phones
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .then(
                    if (isLargeScreen) {
                        Modifier
                            .widthIn(max = 430.dp)
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(32.dp))
                    } else {
                        Modifier.fillMaxWidth()
                    },
                ),
        ) {
            // Story content area (recorded into slideExportLayer for 1080x1920 export)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(top = 72.dp, bottom = 56.dp)
                    .drawWithContent {
                        slideExportLayer.record {
                            this@drawWithContent.drawContent()
                        }
                        drawLayer(slideExportLayer)
                    },
            ) {
                if (report.historyStatus == RecapHistoryStatus.INSUFFICIENT) {
                    RecapInsufficientHistoryView(
                        year = targetYear,
                        copy = copy,
                        palette = animatedPalette,
                        playsNeeded = report.playsNeededForRecap,
                        isSmallScreen = isSmallScreen,
                    )
                } else {
                    HorizontalPager(
                        state = pagerState,
                        userScrollEnabled = false,
                        beyondViewportPageCount = 1,
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(currentPage, currentKind, slideKinds.size) {
                                detectTapGestures(
                                    onPress = {
                                        isHolding = true
                                        tryAwaitRelease()
                                        isHolding = false
                                    },
                                    onTap = { offset ->
                                        val isInteractiveSlide = currentKind == RecapSlideKind.QUIZ_NUMBER_ONE ||
                                            currentKind == RecapSlideKind.FINAL_SUMMARY
                                        if (!isInteractiveSlide) {
                                            when {
                                                offset.x < size.width * 0.33f -> goToPage(currentPage - 1)
                                                offset.x > size.width * 0.66f -> goToPage(currentPage + 1)
                                                // Center third: neutral (no navigation)
                                            }
                                        } else if (offset.x < size.width * 0.22f && currentPage > 0) {
                                            goToPage(currentPage - 1)
                                        }
                                    },
                                )
                            },
                    ) { page ->
                        val kind = slideKinds.getOrNull(page) ?: return@HorizontalPager
                        val isActive = page == currentPage
                        val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction).absoluteValue

                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    if (!reduceMotion) {
                                        translationY = -pageOffset * 16.dp.toPx()
                                        alpha = (1f - pageOffset * 0.65f).coerceIn(0f, 1f)
                                    }
                                },
                        ) {
                            when (kind) {
                                RecapSlideKind.OPENING -> Slide00Opening(
                                    isActive = isActive,
                                    report = report,
                                    copy = copy,
                                    palette = animatedPalette,
                                    isSmallScreen = isSmallScreen,
                                    reduceMotion = reduceMotion,
                                )
                                RecapSlideKind.TOTAL_TIME -> Slide01TotalTime(
                                    isActive = isActive,
                                    report = report,
                                    copy = copy,
                                    palette = animatedPalette,
                                    language = language,
                                    isSmallScreen = isSmallScreen,
                                    reduceMotion = reduceMotion,
                                )
                                RecapSlideKind.QUIZ_NUMBER_ONE -> Slide02QuizNumberOne(
                                    isActive = isActive,
                                    report = report,
                                    copy = copy,
                                    palette = animatedPalette,
                                    reduceMotion = reduceMotion,
                                    onQuizAnswered = {
                                        scope.launch {
                                            delay(2000L)
                                            if (pagerState.currentPage == page && page < slideKinds.lastIndex) {
                                                goToPage(page + 1)
                                            }
                                        }
                                    },
                                )
                                RecapSlideKind.NUMBER_ONE_TRACK_REVEAL -> Slide03NumberOneTrackReveal(
                                    isActive = isActive,
                                    report = report,
                                    copy = copy,
                                    palette = animatedPalette,
                                    isSmallScreen = isSmallScreen,
                                    reduceMotion = reduceMotion,
                                )
                                RecapSlideKind.TOP_TRACKS -> Slide04TopTracks(
                                    isActive = isActive,
                                    report = report,
                                    copy = copy,
                                    palette = animatedPalette,
                                    isSmallScreen = isSmallScreen,
                                    reduceMotion = reduceMotion,
                                )
                                RecapSlideKind.TOP_ARTIST -> Slide05TopArtist(
                                    isActive = isActive,
                                    report = report,
                                    copy = copy,
                                    palette = animatedPalette,
                                    language = language,
                                    isSmallScreen = isSmallScreen,
                                    reduceMotion = reduceMotion,
                                )
                                RecapSlideKind.TOP_ARTISTS -> Slide06TopArtists(
                                    isActive = isActive,
                                    report = report,
                                    copy = copy,
                                    palette = animatedPalette,
                                    isSmallScreen = isSmallScreen,
                                    reduceMotion = reduceMotion,
                                )
                                RecapSlideKind.TOP_ALBUMS -> Slide07TopAlbums(
                                    isActive = isActive,
                                    report = report,
                                    copy = copy,
                                    palette = animatedPalette,
                                    isSmallScreen = isSmallScreen,
                                    reduceMotion = reduceMotion,
                                )
                                RecapSlideKind.GENRES -> Slide08Genres(
                                    isActive = isActive,
                                    report = report,
                                    copy = copy,
                                    palette = animatedPalette,
                                    isSmallScreen = isSmallScreen,
                                    reduceMotion = reduceMotion,
                                )
                                RecapSlideKind.MONTHLY_EVOLUTION -> Slide09MonthlyEvolution(
                                    isActive = isActive,
                                    report = report,
                                    copy = copy,
                                    palette = animatedPalette,
                                    isSmallScreen = isSmallScreen,
                                    reduceMotion = reduceMotion,
                                )
                                RecapSlideKind.MUSICAL_AGE -> Slide10MusicalAge(
                                    isActive = isActive,
                                    report = report,
                                    copy = copy,
                                    palette = animatedPalette,
                                    isSmallScreen = isSmallScreen,
                                    reduceMotion = reduceMotion,
                                )
                                RecapSlideKind.LISTENER_PROFILE -> Slide11ListenerProfile(
                                    isActive = isActive,
                                    report = report,
                                    copy = copy,
                                    palette = animatedPalette,
                                    isSmallScreen = isSmallScreen,
                                    reduceMotion = reduceMotion,
                                )
                                RecapSlideKind.FINAL_SUMMARY -> Slide12FinalSummary(
                                    report = report,
                                    copy = copy,
                                    palette = animatedPalette,
                                    isSmallScreen = isSmallScreen,
                                    onShare = {
                                        scope.launch {
                                            val bmp = captureCurrentSlide1080x1920()
                                            val shared = bmp != null && shareRecapBitmap(context, bmp, copy.watermark)
                                            if (!shared) {
                                                Toast.makeText(context, copy.saveErrorToast, Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    },
                                    onSaveImage = {
                                        scope.launch {
                                            val bmp = captureCurrentSlide1080x1920()
                                            val ok = bmp != null && saveRecapBitmapToGallery(
                                                context = context,
                                                bitmap = bmp,
                                                filename = "verso-encore-$targetYear-summary.png",
                                            )
                                            Toast.makeText(
                                                context,
                                                if (ok) copy.savedToast else copy.saveErrorToast,
                                                Toast.LENGTH_SHORT,
                                            ).show()
                                        }
                                    },
                                    onCreatePlaylist = {
                                        val songs = report.topYearPlaylistSongs
                                        if (songs.isNotEmpty()) {
                                            onCreateTopPlaylist(copy.playlistName, songs)
                                            Toast.makeText(context, copy.playlistCreatedToast, Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    onReplay = {
                                        goToPage(0)
                                    },
                                )
                            }
                        }
                    }
                }
            }

            // Chrome overlay (progress bars, #VERSOENCORE tag, top-right controls, discrete bottom share)
            // Adapts ink cleanly for light yellow poster slide (TOP_TRACKS)
            val isLightPosterSlide = currentKind == RecapSlideKind.TOP_TRACKS
            val chromeInk = if (isLightPosterSlide) Color(0xFF08080A) else animatedPalette.onColor
            val chromePillBg = if (isLightPosterSlide) Color.Black.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.24f)
            val chromeAlpha = if (isHolding) 0f else 1f
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 10.dp)
                    .alpha(chromeAlpha),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    // Segmented 3dp progress bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        slideKinds.forEachIndexed { index, _ ->
                            val fillFraction = when {
                                index < currentPage -> 1f
                                index == currentPage -> {
                                    if (slideDurationMs == 0 || report.historyStatus == RecapHistoryStatus.INSUFFICIENT) {
                                        1f
                                    } else {
                                        slideProgress.value
                                    }
                                }
                                else -> 0f
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(3.dp)
                                    .clip(RoundedCornerShape(ElovaireRadii.pill))
                                    .background(chromeInk.copy(alpha = 0.30f))
                                    .elovaireClickable { goToPage(index) },
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .fillMaxWidth(fillFraction.coerceIn(0f, 1f))
                                        .clip(RoundedCornerShape(ElovaireRadii.pill))
                                        .background(chromeInk),
                                )
                            }
                        }
                    }

                    // Top controls row: #VERSOENCORE brand tag + Debug toggle (debug only) + Sound & Close pill
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = copy.brandTag,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = (-0.3).sp,
                                ),
                                color = chromeInk,
                            )
                            if (BuildConfig.DEBUG) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(ElovaireRadii.pill))
                                        .background(
                                            if (useDebugFixtures) animatedPalette.vibrant
                                            else chromePillBg,
                                        )
                                        .border(
                                            1.dp,
                                            chromeInk.copy(alpha = 0.16f),
                                            RoundedCornerShape(ElovaireRadii.pill),
                                        )
                                        .elovaireClickable { useDebugFixtures = !useDebugFixtures }
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                ) {
                                    Text(
                                        text = copy.debugButton,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (useDebugFixtures && animatedPalette.vibrant.luminance() > 0.5f) {
                                            RecapBaseDark
                                        } else {
                                            chromeInk
                                        },
                                    )
                                }
                            }
                        }

                        // Translucent top-right pill (matches home screen top bar)
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(ElovaireRadii.pill))
                                .background(chromePillBg)
                                .border(
                                    width = 1.dp,
                                    color = chromeInk.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(ElovaireRadii.pill),
                                ),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            // Manual advance accessibility toggle
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .semantics {
                                        role = Role.Button
                                        contentDescription = if (manualAdvance) copy.cdManualAdvanceOn else copy.cdManualAdvanceOff
                                    }
                                    .elovaireClickable { manualAdvance = !manualAdvance },
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    painter = painterResource(
                                        id = if (manualAdvance) R.drawable.ic_lucide_play else R.drawable.ic_lucide_pause,
                                    ),
                                    contentDescription = null,
                                    tint = if (manualAdvance && !isLightPosterSlide) animatedPalette.vibrant else chromeInk,
                                    modifier = Modifier.size(16.dp),
                                )
                            }

                            // Sound toggle
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .semantics {
                                        role = Role.Button
                                        contentDescription = if (isMuted) copy.cdUnmute else copy.cdMute
                                    }
                                    .elovaireClickable { isMuted = !isMuted },
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    painter = painterResource(
                                        id = if (isMuted) R.drawable.ic_lucide_volume_x else R.drawable.ic_lucide_volume_2,
                                    ),
                                    contentDescription = null,
                                    tint = chromeInk,
                                    modifier = Modifier.size(18.dp),
                                )
                            }

                            // Close button
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .semantics {
                                        role = Role.Button
                                        contentDescription = copy.cdClose
                                    }
                                    .elovaireClickable(onClick = onClose),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_lucide_x),
                                    contentDescription = null,
                                    tint = chromeInk,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }

                // Bottom bar: discrete share icon for current slide (except Final Summary which has full actions)
                if (report.historyStatus != RecapHistoryStatus.INSUFFICIENT && currentKind != RecapSlideKind.FINAL_SUMMARY) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(chromePillBg)
                                .border(1.dp, chromeInk.copy(alpha = 0.14f), CircleShape)
                                .semantics {
                                    role = Role.Button
                                    contentDescription = copy.cdShareSlide
                                }
                                .elovaireClickable {
                                    scope.launch {
                                        val bmp = captureCurrentSlide1080x1920()
                                        val shared = bmp != null && shareRecapBitmap(context, bmp, copy.watermark)
                                        if (!shared) {
                                            Toast.makeText(context, copy.saveErrorToast, Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_lucide_share_2),
                                contentDescription = null,
                                tint = chromeInk.copy(alpha = 0.90f),
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                } else {
                    Spacer(Modifier.height(1.dp))
                }
            }
        }
    }
}

private fun durationMsForSlide(kind: RecapSlideKind): Int = when (kind) {
    RecapSlideKind.TOP_TRACKS,
    RecapSlideKind.TOP_ARTISTS,
    RecapSlideKind.TOP_ALBUMS,
    -> 7500
    RecapSlideKind.QUIZ_NUMBER_ONE,
    RecapSlideKind.FINAL_SUMMARY,
    -> 0
    else -> 5000
}

private fun protagonistArtUriForSlide(
    kind: RecapSlideKind,
    report: RecapReport,
): Uri? = when (kind) {
    RecapSlideKind.OPENING -> null
    RecapSlideKind.TOP_ARTIST,
    RecapSlideKind.TOP_ARTISTS,
    -> report.topArtistSpotlight?.artUri ?: report.topTracks.firstOrNull()?.song?.artUri
    RecapSlideKind.TOP_ALBUMS -> report.topAlbums.firstOrNull()?.artUri ?: report.topTracks.firstOrNull()?.song?.artUri
    RecapSlideKind.MONTHLY_EVOLUTION -> report.monthlyEvolution.maxByOrNull { it.minutes }?.topTrackArtUri
        ?: report.topTracks.firstOrNull()?.song?.artUri
    else -> report.topTracks.firstOrNull()?.song?.artUri ?: report.topArtistSpotlight?.artUri
}
