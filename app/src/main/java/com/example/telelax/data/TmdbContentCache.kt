package com.example.telelax.data

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.lang.reflect.Type
import java.security.MessageDigest
import java.util.LinkedHashMap
import java.util.Locale

/** A deserialized cache value paired with the time it was written. */
data class CachedValue<T>(
    val value: T,
    val savedAt: Long,
)

/**
 * Small persistent cache for TMDB JSON responses.
 *
 * Hot entries stay in an access-ordered in-memory LRU; everything is also written
 * atomically to disk so it survives process restarts. All public methods are
 * plain blocking calls — callers dispatch them to `Dispatchers.IO`.
 */
class TmdbContentCache(
    directory: File,
    private val gson: Gson = Gson(),
) {
    private val root = File(directory, "v$CACHE_VERSION").apply { mkdirs() }
    private val memory = object : LinkedHashMap<String, CachedValue<*>>(
        MAX_MEMORY_ENTRIES,
        0.75f,
        true,
    ) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, CachedValue<*>>?): Boolean =
            size > MAX_MEMORY_ENTRIES
    }
    private val lock = Any()

    fun <T> get(key: String, type: Type): CachedValue<T>? {
        memoryGet<T>(key)?.let { return it }

        val file = fileFor(key)
        if (!file.exists()) return null

        val cached = runCatching { read<T>(file, type) }
            .getOrElse { file.delete(); null }
            ?: return null

        memoryPut(key, cached)
        return cached
    }

    fun <T> put(key: String, type: Type, value: T, savedAt: Long = System.currentTimeMillis()) {
        val cached = CachedValue(value, savedAt)
        memoryPut(key, cached)

        val file = fileFor(key)
        val temp = File(root, "${file.name}.${System.nanoTime()}.tmp")
        runCatching {
            OutputStreamWriter(FileOutputStream(temp), Charsets.UTF_8).use { writer ->
                gson.toJson(CacheEnvelope(CACHE_VERSION, savedAt, value), envelopeType(type), writer)
            }
            if (!temp.renameTo(file)) {
                file.delete()
                temp.renameTo(file)
            }
            file.setLastModified(savedAt)
        }.onFailure { temp.delete() }
    }

    fun remove(key: String) {
        synchronized(lock) { memory.remove(key) }
        fileFor(key).delete()
    }

    fun clear() {
        synchronized(lock) { memory.clear() }
        root.listFiles()?.forEach { it.delete() }
    }

    fun prune(maxAgeMillis: Long, now: Long = System.currentTimeMillis()) {
        val cutoff = now - maxAgeMillis
        synchronized(lock) {
            val iterator = memory.entries.iterator()
            while (iterator.hasNext()) {
                if (iterator.next().value.savedAt < cutoff) iterator.remove()
            }
        }
        root.listFiles()?.forEach { file ->
            if (file.extension == "tmp" || (file.isFile && file.lastModified() < cutoff)) {
                file.delete()
            }
        }
    }

    @Suppress("UNCHECKED_CAST")
    private fun <T> memoryGet(key: String): CachedValue<T>? = synchronized(lock) {
        memory[key] as? CachedValue<T>
    }

    private fun <T> memoryPut(key: String, value: CachedValue<T>) {
        synchronized(lock) { memory[key] = value }
    }

    @Suppress("UNCHECKED_CAST")
    private fun <T> read(file: File, type: Type): CachedValue<T> {
        val envelope = InputStreamReader(FileInputStream(file), Charsets.UTF_8).use { reader ->
            gson.fromJson<CacheEnvelope<T>>(reader, envelopeType(type))
        } ?: error("Empty cache entry")

        check(envelope.version == CACHE_VERSION) { "Cache entry version mismatch" }
        return CachedValue(envelope.data, envelope.savedAt)
    }

    private fun envelopeType(dataType: Type): Type =
        TypeToken.getParameterized(CacheEnvelope::class.java, dataType).type

    private fun fileFor(key: String): File {
        val bytes = MessageDigest.getInstance("SHA-256").digest(key.toByteArray(Charsets.UTF_8))
        val name = bytes.joinToString("") { String.format(Locale.ROOT, "%02x", it.toInt() and 0xff) }
        return File(root, "$name.json")
    }

    private data class CacheEnvelope<T>(
        val version: Int,
        val savedAt: Long,
        val data: T,
    )

    private companion object {
        const val CACHE_VERSION = 1
        const val MAX_MEMORY_ENTRIES = 64
    }
}
