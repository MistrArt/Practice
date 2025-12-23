package com.example.practice.data.remote.dto

import com.example.practice.Movie

data class MovieDto(
    val filmId: Int?,
    val nameRu: String?,
    val nameEn: String?,
    val year: Int?,
    val rating: String?,
    val genres: List<GenreDto>?,
    val description: String?,
    val posterUrl: String?,
    val posterUrlPreview: String?
)

data class GenreDto(
    val genre: String?
)

data class StaffDto(
    val staffId: Int?,
    val nameRu: String?,
    val nameEn: String?,
    val professionKey: String?,
    val professionText: String?
)

data class MovieListResponseDto(
    val films: List<MovieDto>? = null,
    val pagesCount: Int? = null,
    val keyword: String? = null,
    val total: Int? = null,
    val totalPages: Int? = null
)

data class MovieDetailsDto(
    val kinopoiskId: Int?,
    val nameRu: String?,
    val nameEn: String?,
    val year: Int?,
    val ratingKinopoisk: Double?,
    val genres: List<GenreDto>?,
    val description: String?,
    val posterUrl: String?,
    val posterUrlPreview: String?
)

fun MovieDetailsDto.toDomain(actors: List<String> = emptyList()): Movie {
    val genresString = genres?.joinToString(", ") { it.genre ?: "" } 
        ?.takeIf { it.isNotBlank() } ?: "Не указано"
    
    val ratingValue = ratingKinopoisk ?: 0.0
    
    val title = nameRu ?: nameEn ?: "Без названия"
    
    val yearValue = year ?: 2024
    
    val descriptionValue = description ?: "Описание отсутствует"
    
    val id = kinopoiskId ?: 0
    
    val posterUrlValue = posterUrlPreview ?: posterUrl
    
    return Movie(
        id = id,
        title = title,
        year = yearValue,
        genre = genresString,
        rating = ratingValue,
        description = descriptionValue,
        posterUrl = posterUrlValue,
        actors = actors
    )
}

fun MovieDto.toDomain(): Movie {
    val genresString = genres?.joinToString(", ") { it.genre ?: "" } 
        ?.takeIf { it.isNotBlank() } ?: "Не указано"
    
    val ratingValue = rating?.toDoubleOrNull() ?: 0.0
    
    val title = nameRu ?: nameEn ?: "Без названия"
    
    val yearValue = year ?: 2024
    
    val descriptionValue = description ?: "Описание отсутствует"
    
    val id = filmId ?: 0
    
    val posterUrlValue = posterUrlPreview ?: posterUrl
    
    return Movie(
        id = id,
        title = title,
        year = yearValue,
        genre = genresString,
        rating = ratingValue,
        description = descriptionValue,
        posterUrl = posterUrlValue,
        actors = emptyList()
    )
}
