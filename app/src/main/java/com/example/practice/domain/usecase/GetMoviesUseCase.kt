package com.example.practice.domain.usecase

import com.example.practice.Movie
import com.example.practice.domain.repository.MovieRepository

class GetMoviesUseCase(
    private val repository: MovieRepository
) {
    suspend operator fun invoke(query: String? = null, page: Int = 1, limit: Int = 20): List<Movie> {
        return repository.getMovies(query, page, limit)
    }
}
