package com.example.practice

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.practice.data.local.FilterSettings
import com.example.practice.data.remote.MovieApi
import com.example.practice.data.repository.MovieRepositoryImpl
import com.example.practice.domain.usecase.GetMoviesUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

sealed class MoviesUiState {
    data object Loading : MoviesUiState()
    data class Success(val movies: List<Movie>) : MoviesUiState()
    data class Error(val message: String) : MoviesUiState()
}

class MoviesViewModel : ViewModel() {

    companion object {
        private const val API_KEY = "2bf40a6e-cefe-4dac-bff9-964537d602f2"
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(object : Interceptor {
            override fun intercept(chain: Interceptor.Chain): Response {
                val originalRequest = chain.request()
                
                val newRequest = originalRequest.newBuilder()
                    .removeHeader("X-API-KEY")
                    .removeHeader("Content-Type")
                    .addHeader("X-API-KEY", API_KEY)
                    .addHeader("Content-Type", "application/json")
                    .build()
                
                android.util.Log.d("MoviesViewModel", "Request URL: ${newRequest.url}")
                android.util.Log.d("MoviesViewModel", "API Key: $API_KEY")
                android.util.Log.d("MoviesViewModel", "Headers: ${newRequest.headers}")
                
                val response = chain.proceed(newRequest)
                
                android.util.Log.d("MoviesViewModel", "Response code: ${response.code}")
                android.util.Log.d("MoviesViewModel", "Response message: ${response.message}")
                
                if (!response.isSuccessful) {
                    val responseBody = response.peekBody(1024).string()
                    android.util.Log.e("MoviesViewModel", "Error response body: $responseBody")
                }
                
                return response
            }
        })
        .build()

    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl("https://kinopoiskapiunofficial.tech/api/")
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private val api: MovieApi = retrofit.create(MovieApi::class.java)
    private val repository = MovieRepositoryImpl(api)
    private val getMoviesUseCase = GetMoviesUseCase(repository)

    private val _uiState = MutableStateFlow<MoviesUiState>(MoviesUiState.Success(emptyList()))
    val uiState: StateFlow<MoviesUiState> = _uiState.asStateFlow()

    private val _movies = MutableStateFlow<List<Movie>>(emptyList())
    val movies: StateFlow<List<Movie>> = _movies.asStateFlow()

    private val _movieDetailsCache = mutableMapOf<Int, Movie>()

    private fun applyFilters(movies: List<Movie>, filters: FilterSettings): List<Movie> {
        return movies.filter { movie ->
            // Фильтр по жанру (если указан)
            val genreMatch = filters.genre.isBlank() || 
                movie.genre.contains(filters.genre, ignoreCase = true)
            
            // Фильтр по минимальной оценке
            val ratingMatch = movie.rating >= filters.minRating
            
            // Фильтр по названию (если указан)
            val titleMatch = filters.title.isBlank() || 
                movie.title.contains(filters.title, ignoreCase = true)
            
            genreMatch && ratingMatch && titleMatch
        }
    }

    fun loadMovies(query: String? = null, page: Int = 1, limit: Int = 20, filters: FilterSettings? = null) {
        viewModelScope.launch(Dispatchers.IO) {
            _uiState.value = MoviesUiState.Loading
            try {
                android.util.Log.d("MoviesViewModel", "Loading movies with query: '$query'")
                var result = getMoviesUseCase(query, page, limit)
                android.util.Log.d("MoviesViewModel", "Loaded ${result.size} movies")
                
                // Применяем фильтры, если они указаны
                filters?.let {
                    android.util.Log.d("MoviesViewModel", "Applying filters: genre='${it.genre}', minRating=${it.minRating}, title='${it.title}'")
                    result = applyFilters(result, it)
                    android.util.Log.d("MoviesViewModel", "After filtering: ${result.size} movies")
                }
                
                _movies.value = result
                _uiState.value = MoviesUiState.Success(result)
            } catch (e: Exception) {
                android.util.Log.e("MoviesViewModel", "Error loading movies", e)
                android.util.Log.e("MoviesViewModel", "Exception type: ${e.javaClass.simpleName}")
                android.util.Log.e("MoviesViewModel", "Exception message: ${e.message}")
                e.printStackTrace()
                
                val errorMessage = when {
                    e.message?.contains("401") == true || e.message?.contains("Unauthorized") == true -> 
                        "Неверный API ключ. Проверь API_KEY в MoviesViewModel. Ошибка: ${e.message}"
                    e.message?.contains("403") == true || e.message?.contains("Forbidden") == true -> 
                        "Доступ запрещен. Проверь API ключ. Ошибка: ${e.message}"
                    e.message?.contains("429") == true -> 
                        "Превышен лимит запросов. Попробуй позже"
                    e.message?.contains("null") == true || e.message?.contains("string") == true ->
                        "Ошибка при поиске. Попробуй другой запрос или проверь подключение к интернету"
                    else -> 
                        "Не удалось загрузить фильмы: ${e.message ?: e.javaClass.simpleName}"
                }
                _uiState.value = MoviesUiState.Error(errorMessage)
            }
        }
    }

    fun getMovieById(id: Int): Movie? =
        _movies.value.firstOrNull { it.id == id }

    suspend fun loadMovieDetails(id: Int): Movie? {
        _movieDetailsCache[id]?.let {
            android.util.Log.d("MoviesViewModel", "Using cached details for movie $id")
            return it
        }

        return try {
            android.util.Log.d("MoviesViewModel", "Loading details for movie $id")
            val details = repository.getMovieDetails(id)
            android.util.Log.d("MoviesViewModel", "Loaded details: title=${details.title}, description=${details.description.take(50)}...")
            _movieDetailsCache[id] = details
            details
        } catch (e: Exception) {
            android.util.Log.e("MoviesViewModel", "Error loading movie details for id $id", e)
            val fallback = getMovieById(id)
            android.util.Log.d("MoviesViewModel", "Using fallback movie: ${fallback?.title}")
            fallback
        }
    }
}
