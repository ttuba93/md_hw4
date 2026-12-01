package com.example.moviewatchlist.data.repository

import com.example.moviewatchlist.data.remote.FilmDto
import com.example.moviewatchlist.data.remote.GhibliApi
import com.example.moviewatchlist.model.RemoteFilm
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import java.io.IOException

// The only class that talks to Retrofit. ViewModels call this, never the API directly.
class RemoteMovieRepository(private val api: GhibliApi) {

    // Returns Result: success with the list, or failure with a message that is safe to show to the user.
    suspend fun fetchFilms(): Result<List<RemoteFilm>> = try {
        Result.success(api.getFilms().map { it.toDomain() })
    } catch (e: CancellationException) {
        throw e // never swallow coroutine cancellation
    } catch (e: IOException) {
        Result.failure(Exception("No internet connection. Check your network and try again."))
    } catch (e: HttpException) {
        Result.failure(Exception("Server error (code ${e.code()}). Please try again later."))
    } catch (e: Exception) {
        Result.failure(Exception("Could not read the server response."))
    }
}

// DTO (network format) -> model for the UI
private fun FilmDto.toDomain() = RemoteFilm(
    id = id,
    title = title,
    originalTitle = originalTitle,
    description = description,
    director = director,
    year = releaseDate?.trim()?.toIntOrNull(),
    minutes = runningTime?.trim()?.toIntOrNull(),
    score = rtScore?.trim()?.toIntOrNull(),
    posterUrl = image?.takeIf { it.isNotBlank() }
)
