package com.sikap.reviewer.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.sikap.reviewer.domain.ThemeMode
import com.sikap.reviewer.domain.ThemePreferences
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.map

internal val Context.preferences by preferencesDataStore(name = "settings")
private val themeKey = stringPreferencesKey("theme")

class LocalThemePreferences @Inject constructor(
    @ApplicationContext context: Context,
) : ThemePreferences {
    private val store = context.preferences
    override val theme = store.data.map { ThemeMode.fromStorage(it[themeKey]) }

    override suspend fun saveTheme(theme: ThemeMode) {
        store.edit { it[themeKey] = theme.storageKey }
    }
}

@Module
@InstallIn(SingletonComponent::class)
abstract class PreferencesModule {
    @Binds
    @Singleton
    abstract fun bindThemePreferences(implementation: LocalThemePreferences): ThemePreferences
}
