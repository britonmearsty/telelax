package com.example.telelax.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.telelax.model.MediaDetails
import com.example.telelax.model.MediaItem
import com.example.telelax.model.PersonCredit
import com.example.telelax.ui.PersonUiState
import com.example.telelax.ui.components.PosterImage
import com.example.telelax.ui.theme.AmoledBackground
import com.example.telelax.ui.theme.AmoledSurfaceHigh
import com.example.telelax.ui.theme.AmoledTextPrimary
import com.example.telelax.ui.theme.AmoledTextSecondary
import com.example.telelax.ui.theme.TraktRed
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun PersonDetailsScreen(
    state: PersonUiState,
    isFavorite: Boolean,
    onFavoriteToggle: () -> Unit,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onItemClick: (MediaItem) -> Unit,
    onPhotoClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val media = state.media ?: return
    val details = state.details
    val scrollState = rememberScrollState()
    val screenHeight = LocalConfiguration.current.screenHeightDp.dp
    val backgroundUrl = details?.backdropUrl ?: media.posterUrl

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

            PersonHero(media = media, details = details)

            PersonFavoriteButton(
                favorite = isFavorite,
                onClick = onFavoriteToggle,
            )

            if (state.isLoading && details == null) {
                PersonDetailsSkeleton()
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
                AlsoKnownAs(names = details.alsoKnownAs)
                SynopsisSection(
                    kind = "Person",
                    tagline = null,
                    overview = details.overview.takeIf { !it.isNullOrBlank() } ?: media.overview,
                )
                PersonCreditsShelves(credits = details.personCredits, onItemClick = onItemClick)
                ProfileImagesShelf(images = details.profileImages, onPhotoClick = onPhotoClick)
                PersonInformation(details = details)
            }

            Spacer(Modifier.height(40.dp))
        }
    }
}

@Composable
private fun PersonDetailsSkeleton() {
    val transition = rememberInfiniteTransition(label = "person-details-loading")
    val pulse by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.70f,
        animationSpec = infiniteRepeatable(
            animation = tween(900),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "person-skeleton-pulse",
    )

    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
        SkeletonHeading("Also known as")
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(84.dp, 112.dp, 68.dp).forEach { width ->
                SkeletonBar(modifier = Modifier.width(width), height = 28.dp, pulse = pulse)
            }
        }

        Spacer(Modifier.height(24.dp))
        SkeletonHeading("Biography")
        Spacer(Modifier.height(10.dp))
        repeat(4) { index ->
            SkeletonBar(
                modifier = Modifier.fillMaxWidth(
                    fraction = if (index == 3) 0.62f else 1f,
                ),
                height = 12.dp,
                pulse = pulse,
            )
            Spacer(Modifier.height(8.dp))
        }

        Spacer(Modifier.height(16.dp))
        SkeletonHeading("Credits")
        Spacer(Modifier.height(12.dp))
        repeat(2) { shelf ->
            SkeletonBar(
                modifier = Modifier.width(if (shelf == 0) 72.dp else 92.dp),
                height = 10.dp,
                pulse = pulse,
            )
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                repeat(4) { SkeletonPortrait(pulse = pulse, width = 132.dp) }
            }
            Spacer(Modifier.height(16.dp))
        }

        SkeletonHeading("Photos")
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            repeat(4) {
                SkeletonBar(modifier = Modifier.width(112.dp), height = 168.dp, pulse = pulse)
            }
        }

        Spacer(Modifier.height(24.dp))
        SkeletonHeading("Information")
        Spacer(Modifier.height(10.dp))
        repeat(5) {
            SkeletonBar(modifier = Modifier.fillMaxWidth(), height = 12.dp, pulse = pulse)
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun PersonFavoriteButton(favorite: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CircleToggle(
            active = favorite,
            activeIcon = Icons.Filled.Favorite,
            inactiveIcon = Icons.Filled.FavoriteBorder,
            description = if (favorite) "Remove favorite" else "Add favorite",
            onClick = onClick,
        )
    }
}

