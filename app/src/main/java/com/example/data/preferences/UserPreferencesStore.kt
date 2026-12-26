package com.example.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.dataStore by preferencesDataStore(name = "jesa_gym_prefs")

class UserPreferencesStore(private val context: Context) {
    private val keyLanguage = stringPreferencesKey("app_language")
    private val keyDarkMode = booleanPreferencesKey("ambient_blue_glow_v3")

    val languageFlow: Flow<AppLanguage> = context.dataStore.data
        .catch { e ->
            if (e is IOException) emit(emptyPreferences()) else throw e
        }
        .map { prefs ->
            val code = prefs[keyLanguage] ?: AppLanguage.ENGLISH.code
            AppLanguage.entries.firstOrNull { it.code == code } ?: AppLanguage.ENGLISH
        }

    // Default to the flagship deep matte black & navy luxury dark theme
    val darkModeFlow: Flow<Boolean> = context.dataStore.data
        .catch { e ->
            if (e is IOException) emit(emptyPreferences()) else throw e
        }
        .map { prefs ->
            prefs[keyDarkMode] ?: true
        }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { prefs ->
            prefs[keyLanguage] = language.code
        }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[keyDarkMode] = enabled
        }
    }
}
