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

data class HistoryEntry(
    val media: SavedMedia,
    val playedAt: Long = 0L,
    /** Legacy JSON field; retained for compatibility but no longer drives state. */
    val watching: Boolean = false,
    val state: String = TrackingState.COMPLETED.name,
) {
    val trackingState: TrackingState
        get() = runCatching { TrackingState.valueOf(state) }
            .getOrDefault(TrackingState.COMPLETED)
}

/**
 * Watched plays are the source of truth for tracking. Entries are deduplicated by
 * library key; Home shows the newest ones, but none are evicted because show
 * progress needs the full set of watched episodes.
 */
class HistoryRepository(
    private val file: File,
) {
    private val gson = Gson()
    private val listType = object : TypeToken<List<HistoryEntry>>() {}.type
    private val lock = Any()
    private val byKey = LinkedHashMap<String, HistoryEntry>()

    private val _entries = MutableStateFlow(sortedEntries())
    val entries: StateFlow<List<HistoryEntry>> = _entries.asStateFlow()

    init {
        load().forEach { byKey[it.media.libraryKey()] = it }
        _entries.value = sortedEntries()
    }

    /** All watched keys, used to derive the Track button state. */
    fun watchedKeys(): Set<String> = synchronized(lock) { byKey.keys.toSet() }

    fun contains(key: String): Boolean = synchronized(lock) { key in byKey }

    /** Records a play happening now. */
    fun recordPlay(media: MediaItem) = recordPlayAt(media, nextTimestamp())

    /** Records a play that happened at the chosen time. */
    fun recordPlayAt(media: MediaItem, playedAt: Long) = synchronized(lock) {
        storeLocked(media, playedAt)
        commitLocked()
    }

    /**
     * Bulk actions still create one play per episode. The collection is watched in
     * season/episode order, and each play gets a later timestamp than the previous
     * one, so the final episode is the newest entry in Home history.
     */
    fun recordPlays(
        media: Collection<MediaItem>,
        playedAt: Long,
    ) = synchronized(lock) {
        media
            .sortedWith(
                compareBy<MediaItem> { it.seasonNumber }
                    .thenBy { it.episodeNumber }
                    .thenBy { it.title },
            )
            .forEachIndexed { index, item -> storeLocked(item, playedAt + index.toLong()) }
        commitLocked()
    }

    /** Migrates old show-level tracked flags that can be honestly inferred as movie plays. */
    fun importLegacyLibrary(entries: List<LibraryEntry>) = synchronized(lock) {
        entries.forEach { entry ->
            if (entry.media.kind != "Movie") return@forEach
            val key = entry.media.libraryKey()
            if (key in byKey) return@forEach
            val playedAt = entry.updatedAt.takeIf { it > 0L } ?: System.currentTimeMillis()
            storeLocked(entry.media.toMediaItem(), playedAt)
        }
        commitLocked()
    }

    /** Removing a watched play is how a title returns to Track. */
    fun remove(media: MediaItem) = remove(setOf(media.libraryKey()))

    fun remove(keys: Collection<String>) = synchronized(lock) {
        if (keys.isEmpty()) return@synchronized
        keys.forEach { byKey.remove(it) }
        commitLocked()
    }

    private fun nextTimestamp(): Long = synchronized(lock) {
        maxOf(
            System.currentTimeMillis(),
            (byKey.values.maxOfOrNull { it.playedAt } ?: 0L) + 1L,
        )
    }

    private fun storeLocked(media: MediaItem, playedAt: Long) {
        val key = media.libraryKey()
        byKey.remove(key)
        byKey[key] = HistoryEntry(
            media = media.toSavedMedia(),
            playedAt = playedAt,
            watching = false,
            state = TrackingState.COMPLETED.name,
        )
    }

    private fun commitLocked() {
        persistLocked()
        _entries.value = sortedEntries()
    }

    private fun sortedEntries(): List<HistoryEntry> =
        byKey.values.sortedByDescending { it.playedAt }

    private fun persistLocked() {
        val temp = File(file.absolutePath + ".tmp")
        file.parentFile?.mkdirs()
        runCatching {
            OutputStreamWriter(FileOutputStream(temp), Charsets.UTF_8).use { writer ->
                gson.toJson(sortedEntries(), listType, writer)
            }
            if (!temp.renameTo(file)) {
                file.delete()
                temp.renameTo(file)
            }
        }.onFailure { temp.delete() }
    }

    private fun load(): List<HistoryEntry> {
        if (!file.exists()) return emptyList()
        return runCatching {
            InputStreamReader(FileInputStream(file), Charsets.UTF_8).use { reader ->
                gson.fromJson<List<HistoryEntry>>(reader, listType)
            }
        }.getOrNull().orEmpty().filter { it.media.title.isNotBlank() }
    }
}
