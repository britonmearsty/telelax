package com.example.telelax.data.tmdb

import androidx.compose.ui.graphics.Color
import com.example.telelax.model.CreditPerson
import com.example.telelax.model.EpisodeInfo
import com.example.telelax.model.ExternalIds
import com.example.telelax.model.MediaDetails
import com.example.telelax.model.PersonCredit
import com.example.telelax.model.MediaItem
import com.example.telelax.model.SeasonInfo
import com.example.telelax.model.VideoInfo
import com.google.gson.annotations.SerializedName
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.abs

data class TmdbPagedResponse<T>(
    @SerializedName("page") val page: Int = 1,
    @SerializedName("results") val results: List<T> = emptyList(),
    @SerializedName("total_pages") val totalPages: Int = 0,
    @SerializedName("total_results") val totalResults: Int = 0,
)

data class TmdbMedia(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("media_type") val mediaType: String? = null,
    @SerializedName("title") val title: String? = null,
    @SerializedName("name") val name: String? = null,
    @SerializedName("overview") val overview: String? = null,
    @SerializedName("poster_path") val posterPath: String? = null,
    @SerializedName("profile_path") val profilePath: String? = null,
    @SerializedName("backdrop_path") val backdropPath: String? = null,
    @SerializedName("release_date") val releaseDate: String? = null,
    @SerializedName("first_air_date") val firstAirDate: String? = null,
    @SerializedName("vote_average") val voteAverage: Float = 0f,
    @SerializedName("vote_count") val voteCount: Int = 0,
)

data class TmdbDetail(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("title") val title: String? = null,
    @SerializedName("name") val name: String? = null,
    @SerializedName("original_title") val originalTitle: String? = null,
    @SerializedName("original_name") val originalName: String? = null,
    @SerializedName("original_language") val originalLanguage: String? = null,
    @SerializedName("overview") val overview: String? = null,
    @SerializedName("biography") val biography: String? = null,
    @SerializedName("tagline") val tagline: String? = null,
    @SerializedName("poster_path") val posterPath: String? = null,
    @SerializedName("backdrop_path") val backdropPath: String? = null,
    @SerializedName("profile_path") val profilePath: String? = null,
    @SerializedName("release_date") val releaseDate: String? = null,
    @SerializedName("first_air_date") val firstAirDate: String? = null,
    @SerializedName("vote_average") val voteAverage: Float = 0f,
    @SerializedName("vote_count") val voteCount: Int = 0,
    @SerializedName("popularity") val popularity: Float = 0f,
    @SerializedName("budget") val budget: Long = 0L,
    @SerializedName("revenue") val revenue: Long = 0L,
    @SerializedName("genres") val genres: List<TmdbGenre> = emptyList(),
    @SerializedName("runtime") val runtime: Int? = null,
    @SerializedName("episode_run_time") val episodeRunTime: List<Int> = emptyList(),
    @SerializedName("number_of_seasons") val numberOfSeasons: Int? = null,
    @SerializedName("number_of_episodes") val numberOfEpisodes: Int? = null,
    @SerializedName("seasons") val seasons: List<TmdbSeason> = emptyList(),
    @SerializedName("status") val status: String? = null,
    @SerializedName("belongs_to_collection") val collection: TmdbCollection? = null,
    @SerializedName("credits") val credits: TmdbCredits? = null,
    @SerializedName("recommendations") val recommendations: TmdbPagedResponse<TmdbMedia>? = null,
    @SerializedName("images") val images: TmdbImages? = null,
    @SerializedName("videos") val videos: TmdbVideos? = null,
    @SerializedName("known_for_department") val knownForDepartment: String? = null,
    @SerializedName("birthday") val birthday: String? = null,
    @SerializedName("deathday") val deathday: String? = null,
    @SerializedName("place_of_birth") val placeOfBirth: String? = null,
    @SerializedName("also_known_as") val alsoKnownAs: List<String> = emptyList(),
    @SerializedName("gender") val gender: Int? = null,
    @SerializedName("homepage") val homepage: String? = null,
    @SerializedName("imdb_id") val imdbId: String? = null,
    @SerializedName("external_ids") val externalIds: TmdbExternalIds? = null,
    @SerializedName("combined_credits") val combinedCredits: TmdbCredits? = null,
)

