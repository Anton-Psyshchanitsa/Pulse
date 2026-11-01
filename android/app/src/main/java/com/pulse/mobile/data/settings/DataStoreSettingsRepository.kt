package com.pulse.mobile.data.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.pulse.mobile.domain.model.AppLanguage
import com.pulse.mobile.domain.model.AppSettings
import com.pulse.mobile.domain.model.ThemePreference
import com.pulse.mobile.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "pulse-settings"
)

class DataStoreSettingsRepository internal constructor(
    private val dataStore: DataStore<Preferences>
) : SettingsRepository {
    constructor(context: Context) : this(context.applicationContext.settingsDataStore)

    override fun observeSettings(): Flow<AppSettings> =
        dataStore.data.map { preferences ->
            AppSettings(
                theme = preferences[THEME_KEY]?.let(ThemePreference::valueOf)
                    ?: ThemePreference.SYSTEM,
                language = preferences[LANGUAGE_KEY]?.let(AppLanguage::valueOf)
                    ?: AppLanguage.SYSTEM,
                notificationsEnabled = preferences[NOTIFICATIONS_ENABLED_KEY] ?: false,
                criticalAlertsOnly = preferences[CRITICAL_ALERTS_ONLY_KEY] ?: true
            )
        }

    override suspend fun setTheme(theme: ThemePreference) {
        dataStore.edit { preferences ->
            preferences[THEME_KEY] = theme.name
        }
    }

    override suspend fun setLanguage(language: AppLanguage) {
        dataStore.edit { preferences ->
            preferences[LANGUAGE_KEY] = language.name
        }
    }

    override suspend fun setNotificationsEnabled(enabled: Boolean) {
        dataStore.edit { it[NOTIFICATIONS_ENABLED_KEY] = enabled }
    }

    override suspend fun setCriticalAlertsOnly(enabled: Boolean) {
        dataStore.edit { it[CRITICAL_ALERTS_ONLY_KEY] = enabled }
    }

    private companion object {
        val THEME_KEY = stringPreferencesKey("theme")
        val LANGUAGE_KEY = stringPreferencesKey("language")
        val NOTIFICATIONS_ENABLED_KEY = booleanPreferencesKey("notifications_enabled")
        val CRITICAL_ALERTS_ONLY_KEY = booleanPreferencesKey("critical_alerts_only")
    }
}
