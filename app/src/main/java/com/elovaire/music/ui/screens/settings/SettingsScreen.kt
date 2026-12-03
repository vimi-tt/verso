package elovaire.music.droidbeauty.app.ui.screens

import elovaire.music.droidbeauty.app.ui.i18n.*
import elovaire.music.droidbeauty.app.ui.interaction.elovaireClickable
import elovaire.music.droidbeauty.app.domain.model.UpscalerSettings
import elovaire.music.droidbeauty.app.ui.screens.common.ModuleCard
import elovaire.music.droidbeauty.app.ui.screens.common.SectionTitleRow

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.SystemClock
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import kotlinx.coroutines.launch
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.border
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import elovaire.music.droidbeauty.app.R
import elovaire.music.droidbeauty.app.data.library.LibraryFolderSelection
import elovaire.music.droidbeauty.app.data.playback.EqValuePolicy
import elovaire.music.droidbeauty.app.data.update.AppUpdateUiState
import elovaire.music.droidbeauty.app.data.update.UpdateController
import elovaire.music.droidbeauty.app.domain.model.AppLanguage
import elovaire.music.droidbeauty.app.domain.model.EqSettings
import elovaire.music.droidbeauty.app.domain.model.TextSizePreset
import elovaire.music.droidbeauty.app.domain.model.ThemeMode
import elovaire.music.droidbeauty.app.ui.i18n.SettingsLanguageCopy
import elovaire.music.droidbeauty.app.ui.i18n.commonUiCopy
import elovaire.music.droidbeauty.app.ui.i18n.equalizerStatusLabel
import elovaire.music.droidbeauty.app.ui.i18n.equalizerCustomLabel
import elovaire.music.droidbeauty.app.ui.i18n.localizedEqualizerPreset
import elovaire.music.droidbeauty.app.ui.i18n.libraryFoldersCopy
import elovaire.music.droidbeauty.app.ui.i18n.libraryScanStatusCopy
import elovaire.music.droidbeauty.app.ui.i18n.LocalAppLanguage
import elovaire.music.droidbeauty.app.ui.i18n.privacyPolicyCopy
import elovaire.music.droidbeauty.app.ui.i18n.privacyPolicySettingsSubtitle
import elovaire.music.droidbeauty.app.ui.i18n.rootUiCopy
import elovaire.music.droidbeauty.app.ui.i18n.settingsCopy
import elovaire.music.droidbeauty.app.ui.i18n.nowPlayingBarStyleCopy
import elovaire.music.droidbeauty.app.ui.i18n.audiobookSettingsCopy
import elovaire.music.droidbeauty.app.ui.i18n.smartPlaylistSettingsCopy
import elovaire.music.droidbeauty.app.ui.i18n.updateActionCopy
import elovaire.music.droidbeauty.app.ui.i18n.settingsAccessibilityCopy
import elovaire.music.droidbeauty.app.ui.interaction.elovaireActionBump
import elovaire.music.droidbeauty.app.ui.interaction.elovairePillActionMotion
import elovaire.music.droidbeauty.app.ui.interaction.rememberElovaireInteractionSource
import elovaire.music.droidbeauty.app.ui.motion.MotionDuration
import elovaire.music.droidbeauty.app.ui.motion.MotionEasing
import elovaire.music.droidbeauty.app.ui.motion.elovaireListReveal
import elovaire.music.droidbeauty.app.ui.motion.PopupCardMotionHost
import elovaire.music.droidbeauty.app.ui.motion.rememberMotionRevealRegistry
import elovaire.music.droidbeauty.app.ui.motion.rememberMotionSpecs
import elovaire.music.droidbeauty.app.ui.motion.rememberMotionTransitions
import elovaire.music.droidbeauty.app.ui.theme.ElovaireRadii
import elovaire.music.droidbeauty.app.ui.theme.ElovaireSpacing
import elovaire.music.droidbeauty.app.ui.theme.InkText
import elovaire.music.droidbeauty.app.ui.theme.ToggleEnabledGreen
import kotlin.math.roundToInt
import kotlinx.coroutines.delay

private enum class SettingsCategory {
    APPEARANCE,
    SOUND,
    QUALITY_STORAGE,
    ACCOUNTS,
    BACKUP,
    OTHER,
}

