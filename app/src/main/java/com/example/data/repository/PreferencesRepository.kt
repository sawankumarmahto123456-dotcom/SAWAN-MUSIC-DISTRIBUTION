package com.example.data.repository

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.i18n.AppLanguage
import com.example.ui.theme.AccentPreset
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "sawan_preferences")

data class AppPreferences(
    val sessionUid: String? = null,
    val demoModeEnabled: Boolean = false,
    val themeMode: ThemeMode = ThemeMode.DARK,
    val accentPreset: AccentPreset = AccentPreset.ELECTRIC_SAPPHIRE,
    val soundsEnabled: Boolean = true,
    val animationsEnabled: Boolean = true,
    val language: AppLanguage = AppLanguage.EN,
    val pushNotificationsEnabled: Boolean = true,
    val notificationSoundsEnabled: Boolean = true
)

class PreferencesRepository(private val context: Context) {
    private object Keys {
        val SESSION_UID = stringPreferencesKey("session_uid")
        val DEMO_MODE = booleanPreferencesKey("demo_mode_enabled")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ACCENT_PRESET = stringPreferencesKey("accent_preset")
        val SOUNDS_ENABLED = booleanPreferencesKey("sounds_enabled")
        val ANIMATIONS_ENABLED = booleanPreferencesKey("animations_enabled")
        val LANGUAGE = stringPreferencesKey("language")
        val PUSH_ENABLED = booleanPreferencesKey("push_notifications_enabled")
        val NOTIF_SOUND = booleanPreferencesKey("notification_sounds_enabled")
    }

    val preferences: Flow<AppPreferences> = context.dataStore.data.map { prefs ->
        AppPreferences(
            sessionUid = prefs[Keys.SESSION_UID]?.takeIf { it.isNotBlank() },
            demoModeEnabled = prefs[Keys.DEMO_MODE] ?: false,
            themeMode = ThemeMode.entries.firstOrNull { it.name == prefs[Keys.THEME_MODE] } ?: ThemeMode.DARK,
            accentPreset = AccentPreset.entries.firstOrNull { it.name == prefs[Keys.ACCENT_PRESET] } ?: AccentPreset.ELECTRIC_SAPPHIRE,
            soundsEnabled = prefs[Keys.SOUNDS_ENABLED] ?: true,
            animationsEnabled = prefs[Keys.ANIMATIONS_ENABLED] ?: true,
            language = AppLanguage.entries.firstOrNull { it.name == prefs[Keys.LANGUAGE] } ?: AppLanguage.EN,
            pushNotificationsEnabled = prefs[Keys.PUSH_ENABLED] ?: true,
            notificationSoundsEnabled = prefs[Keys.NOTIF_SOUND] ?: true
        )
    }

    suspend fun setSessionUid(uid: String?) {
        context.dataStore.edit { prefs ->
            if (uid.isNullOrBlank()) prefs.remove(Keys.SESSION_UID)
            else prefs[Keys.SESSION_UID] = uid
        }
    }

    suspend fun setDemoMode(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DEMO_MODE] = enabled }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setAccentPreset(preset: AccentPreset) {
        context.dataStore.edit { it[Keys.ACCENT_PRESET] = preset.name }
    }

    suspend fun setSoundsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SOUNDS_ENABLED] = enabled }
    }

    suspend fun setAnimationsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.ANIMATIONS_ENABLED] = enabled }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.LANGUAGE] = language.name }
    }

    suspend fun setPushNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.PUSH_ENABLED] = enabled }
    }

    suspend fun setNotificationSoundsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.NOTIF_SOUND] = enabled }
    }
}
