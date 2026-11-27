package com.example.telelax.data

import com.example.telelax.model.MediaItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Files

class HistoryRepositoryTest {
    @Test
    fun recordsAreDeduplicatedAndOrderedMostRecentFirst() {
        val file = historyFile()
        val repository = HistoryRepository(file)
        val first = media(1)
        val second = media(2)

        repository.recordPlay(first)
        repository.recordPlay(second)
        repository.recordPlay(first)

        val entries = repository.entries.value
        assertEquals(2, entries.size)
        assertEquals(1, entries.first().media.id)
        assertTrue(entries.first().playedAt >= entries.last().playedAt)
    }

    @Test
    fun historySurvivesRestart() {
        val file = historyFile()
        HistoryRepository(file).recordPlay(media(7))

        val restored = HistoryRepository(file)
        assertEquals(1, restored.entries.value.size)
        assertEquals(7, restored.entries.value.first().media.id)
    }

    @Test
    fun historyKeepsEveryPlayForShowProgress() {
        val repository = HistoryRepository(historyFile())

        (1..30).forEach { repository.recordPlay(media(it)) }

        assertEquals(30, repository.entries.value.size)
        assertEquals(30, repository.watchedKeys().size)
    }

    @Test
    fun episodePlaysAreSeparateEntries() {
        val repository = HistoryRepository(historyFile())
        val first = media(90).copy(
            kind = "Episode", id = 3, tmdbId = 90, seasonNumber = 1, episodeNumber = 2,
        )
        val second = media(90).copy(
            kind = "Episode", id = 4, tmdbId = 90, seasonNumber = 1, episodeNumber = 3,
        )

        repository.recordPlay(first)
        repository.recordPlay(second)

        assertEquals(2, repository.entries.value.size)
        assertEquals(listOf(4, 3), repository.entries.value.map { it.media.id })
    }

    @Test
    fun corruptHistoryFileStartsEmpty() {
        val file = historyFile()
        file.writeText("not json")

        assertTrue(HistoryRepository(file).entries.value.isEmpty())
    }

    private fun media(id: Int) = MediaItem(
        id = id,
        title = "Title $id",
        meta = "",
        score = "",
        gradient = emptyList(),
        kind = "Movie",
        tmdbId = id,
    )

    private fun historyFile(): File = File(Files.createTempDirectory("telelax-history-test").toFile(), "history.json")
}