@Composable
internal fun SettingsScreen(
    themeMode: ThemeMode,
    textSizePreset: TextSizePreset,
    appLanguage: AppLanguage,
    eqSettings: EqSettings,
    libraryScanIsLoading: Boolean,
    libraryScanProgress: Float,
    libraryScanError: String?,
    libraryScanPermissionGranted: Boolean,
    libraryContentRevision: String,
    volumeNormalizationEnabled: Boolean,
    onlineLyricsEnabled: Boolean,
    crossfadeDurationMs: Long,
    crossfadeSilenceThresholdDb: Float,
    upscalerSettings: UpscalerSettings,
    bottomPadding: Dp,
    onBack: () -> Unit,
    onThemeModeSelected: (ThemeMode) -> Unit,
    onTextSizePresetSelected: (TextSizePreset) -> Unit,
    onAppLanguageSelected: (AppLanguage) -> Unit,
    onVolumeNormalizationChanged: (Boolean) -> Unit,
    onOnlineLyricsChanged: (Boolean) -> Unit,
    onOpenEqualizer: () -> Unit,
    onOpenCrossfade: () -> Unit,
    onOpenUpscaler: () -> Unit,
    onOpenAudiobookSettings: () -> Unit,
    onOpenLibraryFolders: () -> Unit,
    onOpenManagePlaylists: () -> Unit,
    onOpenSmartPlaylistSettings: () -> Unit,
    onOpenNowPlayingBarStyle: () -> Unit,
    onOpenHomeLayout: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
    onOpenChangelog: () -> Unit,
    onScanLibrary: () -> Unit,
    updateController: UpdateController,
    youTubeAccountState: elovaire.music.droidbeauty.app.data.youtube.YouTubeAccountUiState = elovaire.music.droidbeauty.app.data.youtube.YouTubeAccountUiState(),
    onOpenYouTubeLogin: () -> Unit = {},
    onSyncYouTubeAccount: () -> Unit = {},
    onSignOutYouTube: () -> Unit = {},
    youTubeQualityState: elovaire.music.droidbeauty.app.data.youtube.YouTubeQualitySettings = elovaire.music.droidbeauty.app.data.youtube.YouTubeQualitySettings(),
    onWifiStreamingQualitySelected: (com.verso.innertube.stream.AudioPreference) -> Unit = {},
    onCellularStreamingQualitySelected: (com.verso.innertube.stream.AudioPreference) -> Unit = {},
    onDownloadQualitySelected: (com.verso.innertube.stream.AudioPreference) -> Unit = {},
    onWifiOnlyDownloadsChanged: (Boolean) -> Unit = {},
    onAutoDownloadLikedOnWifiChanged: (Boolean) -> Unit = {},
    onPreferredLyricsProviderSelected: (elovaire.music.droidbeauty.app.data.youtube.LyricsProviderPreference) -> Unit = {},
    musicCacheSizeBytes: Long = 0L,
    downloadsSizeBytes: Long = 0L,
    onClearMusicCache: () -> Unit = {},
    onClearDownloads: () -> Unit = {},
    lastFmState: elovaire.music.droidbeauty.app.data.youtube.LastFmAccountState = elovaire.music.droidbeauty.app.data.youtube.LastFmAccountState(),
    onSignInLastFm: (String, String) -> Unit = { _, _ -> },
    onToggleLastFmScrobble: (Boolean) -> Unit = {},
    onSignOutLastFm: () -> Unit = {},
    onClearLastFmError: () -> Unit = {},
    listenBrainzState: elovaire.music.droidbeauty.app.data.youtube.ListenBrainzAccountState = elovaire.music.droidbeauty.app.data.youtube.ListenBrainzAccountState(),
    onSignInListenBrainz: (String) -> Unit = {},
    onToggleListenBrainzScrobble: (Boolean) -> Unit = {},
    onSignOutListenBrainz: () -> Unit = {},
    onClearListenBrainzError: () -> Unit = {},
    discordRpcState: elovaire.music.droidbeauty.app.data.discord.DiscordRpcAccountState = elovaire.music.droidbeauty.app.data.discord.DiscordRpcAccountState(),
    onSignInDiscord: (String) -> Unit = {},
    onToggleDiscordRpc: (Boolean) -> Unit = {},
    onToggleDiscordTimestamps: (Boolean) -> Unit = {},
    onToggleDiscordButtons: (Boolean) -> Unit = {},
    onToggleDiscordShowWhenPaused: (Boolean) -> Unit = {},
    onSignOutDiscord: () -> Unit = {},
    onClearDiscordError: () -> Unit = {},
    onSyncYouTubeHistoryChanged: (Boolean) -> Unit = {},
    onExportLibraryJson: () -> String = { "{}" },
    onImportLibraryJson: suspend (String) -> Int = { 0 },
    onImportPlaylistLink: suspend (String, String?) -> Int = { _, _ -> 0 },
    scrollToAccounts: Boolean = false,
) {
    val hubListState = rememberElovaireLazyListState("settings_hub")
    var selectedCategory by rememberSaveable {
        mutableStateOf<SettingsCategory?>(if (scrollToAccounts) SettingsCategory.ACCOUNTS else null)
    }
    LaunchedEffect(scrollToAccounts) {
        if (scrollToAccounts) {
            selectedCategory = SettingsCategory.ACCOUNTS
        }
    }
    BackHandler(enabled = selectedCategory != null && !scrollToAccounts) {
        selectedCategory = null
    }
    val copy = remember(appLanguage) { settingsCopy(appLanguage) }
    val commonCopy = remember(appLanguage) { commonUiCopy(appLanguage) }
    val qualityCopy = remember(appLanguage) {
        elovaire.music.droidbeauty.app.ui.i18n.youtubeQualityCopy(appLanguage)
    }
    val styleCopy = remember(appLanguage) { nowPlayingBarStyleCopy(appLanguage) }
    val upscalerCopy = elovaire.music.droidbeauty.app.ui.i18n.upscalerCopy(appLanguage)
    val upscalerStatusCopy = remember(appLanguage) { upscalerStateCopy(appLanguage) }
    val audiobookCopy = remember(appLanguage) { audiobookSettingsCopy(appLanguage) }
    val smartPlaylistCopy = remember(appLanguage) { smartPlaylistSettingsCopy(appLanguage) }
    val foldersCopy = remember(appLanguage) { libraryFoldersCopy(appLanguage) }
    val scanStatusCopy = remember(appLanguage) { libraryScanStatusCopy(appLanguage) }
    val motionTransitions = rememberMotionTransitions()
    val updateState by updateController.uiState.collectAsStateWithLifecycle()
    val accountsTitle = when (appLanguage) {
        AppLanguage.Portuguese -> "Contas"
        AppLanguage.Spanish -> "Cuentas"
        AppLanguage.French -> "Comptes"
        AppLanguage.German -> "Konten"
        AppLanguage.Italian -> "Account"
        else -> "Accounts"
    }
    val backupTitle = when (appLanguage) {
        AppLanguage.Portuguese -> "Backup e importação"
        AppLanguage.Spanish -> "Copia de seguridad e importación"
        AppLanguage.French -> "Sauvegarde et importation"
        AppLanguage.German -> "Backup & Import"
        AppLanguage.Italian -> "Backup e importazione"
        else -> "Backup & import"
    }
    fun categoryTitle(category: SettingsCategory): String = when (category) {
        SettingsCategory.APPEARANCE -> copy.appearance
        SettingsCategory.SOUND -> copy.sound
        SettingsCategory.QUALITY_STORAGE -> qualityCopy.sectionTitle
        SettingsCategory.ACCOUNTS -> accountsTitle
        SettingsCategory.BACKUP -> backupTitle
        SettingsCategory.OTHER -> copy.otherSettings
    }
    var scanPopupVisible by remember { mutableStateOf(false) }
    var scanPopupDone by remember { mutableStateOf(false) }
    var scanRequestId by remember { mutableStateOf(0) }
    var scanStartedAtMillis by remember { mutableStateOf(0L) }
    var scanStartingContentRevision by remember { mutableStateOf("") }
    var scanObservedLoading by remember { mutableStateOf(false) }

    LaunchedEffect(
        scanRequestId,
        scanPopupVisible,
        libraryScanIsLoading,
        libraryScanProgress,
        libraryScanError,
        libraryScanPermissionGranted,
        libraryContentRevision,
    ) {
        if (scanRequestId == 0 || !scanPopupVisible) return@LaunchedEffect
        val activeRequestId = scanRequestId
        if (libraryScanIsLoading) {
            scanObservedLoading = true
            scanPopupDone = false
            return@LaunchedEffect
        }
        val scanFinished = scanObservedLoading ||
            libraryScanProgress >= 1f ||
            libraryScanError != null ||
            !libraryScanPermissionGranted
        if (!scanFinished) return@LaunchedEffect

        delay(80L)
        if (!scanPopupVisible) return@LaunchedEffect
        val foundNewMedia = libraryScanError == null &&
            libraryContentRevision != scanStartingContentRevision
        if (foundNewMedia) {
            scanPopupDone = true
            delay(1_500L)
        } else {
            val visibleForMs = SystemClock.elapsedRealtime() - scanStartedAtMillis
            delay((1_500L - visibleForMs).coerceAtLeast(0L))
        }
        if (scanRequestId == activeRequestId) scanPopupVisible = false
    }
    val context = LocalContext.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        AnimatedContent(
            targetState = selectedCategory,
            transitionSpec = {
                val forward = targetState != null && initialState == null
                val enterOffset: (Int) -> Int = { width -> if (forward) width / 5 else -width / 8 }
                val exitOffset: (Int) -> Int = { width -> if (forward) -width / 8 else width / 5 }
                (slideInHorizontally(tween(220), enterOffset) + fadeIn(tween(200)))
                    .togetherWith(slideOutHorizontally(tween(180), exitOffset) + fadeOut(tween(150)))
            },
            label = "settings_category_transition",
            modifier = Modifier.fillMaxSize(),
        ) { activeCategory ->
            if (activeCategory == null) {
                val themeLabel = when (themeMode) {
                    ThemeMode.Light -> commonCopy.light
                    ThemeMode.Dark -> commonCopy.dark
                    ThemeMode.System -> commonCopy.system
                }
                val eqLabel = equalizerStatusLabel(
                    language = appLanguage,
                    presetName = eqSettings.matchingEqPresetName()?.let { localizedEqualizerPreset(it, appLanguage) }
                        ?: equalizerCustomLabel(appLanguage).takeIf { EqValuePolicy.hasSignalAlteringEffects(eqSettings) },
                )
                val crossfadeLabel = crossfadeSummary(
                    durationMs = crossfadeDurationMs,
                    silenceThresholdDb = crossfadeSilenceThresholdDb,
                    language = appLanguage,
                )
                val wifiQualityLabel = when (youTubeQualityState.wifiStreamingQuality) {
                    com.verso.innertube.stream.AudioPreference.HIGHEST -> qualityCopy.qualityHighest
                    com.verso.innertube.stream.AudioPreference.BALANCED -> qualityCopy.qualityBalanced
                    com.verso.innertube.stream.AudioPreference.LOWEST -> qualityCopy.qualityLowest
                }
                val downloadsSizeLabel = remember(downloadsSizeBytes, context) {
                    android.text.format.Formatter.formatShortFileSize(context, downloadsSizeBytes)
                }
                val connectedAccounts = remember(
                    youTubeAccountState.isLoggedIn,
                    lastFmState.isLoggedIn,
                    listenBrainzState.isLoggedIn,
                    discordRpcState.isLoggedIn,
                ) {
                    buildList {
                        if (youTubeAccountState.isLoggedIn) add("YouTube Music")
                        if (lastFmState.isLoggedIn) add("Last.fm")
                        if (listenBrainzState.isLoggedIn) add("ListenBrainz")
                        if (discordRpcState.isLoggedIn) add("Discord")
                    }
                }
                val accountsSubtitle = if (connectedAccounts.isNotEmpty()) {
                    connectedAccounts.joinToString(" • ")
                } else {
                    "YouTube Music, Last.fm, ListenBrainz, Discord"
                }
                val backupSubtitle = when (appLanguage) {
                    AppLanguage.Portuguese -> "Exportar biblioteca, importar playlists"
                    AppLanguage.Spanish -> "Exportar biblioteca, importar playlists"
                    AppLanguage.French -> "Exporter la bibliothèque, importer"
                    AppLanguage.German -> "Mediathek exportieren, Playlists importieren"
                    AppLanguage.Italian -> "Esporta libreria, importa playlist"
                    else -> "Export library, import playlists"
                }
                val otherSubtitle = "${copy.checkForUpdatesTitle} • ${copy.changelog}"

                Box(modifier = Modifier.fillMaxSize()) {
                    LazyColumn(
                        state = hubListState,
                        overscrollEffect = null,
                        modifier = Modifier
                            .fillMaxSize()
                            .ensureSingleItemRubberBand(hubListState),
                        contentPadding = PaddingValues(
                            start = ElovaireSpacing.screenHorizontalPadding,
                            top = topBarOccupiedHeight() + ElovaireSpacing.sm,
                            end = ElovaireSpacing.screenHorizontalPadding,
                            bottom = bottomPadding + buttonNavigationScrollBoost() + ElovaireSpacing.xl,
                        ),
                        verticalArrangement = Arrangement.spacedBy(ElovaireSpacing.sm),
                    ) {
                        items(
                            items = SettingsCategory.entries,
                            key = { it.name },
                        ) { category ->
                            val (iconResId, subtitle) = when (category) {
                                SettingsCategory.APPEARANCE -> R.drawable.ic_lucide_palette to "$themeLabel • ${copy.currentlyUsed}"
                                SettingsCategory.SOUND -> R.drawable.ic_lucide_volume_2 to "EQ: $eqLabel • $crossfadeLabel"
                                SettingsCategory.QUALITY_STORAGE -> R.drawable.ic_lucide_network to "$wifiQualityLabel • $downloadsSizeLabel"
                                SettingsCategory.ACCOUNTS -> R.drawable.ic_lucide_user_round to accountsSubtitle
                                SettingsCategory.BACKUP -> R.drawable.ic_lucide_download to backupSubtitle
                                SettingsCategory.OTHER -> R.drawable.ic_lucide_settings to otherSubtitle
                            }
                            SettingsCategoryCard(
                                title = categoryTitle(category),
                                subtitle = subtitle,
                                iconResId = iconResId,
                                onClick = { selectedCategory = category },
                            )
                        }

                        item(key = "settings_hub_footer") {
                            SettingsBrandFooter(
                                changelogLabel = copy.changelog,
                                onOpenChangelog = onOpenChangelog,
                            )
                        }
                    }
                    FastScrollbar(
                        state = hubListState,
                        topInset = topBarOccupiedHeight() + 8.dp,
                        bottomInset = bottomPadding + buttonNavigationScrollBoost(),
                    )
                }
            } else {
                val categoryListState = rememberElovaireLazyListState("settings_cat_${activeCategory.name}")
                Box(modifier = Modifier.fillMaxSize()) {
                    LazyColumn(
                        state = categoryListState,
                        overscrollEffect = null,
                        modifier = Modifier
                            .fillMaxSize()
                            .ensureSingleItemRubberBand(categoryListState),
                        contentPadding = PaddingValues(
                            start = ElovaireSpacing.screenHorizontalPadding,
                            top = topBarOccupiedHeight() + ElovaireSpacing.sm,
                            end = ElovaireSpacing.screenHorizontalPadding,
                            bottom = bottomPadding + buttonNavigationScrollBoost() + ElovaireSpacing.xl,
                        ),
                        verticalArrangement = Arrangement.spacedBy(ElovaireSpacing.xl),
                    ) {
                        if (activeCategory == SettingsCategory.ACCOUNTS) {

            item(key = "settings_accounts_youtube") {
                val ytAccountCopy = remember(appLanguage) {
                    elovaire.music.droidbeauty.app.ui.i18n.youtubeAccountCopy(appLanguage)
                }
                ModuleCard {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        if (!youTubeAccountState.isLoggedIn) {
                            SettingNavigationRow(
                                title = ytAccountCopy.signInLabel,
                                subtitle = ytAccountCopy.signInSubtitle,
                                onClick = onOpenYouTubeLogin,
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
                            )
                        } else {
                            val identityTitle = youTubeAccountState.accountName
                                ?.takeIf { it.isNotBlank() }
                                ?: ytAccountCopy.accountTitle
                            val identitySubtitle = youTubeAccountState.accountHandle
                                ?.takeIf { it.isNotBlank() }
                                ?: ytAccountCopy.connectedLabel
                            SettingActionRow(
                                title = identityTitle,
                                subtitle = identitySubtitle,
                                actionLabel = if (youTubeAccountState.isSyncing) {
                                    ytAccountCopy.syncingLabel
                                } else {
                                    ytAccountCopy.syncNowLabel
                                },
                                enabled = !youTubeAccountState.isSyncing,
                                onAction = onSyncYouTubeAccount,
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
                            )
                            SettingToggleRow(
                                title = when (appLanguage) {
                                    AppLanguage.Portuguese -> "Enviar histórico ao YouTube"
                                    AppLanguage.Spanish -> "Enviar historial a YouTube"
                                    else -> "Send history to YouTube"
                                },
                                subtitle = when (appLanguage) {
                                    AppLanguage.Portuguese -> "Registra reproduções na conta para o Recap do YouTube"
                                    AppLanguage.Spanish -> "Registra reproducciones en tu cuenta para el Recap de YouTube"
                                    else -> "Reports plays to your account for YouTube Recap"
                                },
                                enabled = youTubeQualityState.syncPlaybackHistoryToYouTube,
                                onEnabledChanged = onSyncYouTubeHistoryChanged,
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
                            )
                            SettingActionRow(
                                title = ytAccountCopy.signOutLabel,
                                subtitle = "",
                                actionLabel = ytAccountCopy.signOutLabel,
                                onAction = onSignOutYouTube,
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
                            )
                        }
                    }
                }
            }

            item {
                var showLastFmDialog by remember { mutableStateOf(false) }
                val isPt = appLanguage == AppLanguage.Portuguese
                val isEs = appLanguage == AppLanguage.Spanish
                val lastFmSubtitle = when {
                    lastFmState.isLoggedIn -> "@${lastFmState.username}"
                    isPt -> "Envie suas reproduções para sua conta"
                    isEs -> "Envía tus reproducciones a tu cuenta"
                    else -> "Scrobble your plays to your account"
                }
                val connectLabel = when {
                    isPt -> "Conectar"
                    isEs -> "Conectar"
                    else -> "Connect"
                }
                val scrobbleTitle = when {
                    isPt -> "Scrobbling automático"
                    isEs -> "Scrobbling automático"
                    else -> "Automatic scrobbling"
                }
                val scrobbleSubtitle = when {
                    isPt -> "Registra músicas após 30s de reprodução"
                    isEs -> "Registra canciones tras 30s de reproducción"
                    else -> "Scrobble tracks after 30s of playback"
                }
                ModuleCard {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        if (!lastFmState.isLoggedIn) {
                            SettingActionRow(
                                title = "Last.fm",
                                subtitle = lastFmSubtitle,
                                actionLabel = connectLabel,
                                onAction = {
                                    onClearLastFmError()
                                    showLastFmDialog = true
                                },
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
                            )
                        } else {
                            SettingToggleRow(
                                title = "Last.fm (${lastFmState.username})",
                                subtitle = "$scrobbleTitle • $scrobbleSubtitle",
                                enabled = lastFmState.scrobbleEnabled,
                                onEnabledChanged = onToggleLastFmScrobble,
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
                            )
                            val signOutLabel = when {
                                isPt -> "Sair"
                                isEs -> "Cerrar sesión"
                                else -> "Sign out"
                            }
                            SettingActionRow(
                                title = signOutLabel,
                                subtitle = "",
                                actionLabel = signOutLabel,
                                onAction = onSignOutLastFm,
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
                            )
                        }
                    }
                }

                if (showLastFmDialog && !lastFmState.isLoggedIn) {
                    var username by remember { mutableStateOf(lastFmState.username) }
                    var password by remember { mutableStateOf("") }
                    androidx.compose.material3.AlertDialog(
                        onDismissRequest = { showLastFmDialog = false },
                        title = { Text(text = "Last.fm") },
                        text = {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                androidx.compose.material3.OutlinedTextField(
                                    value = username,
                                    onValueChange = { username = it },
                                    label = { Text(if (isPt) "Usuário" else "Username") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                                androidx.compose.material3.OutlinedTextField(
                                    value = password,
                                    onValueChange = { password = it },
                                    label = { Text(if (isPt) "Senha" else "Password") },
                                    visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                                if (!lastFmState.errorMessage.isNullOrBlank()) {
                                    Text(
                                        text = lastFmState.errorMessage,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.error,
                                    )
                                }
                            }
                        },
                        confirmButton = {
                            androidx.compose.material3.TextButton(
                                enabled = !lastFmState.isSigningIn,
                                onClick = {
                                    onSignInLastFm(username, password)
                                },
                            ) {
                                Text(if (lastFmState.isSigningIn) "..." else connectLabel)
                            }
                        },
                        dismissButton = {
                            androidx.compose.material3.TextButton(
                                onClick = { showLastFmDialog = false },
                            ) {
                                Text(if (isPt) "Cancelar" else "Cancel")
                            }
                        },
                    )
                }
            }

            item {
                var showListenBrainzDialog by remember { mutableStateOf(false) }
                val isPt = appLanguage == AppLanguage.Portuguese
                val isEs = appLanguage == AppLanguage.Spanish
                val connectLabel = when {
                    isPt -> "Conectar"
                    isEs -> "Conectar"
                    else -> "Connect"
                }
                val scrobbleTitle = when {
                    isPt -> "Scrobbling automático"
                    isEs -> "Scrobbling automático"
                    else -> "Automatic scrobbling"
                }
                val scrobbleSubtitle = when {
                    isPt -> "Registra músicas após 30s de reprodução"
                    isEs -> "Registra canciones tras 30s de reproducción"
                    else -> "Scrobble tracks after 30s of playback"
                }
                val lbSubtitle = when {
                    listenBrainzState.isLoggedIn -> "@${listenBrainzState.username}"
                    isPt -> "Alternativa aberta de scrobbling com token"
                    isEs -> "Alternativa abierta de scrobbling con token"
                    else -> "Open scrobbling alternative with user token"
                }
                ModuleCard {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        if (!listenBrainzState.isLoggedIn) {
                            SettingActionRow(
                                title = "ListenBrainz",
                                subtitle = lbSubtitle,
                                actionLabel = connectLabel,
                                onAction = {
                                    onClearListenBrainzError()
                                    showListenBrainzDialog = true
                                },
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
                            )
                        } else {
                            SettingToggleRow(
                                title = "ListenBrainz (${listenBrainzState.username})",
                                subtitle = "$scrobbleTitle • $scrobbleSubtitle",
                                enabled = listenBrainzState.scrobbleEnabled,
                                onEnabledChanged = onToggleListenBrainzScrobble,
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
                            )
                            val signOutLabel = when {
                                isPt -> "Sair"
                                isEs -> "Cerrar sesión"
                                else -> "Sign out"
                            }
                            SettingActionRow(
                                title = signOutLabel,
                                subtitle = "",
                                actionLabel = signOutLabel,
                                onAction = onSignOutListenBrainz,
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
                            )
                        }
                    }
                }

                if (showListenBrainzDialog && !listenBrainzState.isLoggedIn) {
                    var token by remember { mutableStateOf("") }
                    androidx.compose.material3.AlertDialog(
                        onDismissRequest = { showListenBrainzDialog = false },
                        title = { Text(text = "ListenBrainz") },
                        text = {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                androidx.compose.material3.OutlinedTextField(
                                    value = token,
                                    onValueChange = { token = it },
                                    label = {
                                        Text(
                                            when {
                                                isPt -> "Token de usuário"
                                                isEs -> "Token de usuario"
                                                else -> "User token"
                                            },
                                        )
                                    },
                                    visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                                if (!listenBrainzState.errorMessage.isNullOrBlank()) {
                                    Text(
                                        text = listenBrainzState.errorMessage,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.error,
                                    )
                                }
                            }
                        },
                        confirmButton = {
                            androidx.compose.material3.TextButton(
                                enabled = !listenBrainzState.isSigningIn,
                                onClick = {
                                    onSignInListenBrainz(token)
                                },
                            ) {
                                Text(if (listenBrainzState.isSigningIn) "..." else connectLabel)
                            }
                        },
                        dismissButton = {
                            androidx.compose.material3.TextButton(
                                onClick = { showListenBrainzDialog = false },
                            ) {
                                Text(if (isPt) "Cancelar" else "Cancel")
                            }
                        },
                    )
                }
            }

            item {
                var showDiscordTokenDialog by remember { mutableStateOf(false) }
                var showDiscordWebLogin by remember { mutableStateOf(false) }
                val isPt = appLanguage == AppLanguage.Portuguese
                val isEs = appLanguage == AppLanguage.Spanish
                val discordSubtitle = when {
                    discordRpcState.isLoggedIn -> {
                        val statusText = if (discordRpcState.isConnected) {
                            when {
                                isPt -> "Conectado"
                                isEs -> "Conectado"
                                else -> "Connected"
                            }
                        } else if (discordRpcState.rpcEnabled) {
                            when {
                                isPt -> "Aguardando reprodução"
                                isEs -> "Esperando reproducción"
                                else -> "Ready for playback"
                            }
                        } else {
                            when {
                                isPt -> "Pausado"
                                isEs -> "En pausa"
                                else -> "Paused"
                            }
                        }
                        "@${discordRpcState.username} • $statusText"
                    }
                    isPt -> "Mostre o que você está ouvindo no seu perfil (Kizzy RPC)"
                    isEs -> "Muestra lo que estás escuchando en tu perfil (Kizzy RPC)"
                    else -> "Show what you are listening to on your profile (Kizzy RPC)"
                }
                val connectLabel = when {
                    isPt -> "Conectar"
                    isEs -> "Conectar"
                    else -> "Connect"
                }
                ModuleCard {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        if (!discordRpcState.isLoggedIn) {
                            SettingActionRow(
                                title = "Discord Rich Presence",
                                subtitle = discordSubtitle,
                                actionLabel = connectLabel,
                                onAction = {
                                    onClearDiscordError()
                                    showDiscordTokenDialog = true
                                },
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
                            )
                        } else {
                            val displayTitle = discordRpcState.displayName.ifBlank { discordRpcState.username }
                            SettingToggleRow(
                                title = "Discord ($displayTitle)",
                                subtitle = discordSubtitle,
                                enabled = discordRpcState.rpcEnabled,
                                onEnabledChanged = onToggleDiscordRpc,
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
                            )
                            if (discordRpcState.rpcEnabled) {
                                SettingToggleRow(
                                    title = when {
                                        isPt -> "Mostrar tempo da música"
                                        isEs -> "Mostrar tiempo de la canción"
                                        else -> "Show track progress"
                                    },
                                    subtitle = when {
                                        isPt -> "Exibe barra de tempo sincronizada no Discord"
                                        isEs -> "Muestra barra de tiempo sincronizada en Discord"
                                        else -> "Display live synced playback timestamps on Discord"
                                    },
                                    enabled = discordRpcState.showTimestamps,
                                    onEnabledChanged = onToggleDiscordTimestamps,
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
                                )
                                SettingToggleRow(
                                    title = when {
                                        isPt -> "Mostrar botão de ouvir"
                                        isEs -> "Mostrar botón para escuchar"
                                        else -> "Show listen button"
                                    },
                                    subtitle = when {
                                        isPt -> "Adiciona link para YouTube Music quando disponível"
                                        isEs -> "Añade enlace a YouTube Music cuando esté disponible"
                                        else -> "Include a YouTube Music link when available"
                                    },
                                    enabled = discordRpcState.showButtons,
                                    onEnabledChanged = onToggleDiscordButtons,
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
                                )
                                SettingToggleRow(
                                    title = when {
                                        isPt -> "Manter ao pausar"
                                        isEs -> "Mantener en pausa"
                                        else -> "Show while paused"
                                    },
                                    subtitle = when {
                                        isPt -> "Continua exibindo a música atual mesmo pausada"
                                        isEs -> "Sigue mostrando la canción actual incluso en pausa"
                                        else -> "Keep displaying the current track when playback is paused"
                                    },
                                    enabled = discordRpcState.showWhenPaused,
                                    onEnabledChanged = onToggleDiscordShowWhenPaused,
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
                                )
                            }
                            val signOutLabel = when {
                                isPt -> "Sair"
                                isEs -> "Cerrar sesión"
                                else -> "Sign out"
                            }
                            SettingActionRow(
                                title = signOutLabel,
                                subtitle = "",
                                actionLabel = signOutLabel,
                                onAction = onSignOutDiscord,
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
                            )
                        }
                    }
                }

                if (showDiscordTokenDialog && !discordRpcState.isLoggedIn) {
                    var token by remember { mutableStateOf("") }
                    androidx.compose.material3.AlertDialog(
                        onDismissRequest = { showDiscordTokenDialog = false },
                        title = { Text(text = "Discord Rich Presence") },
                        text = {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(
                                    text = when {
                                        isPt -> "Entre com sua conta Discord pelo navegador integrado ou cole seu token manualmente"
                                        isEs -> "Inicia sesión con tu cuenta de Discord en el navegador integrado o pega tu token manualmente"
                                        else -> "Sign in with your Discord account in the built-in browser or paste your token manually"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                androidx.compose.material3.OutlinedButton(
                                    onClick = {
                                        showDiscordTokenDialog = false
                                        showDiscordWebLogin = true
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text(
                                        text = when {
                                            isPt -> "Entrar com Discord"
                                            isEs -> "Iniciar sesión con Discord"
                                            else -> "Sign in with Discord"
                                        },
                                    )
                                }
                                androidx.compose.material3.OutlinedTextField(
                                    value = token,
                                    onValueChange = { token = it },
                                    label = { Text("Token") },
                                    visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                                if (!discordRpcState.errorMessage.isNullOrBlank()) {
                                    Text(
                                        text = discordRpcState.errorMessage,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.error,
                                    )
                                }
                            }
                        },
                        confirmButton = {
                            androidx.compose.material3.TextButton(
                                enabled = !discordRpcState.isSigningIn && token.isNotBlank(),
                                onClick = { onSignInDiscord(token) },
                            ) {
                                Text(if (discordRpcState.isSigningIn) "..." else connectLabel)
                            }
                        },
                        dismissButton = {
                            androidx.compose.material3.TextButton(
                                onClick = { showDiscordTokenDialog = false },
                            ) {
                                Text(if (isPt) "Cancelar" else "Cancel")
                            }
                        },
                    )
                }

                if (showDiscordWebLogin && !discordRpcState.isLoggedIn) {
                    var webProgress by remember { mutableStateOf(0) }
                    var webViewRef by remember { mutableStateOf<android.webkit.WebView?>(null) }
                    androidx.compose.ui.window.Dialog(
                        onDismissRequest = { showDiscordWebLogin = false },
                        properties = androidx.compose.ui.window.DialogProperties(
                            usePlatformDefaultWidth = false,
                            decorFitsSystemWindows = false,
                        ),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(MaterialTheme.colorScheme.background)
                                .statusBarsPadding()
                                .navigationBarsPadding(),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = ElovaireSpacing.md, vertical = ElovaireSpacing.sm),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(ElovaireSpacing.sm),
                            ) {
                                HeaderIconButton(
                                    iconResId = R.drawable.ic_lucide_chevron_left,
                                    contentDescription = elovaire.music.droidbeauty.app.ui.i18n.navigationAccessibilityCopy(appLanguage).back,
                                    showBackground = false,
                                    onClick = { showDiscordWebLogin = false },
                                )
                                Text(
                                    text = "Discord",
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f),
                                )
                                HeaderIconButton(
                                    iconResId = R.drawable.ic_lucide_refresh_cw,
                                    contentDescription = when {
                                        isPt -> "Recarregar"
                                        isEs -> "Recargar"
                                        else -> "Reload"
                                    },
                                    showBackground = false,
                                    onClick = { webViewRef?.reload() },
                                )
                            }
                            if (webProgress in 1..99) {
                                androidx.compose.material3.LinearProgressIndicator(
                                    progress = { webProgress / 100f },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(2.dp),
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                            androidx.compose.ui.viewinterop.AndroidView(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                factory = { ctx ->
                                    android.webkit.WebView(ctx).apply {
                                        layoutParams = android.view.ViewGroup.LayoutParams(
                                            android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                                            android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                                        )
                                        setBackgroundColor(android.graphics.Color.parseColor("#313338"))
                                        settings.javaScriptEnabled = true
                                        settings.domStorageEnabled = true
                                        settings.useWideViewPort = true
                                        settings.loadWithOverviewMode = true
                                        settings.javaScriptCanOpenWindowsAutomatically = true
                                        settings.mixedContentMode = android.webkit.WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                                        settings.userAgentString =
                                            "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36"
                                        val webView = this
                                        android.webkit.CookieManager.getInstance().apply {
                                            setAcceptCookie(true)
                                            setAcceptThirdPartyCookies(webView, true)
                                        }
                                        val captured = java.util.concurrent.atomic.AtomicBoolean(false)
                                        fun acceptToken(raw: String?) {
                                            val cleaned = raw
                                                ?.trim()
                                                ?.removeSurrounding("\"")
                                                ?.replace("\\\"", "")
                                                ?.trim()
                                                .orEmpty()
                                            if (
                                                cleaned.length > 20 &&
                                                cleaned != "null" &&
                                                !cleaned.startsWith("Bearer ", ignoreCase = true) &&
                                                captured.compareAndSet(false, true)
                                            ) {
                                                post {
                                                    showDiscordWebLogin = false
                                                    onSignInDiscord(cleaned)
                                                }
                                            }
                                        }
                                        val tokenExtractorJs = """
                                            (function() {
                                                try {
                                                    var t = window.localStorage && window.localStorage.getItem('token');
                                                    if (t) return t;
                                                    var iframe = document.createElement('iframe');
                                                    document.body.appendChild(iframe);
                                                    var it = iframe.contentWindow && iframe.contentWindow.localStorage && iframe.contentWindow.localStorage.getItem('token');
                                                    iframe.remove();
                                                    return it || '';
                                                } catch (e) { return ''; }
                                            })();
                                        """.trimIndent()
                                        fun tryExtractToken(view: android.webkit.WebView?) {
                                            if (captured.get() || view == null) return
                                            view.evaluateJavascript(tokenExtractorJs) { raw ->
                                                acceptToken(raw)
                                            }
                                        }
                                        webChromeClient = object : android.webkit.WebChromeClient() {
                                            override fun onProgressChanged(view: android.webkit.WebView?, newProgress: Int) {
                                                webProgress = newProgress
                                            }
                                        }
                                        webViewClient = object : android.webkit.WebViewClient() {
                                            override fun shouldOverrideUrlLoading(
                                                view: android.webkit.WebView?,
                                                request: android.webkit.WebResourceRequest?,
                                            ): Boolean {
                                                val targetUrl = request?.url?.toString().orEmpty()
                                                return if (targetUrl.startsWith("http://") || targetUrl.startsWith("https://")) {
                                                    false
                                                } else {
                                                    true
                                                }
                                            }

                                            override fun shouldInterceptRequest(
                                                view: android.webkit.WebView?,
                                                request: android.webkit.WebResourceRequest?,
                                            ): android.webkit.WebResourceResponse? {
                                                if (!captured.get() && request != null) {
                                                    val host = request.url?.host.orEmpty()
                                                    val path = request.url?.path.orEmpty()
                                                    if (host.endsWith("discord.com") && path.startsWith("/api/")) {
                                                        val auth = request.requestHeaders["Authorization"]
                                                            ?: request.requestHeaders["authorization"]
                                                        if (!auth.isNullOrBlank()) {
                                                            acceptToken(auth)
                                                        }
                                                    }
                                                }
                                                return super.shouldInterceptRequest(view, request)
                                            }

                                            override fun doUpdateVisitedHistory(
                                                view: android.webkit.WebView?,
                                                url: String?,
                                                isReload: Boolean,
                                            ) {
                                                super.doUpdateVisitedHistory(view, url, isReload)
                                                if (url != null && (url.contains("/channels") || url.contains("/app"))) {
                                                    tryExtractToken(view)
                                                }
                                            }

                                            override fun onPageFinished(view: android.webkit.WebView?, url: String?) {
                                                super.onPageFinished(view, url)
                                                if (url != null && (url.contains("/channels") || url.contains("/app"))) {
                                                    tryExtractToken(view)
                                                }
                                            }
                                        }
                                        webViewRef = this
                                        loadUrl("https://discord.com/login")
                                    }
                                },
                                onRelease = { view ->
                                    if (webViewRef === view) webViewRef = null
                                    view.stopLoading()
                                    view.destroy()
                                },
                            )
                        }
                    }
                }
            }
        }
        if (activeCategory == SettingsCategory.QUALITY_STORAGE) {
            item {
                val qualityCopy = remember(appLanguage) {
                    elovaire.music.droidbeauty.app.ui.i18n.youtubeQualityCopy(appLanguage)
                }
                fun qualityLabel(pref: com.verso.innertube.stream.AudioPreference): String =
                    when (pref) {
                        com.verso.innertube.stream.AudioPreference.HIGHEST -> qualityCopy.qualityHighest
                        com.verso.innertube.stream.AudioPreference.BALANCED -> qualityCopy.qualityBalanced
                        com.verso.innertube.stream.AudioPreference.LOWEST -> qualityCopy.qualityLowest
                    }
                var activeChoicePicker by remember { mutableStateOf<String?>(null) }
                val context = androidx.compose.ui.platform.LocalContext.current
                val powerManager = remember(context) {
                    context.getSystemService(android.content.Context.POWER_SERVICE) as? android.os.PowerManager
                }
                val isIgnoringBattery = remember(context, powerManager) {
                    powerManager?.isIgnoringBatteryOptimizations(context.packageName) == true
                }
                val isPt = appLanguage == AppLanguage.Portuguese
                val isEs = appLanguage == AppLanguage.Spanish
                ModuleCard {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        SettingActionRow(
                            title = qualityCopy.wifiQualityTitle,
                            subtitle = qualityLabel(youTubeQualityState.wifiStreamingQuality),
                            actionLabel = qualityLabel(youTubeQualityState.wifiStreamingQuality),
                            onAction = { activeChoicePicker = "wifi" },
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
                        )
                        SettingActionRow(
                            title = qualityCopy.cellularQualityTitle,
                            subtitle = qualityLabel(youTubeQualityState.cellularStreamingQuality),
                            actionLabel = qualityLabel(youTubeQualityState.cellularStreamingQuality),
                            onAction = { activeChoicePicker = "cellular" },
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
                        )
                        SettingActionRow(
                            title = qualityCopy.downloadQualityTitle,
                            subtitle = qualityLabel(youTubeQualityState.downloadQuality),
                            actionLabel = qualityLabel(youTubeQualityState.downloadQuality),
                            onAction = { activeChoicePicker = "download" },
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
                        )
                        SettingToggleRow(
                            title = qualityCopy.wifiOnlyDownloadsTitle,
                            subtitle = qualityCopy.wifiOnlyDownloadsSubtitle,
                            enabled = youTubeQualityState.wifiOnlyDownloads,
                            onEnabledChanged = onWifiOnlyDownloadsChanged,
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
                        )
                        SettingToggleRow(
                            title = when {
                                isPt -> "Baixar curtidas no Wi-Fi"
                                isEs -> "Descargar favoritos en Wi-Fi"
                                else -> "Auto-download liked on Wi-Fi"
                            },
                            subtitle = when {
                                isPt -> "Salva faixas curtidas automaticamente no Wi-Fi"
                                isEs -> "Guarda canciones favoritas automáticamente en Wi-Fi"
                                else -> "Save liked tracks automatically on Wi-Fi"
                            },
                            enabled = youTubeQualityState.autoDownloadLikedOnWifi,
                            onEnabledChanged = onAutoDownloadLikedOnWifiChanged,
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
                        )
                        val currentProviderLabel = when (youTubeQualityState.preferredLyricsProvider) {
                            elovaire.music.droidbeauty.app.data.youtube.LyricsProviderPreference.BetterLyrics -> "BetterLyrics"
                            elovaire.music.droidbeauty.app.data.youtube.LyricsProviderPreference.Lrclib -> "LRCLIB"
                        }
                        SettingActionRow(
                            title = qualityCopy.preferredLyricsProviderTitle,
                            subtitle = currentProviderLabel,
                            actionLabel = currentProviderLabel,
                            onAction = { activeChoicePicker = "lyrics" },
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
                        )
                        SettingActionRow(
                            title = when {
                                isPt -> "Economia de bateria"
                                isEs -> "Ahorro de batería"
                                else -> "Battery optimization"
                            },
                            subtitle = when {
                                isIgnoringBattery && isPt -> "Desativada para o Verso"
                                isIgnoringBattery && isEs -> "Desactivada para Verso"
                                isIgnoringBattery -> "Disabled for Verso"
                                isPt -> "Evite pausas em segundo plano"
                                isEs -> "Evita pausas en segundo plano"
                                else -> "Prevent background playback pauses"
                            },
                            actionLabel = when {
                                isIgnoringBattery && isPt -> "Ativo"
                                isIgnoringBattery && isEs -> "Activo"
                                isIgnoringBattery -> "Allowed"
                                isPt -> "Desativar"
                                isEs -> "Desactivar"
                                else -> "Disable"
                            },
                            enabled = !isIgnoringBattery,
                            onAction = {
                                val intent = android.content.Intent(
                                    android.provider.Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                                    android.net.Uri.parse("package:${context.packageName}"),
                                )
                                runCatching { context.startActivity(intent) }.onFailure {
                                    runCatching {
                                        context.startActivity(
                                            android.content.Intent(android.provider.Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS),
                                        )
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
                        )
                        val cacheSizeLabel = remember(musicCacheSizeBytes, context) {
                            android.text.format.Formatter.formatShortFileSize(context, musicCacheSizeBytes)
                        }
                        val downloadsSizeLabel = remember(downloadsSizeBytes, context) {
                            android.text.format.Formatter.formatShortFileSize(context, downloadsSizeBytes)
                        }
                        SettingActionRow(
                            title = qualityCopy.clearMusicCacheTitle,
                            subtitle = cacheSizeLabel,
                            actionLabel = qualityCopy.clearAction,
                            enabled = musicCacheSizeBytes > 0L,
                            onAction = onClearMusicCache,
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
                        )
                        SettingActionRow(
                            title = qualityCopy.clearDownloadsTitle,
                            subtitle = downloadsSizeLabel,
                            actionLabel = qualityCopy.clearAction,
                            enabled = downloadsSizeBytes > 0L,
                            onAction = onClearDownloads,
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
                        )
                    }
                }

                if (activeChoicePicker != null) {
                    val dialogTitle = when (activeChoicePicker) {
                        "wifi" -> qualityCopy.wifiQualityTitle
                        "cellular" -> qualityCopy.cellularQualityTitle
                        "download" -> qualityCopy.downloadQualityTitle
                        else -> qualityCopy.preferredLyricsProviderTitle
                    }
                    androidx.compose.material3.AlertDialog(
                        onDismissRequest = { activeChoicePicker = null },
                        title = { Text(dialogTitle) },
                        text = {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                if (activeChoicePicker == "lyrics") {
                                    val providers = listOf(
                                        elovaire.music.droidbeauty.app.data.youtube.LyricsProviderPreference.BetterLyrics to "BetterLyrics",
                                        elovaire.music.droidbeauty.app.data.youtube.LyricsProviderPreference.Lrclib to "LRCLIB",
                                    )
                                    providers.forEach { (provider, label) ->
                                        val selected = youTubeQualityState.preferredLyricsProvider == provider
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(10.dp))
                                                .elovaireClickable {
                                                    onPreferredLyricsProviderSelected(provider)
                                                    activeChoicePicker = null
                                                }
                                                .padding(vertical = 10.dp, horizontal = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        ) {
                                            androidx.compose.material3.RadioButton(
                                                selected = selected,
                                                onClick = null,
                                            )
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.bodyLarge,
                                                color = MaterialTheme.colorScheme.onSurface,
                                            )
                                        }
                                    }
                                } else {
                                    val prefs = listOf(
                                        com.verso.innertube.stream.AudioPreference.HIGHEST,
                                        com.verso.innertube.stream.AudioPreference.BALANCED,
                                        com.verso.innertube.stream.AudioPreference.LOWEST,
                                    )
                                    val currentPref = when (activeChoicePicker) {
                                        "wifi" -> youTubeQualityState.wifiStreamingQuality
                                        "cellular" -> youTubeQualityState.cellularStreamingQuality
                                        else -> youTubeQualityState.downloadQuality
                                    }
                                    prefs.forEach { pref ->
                                        val selected = currentPref == pref
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(10.dp))
                                                .elovaireClickable {
                                                    when (activeChoicePicker) {
                                                        "wifi" -> onWifiStreamingQualitySelected(pref)
                                                        "cellular" -> onCellularStreamingQualitySelected(pref)
                                                        else -> onDownloadQualitySelected(pref)
                                                    }
                                                    activeChoicePicker = null
                                                }
                                                .padding(vertical = 10.dp, horizontal = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        ) {
                                            androidx.compose.material3.RadioButton(
                                                selected = selected,
                                                onClick = null,
                                            )
                                            Text(
                                                text = qualityLabel(pref),
                                                style = MaterialTheme.typography.bodyLarge,
                                                color = MaterialTheme.colorScheme.onSurface,
                                            )
                                        }
                                    }
                                }
                            }
                        },
                        confirmButton = {
                            androidx.compose.material3.TextButton(
                                onClick = { activeChoicePicker = null },
                            ) {
                                Text(if (isPt) "Fechar" else "Close")
                            }
                        },
                    )
                }
            }
        }
        if (activeCategory == SettingsCategory.BACKUP) {
            item {
                val context = androidx.compose.ui.platform.LocalContext.current
                val isPt = appLanguage == AppLanguage.Portuguese
                val isEs = appLanguage == AppLanguage.Spanish
                val backupScope = androidx.compose.runtime.rememberCoroutineScope()
                var backupStatusMessage by remember { mutableStateOf<String?>(null) }
                var backupStatusIsError by remember { mutableStateOf(false) }
                val exportLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
                    contract = androidx.activity.result.contract.ActivityResultContracts.CreateDocument("application/json"),
                ) { uri ->
                    if (uri != null) {
                        backupScope.launch(kotlinx.coroutines.Dispatchers.IO) {
                            val json = onExportLibraryJson()
                            val ok = runCatching {
                                context.contentResolver.openOutputStream(uri)?.use { out ->
                                    out.write(json.toByteArray(Charsets.UTF_8))
                                }
                            }.isSuccess
                            val msg = if (ok) {
                                when {
                                    isPt -> "Biblioteca exportada em JSON"
                                    isEs -> "Biblioteca exportada en JSON"
                                    else -> "Library exported as JSON"
                                }
                            } else {
                                when {
                                    isPt -> "Falha ao exportar biblioteca"
                                    isEs -> "Error al exportar biblioteca"
                                    else -> "Failed to export library"
                                }
                            }
                            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                                backupStatusIsError = !ok
                                backupStatusMessage = msg
                                android.widget.Toast.makeText(context, msg, android.widget.Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                }
                val importLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
                    contract = androidx.activity.result.contract.ActivityResultContracts.OpenDocument(),
                ) { uri ->
                    if (uri != null) {
                        backupScope.launch(kotlinx.coroutines.Dispatchers.IO) {
                            val raw = runCatching {
                                context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                            }.getOrNull().orEmpty()
                            val count = if (raw.isNotBlank()) onImportLibraryJson(raw) else 0
                            val msg = if (count > 0) {
                                when {
                                    isPt -> "$count faixas importadas"
                                    isEs -> "$count canciones importadas"
                                    else -> "$count tracks imported"
                                }
                            } else {
                                when {
                                    isPt -> "Nenhuma faixa encontrada no arquivo"
                                    isEs -> "No se encontraron canciones en el archivo"
                                    else -> "No tracks found in file"
                                }
                            }
                            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                                backupStatusIsError = count == 0
                                backupStatusMessage = msg
                                android.widget.Toast.makeText(context, msg, android.widget.Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                }
                ModuleCard {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        if (!backupStatusMessage.isNullOrBlank()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (backupStatusIsError) {
                                            MaterialTheme.colorScheme.error.copy(alpha = 0.14f)
                                        } else {
                                            MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                                        },
                                    )
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    painter = painterResource(
                                        id = if (backupStatusIsError) R.drawable.ic_lucide_ban else R.drawable.ic_lucide_check,
                                    ),
                                    contentDescription = null,
                                    tint = if (backupStatusIsError) {
                                        MaterialTheme.colorScheme.error
                                    } else {
                                        MaterialTheme.colorScheme.primary
                                    },
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = backupStatusMessage.orEmpty(),
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                    color = if (backupStatusIsError) {
                                        MaterialTheme.colorScheme.error
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    },
                                )
                            }
                        }
                        SettingActionRow(
                            title = when {
                                isPt -> "Exportar biblioteca (JSON)"
                                isEs -> "Exportar biblioteca (JSON)"
                                else -> "Export library (JSON)"
                            },
                            subtitle = when {
                                isPt -> "Playlists, curtidas e estatísticas"
                                isEs -> "Playlists, favoritos y estadísticas"
                                else -> "Playlists, likes, and stats"
                            },
                            actionLabel = when {
                                isPt -> "Exportar"
                                isEs -> "Exportar"
                                else -> "Export"
                            },
                            onAction = { exportLauncher.launch("verso-library-backup.json") },
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
                        )
                        SettingActionRow(
                            title = when {
                                isPt -> "Importar biblioteca"
                                isEs -> "Importar biblioteca"
                                else -> "Import library"
                            },
                            subtitle = when {
                                isPt -> "Verso JSON, Spotify ou Last.fm"
                                isEs -> "Verso JSON, Spotify o Last.fm"
                                else -> "Verso JSON, Spotify, or Last.fm"
                            },
                            actionLabel = when {
                                isPt -> "Importar"
                                isEs -> "Importar"
                                else -> "Import"
                            },
                            onAction = { importLauncher.launch(arrayOf("application/json", "text/plain")) },
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
                        )
                        var showLinkImportDialog by remember { mutableStateOf(false) }
                        var isImportingLink by remember { mutableStateOf(false) }
                        SettingActionRow(
                            title = when {
                                isPt -> "Importar playlist por link"
                                isEs -> "Importar playlist por enlace"
                                else -> "Import playlist by link"
                            },
                            subtitle = when {
                                isPt -> "YouTube Music ou Spotify"
                                isEs -> "YouTube Music o Spotify"
                                else -> "YouTube Music or Spotify"
                            },
                            actionLabel = when {
                                isPt -> "Importar"
                                isEs -> "Importar"
                                else -> "Import"
                            },
                            onAction = { showLinkImportDialog = true },
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
                        )
                        if (showLinkImportDialog) {
                            var linkUrl by remember { mutableStateOf("") }
                            var customPlaylistName by remember { mutableStateOf("") }
                            androidx.compose.material3.AlertDialog(
                                onDismissRequest = { if (!isImportingLink) showLinkImportDialog = false },
                                title = {
                                    Text(
                                        when {
                                            isPt -> "Importar playlist por link"
                                            isEs -> "Importar playlist por enlace"
                                            else -> "Import playlist by link"
                                        },
                                    )
                                },
                                text = {
                                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        androidx.compose.material3.OutlinedTextField(
                                            value = linkUrl,
                                            onValueChange = { linkUrl = it },
                                            label = {
                                                Text(
                                                    when {
                                                        isPt -> "Link da playlist"
                                                        isEs -> "Enlace de la playlist"
                                                        else -> "Playlist link"
                                                    },
                                                )
                                            },
                                            placeholder = { Text("https://music.youtube.com/playlist?list=...") },
                                            singleLine = true,
                                            enabled = !isImportingLink,
                                            modifier = Modifier.fillMaxWidth(),
                                        )
                                        androidx.compose.material3.OutlinedTextField(
                                            value = customPlaylistName,
                                            onValueChange = { customPlaylistName = it },
                                            label = {
                                                Text(
                                                    when {
                                                        isPt -> "Nome da playlist (opcional)"
                                                        isEs -> "Nombre de la playlist (opcional)"
                                                        else -> "Playlist name (optional)"
                                                    },
                                                )
                                            },
                                            singleLine = true,
                                            enabled = !isImportingLink,
                                            modifier = Modifier.fillMaxWidth(),
                                        )
                                    }
                                },
                                confirmButton = {
                                    androidx.compose.material3.TextButton(
                                        enabled = !isImportingLink && linkUrl.isNotBlank(),
                                        onClick = {
                                            isImportingLink = true
                                            backupScope.launch {
                                                val count = onImportPlaylistLink(
                                                    linkUrl,
                                                    customPlaylistName.takeIf { it.isNotBlank() },
                                                )
                                                isImportingLink = false
                                                showLinkImportDialog = false
                                                val msg = if (count > 0) {
                                                    when {
                                                        isPt -> "Playlist importada ($count faixas)"
                                                        isEs -> "Playlist importada ($count canciones)"
                                                        else -> "Playlist imported ($count tracks)"
                                                    }
                                                } else {
                                                    when {
                                                        isPt -> "Link inválido ou playlist vazia"
                                                        isEs -> "Enlace inválido o playlist vacía"
                                                        else -> "Invalid link or empty playlist"
                                                    }
                                                }
                                                backupStatusIsError = count == 0
                                                backupStatusMessage = msg
                                                android.widget.Toast.makeText(context, msg, android.widget.Toast.LENGTH_LONG).show()
                                            }
                                        },
                                    ) {
                                        Text(
                                            if (isImportingLink) {
                                                "..."
                                            } else {
                                                when {
                                                    isPt -> "Importar"
                                                    isEs -> "Importar"
                                                    else -> "Import"
                                                }
                                            },
                                        )
                                    }
                                },
                                dismissButton = {
                                    androidx.compose.material3.TextButton(
                                        enabled = !isImportingLink,
                                        onClick = { showLinkImportDialog = false },
                                    ) {
                                        Text(if (isPt) "Cancelar" else "Cancel")
                                    }
                                },
                            )
                        }
                    }
                }
            }
        }
        if (activeCategory == SettingsCategory.APPEARANCE) {
            item {
                ModuleCard {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        SectionTitleRow(
                            title = copy.theme,
                            compact = true,
                        )
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center,
                        ) {
                            ThemeModeSegmentedPicker(
                                selectedMode = themeMode,
                                onModeSelected = onThemeModeSelected,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 2.dp),
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            SectionTitleRow(
                                title = copy.textSize,
                                compact = true,
                            )
                            Box(
                                modifier = Modifier.fillMaxWidth(),
                                contentAlignment = Alignment.Center,
                            ) {
                                TextSizeStepper(
                                    selectedPreset = textSizePreset,
                                    onPresetSelected = onTextSizePresetSelected,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 2.dp),
                                )
                            }
                        }
                        LanguagePickerRow(
                            selectedLanguage = appLanguage,
                            copy = copy,
                            onLanguageSelected = onAppLanguageSelected,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            SettingNavigationRow(
                                title = styleCopy.title,
                                subtitle = styleCopy.subtitle,
                                onClick = onOpenNowPlayingBarStyle,
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
                            )
                        }
                    }
                }
            }
        }
        if (activeCategory == SettingsCategory.SOUND) {
            item {
                ModuleCard {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(18.dp),
                    ) {
                        SettingActionRow(
                            title = "EQ",
                            subtitle = equalizerStatusLabel(
                                language = appLanguage,
                                presetName = eqSettings.matchingEqPresetName()?.let { localizedEqualizerPreset(it, appLanguage) }
                                    ?: equalizerCustomLabel(appLanguage).takeIf { EqValuePolicy.hasSignalAlteringEffects(eqSettings) },
                            ),
                            actionLabel = copy.equalizer,
                            actionIconResId = R.drawable.ic_lucide_sliders_vertical,
                            onAction = onOpenEqualizer,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 2.dp),
                        )
                        SettingToggleRow(
                            title = copy.volumeNormalization,
                            subtitle = copy.volumeNormalizationSubtitle,
                            enabled = volumeNormalizationEnabled,
                            onEnabledChanged = onVolumeNormalizationChanged,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 2.dp)
                                .align(Alignment.CenterHorizontally),
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            SettingNavigationRow(
                                title = copy.crossfadeTitle,
                                subtitle = crossfadeSummary(
                                    durationMs = crossfadeDurationMs,
                                    silenceThresholdDb = crossfadeSilenceThresholdDb,
                                    language = appLanguage,
                                ),
                                onClick = onOpenCrossfade,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 2.dp),
                            )
                            SettingNavigationRow(
                                title = upscalerCopy.title,
                                subtitle = if (upscalerSettings.enabled) {
                                    "${upscalerStatusCopy.enabled} - ${upscalerSettings.multiplier}x"
                                } else {
                                    upscalerStatusCopy.disabled
                                },
                                onClick = onOpenUpscaler,
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
                            )
                        }
                    }
                }
            }
        }
        if (activeCategory == SettingsCategory.OTHER) {
            item {
                ModuleCard {
                    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(18.dp)) {
                        SettingActionRow(title = copy.checkForUpdatesTitle, subtitle = copy.checkForUpdatesSubtitle, actionLabel = updateActionLabel(updateState, appLanguage), actionIconResId = R.drawable.ic_lucide_refresh_cw, enabled = !updateState.isChecking && !updateState.isDownloading && !updateState.isInstalling, onAction = { if (updateState.availableRelease == null) updateController.checkForUpdates(force = true) else updateController.startUpdate() }, modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp))
                        SettingNavigationRow(title = privacyPolicyCopy(appLanguage).title, subtitle = privacyPolicySettingsSubtitle(appLanguage), onClick = onOpenPrivacyPolicy, modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp), testTag = "settings_privacy_policy")
                    }
                }
            }

            item {
                SettingsBrandFooter(
                    changelogLabel = copy.changelog,
                    onOpenChangelog = onOpenChangelog,
                )
            }
        }
                    }
                    FastScrollbar(
                        state = categoryListState,
                        topInset = topBarOccupiedHeight() + 8.dp,
                        bottomInset = bottomPadding + buttonNavigationScrollBoost(),
                    )
                }
            }
        }
        LibraryScanProgressPopup(
            visible = scanPopupVisible,
            done = scanPopupDone,
            progress = if (scanObservedLoading || libraryScanIsLoading) {
                libraryScanProgress.coerceIn(0f, 1f)
            } else {
                0f
            },
            motionTransitions = motionTransitions,
            scanningLabel = scanStatusCopy.scanning,
            doneLabel = scanStatusCopy.done,
        )
        PinnedBackTopBar(
            title = selectedCategory?.let { categoryTitle(it) } ?: copy.settings,
            onBack = {
                if (selectedCategory != null && !scrollToAccounts) {
                    selectedCategory = null
                } else {
                    onBack()
                }
            },
            modifier = Modifier.align(Alignment.TopCenter),
        )
    }
}

