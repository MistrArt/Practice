package com.example.practice.data.repository

import com.example.practice.Movie
import com.example.practice.data.remote.MovieApi
import com.example.practice.data.remote.dto.MovieDetailsDto
import com.example.practice.data.remote.dto.toDomain
import com.example.practice.domain.repository.MovieRepository

class MovieRepositoryImpl(
    private val api: MovieApi
) : MovieRepository {

    override suspend fun getMovies(query: String?, page: Int, limit: Int): List<Movie> {
        return try {
            val response = if (query.isNullOrBlank()) {
                api.getTopMovies(type = "TOP_250_BEST_FILMS", page = page)
            } else {
                val trimmedQuery = query.trim()
                if (trimmedQuery.isBlank()) {
                    api.getTopMovies(type = "TOP_250_BEST_FILMS", page = page)
                } else {
                    android.util.Log.d("MovieRepositoryImpl", "Searching with query: '$trimmedQuery'")
                    api.searchMovies(keyword = trimmedQuery, page = page)
                }
            }
            android.util.Log.d("MovieRepositoryImpl", "Response received, films count: ${response.films?.size ?: 0}")
            response.films?.map { it.toDomain() } ?: emptyList()
        } catch (e: Exception) {
            android.util.Log.e("MovieRepositoryImpl", "Error in getMovies with query: '$query'", e)
            android.util.Log.e("MovieRepositoryImpl", "Exception: ${e.javaClass.simpleName}, message: ${e.message}")
            e.printStackTrace()
            throw e
        }
    }

    override suspend fun getMovieDetails(id: Int): Movie {
        val response: MovieDetailsDto = api.getMovieDetails(id)
        val actors = try {
            val staffResponse = api.getMovieStaff(filmId = id)
            staffResponse
                .filter { it.professionKey == "ACTOR" }
                .mapNotNull { it.nameRu ?: it.nameEn }
                .take(10)
        } catch (e: Exception) {
            emptyList()
        }
        return response.toDomain(actors)
    }
}
