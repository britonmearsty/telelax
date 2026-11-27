package com.example.telelax.model

data class PersonCredit(
    val media: MediaItem,
    val role: String,
    val category: String,
    val department: String? = null,
)
