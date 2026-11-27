package com.example.telelax.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.telelax.data.episodeKey
import com.example.telelax.data.isEpisodeAired
import com.example.telelax.data.isSeasonAired
import com.example.telelax.model.EpisodeInfo
import com.example.telelax.model.MediaItem
import com.example.telelax.model.SeasonInfo
import com.example.telelax.ui.theme.AmoledDivider
import com.example.telelax.ui.theme.AmoledSurface
import com.example.telelax.ui.theme.AmoledSurfaceHigh
import com.example.telelax.ui.theme.AmoledTextPrimary
import com.example.telelax.ui.theme.AmoledTextSecondary
import com.example.telelax.ui.theme.TrackCompleted
import com.example.telelax.ui.theme.TraktRed
import com.example.telelax.ui.theme.TraktRedDim

private val SheetShape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)
private val ChipShape = RoundedCornerShape(10.dp)
private val EpisodeListMaxHeight = 320.dp

/**
 * Content-sized progress sheet: season chips do the navigation, the episode
 * list scrolls only when needed, and bulk commands stay behind one icon.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShowProgressSheet(
    show: MediaItem,
    seasons: List<SeasonInfo>,
    episodesBySeason: Map<Int, List<EpisodeInfo>>,
    watchedKeys: Set<String>,
    onDismiss: () -> Unit,
    onToggleEpisode: (EpisodeInfo, Boolean) -> Unit,
    onMarkSeason: (Int, Boolean) -> Unit,
    onMarkThrough: (Int) -> Unit,
    onMarkAll: (Boolean) -> Unit,
) {
    var actionsOpen by remember { mutableStateOf(false) }

    fun keyFor(episode: EpisodeInfo) =
        episodeKey(show.tmdbId, episode.seasonNumber, episode.number)

    fun episodesFor(season: Int): List<EpisodeInfo> =
        episodesBySeason[season]
            .orEmpty()
            .filter { isEpisodeAired(it.airDate) }
            .sortedBy { it.number }

    fun watchedCount(season: Int): Int =
        episodesFor(season).count { keyFor(it) in watchedKeys }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        shape = SheetShape,
        containerColor = AmoledSurfaceHigh,
    ) {
        val seasonNumbers = (
            seasons.filter { isSeasonAired(it) }.map { it.number } +
                episodesBySeason
                    .filterValues { episodes -> episodes.any { isEpisodeAired(it.airDate) } }
                    .keys
            )
            .filter { it > 0 }
            .distinct()
            .sorted()

        val initialSeason = remember(seasonNumbers, episodesBySeason, watchedKeys) {
            seasonNumbers.firstOrNull { number ->
                val episodes = episodesFor(number)
                episodes.isNotEmpty() && episodes.any { keyFor(it) !in watchedKeys }
            } ?: seasonNumbers.lastOrNull() ?: 0
        }
        var selectedSeason by rememberSaveable { mutableIntStateOf(initialSeason) }
        LaunchedEffect(seasonNumbers, initialSeason) {
            if (selectedSeason !in seasonNumbers) selectedSeason = initialSeason
        }

        val allEpisodes = seasonNumbers.flatMap { episodesFor(it) }.distinctBy { keyFor(it) }
        val totalWatched = allEpisodes.count { keyFor(it) in watchedKeys }
        val fraction = if (allEpisodes.isEmpty()) 0f else totalWatched / allEpisodes.size.toFloat()
        val selectedEpisodes = episodesFor(selectedSeason)
        val selectedWatched = watchedCount(selectedSeason)

        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = show.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = AmoledTextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "$totalWatched/${allEpisodes.size} watched · ${(fraction * 100).toInt()}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = AmoledTextSecondary,
                    )
                }
                Box {
                    IconButton(onClick = { actionsOpen = true }) {
                        Icon(
                            imageVector = Icons.Filled.MoreVert,
                            contentDescription = "Progress actions",
                            tint = AmoledTextSecondary,
                        )
                    }
                    DropdownMenu(
                        expanded = actionsOpen,
                        onDismissRequest = { actionsOpen = false },
                    ) {
                        MenuAction(
                            icon = Icons.Filled.CheckCircle,
                            label = "Mark S$selectedSeason",
                            enabled = selectedEpisodes.isNotEmpty() && selectedWatched < selectedEpisodes.size,
                        ) {
                            onMarkSeason(selectedSeason, true)
                            actionsOpen = false
                        }
                        MenuAction(
                            icon = Icons.Filled.DateRange,
                            label = "Up to S$selectedSeason",
                            enabled = selectedEpisodes.isNotEmpty(),
                        ) {
                            onMarkThrough(selectedSeason)
                            actionsOpen = false
                        }
                        MenuAction(
                            icon = Icons.Filled.CheckCircle,
                            label = "Mark all aired",
                            enabled = allEpisodes.isNotEmpty() && totalWatched < allEpisodes.size,
                        ) {
                            onMarkAll(true)
                            actionsOpen = false
                        }
                        HorizontalDivider(
                            thickness = 0.5.dp,
                            color = AmoledDivider.copy(alpha = 0.7f),
                        )
                        MenuAction(
                            icon = Icons.Filled.Close,
                            label = "Clear S$selectedSeason",
                            enabled = selectedWatched > 0,
                        ) {
                            onMarkSeason(selectedSeason, false)
                            actionsOpen = false
                        }
                        MenuAction(
                            icon = Icons.Filled.Close,
                            label = "Clear all",
                            enabled = totalWatched > 0,
                        ) {
                            onMarkAll(false)
                            actionsOpen = false
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .fillMaxWidth()
                    .height(3.dp)
                    .clip(RoundedCornerShape(50))
                    .background(AmoledDivider),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction)
                        .height(3.dp)
                        .clip(RoundedCornerShape(50))
                        .background(TrackCompleted),
                )
            }

            Spacer(Modifier.height(14.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(horizontal = 20.dp),
            ) {
                items(seasonNumbers, key = { it }) { number ->
                    val episodes = episodesFor(number)
                    val count = watchedCount(number)
                    SeasonChip(
                        number = number,
                        watched = count,
                        total = episodes.size,
                        selected = number == selectedSeason,
                        onClick = { selectedSeason = number },
                    )
                }
            }

            Spacer(Modifier.height(10.dp))
            HorizontalDivider(
                thickness = 0.5.dp,
                color = AmoledDivider.copy(alpha = 0.7f),
            )

            Box(modifier = Modifier.heightIn(max = EpisodeListMaxHeight)) {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 6.dp),
                ) {
                    if (selectedEpisodes.isEmpty()) {
                        item {
                            Text(
                                text = "Loading episodes…",
                                style = MaterialTheme.typography.bodySmall,
                                color = AmoledTextSecondary,
                                modifier = Modifier.padding(vertical = 20.dp),
                            )
                        }
                    } else {
                        items(selectedEpisodes, key = { keyFor(it) }) { episode ->
                            val watched = keyFor(episode) in watchedKeys
                            EpisodeRow(
                                episode = episode,
                                watched = watched,
                                onClick = { onToggleEpisode(episode, !watched) },
                            )
                        }
                    }
                    item { Spacer(Modifier.height(16.dp)) }
                }
            }
        }
    }
}

@Composable
private fun SeasonChip(
    number: Int,
    watched: Int,
    total: Int,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val complete = total > 0 && watched == total
    val accent = when {
        complete -> TrackCompleted
        selected -> TraktRed
        else -> AmoledTextSecondary
    }
    val background = when {
        complete -> TrackCompleted.copy(alpha = 0.16f)
        selected -> TraktRedDim.copy(alpha = 0.35f)
        else -> AmoledSurface
    }
    val border = when {
        complete -> TrackCompleted.copy(alpha = 0.45f)
        selected -> TraktRed.copy(alpha = 0.75f)
        else -> AmoledDivider.copy(alpha = 0.8f)
    }
    val progress = if (total == 0) 0f else watched / total.toFloat()

    Box(
        modifier = Modifier
            .width(84.dp)
            .height(56.dp)
            .background(background, ChipShape)
            .border(0.5.dp, border, ChipShape)
            .clickable(onClick = onClick),
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 10.dp, vertical = 8.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = "S$number",
                style = MaterialTheme.typography.labelLarge,
                color = if (selected || complete) AmoledTextPrimary else AmoledTextSecondary,
                maxLines = 1,
            )
            Text(
                text = if (total == 0) "—" else "$watched/$total",
                style = MaterialTheme.typography.labelSmall,
                color = accent,
                maxLines = 1,
            )
        }
        if (complete) {
            Icon(
                imageVector = Icons.Filled.CheckCircle,
                contentDescription = "Season complete",
                tint = TrackCompleted,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp)
                    .size(12.dp),
            )
        }
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(2.dp)
                .clip(RoundedCornerShape(bottomStart = 10.dp, bottomEnd = 10.dp))
                .background(AmoledDivider),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress)
                    .height(2.dp)
                    .background(accent),
            )
        }
    }
}

@Composable
private fun EpisodeRow(
    episode: EpisodeInfo,
    watched: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(
                    if (watched) TrackCompleted.copy(alpha = 0.18f) else AmoledSurface,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = episode.number.toString(),
                style = MaterialTheme.typography.labelMedium,
                color = if (watched) TrackCompleted else AmoledTextSecondary,
            )
        }
        Spacer(Modifier.size(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = episode.name,
                style = MaterialTheme.typography.bodyMedium,
                color = if (watched) AmoledTextPrimary else AmoledTextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = listOfNotNull(
                    "S${episode.seasonNumber}E${episode.number}",
                    episode.airDate?.takeIf { it.isNotBlank() },
                ).joinToString(" · "),
                style = MaterialTheme.typography.labelSmall,
                color = AmoledTextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Icon(
            imageVector = if (watched) Icons.Filled.CheckCircle else Icons.Filled.Add,
            contentDescription = if (watched) "Watched" else "Unwatched",
            tint = if (watched) TrackCompleted else AmoledTextSecondary,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
private fun MenuAction(
    icon: ImageVector,
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    DropdownMenuItem(
        text = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.size(10.dp))
                Text(label)
            }
        },
        enabled = enabled,
        onClick = onClick,
    )
}
