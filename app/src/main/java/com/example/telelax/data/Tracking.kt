package com.example.telelax.data

import com.example.telelax.model.EpisodeInfo
import com.example.telelax.model.MediaItem
import com.example.telelax.model.SeasonInfo
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** State shown on the Track button. It is derived, never stored directly. */
enum class TrackingState {
    NONE,
    WATCHING,
    UP_TO_DATE,
    COMPLETED,
}

data class TrackingProgress(
    val state: TrackingState = TrackingState.NONE,
    val watched: Int = 0,
    val aired: Int = 0,
) {
    val remaining: Int get() = (aired - watched).coerceAtLeast(0)

    val caption: String
        get() = if (state != TrackingState.NONE && aired > 0) "$watched/$aired episodes" else ""
}

fun episodeKey(showId: Int, season: Int, number: Int): String =
    "episode:$showId:$season:$number"

fun todayDateString(): String =
    SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

/** TMDB dates are ISO strings, so lexical comparison works. Season 0 is specials. */
fun isEpisodeAired(airDate: String?, today: String = todayDateString()): Boolean =
    !airDate.isNullOrBlank() && airDate <= today

/** Uses the exact season air date, or the end of its year as a conservative fallback. */
fun isSeasonAired(season: SeasonInfo, today: String = todayDateString()): Boolean {
    val date = season.airDate?.takeIf { it.isNotBlank() }
        ?: season.year?.takeIf { it.length == 4 && it.all(Char::isDigit) }
            ?.let { year -> "$year-12-31" }
    return date != null && date <= today
}

private fun isReturning(status: String?): Boolean {
    if (status.isNullOrBlank()) return true
    val value = status.lowercase(Locale.US)
    return when {
        value.contains("ended") -> false
        value.contains("canceled") || value.contains("cancelled") -> false
        else -> true
    }
}

/**
 * Derives the Track button state from watched plays and TMDB metadata.
 *
 * Movies and episodes are binary: watched means completed. Shows are derived from
 * individual episode plays: partially watched is Watching, all aired episodes of
 * a still-running show is Up to date, and all episodes of a finished show is
 * Completed.
 */
object TrackingResolver {
    fun resolve(
        media: MediaItem?,
        watchedKeys: Set<String>,
        status: String? = null,
        seasonSummaries: List<SeasonInfo> = emptyList(),
        loadedEpisodes: List<EpisodeInfo> = emptyList(),
        today: String = todayDateString(),
    ): TrackingProgress {
        if (media == null) return TrackingProgress()

        if (media.kind == "Movie" || media.kind == "Episode") {
            val watched = media.libraryKey() in watchedKeys
            return TrackingProgress(
                state = if (watched) TrackingState.COMPLETED else TrackingState.NONE,
                watched = if (watched) 1 else 0,
            )
        }

        if (media.kind != "TV") return TrackingProgress()

        val showId = media.tmdbId
        val airedKeys = airedEpisodeKeys(showId, seasonSummaries, loadedEpisodes, today)
        val watchedAired = airedKeys.count { it in watchedKeys }
        val watchedAny = watchedKeys.any { it.startsWith("episode:$showId:") }

        val state = when {
            airedKeys.isEmpty() -> if (watchedAny) TrackingState.WATCHING else TrackingState.NONE
            watchedAired == 0 -> TrackingState.NONE
            watchedAired < airedKeys.size -> TrackingState.WATCHING
            isReturning(status) -> TrackingState.UP_TO_DATE
            else -> TrackingState.COMPLETED
        }

        return TrackingProgress(
            state = state,
            watched = watchedAired,
            aired = airedKeys.size,
        )
    }

    private fun airedEpisodeKeys(
        showId: Int,
        seasons: List<SeasonInfo>,
        loadedEpisodes: List<EpisodeInfo>,
        today: String,
    ): Set<String> {
        val bySeason = mutableMapOf<Int, List<String>>()

        seasons
            .filter { it.number > 0 && isSeasonAired(it, today) }
            .forEach { season ->
                bySeason[season.number] = (1..season.episodeCount).map { number ->
                    episodeKey(showId, season.number, number)
                }
            }

        loadedEpisodes
            .asSequence()
            .filter { it.showId == 0 || it.showId == showId }
            .filter { it.seasonNumber > 0 && isEpisodeAired(it.airDate, today) }
            .groupBy { it.seasonNumber }
            .forEach { (season, episodes) ->
                bySeason[season] = episodes
                    .map { episodeKey(showId, season, it.number) }
                    .distinct()
                    .sorted()
            }

        return bySeason.values.flatten().toSet()
    }
}
