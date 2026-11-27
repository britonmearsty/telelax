package com.example.telelax.model

data class SeasonInfo(
    val number: Int,
    val name: String,
    val episodeCount: Int,
    val posterUrl: String? = null,
    val year: String? = null,
    val airDate: String? = null,
)
