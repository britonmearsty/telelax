package com.example.telelax.data

import androidx.compose.ui.graphics.Color
import com.example.telelax.model.MediaItem

enum class LibraryFlag {
    WATCHLIST,
    FAVORITE,
}

data class LibraryFlags(
    val watchlisted: Boolean = false,
    val favorite: Boolean = false,
) {
    fun has(flag: LibraryFlag): Boolean = when (flag) {
        LibraryFlag.WATCHLIST -> watchlisted
        LibraryFlag.FAVORITE -> favorite
    }
}

/** Primitive-only copy of a media item, safe to serialize to JSON. */
data class SavedMedia(
    val id: Int,
    val title: String,
    val meta: String,
    val score: String,
    val gradient: List<Long> = emptyList(),
    val posterUrl: String? = null,
    val backdropUrl: String? = null,
    val kind: String = "",
    val overview: String = "",
    val tmdbId: Int = id,
    val releaseDate: String? = null,
    val seasonNumber: Int = 0,
    val episodeNumber: Int = 0,
) {
    fun toMediaItem(): MediaItem = MediaItem(
        id = id,
        title = title,
        meta = meta,
        score = score,
        gradient = gradient.map { Color(it.toULong()) },
        posterUrl = posterUrl,
        backdropUrl = backdropUrl,
        kind = kind,
        overview = overview,
        tmdbId = tmdbId,
        releaseDate = releaseDate,
        seasonNumber = seasonNumber,
        episodeNumber = episodeNumber,
    )
}

fun MediaItem.toSavedMedia(): SavedMedia = SavedMedia(
    id = id,
    title = title,
    meta = meta,
    score = score,
    gradient = gradient.map { it.value.toLong() },
    posterUrl = posterUrl,
    backdropUrl = backdropUrl,
    kind = kind,
    overview = overview,
    tmdbId = tmdbId,
    releaseDate = releaseDate,
    seasonNumber = seasonNumber,
    episodeNumber = episodeNumber,
)

/** Movies/shows/people use one entry per TMDB id; episodes use show + season + number. */
private fun keyFor(
    kind: String,
    id: Int,
    tmdbId: Int,
    season: Int,
    number: Int,
): String = when {
    kind != "Episode" -> "$kind:$tmdbId"
    season > 0 && number > 0 -> episodeKey(tmdbId, season, number)
    else -> "episode:$tmdbId:$id"
}

fun MediaItem.libraryKey(): String = keyFor(kind, id, tmdbId, seasonNumber, episodeNumber)

fun SavedMedia.libraryKey(): String = keyFor(kind, id, tmdbId, seasonNumber, episodeNumber)

data class LibraryEntry(
    val key: String,
    val media: SavedMedia,
    val updatedAt: Long = 0L,
    val watchlisted: Boolean = false,
    val favorite: Boolean = false,
    /** Legacy fields read from older JSON and migrated once into watch history. */
    val tracked: Boolean = false,
    val watching: Boolean = false,
) {
    fun flags(): LibraryFlags = LibraryFlags(
        watchlisted = watchlisted,
        favorite = favorite,
    )

    fun withFlag(flag: LibraryFlag, enabled: Boolean): LibraryEntry = when (flag) {
        LibraryFlag.WATCHLIST -> copy(watchlisted = enabled)
        LibraryFlag.FAVORITE -> copy(favorite = enabled)
    }

    val hasAnyFlag: Boolean get() = watchlisted || favorite
    val hasLegacyTracking: Boolean get() = tracked || watching
}
