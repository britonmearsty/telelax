package com.example.telelax.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.telelax.data.LibraryFlags
import com.example.telelax.data.TrackingProgress
import com.example.telelax.model.CreditPerson
import com.example.telelax.model.EpisodeInfo
import com.example.telelax.ui.EpisodeUiState
import com.example.telelax.ui.components.PosterImage
import com.example.telelax.ui.theme.AmoledBackground
import com.example.telelax.ui.theme.AmoledSurfaceHigh
import com.example.telelax.ui.theme.AmoledTextPrimary
import com.example.telelax.ui.theme.AmoledTextSecondary
import com.example.telelax.ui.theme.TraktRed

@Composable
fun EpisodeDetailsScreen(
    state: EpisodeUiState,
    flags: LibraryFlags,
    tracking: TrackingProgress,
    onTrackToggle: () -> Unit,
    onWatchlistToggle: () -> Unit,
    onFavoriteToggle: () -> Unit,
    onBack: () -> Unit,
    onPersonClick: (CreditPerson) -> Unit,
    modifier: Modifier = Modifier,
) {
    val episode = state.episode ?: return
    val show = state.show
    val scrollState = rememberScrollState()
    val screenHeight = LocalConfiguration.current.screenHeightDp.dp
    val backgroundUrl = episode.stillUrl ?: show?.posterUrl

    Box(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .background(Color.Black),
    ) {
        Box(modifier = Modifier.fillMaxWidth().background(Color.Black)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(screenHeight + 120.dp)
                    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen },
            ) {
                if (!backgroundUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = backgroundUrl,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer { scaleX = 1.12f; scaleY = 1.18f }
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
        }

        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .height(56.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White,
                    )
                }
            }

            EpisodeHero(
                episode = episode,
                showTitle = show?.title,
                seasonName = state.season?.name,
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

            EpisodeInfoSection(episode = episode)
            EpisodeSynopsis(episode = episode)
            EpisodePeopleShelf(
                guests = episode.guestStars,
                crew = episode.crew,
                directors = episode.directors,
                writers = episode.writers,
                onPersonClick = onPersonClick,
            )

            Spacer(Modifier.height(40.dp))
        }
    }
}

@Composable
private fun EpisodeHero(
    episode: EpisodeInfo,
    showTitle: String?,
    seasonName: String?,
) {
    val screenWidth = LocalConfiguration.current.screenWidthDp.dp
    val imageWidth = screenWidth - 48.dp

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(10.dp))
                .background(AmoledSurfaceHigh)
                .border(0.5.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center,
        ) {
            val still = episode.stillUrl
            if (!still.isNullOrBlank()) {
                AsyncImage(
                    model = still,
                    contentDescription = episode.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Text(
                    text = "S${episode.seasonNumber}E${episode.number}",
                    style = MaterialTheme.typography.headlineMedium,
                    color = AmoledTextSecondary,
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        Text(
            text = episode.name,
            style = MaterialTheme.typography.headlineSmall,
            color = AmoledTextPrimary,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        val contextLine = listOfNotNull(
            showTitle?.takeIf { it.isNotBlank() },
            seasonName?.takeIf { it.isNotBlank() },
        ).joinToString(" · ")
        if (contextLine.isNotBlank()) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = contextLine,
                style = MaterialTheme.typography.labelMedium,
                color = AmoledTextSecondary,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        val facts = listOfNotNull(
            "S${episode.seasonNumber}E${episode.number}",
            episode.airDate,
            episode.runtime,
            episode.rating?.let { "★ $it" },
        ).joinToString(" · ")
        if (facts.isNotBlank()) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = facts,
                style = MaterialTheme.typography.labelMedium,
                color = AmoledTextSecondary,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun EpisodeInfoSection(episode: EpisodeInfo) {
    val facts = listOfNotNull(
        "Season" to "S${episode.seasonNumber}",
        "Episode" to episode.number.toString(),
        episode.id.takeIf { it > 0 }?.let { "Episode ID" to it.toString() },
        episode.airDate?.let { "Air date" to it },
        episode.runtime?.let { "Runtime" to it },
        episode.rating?.let { "Rating" to "★ $it" },
        episode.voteCount?.let { "Votes" to it },
        episode.productionCode?.let { "Production code" to it },
        episode.directors.takeIf { it.isNotEmpty() }?.let { "Directors" to it.joinToString(", ") },
        episode.writers.takeIf { it.isNotEmpty() }?.let { "Writers" to it.joinToString(", ") },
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
private fun EpisodeSynopsis(episode: EpisodeInfo) {
    val overview = episode.overview?.takeIf { it.isNotBlank() } ?: return
    var expanded by rememberSaveable(episode.showId to episode.number) { mutableStateOf(false) }

    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
        SectionTitle("Synopsis")
        Spacer(Modifier.height(8.dp))
        Text(
            text = overview,
            style = MaterialTheme.typography.bodyMedium,
            color = AmoledTextSecondary,
            maxLines = if (expanded) Int.MAX_VALUE else 4,
            overflow = TextOverflow.Ellipsis,
        )
        if (overview.length > SYNOPSIS_PREVIEW_CHARS) {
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
private fun EpisodePeopleShelf(
    guests: List<CreditPerson>,
    crew: List<CreditPerson>,
    directors: List<String>,
    writers: List<String>,
    onPersonClick: (CreditPerson) -> Unit,
) {
    if (guests.isEmpty() && crew.isEmpty() && directors.isEmpty() && writers.isEmpty()) return

    var selectedTab by rememberSaveable { mutableStateOf(0) }
    var menuExpanded by remember { mutableStateOf(false) }
    val labels = listOf("Guest Stars", "Crew")
    val people = if (selectedTab == 0) guests else crew
    val selectedLabel = labels[selectedTab]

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
                        contentDescription = "Switch between guest stars and crew",
                        tint = AmoledTextSecondary,
                    )
                }
                AmoledDropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                ) {
                    labels.forEachIndexed { index, label ->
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
        if (people.isEmpty()) {
            Text(
                text = "No ${selectedLabel.lowercase()} available.",
                style = MaterialTheme.typography.bodySmall,
                color = AmoledTextSecondary,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        } else {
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
}
