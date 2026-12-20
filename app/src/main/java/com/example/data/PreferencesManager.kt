package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "noor_tasbeeh_prefs")

data class UserPreferences(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val dailyTarget: Long = 300L,
    val vibrationEnabled: Boolean = true,
    val vibrationStrength: Int = 2, // 1 = Light, 2 = Medium, 3 = Strong
    val soundEnabled: Boolean = false,
    val keepScreenOn: Boolean = true,
    val activeTasbeehId: Long = 1L,
    val lastBackupMillis: Long = 0L
)

class PreferencesManager(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val DAILY_TARGET = longPreferencesKey("daily_target")
        val VIBRATION_ENABLED = booleanPreferencesKey("vibration_enabled")
        val VIBRATION_STRENGTH = intPreferencesKey("vibration_strength")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on")
        val ACTIVE_TASBEEH_ID = longPreferencesKey("active_tasbeeh_id")
        val LAST_BACKUP_MILLIS = longPreferencesKey("last_backup_millis")
    }

    val preferences: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            themeMode = runCatching {
                ThemeMode.valueOf(prefs[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.name)
            }.getOrDefault(ThemeMode.SYSTEM),
            dailyTarget = (prefs[Keys.DAILY_TARGET] ?: 300L).coerceAtLeast(1L),
            vibrationEnabled = prefs[Keys.VIBRATION_ENABLED] ?: true,
            vibrationStrength = (prefs[Keys.VIBRATION_STRENGTH] ?: 2).coerceIn(1, 3),
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: false,
            keepScreenOn = prefs[Keys.KEEP_SCREEN_ON] ?: true,
            activeTasbeehId = prefs[Keys.ACTIVE_TASBEEH_ID] ?: 1L,
            lastBackupMillis = prefs[Keys.LAST_BACKUP_MILLIS] ?: 0L
        )
    }

    suspend fun getSnapshot(): UserPreferences = preferences.first()

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setDailyTarget(target: Long) {
        context.dataStore.edit { it[Keys.DAILY_TARGET] = target.coerceIn(1L, 1_000_000L) }
    }

    suspend fun setVibrationEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.VIBRATION_ENABLED] = enabled }
    }

    suspend fun setVibrationStrength(strength: Int) {
        context.dataStore.edit { it[Keys.VIBRATION_STRENGTH] = strength.coerceIn(1, 3) }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
    }

    suspend fun setKeepScreenOn(keepOn: Boolean) {
        context.dataStore.edit { it[Keys.KEEP_SCREEN_ON] = keepOn }
    }

    suspend fun setActiveTasbeehId(id: Long) {
        context.dataStore.edit { it[Keys.ACTIVE_TASBEEH_ID] = id }
    }

    suspend fun setLastBackupMillis(timestamp: Long) {
        context.dataStore.edit { it[Keys.LAST_BACKUP_MILLIS] = timestamp }
    }
}
