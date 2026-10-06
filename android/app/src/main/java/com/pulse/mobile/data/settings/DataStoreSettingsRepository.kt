package com.pulse.mobile.data.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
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
                    ?: AppLanguage.SYSTEM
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

    private companion object {
        val THEME_KEY = stringPreferencesKey("theme")
        val LANGUAGE_KEY = stringPreferencesKey("language")
    }
}
