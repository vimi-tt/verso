package elovaire.music.droidbeauty.app.ui.screens

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import elovaire.music.droidbeauty.app.core.LibraryActionDependencies
import elovaire.music.droidbeauty.app.core.SettingsActionDependencies
import elovaire.music.droidbeauty.app.data.playback.NowPlayingPlayback
import elovaire.music.droidbeauty.app.data.settings.FavoritesStore
import elovaire.music.droidbeauty.app.data.settings.PlaylistStore
import elovaire.music.droidbeauty.app.data.update.UpdateController
import elovaire.music.droidbeauty.app.data.youtube.YouTubeCatalogRepository
import elovaire.music.droidbeauty.app.data.youtube.YouTubeDownloadManager

internal data class RootActionRuntime(
    val songMenuActions: SongMenuActions,
    val playlistActions: RootPlaylistActions,
    val routeState: RootRouteState,
    val routeActions: RootRouteActions,
)

@Composable
internal fun rememberRootActionRuntime(
    context: Context,
    playback: NowPlayingPlayback,
    playlistStore: PlaylistStore,
    favoritesStore: FavoritesStore,
    libraryDependencies: LibraryActionDependencies,
    settingsDependencies: SettingsActionDependencies,
    updateController: UpdateController,
    navController: NavHostController,
    appState: RootAppState,
    derivedState: RootLibraryDerivedState,
    albumCollectionLayoutMode: AlbumLayoutMode,
    resetHomeScrollOnColdStart: Boolean,
    permissionController: RootPermissionController,
    deleteController: RootDeleteController,
    uiRuntime: RootUiRuntime,
    youTubeCatalog: YouTubeCatalogRepository? = null,
    youTubeDownloadManager: YouTubeDownloadManager? = null,
    compassoEngine: elovaire.music.droidbeauty.app.data.compasso.CompassoEngine? = null,
    importedPlaylistStore: elovaire.music.droidbeauty.app.data.settings.ImportedPlaylistStore? = null,
): RootActionRuntime {
    val downloadsState = youTubeDownloadManager?.state?.collectAsStateWithLifecycle()?.value
    val songMenuActions = rememberRootSongMenuActions(
        playlists = appState.playlists,
        songsById = derivedState.songsById,
        albumsById = derivedState.albumsById,
        playbackManager = playback,
        playlistStore = playlistStore,
        onDeleteSongsFromDevice = deleteController::deleteSongsFromDevice,
        openAlbum = uiRuntime.openAlbum,
        navigateToAlbumId = { albumId -> uiRuntime.navigationState.navigateTo(Routes.album(albumId)) },
        navigateToArtist = { artistName -> uiRuntime.navigationState.navigateTo(Routes.artist(artistName)) },
        shareSong = { song ->
            val videoId = elovaire.music.droidbeauty.app.data.youtube.YouTubeUri.videoId(song.uri)
            val shareText = if (videoId != null) {
                "https://music.youtube.com/watch?v=$videoId"
            } else {
                listOf(song.title, song.artist).filter(String::isNotBlank).joinToString(" — ")
            }
            val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(android.content.Intent.EXTRA_SUBJECT, song.title)
                putExtra(android.content.Intent.EXTRA_TEXT, shareText)
            }
            context.startActivity(android.content.Intent.createChooser(intent, song.title))
        },
        youTubeCatalog = youTubeCatalog,
        youTubeDownloadManager = youTubeDownloadManager,
        compassoEngine = compassoEngine,
        importedPlaylistStore = importedPlaylistStore,
        downloadedVideoIds = downloadsState?.downloadedVideoIds.orEmpty(),
        activeDownloadVideoIds = downloadsState?.activeVideoIds.orEmpty(),
    )
    val playbackActions = rememberRootPlaybackActions(
        playbackManager = playback,
        songsForAlbumId = derivedState.songsForAlbumId,
        albumsById = derivedState.albumsById,
        openNowPlaying = uiRuntime.playerLayerController::requestOpen,
    )
    val playlistActions = rememberRootPlaylistActions(
        playlistStore = playlistStore,
        favoritesStore = favoritesStore,
        youTubeCatalog = youTubeCatalog,
        songResolver = { songId ->
            derivedState.songsById[songId]
                ?: appState.playback.currentSong?.takeIf { it.id == songId }
                ?: appState.playback.queue.firstOrNull { it.id == songId }
        },
        isFavoriteResolver = { songId -> songId in appState.favoriteSongIds },
    )
    val routeState = rootRouteStateOf(
        appState = appState,
        derivedState = derivedState,
        albumCollectionLayoutMode = albumCollectionLayoutMode,
        resetHomeScrollOnColdStart = resetHomeScrollOnColdStart,
        playFirstLaunchHomeReveal = permissionController.state.playFirstLaunchHomeReveal,
    )
    val routeActions = rememberRootRouteActions(
        context = context,
        libraryDependencies = libraryDependencies,
        settingsDependencies = settingsDependencies,
        playlistStore = playlistStore,
        navController = navController,
        navigationState = uiRuntime.navigationState,
        playbackActions = playbackActions,
        playlistActions = playlistActions,
        deleteController = deleteController,
        updateController = updateController,
        onRequestCreatePlaylist = uiRuntime.overlayState::requestCreatePlaylist,
        onInitialRevealFinished = permissionController::onInitialRevealFinished,
        onSearchActiveChanged = uiRuntime.onSearchActiveChanged,
        openAlbum = uiRuntime.openAlbum,
    )
    return RootActionRuntime(
        songMenuActions = songMenuActions,
        playlistActions = playlistActions,
        routeState = routeState,
        routeActions = routeActions,
    )
}
