package com.example.telelax.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.telelax.model.MediaItem
import com.example.telelax.ui.theme.AmoledSurface
import com.example.telelax.ui.theme.AmoledTextPrimary
import com.example.telelax.ui.theme.AmoledTextSecondary
import com.example.telelax.ui.theme.TraktRed

@Composable
fun CatalogShelf(
    title: String,
    items: List<MediaItem>,
    isLoading: Boolean,
    error: String?,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    cardWidth: Dp = 144.dp,
    onItemClick: (MediaItem) -> Unit = {},
) {
    val posterHeight = cardWidth * 3 / 2

    Column(modifier.fillMaxWidth()) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = AmoledTextPrimary,
        )
        Spacer(Modifier.height(12.dp))

        when {
            isLoading && items.isEmpty() -> SkeletonShelf(cardWidth, posterHeight)
            error != null && items.isEmpty() -> ShelfMessage(
                height = posterHeight,
                message = error,
                action = "Retry",
                onAction = onRetry,
            )
            items.isEmpty() -> ShelfMessage(
                height = posterHeight,
                message = "Nothing here yet",
            )
            else -> LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(end = 16.dp),
            ) {
                items(items, key = { it.id }) { item ->
                    PosterCard(
                        item = item,
                        cardWidth = cardWidth,
                        onClick = { onItemClick(item) },
                    )
                }
            }
        }
    }
}

@Composable
private fun SkeletonShelf(width: Dp, height: Dp) {
    val transition = rememberInfiniteTransition(label = "skeleton")
    val alpha by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.7f,
        animationSpec = infiniteRepeatable(
            animation = tween(900),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "skeleton-alpha",
    )

    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        items(3) {
            Box(
                modifier = Modifier
                    .width(width)
                    .height(height)
                    .clip(RoundedCornerShape(6.dp))
                    .background(AmoledSurface.copy(alpha = alpha))
                    .border(
                        0.5.dp,
                        Color.White.copy(alpha = 0.10f),
                        RoundedCornerShape(6.dp),
                    ),
            )
        }
    }
}

@Composable
private fun ShelfMessage(
    height: Dp,
    message: String,
    action: String? = null,
    onAction: () -> Unit = {},
) {
    Box(
        modifier = Modifier.fillMaxWidth().height(height),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = if (action != null) TraktRed else AmoledTextSecondary,
            )
            if (action != null) {
                TextButton(onClick = onAction) {
                    Text(action, color = TraktRed)
                }
            }
        }
    }
}
