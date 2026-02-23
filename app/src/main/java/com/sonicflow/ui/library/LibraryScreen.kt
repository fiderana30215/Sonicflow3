package com.sonicflow.ui.library

import android.content.Intent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sonicflow.domain.model.Playlist
import com.sonicflow.domain.model.Track
import com.sonicflow.ui.library.components.*
import com.sonicflow.ui.player.PlayerViewModel
import androidx.compose.foundation.background

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(
    onNavigateToPlayer: (Long) -> Unit,
    onNavigateToPlaylist: (Long) -> Unit,
    onNavigateToAlbum: (Long) -> Unit,
    onNavigateToSmartList: (Long) -> Unit,
    modifier: Modifier = Modifier,
    libraryViewModel: LibraryViewModel = hiltViewModel(),
    playerViewModel: PlayerViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val searchQuery by libraryViewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedTab by libraryViewModel.selectedTab.collectAsStateWithLifecycle()
    val tracks by libraryViewModel.tracks.collectAsStateWithLifecycle()
    val playlists by libraryViewModel.playlists.collectAsStateWithLifecycle()
    val albums by libraryViewModel.albums.collectAsStateWithLifecycle()
    val smartLists by libraryViewModel.smartLists.collectAsStateWithLifecycle()
    val isLoading by libraryViewModel.isLoading.collectAsStateWithLifecycle()
    val errorMessage by libraryViewModel.errorMessage.collectAsStateWithLifecycle()
    val successMessage by libraryViewModel.successMessage.collectAsStateWithLifecycle()

    // État du player
    val currentTrack by playerViewModel.currentTrack.collectAsState()
    val isPlaying by playerViewModel.isPlaying.collectAsState()

    // États pour les dialogues
    var showCreatePlaylistDialog by remember { mutableStateOf(false) }
    var selectedTrackForPlaylist by remember { mutableStateOf<Track?>(null) }
    var showAddToPlaylistDialog by remember { mutableStateOf(false) }
    var selectedTrackForAddToPlaylist by remember { mutableStateOf<Track?>(null) }
    var showSelectTracksDialog by remember { mutableStateOf(false) }
    var selectedPlaylistForAddTracks by remember { mutableStateOf<Playlist?>(null) }
    var showTrackDetails by remember { mutableStateOf(false) }
    var selectedTrackForDetails by remember { mutableStateOf<Track?>(null) }

    // Gestion des messages
    LaunchedEffect(errorMessage) {
        errorMessage?.let {
            println("Error: $it")
            libraryViewModel.clearError()
        }
    }

    LaunchedEffect(successMessage) {
        successMessage?.let {
            println("Success: $it")
            libraryViewModel.clearSuccessMessage()
        }
    }

    // Configuration des onglets avec icônes
    val tabs = listOf(
        LibraryTabConfig.TRACKS,
        LibraryTabConfig.ALBUMS,
        LibraryTabConfig.PLAYLISTS,
        LibraryTabConfig.SMART_LISTS
    )

    Scaffold(
        topBar = {
            Column {
                // Barre de recherche en haut
                SearchBar(
                    value = searchQuery,
                    onValueChange = { libraryViewModel.searchTracks(it) }
                )

                // Mini-player (apparaît seulement si un track est en cours)
                if (currentTrack != null) {
                    MiniPlayerBar(
                        track = currentTrack!!,
                        isPlaying = isPlaying,
                        onPlayPause = { playerViewModel.togglePlayPause() },
                        onNext = { playerViewModel.skipToNext() },
                        onPrevious = { playerViewModel.skipToPrevious() },
                        onClick = { onNavigateToPlayer(currentTrack!!.id) }
                    )
                }
            }
        },
        floatingActionButton = {
            when (selectedTab) {
                LibraryTab.TRACKS -> {
                    FloatingActionButton(
                        onClick = { libraryViewModel.scanLibrary() },
                        containerColor = MaterialTheme.colorScheme.primary
                    ) {
                        Icon(
                            imageVector = Icons.Default.FolderOpen,
                            contentDescription = "Scan library",
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
                LibraryTab.PLAYLISTS -> {
                    FloatingActionButton(
                        onClick = {
                            selectedTrackForPlaylist = null
                            showCreatePlaylistDialog = true
                        },
                        containerColor = MaterialTheme.colorScheme.primary
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlaylistAdd,
                            contentDescription = "Create playlist",
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
                else -> {}
            }
        }
    ) { paddingValues ->
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Contenu principal
            when (selectedTab) {
                LibraryTab.TRACKS -> {
                    if (tracks.isEmpty() && !isLoading) {
                        EmptyLibraryState(isSearching = searchQuery.isNotEmpty())
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                top = if (currentTrack != null) 0.dp else 8.dp,
                                bottom = 80.dp
                            )
                        ) {
                            items(
                                items = tracks,
                                key = { it.id }
                            ) { track ->
                                TrackItem(
                                    track = track,
                                    onClick = { onNavigateToPlayer(track.id) },
                                    onAddToPlaylist = {
                                        selectedTrackForAddToPlaylist = track
                                        showAddToPlaylistDialog = true
                                    },
                                    onShare = {
                                        shareTrack(context, track)
                                    },
                                    onDetails = {
                                        selectedTrackForDetails = track
                                        showTrackDetails = true
                                    }
                                )
                            }
                        }
                    }
                }

                LibraryTab.ALBUMS -> {
                    if (albums.isEmpty() && !isLoading) {
                        EmptyAlbumsState()
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                top = if (currentTrack != null) 0.dp else 8.dp,
                                bottom = 80.dp
                            )
                        ) {
                            items(
                                items = albums,
                                key = { it.id }
                            ) { album ->
                                AlbumItem(
                                    album = album,
                                    onClick = { onNavigateToAlbum(album.id) }
                                )
                            }
                        }
                    }
                }

                LibraryTab.PLAYLISTS -> {
                    if (playlists.isEmpty() && !isLoading) {
                        EmptyPlaylistsState(
                            onCreatePlaylist = {
                                selectedTrackForPlaylist = null
                                showCreatePlaylistDialog = true
                            }
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                top = if (currentTrack != null) 0.dp else 8.dp,
                                bottom = 80.dp
                            )
                        ) {
                            items(
                                items = playlists,
                                key = { it.id }
                            ) { playlist ->
                                PlaylistItem(
                                    playlist = playlist,
                                    onClick = { onNavigateToPlaylist(playlist.id) },
                                    onDelete = { libraryViewModel.deletePlaylist(playlist.id) },
                                    onAddTrack = {
                                        selectedPlaylistForAddTracks = playlist
                                        showSelectTracksDialog = true
                                    }
                                )
                            }
                        }
                    }
                }

                LibraryTab.SMART_LISTS -> {
                    if (smartLists.isEmpty() && !isLoading) {
                        EmptySmartListsState()
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                top = if (currentTrack != null) 0.dp else 8.dp,
                                bottom = 80.dp
                            )
                        ) {
                            items(
                                items = smartLists,
                                key = { it.id }
                            ) { smartList ->
                                SmartListItem(
                                    smartList = smartList,
                                    onClick = { onNavigateToSmartList(smartList.id) }
                                )
                            }
                        }
                    }
                }
            }

            // Indicateur de chargement
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(48.dp),
                    color = MaterialTheme.colorScheme.primary
                )
            }

            // Barre d'onglets en bas
            BottomNavigationBar(
                selectedTab = selectedTab,
                tabs = tabs,
                onTabSelected = { tab ->
                    libraryViewModel.selectTab(tab.libraryTab)
                },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
            )
        }
    }

    // Dialogues
    if (showCreatePlaylistDialog) {
        CreatePlaylistDialog(
            onDismiss = {
                showCreatePlaylistDialog = false
                selectedTrackForPlaylist = null
            },
            onCreatePlaylist = { name, description ->
                libraryViewModel.createPlaylist(
                    name = name,
                    description = description,
                    track = selectedTrackForPlaylist
                )
                showCreatePlaylistDialog = false
                selectedTrackForPlaylist = null
            },
            trackToAdd = selectedTrackForPlaylist
        )
    }

    if (showAddToPlaylistDialog && selectedTrackForAddToPlaylist != null) {
        AddTrackToPlaylistDialog(
            playlists = playlists,
            track = selectedTrackForAddToPlaylist!!,
            onDismiss = {
                showAddToPlaylistDialog = false
                selectedTrackForAddToPlaylist = null
            },
            onAddToPlaylist = { playlist, track ->
                libraryViewModel.addTrackToPlaylist(playlist.id, track)
                showAddToPlaylistDialog = false
                selectedTrackForAddToPlaylist = null
            }
        )
    }

    if (showSelectTracksDialog && selectedPlaylistForAddTracks != null) {
        SelectTracksDialog(
            tracks = tracks,
            playlistName = selectedPlaylistForAddTracks!!.name,
            onDismiss = {
                showSelectTracksDialog = false
                selectedPlaylistForAddTracks = null
            },
            onAddTracks = { selectedTracks ->
                libraryViewModel.addTracksToPlaylist(selectedPlaylistForAddTracks!!.id, selectedTracks)
                showSelectTracksDialog = false
                selectedPlaylistForAddTracks = null
            }
        )
    }

    if (showTrackDetails && selectedTrackForDetails != null) {
        TrackDetailsDialog(
            track = selectedTrackForDetails!!,
            onDismiss = {
                showTrackDetails = false
                selectedTrackForDetails = null
            }
        )
    }
}

