package com.example.telelax.data

import com.example.telelax.data.tmdb.TmdbApi
import com.example.telelax.data.tmdb.TmdbDetail
import com.example.telelax.data.tmdb.TmdbMedia
import com.example.telelax.data.tmdb.TmdbPagedResponse
import com.example.telelax.data.tmdb.TmdbSeasonDetail
import com.example.telelax.model.MediaItem
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.io.IOException
import java.nio.file.Files

class TmdbRepositoryTest {
    private class FakeApi : TmdbApi {
        var calls = 0
        var fail = false

        private fun maybeFail() {
            calls++
            if (fail) throw IOException("offline")
        }

        private fun paged() = TmdbPagedResponse(
            page = 1,
            results = listOf(TmdbMedia(id = 1, title = "Example", mediaType = "movie")),
        )

        override suspend fun trendingWeek(language: String): TmdbPagedResponse<TmdbMedia> {
            maybeFail()
            return paged()
        }

        override suspend fun popularMovies(
            language: String,
            page: Int,
        ): TmdbPagedResponse<TmdbMedia> {
            maybeFail()
            return paged()
        }

        override suspend fun topRatedShows(
            language: String,
            page: Int,
        ): TmdbPagedResponse<TmdbMedia> {
            maybeFail()
            return paged()
        }

        override suspend fun nowPlayingMovies(
            language: String,
            page: Int,
        ): TmdbPagedResponse<TmdbMedia> {
            maybeFail()
            return paged()
        }

        override suspend fun movieDetails(
            id: Int,
            language: String,
            append: String,
        ): TmdbDetail {
            maybeFail()
            return TmdbDetail(id = id, title = "Example")
        }

        override suspend fun tvDetails(
            id: Int,
            language: String,
            append: String,
        ): TmdbDetail {
            maybeFail()
            return TmdbDetail(id = id, name = "Example")
        }

        override suspend fun personDetails(
            id: Int,
            language: String,
            append: String,
        ): TmdbDetail {
            maybeFail()
            return TmdbDetail(id = id, name = "Example")
        }

        override suspend fun seasonDetails(
            id: Int,
            seasonNumber: Int,
            language: String,
        ): TmdbSeasonDetail {
            maybeFail()
            return TmdbSeasonDetail()
        }

        override suspend fun searchMulti(
            query: String,
            includeAdult: Boolean,
            language: String,
            page: Int,
        ): TmdbPagedResponse<TmdbMedia> {
            maybeFail()
            return paged()
        }
    }

    @Test
    fun repeatedCatalogReadIsServedFromCache() = runBlocking {
        val api = FakeApi()
        val repository = repository(api)

        val first = repository.catalog(CatalogKey.TRENDING)
        val second = repository.catalog(CatalogKey.TRENDING)

        assertFalse(first.fromCache)
        assertTrue(second.fromCache)
        assertEquals("Example", second.value.results.first().title)
        assertEquals(1, api.calls)

        repository.catalog(CatalogKey.TRENDING, forceRefresh = true)
        assertEquals(2, api.calls)
    }

    @Test
    fun staleCatalogFallsBackWhenNetworkFails() = runBlocking {
        val api = FakeApi()
        val cache = TmdbContentCache(tempDir())
        val repository = TmdbRepository(api, cache, tokenCheck = {})
        repository.catalog(CatalogKey.POPULAR_MOVIES)

        val key = "catalog:popular_movies:en-US:1"
        val type = object : TypeToken<TmdbPagedResponse<TmdbMedia>>() {}.type
        val entry = cache.get<TmdbPagedResponse<TmdbMedia>>(key, type)!!
        cache.put(key, type, entry.value, savedAt = System.currentTimeMillis() - 60 * 60 * 1000)

        api.fail = true
        val result = repository.catalog(CatalogKey.POPULAR_MOVIES)

        assertTrue(result.fromCache)
        assertTrue(result.isStale)
        assertNotNull(result.error)
        assertEquals("Example", result.value.results.first().title)
    }

    @Test
    fun searchCacheIgnoresCaseAndWhitespace() = runBlocking {
        val api = FakeApi()
        val repository = repository(api)

        repository.search("  Star Wars ")
        val cached = repository.search("star wars")

        assertTrue(cached.fromCache)
        assertEquals(1, api.calls)
    }

    @Test
    fun movieAndShowDetailsUseSeparateCacheEntries() = runBlocking {
        val api = FakeApi()
        val repository = repository(api)

        repository.details(media(kind = "Movie", id = 5))
        repository.details(media(kind = "TV", id = 5))

        assertEquals(2, api.calls)
    }

    private fun repository(api: FakeApi): TmdbRepository =
        TmdbRepository(api, TmdbContentCache(tempDir()), tokenCheck = {})

    private fun media(kind: String, id: Int) = MediaItem(
        id = id,
        title = "Example",
        meta = "",
        score = "",
        gradient = emptyList(),
        kind = kind,
        tmdbId = id,
    )

    private fun tempDir(): File = Files.createTempDirectory("telelax-repo-test").toFile()
}
