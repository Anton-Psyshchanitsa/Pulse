package com.pulse.mobile.domain.repository

import com.pulse.mobile.domain.model.AppLanguage
import com.pulse.mobile.domain.model.AppSettings
import com.pulse.mobile.domain.model.ThemePreference
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    fun observeSettings(): Flow<AppSettings>
    suspend fun setTheme(theme: ThemePreference)
    suspend fun setLanguage(language: AppLanguage)
    suspend fun setNotificationsEnabled(enabled: Boolean)
    suspend fun setCriticalAlertsOnly(enabled: Boolean)
}
