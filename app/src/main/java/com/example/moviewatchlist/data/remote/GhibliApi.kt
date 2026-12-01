package com.example.moviewatchlist.data.remote

import retrofit2.http.GET

// Retrofit interface: every function is one HTTP request.
// "suspend" = the request runs in a coroutine and does not block the main thread.
interface GhibliApi {
    @GET("films")
    suspend fun getFilms(): List<FilmDto>
}
