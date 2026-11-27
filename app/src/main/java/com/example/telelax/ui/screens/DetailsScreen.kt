package com.example.telelax.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.telelax.data.LibraryFlags
import com.example.telelax.data.TrackingProgress
import com.example.telelax.data.TrackingState
import com.example.telelax.model.CreditPerson
import com.example.telelax.model.EpisodeInfo
import com.example.telelax.model.MediaDetails
import com.example.telelax.model.MediaItem
import com.example.telelax.model.SeasonInfo
import com.example.telelax.model.VideoInfo
import com.example.telelax.ui.DetailsUiState
import com.example.telelax.ui.components.CatalogShelf
import com.example.telelax.ui.components.PosterImage
import com.example.telelax.ui.theme.AmoledBackground
import com.example.telelax.ui.theme.AmoledDivider
import com.example.telelax.ui.theme.AmoledSurface
import com.example.telelax.ui.theme.AmoledSurfaceHigh
import com.example.telelax.ui.theme.AmoledTextPrimary
import com.example.telelax.ui.theme.AmoledTextSecondary
import com.example.telelax.ui.theme.TraktRed
import com.example.telelax.ui.theme.TrackCompleted
import com.example.telelax.ui.theme.TrackUpToDate
import com.example.telelax.ui.theme.TrackWatching

internal const val SYNOPSIS_PREVIEW_CHARS = 220

@Composable
fun DetailsScreen(
    state: DetailsUiState,
    flags: LibraryFlags,
    tracking: TrackingProgress,
    onTrackToggle: () -> Unit,
    onWatchlistToggle: () -> Unit,
    onFavoriteToggle: () -> Unit,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onItemClick: (MediaItem) -> Unit,
    onSeasonClick: (Int) -> Unit,
    onEpisodeClick: (EpisodeInfo) -> Unit,
    onPersonClick: (CreditPerson) -> Unit,
    modifier: Modifier = Modifier,
) {
    val media = state.media ?: return
    val details = state.details
    val scrollState = rememberScrollState()
    val screenHeight = LocalConfiguration.current.screenHeightDp.dp
    val backgroundUrl = media.posterUrl

    LaunchedEffect(media.tmdbId) {
        scrollState.scrollTo(0)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .background(Color.Black),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.Black),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(screenHeight + 120.dp)
                    .graphicsLayer {
                        compositingStrategy = CompositingStrategy.Offscreen
                    },
            ) {
                if (!backgroundUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = backgroundUrl,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                scaleX = 1.12f
                                scaleY = 1.18f
                            }
                            .blur(42.dp)
                            .clip(RectangleShape)
                            .alpha(0.55f),
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.12f),
                                    Color.Black.copy(alpha = 0.45f),
                                    Color.Black.copy(alpha = 0.78f),
                                    Color.Black.copy(alpha = 0.94f),
                                    AmoledBackground,
                                ),
                            ),
                        ),
                )
            }

            Column(modifier = Modifier.fillMaxWidth()) {
                DetailsHero(media = media, onBack = onBack)

            TitleHeader(
                title = media.title,
                logoUrl = details?.logoUrl,
                genres = details?.genres.orEmpty(),
                facts = listOfNotNull(
                    details?.releaseDate?.takeIf { it.isNotBlank() },
                    details?.runtime?.takeIf { it.isNotBlank() },
                    media.score.takeIf { it != "–" }?.let { "★ $it" },
                ),
            )

            ActionRow(
                state = tracking.state,
                progress = tracking.caption,
                watchlisted = flags.watchlisted,
                favorite = flags.favorite,
                onTrackClick = onTrackToggle,
                onWatchlistClick = onWatchlistToggle,
                onFavoriteClick = onFavoriteToggle,
            )

            InfoSection(details = details)

            if (state.isLoading && details == null) {
                DetailsSkeleton(isTv = media.kind == "TV")
            }

            if (state.error != null && details == null) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = state.error.orEmpty(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = TraktRed,
                        textAlign = TextAlign.Center,
                    )
                    TextButton(onClick = onRetry) {
                        Text("Retry", color = TraktRed)
                    }
                }
            }

            if (details != null) {
                SynopsisSection(
                    kind = media.kind,
                    tagline = details.tagline,
                    overview = details.overview ?: media.overview,
                )

                PeopleShelf(
                    cast = details.cast,
                    crew = details.crew,
                    onPersonClick = onPersonClick,
                )
                SeasonsShelf(
                    seasons = details.seasonSummaries,
                    selectedSeason = state.selectedSeason,
                    episodes = state.episodes,
                    episodesLoading = state.episodesLoading,
                    onSeasonClick = onSeasonClick,
                    onEpisodeClick = onEpisodeClick,
                )
                VideosShelf(videos = details.videos)

                DetailsTable(details = details)
                FranchiseCard(details = details)

                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp)) {
                    CatalogShelf(
                        title = "More like this",
                        items = details.similar,
                        isLoading = false,
                        error = null,
                        onRetry = onRetry,
                        onItemClick = onItemClick,
                    )
                }
            }

                Spacer(Modifier.height(40.dp))
            }
        }
    }
}