// Configuration des onglets avec icônes
enum class LibraryTabConfig(
    val libraryTab: LibraryTab,
    val icon: ImageVector,
    val selectedIcon: ImageVector,
    val title: String
) {
    TRACKS(
        libraryTab = LibraryTab.TRACKS,
        icon = Icons.Default.Audiotrack,
        selectedIcon = Icons.Default.Audiotrack,
        title = "Tracks"
    ),
    ALBUMS(
        libraryTab = LibraryTab.ALBUMS,
        icon = Icons.Default.Album,
        selectedIcon = Icons.Default.Album,
        title = "Albums"
    ),
    PLAYLISTS(
        libraryTab = LibraryTab.PLAYLISTS,
        icon = Icons.Default.PlaylistPlay,
        selectedIcon = Icons.Default.PlaylistPlay,
        title = "Playlists"
    ),
    SMART_LISTS(
        libraryTab = LibraryTab.SMART_LISTS,
        icon = Icons.Default.AutoAwesome,
        selectedIcon = Icons.Default.AutoAwesome,
        title = "Smart"
    )
}

@Composable
fun BottomNavigationBar(
    selectedTab: LibraryTab,
    tabs: List<LibraryTabConfig>,
    onTabSelected: (LibraryTabConfig) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 8.dp,
        shadowElevation = 16.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp, horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            tabs.forEach { tab ->
                val isSelected = selectedTab == tab.libraryTab

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onTabSelected(tab) }
                        .padding(vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = if (isSelected) tab.selectedIcon else tab.icon,
                        contentDescription = tab.title,
                        modifier = Modifier
                            .size(if (isSelected) 36.dp else 28.dp),
                        tint = if (isSelected)
                            MaterialTheme.colorScheme.primary
                        else
                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = tab.title,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isSelected)
                            MaterialTheme.colorScheme.primary
                        else
                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        fontSize = if (isSelected) 12.sp else 11.sp
                    )

                    if (isSelected) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Box(
                            modifier = Modifier
                                .size(4.dp)
                                .background(
                                    color = MaterialTheme.colorScheme.primary,
                                    shape = CircleShape
                                )
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyLibraryState(isSearching: Boolean) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.FolderOpen,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = if (isSearching) "No tracks found" else "No tracks in library",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Tap the button to scan your library",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
        )
    }
}

@Composable
fun EmptyAlbumsState() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.Album,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "No albums found",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
        )
    }
}

@Composable
fun EmptyPlaylistsState(
    onCreatePlaylist: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.PlaylistAdd,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "No playlists yet",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Create your first playlist",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = onCreatePlaylist,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary
            )
        ) {
            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Create Playlist")
        }
    }
}

@Composable
fun EmptySmartListsState() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.AutoAwesome,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "No smart lists available",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
        )
    }
}

@Composable
fun ComingSoonView(featureName: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.Construction,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = featureName,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Coming soon!",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
        )
    }
}

private fun shareTrack(context: android.content.Context, track: Track) {
    val shareIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TITLE, track.title)
        putExtra(Intent.EXTRA_SUBJECT, "${track.title} - ${track.artist}")
        putExtra(Intent.EXTRA_TEXT, "Check out this song: ${track.title} by ${track.artist}")
    }
    context.startActivity(Intent.createChooser(shareIntent, "Share Track"))
}