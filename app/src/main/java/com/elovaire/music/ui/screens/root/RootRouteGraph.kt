package elovaire.music.droidbeauty.app.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import elovaire.music.droidbeauty.app.data.artist.ArtistImageReader
import elovaire.music.droidbeauty.app.data.playback.AudiobookChapterReader
import elovaire.music.droidbeauty.app.data.library.AudiobookDescriptionReader
import elovaire.music.droidbeauty.app.data.youtube.YouTubeCatalogRepository
import elovaire.music.droidbeauty.app.data.youtube.YouTubeCollectionSummary
import elovaire.music.droidbeauty.app.data.youtube.YouTubeDownloadManager
import elovaire.music.droidbeauty.app.ui.motion.MotionTransitions
import kotlinx.coroutines.launch

@Composable
@Suppress("LongMethod")
internal fun RootRouteGraph(
    navState: RootNavigationState,
    motionTransitions: MotionTransitions,
    routeState: RootRouteState,
    routeActions: RootRouteActions,
    overlayState: RootOverlayStateHolder,
    padding: RootRoutePadding,
    searchViewModel: SearchViewModel,
    youtubeHomeViewModel: YouTubeHomeViewModel,
    youTubeCatalog: YouTubeCatalogRepository,
    youTubeDownloadManager: YouTubeDownloadManager,
    listeningStatsStore: elovaire.music.droidbeauty.app.data.youtube.ListeningStatsStore,
    lastFmClient: elovaire.music.droidbeauty.app.data.youtube.LastFmClient,
    listenBrainzClient: elovaire.music.droidbeauty.app.data.youtube.ListenBrainzClient,
    discordPresenceClient: elovaire.music.droidbeauty.app.data.discord.DiscordPresenceClient,
    spotifyClient: elovaire.music.droidbeauty.app.data.spotify.SpotifyPlaylistClient? = null,
    onExportLibraryJson: () -> String = { "{}" },
    onImportLibraryJson: suspend (String) -> Int = { 0 },
    onImportPlaylistLink: suspend (String, String?) -> Int = { _, _ -> 0 },
    onImportSpotifyPlaylist: suspend (String, String?, List<elovaire.music.droidbeauty.app.data.settings.BackupTrackRef>) -> Long? = { _, _, _ -> null },
    importedCoverUris: Map<Long, String> = emptyMap(),
    onUpdatePlaylistCover: (Long, String) -> Unit = { _, _ -> },
    viewModelFactory: ElovaireViewModelFactory,
    artistImageRepository: ArtistImageReader,
    audiobookChapterReader: AudiobookChapterReader,
    audiobookDescriptionReader: AudiobookDescriptionReader,
    modifier: Modifier = Modifier,
) {
    val rootContext = androidx.compose.ui.platform.LocalContext.current
    val resolvedSpotifyClient = spotifyClient ?: remember(rootContext) {
        elovaire.music.droidbeauty.app.data.spotify.SpotifyPlaylistClient(rootContext)
    }
    @Suppress("NAME_SHADOWING")
    val spotifyClient = resolvedSpotifyClient
    RootNavigationHost(
        navState = navState,
        motionTransitions = motionTransitions,
        modifier = modifier,
    ) {
        composable(RootRouteRegistry.HOME) {
            val onYouTubeArtistSelected = androidx.compose.runtime.remember(navState) {
                { artistId: String -> navState.navigateTo(Routes.youtubeArtist(artistId)) }
            }
            val onYouTubeCollectionSelected = androidx.compose.runtime.remember(navState) {
                { collection: elovaire.music.droidbeauty.app.data.youtube.YouTubeHomeItem.Collection ->
                    navState.navigateTo(
                        Routes.youtubeCollection(
                            collectionId = collection.summary.id,
                            isAlbum = collection.isAlbum,
                            title = collection.summary.title,
                            subtitle = collection.summary.subtitle,
                            artUri = collection.summary.thumbnailUri?.toString(),
                        ),
                    )
                }
            }
            val onOpenEditorialSeeAll = androidx.compose.runtime.remember(navState) {
                { sectionId: EditorialSectionId ->
                    navState.navigateTo(Routes.editorialSection(sectionId))
                }
            }
            val onOpenExploreMood = androidx.compose.runtime.remember(navState) {
                { mood: elovaire.music.droidbeauty.app.data.youtube.YouTubeHomeItem.Mood ->
                    navState.navigateTo(
                        Routes.exploreMood(
                            browseId = mood.browseId,
                            params = mood.params,
                            title = mood.title,
                        ),
                    )
                }
            }
            val statsRecentSongs by listeningStatsStore.recentSongs.collectAsStateWithLifecycle()
            val mergedRecentSongs = remember(statsRecentSongs, routeState.recentSongs) {
                (statsRecentSongs + routeState.recentSongs).distinctBy { it.id }
            }
            AlbumTransitionContent(this) {
                HomeRouteHost(
                    navState = navState,
                    state = routeState,
                    recentSongsOverride = mergedRecentSongs,
                    routeActions = routeActions,
                    padding = padding,
                    youtubeHomeViewModel = youtubeHomeViewModel,
                    onYouTubeArtistSelected = onYouTubeArtistSelected,
                    onYouTubeCollectionSelected = onYouTubeCollectionSelected,
                    onOpenEditorialSeeAll = onOpenEditorialSeeAll,
                    onOpenExploreMood = onOpenExploreMood,
                )
            }
        }
        composable(RootRouteRegistry.ALBUMS) {
            val downloadsState by youTubeDownloadManager.state.collectAsStateWithLifecycle()
            val accountState by youTubeCatalog.accountState.collectAsStateWithLifecycle()
            val inAppFavoritesCount = routeState.appState.favoriteSongIds.size
            val totalFavoritesCount = inAppFavoritesCount + accountState.likedSongs.count { it.id !in routeState.appState.favoriteSongIds }
            AlbumTransitionContent(this) {
                LibraryHubRouteHost(
                    navState = navState,
                    routeState = routeState,
                    routeActions = routeActions,
                    padding = padding,
                    downloadedSongsCount = downloadsState.downloadedSongs.size,
                    activeDownloadsCount = downloadsState.activeDownloads.size,
                    onOpenDownloads = { navState.navigateTo(Routes.youtubeDownloads()) },
                    favoritesCount = totalFavoritesCount,
                    onOpenFavorites = { navState.navigateTo(Routes.youtubeFavorites()) },
                    youTubeSongsCount = accountState.likedSongs.size,
                    youTubeAlbumsCount = accountState.userAlbums.size,
                    youTubeArtistsCount = accountState.userArtists.size,
                    onOpenStats = { navState.navigateTo(Routes.stats()) },
                )
            }
        }
        composable(RootRouteRegistry.STATS) {
            val events by listeningStatsStore.events.collectAsStateWithLifecycle()
            val accountState by youTubeCatalog.accountState.collectAsStateWithLifecycle()
            val downloadsState by youTubeDownloadManager.state.collectAsStateWithLifecycle()
            val nowMs = elovaire.music.droidbeauty.app.core.AndroidAppClock.wallTimeMs()
            val availableYears = remember(events, nowMs) {
                elovaire.music.droidbeauty.app.data.youtube.availableRecapYears(events, nowMs)
            }
            var selectedYear by androidx.compose.runtime.saveable.rememberSaveable {
                androidx.compose.runtime.mutableIntStateOf(availableYears.first())
            }
            androidx.compose.runtime.LaunchedEffect(availableYears) {
                if (selectedYear !in availableYears) {
                    selectedYear = availableYears.first()
                }
            }
            val availableMonths = remember(events, selectedYear) {
                elovaire.music.droidbeauty.app.data.youtube.availableRecapMonths(events, selectedYear)
            }
            var selectedMonth by androidx.compose.runtime.saveable.rememberSaveable {
                androidx.compose.runtime.mutableStateOf<Int?>(availableMonths.firstOrNull())
            }
            androidx.compose.runtime.LaunchedEffect(availableMonths) {
                val cur = selectedMonth
                if (cur != null && cur !in availableMonths) {
                    selectedMonth = availableMonths.firstOrNull()
                }
            }
            val prevMonthBanner = remember(events, nowMs) {
                elovaire.music.droidbeauty.app.data.youtube.previousMonthRecapReady(events, nowMs)
            }
            androidx.compose.runtime.LaunchedEffect(Unit) {
                listeningStatsStore.backfillMissingGenres(lastFmClient::resolveGenre)
            }
            val stats = remember(
                events,
                selectedYear,
                selectedMonth,
                routeState.appState.library.songs,
                accountState.likedSongs,
                downloadsState.downloadedSongs,
            ) {
                elovaire.music.droidbeauty.app.data.youtube.buildListeningStatsSnapshotFor(
                    events = events,
                    year = selectedYear,
                    month = selectedMonth,
                    librarySongs = routeState.appState.library.songs,
                    extraSongs = accountState.likedSongs + downloadsState.downloadedSongs,
                )
            }
            StatsScreen(
                stats = stats,
                availableYears = availableYears,
                selectedYear = selectedYear,
                availableMonths = availableMonths,
                selectedMonth = selectedMonth,
                prevMonthBanner = prevMonthBanner,
                onYearSelected = { year ->
                    selectedYear = year
                    val months = elovaire.music.droidbeauty.app.data.youtube.availableRecapMonths(events, year)
                    selectedMonth = months.firstOrNull()
                },
                onMonthSelected = { month -> selectedMonth = month },
                bottomPadding = padding.bottomContent,
                onBack = { navState.navController.popBackStack() },
                onOpenRecap = { year, month -> navState.navigateTo(Routes.recap(year, month)) },
            )
        }
        composable(
            route = RootRouteRegistry.RECAP,
            arguments = listOf(
                navArgument("year") {
                    type = NavType.IntType
                    defaultValue = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR)
                },
                navArgument("month") {
                    type = NavType.IntType
                    defaultValue = -1
                },
            ),
        ) { backStackEntry ->
            val currentYear = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR)
            val year = backStackEntry.arguments?.getInt("year") ?: currentYear
            val rawMonth = backStackEntry.arguments?.getInt("month") ?: -1
            val month = rawMonth.takeIf { it in 0..11 }
            val events by listeningStatsStore.events.collectAsStateWithLifecycle()
            val accountState by youTubeCatalog.accountState.collectAsStateWithLifecycle()
            val downloadsState by youTubeDownloadManager.state.collectAsStateWithLifecycle()
            val context = androidx.compose.ui.platform.LocalContext.current
            androidx.compose.runtime.LaunchedEffect(Unit) {
                listeningStatsStore.backfillMissingGenres(lastFmClient::resolveGenre)
            }
            val stats = remember(
                events,
                year,
                month,
                routeState.appState.library.songs,
                accountState.likedSongs,
                downloadsState.downloadedSongs,
            ) {
                elovaire.music.droidbeauty.app.data.youtube.buildListeningStatsSnapshotFor(
                    events = events,
                    year = year,
                    month = month,
                    librarySongs = routeState.appState.library.songs,
                    extraSongs = accountState.likedSongs + downloadsState.downloadedSongs,
                )
            }
            val initialPlayback = androidx.compose.runtime.remember {
                val pb = routeState.appState.playback
                Triple(pb.queue, pb.currentIndex, pb.sourceLabel to pb.sourcePlaylistId)
            }
            val initialPosMs = androidx.compose.runtime.remember { routeActions.playback.currentPositionMs() }
            val initialWasPlaying = androidx.compose.runtime.remember { routeState.isPlaybackActuallyPlaying }
            androidx.compose.runtime.LaunchedEffect(Unit) {
                if (routeState.isPlaybackActuallyPlaying && routeState.appState.playback.sourceLabel != "Verso Encore") {
                    routeActions.playback.pauseIfPlaying()
                }
            }
            RecapScreen(
                stats = stats,
                events = events,
                initialWasPlaying = initialWasPlaying,
                onClose = { navState.navController.popBackStack() },
                onStartBackgroundSong = { song ->
                    if (routeState.appState.playback.currentSong?.id != song.id || !routeState.isPlaybackActuallyPlaying) {
                        routeActions.playback.playSongQueue(
                            song = song,
                            queue = listOf(song),
                            sourceLabel = "Verso Encore",
                        )
                    }
                },
                onPauseAudio = {
                    if (routeState.isPlaybackActuallyPlaying && routeState.appState.playback.sourceLabel == "Verso Encore") {
                        routeActions.playback.pauseIfPlaying()
                    }
                },
                onRestorePreviousQueue = {
                    val (prevQueue, prevIndex, prevSource) = initialPlayback
                    if (prevQueue.isNotEmpty() && prevIndex in prevQueue.indices) {
                        routeActions.playback.restoreQueueSnapshot(
                            songs = prevQueue,
                            currentIndex = prevIndex,
                            positionMs = initialPosMs,
                            sourceLabel = prevSource.first,
                            sourcePlaylistId = prevSource.second,
                            wasPlaying = initialWasPlaying,
                        )
                    }
                },
                onSetMuted = { muted ->
                    val audioManager = context.getSystemService(android.content.Context.AUDIO_SERVICE) as? android.media.AudioManager
                    audioManager?.adjustStreamVolume(
                        android.media.AudioManager.STREAM_MUSIC,
                        if (muted) android.media.AudioManager.ADJUST_MUTE else android.media.AudioManager.ADJUST_UNMUTE,
                        0,
                    )
                },
                onPlayTopTracks = { topSongs ->
                    val first = topSongs.firstOrNull() ?: return@RecapScreen
                    routeActions.playback.playSongQueue(
                        song = first,
                        queue = topSongs,
                        sourceLabel = "Verso Encore",
                    )
                },
                onCreateTopPlaylist = { name, songs ->
                    val ids = songs.take(100).map { it.id }
                    if (ids.isNotEmpty()) {
                        routeActions.playlists.createPlaylistAndAddSongs(name, ids)
                    }
                },
            )
        }
        composable(RootRouteRegistry.YOUTUBE_FAVORITES) {
            val accountState by youTubeCatalog.accountState.collectAsStateWithLifecycle()
            val scope = androidx.compose.runtime.rememberCoroutineScope()
            val favoriteSongIds = routeState.appState.favoriteSongIds
            val songsById = routeState.libraryDerivedState.songsById
            val playback = routeState.appState.playback
            val inAppFavoriteSongs = androidx.compose.runtime.remember(
                songsById,
                favoriteSongIds,
                playback.currentSong,
                playback.queue,
                accountState.likedSongs,
            ) {
                val likedById = accountState.likedSongs.associateBy { it.id }
                val queueById = playback.queue.associateBy { it.id }
                favoriteSongIds.toList().asReversed().mapNotNull { id ->
                    songsById[id]
                        ?: playback.currentSong?.takeIf { it.id == id }
                        ?: queueById[id]
                        ?: likedById[id]
                        ?: elovaire.music.droidbeauty.app.data.youtube.YouTubeSongRegistry.find(id)
                }
            }
            YouTubeFavoritesScreen(
                inAppFavoriteSongs = inAppFavoriteSongs,
                accountState = accountState,
                topPadding = padding.topContent,
                bottomPadding = padding.bottomContent,
                onBack = { navState.navController.popBackStack() },
                onRefreshAccount = {
                    scope.launch { youTubeCatalog.syncAccountLibrary() }
                },
                onSongSelected = { song, queue ->
                    routeActions.playback.playSongQueue(
                        song = song,
                        queue = queue,
                        sourceLabel = song.title,
                    )
                },
                onSongMoreActions = { song -> routeActions.playlists.toggleFavorite(song.id) },
                onOpenSettings = { navState.navigateTo(SETTINGS_ROUTE) },
            )
        }
        composable(RootRouteRegistry.YOUTUBE_DOWNLOADS) {
            val downloadsState by youTubeDownloadManager.state.collectAsStateWithLifecycle()
            YouTubeDownloadsScreen(
                downloadsState = downloadsState,
                favoriteSongIds = routeState.appState.favoriteSongIds,
                bottomPadding = padding.bottomContent,
                totalDownloadsSizeBytes = youTubeDownloadManager.totalDownloadsSizeBytes(),
                onBack = { navState.navController.popBackStack() },
                onPlaySong = { song, queue, label ->
                    routeActions.playback.playSongQueue(
                        song = song,
                        queue = queue,
                        sourceLabel = label,
                    )
                },
                onOpenCollection = { collection ->
                    navState.navigateTo(
                        Routes.youtubeCollection(
                            collectionId = collection.id,
                            isAlbum = collection.isAlbum,
                            title = collection.title,
                            subtitle = collection.subtitle,
                            artUri = collection.thumbnailUri?.toString(),
                        ),
                    )
                },
                onCancelDownload = youTubeDownloadManager::cancelDownload,
                onRetryDownload = youTubeDownloadManager::retryDownload,
                onRetryAllFailed = youTubeDownloadManager::retryAllFailed,
                onRemoveCollectionDownload = youTubeDownloadManager::removeCollectionDownload,
                onClearAllDownloads = youTubeDownloadManager::clearAllDownloads,
                onToggleFavorite = routeActions.playlists::toggleFavorite,
            )
        }
        composable(RootRouteRegistry.RECENTLY_ADDED) {
            AlbumTransitionContent(this) {
                RecentlyAddedRouteHost(
                    routeState = routeState,
                    routeActions = routeActions,
                    padding = padding,
                )
            }
        }
        composable(RootRouteRegistry.AUDIOBOOKS) {
            AlbumTransitionContent(this) {
                AudiobooksRouteHost(routeState, routeActions, padding)
            }
        }
        composable(
            route = RootRouteRegistry.AUDIOBOOK,
            arguments = listOf(navArgument("bookKey") { type = NavType.StringType }),
        ) { backStackEntry ->
            AlbumTransitionContent(this) {
                AudiobookDetailRouteHost(
                    stableKey = backStackEntry.audiobookRouteKey(),
                    routeState = routeState,
                    routeActions = routeActions,
                    padding = padding,
                    chapterReader = audiobookChapterReader,
                    descriptionReader = audiobookDescriptionReader,
                )
            }
        }
        composable(
            route = RootRouteRegistry.AUDIOBOOK_TAG_EDITOR,
            arguments = listOf(navArgument("bookKey") { type = NavType.StringType }),
        ) { backStackEntry ->
            AudiobookTagEditorRouteHost(
                bookKey = backStackEntry.audiobookRouteKey(),
                backStackEntry = backStackEntry,
                viewModelFactory = viewModelFactory,
                appLanguage = routeState.appState.appLanguage,
                onBack = routeActions::navigateUp,
                onSaveSucceeded = routeActions::completeAudiobookTagEdit,
            )
        }
        composable(RootRouteRegistry.PLAYLISTS) {
            val accountState by youTubeCatalog.accountState.collectAsStateWithLifecycle()
            val downloadsState by youTubeDownloadManager.state.collectAsStateWithLifecycle()
            val scope = androidx.compose.runtime.rememberCoroutineScope()
            val spotifyState by spotifyClient.state.collectAsStateWithLifecycle()
            val inAppFavoritesCount = routeState.appState.favoriteSongIds.size
            val totalFavoritesCount = inAppFavoritesCount + accountState.likedSongs.count { it.id !in routeState.appState.favoriteSongIds }
            PlaylistsRouteHost(
                navState = navState,
                state = routeState,
                routeActions = routeActions,
                padding = padding,
                youTubePlaylists = accountState.userPlaylists,
                onOpenYouTubePlaylist = { ytPlaylist ->
                    navState.navigateTo(
                        Routes.youtubeCollection(
                            collectionId = ytPlaylist.id,
                            isAlbum = false,
                            title = ytPlaylist.title,
                            subtitle = ytPlaylist.subtitle,
                            artUri = ytPlaylist.thumbnailUri?.toString(),
                        ),
                    )
                },
                isYouTubeLoggedIn = accountState.isLoggedIn,
                isYouTubeSyncing = accountState.isSyncing,
                onSyncYouTube = { scope.launch { youTubeCatalog.syncAccountLibrary(force = true) } },
                onOpenSettings = { navState.navigateTo(SETTINGS_ROUTE) },
                importedCoverUris = importedCoverUris,
                spotifyState = spotifyState,
                onOpenSpotifyLogin = { navState.navigateTo(Routes.spotifyLogin()) },
                onSyncSpotify = { force ->
                    if (force || spotifyState.playlists.isEmpty()) {
                        navState.navigateTo(Routes.spotifyLogin())
                    } else {
                        scope.launch { spotifyClient.enrichMissingTrackCounts() }
                    }
                },
                onSignOutSpotify = {
                    spotifyClient.signOut()
                },
                onOpenSpotifyPlaylist = { summary ->
                    val existing = routeState.appState.playlists.firstOrNull {
                        !it.isSystem && it.name.equals(summary.name, ignoreCase = true)
                    }
                    if (existing != null) {
                        routeActions.openPlaylist(existing.id, ExpandOrigin())
                        true
                    } else {
                        val tracks = spotifyClient.fetchPlaylistTracks(
                            playlistId = summary.id,
                            playlistName = summary.name,
                            expectedTrackCount = summary.trackCount,
                        )
                        val createdId = onImportSpotifyPlaylist(summary.name, summary.coverUrl, tracks)
                        if (createdId != null) {
                            routeActions.openPlaylist(createdId, ExpandOrigin())
                            true
                        } else {
                            spotifyClient.updateImportProgress(null)
                            false
                        }
                    }
                },
            )
        }
        composable(RootRouteRegistry.SEARCH) {
            AlbumTransitionContent(this) {
                SearchRouteHost(
                    navState = navState,
                    routeState = routeState,
                    routeActions = routeActions,
                    padding = padding,
                    searchViewModel = searchViewModel,
                    youtubeHomeViewModel = youtubeHomeViewModel,
                    onYouTubeArtistSelected = { artistId ->
                        navState.navigateTo(Routes.youtubeArtist(artistId))
                    },
                    onYouTubeCollectionSelected = { summary, isAlbum ->
                        navState.navigateTo(
                            Routes.youtubeCollection(
                                collectionId = summary.id,
                                isAlbum = isAlbum,
                                title = summary.title,
                                subtitle = summary.subtitle,
                                artUri = summary.thumbnailUri?.toString(),
                            ),
                        )
                    },
                )
            }
        }
        composable(
            route = RootRouteRegistry.PLAYLIST,
            arguments = listOf(navArgument("playlistId") { type = NavType.LongType }),
        ) { backStackEntry ->
            val detailId = backStackEntry.playlistRouteId()
            val downloadsState by youTubeDownloadManager.state.collectAsStateWithLifecycle()
            val ytAccountState by youTubeCatalog.accountState.collectAsStateWithLifecycle()
            PlaylistDetailRouteHost(
                playlistId = detailId,
                state = routeState,
                routeActions = routeActions,
                padding = padding,
                coverUriOverride = detailId?.let { importedCoverUris[it] },
                downloadedVideoIds = downloadsState.downloadedVideoIds,
                onDownloadPlaylist = { songs, collection ->
                    youTubeDownloadManager.enqueueCollection(songs, collection)
                },
                onRemovePlaylistDownload = youTubeDownloadManager::removeCollectionDownload,
                onUpdateCoverImage = onUpdatePlaylistCover,
                onExportToYouTube = if (ytAccountState.isLoggedIn) {
                    { title, songs ->
                        youTubeCatalog.exportLocalPlaylistToYouTube(title, songs) != null
                    }
                } else {
                    null
                },
            )
        }
        composable(
            route = RootRouteRegistry.SMART_PLAYLIST,
            arguments = listOf(navArgument("smartPlaylistId") { type = NavType.LongType }),
        ) { backStackEntry ->
            SmartPlaylistDetailRouteHost(backStackEntry.smartPlaylistRouteId(), routeState, routeActions, padding)
        }
        composable(RootRouteRegistry.SMART_PLAYLIST_EDITOR) {
            SmartPlaylistEditorRouteHost(null, routeState, routeActions, padding)
        }
        composable(
            route = RootRouteRegistry.SMART_PLAYLIST_EDITOR_EXISTING,
            arguments = listOf(navArgument("smartPlaylistId") { type = NavType.LongType }),
        ) { backStackEntry ->
            SmartPlaylistEditorRouteHost(backStackEntry.smartPlaylistRouteId(), routeState, routeActions, padding)
        }
        composable(
            route = RootRouteRegistry.ALBUM,
            arguments = listOf(navArgument("albumId") { type = NavType.LongType }),
        ) { backStackEntry ->
            AlbumTransitionContent(this) {
                AlbumRouteHost(backStackEntry.albumRouteId(), navState, routeState, routeActions, padding)
            }
        }
        composable(
            route = RootRouteRegistry.ALBUM_TAG_EDITOR,
            arguments = listOf(navArgument("albumId") { type = NavType.LongType }),
        ) { backStackEntry ->
            AlbumTagEditorRouteHost(
                albumId = backStackEntry.albumRouteId(),
                backStackEntry = backStackEntry,
                viewModelFactory = viewModelFactory,
                appLanguage = routeState.appState.appLanguage,
                onBack = routeActions::navigateUp,
            )
        }
        composable(
            route = RootRouteRegistry.LIBRARY_COLLECTION,
            arguments = listOf(
                navArgument("kind") { type = NavType.StringType },
            ),
        ) { backStackEntry ->
            val accountState by youTubeCatalog.accountState.collectAsStateWithLifecycle()
            AlbumTransitionContent(this) {
                LibraryCollectionRouteHost(
                    kind = backStackEntry.libraryCollectionKindArg(),
                    routeState = routeState,
                    routeActions = routeActions,
                    padding = padding,
                    artistImageRepository = artistImageRepository,
                    youTubeSongs = accountState.likedSongs,
                    youTubeAlbums = accountState.userAlbums,
                    youTubeArtists = accountState.userArtists,
                    onOpenYouTubeAlbum = { ytAlbum ->
                        navState.navigateTo(
                            Routes.youtubeCollection(
                                collectionId = ytAlbum.id,
                                isAlbum = true,
                                title = ytAlbum.title,
                                subtitle = ytAlbum.subtitle,
                                artUri = ytAlbum.thumbnailUri?.toString(),
                            ),
                        )
                    },
                    onOpenYouTubeArtist = { ytArtist ->
                        navState.navigateTo(Routes.youtubeArtist(ytArtist.id))
                    },
                )
            }
        }
        composable(
            route = RootRouteRegistry.GENRE,
            arguments = listOf(navArgument("genre") { type = NavType.StringType }),
        ) { backStackEntry ->
            AlbumTransitionContent(this) {
                GenreRouteHost(backStackEntry.genreRouteArg(), routeState, routeActions, padding)
            }
        }
        composable(
            route = RootRouteRegistry.YOUTUBE_ARTIST,
            arguments = listOf(navArgument("artistId") { type = NavType.StringType }),
        ) { backStackEntry ->
            val artistId = android.net.Uri.decode(
                backStackEntry.arguments?.getString("artistId").orEmpty(),
            )
            YouTubeArtistScreen(
                artistId = artistId,
                youTubeCatalog = youTubeCatalog,
                favoriteSongIds = routeState.appState.favoriteSongIds,
                bottomPadding = padding.bottomContent,
                onBack = { navState.navController.popBackStack() },
                onPlaySongs = { song, queue, label ->
                    routeActions.playback.playSongQueue(
                        song = song,
                        queue = queue,
                        sourceLabel = label,
                    )
                },
                onShuffleSongs = { queue, label ->
                    if (queue.isNotEmpty()) {
                        val shuffled = queue.shuffled()
                        routeActions.playback.playSongQueue(
                            song = shuffled.first(),
                            queue = shuffled,
                            sourceLabel = label,
                        )
                    }
                },
                onCollectionSelected = { summary, isAlbum ->
                    navState.navigateTo(
                        Routes.youtubeCollection(
                            collectionId = summary.id,
                            isAlbum = isAlbum,
                            title = summary.title,
                            subtitle = summary.subtitle,
                            artUri = summary.thumbnailUri?.toString(),
                        ),
                    )
                },
                onArtistSelected = { nextId ->
                    navState.navigateTo(Routes.youtubeArtist(nextId))
                },
                onToggleFavorite = routeActions.playlists::toggleFavorite,
            )
        }
        composable(
            route = RootRouteRegistry.YOUTUBE_COLLECTION,
            arguments = listOf(
                navArgument("collectionId") { type = NavType.StringType },
                navArgument("isAlbum") { type = NavType.BoolType; defaultValue = true },
                navArgument("title") { type = NavType.StringType; defaultValue = "" },
                navArgument("subtitle") { type = NavType.StringType; defaultValue = "" },
                navArgument("artUri") { type = NavType.StringType; defaultValue = "" },
            ),
        ) { backStackEntry ->
            val args = backStackEntry.arguments
            val collectionId = android.net.Uri.decode(args?.getString("collectionId").orEmpty())
            val isAlbum = args?.getBoolean("isAlbum") ?: true
            val title = android.net.Uri.decode(args?.getString("title").orEmpty())
            val subtitle = android.net.Uri.decode(args?.getString("subtitle").orEmpty())
            val artUri = android.net.Uri.decode(args?.getString("artUri").orEmpty()).takeIf(String::isNotBlank)
            val downloadsState by youTubeDownloadManager.state.collectAsStateWithLifecycle()
            val offlineCollection = remember(collectionId, downloadsState.downloadedCollections) {
                downloadsState.downloadedCollections.firstOrNull { it.id == collectionId }
            }
            YouTubeCollectionScreen(
                collectionId = collectionId,
                isAlbum = isAlbum,
                initialTitle = title,
                initialSubtitle = subtitle,
                initialArtUri = artUri,
                youTubeCatalog = youTubeCatalog,
                offlineCollection = offlineCollection,
                downloadedVideoIds = downloadsState.downloadedVideoIds,
                activeDownloadVideoIds = downloadsState.activeVideoIds,
                favoriteSongIds = routeState.appState.favoriteSongIds,
                bottomPadding = padding.bottomContent,
                onBack = { navState.navController.popBackStack() },
                onPlaySongs = { song, queue, label ->
                    routeActions.playback.playSongQueue(
                        song = song,
                        queue = queue,
                        sourceLabel = label,
                    )
                },
                onShuffleSongs = { queue, label ->
                    if (queue.isNotEmpty()) {
                        val shuffled = queue.shuffled()
                        routeActions.playback.playSongQueue(
                            song = shuffled.first(),
                            queue = shuffled,
                            sourceLabel = label,
                        )
                    }
                },
                onPlayNextSongs = routeActions.playback::playNextSongs,
                onAddSongsToQueue = routeActions.playback::enqueueSongs,
                onDownloadCollection = youTubeDownloadManager::enqueueCollection,
                onRemoveCollectionDownload = youTubeDownloadManager::removeCollectionDownload,
                onToggleFavorite = routeActions.playlists::toggleFavorite,
            )
        }
        composable(
            route = RootRouteRegistry.EDITORIAL_SECTION,
            arguments = listOf(
                navArgument("sectionId") { type = NavType.StringType },
            ),
        ) { backStackEntry ->
            val sectionId = EditorialSectionId.fromRouteKey(
                backStackEntry.arguments?.getString("sectionId"),
            )
            val editorialState by youtubeHomeViewModel.editorialState.collectAsStateWithLifecycle()
            val onOpenCollection = remember(navState) {
                { collection: elovaire.music.droidbeauty.app.data.youtube.YouTubeHomeItem.Collection ->
                    navState.navigateTo(
                        Routes.youtubeCollection(
                            collectionId = collection.summary.id,
                            isAlbum = collection.isAlbum,
                            title = collection.summary.title,
                            subtitle = collection.summary.subtitle,
                            artUri = collection.summary.thumbnailUri?.toString(),
                        ),
                    )
                }
            }
            val onOpenExploreMood = remember(navState) {
                { mood: elovaire.music.droidbeauty.app.data.youtube.YouTubeHomeItem.Mood ->
                    navState.navigateTo(
                        Routes.exploreMood(
                            browseId = mood.browseId,
                            params = mood.params,
                            title = mood.title,
                        ),
                    )
                }
            }
            val onSelectTrendingTrack = remember(routeActions) {
                { song: elovaire.music.droidbeauty.app.domain.model.Song,
                  queue: List<elovaire.music.droidbeauty.app.domain.model.Song> ->
                    routeActions.playback.playSongQueue(
                        song = song,
                        queue = queue,
                        sourceLabel = song.artist.ifBlank { "Verso" },
                    )
                }
            }
            val statsRecentSongs by listeningStatsStore.recentSongs.collectAsStateWithLifecycle()
            val mergedRecentSongs = remember(statsRecentSongs, routeState.recentSongs) {
                (statsRecentSongs + routeState.recentSongs).distinctBy { it.id }
            }
            EditorialSectionDetailScreen(
                sectionId = sectionId,
                editorialState = editorialState,
                recentSongs = mergedRecentSongs,
                bottomPadding = padding.bottomContent,
                onBack = { navState.navController.popBackStack() },
                onOpenCollection = onOpenCollection,
                onSelectRecentSong = routeActions.playback::playSongFromAlbumOrSingle,
                onSelectTrendingTrack = onSelectTrendingTrack,
                onOpenExploreMood = onOpenExploreMood,
                onRetrySection = youtubeHomeViewModel::retryEditorialSection,
            )
        }
        composable(
            route = RootRouteRegistry.EXPLORE_MOOD,
            arguments = listOf(
                navArgument("browseId") { type = NavType.StringType; defaultValue = "" },
                navArgument("params") { type = NavType.StringType; defaultValue = "" },
                navArgument("title") { type = NavType.StringType; defaultValue = "" },
            ),
        ) { backStackEntry ->
            val args = backStackEntry.arguments
            val browseId = android.net.Uri.decode(args?.getString("browseId").orEmpty())
            val params = android.net.Uri.decode(args?.getString("params").orEmpty()).takeIf(String::isNotBlank)
            val title = android.net.Uri.decode(args?.getString("title").orEmpty())
            val editorialState by youtubeHomeViewModel.editorialState.collectAsStateWithLifecycle()
            val availableMoods = remember(editorialState.moods) {
                (editorialState.moods as? EditorialSectionState.Content)?.items.orEmpty()
            }
            val onOpenCollection = remember(navState) {
                { collection: elovaire.music.droidbeauty.app.data.youtube.YouTubeHomeItem.Collection ->
                    navState.navigateTo(
                        Routes.youtubeCollection(
                            collectionId = collection.summary.id,
                            isAlbum = collection.isAlbum,
                            title = collection.summary.title,
                            subtitle = collection.summary.subtitle,
                            artUri = collection.summary.thumbnailUri?.toString(),
                        ),
                    )
                }
            }
            val onSelectTrack = remember(routeActions) {
                { song: elovaire.music.droidbeauty.app.domain.model.Song,
                  queue: List<elovaire.music.droidbeauty.app.domain.model.Song> ->
                    routeActions.playback.playSongQueue(
                        song = song,
                        queue = queue,
                        sourceLabel = song.artist.ifBlank { "Verso" },
                    )
                }
            }
            ExploreMoodScreen(
                initialBrowseId = browseId,
                initialParams = params,
                initialTitle = title,
                availableMoods = availableMoods,
                youTubeCatalog = youTubeCatalog,
                bottomPadding = padding.bottomContent,
                onBack = { navState.navController.popBackStack() },
                onOpenCollection = onOpenCollection,
                onSelectTrack = onSelectTrack,
            )
        }
        composable(
            route = RootRouteRegistry.ARTIST,
            arguments = listOf(navArgument("artistName") { type = NavType.StringType }),
        ) { backStackEntry ->
            AlbumTransitionContent(this) {
                ArtistRouteHost(
                    backStackEntry.artistRouteArg(),
                    routeState,
                    routeActions,
                    padding,
                    artistImageRepository,
                    overlayState,
                )
            }
        }
        composable(RootRouteRegistry.EQUALIZER) {
            EqualizerRouteHost(viewModelFactory, routeActions)
        }
        composable(RootRouteRegistry.CROSSFADE) {
            CrossfadeRouteHost(routeActions, padding)
        }
        composable(RootRouteRegistry.UPSCALER) {
            UpscalerRouteHost(routeActions, padding)
        }
        composable(RootRouteRegistry.AUDIOBOOK_SETTINGS) {
            AudiobookSettingsRouteHost(routeActions, padding)
        }
        composable(RootRouteRegistry.SETTINGS_ACCOUNTS) {
            val accountState by youTubeCatalog.accountState.collectAsStateWithLifecycle()
            val qualityState by youTubeCatalog.qualityState.collectAsStateWithLifecycle()
            val downloadsState by youTubeDownloadManager.state.collectAsStateWithLifecycle()
            val lastFmState by lastFmClient.state.collectAsStateWithLifecycle()
            val listenBrainzState by listenBrainzClient.state.collectAsStateWithLifecycle()
            val discordRpcState by discordPresenceClient.state.collectAsStateWithLifecycle()
            val context = androidx.compose.ui.platform.LocalContext.current
            val scope = androidx.compose.runtime.rememberCoroutineScope()
            var musicCacheSizeBytes by remember { androidx.compose.runtime.mutableLongStateOf(0L) }
            var downloadsSizeBytes by remember { androidx.compose.runtime.mutableLongStateOf(0L) }
            var storageRefreshNonce by remember { androidx.compose.runtime.mutableIntStateOf(0) }
            androidx.compose.runtime.LaunchedEffect(storageRefreshNonce, downloadsState.downloadedSongs.size) {
                val (cacheBytes, dlBytes) = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    directorySizeBytes(context.cacheDir) to youTubeDownloadManager.totalDownloadsSizeBytes()
                }
                musicCacheSizeBytes = cacheBytes
                downloadsSizeBytes = dlBytes
            }
            SettingsRouteHost(
                routeState = routeState,
                routeActions = routeActions,
                padding = padding,
                youTubeAccountState = accountState,
                onOpenYouTubeLogin = { navState.navigateTo(Routes.youtubeLogin()) },
                onSyncYouTubeAccount = {
                    scope.launch { youTubeCatalog.syncAccountLibrary(force = true) }
                },
                onSignOutYouTube = {
                    android.webkit.CookieManager.getInstance().removeAllCookies(null)
                    android.webkit.CookieManager.getInstance().flush()
                    youTubeCatalog.signOut()
                },
                youTubeQualityState = qualityState,
                onWifiStreamingQualitySelected = youTubeCatalog::setWifiStreamingQuality,
                onCellularStreamingQualitySelected = youTubeCatalog::setCellularStreamingQuality,
                onDownloadQualitySelected = youTubeCatalog::setDownloadQuality,
                onWifiOnlyDownloadsChanged = youTubeCatalog::setWifiOnlyDownloads,
                onAutoDownloadLikedOnWifiChanged = youTubeCatalog::setAutoDownloadLikedOnWifi,
                onPreferredLyricsProviderSelected = youTubeCatalog::setPreferredLyricsProvider,
                musicCacheSizeBytes = musicCacheSizeBytes,
                downloadsSizeBytes = downloadsSizeBytes,
                onClearMusicCache = {
                    scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                        youTubeCatalog.clearCaches()
                        context.cacheDir.listFiles()?.forEach { it.deleteRecursively() }
                        storageRefreshNonce += 1
                    }
                },
                onClearDownloads = {
                    scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                        youTubeDownloadManager.clearAllDownloads()
                        storageRefreshNonce += 1
                    }
                },
                lastFmState = lastFmState,
                onSignInLastFm = lastFmClient::signIn,
                onToggleLastFmScrobble = lastFmClient::setScrobbleEnabled,
                onSignOutLastFm = lastFmClient::signOut,
                onClearLastFmError = lastFmClient::clearError,
                listenBrainzState = listenBrainzState,
                onSignInListenBrainz = listenBrainzClient::signIn,
                onToggleListenBrainzScrobble = listenBrainzClient::setScrobbleEnabled,
                onSignOutListenBrainz = listenBrainzClient::signOut,
                onClearListenBrainzError = listenBrainzClient::clearError,
                discordRpcState = discordRpcState,
                onSignInDiscord = discordPresenceClient::signInWithToken,
                onToggleDiscordRpc = discordPresenceClient::setRpcEnabled,
                onToggleDiscordTimestamps = discordPresenceClient::setShowTimestamps,
                onToggleDiscordButtons = discordPresenceClient::setShowButtons,
                onToggleDiscordShowWhenPaused = discordPresenceClient::setShowWhenPaused,
                onSignOutDiscord = discordPresenceClient::signOut,
                onClearDiscordError = discordPresenceClient::clearError,
                onSyncYouTubeHistoryChanged = youTubeCatalog::setSyncPlaybackHistoryToYouTube,
                onExportLibraryJson = onExportLibraryJson,
                onImportLibraryJson = onImportLibraryJson,
                onImportPlaylistLink = onImportPlaylistLink,
                scrollToAccounts = true,
            )
        }
        composable(RootRouteRegistry.SETTINGS) {
            val accountState by youTubeCatalog.accountState.collectAsStateWithLifecycle()
            val qualityState by youTubeCatalog.qualityState.collectAsStateWithLifecycle()
            val downloadsState by youTubeDownloadManager.state.collectAsStateWithLifecycle()
            val lastFmState by lastFmClient.state.collectAsStateWithLifecycle()
            val listenBrainzState by listenBrainzClient.state.collectAsStateWithLifecycle()
            val discordRpcState by discordPresenceClient.state.collectAsStateWithLifecycle()
            val context = androidx.compose.ui.platform.LocalContext.current
            val scope = androidx.compose.runtime.rememberCoroutineScope()
            var musicCacheSizeBytes by remember { androidx.compose.runtime.mutableLongStateOf(0L) }
            var downloadsSizeBytes by remember { androidx.compose.runtime.mutableLongStateOf(0L) }
            var storageRefreshNonce by remember { androidx.compose.runtime.mutableIntStateOf(0) }
            androidx.compose.runtime.LaunchedEffect(storageRefreshNonce, downloadsState.downloadedSongs.size) {
                val (cacheBytes, dlBytes) = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    directorySizeBytes(context.cacheDir) to youTubeDownloadManager.totalDownloadsSizeBytes()
                }
                musicCacheSizeBytes = cacheBytes
                downloadsSizeBytes = dlBytes
            }
            SettingsRouteHost(
                routeState = routeState,
                routeActions = routeActions,
                padding = padding,
                youTubeAccountState = accountState,
                onOpenYouTubeLogin = { navState.navigateTo(Routes.youtubeLogin()) },
                onSyncYouTubeAccount = {
                    scope.launch { youTubeCatalog.syncAccountLibrary(force = true) }
                },
                onSignOutYouTube = {
                    android.webkit.CookieManager.getInstance().removeAllCookies(null)
                    android.webkit.CookieManager.getInstance().flush()
                    youTubeCatalog.signOut()
                },
                youTubeQualityState = qualityState,
                onWifiStreamingQualitySelected = youTubeCatalog::setWifiStreamingQuality,
                onCellularStreamingQualitySelected = youTubeCatalog::setCellularStreamingQuality,
                onDownloadQualitySelected = youTubeCatalog::setDownloadQuality,
                onWifiOnlyDownloadsChanged = youTubeCatalog::setWifiOnlyDownloads,
                onAutoDownloadLikedOnWifiChanged = youTubeCatalog::setAutoDownloadLikedOnWifi,
                onPreferredLyricsProviderSelected = youTubeCatalog::setPreferredLyricsProvider,
                musicCacheSizeBytes = musicCacheSizeBytes,
                downloadsSizeBytes = downloadsSizeBytes,
                onClearMusicCache = {
                    scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                        youTubeCatalog.clearCaches()
                        context.cacheDir.listFiles()?.forEach { it.deleteRecursively() }
                        storageRefreshNonce += 1
                    }
                },
                onClearDownloads = {
                    scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                        youTubeDownloadManager.clearAllDownloads()
                        storageRefreshNonce += 1
                    }
                },
                lastFmState = lastFmState,
                onSignInLastFm = lastFmClient::signIn,
                onToggleLastFmScrobble = lastFmClient::setScrobbleEnabled,
                onSignOutLastFm = lastFmClient::signOut,
                onClearLastFmError = lastFmClient::clearError,
                listenBrainzState = listenBrainzState,
                onSignInListenBrainz = listenBrainzClient::signIn,
                onToggleListenBrainzScrobble = listenBrainzClient::setScrobbleEnabled,
                onSignOutListenBrainz = listenBrainzClient::signOut,
                onClearListenBrainzError = listenBrainzClient::clearError,
                discordRpcState = discordRpcState,
                onSignInDiscord = discordPresenceClient::signInWithToken,
                onToggleDiscordRpc = discordPresenceClient::setRpcEnabled,
                onToggleDiscordTimestamps = discordPresenceClient::setShowTimestamps,
                onToggleDiscordButtons = discordPresenceClient::setShowButtons,
                onToggleDiscordShowWhenPaused = discordPresenceClient::setShowWhenPaused,
                onSignOutDiscord = discordPresenceClient::signOut,
                onClearDiscordError = discordPresenceClient::clearError,
                onSyncYouTubeHistoryChanged = youTubeCatalog::setSyncPlaybackHistoryToYouTube,
                onExportLibraryJson = onExportLibraryJson,
                onImportLibraryJson = onImportLibraryJson,
                onImportPlaylistLink = onImportPlaylistLink,
            )
        }
        composable(RootRouteRegistry.YOUTUBE_LOGIN) {
            val scope = androidx.compose.runtime.rememberCoroutineScope()
            YouTubeLoginScreen(
                onBack = routeActions::navigateUp,
                onLoginCookiesExtracted = { cookies ->
                    scope.launch {
                        youTubeCatalog.completeLogin(cookies)
                        navState.navController.popBackStack()
                    }
                },
            )
        }
        composable(RootRouteRegistry.SPOTIFY_LOGIN) {
            val scope = androidx.compose.runtime.rememberCoroutineScope()
            SpotifyLoginScreen(
                onBack = routeActions::navigateUp,
                onSessionCaptured = { spDc, token, exp, clientToken, playlists ->
                    spotifyClient.saveSession(
                        spDc = spDc,
                        accessToken = token,
                        expiresAtMs = exp,
                        clientToken = clientToken,
                        playlists = playlists,
                    )
                    scope.launch { spotifyClient.enrichMissingTrackCounts() }
                    navState.navController.popBackStack()
                },
            )
        }
        composable(RootRouteRegistry.MANAGE_PLAYLISTS) {
            ManagePlaylistsRouteHost(routeState, routeActions, padding)
        }
        composable(RootRouteRegistry.LIBRARY_FOLDERS) {
            LibraryFoldersRouteHost(routeState, routeActions, padding)
        }
        composable(RootRouteRegistry.NOW_PLAYING_BAR_STYLE) {
            NowPlayingBarStyleRouteHost(routeState, routeActions, padding)
        }
        composable(RootRouteRegistry.HOME_LAYOUT) {
            HomeLayoutScreen(bottomPadding = padding.detailBottom, onBack = routeActions::navigateUp)
        }
        composable(RootRouteRegistry.SMART_PLAYLIST_SETTINGS) {
            SmartPlaylistSettingsRouteHost(routeActions, padding)
        }
        composable(RootRouteRegistry.CHANGELOG) {
            ChangelogRouteHost(routeActions)
        }
        composable(RootRouteRegistry.ABOUT) {
            AboutRouteHost(routeActions, padding)
        }
        composable(RootRouteRegistry.PRIVACY_POLICY) {
            PrivacyPolicyRouteHost(routeState, routeActions, padding)
        }
    }
}

