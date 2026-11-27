package com.example.telelax.model

import androidx.compose.ui.graphics.Color

data class MediaItem(
    val id: Int,
    val title: String,
    val meta: String,
    val score: String,
    val gradient: List<Color>,
    val posterUrl: String? = null,
    val backdropUrl: String? = null,
    val kind: String = "",
    val overview: String = "",
    val tmdbId: Int = id,
    val releaseDate: String? = null,
    val seasonNumber: Int = 0,
    val episodeNumber: Int = 0,
)
