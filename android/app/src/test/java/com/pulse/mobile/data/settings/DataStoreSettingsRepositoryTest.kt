package com.pulse.mobile.data.settings

import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import com.pulse.mobile.domain.model.AppLanguage
import com.pulse.mobile.domain.model.AppSettings
import com.pulse.mobile.domain.model.ThemePreference
import androidx.datastore.core.DataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class DataStoreSettingsRepositoryTest {
    @Test
    fun storesThemeAndLanguagePreferences() = runBlocking {
        val repository = DataStoreSettingsRepository(InMemoryPreferencesDataStore())

        assertEquals(AppSettings(), repository.observeSettings().first())
        repository.setTheme(ThemePreference.DARK)
        repository.setLanguage(AppLanguage.RUSSIAN)

        assertEquals(
            AppSettings(theme = ThemePreference.DARK, language = AppLanguage.RUSSIAN),
            repository.observeSettings().first()
        )
    }

    private class InMemoryPreferencesDataStore : DataStore<Preferences> {
        private val preferences = MutableStateFlow(emptyPreferences())

        override val data: Flow<Preferences> = preferences

        override suspend fun updateData(
            transform: suspend (t: Preferences) -> Preferences
        ): Preferences {
            val updated = transform(preferences.value)
            preferences.value = updated
            return updated
        }
    }
}
