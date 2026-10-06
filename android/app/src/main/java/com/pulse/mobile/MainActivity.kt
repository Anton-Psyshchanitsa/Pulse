package com.pulse.mobile

import android.os.Bundle
import androidx.appcompat.app.AppCompatDelegate
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.core.os.LocaleListCompat
import com.pulse.mobile.domain.model.AppLanguage
import com.pulse.mobile.domain.model.ThemePreference
import com.pulse.mobile.presentation.PulseViewModel
import com.pulse.mobile.presentation.PulseViewModelFactory
import com.pulse.mobile.presentation.SettingsViewModel
import com.pulse.mobile.presentation.SettingsViewModelFactory
import com.pulse.mobile.ui.PulseApp
import com.pulse.mobile.ui.theme.PulseTheme

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val application = application as PulseApplication
            val settingsViewModel: SettingsViewModel = viewModel(
                factory = SettingsViewModelFactory(application.settingsRepository)
            )
            val settingsState by settingsViewModel.uiState.collectAsStateWithLifecycle()
            val settings = settingsState.settings
            LaunchedEffect(settings.language) {
                val locales = when (settings.language) {
                    AppLanguage.SYSTEM -> LocaleListCompat.getEmptyLocaleList()
                    AppLanguage.ENGLISH -> LocaleListCompat.forLanguageTags("en")
                    AppLanguage.RUSSIAN -> LocaleListCompat.forLanguageTags("ru")
                }
                if (AppCompatDelegate.getApplicationLocales() != locales) {
                    AppCompatDelegate.setApplicationLocales(locales)
                }
            }
            PulseTheme(
                darkTheme = when (settings.theme) {
                    ThemePreference.SYSTEM -> null
                    ThemePreference.LIGHT -> false
                    ThemePreference.DARK -> true
                }
            ) {
                val viewModel: PulseViewModel = viewModel(
                    factory = PulseViewModelFactory(application.eventRepository)
                )
                PulseApp(viewModel, settingsViewModel, settingsState)
            }
        }
    }
}
