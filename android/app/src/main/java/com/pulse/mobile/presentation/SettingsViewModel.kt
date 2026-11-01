package com.pulse.mobile.presentation

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pulse.mobile.domain.model.AppLanguage
import com.pulse.mobile.domain.model.AppSettings
import com.pulse.mobile.domain.model.ThemePreference
import com.pulse.mobile.domain.repository.SettingsRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SettingsUiState(
    val settings: AppSettings = AppSettings(),
    val error: Boolean = false
)

class SettingsViewModel(
    private val settingsRepository: SettingsRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            settingsRepository.observeSettings()
                .catch { exception ->
                    Log.e(TAG, "Failed to read saved settings", exception)
                    _uiState.update { it.copy(error = true) }
                }
                .collect { settings ->
                    _uiState.update { it.copy(settings = settings, error = false) }
                }
        }
    }

    fun setTheme(theme: ThemePreference) {
        updateSettings { settingsRepository.setTheme(theme) }
    }

    fun setLanguage(language: AppLanguage) {
        updateSettings { settingsRepository.setLanguage(language) }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        updateSettings { settingsRepository.setNotificationsEnabled(enabled) }
    }

    fun setCriticalAlertsOnly(enabled: Boolean) {
        updateSettings { settingsRepository.setCriticalAlertsOnly(enabled) }
    }

    private fun updateSettings(update: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                update()
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (exception: Exception) {
                Log.e(TAG, "Failed to save settings", exception)
                _uiState.update { it.copy(error = true) }
            }
        }
    }

    private companion object {
        const val TAG = "PulseSettings"
    }
}

class SettingsViewModelFactory(
    private val settingsRepository: SettingsRepository
) : androidx.lifecycle.ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass == SettingsViewModel::class.java)
        return modelClass.cast(SettingsViewModel(settingsRepository))
    }
}