@Composable
private fun PersonHero(media: MediaItem, details: MediaDetails?) {
    val screenWidth = LocalConfiguration.current.screenWidthDp.dp
    val portraitWidth = minOf(screenWidth - 96.dp, 240.dp)
    val portraitHeight = portraitWidth * 1.5f

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(width = portraitWidth, height = portraitHeight)
                .clip(RoundedCornerShape(10.dp))
                .background(Brush.linearGradient(media.gradient))
                .border(
                    0.5.dp,
                    Color.White.copy(alpha = 0.10f),
                    RoundedCornerShape(10.dp),
                ),
        ) {
            val heroUrl = details?.backdropUrl ?: media.posterUrl
            if (!heroUrl.isNullOrBlank()) {
                AsyncImage(
                    model = heroUrl,
                    contentDescription = media.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }

        Spacer(Modifier.height(16.dp))
        Text(
            text = media.title,
            style = MaterialTheme.typography.headlineMedium,
            color = AmoledTextPrimary,
            textAlign = TextAlign.Center,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
        )

        val facts = listOfNotNull(
            details?.knownFor,
            details?.birthday?.let { "Born ${personYear(it)}" },
            details?.deathday?.let { "Died ${personYear(it)}" },
            details?.let { personAge(it.birthday, it.deathday) },
        ).joinToString(" · ")
        if (facts.isNotBlank()) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = facts,
                style = MaterialTheme.typography.labelMedium,
                color = AmoledTextSecondary,
                textAlign = TextAlign.Center,
            )
        }

        val birthplace = details?.placeOfBirth?.takeIf { it.isNotBlank() }
        if (!birthplace.isNullOrBlank()) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = birthplace,
                style = MaterialTheme.typography.labelMedium,
                color = AmoledTextSecondary,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun PersonInformation(details: MediaDetails) {
    val age = personAge(details.birthday, details.deathday)
    val facts = listOfNotNull(
        details.knownFor?.let { "Known for" to it },
        details.birthday?.let { "Born" to it },
        details.deathday?.let { "Died" to it },
        age?.let { (if (details.deathday != null) "Age at death" else "Age") to it },
        details.placeOfBirth?.let { "Birthplace" to it },
        details.gender?.let { "Gender" to it },
        details.popularity?.let { "Popularity" to it },
        details.homepage?.let { "Homepage" to it },
        details.externalIds?.imdbId?.let { "IMDb" to it },
        details.externalIds?.facebookId?.let { "Facebook" to it },
        details.externalIds?.instagramId?.let { "Instagram" to it },
        details.externalIds?.twitterId?.let { "X" to it },
        details.externalIds?.wikidataId?.let { "Wikidata" to it },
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
private fun AlsoKnownAs(names: List<String>) {
    if (names.isEmpty()) return

    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)) {
        SectionTitle(
            title = "Also known as",
            modifier = Modifier.padding(horizontal = 16.dp),
        )
        Spacer(Modifier.height(12.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(names, key = { it }) { name ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(AmoledSurfaceHigh)
                        .border(
                            0.5.dp,
                            Color.White.copy(alpha = 0.10f),
                            RoundedCornerShape(6.dp),
                        )
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                ) {
                    Text(
                        text = name,
                        style = MaterialTheme.typography.labelMedium,
                        color = AmoledTextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun PersonCreditsShelves(
    credits: List<PersonCredit>,
    onItemClick: (MediaItem) -> Unit,
) {
    if (credits.isEmpty()) return

    val groups = remember(credits) {
        val grouped = credits.groupBy { credit ->
            when {
                credit.category == "Acting" && credit.media.kind == "Movie" -> "Movies"
                credit.category == "Acting" && credit.media.kind == "TV" -> "TV shows"
                else -> credit.department?.let(::departmentLabel) ?: "Crew"
            }
        }
        val preferredOrder = listOf("Movies", "TV shows", "Acting")
        val orderedNames = preferredOrder.filter { grouped.containsKey(it) } + grouped.keys
            .filter { it !in preferredOrder }
            .sortedByDescending { grouped[it].orEmpty().size }
        orderedNames.mapNotNull { name ->
            grouped[name]?.takeIf { it.isNotEmpty() }?.let { name to it }
        }
    }

    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)) {
        SectionTitle(
            title = "Credits",
            modifier = Modifier.padding(horizontal = 16.dp),
        )
        Spacer(Modifier.height(12.dp))
        groups.forEach { (title, items) ->
            CreditShelf(
                title = title,
                credits = items.take(20),
                onItemClick = onItemClick,
            )
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun CreditShelf(
    title: String,
    credits: List<PersonCredit>,
    onItemClick: (MediaItem) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SectionTitle(title)
            Spacer(Modifier.weight(1f))
            Text(
                text = "${credits.size}",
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
                items = credits,
                key = { "${it.media.id}|${it.role}|${it.category}|${it.department.orEmpty()}" },
            ) { credit ->
                PersonCreditCard(credit = credit, onClick = { onItemClick(credit.media) })
            }
        }
    }
}

@Composable
private fun PersonCreditCard(credit: PersonCredit, onClick: () -> Unit) {
    val cardWidth = 132.dp

    Column(
        modifier = Modifier
            .width(cardWidth)
            .clickable(onClick = onClick),
    ) {
        PosterImage(
            item = credit.media,
            modifier = Modifier.size(width = cardWidth, height = cardWidth * 3 / 2),
            cornerRadius = 8.dp,
        )
        Spacer(Modifier.height(8.dp))
        Column(
            modifier = Modifier.fillMaxWidth().height(82.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Box(modifier = Modifier.fillMaxWidth().height(32.dp)) {
                Text(
                    text = credit.media.title,
                    style = MaterialTheme.typography.bodyMedium,
                    color = AmoledTextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Box(modifier = Modifier.fillMaxWidth().height(28.dp)) {
                Text(
                    text = credit.role,
                    style = MaterialTheme.typography.labelSmall,
                    color = AmoledTextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth().height(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = credit.media.meta,
                    style = MaterialTheme.typography.labelSmall,
                    color = AmoledTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                if (credit.media.score != "–") {
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "★ ${credit.media.score}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TraktRed,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

private fun departmentLabel(value: String): String =
    value
        .lowercase(Locale.US)
        .replace('_', ' ')
        .split(Regex("\\s+"))
        .filter { it.isNotBlank() }
        .joinToString(" ") { word -> word.replaceFirstChar { it.uppercaseChar() } }
        .takeIf { it.isNotBlank() } ?: "Crew"

@Composable
private fun ProfileImagesShelf(
    images: List<String>,
    onPhotoClick: (Int) -> Unit,
) {
    if (images.isEmpty()) return

    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SectionTitle("Photos")
            Spacer(Modifier.weight(1f))
            Text(
                text = "${images.size}",
                style = MaterialTheme.typography.labelMedium,
                color = AmoledTextSecondary,
            )
        }
        Spacer(Modifier.height(12.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            itemsIndexed(images) { index, imageUrl ->
                Box(
                    modifier = Modifier
                        .size(width = 112.dp, height = 168.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(AmoledSurfaceHigh)
                        .border(
                            0.5.dp,
                            Color.White.copy(alpha = 0.10f),
                            RoundedCornerShape(8.dp),
                        )
                        .clickable { onPhotoClick(index) },
                ) {
                    AsyncImage(
                        model = imageUrl,
                        contentDescription = "Profile photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        }
    }
}

private fun personYear(date: String?): String? =
    date?.take(4)?.takeIf { it.length == 4 && it.all(Char::isDigit) }

private fun personAge(birthday: String?, deathday: String?): String? {
    val born = parsePersonDate(birthday) ?: return null
    val end = deathday?.let(::parsePersonDate) ?: Calendar.getInstance()
    var years = end.get(Calendar.YEAR) - born.get(Calendar.YEAR)
    if (
        end.get(Calendar.MONTH) < born.get(Calendar.MONTH) ||
        (end.get(Calendar.MONTH) == born.get(Calendar.MONTH) &&
            end.get(Calendar.DAY_OF_MONTH) < born.get(Calendar.DAY_OF_MONTH))
    ) {
        years--
    }
    return years.takeIf { it >= 0 }?.let { "$it years" }
}

private fun parsePersonDate(value: String?): Calendar? {
    if (value.isNullOrBlank()) return null
    val date = runCatching {
        SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(value)
    }.getOrNull() ?: return null
    return Calendar.getInstance().apply { time = date }
}