@Composable
private fun DetailsHero(
    media: MediaItem,
    onBack: () -> Unit,
) {
    val screenWidth = LocalConfiguration.current.screenWidthDp.dp
    val posterWidth = minOf(screenWidth - 56.dp, 350.dp)
    val posterHeight = posterWidth * 1.5f
    val heroTopPadding = 72.dp
    val heroBottomGap = 16.dp

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(posterHeight + heroTopPadding + heroBottomGap),
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .statusBarsPadding()
                .padding(start = 8.dp, top = 4.dp),
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = Color.White,
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = heroTopPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            PosterImage(
                item = media,
                modifier = Modifier.size(width = posterWidth, height = posterHeight),
                cornerRadius = 8.dp,
            )
        }
    }
}

@Composable
private fun TitleHeader(
    title: String,
    logoUrl: String?,
    genres: List<String>,
    facts: List<String>,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        val logo = logoUrl?.takeIf { it.isNotBlank() }
        if (!logo.isNullOrBlank()) {
            AsyncImage(
                model = logo,
                contentDescription = title,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .height(72.dp)
                    .widthIn(max = 320.dp),
            )
        } else {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = AmoledTextPrimary,
                textAlign = TextAlign.Center,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.height(8.dp))
        val genreLine = genres.joinToString(" · ")
        if (genreLine.isNotBlank()) {
            Text(
                text = genreLine,
                style = MaterialTheme.typography.labelMedium,
                color = AmoledTextSecondary,
                textAlign = TextAlign.Center,
            )
        }
        val factLine = facts.joinToString(" · ")
        if (factLine.isNotBlank()) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = factLine,
                style = MaterialTheme.typography.labelMedium,
                color = AmoledTextSecondary,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
internal fun ActionRow(
    state: TrackingState,
    progress: String? = null,
    watchlisted: Boolean,
    favorite: Boolean,
    onTrackClick: () -> Unit,
    onWatchlistClick: () -> Unit,
    onFavoriteClick: () -> Unit,
) {
    val trackLook = when (state) {
        TrackingState.NONE -> Triple("Track", Icons.Filled.Add, TraktRed)
        TrackingState.WATCHING -> Triple("Watching", Icons.Filled.PlayArrow, TrackWatching)
        TrackingState.UP_TO_DATE -> Triple("Up to date", Icons.Filled.DateRange, TrackUpToDate)
        TrackingState.COMPLETED -> Triple("Completed", Icons.Filled.CheckCircle, TrackCompleted)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Button(
            onClick = onTrackClick,
            modifier = Modifier
                .width(156.dp)
                .height(if (progress.isNullOrBlank()) 48.dp else 56.dp),
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(
                containerColor = trackLook.third,
                contentColor = Color.White,
            ),
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = trackLook.second,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(text = trackLook.first, style = MaterialTheme.typography.bodyLarge)
                }
                if (!progress.isNullOrBlank()) {
                    Text(
                        text = progress,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.78f),
                    )
                }
            }
        }
        Spacer(Modifier.width(8.dp))
        CircleToggle(
            active = watchlisted,
            activeIcon = Icons.Filled.Check,
            inactiveIcon = Icons.Filled.Add,
            description = if (watchlisted) "Remove from watchlist" else "Add to watchlist",
            onClick = onWatchlistClick,
        )
        Spacer(Modifier.width(8.dp))
        CircleToggle(
            active = favorite,
            activeIcon = Icons.Filled.Favorite,
            inactiveIcon = Icons.Filled.FavoriteBorder,
            description = if (favorite) "Remove favorite" else "Add favorite",
            onClick = onFavoriteClick,
        )
    }
}