@Composable
private fun SettingsCategoryCard(
    title: String,
    subtitle: String,
    @DrawableRes iconResId: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val interactionSource = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(ElovaireRadii.card)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = if (isDark) 0.06f else 0.04f))
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = if (isDark) 0.09f else 0.07f),
                shape = shape,
            )
            .elovaireClickable(
                interactionSource = interactionSource,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.13f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(id = iconResId),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Icon(
            painter = painterResource(id = R.drawable.ic_lucide_chevron_left),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
            modifier = Modifier
                .size(18.dp)
                .rotate(180f),
        )
    }
}

@Composable
private fun SettingsBrandFooter(
    changelogLabel: String,
    onOpenChangelog: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.18f)),
        )
        Row(
            modifier = Modifier.padding(top = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text("Verso", style = MaterialTheme.typography.titleLarge)
            val changelogInteractionSource = rememberElovaireInteractionSource()
            Surface(
                modifier = Modifier.elovairePillActionMotion(
                    interactionSource = changelogInteractionSource,
                    label = "settings_changelog_pill_motion",
                ),
                shape = RoundedCornerShape(ElovaireRadii.pill),
                color = if (MaterialTheme.colorScheme.background.luminance() < 0.5f) {
                    Color.White.copy(alpha = 0.1f)
                } else {
                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)
                },
                contentColor = MaterialTheme.colorScheme.onSurface,
                onClick = onOpenChangelog,
                interactionSource = changelogInteractionSource,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Text(
                        text = changelogLabel,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium),
                    )
                    Icon(
                        painter = painterResource(id = R.drawable.ic_lucide_chevron_left),
                        contentDescription = null,
                        modifier = Modifier
                            .size(14.dp)
                            .rotate(180f),
                    )
                }
            }
        }
    }
}

