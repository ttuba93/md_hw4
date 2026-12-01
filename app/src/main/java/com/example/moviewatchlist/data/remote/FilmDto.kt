package com.example.moviewatchlist.data.remote

import com.google.gson.annotations.SerializedName

// Data class for ONE element of the JSON array returned by GET /films.
// Names in the JSON are snake_case, so @SerializedName maps them to Kotlin names.
// Everything the server may omit is nullable, so Gson never puts null into a non-null field.
data class FilmDto(
    val id: String,
    val title: String,
    @SerializedName("original_title") val originalTitle: String? = null,
    val description: String? = null,
    val director: String? = null,
    val producer: String? = null,
    @SerializedName("release_date") val releaseDate: String? = null,   // "2001" (a string!)
    @SerializedName("running_time") val runningTime: String? = null,   // "125" (a string!)
    @SerializedName("rt_score") val rtScore: String? = null,           // "97" (a string!)
    val image: String? = null,
    @SerializedName("movie_banner") val movieBanner: String? = null
)