data class TmdbGenre(
    @SerializedName("name") val name: String? = null,
)

data class TmdbCollection(
    @SerializedName("name") val name: String? = null,
    @SerializedName("backdrop_path") val backdropPath: String? = null,
)

data class TmdbCredits(
    @SerializedName("cast") val cast: List<TmdbCreditPerson> = emptyList(),
    @SerializedName("crew") val crew: List<TmdbCreditPerson> = emptyList(),
)

data class TmdbCreditPerson(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("name") val name: String? = null,
    @SerializedName("character") val character: String? = null,
    @SerializedName("job") val job: String? = null,
    @SerializedName("department") val department: String? = null,
    @SerializedName("profile_path") val profilePath: String? = null,
    @SerializedName("media_type") val mediaType: String? = null,
    @SerializedName("title") val title: String? = null,
    @SerializedName("poster_path") val posterPath: String? = null,
    @SerializedName("backdrop_path") val backdropPath: String? = null,
    @SerializedName("release_date") val releaseDate: String? = null,
    @SerializedName("first_air_date") val firstAirDate: String? = null,
    @SerializedName("vote_average") val voteAverage: Float = 0f,
    @SerializedName("episode_count") val episodeCount: Int = 0,
)

data class TmdbImages(
    @SerializedName("logos") val logos: List<TmdbLogo> = emptyList(),
    @SerializedName("profiles") val profiles: List<TmdbImage> = emptyList(),
)

data class TmdbImage(
    @SerializedName("file_path") val filePath: String? = null,
    @SerializedName("iso_639_1") val language: String? = null,
    @SerializedName("vote_average") val voteAverage: Float = 0f,
)

data class TmdbExternalIds(
    @SerializedName("imdb_id") val imdbId: String? = null,
    @SerializedName("facebook_id") val facebookId: String? = null,
    @SerializedName("instagram_id") val instagramId: String? = null,
    @SerializedName("twitter_id") val twitterId: String? = null,
    @SerializedName("wikidata_id") val wikidataId: String? = null,
) {
    fun toExternalIds() = ExternalIds(
        imdbId = imdbId?.takeIf { it.isNotBlank() },
        facebookId = facebookId?.takeIf { it.isNotBlank() },
        instagramId = instagramId?.takeIf { it.isNotBlank() },
        twitterId = twitterId?.takeIf { it.isNotBlank() },
        wikidataId = wikidataId?.takeIf { it.isNotBlank() },
    )
}

data class TmdbVideos(
    @SerializedName("results") val results: List<TmdbVideo> = emptyList(),
)

data class TmdbVideo(
    @SerializedName("id") val id: String? = null,
    @SerializedName("key") val key: String? = null,
    @SerializedName("name") val name: String? = null,
    @SerializedName("site") val site: String? = null,
    @SerializedName("type") val type: String? = null,
    @SerializedName("official") val official: Boolean = false,
) {
    fun toVideoInfo() = VideoInfo(
        id = id.orEmpty(),
        key = key.orEmpty(),
        name = name?.takeIf { it.isNotBlank() } ?: "Untitled video",
        site = site.orEmpty(),
        type = type?.takeIf { it.isNotBlank() } ?: "Other",
        official = official,
    )
}

data class TmdbSeason(
    @SerializedName("season_number") val seasonNumber: Int = 0,
    @SerializedName("name") val name: String? = null,
    @SerializedName("episode_count") val episodeCount: Int = 0,
    @SerializedName("poster_path") val posterPath: String? = null,
    @SerializedName("air_date") val airDate: String? = null,
)

data class TmdbSeasonDetail(
    @SerializedName("episodes") val episodes: List<TmdbEpisode> = emptyList(),
)

