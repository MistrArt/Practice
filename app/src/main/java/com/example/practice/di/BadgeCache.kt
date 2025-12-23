package com.example.practice.di

import com.example.practice.data.local.FilterSettings

/**
 * Кэш для хранения информации о необходимости показа бейджа.
 * Используется для экранов списка фильмов и настроек фильтрации.
 */
class BadgeCache {
    private var hasActiveFilters: Boolean = false

    /**
     * Проверяет, есть ли активные фильтры (не дефолтное состояние)
     */
    fun hasActiveFilters(settings: FilterSettings): Boolean {
        return settings.genre.isNotBlank() || 
               settings.minRating > 0f || 
               settings.title.isNotBlank()
    }

    /**
     * Обновляет состояние бейджа на основе текущих настроек фильтрации
     */
    fun updateBadgeState(settings: FilterSettings) {
        hasActiveFilters = hasActiveFilters(settings)
    }

    /**
     * Возвращает текущее состояние бейджа
     */
    fun shouldShowBadge(): Boolean = hasActiveFilters

    /**
     * Сбрасывает состояние бейджа
     */
    fun reset() {
        hasActiveFilters = false
    }
}

