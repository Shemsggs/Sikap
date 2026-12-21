package com.sikap.reviewer.domain

import kotlinx.coroutines.flow.Flow

interface ThemePreferences {
    val theme: Flow<ThemeMode>
    suspend fun saveTheme(theme: ThemeMode)
}