@Composable
internal fun CircleToggle(
    active: Boolean,
    activeIcon: ImageVector,
    inactiveIcon: ImageVector,
    description: String,
    onClick: () -> Unit,
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(if (active) TraktRed.copy(alpha = 0.20f) else AmoledSurfaceHigh),
    ) {
        Icon(
            imageVector = if (active) activeIcon else inactiveIcon,
            contentDescription = description,
            tint = if (active) TraktRed else Color.White,
        )
    }
}

@Composable
private fun InfoSection(details: MediaDetails?) {
    val facts = listOfNotNull(
        details?.directors
            ?.takeIf { it.isNotEmpty() }
            ?.let { "Directors" to it.joinToString(", ") },
        details?.writers
            ?.takeIf { it.isNotEmpty() }
            ?.let { "Writers" to it.joinToString(", ") },
    )
    if (facts.isEmpty()) return

    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
        SectionTitle("Information")
        Spacer(Modifier.height(8.dp))
        facts.forEachIndexed { index, (label, value) ->
            DetailFact(label, value)
            if (index != facts.lastIndex) {
                Hairline(Modifier.padding(vertical = 4.dp))
            }
        }
    }
}

@Composable
internal fun DetailsSkeleton(isTv: Boolean) {
    val transition = rememberInfiniteTransition(label = "details-loading")
    val pulse by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.70f,
        animationSpec = infiniteRepeatable(
            animation = tween(900),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "skeleton-pulse",
    )

    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
        SkeletonHeading("Information")
        Spacer(Modifier.height(10.dp))
        repeat(2) {
            SkeletonBar(modifier = Modifier.fillMaxWidth(), height = 12.dp, pulse = pulse)
            Spacer(Modifier.height(8.dp))
        }

        Spacer(Modifier.height(24.dp))
        SkeletonHeading("Synopsis")
        Spacer(Modifier.height(10.dp))
        repeat(3) { index ->
            SkeletonBar(
                modifier = Modifier.fillMaxWidth(
                    fraction = when (index) {
                        2 -> 0.62f
                        else -> 1f
                    },
                ),
                height = 12.dp,
                pulse = pulse,
            )
            Spacer(Modifier.height(8.dp))
        }

        Spacer(Modifier.height(16.dp))
        SkeletonHeading("Cast")
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            repeat(4) {
                SkeletonPortrait(pulse = pulse)
            }
        }

        if (isTv) {
            Spacer(Modifier.height(24.dp))
            SkeletonHeading("Seasons")
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                repeat(4) {
                    SkeletonPortrait(pulse = pulse)
                }
            }
        }

        Spacer(Modifier.height(24.dp))
        SkeletonHeading("Videos")
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            repeat(2) {
                Box(
                    modifier = Modifier
                        .width(260.dp)
                        .aspectRatio(16f / 9f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(AmoledSurfaceHigh.copy(alpha = pulse)),
                )
            }
        }

        Spacer(Modifier.height(24.dp))
        SkeletonHeading("Details")
        Spacer(Modifier.height(10.dp))
        repeat(4) {
            SkeletonBar(modifier = Modifier.fillMaxWidth(), height = 12.dp, pulse = pulse)
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
internal fun SkeletonHeading(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = AmoledTextPrimary,
    )
}