@Composable
private fun LanguagePickerRow(
    selectedLanguage: AppLanguage,
    copy: SettingsLanguageCopy,
    modifier: Modifier = Modifier,
    onLanguageSelected: (AppLanguage) -> Unit,
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(ElovaireSpacing.mediaTextStackGap),
        ) {
            Text(
                text = copy.language,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = copy.currentlyUsed,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
            )
        }
        Box {
            val interactionSource = remember { MutableInteractionSource() }
            Surface(
                modifier = Modifier.elovairePillActionMotion(
                    interactionSource = interactionSource,
                    pressedScale = 0.9f,
                    label = "settings_language_button_scale",
                ),
                shape = RoundedCornerShape(ElovaireRadii.pill),
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f),
                contentColor = MaterialTheme.colorScheme.onSurface,
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(ElovaireRadii.pill))
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null,
                            onClick = { expanded = true },
                        )
                        .padding(horizontal = 14.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_lucide_languages),
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = selectedLanguage.nativeName,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    )
                }
            }
        }
    }
    LanguageSelectionDialog(
        selectedLanguage = selectedLanguage,
        title = copy.language,
        visible = expanded,
        onDismiss = { expanded = false },
        onConfirm = { language ->
            expanded = false
            onLanguageSelected(language)
        },
    )
}