data class TmdbEpisode(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("episode_number") val episodeNumber: Int = 0,
    @SerializedName("season_number") val seasonNumber: Int = 0,
    @SerializedName("show_id") val showId: Int = 0,
    @SerializedName("name") val name: String? = null,
    @SerializedName("overview") val overview: String? = null,
    @SerializedName("still_path") val stillPath: String? = null,
    @SerializedName("air_date") val airDate: String? = null,
    @SerializedName("runtime") val runtime: Int? = null,
    @SerializedName("vote_average") val voteAverage: Float = 0f,
    @SerializedName("vote_count") val voteCount: Int = 0,
    @SerializedName("production_code") val productionCode: String? = null,
    @SerializedName("crew") val crew: List<TmdbCreditPerson> = emptyList(),
    @SerializedName("guest_stars") val guestStars: List<TmdbCreditPerson> = emptyList(),
) {
    fun toEpisodeInfo(fallbackShowId: Int = 0) = EpisodeInfo(
        id = id,
        number = episodeNumber,
        name = name?.takeIf { it.isNotBlank() } ?: "Episode $episodeNumber",
        overview = overview?.takeIf { it.isNotBlank() },
        stillUrl = TmdbClient.imageUrl(stillPath, "w780"),
        airDate = airDate?.takeIf { it.isNotBlank() },
        runtime = runtime?.takeIf { it > 0 }?.let { "$it min" },
        rating = voteAverage.takeIf { it > 0f }?.let { String.format(Locale.US, "%.1f", it) },
        voteCount = voteCount.takeIf { it > 0 }?.let { "${String.format(Locale.US, "%,d", it)} votes" },
        seasonNumber = seasonNumber,
        showId = showId.takeIf { it != 0 } ?: fallbackShowId,
        productionCode = productionCode?.takeIf { it.isNotBlank() },
        directors = crew
            .filter { it.job.equals("Director", ignoreCase = true) }
            .mapNotNull { it.name?.takeIf { name -> name.isNotBlank() } }
            .distinct(),
        writers = crew
            .filter { it.job?.contains("Writer", ignoreCase = true) == true || it.job?.contains("Screenplay", ignoreCase = true) == true }
            .mapNotNull { it.name?.takeIf { name -> name.isNotBlank() } }
            .distinct(),
        guestStars = guestStars
            .asSequence()
            .filter { !it.name.isNullOrBlank() }
            .map { person ->
                CreditPerson(
                    id = person.id,
                    name = person.name.orEmpty(),
                    role = person.character?.takeIf { it.isNotBlank() },
                    profileUrl = TmdbClient.imageUrl(person.profilePath, "w185"),
                )
            }
            .toList(),
        crew = crew
            .asSequence()
            .filter { !it.name.isNullOrBlank() }
            .map { person ->
                CreditPerson(
                    id = person.id,
                    name = person.name.orEmpty(),
                    role = person.job?.takeIf { it.isNotBlank() }
                        ?: person.department?.takeIf { it.isNotBlank() },
                    profileUrl = TmdbClient.imageUrl(person.profilePath, "w185"),
                )
            }
            .toList(),
    )
}

data class TmdbLogo(
    @SerializedName("file_path") val filePath: String? = null,
    @SerializedName("iso_639_1") val language: String? = null,
)

private val posterGradients = listOf(
    listOf(Color(0xFF33345E), Color(0xFF101228)),
    listOf(Color(0xFF5A2A12), Color(0xFF1A0F08)),
    listOf(Color(0xFF5A4315), Color(0xFF1A1405)),
    listOf(Color(0xFF173F3B), Color(0xFF071615)),
    listOf(Color(0xFF3A1B38), Color(0xFF120912)),
    listOf(Color(0xFF27401C), Color(0xFF0B1208)),
)

private val writerJobs = setOf("writer", "screenplay", "story", "novel", "teleplay", "script")

