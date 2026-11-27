package com.example.telelax.data

import com.example.telelax.model.MediaItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Files

class LibraryRepositoryTest {
    @Test
    fun flagsSurviveRestartAndShareOneEntry() {
        val file = libraryFile()
        val repository = LibraryRepository(file)
        val movie = media(kind = "Movie", id = 10)

        repository.toggle(movie, LibraryFlag.WATCHLIST)
        repository.toggle(movie, LibraryFlag.FAVORITE)

        val restored = LibraryRepository(file)
        assertEquals(LibraryFlags(watchlisted = true, favorite = true), restored.flags(movie.libraryKey()))
        assertEquals(1, restored.entries.value.size)
    }

    @Test
    fun removingLastFlagDeletesEntry() {
        val repository = LibraryRepository(libraryFile())
        val show = media(kind = "TV", id = 20)

        repository.toggle(show, LibraryFlag.WATCHLIST)
        repository.toggle(show, LibraryFlag.FAVORITE)
        repository.toggle(show, LibraryFlag.WATCHLIST)
        assertFalse(repository.flags(show.libraryKey()).watchlisted)

        repository.setFlag(show, LibraryFlag.FAVORITE, false)
        assertTrue(repository.entries.value.isEmpty())
    }

    @Test
    fun episodesAreKeyedByShowSeasonAndNumber() {
        val repository = LibraryRepository(libraryFile())
        val first = media(kind = "Episode", id = 3, tmdbId = 90, season = 1, number = 2)
        val second = media(kind = "Episode", id = 4, tmdbId = 90, season = 1, number = 3)

        repository.toggle(first, LibraryFlag.WATCHLIST)
        repository.toggle(second, LibraryFlag.WATCHLIST)

        assertEquals(2, repository.entries.value.size)
        assertTrue(repository.flags(first.libraryKey()).watchlisted)
        assertTrue(repository.flags(second.libraryKey()).watchlisted)
    }

    private fun media(
        kind: String,
        id: Int,
        tmdbId: Int = id,
        season: Int = 0,
        number: Int = 0,
    ) = MediaItem(
        id = id,
        title = "Example",
        meta = "",
        score = "",
        gradient = emptyList(),
        kind = kind,
        tmdbId = tmdbId,
        seasonNumber = season,
        episodeNumber = number,
    )

    private fun libraryFile(): File = File(Files.createTempDirectory("telelax-library-test").toFile(), "library.json")
}
