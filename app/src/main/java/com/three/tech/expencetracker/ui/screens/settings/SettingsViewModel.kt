package com.three.tech.expencetracker.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.three.tech.expencetracker.domain.model.ThemeMode
import com.three.tech.expencetracker.domain.model.UserPreferences
import com.three.tech.expencetracker.domain.repository.ExpenseRepository
import com.three.tech.expencetracker.domain.repository.PreferencesRepository
import com.three.tech.expencetracker.domain.repository.SplitwiseRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val preferencesRepository: PreferencesRepository,
    private val expenseRepository: ExpenseRepository,
    private val splitwiseRepository: SplitwiseRepository
) : ViewModel() {

    val preferences: StateFlow<UserPreferences> = preferencesRepository.observePreferences()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = UserPreferences()
        )

    fun updateUserName(name: String) {
        viewModelScope.launch { preferencesRepository.updateUserName(name) }
    }

    fun updateCurrency(symbol: String, code: String) {
        viewModelScope.launch { preferencesRepository.updateCurrency(symbol, code) }
    }

    fun updateIncomeTarget(target: Double) {
        viewModelScope.launch { preferencesRepository.updateMonthlyIncomeTarget(target) }
    }

    fun updateThemeMode(mode: ThemeMode) {
        viewModelScope.launch { preferencesRepository.updateThemeMode(mode) }
    }

    fun updateDynamicColor(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.updateDynamicColorEnabled(enabled) }
    }

    fun clearAllData() {
        viewModelScope.launch {
            expenseRepository.clearAllExpenseData()
            splitwiseRepository.clearAllSplitwiseData()
        }
    }
}
