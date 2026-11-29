package elovaire.music.droidbeauty.app.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.async
import kotlinx.coroutines.launch

/** Owns the ready-state shell after the root permission gate has granted media access. */
@Composable
internal fun ElovaireRootReadyHost(
    composition: RootComposition,
    resetHomeScrollOnColdStart: Boolean,
) {
    val appState by composition.rootViewModel.appState.collectAsStateWithLifecycle()
    val rawDerivedState = rememberRootLibraryDerivedState(
        library = appState.library,
        playback = appState.playback,
        playlists = appState.playlists,
        songPlayCounts = appState.songPlayCounts,
    )
    val importedPlaylistsSnapshot by composition.importedPlaylistStore.snapshot.collectAsStateWithLifecycle()
    val derivedState = androidx.compose.runtime.remember(rawDerivedState, importedPlaylistsSnapshot) {
        if (importedPlaylistsSnapshot.songsById.isEmpty()) {
            rawDerivedState
        } else {
            rawDerivedState.copy(
                songsById = importedPlaylistsSnapshot.songsById + rawDerivedState.songsById,
            )
        }
    }
    val albumCollectionLayoutMode = appState.albumCollectionLayoutModeName.toAlbumLayoutMode()
    val libraryState = appState.library
    val playbackState = appState.playback
    val isPlaybackActuallyPlaying = playbackState.isPlaying && playbackState.currentSong != null
    val uiRuntime = rememberRootUiRuntime(
        navController = composition.navController,
        routeState = appState,
        libraryState = libraryState,
        playbackState = playbackState,
        albumsById = derivedState.albumsById,
        isPlaybackActuallyPlaying = isPlaybackActuallyPlaying,
    )
    val navigationState = uiRuntime.navigationState
    val currentRoute = uiRuntime.routeObservation.route
    val playerLayerController = uiRuntime.playerLayerController
    RootEffectsHost(
        composition = composition,
        uiRuntime = uiRuntime,
        derivedState = derivedState,
    )

    androidx.compose.runtime.LaunchedEffect(composition.youTubeCatalog) {
        if (composition.youTubeCatalog.accountState.value.isLoggedIn) {
            composition.youTubeCatalog.syncAccountLibrary()
        }
    }
    androidx.compose.runtime.LaunchedEffect(Unit) {
        val savedCompasso = composition.compassoEngine.restorePersistedQueueState()
        if (playbackState.queue.isEmpty() && playbackState.currentSong == null) {
            val saved = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                composition.listeningStatsStore.loadLastPlaybackSession()
            }
            if (saved != null && saved.queue.isNotEmpty() && playbackState.queue.isEmpty()) {
                val activeSong = saved.queue[saved.currentIndex]
                composition.playback.restorePausedQueue(
                    songs = saved.queue,
                    currentIndex = saved.currentIndex,
                    positionMs = saved.positionMs,
                    sourceLabel = activeSong.album.ifBlank { activeSong.artist },
                )
            } else if (savedCompasso != null && playbackState.queue.isEmpty()) {
                val restoredSongs = elovaire.music.droidbeauty.app.data.compasso.CompassoQueueSerializer
                    .decodeSongs(savedCompasso.queueJson)
                if (restoredSongs.isNotEmpty()) {
                    val idx = savedCompasso.currentIndex.coerceIn(restoredSongs.indices)
                    val activeSong = restoredSongs[idx]
                    composition.playback.restorePausedQueue(
                        songs = restoredSongs,
                        currentIndex = idx,
                        positionMs = 0L,
                        sourceLabel = activeSong.album.ifBlank { activeSong.artist },
                    )
                }
            }
        }
    }
    androidx.compose.runtime.LaunchedEffect(playbackState.currentSong?.id, playbackState.queue.size, isPlaybackActuallyPlaying) {
        val current = playbackState.currentSong ?: return@LaunchedEffect
        val queue = playbackState.queue.ifEmpty { listOf(current) }
        val index = queue.indexOfFirst { it.id == current.id }.coerceAtLeast(0)
        composition.listeningStatsStore.saveLastPlaybackSession(
            queue = queue,
            currentIndex = index,
            positionMs = composition.playback.progressState.value.positionMs,
        )
        if (composition.compassoEngine.uiState.value.isActive) {
            composition.compassoEngine.persistQueueState(queue, index)
        }
    }
    var previousFavoriteIds by androidx.compose.runtime.remember {
        androidx.compose.runtime.mutableStateOf<Set<Long>?>(null)
    }
    androidx.compose.runtime.LaunchedEffect(appState.favoriteSongIds) {
        val prev = previousFavoriteIds
        previousFavoriteIds = appState.favoriteSongIds
        val quality = composition.youTubeCatalog.qualityState.value
        val canAutoDownload = quality.autoDownloadLikedOnWifi && composition.youTubeDownloadManager.isOnWifi()
        fun resolveFavoriteSong(songId: Long): elovaire.music.droidbeauty.app.domain.model.Song? {
            return derivedState.songsById[songId]
                ?: playbackState.currentSong?.takeIf { it.id == songId }
                ?: playbackState.queue.firstOrNull { it.id == songId }
                ?: composition.youTubeCatalog.accountState.value.likedSongs.firstOrNull { it.id == songId }
                ?: elovaire.music.droidbeauty.app.data.youtube.YouTubeSongRegistry.find(songId)
        }
        if (prev != null) {
            val newlyLiked = appState.favoriteSongIds - prev
            for (likedId in newlyLiked) {
                val song = resolveFavoriteSong(likedId)
                if (song != null) {
                    if (elovaire.music.droidbeauty.app.data.youtube.YouTubeUri.isYouTubeUri(song.uri) ||
                        derivedState.songsById[likedId] == null
                    ) {
                        composition.importedPlaylistStore.registerFavoriteSong(song)
                    }
                    composition.compassoEngine.recordLikeSignal(song)
                    if (canAutoDownload && elovaire.music.droidbeauty.app.data.youtube.YouTubeUri.isYouTubeUri(song.uri)) {
                        composition.youTubeDownloadManager.enqueueDownload(song)
                    }
                }
            }
        } else {
            for (favId in appState.favoriteSongIds) {
                if (derivedState.songsById[favId] == null) {
                    resolveFavoriteSong(favId)?.let { song ->
                        composition.importedPlaylistStore.registerFavoriteSong(song)
                    }
                }
            }
        }
    }
    val ytQualityState by composition.youTubeCatalog.qualityState.collectAsStateWithLifecycle()
    androidx.compose.runtime.LaunchedEffect(ytQualityState.autoDownloadLikedOnWifi, appState.favoriteSongIds.size) {
        if (ytQualityState.autoDownloadLikedOnWifi && composition.youTubeDownloadManager.isOnWifi()) {
            val downloadedIds = composition.youTubeDownloadManager.state.value.downloadedVideoIds
            for (favId in appState.favoriteSongIds) {
                val song = derivedState.songsById[favId] ?: continue
                val videoId = elovaire.music.droidbeauty.app.data.youtube.YouTubeUri.videoId(song.uri) ?: continue
                if (videoId !in downloadedIds) {
                    composition.youTubeDownloadManager.enqueueDownload(song)
                }
            }
        }
    }
    val actionRuntime = rememberRootActionRuntime(
        context = composition.context,
        playback = composition.playback,
        playlistStore = composition.playlistStore,
        favoritesStore = composition.favoritesStore,
        libraryDependencies = composition.libraryActionDependencies,
        settingsDependencies = composition.settingsActionDependencies,
        updateController = composition.updateController,
        navController = composition.navController,
        appState = appState,
        derivedState = derivedState,
        albumCollectionLayoutMode = albumCollectionLayoutMode,
        resetHomeScrollOnColdStart = resetHomeScrollOnColdStart,
        permissionController = composition.permissionController,
        deleteController = composition.deleteController,
        uiRuntime = uiRuntime,
        youTubeCatalog = composition.youTubeCatalog,
        youTubeDownloadManager = composition.youTubeDownloadManager,
        compassoEngine = composition.compassoEngine,
        importedPlaylistStore = composition.importedPlaylistStore,
    )

    androidx.compose.runtime.CompositionLocalProvider(
        LocalCompassoEngine provides composition.compassoEngine,
    ) {
    ElovaireRootShell(
        overscrollFactory = uiRuntime.shellInputs.overscrollFactory,
        songMenuActions = actionRuntime.songMenuActions,
        chromeHazeState = uiRuntime.shellInputs.chromeHazeState,
        sharedBackIconPainter = uiRuntime.shellInputs.sharedBackIconPainter,
        sharedTopMenuIconPainter = uiRuntime.shellInputs.sharedTopMenuIconPainter,
        appLanguage = appState.appLanguage,
        chromeVisibility = uiRuntime.chromeVisibility,
        sharedTopBarController = uiRuntime.shellInputs.sharedTopBarController,
        navHostBlur = uiRuntime.shellInputs.navHostBlur,
        navHostScrimAlpha = uiRuntime.shellInputs.navHostScrimAlpha,
        routeHost = { routePadding, modifier ->
            val readyHostContext = androidx.compose.ui.platform.LocalContext.current
            val spotifyClient = androidx.compose.runtime.remember(readyHostContext) {
                elovaire.music.droidbeauty.app.data.spotify.SpotifyPlaylistClient(readyHostContext)
            }
            RootRouteGraph(
                navState = navigationState,
                motionTransitions = composition.motionTransitions,
                routeState = actionRuntime.routeState,
                routeActions = actionRuntime.routeActions,
                overlayState = uiRuntime.overlayState,
                padding = routePadding,
                searchViewModel = composition.searchViewModel,
                youtubeHomeViewModel = composition.youtubeHomeViewModel,
                youTubeCatalog = composition.youTubeCatalog,
                youTubeDownloadManager = composition.youTubeDownloadManager,
                listeningStatsStore = composition.listeningStatsStore,
                lastFmClient = composition.lastFmClient,
                listenBrainzClient = composition.listenBrainzClient,
                discordPresenceClient = composition.discordPresenceClient,
                spotifyClient = spotifyClient,
                onExportLibraryJson = {
                    elovaire.music.droidbeauty.app.data.settings.LibraryBackupManager.exportToJson(
                        playlists = appState.playlists,
                        songsById = derivedState.songsById,
                        favoriteSongIds = appState.favoriteSongIds,
                        listeningEvents = composition.listeningStatsStore.events.value,
                    )
                },
                onImportLibraryJson = { rawJson ->
                    val parsed = elovaire.music.droidbeauty.app.data.settings.LibraryBackupManager.parseImport(rawJson)
                        ?: return@RootRouteGraph 0
                    val allSongs = derivedState.songsById.values
                    var importedCount = 0
                    val favMatched = elovaire.music.droidbeauty.app.data.settings.LibraryBackupManager
                        .matchTracksToSongs(parsed.favoriteTracks, allSongs)
                    val favIdsToAdd = favMatched.map { it.id }.filter { it !in appState.favoriteSongIds }
                    if (favIdsToAdd.isNotEmpty()) {
                        composition.favoritesStore.setFavoriteSongs(favIdsToAdd, favorite = true).await()
                        importedCount += favIdsToAdd.size
                    }
                    for (pl in parsed.playlists) {
                        val matched = elovaire.music.droidbeauty.app.data.settings.LibraryBackupManager
                            .matchTracksToSongs(pl.tracks, allSongs)
                        if (matched.isNotEmpty()) {
                            val result = composition.playlistStore.createPlaylist(pl.name).await()
                            if (result is elovaire.music.droidbeauty.app.data.settings.PlaylistMutationResult.Success) {
                                result.playlistId?.let { newId ->
                                    composition.playlistStore.addSongsToPlaylist(newId, matched.map { it.id }).await()
                                    importedCount += matched.size
                                }
                            }
                        }
                    }
                    importedCount
                },
                onImportPlaylistLink = { rawUrl, customName ->
                    val parsedLink = elovaire.music.droidbeauty.app.data.settings.PlaylistLinkImporter.resolveLink(rawUrl)
                        ?: return@RootRouteGraph 0
                    when (parsedLink) {
                        is elovaire.music.droidbeauty.app.data.settings.ParsedPlaylistLink.YouTube -> {
                            val songs = runCatching {
                                composition.youTubeCatalog.getPlaylistSongs(parsedLink.playlistId)
                            }.getOrDefault(emptyList())
                            if (songs.isEmpty()) return@RootRouteGraph 0
                            val targetName = customName?.trim()?.takeIf { it.isNotBlank() } ?: "YouTube Playlist"
                            val result = composition.playlistStore.createPlaylist(targetName).await()
                            if (result is elovaire.music.droidbeauty.app.data.settings.PlaylistMutationResult.Success) {
                                result.playlistId?.let { newId ->
                                    composition.importedPlaylistStore.savePlaylistData(
                                        playlistId = newId,
                                        coverUri = songs.firstOrNull()?.artUri?.toString(),
                                        songs = songs,
                                    )
                                    composition.playlistStore.addSongsToPlaylist(newId, songs.map { it.id }).await()
                                    songs.size
                                } ?: 0
                            } else {
                                0
                            }
                        }
                        is elovaire.music.droidbeauty.app.data.settings.ParsedPlaylistLink.Spotify -> {
                            val embed = elovaire.music.droidbeauty.app.data.settings.PlaylistLinkImporter
                                .fetchSpotifyEmbedPlaylist(parsedLink.playlistId)
                            val targetName = customName?.trim()?.takeIf { it.isNotBlank() }
                                ?: embed?.name
                                ?: "Spotify Playlist"
                            val tracks = if (spotifyClient.isLoggedIn()) {
                                spotifyClient.fetchPlaylistTracks(
                                    playlistId = parsedLink.playlistId,
                                    playlistName = targetName,
                                ).ifEmpty { embed?.tracks.orEmpty() }
                            } else {
                                embed?.tracks.orEmpty()
                            }
                            if (tracks.isEmpty()) {
                                spotifyClient.updateImportProgress(null)
                                return@RootRouteGraph 0
                            }
                            try {
                                val localByKey = derivedState.songsById.values.associateBy { song ->
                                    elovaire.music.droidbeauty.app.data.compasso.TrackNormalizer
                                        .normalizeKey(song.title, song.artist)
                                }
                                val resolved = ArrayList<elovaire.music.droidbeauty.app.domain.model.Song>(tracks.size)
                                val seenIds = HashSet<Long>()
                                var createdPlaylistId: Long? = null
                                var lastFlushedCount = 0
                                var processed = 0

                                suspend fun flushToPlaylist(force: Boolean) {
                                    if (resolved.isEmpty()) return
                                    if (!force && resolved.size - lastFlushedCount < 48) return
                                    val playlistId = createdPlaylistId ?: run {
                                        val res = composition.playlistStore.createPlaylist(targetName).await()
                                        (res as? elovaire.music.droidbeauty.app.data.settings.PlaylistMutationResult.Success)
                                            ?.playlistId
                                            ?.also { createdPlaylistId = it }
                                    } ?: return
                                    val newSongs = resolved.subList(lastFlushedCount, resolved.size).toList()
                                    composition.importedPlaylistStore.savePlaylistData(
                                        playlistId = playlistId,
                                        coverUri = embed?.coverArtUrl ?: resolved.firstOrNull()?.artUri?.toString(),
                                        songs = resolved.toList(),
                                    )
                                    if (newSongs.isNotEmpty()) {
                                        composition.playlistStore.addSongsToPlaylist(
                                            playlistId,
                                            newSongs.map { it.id },
                                        ).await()
                                    }
                                    lastFlushedCount = resolved.size
                                }

                                kotlinx.coroutines.coroutineScope {
                                    for (chunk in tracks.chunked(6)) {
                                        val batch = chunk.map { ref ->
                                            async {
                                                elovaire.music.droidbeauty.app.data.settings.PlaylistLinkImporter
                                                    .matchLocalOrFallback(ref, localByKey)
                                                    ?: runCatching {
                                                        composition.youTubeCatalog
                                                            .searchSongs("${ref.title} ${ref.artist}")
                                                            .firstOrNull()
                                                    }.getOrNull()
                                            }
                                        }
                                        for (deferred in batch) {
                                            val match = deferred.await()
                                            processed += 1
                                            if (match != null && seenIds.add(match.id)) {
                                                resolved.add(match)
                                            }
                                        }
                                        spotifyClient.updateImportProgress(
                                            elovaire.music.droidbeauty.app.data.spotify.SpotifyImportProgress(
                                                playlistId = parsedLink.playlistId,
                                                playlistName = targetName,
                                                stage = elovaire.music.droidbeauty.app.data.spotify.SpotifyImportStage.MatchingTracks,
                                                current = processed,
                                                total = tracks.size,
                                                matched = resolved.size,
                                            ),
                                        )
                                        flushToPlaylist(force = false)
                                    }
                                }
                                flushToPlaylist(force = true)
                                resolved.size
                            } finally {
                                spotifyClient.updateImportProgress(null)
                            }
                        }
                    }
                },
                onImportSpotifyPlaylist = { playlistName, coverUrl, tracks ->
                    if (tracks.isEmpty()) {
                        spotifyClient.updateImportProgress(null)
                        return@RootRouteGraph null
                    }
                    try {
                        val localByKey = derivedState.songsById.values.associateBy { song ->
                            elovaire.music.droidbeauty.app.data.compasso.TrackNormalizer
                                .normalizeKey(song.title, song.artist)
                        }
                        val resolved = ArrayList<elovaire.music.droidbeauty.app.domain.model.Song>(tracks.size)
                        val seenIds = HashSet<Long>()
                        var createdPlaylistId: Long? = null
                        var lastFlushedCount = 0
                        var processed = 0
                        val activePlaylistId = spotifyClient.state.value.importProgress?.playlistId.orEmpty()

                        suspend fun flushToPlaylist(force: Boolean) {
                            if (resolved.isEmpty()) return
                            if (!force && resolved.size - lastFlushedCount < 48) return
                            val playlistId = createdPlaylistId ?: run {
                                val res = composition.playlistStore.createPlaylist(playlistName).await()
                                (res as? elovaire.music.droidbeauty.app.data.settings.PlaylistMutationResult.Success)
                                    ?.playlistId
                                    ?.also { createdPlaylistId = it }
                            } ?: return
                            val newSongs = resolved.subList(lastFlushedCount, resolved.size).toList()
                            composition.importedPlaylistStore.savePlaylistData(
                                playlistId = playlistId,
                                coverUri = coverUrl ?: resolved.firstOrNull()?.artUri?.toString(),
                                songs = resolved.toList(),
                            )
                            if (newSongs.isNotEmpty()) {
                                composition.playlistStore.addSongsToPlaylist(
                                    playlistId,
                                    newSongs.map { it.id },
                                ).await()
                            }
                            lastFlushedCount = resolved.size
                        }

                        kotlinx.coroutines.coroutineScope {
                            for (chunk in tracks.chunked(6)) {
                                val batch = chunk.map { ref ->
                                    async {
                                        elovaire.music.droidbeauty.app.data.settings.PlaylistLinkImporter
                                            .matchLocalOrFallback(ref, localByKey)
                                            ?: runCatching {
                                                composition.youTubeCatalog
                                                    .searchSongs("${ref.title} ${ref.artist}")
                                                    .firstOrNull()
                                            }.getOrNull()
                                    }
                                }
                                for (deferred in batch) {
                                    val match = deferred.await()
                                    processed += 1
                                    if (match != null && seenIds.add(match.id)) {
                                        resolved.add(match)
                                    }
                                }
                                spotifyClient.updateImportProgress(
                                    elovaire.music.droidbeauty.app.data.spotify.SpotifyImportProgress(
                                        playlistId = activePlaylistId,
                                        playlistName = playlistName,
                                        stage = elovaire.music.droidbeauty.app.data.spotify.SpotifyImportStage.MatchingTracks,
                                        current = processed,
                                        total = tracks.size,
                                        matched = resolved.size,
                                    ),
                                )
                                flushToPlaylist(force = false)
                            }
                        }
                        spotifyClient.updateImportProgress(
                            elovaire.music.droidbeauty.app.data.spotify.SpotifyImportProgress(
                                playlistId = activePlaylistId,
                                playlistName = playlistName,
                                stage = elovaire.music.droidbeauty.app.data.spotify.SpotifyImportStage.Saving,
                                current = tracks.size,
                                total = tracks.size,
                                matched = resolved.size,
                            ),
                        )
                        flushToPlaylist(force = true)
                        createdPlaylistId
                    } finally {
                        spotifyClient.updateImportProgress(null)
                    }
                },
                importedCoverUris = importedPlaylistsSnapshot.coverUrisByPlaylistId,
                onUpdatePlaylistCover = { playlistId, coverUri ->
                    composition.importedPlaylistStore.updatePlaylistCover(playlistId, coverUri)
                },
                viewModelFactory = composition.viewModelFactory,
                artistImageRepository = composition.artistImageRepository,
                audiobookChapterReader = composition.audiobookChapterReader,
                audiobookDescriptionReader = composition.audiobookDescriptionReader,
                modifier = modifier,
            )
        },
        chromeHost = { layout ->
            val ytAccountState by composition.youTubeCatalog.accountState.collectAsStateWithLifecycle()
            RootChromeSlot(
                layout = layout,
                sharedTopBarSpec = uiRuntime.sharedTopBarSpec,
                chromeVisibility = uiRuntime.chromeVisibility,
                playbackState = playbackState,
                nowPlayingBarStyle = appState.nowPlayingBarStyle,
                nowPlayingViewModel = composition.nowPlayingViewModel,
                activeBottomRoute = uiRuntime.routeObservation.activeBottomRoute,
                currentRoute = currentRoute,
                navigationState = navigationState,
                topLevelDestinations = DefaultTopLevelDestinations,
                motionTransitions = composition.motionTransitions,
                onOpenPlayer = playerLayerController::requestOpen,
                isYouTubeLoggedIn = ytAccountState.isLoggedIn,
                youTubeAvatarUrl = ytAccountState.accountAvatarUrl,
                onYouTubeAccountClick = {
                    navigationState.navigateTo(Routes.settingsAccounts())
                },
            )
        },
        overlayHost = {
            RootOverlaySlot(
                overlayState = uiRuntime.overlayState,
                topBarMenuActions = uiRuntime.topBarMenuActions,
                playlistActions = actionRuntime.playlistActions,
                permissionController = composition.permissionController,
                updateController = composition.updateController,
                artistInfoReader = composition.artistImageRepository,
                motionTransitions = composition.motionTransitions,
            )
        },
        playerLayerHost = {
            RootPlayerLayerSlot(
                playback = composition.playback,
                audiobookChapterReader = composition.audiobookChapterReader,
                chromeVisibility = uiRuntime.chromeVisibility,
                playerLayerState = playerLayerController.state,
                playerLayerController = playerLayerController,
                nowPlayingViewModel = composition.nowPlayingViewModel,
                songsById = derivedState.songsById,
                playbackState = playbackState,
                audiobookSettings = appState.audiobookSettings,
                appState = appState,
                playlistActions = actionRuntime.playlistActions,
                openCurrentPlayingAlbum = uiRuntime.openCurrentPlayingAlbum,
                openCurrentPlayingArtist = actionRuntime.routeActions::openArtist,
                youTubeCatalog = composition.youTubeCatalog,
                youTubeDownloadManager = composition.youTubeDownloadManager,
                navigationState = navigationState,
            )
        },
    )
    }
}
