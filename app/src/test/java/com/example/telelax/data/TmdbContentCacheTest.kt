package com.example.telelax.data

import com.google.gson.reflect.TypeToken
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.io.File
import java.nio.file.Files

class TmdbContentCacheTest {
    private data class Sample(val title: String, val count: Int)

    private val sampleType = object : TypeToken<Sample>() {}.type

    @Test
    fun valueIsPersistedAcrossCacheInstances() {
        val directory = tempDir()
        val savedAt = System.currentTimeMillis()

        TmdbContentCache(directory).put("movie:1", sampleType, Sample("One", 1), savedAt)

        val restored = TmdbContentCache(directory).get<Sample>("movie:1", sampleType)
        assertEquals("One", restored?.value?.title)
        assertEquals(1, restored?.value?.count)
        assertEquals(savedAt, restored?.savedAt)
    }

    @Test
    fun corruptEntryIsTreatedAsMiss() {
        val directory = tempDir()
        val cache = TmdbContentCache(directory)
        cache.put("movie:2", sampleType, Sample("Two", 2))

        File(directory, "v1").listFiles()?.first { it.extension == "json" }?.writeText("{broken")

        assertNull(TmdbContentCache(directory).get<Sample>("movie:2", sampleType))
    }

    @Test
    fun pruneDropsExpiredEntries() {
        val directory = tempDir()
        val cache = TmdbContentCache(directory)
        val old = System.currentTimeMillis() - 40L * 24 * 60 * 60 * 1000
        cache.put("movie:3", sampleType, Sample("Three", 3), savedAt = old)

        cache.prune(maxAgeMillis = 30L * 24 * 60 * 60 * 1000)

        assertNull(cache.get<Sample>("movie:3", sampleType))
        assertEquals(0, File(directory, "v1").listFiles()?.size ?: 0)
    }

    private fun tempDir(): File = Files.createTempDirectory("telelax-cache-test").toFile()
}
