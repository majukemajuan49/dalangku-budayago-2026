package com.undip.dalangku.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.undip.dalangku.data.model.AccessibilitySettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = "accessibility_settings"
)

/**
 * Repository penyimpanan preferensi aksesibilitas menggunakan DataStore Preferences.
 * Menyimpan: autoVoiceGuide, hapticEnabled, speechRate (0.8f/1.0f/1.2f), largeText.
 */
class SettingsRepository(private val context: Context) {

    private object Keys {
        val AUTO_VOICE_GUIDE = booleanPreferencesKey("auto_voice_guide")
        val HAPTIC_ENABLED = booleanPreferencesKey("haptic_enabled")
        val SPEECH_RATE = floatPreferencesKey("speech_rate")
        val LARGE_TEXT = booleanPreferencesKey("large_text")
    }

    /**
     * Flow yang memancarkan [AccessibilitySettings] terbaru setiap ada perubahan.
     */
    val settingsFlow: Flow<AccessibilitySettings> = context.dataStore.data.map { prefs ->
        AccessibilitySettings(
            autoVoiceGuide = prefs[Keys.AUTO_VOICE_GUIDE] ?: true,
            hapticEnabled = prefs[Keys.HAPTIC_ENABLED] ?: true,
            speechRate = prefs[Keys.SPEECH_RATE] ?: 1.0f,
            largeText = prefs[Keys.LARGE_TEXT] ?: false
        )
    }

    suspend fun setAutoVoiceGuide(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AUTO_VOICE_GUIDE] = enabled }
    }

    suspend fun setHapticEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.HAPTIC_ENABLED] = enabled }
    }

    suspend fun setSpeechRate(rate: Float) {
        context.dataStore.edit { it[Keys.SPEECH_RATE] = rate }
    }

    suspend fun setLargeText(enabled: Boolean) {
        context.dataStore.edit { it[Keys.LARGE_TEXT] = enabled }
    }
}
