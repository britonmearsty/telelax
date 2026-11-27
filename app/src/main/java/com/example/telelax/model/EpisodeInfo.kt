package com.example.telelax.model

data class EpisodeInfo(
    val id: Int = 0,
    val number: Int,
    val name: String,
    val overview: String? = null,
    val stillUrl: String? = null,
    val airDate: String? = null,
    val runtime: String? = null,
    val rating: String? = null,
    val voteCount: String? = null,
    val seasonNumber: Int = 0,
    val showId: Int = 0,
    val productionCode: String? = null,
    val directors: List<String> = emptyList(),
    val writers: List<String> = emptyList(),
    val guestStars: List<CreditPerson> = emptyList(),
    val crew: List<CreditPerson> = emptyList(),
)
