package com.example.telelax.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.telelax.data.LibraryEntry
import com.example.telelax.ui.components.PosterCard
import com.example.telelax.ui.theme.AmoledTextPrimary
import com.example.telelax.ui.theme.AmoledTextSecondary
import com.example.telelax.ui.theme.TraktRed

@Composable
fun WatchlistScreen(
    entries: List<LibraryEntry>,
    onItemClick: (LibraryEntry) -> Unit,
    modifier: Modifier = Modifier,
) {
    val watchlist = entries.filter { it.watchlisted }
    val favorites = entries.filter { it.favorite }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(28.dp),
    ) {
        item {
            Text(
                text = "YOUR COLLECTION",
                style = MaterialTheme.typography.labelMedium,
                color = TraktRed,
            )
            Text(
                text = "Library",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }
        item {
            LibraryShelf(
                title = "Watchlist",
                entries = watchlist,
                emptyMessage = "Nothing on your watchlist yet.",
                onItemClick = onItemClick,
            )
        }
        item {
            LibraryShelf(
                title = "Favorites",
                entries = favorites,
                emptyMessage = "No favorites yet.",
                onItemClick = onItemClick,
            )
        }
        item {
            LibraryShelf(
                title = "Ratings",
                entries = emptyList(),
                emptyMessage = "Ratings are coming soon.",
                onItemClick = onItemClick,
            )
        }
    }
}

@Composable
private fun LibraryShelf(
    title: String,
    entries: List<LibraryEntry>,
    emptyMessage: String,
    onItemClick: (LibraryEntry) -> Unit,
) {
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = AmoledTextPrimary,
        )
        Spacer(Modifier.height(12.dp))
        if (entries.isEmpty()) {
            Text(
                text = emptyMessage,
                style = MaterialTheme.typography.bodyMedium,
                color = AmoledTextSecondary,
            )
        } else {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(vertical = 4.dp),
            ) {
                items(entries, key = { it.key }) { entry ->
                    PosterCard(
                        item = entry.media.toMediaItem(),
                        cardWidth = 144.dp,
                        onClick = { onItemClick(entry) },
                    )
                }
            }
        }
    }
}
