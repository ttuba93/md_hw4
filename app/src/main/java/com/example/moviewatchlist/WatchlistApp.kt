package com.example.moviewatchlist

import android.app.Application
import com.example.moviewatchlist.data.local.AppDatabase
import com.example.moviewatchlist.data.remote.RetrofitClient
import com.example.moviewatchlist.data.repository.MovieRepository
import com.example.moviewatchlist.data.repository.RemoteMovieRepository

// Manual dependency injection: one database and one repository for the whole app.
class WatchlistApp : Application() {
    val database: AppDatabase by lazy { AppDatabase.create(this) }
    val repository: MovieRepository by lazy { MovieRepository(database) }
    val remoteRepository: RemoteMovieRepository by lazy { RemoteMovieRepository(RetrofitClient.api) }
}
