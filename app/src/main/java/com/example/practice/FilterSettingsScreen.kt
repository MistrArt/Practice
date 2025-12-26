package com.example.practice

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.practice.data.local.FilterPreferences
import com.example.practice.data.local.FilterSettings
import com.example.practice.di.AppContainer
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterSettingsScreen(
    filterPreferences: FilterPreferences,
    onNavigateBack: () -> Unit,
    onFiltersApplied: (FilterSettings) -> Unit,
    modifier: Modifier = Modifier
) {
    val badgeCache = AppContainer.badgeCache
    val savedSettings by filterPreferences.filterSettings.collectAsState(
        initial = FilterSettings()
    )
    
    var genre by remember(savedSettings) { mutableStateOf(savedSettings.genre) }
    var minRating by remember(savedSettings) { mutableStateOf(savedSettings.minRating) }
    var title by remember(savedSettings) { mutableStateOf(savedSettings.title) }
    val scope = rememberCoroutineScope()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Настройки фильтрации") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Назад"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Настройте фильтры для поиска фильмов",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Поле для жанра
            OutlinedTextField(
                value = genre,
                onValueChange = { genre = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Жанр фильма") },
                placeholder = { Text("Например: драма, комедия, боевик") },
                singleLine = true
            )

            // Слайдер для минимальной оценки
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Минимальная оценка: ${String.format("%.1f", minRating)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))
                Slider(
                    value = minRating,
                    onValueChange = { minRating = it },
                    valueRange = 0f..10f,
                    steps = 99, // 0.1 шаг
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Поле для названия фильма
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Название фильма") },
                placeholder = { Text("Введите название фильма...") },
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Кнопка "Готово"
            Button(
                onClick = {
                    scope.launch {
                        val newFilters = FilterSettings(
                            genre = genre.trim(),
                            minRating = minRating,
                            title = title.trim()
                        )
                        filterPreferences.saveFilterSettings(newFilters)
                        badgeCache.updateBadgeState(newFilters)
                        onFiltersApplied(newFilters)
                        onNavigateBack()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Готово")
            }

            // Кнопка "Сбросить фильтры"
            Button(
                onClick = {
                    scope.launch {
                        genre = ""
                        minRating = 0f
                        title = ""
                        val emptyFilters = FilterSettings()
                        filterPreferences.clearFilterSettings()
                        badgeCache.reset()
                        onFiltersApplied(emptyFilters)
                        onNavigateBack()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Сбросить фильтры")
            }
        }
    }
}

