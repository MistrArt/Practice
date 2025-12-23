package com.example.practice.data.repository

import com.example.practice.Movie
import com.example.practice.data.local.FavoriteMovieDao
import com.example.practice.data.local.toFavoriteMovieEntity
import com.example.practice.data.local.toMovie
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FavoriteRepository(
    private val favoriteMovieDao: FavoriteMovieDao
) {
    fun getAllFavorites(): Flow<List<Movie>> {
        return favoriteMovieDao.getAllFavorites().map { entities ->
            entities.map { it.toMovie() }
        }
    }

    suspend fun addToFavorites(movie: Movie) {
        favoriteMovieDao.insertFavorite(movie.toFavoriteMovieEntity())
    }

    suspend fun removeFromFavorites(movieId: Int) {
        favoriteMovieDao.deleteFavorite(movieId)
    }

    suspend fun isFavorite(movieId: Int): Boolean {
        return favoriteMovieDao.isFavorite(movieId)
    }

    suspend fun getFavoriteById(movieId: Int): Movie? {
        return favoriteMovieDao.getFavoriteById(movieId)?.toMovie()
    }
}

