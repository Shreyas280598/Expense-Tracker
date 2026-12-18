package com.three.tech.expencetracker.ui.screens.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.three.tech.expencetracker.domain.model.ThemeMode
import com.three.tech.expencetracker.domain.model.UserPreferences
import com.three.tech.expencetracker.domain.repository.PreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val preferencesRepository: PreferencesRepository
) : ViewModel() {

    val preferences: StateFlow<UserPreferences> = preferencesRepository.observePreferences()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = UserPreferences()
        )

    fun previewThemeMode(mode: ThemeMode) {
        viewModelScope.launch { preferencesRepository.updateThemeMode(mode) }
    }

    fun previewDynamicColor(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.updateDynamicColorEnabled(enabled) }
    }

    fun completeOnboarding(
        userName: String,
        currencySymbol: String,
        currencyCode: String,
        themeMode: ThemeMode,
        dynamicColorEnabled: Boolean,
        onFinished: () -> Unit
    ) {
        viewModelScope.launch {
            preferencesRepository.updateUserName(userName)
            preferencesRepository.updateCurrency(currencySymbol, code = currencyCode)
            preferencesRepository.updateThemeMode(themeMode)
            preferencesRepository.updateDynamicColorEnabled(dynamicColorEnabled)
            preferencesRepository.setOnboardingCompleted(true)
            onFinished()
        }
    }

    fun skipOnboarding(onFinished: () -> Unit) {
        viewModelScope.launch {
            preferencesRepository.setOnboardingCompleted(true)
            onFinished()
        }
    }
}
