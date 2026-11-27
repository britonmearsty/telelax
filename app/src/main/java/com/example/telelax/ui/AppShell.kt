package com.example.telelax.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.telelax.data.TrackingState
import com.example.telelax.data.isEpisodeAired
import com.example.telelax.data.isSeasonAired
import com.example.telelax.data.libraryKey
import com.example.telelax.model.EpisodeInfo
import com.example.telelax.model.MediaItem
import com.example.telelax.ui.components.SearchScreen
import com.example.telelax.ui.components.ShowProgressSheet
import com.example.telelax.ui.components.WatchChoice
import com.example.telelax.ui.components.WatchedOptionsSheet
import com.example.telelax.ui.screens.DetailsScreen
import com.example.telelax.ui.screens.DiscoverScreen
import com.example.telelax.ui.screens.EpisodeDetailsScreen
import com.example.telelax.ui.screens.HomeScreen
import com.example.telelax.ui.screens.PersonDetailsScreen
import com.example.telelax.ui.screens.PhotoGalleryScreen
import com.example.telelax.ui.screens.ProfileScreen
import com.example.telelax.ui.screens.WatchlistScreen
import com.example.telelax.ui.theme.AmoledDivider
import com.example.telelax.ui.theme.AmoledTextSecondary
import com.example.telelax.ui.theme.TraktRed

private data class TabItem(val label: String, val icon: ImageVector)

private data class BulkMark(
    val show: MediaItem,
    val episodes: List<EpisodeInfo>,
    val watched: Boolean,
)

