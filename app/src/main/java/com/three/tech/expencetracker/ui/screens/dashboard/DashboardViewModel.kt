package com.three.tech.expencetracker.ui.screens.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.three.tech.expencetracker.domain.model.Account
import com.three.tech.expencetracker.domain.model.Budget
import com.three.tech.expencetracker.domain.model.BudgetProgress
import com.three.tech.expencetracker.domain.model.FinancialInsights
import com.three.tech.expencetracker.domain.model.OverallSplitOverview
import com.three.tech.expencetracker.domain.model.Subscription
import com.three.tech.expencetracker.domain.model.Transaction
import com.three.tech.expencetracker.domain.model.UserPreferences
import com.three.tech.expencetracker.domain.repository.ExpenseRepository
import com.three.tech.expencetracker.domain.repository.PreferencesRepository
import com.three.tech.expencetracker.domain.repository.SplitwiseRepository
import com.three.tech.expencetracker.domain.usecase.AnalyticsPeriod
import com.three.tech.expencetracker.domain.usecase.ComputeFinancialInsightsUseCase
import com.three.tech.expencetracker.domain.usecase.DebtSimplifierUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DashboardUiState(
    val preferences: UserPreferences = UserPreferences(),
    val accounts: List<Account> = emptyList(),
    val recentTransactions: List<Transaction> = emptyList(),
    val budgetProgress: List<BudgetProgress> = emptyList(),
    val upcomingSubscriptions: List<Subscription> = emptyList(),
    val insights: FinancialInsights = FinancialInsights(),
    val splitOverview: OverallSplitOverview = OverallSplitOverview()
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val expenseRepository: ExpenseRepository,
    splitwiseRepository: SplitwiseRepository,
    preferencesRepository: PreferencesRepository,
    private val computeInsightsUseCase: ComputeFinancialInsightsUseCase,
    private val debtSimplifierUseCase: DebtSimplifierUseCase
) : ViewModel() {

    private val coreExpenseFlow = combine(
        preferencesRepository.observePreferences(),
        expenseRepository.observeAccounts(),
        expenseRepository.observeTransactions(),
        expenseRepository.observeBudgets(),
        expenseRepository.observeSubscriptions()
    ) { prefs, accounts, transactions, budgets, subscriptions ->
        CoreData(prefs, accounts, transactions, budgets, subscriptions)
    }

    private val splitFlow = combine(
        splitwiseRepository.observeGroups(),
        splitwiseRepository.observeAllMembers(),
        splitwiseRepository.observeAllExpenses()
    ) { groups, members, expenses ->
        debtSimplifierUseCase.computeOverallOverview(groups, members, expenses)
    }

    val uiState: StateFlow<DashboardUiState> = combine(coreExpenseFlow, splitFlow) { core, split ->
        val insights = computeInsightsUseCase.compute(
            accounts = core.accounts,
            transactions = core.transactions,
            budgets = core.budgets,
            period = AnalyticsPeriod.THIS_MONTH,
            monthlyIncomeTarget = core.prefs.monthlyIncomeTarget
        )
        val budgetProgress = computeInsightsUseCase.computeBudgetProgress(
            budgets = core.budgets,
            transactions = core.transactions
        )
        DashboardUiState(
            preferences = core.prefs,
            accounts = core.accounts,
            recentTransactions = core.transactions.take(6),
            budgetProgress = budgetProgress,
            upcomingSubscriptions = core.subscriptions.filter { it.isActive }.take(4),
            insights = insights,
            splitOverview = split
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DashboardUiState()
    )

    fun saveAccount(account: Account) {
        viewModelScope.launch {
            expenseRepository.upsertAccount(account)
        }
    }

    private data class CoreData(
        val prefs: UserPreferences,
        val accounts: List<Account>,
        val transactions: List<Transaction>,
        val budgets: List<Budget>,
        val subscriptions: List<Subscription>
    )
}
