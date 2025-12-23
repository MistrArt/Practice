package com.example.practice.domain.repository

import com.example.practice.Movie

interface MovieRepository {

    suspend fun getMovies(query: String? = null, page: Int = 1, limit: Int = 20): List<Movie>

    suspend fun getMovieDetails(id: Int): Movie
}