@Composable
private fun LanguageSelectionDialog(
    selectedLanguage: AppLanguage,
    title: String,
    visible: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (AppLanguage) -> Unit,
) {
    val revealRegistry = rememberMotionRevealRegistry()
    val listState = remember { androidx.compose.foundation.lazy.LazyListState() }
    val motionSpecs = rememberMotionSpecs()
    val copy = remember(selectedLanguage) { rootUiCopy(selectedLanguage) }
    val languages = remember {
        AppLanguage.entries.sortedBy { it.englishName }
    }
    var pendingLanguage by rememberSaveable(selectedLanguage) { mutableStateOf(selectedLanguage) }
    val rowSpacing = 2.dp
    var mounted by remember { mutableStateOf(false) }
    LaunchedEffect(visible) {
        if (visible) mounted = true
    }

    if (!visible && !mounted) return

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss,
                ),
            contentAlignment = Alignment.BottomCenter,
        ) {
            PopupCardMotionHost(
                surfaceId = "settings.language",
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .fillMaxHeight(0.5f),
                visible = visible,
                onExitFinished = { if (!visible) mounted = false },
            ) {
                DynamicBackdropSurface(
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {},
                        ),
                    shape = RoundedCornerShape(
                        topStart = ElovaireRadii.card,
                        topEnd = ElovaireRadii.card,
                    ),
                    overlayAlpha = 0.6f,
                    borderColor = null,
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(ElovaireSpacing.lg)
                            .animateContentSize(animationSpec = motionSpecs.contentSize()),
                        verticalArrangement = Arrangement.spacedBy(ElovaireSpacing.md),
                    ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_lucide_languages),
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Text(
                                        text = title,
                                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Medium),
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f))
                                        .elovaireClickable(onClick = onDismiss),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_lucide_x),
                                        contentDescription = settingsAccessibilityCopy(LocalAppLanguage.current).closeLanguage,
                                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.92f),
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                            ) {
                        LazyColumn(
                            state = listState,
                            overscrollEffect = null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .ensureSingleItemRubberBand(listState),
                            verticalArrangement = Arrangement.spacedBy(rowSpacing),
                        ) {
                            items(languages, key = { it.name }) { language ->
                                LanguagePickerOptionRow(
                                    language = language,
                                    selected = language == pendingLanguage,
                                    modifier = Modifier
                                        .animateItem(
                                            placementSpec = motionSpecs.listPlacement(),
                                        )
                                        .elovaireListReveal(
                                            itemKey = language.name,
                                            index = languages.indexOf(language),
                                            registry = revealRegistry,
                                        ),
                                    onClick = { pendingLanguage = language },
                                )
                            }
                        }
                        FastScrollbar(
                            state = listState,
                            topInset = 0.dp,
                            bottomInset = 0.dp,
                            modifier = Modifier.padding(end = 2.dp),
                        )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                val confirmInteractionSource = rememberElovaireInteractionSource()
                                Surface(
                                    modifier = Modifier.elovaireActionBump(
                                        interactionSource = confirmInteractionSource,
                                        label = "language_confirm_bump",
                                    ),
                                    onClick = { onConfirm(pendingLanguage) },
                                    interactionSource = confirmInteractionSource,
                                    shape = RoundedCornerShape(ElovaireRadii.pill),
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.92f),
                                    contentColor = MaterialTheme.colorScheme.onPrimary,
                                ) {
                                    Text(
                                        text = copy.ok,
                                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 9.dp),
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                    )
                                }
                            }
                    }
                }
            }
        }
    }
}