fun TmdbMedia.toMediaItem(): MediaItem {
    val kind = mediaKind(mediaType, title, name)
    val displayTitle = displayTitle(title, name)
    val score = formattedScore(voteAverage)
    val meta = listOfNotNull(yearFrom(releaseDate ?: firstAirDate), kind)
        .joinToString(" · ")

    // Trending/search can contain the same numeric ID across media types.
    val kindOffset = kindOffset(kind)

    return MediaItem(
        id = id * 10 + kindOffset,
        title = displayTitle,
        meta = meta,
        score = score,
        gradient = gradientFor(id),
        posterUrl = TmdbClient.imageUrl(
            path = posterPath ?: profilePath,
            size = if (kind == "Person") "w185" else "w500",
        ),
        backdropUrl = TmdbClient.imageUrl(backdropPath, "w780"),
        kind = kind,
        overview = overview.orEmpty(),
        tmdbId = id,
        releaseDate = releaseDate ?: firstAirDate,
    )
}

fun TmdbDetail.toMediaItem(base: MediaItem): MediaItem {
    val kind = base.kind
    val detailTitle = if (kind == "Movie") title else name

    return base.copy(
        title = detailTitle.takeIf { !it.isNullOrBlank() } ?: base.title,
        meta = if (kind == "Person") {
            base.meta
        } else {
            listOfNotNull(yearFrom(releaseDate ?: firstAirDate), kind).joinToString(" · ")
        },
        score = if (kind == "Person") "–" else formattedScore(voteAverage),
        posterUrl = TmdbClient.imageUrl(
            path = posterPath ?: profilePath,
            size = if (kind == "Person") "w342" else "w500",
        ) ?: base.posterUrl,
        backdropUrl = TmdbClient.imageUrl(backdropPath, "w780") ?: base.backdropUrl,
        overview = (if (kind == "Person") biography else overview)
            ?.takeIf { it.isNotBlank() }
            ?: base.overview,
        releaseDate = (releaseDate ?: firstAirDate)?.takeIf { it.isNotBlank() } ?: base.releaseDate,
    )
}

fun CreditPerson.toPersonMediaItem(): MediaItem {
    val kind = "Person"
    return MediaItem(
        id = id * 10 + kindOffset(kind),
        title = name,
        meta = role?.takeIf { it.isNotBlank() } ?: "Person",
        score = "–",
        gradient = gradientFor(id),
        posterUrl = profileUrl?.replace("/w185/", "/w342/"),
        kind = kind,
        tmdbId = id,
    )
}

