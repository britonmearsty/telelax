package com.example.telelax.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.telelax.data.CatalogKey
import com.example.telelax.data.HistoryEntry
import com.example.telelax.data.HistoryRepository
import com.example.telelax.data.LibraryEntry
import com.example.telelax.data.LibraryFlag
import com.example.telelax.data.LibraryFlags
import com.example.telelax.data.LibraryRepository
import com.example.telelax.data.TmdbContentCache
import com.example.telelax.data.TmdbRepository
import com.example.telelax.data.TrackingProgress
import com.example.telelax.data.TrackingResolver
import com.example.telelax.data.episodeKey
import com.example.telelax.data.libraryKey
import com.example.telelax.data.todayDateString
import com.example.telelax.data.tmdb.TmdbClient
import com.example.telelax.data.tmdb.TmdbDetail
import com.example.telelax.data.tmdb.toPersonMediaItem
import com.example.telelax.data.tmdb.TmdbEpisode
import com.example.telelax.data.tmdb.TmdbMedia
import com.example.telelax.data.tmdb.toMediaDetails
import com.example.telelax.data.tmdb.toMediaItem
import com.example.telelax.model.CreditPerson
import com.example.telelax.model.EpisodeInfo
import com.example.telelax.model.MediaDetails
import com.example.telelax.model.SeasonInfo
import com.example.telelax.model.MediaItem
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File
import java.io.IOException

data class CatalogState(
    val key: CatalogKey,
    val title: String,
    val items: List<MediaItem> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val fromCache: Boolean = false,
    val isStale: Boolean = false,
)

data class TmdbUiState(
    val query: String = "",
    val items: List<MediaItem> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val fromCache: Boolean = false,
    val isStale: Boolean = false,
)

data class DetailsUiState(
    val media: MediaItem? = null,
    val details: MediaDetails? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val selectedSeason: Int? = null,
    val episodes: List<EpisodeInfo> = emptyList(),
    val episodesLoading: Boolean = false,
    val fromCache: Boolean = false,
    val isStale: Boolean = false,
)

data class EpisodeUiState(
    val episode: EpisodeInfo? = null,
    val show: MediaItem? = null,
    val season: SeasonInfo? = null,
)

data class PersonUiState(
    val media: MediaItem? = null,
    val details: MediaDetails? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val fromCache: Boolean = false,
    val isStale: Boolean = false,
)

data class GalleryUiState(
    val images: List<String> = emptyList(),
    val initialIndex: Int = 0,
)

class TmdbViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = TmdbRepository(
        api = TmdbClient.api,
        cache = TmdbContentCache(File(application.cacheDir, "tmdb-content")),
    )
    private val libraryRepository = LibraryRepository(File(application.filesDir, "library.json"))
    private val historyRepository = HistoryRepository(File(application.filesDir, "play-history.json"))

    val library: StateFlow<List<LibraryEntry>> = libraryRepository.entries
    val history: StateFlow<List<HistoryEntry>> = historyRepository.entries

    private var searchJob: Job? = null
    private var detailsJob: Job? = null
    private var episodesJob: Job? = null
    private var personJob: Job? = null
    private val catalogJobs = mutableMapOf<CatalogKey, Job>()

    private val catalogDefinitions = listOf(
        CatalogState(CatalogKey.TRENDING, "Trending this week", isLoading = true),
        CatalogState(CatalogKey.POPULAR_MOVIES, "Popular movies", isLoading = true),
        CatalogState(CatalogKey.TOP_RATED_SHOWS, "Top rated shows", isLoading = true),
        CatalogState(CatalogKey.NEW_RELEASES, "New releases", isLoading = true),
    )

    private val _catalogs = MutableStateFlow(catalogDefinitions)
    val catalogs: StateFlow<List<CatalogState>> = _catalogs.asStateFlow()

    private val _search = MutableStateFlow(TmdbUiState())
    val search: StateFlow<TmdbUiState> = _search.asStateFlow()

    private val _details = MutableStateFlow(DetailsUiState())
    val details: StateFlow<DetailsUiState> = _details.asStateFlow()

    private val _episodeDetails = MutableStateFlow(EpisodeUiState())
    val episodeDetails: StateFlow<EpisodeUiState> = _episodeDetails.asStateFlow()

    private val _personDetails = MutableStateFlow(PersonUiState())
    val personDetails: StateFlow<PersonUiState> = _personDetails.asStateFlow()

    private val _gallery = MutableStateFlow(GalleryUiState())
    val gallery: StateFlow<GalleryUiState> = _gallery.asStateFlow()

    private val _showEpisodes = MutableStateFlow<Map<Int, List<EpisodeInfo>>>(emptyMap())
    val showEpisodes: StateFlow<Map<Int, List<EpisodeInfo>>> = _showEpisodes.asStateFlow()

    init {
        historyRepository.importLegacyLibrary(libraryRepository.consumeLegacyTracking())
        catalogDefinitions.forEach { loadCatalog(it.key) }
    }

    fun reloadCatalog(key: CatalogKey) = loadCatalog(key, forceRefresh = true)

    private fun loadCatalog(key: CatalogKey, forceRefresh: Boolean = false) {
        catalogJobs[key]?.cancel()
        catalogJobs[key] = viewModelScope.launch {
            val cached = if (forceRefresh) null else repository.cachedCatalog(key)
            if (cached != null) {
                updateCatalog(key) {
                    copy(
                        items = cached.value.results.map(TmdbMedia::toMediaItem),
                        isLoading = false,
                        error = null,
                        fromCache = true,
                        isStale = !cached.isFresh,
                    )
                }
                if (cached.isFresh) return@launch
            } else {
                updateCatalog(key) { copy(isLoading = true, error = null, fromCache = false) }
            }

            val result = safeCall { repository.catalog(key, forceRefresh) }
            updateCatalog(key) {
                if (result.isSuccess) {
                    val loaded = result.getOrThrow()
                    copy(
                        items = loaded.value.results.map(TmdbMedia::toMediaItem),
                        isLoading = false,
                        error = null,
                        fromCache = loaded.fromCache,
                        isStale = loaded.isStale || loaded.error != null,
                    )
                } else {
                    copy(
                        isLoading = false,
                        error = readableError(result.exceptionOrNull()),
                        fromCache = false,
                        isStale = false,
                    )
                }
            }
        }
    }

    private fun updateCatalog(
        key: CatalogKey,
        transform: CatalogState.() -> CatalogState,
    ) {
        _catalogs.value = _catalogs.value.map { catalog ->
            if (catalog.key == key) catalog.transform() else catalog
        }
    }

    fun onQueryChange(query: String) {
        searchJob?.cancel()
        _search.value = _search.value.copy(query = query)

        val trimmed = query.trim()
        if (trimmed.isEmpty()) {
            _search.value = TmdbUiState()
            return
        }

        searchJob = viewModelScope.launch {
            delay(300)
            val cached = repository.cachedSearch(trimmed)
            if (cached != null) {
                _search.value = TmdbUiState(
                    query = query,
                    items = cached.value.results.map(TmdbMedia::toMediaItem),
                    fromCache = true,
                    isStale = !cached.isFresh,
                )
                if (cached.isFresh) return@launch
            } else {
                _search.value = _search.value.copy(isLoading = true, error = null)
            }

            val result = safeCall { repository.search(trimmed) }
            _search.value = if (result.isSuccess) {
                val loaded = result.getOrThrow()
                TmdbUiState(
                    query = query,
                    items = loaded.value.results.map(TmdbMedia::toMediaItem),
                    fromCache = loaded.fromCache,
                    isStale = loaded.isStale || loaded.error != null,
                )
            } else {
                TmdbUiState(query = query, error = readableError(result.exceptionOrNull()))
            }
        }
    }

    fun openDetails(media: MediaItem, forceRefresh: Boolean = false) {
        if (media.kind == "Person") {
            openPersonMedia(media, forceRefresh)
            return
        }
        _showEpisodes.value = emptyMap()
        closeGallery()
        personJob?.cancel()
        _personDetails.value = PersonUiState()
        detailsJob?.cancel()
        episodesJob?.cancel()
        _episodeDetails.value = EpisodeUiState()
        _details.value = DetailsUiState(media = media, isLoading = true)
        detailsJob = viewModelScope.launch {
            val cached = if (forceRefresh) null else repository.cachedDetails(media)
            if (cached != null) {
                applyDetails(cached.value, media, fromCache = true, isStale = !cached.isFresh)
                if (cached.isFresh) return@launch
            }

            val result = safeCall { repository.details(media, forceRefresh) }
            if (result.isSuccess) {
                val loaded = result.getOrThrow()
                applyDetails(
                    detail = loaded.value,
                    base = media,
                    fromCache = loaded.fromCache,
                    isStale = loaded.isStale || loaded.error != null,
                )
            } else {
                _details.value = _details.value.copy(
                    isLoading = false,
                    error = readableError(result.exceptionOrNull()),
                )
            }
        }
    }

    private fun applyDetails(
        detail: TmdbDetail,
        base: MediaItem,
        fromCache: Boolean,
        isStale: Boolean,
    ) {
        val mediaDetails = detail.toMediaDetails()
        _details.value = DetailsUiState(
            media = detail.toMediaItem(base),
            details = mediaDetails,
            fromCache = fromCache,
            isStale = isStale,
        )
        mediaDetails.seasonSummaries
            .filter { it.airDate.isNullOrBlank() || it.airDate <= todayDateString() }
            .maxByOrNull { it.number }
            ?.let { selectSeason(it.number) }
    }

    fun openPerson(person: CreditPerson) {
        if (person.id <= 0) return
        openPersonMedia(person.toPersonMediaItem())
    }

    private fun openPersonMedia(media: MediaItem, forceRefresh: Boolean = false) {
        closeGallery()
        personJob?.cancel()
        _personDetails.value = PersonUiState(media = media, isLoading = true)
        personJob = viewModelScope.launch {
            val cached = if (forceRefresh) null else repository.cachedDetails(media)
            if (cached != null) {
                applyPersonDetails(cached.value, media, true, !cached.isFresh)
                if (cached.isFresh) return@launch
            }

            val result = safeCall { repository.details(media, forceRefresh) }
            if (result.isSuccess) {
                val loaded = result.getOrThrow()
                applyPersonDetails(
                    detail = loaded.value,
                    base = media,
                    fromCache = loaded.fromCache,
                    isStale = loaded.isStale || loaded.error != null,
                )
            } else {
                _personDetails.value = _personDetails.value.copy(
                    isLoading = false,
                    error = readableError(result.exceptionOrNull()),
                )
            }
        }
    }

    private fun applyPersonDetails(
        detail: TmdbDetail,
        base: MediaItem,
        fromCache: Boolean,
        isStale: Boolean,
    ) {
        _personDetails.value = PersonUiState(
            media = detail.toMediaItem(base),
            details = detail.toMediaDetails(),
            fromCache = fromCache,
            isStale = isStale,
        )
    }

    fun reloadPerson() {
        _personDetails.value.media?.let { openPersonMedia(it, forceRefresh = true) }
    }

    fun closePerson() {
        closeGallery()
        personJob?.cancel()
        _personDetails.value = PersonUiState()
    }

    fun openGallery(images: List<String>, index: Int) {
        if (images.isEmpty()) return
        _gallery.value = GalleryUiState(
            images = images,
            initialIndex = index.coerceIn(images.indices),
        )
    }

    fun closeGallery() {
        _gallery.value = GalleryUiState()
    }

    fun selectSeason(seasonNumber: Int) {
        if (_details.value.selectedSeason == seasonNumber) return
        episodesJob?.cancel()
        _details.value = _details.value.copy(
            selectedSeason = seasonNumber,
            episodes = emptyList(),
            episodesLoading = true,
        )
        val tvId = _details.value.media?.tmdbId ?: return
        episodesJob = viewModelScope.launch {
            val cached = repository.cachedSeason(tvId, seasonNumber)
            if (cached != null) {
                val episodes = cached.value.episodes.map { it.toEpisodeInfo(tvId) }
                rememberSeason(tvId, seasonNumber, episodes)
                _details.value = _details.value.copy(episodes = episodes, episodesLoading = false)
                if (cached.isFresh) return@launch
            }

            val result = safeCall { repository.season(tvId, seasonNumber) }
            if (result.isSuccess) {
                val episodes = result.getOrThrow().value.episodes.map { it.toEpisodeInfo(tvId) }
                rememberSeason(tvId, seasonNumber, episodes)
                _details.value = _details.value.copy(episodes = episodes, episodesLoading = false)
            } else {
                _details.value = _details.value.copy(episodesLoading = false)
            }
        }
    }

    /** Loads every season into the cache so the progress sheet can show all episodes. */
    fun loadShowEpisodes(show: MediaItem, seasonNumbers: List<Int>) {
        viewModelScope.launch {
            seasonNumbers.forEach { season ->
                if (_showEpisodes.value.containsKey(season)) return@forEach
                val cached = repository.cachedSeason(show.tmdbId, season)
                val episodes = if (cached != null) {
                    cached.value.episodes.map { it.toEpisodeInfo(show.tmdbId) }
                } else {
                    runCatching { repository.season(show.tmdbId, season) }
                        .getOrNull()
                        ?.value
                        ?.episodes
                        ?.map { it.toEpisodeInfo(show.tmdbId) }
                        .orEmpty()
                }
                if (episodes.isNotEmpty()) rememberSeason(show.tmdbId, season, episodes)
            }
        }
    }

    private fun rememberSeason(showId: Int, season: Int, episodes: List<EpisodeInfo>) {
        if (episodes.isEmpty()) return
        val relevant = episodes.map { it.copy(showId = it.showId.takeIf { id -> id != 0 } ?: showId) }
        _showEpisodes.value = _showEpisodes.value + (season to relevant)
    }

    fun reloadDetails() {
        _details.value.media?.let { openDetails(it, forceRefresh = true) }
    }

    fun closeDetails() {
        closeGallery()
        personJob?.cancel()
        _personDetails.value = PersonUiState()
        detailsJob?.cancel()
        episodesJob?.cancel()
        _episodeDetails.value = EpisodeUiState()
        _showEpisodes.value = emptyMap()
        _details.value = DetailsUiState()
    }

    fun openEpisode(episode: EpisodeInfo) {
        val current = _details.value
        showEpisode(
            episode = episode.copy(
                showId = episode.showId.takeIf { it != 0 } ?: current.media?.tmdbId ?: 0
            ),
            show = current.media,
            season = current.details?.seasonSummaries?.firstOrNull { it.number == episode.seasonNumber },
        )
    }

    private fun showEpisode(episode: EpisodeInfo, show: MediaItem?, season: SeasonInfo?) {
        closeGallery()
        _episodeDetails.value = EpisodeUiState(episode = episode, show = show, season = season)
    }

    fun closeEpisode() {
        _episodeDetails.value = EpisodeUiState()
    }

    fun flags(
        media: MediaItem?,
        entries: List<LibraryEntry> = libraryRepository.entries.value,
    ): LibraryFlags {
        if (media == null) return LibraryFlags()
        val key = media.libraryKey()
        return entries.firstOrNull { it.key == key }?.flags() ?: LibraryFlags()
    }

    /** Derives the current button state from history plus loaded TMDB metadata. */
    fun tracking(
        media: MediaItem?,
        historyEntries: List<HistoryEntry> = historyRepository.entries.value,
    ): TrackingProgress {
        if (media == null) return TrackingProgress()
        val current = _details.value
        val hasDetails = current.media?.tmdbId == media.tmdbId && current.media?.kind == media.kind
        return TrackingResolver.resolve(
            media = media,
            watchedKeys = historyEntries.map { it.media.libraryKey() }.toSet(),
            status = if (hasDetails) current.details?.status else null,
            seasonSummaries = if (hasDetails) current.details?.seasonSummaries.orEmpty() else emptyList(),
            loadedEpisodes = if (hasDetails) {
                _showEpisodes.value.values.flatten() + current.episodes
            } else {
                emptyList()
            },
        )
    }

    fun toggleWatchlist(media: MediaItem) =
        libraryRepository.toggle(media, LibraryFlag.WATCHLIST)

    fun toggleFavorite(media: MediaItem) =
        libraryRepository.toggle(media, LibraryFlag.FAVORITE)

    fun markWatched(
        media: MediaItem,
        playedAt: Long = System.currentTimeMillis(),
    ) = historyRepository.recordPlayAt(media, playedAt)

    /** Bulk marking still stores one play per episode. */
    fun markEpisodesWatched(
        show: MediaItem,
        episodes: List<EpisodeInfo>,
        playedAt: Long = System.currentTimeMillis(),
    ) {
        val unique = episodes.distinctBy { episodeKey(show.tmdbId, it.seasonNumber, it.number) }
        historyRepository.recordPlays(unique.map { episodeMedia(it, show) }, playedAt)
    }

    /** Removing plays is how a title goes back to Track. */
    fun unwatch(media: MediaItem) = historyRepository.remove(media)

    fun unwatchEpisodes(show: MediaItem, episodes: List<EpisodeInfo>) =
        historyRepository.remove(
            episodes.map { episodeKey(show.tmdbId, it.seasonNumber, it.number) }.toSet()
        )

    /** Library/history episode rows reopen that episode, not just its show. */
    fun openSaved(media: MediaItem) {
        if (media.kind == "Episode" && media.seasonNumber > 0 && media.episodeNumber > 0) {
            val showTitle = media.meta.substringBefore(" · ").ifBlank { "Show" }
            val show = MediaItem(
                id = media.tmdbId,
                title = showTitle,
                meta = "",
                score = "",
                gradient = media.gradient,
                posterUrl = media.posterUrl,
                backdropUrl = media.backdropUrl,
                kind = "TV",
                tmdbId = media.tmdbId,
                releaseDate = media.releaseDate,
            )
            showEpisode(
                episode = EpisodeInfo(
                    id = media.id,
                    number = media.episodeNumber,
                    name = media.title,
                    airDate = media.releaseDate,
                    seasonNumber = media.seasonNumber,
                    showId = media.tmdbId,
                    stillUrl = media.backdropUrl ?: media.posterUrl,
                ),
                show = show,
                season = null,
            )
        } else {
            openDetails(media)
        }
    }

    fun episodeMedia(episode: EpisodeInfo, show: MediaItem?): MediaItem {
        val showId = episode.showId.takeIf { it != 0 } ?: show?.tmdbId ?: 0
        val parent = show ?: MediaItem(
            id = showId,
            title = "Show",
            meta = "",
            score = "",
            gradient = emptyList(),
            kind = "TV",
            tmdbId = showId,
        )
        return MediaItem(
            id = episode.id,
            title = episode.name,
            meta = listOfNotNull(
                parent.title.takeIf { it.isNotBlank() },
                "S${episode.seasonNumber} E${episode.number}",
            ).joinToString(" · "),
            score = episode.rating ?: "–",
            gradient = parent.gradient,
            posterUrl = episode.stillUrl ?: parent.posterUrl,
            backdropUrl = episode.stillUrl ?: parent.backdropUrl,
            kind = "Episode",
            overview = episode.overview.orEmpty(),
            tmdbId = showId,
            releaseDate = episode.airDate ?: parent.releaseDate,
            seasonNumber = episode.seasonNumber,
            episodeNumber = episode.number,
        )
    }

    private suspend fun <T> safeCall(call: suspend () -> T): Result<T> = runCatching { call() }

    private fun readableError(throwable: Throwable?): String = when {
        throwable == null -> "Something went wrong"
        throwable is IOException -> "Network error — check your connection"
        else -> throwable.localizedMessage ?: "Couldn't load TMDB data"
    }
}