@Composable
internal fun SkeletonBar(
    modifier: Modifier = Modifier,
    height: Dp = 12.dp,
    pulse: Float,
) {
    Box(
        modifier = modifier
            .height(height)
            .clip(RoundedCornerShape(6.dp))
            .background(AmoledSurfaceHigh.copy(alpha = pulse)),
    )
}

@Composable
internal fun SkeletonPortrait(pulse: Float, width: Dp = 112.dp) {
    Column(modifier = Modifier.width(width)) {
        SkeletonBar(
            modifier = Modifier.fillMaxWidth(),
            height = 168.dp,
            pulse = pulse,
        )
        Spacer(Modifier.height(8.dp))
        SkeletonBar(modifier = Modifier.fillMaxWidth(0.9f), height = 10.dp, pulse = pulse)
        Spacer(Modifier.height(4.dp))
        SkeletonBar(modifier = Modifier.fillMaxWidth(0.6f), height = 8.dp, pulse = pulse)
    }
}

@Composable
internal fun SynopsisSection(
    kind: String,
    tagline: String?,
    overview: String,
) {
    var expanded by rememberSaveable(overview) { mutableStateOf(false) }
    val text = overview.takeIf { it.isNotBlank() } ?: "No description available."

    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
        SectionTitle(if (kind == "Person") "Biography" else "Synopsis")
        Spacer(Modifier.height(8.dp))
        if (!tagline.isNullOrBlank()) {
            Text(
                text = "“$tagline”",
                style = MaterialTheme.typography.bodyLarge,
                color = AmoledTextSecondary,
                fontStyle = FontStyle.Italic,
            )
            Spacer(Modifier.height(12.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = AmoledTextSecondary,
            maxLines = if (expanded) Int.MAX_VALUE else 4,
            overflow = TextOverflow.Ellipsis,
        )
        if (text.length > SYNOPSIS_PREVIEW_CHARS) {
            TextButton(
                onClick = { expanded = !expanded },
                contentPadding = PaddingValues(horizontal = 0.dp, vertical = 4.dp),
            ) {
                Text(
                    text = if (expanded) "View less" else "View more",
                    style = MaterialTheme.typography.labelMedium,
                    color = TraktRed,
                )
            }
        }
    }
}

@Composable
private fun PeopleShelf(
    cast: List<CreditPerson>,
    crew: List<CreditPerson>,
    onPersonClick: (CreditPerson) -> Unit,
) {
    if (cast.isEmpty() && crew.isEmpty()) return

    var selectedTab by rememberSaveable { mutableStateOf(0) }
    var menuExpanded by remember { mutableStateOf(false) }
    val people = if (selectedTab == 0) cast else crew
    val selectedLabel = if (selectedTab == 0) "Cast" else "Crew"

    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box {
                TextButton(onClick = { menuExpanded = true }) {
                    Text(
                        text = selectedLabel,
                        style = MaterialTheme.typography.titleMedium,
                        color = AmoledTextPrimary,
                    )
                    Spacer(Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Filled.KeyboardArrowDown,
                        contentDescription = "Switch between cast and crew",
                        tint = AmoledTextSecondary,
                    )
                }
                AmoledDropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                ) {
                    listOf("Cast", "Crew").forEachIndexed { index, label ->
                        DropdownMenuItem(
                            text = { Text(label) },
                            onClick = {
                                selectedTab = index
                                menuExpanded = false
                            },
                        )
                    }
                }
            }
            Spacer(Modifier.weight(1f))
            Text(
                text = "${people.size}",
                style = MaterialTheme.typography.labelMedium,
                color = AmoledTextSecondary,
            )
        }
        Spacer(Modifier.height(12.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(
                items = people,
                key = { "${it.id}|${it.name}|${it.role.orEmpty()}" },
            ) { person ->
                CreditCard(
                    person = person,
                    onClick = { onPersonClick(person) },
                )
            }
        }
    }
}

