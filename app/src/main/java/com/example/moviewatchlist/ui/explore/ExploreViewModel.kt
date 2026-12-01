package com.example.moviewatchlist.ui.explore

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moviewatchlist.data.repository.MovieRepository
import com.example.moviewatchlist.data.repository.RemoteMovieRepository
import com.example.moviewatchlist.model.AddResult
import com.example.moviewatchlist.model.Genre
import com.example.moviewatchlist.model.Movie
import com.example.moviewatchlist.model.MovieType
import com.example.moviewatchlist.model.RemoteFilm
import com.example.moviewatchlist.model.resultMessage
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// The three states of the network request. The screen draws exactly one of them.
sealed interface ExploreUiState {
    data object Loading : ExploreUiState
    data class Success(val films: List<RemoteFilm>) : ExploreUiState
    data class Error(val message: String) : ExploreUiState
}

class ExploreViewModel(
    private val remoteRepository: RemoteMovieRepository,
    private val movieRepository: MovieRepository
) : ViewModel() {

    private val _state = MutableStateFlow<ExploreUiState>(ExploreUiState.Loading)
    val state: StateFlow<ExploreUiState> = _state.asStateFlow()

    // Titles that are already in the local watchlist (Room Flow) -> the card shows "In watchlist".
    val watchlistTitles: StateFlow<Set<String>> = movieRepository.allMovies
        .map { movies -> movies.map { it.title.lowercase() }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    private var loadJob: Job? = null

    init {
        load()
    }

    // Loading -> Success or Error. Also used by the "Try again" and refresh buttons.
    fun load() {
        loadJob?.cancel()
        _state.value = ExploreUiState.Loading
        loadJob = viewModelScope.launch {
            _state.value = remoteRepository.fetchFilms().fold(
                onSuccess = { ExploreUiState.Success(it) },
                onFailure = { ExploreUiState.Error(it.message ?: "Unknown error") }
            )
        }
    }

    // Saves a film from the internet into the local Room database (HW3 part of the app).
    // The same rule as in the form: only years 2000-2015.
    fun addToWatchlist(film: RemoteFilm) {
        viewModelScope.launch {
            val year = film.year
            val minutes = film.minutes
            val result: AddResult = when {
                year == null || minutes == null ->
                    AddResult.InvalidInput("Not enough data to add \"${film.title}\"")
                year !in MovieRepository.MIN_YEAR..MovieRepository.MAX_YEAR ->
                    AddResult.YearOutOfRange(film.title, year)
                else -> movieRepository.save(
                    Movie(
                        title = film.title,
                        year = year,
                        genre = Genre.FANTASY,
                        minutes = minutes,
                        type = MovieType.ANIMATED
                    )
                )
            }
            _message.value = resultMessage(result)
        }
    }

    fun messageShown() {
        _message.value = null
    }
}