@Composable
private fun LanguagePickerOptionRow(
    language: AppLanguage,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val motionSpecs = rememberMotionSpecs()
    val highlightColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
        } else {
            Color.Transparent
        },
        animationSpec = motionSpecs.tween(
            durationMillis = MotionDuration.Fast,
            easing = MotionEasing.SoftOut,
        ),
        label = "language_picker_row_highlight",
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .padding(end = 16.dp)
            .clip(RoundedCornerShape(ElovaireRadii.tile))
            .background(highlightColor)
            .elovaireClickable(
                interactionSource = remember { MutableInteractionSource() },
                onClick = onClick,
            )
            .padding(horizontal = 14.dp, vertical = 8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(width = 28.dp, height = 20.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = languageFlag(language),
                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp),
                    textAlign = TextAlign.Center,
                )
            }
            Text(
                text = language.nativeName,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                ),
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            SelectionIndicatorIcon(selected = selected)
        }

    }
}

@Composable
private fun BoxScope.LibraryScanProgressPopup(
    visible: Boolean,
    done: Boolean,
    progress: Float,
    motionTransitions: elovaire.music.droidbeauty.app.ui.motion.MotionTransitions,
    scanningLabel: String,
    doneLabel: String,
) {
    val motionSpecs = rememberMotionSpecs()
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = motionSpecs.tween(MotionDuration.Quick, easing = MotionEasing.RefinedDecelerate),
        label = "settings_library_scan_progress",
    )
    AnimatedVisibility(
        visible = visible,
        modifier = Modifier
            .fillMaxWidth()
            .align(Alignment.TopCenter)
            .offset(y = topBarOccupiedHeight())
            .zIndex(3f),
        enter = motionTransitions.verticalRevealEnter(),
        exit = motionTransitions.verticalRevealExit(),
        label = "settings_library_scan_popup",
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
        ) {
            FrostedTopBarBackground(
                darkTheme = MaterialTheme.colorScheme.background.luminance() < 0.5f,
                modifier = Modifier.matchParentSize(),
            )
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = ElovaireSpacing.screenHorizontalPadding),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = scanningLabel,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = if (done) doneLabel else "${(animatedProgress * 100f).roundToInt()}%",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.width(12.dp))
                if (done) {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .border(1.5.dp, MaterialTheme.colorScheme.primary, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_lucide_check),
                            contentDescription = doneLabel,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(12.dp),
                        )
                    }
                } else {
                    CircularProgressIndicator(
                        progress = { animatedProgress },
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f),
                    )
                }
            }
        }
    }
}

