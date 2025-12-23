package com.example.practice

data class Movie(
    val id: Int,
    val title: String,
    val year: Int,
    val genre: String,
    val rating: Double,
    val description: String,
    val posterUrl: String? = null,
    val actors: List<String> = emptyList()
)

val mockMovies = listOf(
    Movie(
        id = 1,
        title = "Inception",
        year = 2010,
        genre = "Sci‑Fi, Thriller",
        rating = 8.8,
        description = "Вор, умеющий проникать в сны, получает задачу по внедрению идеи в подсознание наследника корпорации.",
        posterUrl = null
    ),
    Movie(
        id = 2,
        title = "Interstellar",
        year = 2014,
        genre = "Sci‑Fi, Drama",
        rating = 8.6,
        description = "Команда исследователей отправляется через червоточину в космосе, чтобы найти новый дом для человечества.",
        posterUrl = null
    ),
    Movie(
        id = 3,
        title = "The Dark Knight",
        year = 2008,
        genre = "Action, Crime",
        rating = 9.0,
        description = "Бэтмен сталкивается с Джокером — преступным гением, бросающим вызов порядку и морали в Готэме.",
        posterUrl = null
    ),
    Movie(
        id = 4,
        title = "Blade Runner 2049",
        year = 2017,
        genre = "Sci‑Fi, Mystery",
        rating = 8.0,
        description = "Новый бегущий по лезвию раскрывает тайну, способную изменить баланс сил между людьми и репликантами.",
        posterUrl = null
    )
)
