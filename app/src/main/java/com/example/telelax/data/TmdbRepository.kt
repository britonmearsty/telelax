package com.example.telelax.data

import com.example.telelax.data.tmdb.TmdbApi
import com.example.telelax.data.tmdb.TmdbClient
import com.example.telelax.data.tmdb.TmdbDetail
import com.example.telelax.data.tmdb.TmdbMedia
import com.example.telelax.data.tmdb.TmdbPagedResponse
import com.example.telelax.data.tmdb.TmdbSeasonDetail
import com.example.telelax.model.MediaItem
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale
import java.util.concurrent.atomic.AtomicBoolean

/** How long a response is considered current, and how long it is worth keeping. */
data class CachePolicy(
    val freshForMillis: Long,
    val keepForMillis: Long,
) {
    fun isFresh(savedAt: Long, now: Long = System.currentTimeMillis()): Boolean {
        val age = now - savedAt
        return age >= 0 && age < freshForMillis
    }
}

object CachePolicies {
    private const val MINUTE = 60_000L
    private const val HOUR = 60 * MINUTE
    private const val DAY = 24 * HOUR

    val CATALOG = CachePolicy(freshForMillis = 15 * MINUTE, keepForMillis = 30 * DAY)
    val DETAILS = CachePolicy(freshForMillis = 6 * HOUR, keepForMillis = 30 * DAY)
    val SEASON = CachePolicy(freshForMillis = 24 * HOUR, keepForMillis = 30 * DAY)
    val SEARCH = CachePolicy(freshForMillis = 10 * MINUTE, keepForMillis = 7 * DAY)

    val MAX_RETENTION: Long = 30 * DAY
}

/** A cached value plus whether it can be used without a network refresh. */
data class CacheSnapshot<T>(
    val value: T,
    val isFresh: Boolean,
)

/** The result of a load: fresh from the network or served from the cache. */
data class CacheResult<T>(
    val value: T,
    val fromCache: Boolean,
    val isStale: Boolean = false,
    val error: Exception? = null,
)

/**
 * Single entry point for TMDB content. Every read checks the cache first; a
 * network failure falls back to an older cached value instead of showing an
 * error when there is something usable on screen.
 */
