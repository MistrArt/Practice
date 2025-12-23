package com.example.practice

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.practice.data.local.MovieDatabase
import com.example.practice.data.repository.FavoriteRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import android.content.Context
import kotlinx.coroutines.flow.SharingStarted

sealed class FavoritesUiState {
    data object Loading : FavoritesUiState()
    data class Success(val movies: List<Movie>) : FavoritesUiState()
    data class Error(val message: String) : FavoritesUiState()
}

class FavoritesViewModel(context: Context) : ViewModel() {
    private val database = MovieDatabase.getDatabase(context)
    private val repository = FavoriteRepository(database.favoriteMovieDao())

    val favorites: StateFlow<List<Movie>> = repository.getAllFavorites()
        .catch { e ->
            android.util.Log.e("FavoritesViewModel", "Error loading favorites", e)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _uiState = MutableStateFlow<FavoritesUiState>(FavoritesUiState.Loading)
    val uiState: StateFlow<FavoritesUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            favorites.collect { movies ->
                _uiState.value = FavoritesUiState.Success(movies)
            }
        }
    }

    suspend fun addToFavorites(movie: Movie) {
        repository.addToFavorites(movie)
    }

    suspend fun removeFromFavorites(movieId: Int) {
        repository.removeFromFavorites(movieId)
    }

    suspend fun isFavorite(movieId: Int): Boolean {
        return repository.isFavorite(movieId)
    }
}