private fun languageFlag(language: AppLanguage): String = when (language) {
    AppLanguage.Albanian -> AlbanianTranslations.settingsScreen_languageFlag_1
    AppLanguage.Bosnian -> BosnianTranslations.settingsScreen_languageFlag_1
    AppLanguage.Bulgarian -> BulgarianTranslations.settingsScreen_languageFlag_1
    AppLanguage.Catalan -> CatalanTranslations.settingsScreen_languageFlag_1
    AppLanguage.Finnish -> FinnishTranslations.settingsScreen_languageFlag_1
    AppLanguage.Romanian -> RomanianTranslations.settingsScreen_languageFlag_1
    AppLanguage.Slovenian -> SlovenianTranslations.settingsScreen_languageFlag_1
    AppLanguage.Indonesian -> IndonesianTranslations.settingsScreen_languageFlag_1
    AppLanguage.Punjabi -> PunjabiTranslations.settingsScreen_languageFlag_1
    AppLanguage.ChineseSimplified -> ChineseSimplifiedTranslations.settingsScreen_languageFlag_1
    AppLanguage.Croatian -> CroatianTranslations.settingsScreen_languageFlag_1
    AppLanguage.Czech -> CzechTranslations.settingsScreen_languageFlag_1
    AppLanguage.Danish -> DanishTranslations.settingsScreen_languageFlag_1
    AppLanguage.Dutch -> DutchTranslations.settingsScreen_languageFlag_1
    AppLanguage.Bengali -> BengaliTranslations.settingsScreen_languageFlag_1
    AppLanguage.Estonian -> EstonianTranslations.settingsScreen_languageFlag_1
    AppLanguage.French -> FrenchTranslations.settingsScreen_languageFlag_1
    AppLanguage.German -> GermanTranslations.settingsScreen_languageFlag_1
    AppLanguage.Greek -> GreekTranslations.settingsScreen_languageFlag_1
    AppLanguage.Hindi -> HindiTranslations.settingsScreen_languageFlag_1
    AppLanguage.Hungarian -> HungarianTranslations.settingsScreen_languageFlag_1
    AppLanguage.Italian -> ItalianTranslations.settingsScreen_languageFlag_1
    AppLanguage.Japanese -> JapaneseTranslations.settingsScreen_languageFlag_1
    AppLanguage.Korean -> KoreanTranslations.settingsScreen_languageFlag_1
    AppLanguage.Latvian -> LatvianTranslations.settingsScreen_languageFlag_1
    AppLanguage.Lithuanian -> LithuanianTranslations.settingsScreen_languageFlag_1
    AppLanguage.Malay -> MalayTranslations.settingsScreen_languageFlag_1
    AppLanguage.Macedonian -> MacedonianTranslations.settingsScreen_languageFlag_1
    AppLanguage.Norwegian -> NorwegianTranslations.settingsScreen_languageFlag_1
    AppLanguage.Polish -> PolishTranslations.settingsScreen_languageFlag_1
    AppLanguage.Portuguese -> PortugueseTranslations.settingsScreen_languageFlag_1
    AppLanguage.Russian -> RussianTranslations.settingsScreen_languageFlag_1
    AppLanguage.Slovak -> SlovakTranslations.settingsScreen_languageFlag_1
    AppLanguage.Serbian -> SerbianTranslations.settingsScreen_languageFlag_1
    AppLanguage.Spanish -> SpanishTranslations.settingsScreen_languageFlag_1
    AppLanguage.Swedish -> SwedishTranslations.settingsScreen_languageFlag_1
    AppLanguage.Thai -> ThaiTranslations.settingsScreen_languageFlag_1
    AppLanguage.Ukrainian -> UkrainianTranslations.settingsScreen_languageFlag_1
    AppLanguage.Urdu -> UrduTranslations.settingsScreen_languageFlag_1
    AppLanguage.English -> EnglishTranslations.settingsScreen_languageFlag_1
}

@Composable
private fun TextSizeStepper(
    selectedPreset: TextSizePreset,
    onPresetSelected: (TextSizePreset) -> Unit,
    modifier: Modifier = Modifier,
) {
    val presets = TextSizePreset.entries
    val selectedIndex = presets.indexOf(selectedPreset).coerceAtLeast(0)

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        SteppedSlider(
            selectedIndex = selectedIndex,
            stepCount = presets.size,
            onSelectedIndexChanged = { index -> onPresetSelected(presets[index]) },
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_lucide_case_sensitive),
                contentDescription = settingsAccessibilityCopy(LocalAppLanguage.current).smallerText,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(14.dp),
            )
            Icon(
                painter = painterResource(id = R.drawable.ic_lucide_a_large_small),
                contentDescription = settingsAccessibilityCopy(LocalAppLanguage.current).largerText,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(17.dp),
            )
        }
    }
}


@Composable
internal fun SettingToggleRow(
    title: String,
    subtitle: String,
    enabled: Boolean,
    onEnabledChanged: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(ElovaireSpacing.mediaTextStackGap),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
            )
        }
        Spacer(modifier = Modifier.width(18.dp))
        SettingsToggle(
            checked = enabled,
            onCheckedChange = onEnabledChanged,
        )
    }
}

@Composable
internal fun SettingActionRow(
    title: String,
    subtitle: String,
    actionLabel: String,
    @DrawableRes actionIconResId: Int? = null,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(ElovaireSpacing.mediaTextStackGap),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(modifier = Modifier.width(18.dp))
        FilledTonalButton(
            onClick = onAction,
            enabled = enabled,
            shape = RoundedCornerShape(ElovaireRadii.pill),
            colors = ButtonDefaults.filledTonalButtonColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            ),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        ) {
            actionIconResId?.let { iconResId ->
                Icon(
                    painter = painterResource(id = iconResId),
                    contentDescription = null,
                    modifier = Modifier.size(15.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = actionLabel,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                maxLines = 1,
            )
        }
    }
}