class TmdbRepository(
    private val api: TmdbApi,
    private val cache: TmdbContentCache,
    private val tokenCheck: (() -> Unit)? = null,
) {
    private val initialized = AtomicBoolean(false)
    private val pagedMediaType = object : TypeToken<TmdbPagedResponse<TmdbMedia>>() {}.type
    private val detailType = TmdbDetail::class.java
    private val seasonType = TmdbSeasonDetail::class.java

    suspend fun cachedCatalog(key: CatalogKey): CacheSnapshot<TmdbPagedResponse<TmdbMedia>>? =
        snapshot(catalogKey(key), pagedMediaType, CachePolicies.CATALOG)

    suspend fun catalog(
        key: CatalogKey,
        forceRefresh: Boolean = false,
    ): CacheResult<TmdbPagedResponse<TmdbMedia>> = load(
        key = catalogKey(key),
        type = pagedMediaType,
        policy = CachePolicies.CATALOG,
        forceRefresh = forceRefresh,
    ) {
        checkToken()
        when (key) {
            CatalogKey.TRENDING -> api.trendingWeek(LANGUAGE)
            CatalogKey.POPULAR_MOVIES -> api.popularMovies(LANGUAGE, FIRST_PAGE)
            CatalogKey.TOP_RATED_SHOWS -> api.topRatedShows(LANGUAGE, FIRST_PAGE)
            CatalogKey.NEW_RELEASES -> api.nowPlayingMovies(LANGUAGE, FIRST_PAGE)
        }
    }

    suspend fun cachedDetails(media: MediaItem): CacheSnapshot<TmdbDetail>? =
        snapshot(detailsKey(media), detailType, CachePolicies.DETAILS)

    suspend fun details(
        media: MediaItem,
        forceRefresh: Boolean = false,
    ): CacheResult<TmdbDetail> {
        val append = detailsAppend(media)
        return load(
            key = detailsKey(media, append),
            type = detailType,
            policy = CachePolicies.DETAILS,
            forceRefresh = forceRefresh,
        ) {
            checkToken()
            when (media.kind) {
                "TV" -> api.tvDetails(media.tmdbId, LANGUAGE, append)
                "Person" -> api.personDetails(media.tmdbId, LANGUAGE, append)
                else -> api.movieDetails(media.tmdbId, LANGUAGE, append)
            }
        }
    }

    suspend fun cachedSeason(showId: Int, seasonNumber: Int): CacheSnapshot<TmdbSeasonDetail>? =
        snapshot(seasonKey(showId, seasonNumber), seasonType, CachePolicies.SEASON)

    suspend fun season(
        showId: Int,
        seasonNumber: Int,
        forceRefresh: Boolean = false,
    ): CacheResult<TmdbSeasonDetail> = load(
        key = seasonKey(showId, seasonNumber),
        type = seasonType,
        policy = CachePolicies.SEASON,
        forceRefresh = forceRefresh,
    ) {
        checkToken()
        api.seasonDetails(showId, seasonNumber, LANGUAGE)
    }

    suspend fun cachedSearch(query: String): CacheSnapshot<TmdbPagedResponse<TmdbMedia>>? =
        snapshot(searchKey(query), pagedMediaType, CachePolicies.SEARCH)

    suspend fun search(
        query: String,
        forceRefresh: Boolean = false,
    ): CacheResult<TmdbPagedResponse<TmdbMedia>> = load(
        key = searchKey(query),
        type = pagedMediaType,
        policy = CachePolicies.SEARCH,
        forceRefresh = forceRefresh,
    ) {
        checkToken()
        api.searchMulti(query.trim(), includeAdult = false, language = LANGUAGE, page = FIRST_PAGE)
    }

    private suspend fun <T> snapshot(
        key: String,
        type: java.lang.reflect.Type,
        policy: CachePolicy,
    ): CacheSnapshot<T>? {
        ensureInitialized()
        val cached = withContext(Dispatchers.IO) { cache.get<T>(key, type) } ?: return null
        return CacheSnapshot(cached.value, policy.isFresh(cached.savedAt))
    }

    private suspend fun <T> load(
        key: String,
        type: java.lang.reflect.Type,
        policy: CachePolicy,
        forceRefresh: Boolean,
        fetch: suspend () -> T,
    ): CacheResult<T> {
        ensureInitialized()
        val cached = withContext(Dispatchers.IO) { cache.get<T>(key, type) }

        if (!forceRefresh && cached != null && policy.isFresh(cached.savedAt)) {
            return CacheResult(cached.value, fromCache = true)
        }

        return try {
            val value = fetch()
            withContext(Dispatchers.IO) { cache.put(key, type, value) }
            CacheResult(value, fromCache = false)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            if (cached != null) {
                CacheResult(cached.value, fromCache = true, isStale = true, error = error)
            } else {
                throw error
            }
        }
    }

    private suspend fun ensureInitialized() {
        if (initialized.compareAndSet(false, true)) {
            withContext(Dispatchers.IO) { cache.prune(CachePolicies.MAX_RETENTION) }
        }
    }

    private fun checkToken() {
        tokenCheck?.invoke() ?: requireToken()
    }

    private fun requireToken() {
        if (!TmdbClient.tokenConfigured) {
            error("TMDB token is missing from local.properties")
        }
    }

    private fun catalogKey(key: CatalogKey) =
        "catalog:${key.name.lowercase(Locale.ROOT)}:$LANGUAGE:$FIRST_PAGE"

    private fun detailsKey(media: MediaItem, append: String = detailsAppend(media)) =
        "details:${media.kind}:${media.tmdbId}:$LANGUAGE:$append"

    private fun seasonKey(showId: Int, seasonNumber: Int) =
        "season:$showId:$seasonNumber:$LANGUAGE"

    private fun searchKey(query: String) =
        "search:${query.trim().lowercase(Locale.ROOT)}:$LANGUAGE:$FIRST_PAGE:no-adults"

    private fun detailsAppend(media: MediaItem) =
        if (media.kind == "Person") PERSON_APPEND else DETAILS_APPEND

    private companion object {
        const val LANGUAGE = "en-US"
        const val FIRST_PAGE = 1
        const val DETAILS_APPEND = "credits,recommendations,images,videos"
        const val PERSON_APPEND = "credits,combined_credits,images,external_ids"
    }
}
