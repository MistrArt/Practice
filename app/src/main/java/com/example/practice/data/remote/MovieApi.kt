package com.example.practice.data.remote

import com.example.practice.data.remote.dto.MovieDetailsDto
import com.example.practice.data.remote.dto.MovieListResponseDto
import com.example.practice.data.remote.dto.StaffDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface MovieApi {

    @GET("v2.2/films/top")
    suspend fun getTopMovies(
        @Query("type") type: String = "TOP_250_BEST_FILMS",
        @Query("page") page: Int = 1
    ): MovieListResponseDto

    @GET("v2.1/films/search-by-keyword")
    suspend fun searchMovies(
        @Query("keyword") keyword: String,
        @Query("page") page: Int = 1
    ): MovieListResponseDto

    @GET("v2.2/films/{id}")
    suspend fun getMovieDetails(
        @Path("id") id: Int
    ): MovieDetailsDto

    @GET("v1/staff")
    suspend fun getMovieStaff(
        @Query("filmId") filmId: Int
    ): List<StaffDto>
}