@Composable
fun AppShell() {
    // Plain index state: no navigation animations or transitions between tabs.
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var showSearch by rememberSaveable { mutableStateOf(false) }
    var watchSheetMedia by remember { mutableStateOf<MediaItem?>(null) }
    var progressSheetShow by remember { mutableStateOf<MediaItem?>(null) }
    var pendingBulk by remember { mutableStateOf<BulkMark?>(null) }
    val tmdbViewModel: TmdbViewModel = viewModel()
    val searchState by tmdbViewModel.search.collectAsStateWithLifecycle()
    val detailsState by tmdbViewModel.details.collectAsStateWithLifecycle()
    val episodeState by tmdbViewModel.episodeDetails.collectAsStateWithLifecycle()
    val personState by tmdbViewModel.personDetails.collectAsStateWithLifecycle()
    val galleryState by tmdbViewModel.gallery.collectAsStateWithLifecycle()
    val libraryState by tmdbViewModel.library.collectAsStateWithLifecycle()
    val historyState by tmdbViewModel.history.collectAsStateWithLifecycle()
    val showEpisodesState by tmdbViewModel.showEpisodes.collectAsStateWithLifecycle()

    val detailsMedia = detailsState.media
    val detailsFlags = tmdbViewModel.flags(detailsMedia, libraryState)
    val personMedia = personState.media
    val personFlags = tmdbViewModel.flags(personMedia, libraryState)
    val episodeMedia = episodeState.episode?.let { episode ->
        tmdbViewModel.episodeMedia(episode, episodeState.show)
    }
    val episodeFlags = tmdbViewModel.flags(episodeMedia, libraryState)
    val detailsTracking = tmdbViewModel.tracking(detailsMedia, historyState)
    val episodeTracking = tmdbViewModel.tracking(episodeMedia, historyState)
    val watchedKeys = historyState.map { it.media.libraryKey() }.toSet()

    val dismissWatchSheet = {
        watchSheetMedia = null
        pendingBulk = null
    }

    val onTrackClick: (MediaItem) -> Unit = { media ->
        when {
            media.kind == "TV" -> {
                progressSheetShow = media
                tmdbViewModel.loadShowEpisodes(
                    media,
                    detailsState.details?.seasonSummaries?.map { it.number }.orEmpty(),
                )
            }
            tmdbViewModel.tracking(media, historyState).state != TrackingState.NONE -> {
                tmdbViewModel.unwatch(media)
            }
            else -> watchSheetMedia = media
        }
    }

    BackHandler(
        enabled = watchSheetMedia != null ||
            progressSheetShow != null ||
            galleryState.images.isNotEmpty() ||
            personState.media != null ||
            episodeState.episode != null ||
            detailsState.media != null ||
            showSearch,
    ) {
        when {
            watchSheetMedia != null -> dismissWatchSheet()
            progressSheetShow != null -> progressSheetShow = null
            galleryState.images.isNotEmpty() -> tmdbViewModel.closeGallery()
            personState.media != null -> tmdbViewModel.closePerson()
            episodeState.episode != null -> tmdbViewModel.closeEpisode()
            detailsState.media != null -> tmdbViewModel.closeDetails()
            showSearch -> {
                tmdbViewModel.onQueryChange("")
                showSearch = false
            }
        }
    }

    val tabs = listOf(
        TabItem("Home", Icons.Filled.Home),
        TabItem("Discover", Icons.Filled.Search),
        TabItem("Library", Icons.AutoMirrored.Filled.List),
        TabItem("Profile", Icons.Filled.Person),
    )

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                Box {
                    NavigationBar(
                        modifier = Modifier.height(96.dp),
                        containerColor = Color(0xFF050505),
                        tonalElevation = 0.dp,
                        windowInsets = NavigationBarDefaults.windowInsets,
                    ) {
                        tabs.forEachIndexed { index, tab ->
                            NavigationBarItem(
                                selected = selectedTab == index,
                                onClick = { selectedTab = index },
                                icon = {
                                    Icon(
                                        imageVector = tab.icon,
                                        contentDescription = tab.label,
                                        modifier = Modifier.size(36.dp),
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = TraktRed,
                                    selectedTextColor = AmoledTextSecondary,
                                    indicatorColor = Color.Transparent,
                                    unselectedIconColor = AmoledTextSecondary,
                                    unselectedTextColor = AmoledTextSecondary,
                                ),
                            )
                        }
                    }

                    // Hairline divider: half a device pixel at low opacity.
                    HorizontalDivider(
                        modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter),
                        thickness = 0.5.dp,
                        color = AmoledDivider.copy(alpha = 0.35f),
                    )
                }
            },
        ) { padding ->
            when (selectedTab) {
                0 -> HomeScreen(
                    history = historyState,
                    onItemClick = { tmdbViewModel.openSaved(it.media.toMediaItem()) },
                    modifier = Modifier.padding(padding),
                )
                1 -> DiscoverScreen(
                    viewModel = tmdbViewModel,
                    onSearchClick = { showSearch = true },
                    modifier = Modifier.padding(padding),
                )
                2 -> WatchlistScreen(
                    entries = libraryState,
                    onItemClick = { tmdbViewModel.openSaved(it.media.toMediaItem()) },
                    modifier = Modifier.padding(padding),
                )
                3 -> ProfileScreen(Modifier.padding(padding))
            }
        }

        if (showSearch) {
            SearchScreen(
                state = searchState,
                onQueryChange = tmdbViewModel::onQueryChange,
                onDismiss = {
                    tmdbViewModel.onQueryChange("")
                    showSearch = false
                },
                onItemClick = tmdbViewModel::openDetails,
            )
        }

        if (detailsState.media != null && detailsState.media?.kind != "Person") {
            DetailsScreen(
                state = detailsState,
                flags = detailsFlags,
                tracking = detailsTracking,
                onTrackToggle = { detailsMedia?.let(onTrackClick) },
                onWatchlistToggle = { detailsMedia?.let(tmdbViewModel::toggleWatchlist) },
                onFavoriteToggle = { detailsMedia?.let(tmdbViewModel::toggleFavorite) },
                onBack = tmdbViewModel::closeDetails,
                onRetry = tmdbViewModel::reloadDetails,
                onItemClick = tmdbViewModel::openDetails,
                onSeasonClick = tmdbViewModel::selectSeason,
                onEpisodeClick = tmdbViewModel::openEpisode,
                onPersonClick = tmdbViewModel::openPerson,
            )
        }

        if (episodeState.episode != null) {
            EpisodeDetailsScreen(
                state = episodeState,
                flags = episodeFlags,
                tracking = episodeTracking,
                onTrackToggle = { episodeMedia?.let(onTrackClick) },
                onWatchlistToggle = { episodeMedia?.let(tmdbViewModel::toggleWatchlist) },
                onFavoriteToggle = { episodeMedia?.let(tmdbViewModel::toggleFavorite) },
                onBack = tmdbViewModel::closeEpisode,
                onPersonClick = tmdbViewModel::openPerson,
            )
        }

        if (personState.media != null) {
            PersonDetailsScreen(
                state = personState,
                isFavorite = personFlags.favorite,
                onFavoriteToggle = { personMedia?.let(tmdbViewModel::toggleFavorite) },
                onBack = tmdbViewModel::closePerson,
                onRetry = tmdbViewModel::reloadPerson,
                onItemClick = tmdbViewModel::openDetails,
                onPhotoClick = { index ->
                    tmdbViewModel.openGallery(personState.details?.profileImages.orEmpty(), index)
                },
            )
        }

        if (galleryState.images.isNotEmpty()) {
            PhotoGalleryScreen(
                images = galleryState.images,
                initialIndex = galleryState.initialIndex,
                onDismiss = tmdbViewModel::closeGallery,
            )
        }

        progressSheetShow?.let { show ->
            val airedSeasonNumbers = detailsState.details?.seasonSummaries.orEmpty()
                .filter { isSeasonAired(it) }
                .map { it.number }
                .toSet()
            ShowProgressSheet(
                show = show,
                seasons = detailsState.details?.seasonSummaries.orEmpty(),
                episodesBySeason = showEpisodesState,
                watchedKeys = watchedKeys,
                onDismiss = { progressSheetShow = null },
                onToggleEpisode = { episode, watched ->
                    if (watched) {
                        tmdbViewModel.markEpisodesWatched(
                            show,
                            listOf(episode),
                            System.currentTimeMillis(),
                        )
                    } else {
                        tmdbViewModel.unwatchEpisodes(show, listOf(episode))
                    }
                },
                onMarkSeason = { season, watched ->
                    val episodes = showEpisodesState[season]
                        .orEmpty()
                        .filter { isEpisodeAired(it.airDate) }
                    if (!watched) {
                        tmdbViewModel.unwatchEpisodes(show, episodes)
                    } else if (episodes.isNotEmpty()) {
                        pendingBulk = BulkMark(show, episodes, true)
                        progressSheetShow = null
                        watchSheetMedia = show
                    }
                },
                onMarkThrough = { season ->
                    val episodes = showEpisodesState
                        .filterKeys { it <= season && it in airedSeasonNumbers }
                        .values
                        .flatten()
                        .filter { isEpisodeAired(it.airDate) }
                        .distinctBy { "${it.seasonNumber}:${it.number}" }
                    if (episodes.isNotEmpty()) {
                        pendingBulk = BulkMark(show, episodes, true)
                        progressSheetShow = null
                        watchSheetMedia = show
                    }
                },
                onMarkAll = { watched ->
                    val episodes = showEpisodesState.values
                        .flatten()
                        .filter { isEpisodeAired(it.airDate) }
                        .distinctBy { "${it.seasonNumber}:${it.number}" }
                    if (!watched) {
                        tmdbViewModel.unwatchEpisodes(show, episodes)
                    } else if (episodes.isNotEmpty()) {
                        pendingBulk = BulkMark(show, episodes, true)
                        progressSheetShow = null
                        watchSheetMedia = show
                    }
                },
            )
        }

        watchSheetMedia?.let { media ->
            WatchedOptionsSheet(
                media = media,
                onDismiss = dismissWatchSheet,
                onChoice = { choice ->
                    val timestamp = when (choice) {
                        WatchChoice.Now -> System.currentTimeMillis()
                        is WatchChoice.At -> choice.timestamp
                    }
                    val bulk = pendingBulk
                    if (bulk != null) {
                        if (bulk.watched) {
                            tmdbViewModel.markEpisodesWatched(bulk.show, bulk.episodes, timestamp)
                        } else {
                            tmdbViewModel.unwatchEpisodes(bulk.show, bulk.episodes)
                        }
                    } else {
                        tmdbViewModel.markWatched(media, timestamp)
                    }
                    dismissWatchSheet()
                },
            )
        }
    }
}
