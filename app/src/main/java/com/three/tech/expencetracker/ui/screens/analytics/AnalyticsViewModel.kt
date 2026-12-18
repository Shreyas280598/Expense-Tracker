package com.three.tech.expencetracker.ui.screens.analytics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.three.tech.expencetracker.domain.model.FinancialInsights
import com.three.tech.expencetracker.domain.model.UserPreferences
import com.three.tech.expencetracker.domain.repository.ExpenseRepository
import com.three.tech.expencetracker.domain.repository.PreferencesRepository
import com.three.tech.expencetracker.domain.usecase.AnalyticsPeriod
import com.three.tech.expencetracker.domain.usecase.ComputeFinancialInsightsUseCase
import com.three.tech.expencetracker.domain.usecase.ExportTransactionsCsvUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class AnalyticsUiState(
    val preferences: UserPreferences = UserPreferences(),
    val selectedPeriod: AnalyticsPeriod = AnalyticsPeriod.THIS_MONTH,
    val insights: FinancialInsights = FinancialInsights()
)

@HiltViewModel
class AnalyticsViewModel @Inject constructor(
    private val expenseRepository: ExpenseRepository,
    preferencesRepository: PreferencesRepository,
    private val computeInsightsUseCase: ComputeFinancialInsightsUseCase,
    private val exportCsvUseCase: ExportTransactionsCsvUseCase
) : ViewModel() {

    private val selectedPeriod = MutableStateFlow(AnalyticsPeriod.THIS_MONTH)

    val uiState: StateFlow<AnalyticsUiState> = combine(
        preferencesRepository.observePreferences(),
        expenseRepository.observeAccounts(),
        expenseRepository.observeTransactions(),
        expenseRepository.observeBudgets(),
        selectedPeriod
    ) { prefs, accounts, transactions, budgets, period ->
        AnalyticsUiState(
            preferences = prefs,
            selectedPeriod = period,
            insights = computeInsightsUseCase.compute(
                accounts = accounts,
                transactions = transactions,
                budgets = budgets,
                period = period,
                monthlyIncomeTarget = prefs.monthlyIncomeTarget
            )
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AnalyticsUiState()
    )

    fun selectPeriod(period: AnalyticsPeriod) {
        selectedPeriod.value = period
    }

    suspend fun generateCsvReport(): String {
        val transactions = expenseRepository.getTransactionsOnce()
        val accounts = expenseRepository.getAccountsOnce()
        return exportCsvUseCase.export(transactions, accounts)
    }
}
