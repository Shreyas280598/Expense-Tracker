package com.three.tech.expencetracker.ui.screens.vault

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.three.tech.expencetracker.domain.model.Account
import com.three.tech.expencetracker.domain.model.Budget
import com.three.tech.expencetracker.domain.model.BudgetProgress
import com.three.tech.expencetracker.domain.model.SavingsGoal
import com.three.tech.expencetracker.domain.model.Subscription
import com.three.tech.expencetracker.domain.model.UserPreferences
import com.three.tech.expencetracker.domain.repository.ExpenseRepository
import com.three.tech.expencetracker.domain.repository.PreferencesRepository
import com.three.tech.expencetracker.domain.usecase.ComputeFinancialInsightsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class VaultUiState(
    val preferences: UserPreferences = UserPreferences(),
    val accounts: List<Account> = emptyList(),
    val budgetProgress: List<BudgetProgress> = emptyList(),
    val savingsGoals: List<SavingsGoal> = emptyList(),
    val subscriptions: List<Subscription> = emptyList(),
    val monthlySubscriptionTotal: Double = 0.0
)

@HiltViewModel
class VaultViewModel @Inject constructor(
    private val expenseRepository: ExpenseRepository,
    preferencesRepository: PreferencesRepository,
    private val computeInsightsUseCase: ComputeFinancialInsightsUseCase
) : ViewModel() {

    private val baseFlow = combine(
        preferencesRepository.observePreferences(),
        expenseRepository.observeAccounts(),
        expenseRepository.observeTransactions(),
        expenseRepository.observeBudgets()
    ) { prefs, accounts, transactions, budgets ->
        BaseData(prefs, accounts, transactions, budgets)
    }

    val uiState: StateFlow<VaultUiState> = combine(
        baseFlow,
        expenseRepository.observeSavingsGoals(),
        expenseRepository.observeSubscriptions()
    ) { base, goals, subs ->
        val progress = computeInsightsUseCase.computeBudgetProgress(
            budgets = base.budgets,
            transactions = base.transactions
        )
        val monthlySubTotal = subs.filter { it.isActive }.sumOf { sub ->
            when (sub.billingCycle) {
                com.three.tech.expencetracker.domain.model.RecurrenceInterval.WEEKLY -> sub.amount * 4.33
                com.three.tech.expencetracker.domain.model.RecurrenceInterval.MONTHLY -> sub.amount
                com.three.tech.expencetracker.domain.model.RecurrenceInterval.YEARLY -> sub.amount / 12.0
            }
        }
        VaultUiState(
            preferences = base.prefs,
            accounts = base.accounts,
            budgetProgress = progress,
            savingsGoals = goals,
            subscriptions = subs,
            monthlySubscriptionTotal = monthlySubTotal
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = VaultUiState()
    )

    fun saveBudget(budget: Budget) {
        viewModelScope.launch { expenseRepository.upsertBudget(budget) }
    }

    fun deleteBudget(id: Long) {
        viewModelScope.launch { expenseRepository.deleteBudget(id) }
    }

    fun saveGoal(goal: SavingsGoal) {
        viewModelScope.launch { expenseRepository.upsertSavingsGoal(goal) }
    }

    fun boostGoal(goalId: Long, amount: Double) {
        viewModelScope.launch { expenseRepository.addFundsToGoal(goalId, amount) }
    }

    fun deleteGoal(id: Long) {
        viewModelScope.launch { expenseRepository.deleteSavingsGoal(id) }
    }

    fun saveSubscription(subscription: Subscription) {
        viewModelScope.launch { expenseRepository.upsertSubscription(subscription) }
    }

    fun toggleSubscriptionActive(subscription: Subscription) {
        viewModelScope.launch {
            expenseRepository.upsertSubscription(subscription.copy(isActive = !subscription.isActive))
        }
    }

    fun paySubscriptionNow(subscription: Subscription) {
        viewModelScope.launch { expenseRepository.paySubscription(subscription) }
    }

    fun deleteSubscription(id: Long) {
        viewModelScope.launch { expenseRepository.deleteSubscription(id) }
    }

    private data class BaseData(
        val prefs: UserPreferences,
        val accounts: List<Account>,
        val transactions: List<com.three.tech.expencetracker.domain.model.Transaction>,
        val budgets: List<Budget>
    )
}
