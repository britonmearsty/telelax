package com.example.telelax.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.telelax.data.HistoryEntry
import com.example.telelax.data.TrackingState
import com.example.telelax.data.libraryKey
import com.example.telelax.model.MediaItem
import com.example.telelax.ui.theme.AmoledSurfaceHigh
import com.example.telelax.ui.theme.AmoledTextPrimary
import com.example.telelax.ui.theme.AmoledTextSecondary
import com.example.telelax.ui.theme.TraktRed
import com.example.telelax.ui.theme.TrackCompleted
import com.example.telelax.ui.theme.TrackUpToDate
import com.example.telelax.ui.theme.TrackWatching

@Composable
fun HomeScreen(
    history: List<HistoryEntry>,
    onItemClick: (HistoryEntry) -> Unit,
    modifier: Modifier = Modifier,
) {
    val recent = history.take(24)
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 20.dp),
    ) {
        Text(
            text = "TELELAX",
            style = MaterialTheme.typography.labelMedium,
            color = TraktRed,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Home",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )

        Spacer(Modifier.height(28.dp))
        Text(
            text = "Recently played",
            style = MaterialTheme.typography.titleLarge,
            color = AmoledTextPrimary,
        )
        Spacer(Modifier.height(12.dp))
        if (recent.isEmpty()) {
            Text(
                text = "Titles you mark as watched will show up here.",
                style = MaterialTheme.typography.bodyMedium,
                color = AmoledTextSecondary,
            )
        } else {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(vertical = 4.dp),
            ) {
                items(recent, key = { it.media.libraryKey() }) { entry ->
                    HistoryBackdropCard(
                        item = entry.media.toMediaItem(),
                        state = entry.trackingState,
                        onClick = { onItemClick(entry) },
                    )
                }
            }
        }
    }
}

/** Landscape backdrop card matching the episode/season cards elsewhere. */
@Composable
private fun HistoryBackdropCard(
    item: MediaItem,
    state: TrackingState,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(8.dp)
    val status = when (state) {
        TrackingState.WATCHING -> "WATCHING" to TrackWatching
        TrackingState.UP_TO_DATE -> "UP TO DATE" to TrackUpToDate
        TrackingState.COMPLETED -> "COMPLETED" to TrackCompleted
        TrackingState.NONE -> "" to Color.White.copy(alpha = 0.72f)
    }
    Box(
        modifier = Modifier
            .width(300.dp)
            .aspectRatio(16f / 9f)
            .clip(shape)
            .background(AmoledSurfaceHigh)
            .border(0.5.dp, Color.White.copy(alpha = 0.10f), shape)
            .clickable(onClick = onClick),
    ) {
        val imageUrl = item.backdropUrl ?: item.posterUrl
        if (!imageUrl.isNullOrBlank()) {
            AsyncImage(
                model = imageUrl,
                contentDescription = item.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .fillMaxHeight(0.55f)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.88f)),
                    ),
                ),
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(10.dp),
        ) {
            Text(
                text = if (status.first.isBlank()) item.meta else "${status.first} · ${item.meta}",
                style = MaterialTheme.typography.labelSmall,
                color = status.second,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = item.title,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
