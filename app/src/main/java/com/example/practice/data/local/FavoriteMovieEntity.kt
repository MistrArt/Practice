package com.example.practice.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.practice.Movie

@Entity(tableName = "favorite_movies")
data class FavoriteMovieEntity(
    @PrimaryKey
    val id: Int,
    val title: String,
    val year: Int,
    val genre: String,
    val rating: Double,
    val description: String,
    val posterUrl: String? = null,
    val actorsJson: String = "[]" // JSON строка для списка актеров
)

fun FavoriteMovieEntity.toMovie(): Movie {
    return Movie(
        id = id,
        title = title,
        year = year,
        genre = genre,
        rating = rating,
        description = description,
        posterUrl = posterUrl,
        actors = parseActorsJson(actorsJson)
    )
}

fun Movie.toFavoriteMovieEntity(): FavoriteMovieEntity {
    return FavoriteMovieEntity(
        id = id,
        title = title,
        year = year,
        genre = genre,
        rating = rating,
        description = description,
        posterUrl = posterUrl,
        actorsJson = actorsToJson(actors)
    )
}

private fun parseActorsJson(json: String): List<String> {
    return try {
        if (json.isEmpty() || json == "[]") {
            emptyList()
        } else {
            // Простой парсинг JSON массива строк
            json.removePrefix("[").removeSuffix("]")
                .split(",")
                .map { it.trim().removeSurrounding("\"") }
                .filter { it.isNotEmpty() }
        }
    } catch (e: Exception) {
        emptyList()
    }
}

private fun actorsToJson(actors: List<String>): String {
    return if (actors.isEmpty()) {
        "[]"
    } else {
        "[" + actors.joinToString(",") { "\"$it\"" } + "]"
    }
}

