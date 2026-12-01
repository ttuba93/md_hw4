package com.example.moviewatchlist.model

// Clean model for the UI. The DTO has strings like "2001"; here they are already numbers.
data class RemoteFilm(
    val id: String,
    val title: String,
    val originalTitle: String?,
    val description: String?,
    val director: String?,
    val year: Int?,
    val minutes: Int?,
    val score: Int?,       // Rotten Tomatoes, 0..100
    val posterUrl: String?
)