@Composable
internal fun CreditCard(person: CreditPerson, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .width(112.dp)
            .clickable(onClick = onClick),
    ) {
        Box(
            modifier = Modifier
                .size(width = 112.dp, height = 168.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(AmoledSurfaceHigh)
                .border(
                    0.5.dp,
                    Color.White.copy(alpha = 0.10f),
                    RoundedCornerShape(8.dp),
                ),
            contentAlignment = Alignment.Center,
        ) {
            val profileUrl = person.profileUrl
            if (!profileUrl.isNullOrBlank()) {
                AsyncImage(
                    model = profileUrl,
                    contentDescription = person.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Text(
                    text = person.name.firstOrNull()?.uppercaseChar()?.toString().orEmpty(),
                    style = MaterialTheme.typography.headlineSmall,
                    color = AmoledTextSecondary,
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Column(
            modifier = Modifier.fillMaxWidth().height(62.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = person.name,
                style = MaterialTheme.typography.bodySmall,
                color = AmoledTextPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = person.role.orEmpty(),
                style = MaterialTheme.typography.labelSmall,
                color = AmoledTextSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun SeasonsShelf(
    seasons: List<SeasonInfo>,
    selectedSeason: Int?,
    episodes: List<EpisodeInfo>,
    episodesLoading: Boolean,
    onSeasonClick: (Int) -> Unit,
    onEpisodeClick: (EpisodeInfo) -> Unit,
) {
    if (seasons.isEmpty()) return

    var showPosters by rememberSaveable { mutableStateOf(true) }

    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SectionTitle("Seasons")
            Spacer(Modifier.weight(1f))
            Text(
                text = "${seasons.size}",
                style = MaterialTheme.typography.labelMedium,
                color = AmoledTextSecondary,
            )
            Spacer(Modifier.width(12.dp))
            TextButton(
                onClick = { showPosters = !showPosters },
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
            ) {
                Text(
                    text = if (showPosters) "List view" else "Poster view",
                    style = MaterialTheme.typography.labelMedium,
                    color = AmoledTextSecondary,
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(seasons, key = { it.number }) { season ->
                if (showPosters) {
                    SeasonCard(
                        season = season,
                        selected = season.number == selectedSeason,
                        onClick = { onSeasonClick(season.number) },
                    )
                } else {
                    SeasonTextChip(
                        season = season,
                        selected = season.number == selectedSeason,
                        onClick = { onSeasonClick(season.number) },
                    )
                }
            }
        }

        Spacer(Modifier.height(20.dp))
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SectionTitle("Episodes")
            Spacer(Modifier.weight(1f))
            val label = seasons.firstOrNull { it.number == selectedSeason }?.name
                ?: (selectedSeason?.let { "Season $it" } ?: "")
            if (label.isNotBlank()) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = AmoledTextSecondary,
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        if (episodesLoading) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                repeat(3) {
                    SkeletonEpisodeCard()
                }
            }
        } else if (episodes.isEmpty()) {
            Text(
                text = "No episodes available.",
                style = MaterialTheme.typography.bodySmall,
                color = AmoledTextSecondary,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        } else {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(episodes, key = { it.number }) { episode ->
                    EpisodeCard(episode = episode, onClick = { onEpisodeClick(episode) })
                }
            }
        }
    }
}

@Composable
private fun SeasonCard(
    season: SeasonInfo,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val borderColor = if (selected) TraktRed else Color.White.copy(alpha = 0.10f)
    Column(
        modifier = Modifier
            .width(112.dp)
            .clickable(onClick = onClick),
    ) {
        Box(
            modifier = Modifier
                .size(width = 112.dp, height = 168.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(AmoledSurfaceHigh)
                .border(if (selected) 2.dp else 0.5.dp, borderColor, RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center,
        ) {
            val posterUrl = season.posterUrl
            if (!posterUrl.isNullOrBlank()) {
                AsyncImage(
                    model = posterUrl,
                    contentDescription = season.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Text(
                    text = season.number.toString(),
                    style = MaterialTheme.typography.headlineLarge,
                    color = if (selected) TraktRed else AmoledTextSecondary,
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        val subtitle = listOfNotNull(
            season.year,
            if (season.episodeCount > 0) {
                "${season.episodeCount} ${if (season.episodeCount == 1) "episode" else "episodes"}"
            } else null,
        ).joinToString(" · ")
        Column(
            modifier = Modifier.fillMaxWidth().height(62.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = season.name,
                style = MaterialTheme.typography.bodySmall,
                color = if (selected) AmoledTextPrimary else AmoledTextSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = AmoledTextSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun SeasonTextChip(
    season: SeasonInfo,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(if (selected) TraktRed.copy(alpha = 0.15f) else AmoledSurfaceHigh)
            .border(
                0.5.dp,
                if (selected) TraktRed else Color.White.copy(alpha = 0.10f),
                RoundedCornerShape(6.dp),
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "Season ${season.number}",
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) TraktRed else AmoledTextPrimary,
            maxLines = 1,
        )
    }
}

@Composable
private fun EpisodeCard(episode: EpisodeInfo, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .width(300.dp)
            .aspectRatio(16f / 9f)
            .clip(RoundedCornerShape(8.dp))
            .background(AmoledSurfaceHigh)
            .border(0.5.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(8.dp))
            .clickable(onClick = onClick),
    ) {
        val stillUrl = episode.stillUrl
        if (!stillUrl.isNullOrBlank()) {
            AsyncImage(
                model = stillUrl,
                contentDescription = episode.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Text(
                text = episode.number.toString(),
                style = MaterialTheme.typography.headlineMedium,
                color = AmoledTextSecondary,
                modifier = Modifier.align(Alignment.Center),
            )
        }
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .fillMaxHeight(0.55f)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.88f),
                        ),
                    ),
                ),
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(10.dp),
        ) {
            Box(modifier = Modifier.fillMaxWidth().height(14.dp)) {
                Text(
                    text = "EPISODE ${episode.number}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.72f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.height(2.dp))
            Box(modifier = Modifier.fillMaxWidth().height(18.dp)) {
                Text(
                    text = episode.name,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Box(modifier = Modifier.fillMaxWidth().height(14.dp)) {
                val meta = listOfNotNull(
                    episode.runtime,
                    episode.rating?.let { "★ $it" },
                ).joinToString(" · ")
                Text(
                    text = meta,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.65f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun SkeletonEpisodeCard() {
    Box(
        modifier = Modifier
            .width(300.dp)
            .aspectRatio(16f / 9f)
            .clip(RoundedCornerShape(8.dp))
            .background(AmoledSurfaceHigh.copy(alpha = 0.5f))
            .border(0.5.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(8.dp)),
    )
}

@Composable
private fun VideosShelf(videos: List<VideoInfo>) {
    if (videos.isEmpty()) return

    var selectedType by rememberSaveable { mutableStateOf("All") }
    var menuExpanded by remember { mutableStateOf(false) }
    val types = remember(videos) {
        listOf("All") + videos.map { it.type }.distinct().sorted()
    }
    val visible = if (selectedType == "All") videos else videos.filter { it.type == selectedType }
    if (visible.isEmpty()) return

    val context = LocalContext.current

    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SectionTitle("Videos")
            Spacer(Modifier.width(8.dp))
            Box {
                TextButton(
                    onClick = { menuExpanded = true },
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                ) {
                    Text(
                        text = selectedType,
                        style = MaterialTheme.typography.labelMedium,
                        color = TraktRed,
                    )
                    Spacer(Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Filled.KeyboardArrowDown,
                        contentDescription = "Filter videos by type",
                        tint = AmoledTextSecondary,
                        modifier = Modifier.size(16.dp),
                    )
                }
                AmoledDropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                ) {
                    types.forEach { type ->
                        DropdownMenuItem(
                            text = { Text(type) },
                            onClick = {
                                selectedType = type
                                menuExpanded = false
                            },
                        )
                    }
                }
            }
            Spacer(Modifier.weight(1f))
            Text(
                text = "${visible.size}",
                style = MaterialTheme.typography.labelMedium,
                color = AmoledTextSecondary,
            )
        }
        Spacer(Modifier.height(12.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(visible, key = { it.id + it.key }) { video ->
                VideoCard(
                    video = video,
                    onClick = {
                        runCatching {
                            context.startActivity(
                                Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/watch?v=${video.key}")),
                            )
                        }
                    },
                )
            }
        }
    }
}

@Composable
private fun VideoCard(video: VideoInfo, onClick: () -> Unit) {
    Column(modifier = Modifier.width(260.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(8.dp))
                .background(AmoledSurfaceHigh)
                .border(0.5.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(8.dp))
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            AsyncImage(
                model = "https://img.youtube.com/vi/${video.key}/hqdefault.jpg",
                contentDescription = video.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.55f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = "Play",
                    tint = Color.White,
                    modifier = Modifier.size(26.dp),
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Box(modifier = Modifier.fillMaxWidth().height(18.dp)) {
            Text(
                text = video.name,
                style = MaterialTheme.typography.bodySmall,
                color = AmoledTextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.height(2.dp))
        Box(modifier = Modifier.fillMaxWidth().height(14.dp)) {
            Text(
                text = video.type,
                style = MaterialTheme.typography.labelSmall,
                color = AmoledTextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun DetailsTable(details: MediaDetails) {
    val facts = listOfNotNull(
        details.status?.let { "Status" to it },
        details.seasons?.let { "Seasons" to it },
        details.episodes?.let { "Episodes" to it },
        details.language?.let { "Language" to it },
        details.originalTitle?.let { "Original title" to it },
        details.budget?.let { "Budget" to it },
        details.revenue?.let { "Revenue" to it },
        details.voteCount?.let { "Votes" to it },
        details.popularity?.let { "Popularity" to it },
        details.knownFor?.let { "Known for" to it },
        details.birthday?.let { "Born" to it },
        details.placeOfBirth?.let { "Birthplace" to it },
    )
    if (facts.isEmpty()) return

    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp)) {
        SectionTitle("Details")
        Spacer(Modifier.height(8.dp))
        facts.forEachIndexed { index, (label, value) ->
            DetailFact(label, value)
            if (index != facts.lastIndex) {
                Hairline(Modifier.padding(vertical = 4.dp))
            }
        }
    }
}

@Composable
private fun FranchiseCard(details: MediaDetails) {
    val name = details.franchise ?: return

    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp)) {
        SectionTitle("Franchise")
        Spacer(Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(AmoledSurface)
                .border(0.5.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.BottomStart,
        ) {
            val backdrop = details.franchiseBackdropUrl
            if (!backdrop.isNullOrBlank()) {
                AsyncImage(
                    model = backdrop,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize().alpha(0.35f),
                )
            }
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "PART OF",
                    style = MaterialTheme.typography.labelMedium,
                    color = TraktRed,
                )
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleLarge,
                    color = AmoledTextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
internal fun AmoledDropdownMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    val scheme = MaterialTheme.colorScheme.copy(
        surface = Color.Black,
        surfaceVariant = Color.Black,
        surfaceContainer = Color.Black,
        surfaceContainerLow = Color.Black,
        surfaceContainerHigh = Color.Black,
        surfaceContainerHighest = Color.Black,
        onSurface = AmoledTextPrimary,
        onSurfaceVariant = AmoledTextSecondary,
    )
    MaterialTheme(colorScheme = scheme) {
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = onDismissRequest,
            border = BorderStroke(0.5.dp, Color.White.copy(alpha = 0.12f)),
            content = content,
        )
    }
}

@Composable
internal fun SectionTitle(
    title: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = title,
        modifier = modifier,
        style = MaterialTheme.typography.titleMedium,
        color = AmoledTextPrimary,
    )
}

@Composable
internal fun DetailFact(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        Text(
            text = label,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.labelMedium,
            color = AmoledTextSecondary,
        )
        Text(
            text = value,
            modifier = Modifier.weight(1.4f),
            style = MaterialTheme.typography.bodyMedium,
            color = AmoledTextPrimary,
            textAlign = TextAlign.End,
        )
    }
}

@Composable
internal fun Hairline(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(0.5.dp)
            .background(AmoledDivider.copy(alpha = 0.35f)),
    )
}