private fun crossfadeSummary(
    durationMs: Long,
    silenceThresholdDb: Float,
    language: AppLanguage,
): String {
    val durationSeconds = durationMs.coerceIn(2_000L, 5_000L) / 1_000f
    val formattedDuration = formatCrossfadeSeconds(durationSeconds, language)
    val silence = silenceThresholdDb.toInt()
    return when (language) {
        AppLanguage.Albanian -> AlbanianTranslations.settingsScreen_crossfadeSummary_dynamic_1(formattedDuration, silence)
        AppLanguage.Bosnian -> BosnianTranslations.settingsScreen_crossfadeSummary_dynamic_1(formattedDuration, silence)
        AppLanguage.Bulgarian -> BulgarianTranslations.settingsScreen_crossfadeSummary_dynamic_1(formattedDuration, silence)
        AppLanguage.Catalan -> CatalanTranslations.settingsScreen_crossfadeSummary_dynamic_1(formattedDuration, silence)
        AppLanguage.Finnish -> FinnishTranslations.settingsScreen_crossfadeSummary_dynamic_1(formattedDuration, silence)
        AppLanguage.Romanian -> RomanianTranslations.settingsScreen_crossfadeSummary_dynamic_1(formattedDuration, silence)
        AppLanguage.Slovenian -> SlovenianTranslations.settingsScreen_crossfadeSummary_dynamic_1(formattedDuration, silence)
        AppLanguage.Indonesian -> IndonesianTranslations.settingsScreen_crossfadeSummary_dynamic_1(formattedDuration, silence)
        AppLanguage.Punjabi -> PunjabiTranslations.settingsScreen_crossfadeSummary_dynamic_1(formattedDuration, silence)
        AppLanguage.Bengali -> BengaliTranslations.settingsScreen_crossfadeSummary_dynamic_1(formattedDuration, silence)
        AppLanguage.ChineseSimplified -> ChineseSimplifiedTranslations.settingsScreen_crossfadeSummary_dynamic_1(formattedDuration, silence)
        AppLanguage.Croatian -> CroatianTranslations.settingsScreen_crossfadeSummary_dynamic_1(formattedDuration, silence)
        AppLanguage.Czech -> CzechTranslations.settingsScreen_crossfadeSummary_dynamic_1(formattedDuration, silence)
        AppLanguage.Danish -> DanishTranslations.settingsScreen_crossfadeSummary_dynamic_1(formattedDuration, silence)
        AppLanguage.Dutch -> DutchTranslations.settingsScreen_crossfadeSummary_dynamic_1(formattedDuration, silence)
        AppLanguage.Estonian -> EstonianTranslations.settingsScreen_crossfadeSummary_dynamic_1(formattedDuration, silence)
        AppLanguage.French -> FrenchTranslations.settingsScreen_crossfadeSummary_dynamic_1(formattedDuration, silence)
        AppLanguage.German -> GermanTranslations.settingsScreen_crossfadeSummary_dynamic_1(formattedDuration, silence)
        AppLanguage.Greek -> GreekTranslations.settingsScreen_crossfadeSummary_dynamic_1(formattedDuration, silence)
        AppLanguage.Hindi -> HindiTranslations.settingsScreen_crossfadeSummary_dynamic_1(formattedDuration, silence)
        AppLanguage.Hungarian -> HungarianTranslations.settingsScreen_crossfadeSummary_dynamic_1(formattedDuration, silence)
        AppLanguage.Italian -> ItalianTranslations.settingsScreen_crossfadeSummary_dynamic_1(formattedDuration, silence)
        AppLanguage.Japanese -> JapaneseTranslations.settingsScreen_crossfadeSummary_dynamic_1(formattedDuration, silence)
        AppLanguage.Korean -> KoreanTranslations.settingsScreen_crossfadeSummary_dynamic_1(formattedDuration, silence)
        AppLanguage.Latvian -> LatvianTranslations.settingsScreen_crossfadeSummary_dynamic_1(formattedDuration, silence)
        AppLanguage.Lithuanian -> LithuanianTranslations.settingsScreen_crossfadeSummary_dynamic_1(formattedDuration, silence)
        AppLanguage.Macedonian -> MacedonianTranslations.settingsScreen_crossfadeSummary_dynamic_1(formattedDuration, silence)
        AppLanguage.Malay -> MalayTranslations.settingsScreen_crossfadeSummary_dynamic_1(formattedDuration, silence)
        AppLanguage.Norwegian -> NorwegianTranslations.settingsScreen_crossfadeSummary_dynamic_1(formattedDuration, silence)
        AppLanguage.Polish -> PolishTranslations.settingsScreen_crossfadeSummary_dynamic_1(formattedDuration, silence)
        AppLanguage.Portuguese -> PortugueseTranslations.settingsScreen_crossfadeSummary_dynamic_1(formattedDuration, silence)
        AppLanguage.Russian -> RussianTranslations.settingsScreen_crossfadeSummary_dynamic_1(formattedDuration, silence)
        AppLanguage.Serbian -> SerbianTranslations.settingsScreen_crossfadeSummary_dynamic_1(formattedDuration, silence)
        AppLanguage.Slovak -> SlovakTranslations.settingsScreen_crossfadeSummary_dynamic_1(formattedDuration, silence)
        AppLanguage.Spanish -> SpanishTranslations.settingsScreen_crossfadeSummary_dynamic_1(formattedDuration, silence)
        AppLanguage.Swedish -> SwedishTranslations.settingsScreen_crossfadeSummary_dynamic_1(formattedDuration, silence)
        AppLanguage.Thai -> ThaiTranslations.settingsScreen_crossfadeSummary_dynamic_1(formattedDuration, silence)
        AppLanguage.Ukrainian -> UkrainianTranslations.settingsScreen_crossfadeSummary_dynamic_1(formattedDuration, silence)
        AppLanguage.Urdu -> UrduTranslations.settingsScreen_crossfadeSummary_dynamic_1(formattedDuration, silence)
        AppLanguage.English -> EnglishTranslations.settingsScreen_crossfadeSummary_dynamic_1(formattedDuration, silence)
    }
}

@Suppress("CyclomaticComplexMethod")
private fun updateActionLabel(state: AppUpdateUiState, language: AppLanguage): String = when {
    state.isChecking -> updateActionCopy(language).checking
    state.isDownloading -> updateActionCopy(language).downloading
    state.isInstalling -> updateActionCopy(language).installing
    state.installPermissionRequired -> updateActionCopy(language).allowInstall
    state.availableRelease != null -> updateActionCopy(language).update
    state.errorMessage != null -> updateActionCopy(language).retry
    else -> when (language) {
        AppLanguage.Albanian -> AlbanianTranslations.settingsScreen_updateActionLabel_1
        AppLanguage.Bosnian -> BosnianTranslations.settingsScreen_updateActionLabel_1
        AppLanguage.Bulgarian -> BulgarianTranslations.settingsScreen_updateActionLabel_1
        AppLanguage.Catalan -> CatalanTranslations.settingsScreen_updateActionLabel_1
        AppLanguage.Finnish -> FinnishTranslations.settingsScreen_updateActionLabel_1
        AppLanguage.Romanian -> RomanianTranslations.settingsScreen_updateActionLabel_1
        AppLanguage.Slovenian -> SlovenianTranslations.settingsScreen_updateActionLabel_1
        AppLanguage.Indonesian -> IndonesianTranslations.settingsScreen_updateActionLabel_1
        AppLanguage.Punjabi -> PunjabiTranslations.settingsScreen_updateActionLabel_1
        AppLanguage.Bengali -> BengaliTranslations.settingsScreen_updateActionLabel_1
        AppLanguage.ChineseSimplified -> ChineseSimplifiedTranslations.settingsScreen_updateActionLabel_1
        AppLanguage.Croatian -> CroatianTranslations.settingsScreen_updateActionLabel_1
        AppLanguage.Czech -> CzechTranslations.settingsScreen_updateActionLabel_1
        AppLanguage.Danish -> DanishTranslations.settingsScreen_updateActionLabel_1
        AppLanguage.Dutch -> DutchTranslations.settingsScreen_updateActionLabel_1
        AppLanguage.Estonian -> EstonianTranslations.settingsScreen_updateActionLabel_1
        AppLanguage.French -> FrenchTranslations.settingsScreen_updateActionLabel_1
        AppLanguage.German -> GermanTranslations.settingsScreen_updateActionLabel_1
        AppLanguage.Greek -> GreekTranslations.settingsScreen_updateActionLabel_1
        AppLanguage.Hindi -> HindiTranslations.settingsScreen_updateActionLabel_1
        AppLanguage.Hungarian -> HungarianTranslations.settingsScreen_updateActionLabel_1
        AppLanguage.Italian -> ItalianTranslations.settingsScreen_updateActionLabel_1
        AppLanguage.Japanese -> JapaneseTranslations.settingsScreen_updateActionLabel_1
        AppLanguage.Korean -> KoreanTranslations.settingsScreen_updateActionLabel_1
        AppLanguage.Latvian -> LatvianTranslations.settingsScreen_updateActionLabel_1
        AppLanguage.Lithuanian -> LithuanianTranslations.settingsScreen_updateActionLabel_1
        AppLanguage.Macedonian -> MacedonianTranslations.settingsScreen_updateActionLabel_1
        AppLanguage.Malay -> MalayTranslations.settingsScreen_updateActionLabel_1
        AppLanguage.Norwegian -> NorwegianTranslations.settingsScreen_updateActionLabel_1
        AppLanguage.Polish -> PolishTranslations.settingsScreen_updateActionLabel_1
        AppLanguage.Portuguese -> PortugueseTranslations.settingsScreen_updateActionLabel_1
        AppLanguage.Russian -> RussianTranslations.settingsScreen_updateActionLabel_1
        AppLanguage.Serbian -> SerbianTranslations.settingsScreen_updateActionLabel_1
        AppLanguage.Slovak -> SlovakTranslations.settingsScreen_updateActionLabel_1
        AppLanguage.Spanish -> SpanishTranslations.settingsScreen_updateActionLabel_1
        AppLanguage.Swedish -> SwedishTranslations.settingsScreen_updateActionLabel_1
        AppLanguage.Thai -> ThaiTranslations.settingsScreen_updateActionLabel_1
        AppLanguage.Ukrainian -> UkrainianTranslations.settingsScreen_updateActionLabel_1
        AppLanguage.Urdu -> UrduTranslations.settingsScreen_updateActionLabel_1
        AppLanguage.English -> EnglishTranslations.settingsScreen_updateActionLabel_1
    }
}

@Composable
private fun SettingsToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        thumbContent = if (checked) {
            {
                Icon(
                    painter = painterResource(id = R.drawable.ic_lucide_check),
                    contentDescription = null,
                    modifier = Modifier.size(SwitchDefaults.IconSize),
                )
            }
        } else {
            null
        },
        colors = SwitchDefaults.colors(
            checkedThumbColor = colorScheme.onPrimary,
            checkedTrackColor = colorScheme.primary,
            checkedIconColor = colorScheme.primary,
            uncheckedThumbColor = colorScheme.outline,
            uncheckedTrackColor = colorScheme.surfaceContainerHighest,
            uncheckedBorderColor = colorScheme.outline,
        ),
    )
}

@Composable
internal fun ThemeModeSegmentedPicker(
    selectedMode: ThemeMode,
    onModeSelected: (ThemeMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    val language = LocalAppLanguage.current
    val common = remember(language) { commonUiCopy(language) }
    val colorScheme = MaterialTheme.colorScheme
    val options = listOf(ThemeMode.Light, ThemeMode.Dark, ThemeMode.System)

    SingleChoiceSegmentedButtonRow(
        modifier = modifier
            .fillMaxWidth()
            .horizontalGestureSafe(),
    ) {
        options.forEachIndexed { index, option ->
            val selected = option == selectedMode
            val iconResId = when (option) {
                ThemeMode.Light -> R.drawable.ic_lucide_sun
                ThemeMode.Dark -> R.drawable.ic_lucide_moon
                ThemeMode.System -> R.drawable.ic_lucide_smartphone
            }
            val label = when (option) {
                ThemeMode.Light -> common.light
                ThemeMode.Dark -> common.dark
                ThemeMode.System -> common.system
            }
            SegmentedButton(
                selected = selected,
                onClick = { onModeSelected(option) },
                shape = SegmentedButtonDefaults.itemShape(
                    index = index,
                    count = options.size,
                ),
                colors = SegmentedButtonDefaults.colors(
                    activeContainerColor = colorScheme.primaryContainer,
                    activeContentColor = colorScheme.onPrimaryContainer,
                    activeBorderColor = colorScheme.outlineVariant,
                    inactiveContainerColor = colorScheme.surfaceContainerLow,
                    inactiveContentColor = colorScheme.onSurfaceVariant,
                    inactiveBorderColor = colorScheme.outlineVariant,
                ),
                icon = {
                    Icon(
                        painter = painterResource(id = iconResId),
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                },
                label = {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
            )
        }
    }
}