@Composable
private fun SearchRouteHost(
    navState: RootNavigationState,
    routeState: RootRouteState,
    routeActions: RootRouteActions,
    padding: RootRoutePadding,
    searchViewModel: SearchViewModel,
    youtubeHomeViewModel: YouTubeHomeViewModel,
    onYouTubeArtistSelected: (String) -> Unit = {},
    onYouTubeCollectionSelected: (YouTubeCollectionSummary, Boolean) -> Unit = { _, _ -> },
) {
    SearchRoute(
        viewModel = searchViewModel,
        libraryState = routeState.appState.library,
        playlists = routeState.appState.playlists,
        favoriteSongIds = routeState.appState.favoriteSongIds,
        topPadding = padding.topContent,
        bottomPadding = padding.bottomContent,
        scrollToTopRequestVersion = navState.searchScrollRequestVersion,
        onSearchActiveChanged = routeActions.onSearchActiveChanged,
        onPlaySong = { song, queue ->
            if (elovaire.music.droidbeauty.app.data.youtube.YouTubeUri.isYouTubeUri(song.uri)) {
                routeActions.playback.playSongQueue(
                    song = song,
                    queue = listOf(song),
                    sourceLabel = song.artist.ifBlank { "Verso" },
                )
                youtubeHomeViewModel.loadSmartRelatedForQueue(song) { related ->
                    routeActions.playback.enqueueSongs(related)
                }
            } else {
                routeActions.playback.playSongQueue(
                    song = song,
                    queue = queue,
                    sourceLabel = searchViewModel.playbackSourceLabelFor(queue, song.album),
                )
            }
        },
        onAlbumSelected = { album, origin ->
            routeActions.openAlbum(album, origin, AlbumOpenSource.SearchResults)
        },
        onArtistSelected = routeActions::openArtist,
        onAudiobookSelected = { book -> routeActions.openAudiobook(book.stableKey) },
        onPlaylistSelected = { playlist -> routeActions.openPlaylist(playlist.id) },
        onToggleFavorite = routeActions.playlists::toggleFavorite,
        onYouTubeArtistSelected = onYouTubeArtistSelected,
        onYouTubeCollectionSelected = onYouTubeCollectionSelected,
    )
}

private fun directorySizeBytes(root: java.io.File?): Long {
    if (root == null || !root.exists()) return 0L
    if (root.isFile) return root.length()
    return root.listFiles()?.sumOf(::directorySizeBytes) ?: 0L
}
