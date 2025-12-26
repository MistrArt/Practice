package com.example.practice.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "filter_preferences")

data class FilterSettings(
    val genre: String = "",
    val minRating: Float = 0f,
    val title: String = ""
)

class FilterPreferences(private val context: Context) {
    companion object {
        private val GENRE_KEY = stringPreferencesKey("genre")
        private val MIN_RATING_KEY = floatPreferencesKey("min_rating")
        private val TITLE_KEY = stringPreferencesKey("title")
    }

    val filterSettings: Flow<FilterSettings> = context.dataStore.data.map { preferences ->
        FilterSettings(
            genre = preferences[GENRE_KEY] ?: "",
            minRating = preferences[MIN_RATING_KEY] ?: 0f,
            title = preferences[TITLE_KEY] ?: ""
        )
    }

    suspend fun saveFilterSettings(settings: FilterSettings) {
        context.dataStore.edit { preferences ->
            preferences[GENRE_KEY] = settings.genre
            preferences[MIN_RATING_KEY] = settings.minRating
            preferences[TITLE_KEY] = settings.title
        }
    }

    suspend fun clearFilterSettings() {
        context.dataStore.edit { preferences ->
            preferences.clear()
        }
    }
}

