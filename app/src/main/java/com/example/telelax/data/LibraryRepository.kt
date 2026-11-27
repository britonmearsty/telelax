package com.example.telelax.data

import com.example.telelax.model.MediaItem
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.InputStreamReader
import java.io.OutputStreamWriter

/** Persists the user's watchlist and favorites as one JSON file. */
class LibraryRepository(
    private val file: File,
) {
    private val gson = Gson()
    private val entryListType = object : TypeToken<List<LibraryEntry>>() {}.type
    private val lock = Any()
    private var legacyConsumed = false
    private val byKey = load().associateBy { it.key }.toMutableMap()

    private val _entries = MutableStateFlow(activeEntries())
    val entries: StateFlow<List<LibraryEntry>> = _entries.asStateFlow()

    fun flags(key: String): LibraryFlags = synchronized(lock) {
        byKey[key]?.flags() ?: LibraryFlags()
    }

    /**
     * Old tracked/watching flags cannot be derived state, so they are migrated once
     * into plays and then removed from this file.
     */
    fun consumeLegacyTracking(): List<LibraryEntry> = synchronized(lock) {
        val legacy = byKey.values.filter { it.hasLegacyTracking }
        if (legacy.isEmpty()) return@synchronized emptyList()

        byKey.keys.toList().forEach { key ->
            byKey[key] = byKey[key]!!.copy(tracked = false, watching = false)
        }
        byKey.keys.toList().forEach { key ->
            if (!byKey[key]!!.hasAnyFlag) byKey.remove(key)
        }
        legacyConsumed = true
        persistLocked()
        _entries.value = activeEntries()
        legacy
    }

    fun setFlag(media: MediaItem, flag: LibraryFlag, enabled: Boolean) {
        synchronized(lock) { updateLocked(media, flag, enabled) }
    }

    fun toggle(media: MediaItem, flag: LibraryFlag) {
        synchronized(lock) {
            val enabled = byKey[media.libraryKey()]?.flags()?.has(flag)?.not() ?: true
            updateLocked(media, flag, enabled)
        }
    }

    private fun updateLocked(media: MediaItem, flag: LibraryFlag, enabled: Boolean) {
        val key = media.libraryKey()
        val now = System.currentTimeMillis()
        val current = byKey[key]
        val updated = if (enabled) {
            (current ?: LibraryEntry(key = key, media = media.toSavedMedia()))
                .withFlag(flag, true)
                .copy(updatedAt = now)
        } else {
            current?.withFlag(flag, false)
                ?.copy(updatedAt = now)
                ?.takeIf { it.hasAnyFlag || it.hasLegacyTracking }
        }

        if (updated == null) byKey.remove(key) else byKey[key] = updated
        persistLocked()
        _entries.value = activeEntries()
    }

    private fun allEntries(): List<LibraryEntry> =
        byKey.values.sortedByDescending { it.updatedAt }

    private fun activeEntries(): List<LibraryEntry> =
        allEntries().filter { it.hasAnyFlag }

    private fun persistLocked() {
        val temp = File(file.absolutePath + ".tmp")
        file.parentFile?.mkdirs()
        runCatching {
            OutputStreamWriter(FileOutputStream(temp), Charsets.UTF_8).use { writer ->
                gson.toJson(
                    if (legacyConsumed) activeEntries() else allEntries(),
                    entryListType,
                    writer,
                )
            }
            if (!temp.renameTo(file)) {
                file.delete()
                temp.renameTo(file)
            }
        }.onFailure { temp.delete() }
    }

    private fun load(): List<LibraryEntry> {
        if (!file.exists()) return emptyList()
        return runCatching {
            InputStreamReader(FileInputStream(file), Charsets.UTF_8).use { reader ->
                gson.fromJson<List<LibraryEntry>>(reader, entryListType)
            }
        }.getOrNull().orEmpty().filter { it.hasAnyFlag || it.hasLegacyTracking }
    }
}
