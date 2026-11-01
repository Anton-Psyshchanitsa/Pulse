package com.pulse.mobile.domain.model

enum class ThemePreference {
    SYSTEM,
    LIGHT,
    DARK
}

enum class AppLanguage {
    SYSTEM,
    ENGLISH,
    RUSSIAN
}

data class AppSettings(
    val theme: ThemePreference = ThemePreference.SYSTEM,
    val language: AppLanguage = AppLanguage.SYSTEM,
    val notificationsEnabled: Boolean = false,
    val criticalAlertsOnly: Boolean = true
)