fun TmdbDetail.toMediaDetails(): MediaDetails {
    val credits = credits ?: TmdbCredits()
    val isPerson = !profilePath.isNullOrBlank() ||
        !knownForDepartment.isNullOrBlank() ||
        alsoKnownAs.isNotEmpty() ||
        !birthday.isNullOrBlank()
    val personCreditSources = listOf(credits, combinedCredits ?: TmdbCredits())
    val resolvedExternalIds = externalIds?.toExternalIds()
    val resolvedImdbId = resolvedExternalIds?.imdbId ?: imdbId?.takeIf { it.isNotBlank() }

    return MediaDetails(
        backdropUrl = TmdbClient.imageUrl(backdropPath ?: posterPath ?: profilePath, "w780"),
        logoUrl = preferredLogoUrl(images?.logos.orEmpty()),
        tagline = tagline?.takeIf { it.isNotBlank() },
        overview = (if (isPerson) biography else overview)?.takeIf { it.isNotBlank() },
        releaseDate = formatReleaseDate(releaseDate ?: firstAirDate),
        genres = genres.mapNotNull { it.name?.takeIf { name -> name.isNotBlank() } },
        runtime = runtime?.let(::formatRuntime)
            ?: episodeRunTime.firstOrNull()?.let(::formatRuntime),
        status = status?.takeIf { it.isNotBlank() },
        seasons = numberOfSeasons?.let { count ->
            "$count ${if (count == 1) "season" else "seasons"}"
        },
        episodes = numberOfEpisodes?.let { count ->
            "$count ${if (count == 1) "episode" else "episodes"}"
        },
        seasonSummaries = seasons
            .asSequence()
            .filter { it.seasonNumber > 0 }
            .sortedBy { it.seasonNumber }
            .map { season ->
                SeasonInfo(
                    number = season.seasonNumber,
                    name = season.name?.takeIf { it.isNotBlank() }
                        ?: "Season ${season.seasonNumber}",
                    episodeCount = season.episodeCount,
                    posterUrl = TmdbClient.imageUrl(season.posterPath, "w342"),
                    year = yearFrom(season.airDate),
                    airDate = season.airDate?.takeIf { it.isNotBlank() },
                )
            }
            .toList(),
        videos = videos?.results.orEmpty()
            .asSequence()
            .filter { it.site.equals("YouTube", ignoreCase = true) && !it.key.isNullOrBlank() }
            .map(TmdbVideo::toVideoInfo)
            .toList(),
        language = originalLanguage?.takeIf { it.isNotBlank() }?.uppercase(Locale.US),
        originalTitle = (originalTitle ?: originalName)?.takeIf { it.isNotBlank() },
        voteCount = voteCount.takeIf { it > 0 }?.let { count ->
            "${String.format(Locale.US, "%,d", count)} votes"
        },
        popularity = popularity.takeIf { it > 0f }?.let { value ->
            String.format(Locale.US, "%.0f", value)
        },
        budget = formatMoney(budget),
        revenue = formatMoney(revenue),
        directors = namesFor(credits.crew) { job -> job.equals("Director", ignoreCase = true) },
        writers = namesFor(credits.crew) { job -> writerJobs.contains(job.lowercase(Locale.US)) },
        cast = credits.cast.toCreditPeople(useCharacter = true).take(12),
        crew = credits.crew.toCreditPeople(useCharacter = false).take(12),
        franchise = collection?.name?.takeIf { it.isNotBlank() },
        franchiseBackdropUrl = TmdbClient.imageUrl(collection?.backdropPath, "w780"),
        knownFor = knownForDepartment?.takeIf { it.isNotBlank() },
        birthday = birthday?.takeIf { it.isNotBlank() },
        deathday = deathday?.takeIf { it.isNotBlank() },
        placeOfBirth = placeOfBirth?.takeIf { it.isNotBlank() },
        alsoKnownAs = alsoKnownAs
            .mapNotNull { it.takeIf { name -> name.isNotBlank() } }
            .distinct()
            .take(20),
        gender = formatGender(gender),
        homepage = homepage?.takeIf { it.isNotBlank() },
        externalIds = if (isPerson) {
            (resolvedExternalIds ?: ExternalIds()).copy(imdbId = resolvedImdbId)
        } else {
            null
        },
        profileImages = images?.profiles.orEmpty()
            .asSequence()
            .mapNotNull { TmdbClient.imageUrl(it.filePath, "w342") }
            .distinct()
            .take(20)
            .toList(),
        personCredits = if (isPerson) {
            personCreditSources.asSequence()
                .flatMap { source ->
                    source.cast.mapNotNull { it.toPersonCredit("Acting") } +
                        source.crew.mapNotNull { it.toPersonCredit("Crew") }
                }
                .distinctBy { "${it.media.id}|${it.role}|${it.category}|${it.department.orEmpty()}" }
                .toList()
        } else {
            emptyList()
        },
        similar = recommendations?.results.orEmpty().map(TmdbMedia::toMediaItem).take(20),
    )
}

private fun formatGender(gender: Int?): String? = when (gender) {
    1 -> "Female"
    2 -> "Male"
    3 -> "Non-binary"
    else -> null
}

private fun TmdbCreditPerson.toPersonCredit(category: String): PersonCredit? {
    if (id <= 0) return null
    val kind = mediaKind(mediaType, title, name)
    val displayTitle = displayTitle(title, name)
    val role = if (category == "Acting") {
        character?.takeIf { it.isNotBlank() }
    } else {
        job?.takeIf { it.isNotBlank() }
            ?: department?.takeIf { it.isNotBlank() }
    } ?: return null

    return PersonCredit(
        media = MediaItem(
            id = id * 10 + kindOffset(kind),
            title = displayTitle,
            meta = listOfNotNull(yearFrom(releaseDate ?: firstAirDate), kind)
                .joinToString(" · "),
            score = formattedScore(voteAverage),
            gradient = gradientFor(id),
            posterUrl = TmdbClient.imageUrl(posterPath ?: backdropPath, "w342"),
            backdropUrl = TmdbClient.imageUrl(backdropPath, "w780"),
            kind = kind,
            tmdbId = id,
        ),
        role = role,
        category = category,
        department = inferCreditDepartment(department, job),
    )
}

