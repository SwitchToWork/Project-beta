package com.pebblify.tg.core

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore by preferencesDataStore(name = "settings")

/** The Telegram API credentials, the theme, and nothing else. */
class SettingsStore(private val context: Context) {
    private val apiIdKey = intPreferencesKey("api_id")
    private val apiHashKey = stringPreferencesKey("api_hash")
    private val themeKey = stringPreferencesKey("theme")

    val apiId: Flow<Int> = context.settingsDataStore.data.map { it[apiIdKey] ?: 0 }
    val apiHash: Flow<String> = context.settingsDataStore.data.map { it[apiHashKey].orEmpty() }
    val theme: Flow<String> = context.settingsDataStore.data.map { it[themeKey] ?: THEME_SYSTEM }

    suspend fun saveCredentials(apiId: Int, apiHash: String) {
        context.settingsDataStore.edit {
            it[apiIdKey] = apiId
            it[apiHashKey] = apiHash.trim()
        }
    }

    suspend fun setTheme(value: String) {
        context.settingsDataStore.edit { it[themeKey] = value }
    }

    companion object {
        const val THEME_SYSTEM = "system"
        const val THEME_LIGHT = "light"
        const val THEME_DARK = "dark"
    }
}
