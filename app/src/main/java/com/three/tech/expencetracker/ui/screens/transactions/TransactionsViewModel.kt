package com.three.tech.expencetracker.ui.screens.transactions

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.three.tech.expencetracker.R
import com.three.tech.expencetracker.domain.model.Account
import com.three.tech.expencetracker.domain.model.AccountType
import com.three.tech.expencetracker.domain.model.ExpenseCategory
import com.three.tech.expencetracker.domain.model.GroupMember
import com.three.tech.expencetracker.domain.model.SplitExpense
import com.three.tech.expencetracker.domain.model.SplitGroup
import com.three.tech.expencetracker.domain.model.SplitType
import com.three.tech.expencetracker.domain.model.Transaction
import com.three.tech.expencetracker.domain.model.TransactionType
import com.three.tech.expencetracker.domain.model.UserPreferences
import com.three.tech.expencetracker.domain.repository.ExpenseRepository
import com.three.tech.expencetracker.domain.repository.PreferencesRepository
import com.three.tech.expencetracker.domain.repository.SplitwiseRepository
import com.three.tech.expencetracker.domain.usecase.CalculateSplitSharesUseCase
import com.three.tech.expencetracker.domain.usecase.SplitCalculationResult
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TransactionsUiState(
    val preferences: UserPreferences = UserPreferences(),
    val accounts: List<Account> = emptyList(),
    val transactions: List<Transaction> = emptyList(),
    val groups: List<SplitGroup> = emptyList(),
    val searchQuery: String = "",
    val selectedType: TransactionType? = null,
    val selectedCategory: ExpenseCategory? = null,
    val selectedAccountId: Long? = null,
    val totalFilteredExpense: Double = 0.0,
    val totalFilteredIncome: Double = 0.0
)

@HiltViewModel
class TransactionsViewModel @Inject constructor(
    @ApplicationContext private val appContext: Context,
    private val expenseRepository: ExpenseRepository,
    private val splitwiseRepository: SplitwiseRepository,
    preferencesRepository: PreferencesRepository,
    private val calculateSplitSharesUseCase: CalculateSplitSharesUseCase
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val selectedType = MutableStateFlow<TransactionType?>(null)
    private val selectedCategory = MutableStateFlow<ExpenseCategory?>(null)
    private val selectedAccountId = MutableStateFlow<Long?>(null)

    private val filterFlow = combine(
        searchQuery,
        selectedType,
        selectedCategory,
        selectedAccountId
    ) { q, type, cat, accId ->
        FilterParams(q, type, cat, accId)
    }

    val uiState: StateFlow<TransactionsUiState> = combine(
        preferencesRepository.observePreferences(),
        expenseRepository.observeAccounts(),
        expenseRepository.observeTransactions(),
        splitwiseRepository.observeGroups(),
        filterFlow
    ) { prefs, accounts, transactions, groups, filters ->
        val q = filters.query.trim().lowercase()
        val filtered = transactions.filter { tx ->
            val matchesQuery = q.isEmpty() ||
                tx.title.lowercase().contains(q) ||
                tx.merchantName.lowercase().contains(q) ||
                tx.notes.lowercase().contains(q) ||
                tx.category.displayName.lowercase().contains(q) ||
                tx.tags.any { it.lowercase().contains(q) }
            val matchesType = filters.type == null || tx.type == filters.type
            val matchesCat = filters.category == null || tx.category == filters.category
            val matchesAcc = filters.accountId == null ||
                tx.accountId == filters.accountId ||
                tx.toAccountId == filters.accountId
            matchesQuery && matchesType && matchesCat && matchesAcc
        }

        TransactionsUiState(
            preferences = prefs,
            accounts = accounts,
            transactions = filtered,
            groups = groups,
            searchQuery = filters.query,
            selectedType = filters.type,
            selectedCategory = filters.category,
            selectedAccountId = filters.accountId,
            totalFilteredExpense = filtered.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount },
            totalFilteredIncome = filtered.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TransactionsUiState()
    )

    fun setSearchQuery(query: String) { searchQuery.value = query }
    fun setTypeFilter(type: TransactionType?) { selectedType.value = type }
    fun setCategoryFilter(category: ExpenseCategory?) { selectedCategory.value = category }
    fun setAccountFilter(accountId: Long?) { selectedAccountId.value = accountId }

    fun saveTransaction(
        existing: Transaction?,
        newTx: Transaction,
        splitWithGroupId: Long? = null
    ) {
        viewModelScope.launch {
            if (existing == null) {
                val resolvedAccountId = if (expenseRepository.getAccountsOnce().isEmpty()) {
                    expenseRepository.upsertAccount(
                        Account(
                            name = appContext.getString(R.string.default_main_wallet),
                            type = AccountType.CHECKING,
                            balance = 0.0,
                            accentColorHex = 0xFF00E5FF,
                            isDefault = true
                        )
                    )
                } else {
                    newTx.accountId
                }
                val finalTx = newTx.copy(accountId = resolvedAccountId, linkedGroupId = splitWithGroupId)
                expenseRepository.addTransaction(finalTx)
                if (splitWithGroupId != null && finalTx.type == TransactionType.EXPENSE) {
                    val members: List<GroupMember> = splitwiseRepository.observeMembers(splitWithGroupId).first()
                    val payer = members.firstOrNull { it.isCurrentUser } ?: members.firstOrNull()
                    if (payer != null && members.isNotEmpty()) {
                        val res = calculateSplitSharesUseCase.calculate(
                            totalAmount = newTx.amount,
                            splitType = SplitType.EQUAL,
                            participantInputs = members.associate { it.id to 1.0 }
                        )
                        if (res is SplitCalculationResult.Success) {
                            splitwiseRepository.addSplitExpense(
                                SplitExpense(
                                    groupId = splitWithGroupId,
                                    title = newTx.title,
                                    totalAmount = newTx.amount,
                                    paidByMemberId = payer.id,
                                    splitType = SplitType.EQUAL,
                                    category = newTx.category,
                                    timestamp = newTx.timestamp,
                                    notes = newTx.notes,
                                    shares = res.shares
                                )
                            )
                        }
                    }
                }
            } else {
                expenseRepository.updateTransaction(existing, newTx)
            }
        }
    }

    fun deleteTransaction(tx: Transaction) {
        viewModelScope.launch {
            expenseRepository.deleteTransaction(tx)
        }
    }

    fun restoreTransaction(tx: Transaction) {
        viewModelScope.launch {
            expenseRepository.addTransaction(tx.copy(id = 0L))
        }
    }

    private data class FilterParams(
        val query: String,
        val type: TransactionType?,
        val category: ExpenseCategory?,
        val accountId: Long?
    )
}
