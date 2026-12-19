package com.example.core

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.olymposDataStore by preferencesDataStore(name = "olympos_prefs")

data class OlymposPreferences(
    val languageCode: String = LocaleHelper.defaultLanguage(),
    val onboardingCompleted: Boolean = false,
    val hapticsEnabled: Boolean = true,
    val cadenceEnabled: Boolean = true,
    val defaultRestSeconds: Int = 90
)

class PreferencesManager(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language_code")
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val HAPTICS = booleanPreferencesKey("haptics_enabled")
        val CADENCE = booleanPreferencesKey("cadence_enabled")
        val REST_SECONDS = intPreferencesKey("default_rest_seconds")
    }

    val preferencesFlow: Flow<OlymposPreferences> = context.olymposDataStore.data.map { prefs ->
        OlymposPreferences(
            languageCode = prefs[Keys.LANGUAGE] ?: LocaleHelper.defaultLanguage(),
            onboardingCompleted = prefs[Keys.ONBOARDING_DONE] ?: false,
            hapticsEnabled = prefs[Keys.HAPTICS] ?: true,
            cadenceEnabled = prefs[Keys.CADENCE] ?: true,
            defaultRestSeconds = (prefs[Keys.REST_SECONDS] ?: 90).coerceIn(60, 120)
        )
    }

    suspend fun setLanguage(code: String) {
        context.olymposDataStore.edit { it[Keys.LANGUAGE] = code }
    }

    suspend fun setOnboardingCompleted(done: Boolean) {
        context.olymposDataStore.edit { it[Keys.ONBOARDING_DONE] = done }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.olymposDataStore.edit { it[Keys.HAPTICS] = enabled }
    }

    suspend fun setCadenceEnabled(enabled: Boolean) {
        context.olymposDataStore.edit { it[Keys.CADENCE] = enabled }
    }

    suspend fun setDefaultRestSeconds(seconds: Int) {
        context.olymposDataStore.edit { it[Keys.REST_SECONDS] = seconds.coerceIn(60, 120) }
    }

    suspend fun resetAll() {
        context.olymposDataStore.edit { prefs ->
            val lang = prefs[Keys.LANGUAGE] ?: LocaleHelper.defaultLanguage()
            prefs.clear()
            prefs[Keys.LANGUAGE] = lang
        }
    }
}