private fun inferCreditDepartment(department: String?, job: String?): String? {
    department?.takeIf { it.isNotBlank() }?.let { return it }
    val value = job?.lowercase(Locale.US) ?: return null
    return when {
        value.contains("director") -> "Directing"
        value.contains("writer") || value.contains("screenplay") ||
            value.contains("story") || value.contains("teleplay") -> "Writing"
        value.contains("producer") -> "Production"
        value.contains("editor") -> "Editing"
        value.contains("cinematograph") || value.contains("camera") -> "Camera"
        value.contains("music") || value.contains("sound") -> "Sound"
        else -> "Crew"
    }
}

private fun mediaKind(mediaType: String?, title: String?, name: String?): String = when (mediaType) {
    "movie" -> "Movie"
    "tv" -> "TV"
    "person" -> "Person"
    else -> if (title.isNullOrBlank() && !name.isNullOrBlank()) "TV" else "Movie"
}

private fun displayTitle(title: String?, name: String?): String =
    title?.takeIf { it.isNotBlank() }
        ?: name?.takeIf { it.isNotBlank() }
        ?: "Untitled"

private fun formattedScore(voteAverage: Float): String =
    if (voteAverage > 0f) String.format(Locale.US, "%.1f", voteAverage) else "–"

private fun yearFrom(date: String?): String? =
    date?.take(4)?.takeIf { it.length == 4 && it.all(Char::isDigit) }

private fun preferredLogoUrl(logos: List<TmdbLogo>): String? {
    val candidates = logos.filter { !it.filePath.isNullOrBlank() }
    val preferred = candidates.firstOrNull { logo ->
        logo.language.isNullOrBlank() || logo.language.equals("en", ignoreCase = true)
    } ?: candidates.firstOrNull()
    return TmdbClient.imageUrl(preferred?.filePath, "w500")
}

private fun kindOffset(kind: String): Int = when (kind) {
    "Movie" -> 0
    "TV" -> 1
    else -> 2
}

private fun gradientFor(id: Int): List<Color> =
    posterGradients[abs(id) % posterGradients.size]

private fun formatRuntime(minutes: Int): String? {
    if (minutes <= 0) return null
    val hours = minutes / 60
    val remainingMinutes = minutes % 60
    return when {
        hours > 0 && remainingMinutes > 0 -> "${hours}h ${remainingMinutes}m"
        hours > 0 -> "${hours}h"
        else -> "${remainingMinutes}m"
    }
}

private fun formatReleaseDate(date: String?): String? {
    val value = date?.takeIf { it.isNotBlank() } ?: return null
    return try {
        val parsed = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(value) ?: return value
        SimpleDateFormat("MMM d, yyyy", Locale.US).format(parsed)
    } catch (_: Exception) {
        value
    }
}

private fun formatMoney(amount: Long): String? =
    amount.takeIf { it > 0 }?.let { "$" + String.format(Locale.US, "%,d", it) }

private fun namesFor(
    people: List<TmdbCreditPerson>,
    jobMatches: (String) -> Boolean,
): List<String> = people
    .mapNotNull { person ->
        val job = person.job?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
        if (jobMatches(job)) person.name?.takeIf { it.isNotBlank() } else null
    }
    .distinct()

private fun List<TmdbCreditPerson>.toCreditPeople(
    useCharacter: Boolean,
): List<CreditPerson> = asSequence()
    .mapNotNull { person ->
        val name = person.name?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
        val role = if (useCharacter) {
            person.character?.takeIf { it.isNotBlank() }
        } else {
            person.job?.takeIf { it.isNotBlank() }
                ?: person.department?.takeIf { it.isNotBlank() }
        }
        CreditPerson(
            id = person.id,
            name = name,
            role = role,
            profileUrl = TmdbClient.imageUrl(person.profilePath, "w185"),
        )
    }
    .distinctBy { "${it.name}|${it.role.orEmpty()}" }
    .toList()
