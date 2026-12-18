package com.three.tech.expencetracker.ui.screens.splitwise

import android.content.Context
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.three.tech.expencetracker.R
import com.three.tech.expencetracker.domain.model.Account
import com.three.tech.expencetracker.domain.model.ExpenseCategory
import com.three.tech.expencetracker.domain.model.GroupMember
import com.three.tech.expencetracker.domain.model.GroupSummary
import com.three.tech.expencetracker.domain.model.PaymentMethod
import com.three.tech.expencetracker.domain.model.SplitExpense
import com.three.tech.expencetracker.domain.model.SplitType
import com.three.tech.expencetracker.domain.model.Transaction
import com.three.tech.expencetracker.domain.model.TransactionType
import com.three.tech.expencetracker.domain.model.UserPreferences
import com.three.tech.expencetracker.domain.repository.ExpenseRepository
import com.three.tech.expencetracker.domain.repository.PreferencesRepository
import com.three.tech.expencetracker.domain.repository.SplitwiseRepository
import com.three.tech.expencetracker.domain.usecase.CalculateSplitSharesUseCase
import com.three.tech.expencetracker.domain.usecase.DebtSimplifierUseCase
import com.three.tech.expencetracker.domain.usecase.SplitCalculationResult
import com.three.tech.expencetracker.ui.util.labelRes
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class GroupDetailUiState(
    val preferences: UserPreferences = UserPreferences(),
    val summary: GroupSummary? = null,
    val accounts: List<Account> = emptyList()
)

@HiltViewModel
class GroupDetailViewModel @Inject constructor(
    @ApplicationContext private val appContext: Context,
    savedStateHandle: SavedStateHandle,
    private val splitwiseRepository: SplitwiseRepository,
    private val expenseRepository: ExpenseRepository,
    preferencesRepository: PreferencesRepository,
    private val debtSimplifierUseCase: DebtSimplifierUseCase,
    private val calculateSplitSharesUseCase: CalculateSplitSharesUseCase
) : ViewModel() {

    private val groupId: Long = savedStateHandle.get<Long>("groupId") ?: -1L

    val uiState: StateFlow<GroupDetailUiState> = combine(
        preferencesRepository.observePreferences(),
        splitwiseRepository.observeGroup(groupId),
        splitwiseRepository.observeMembers(groupId),
        splitwiseRepository.observeExpenses(groupId),
        expenseRepository.observeAccounts()
    ) { prefs, group, members, expenses, accounts ->
        val summary = group?.let {
            debtSimplifierUseCase.computeGroupSummary(it, members, expenses)
        }
        GroupDetailUiState(
            preferences = prefs,
            summary = summary,
            accounts = accounts
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = GroupDetailUiState()
    )

    fun previewSplit(
        totalAmount: Double,
        splitType: SplitType,
        inputs: Map<Long, Double>
    ): SplitCalculationResult =
        calculateSplitSharesUseCase.calculate(totalAmount, splitType, inputs)

    fun addSplitExpense(
        title: String,
        totalAmount: Double,
        paidByMemberId: Long,
        splitType: SplitType,
        category: ExpenseCategory,
        participantInputs: Map<Long, Double>,
        notes: String,
        syncToPersonalAccountId: Long?
    ): String? {
        val calc = calculateSplitSharesUseCase.calculate(totalAmount, splitType, participantInputs)
        if (calc is SplitCalculationResult.Error) return calc.message

        val resolvedTitle = title.trim().ifEmpty { appContext.getString(category.labelRes()) }
        val shares = (calc as SplitCalculationResult.Success).shares
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            splitwiseRepository.addSplitExpense(
                SplitExpense(
                    groupId = groupId,
                    title = resolvedTitle,
                    totalAmount = totalAmount,
                    paidByMemberId = paidByMemberId,
                    splitType = splitType,
                    category = category,
                    timestamp = now,
                    notes = notes.trim(),
                    shares = shares
                )
            )
            if (syncToPersonalAccountId != null) {
                val currentUser = uiState.value.summary?.members?.firstOrNull { it.isCurrentUser }
                val userShare = shares.firstOrNull { it.memberId == currentUser?.id }?.amountOwed ?: 0.0
                val amountToLog = if (paidByMemberId == currentUser?.id) totalAmount else userShare
                if (amountToLog > 0.0) {
                    expenseRepository.addTransaction(
                        Transaction(
                            title = appContext.getString(R.string.split_title_suffix, resolvedTitle),
                            amount = amountToLog,
                            type = TransactionType.EXPENSE,
                            category = category,
                            paymentMethod = PaymentMethod.CARD,
                            accountId = syncToPersonalAccountId,
                            timestamp = now,
                            notes = appContext.getString(R.string.split_sync_note),
                            tags = listOf("splitwise"),
                            linkedGroupId = groupId
                        )
                    )
                }
            }
        }
        return null
    }

    fun recordSettlement(
        fromMemberId: Long,
        toMemberId: Long,
        amount: Double,
        notes: String,
        syncToPersonalAccountId: Long?
    ) {
        if (amount <= 0.0 || fromMemberId == toMemberId) return
        viewModelScope.launch {
            splitwiseRepository.recordSettlement(
                groupId = groupId,
                fromMemberId = fromMemberId,
                toMemberId = toMemberId,
                amount = amount,
                notes = notes.ifBlank { appContext.getString(R.string.settled_up_note) }
            )
            if (syncToPersonalAccountId != null) {
                val members = uiState.value.summary?.members.orEmpty()
                val currentUser = members.firstOrNull { it.isCurrentUser }
                if (currentUser != null && (fromMemberId == currentUser.id || toMemberId == currentUser.id)) {
                    val isUserPaying = fromMemberId == currentUser.id
                    val otherName = members.firstOrNull {
                        it.id == if (isUserPaying) toMemberId else fromMemberId
                    }?.name ?: appContext.getString(R.string.friend_fallback)
                    expenseRepository.addTransaction(
                        Transaction(
                            title = if (isUserPaying) {
                                appContext.getString(R.string.paid_friend_splitwise, otherName)
                            } else {
                                appContext.getString(R.string.received_from_friend, otherName)
                            },
                            amount = amount,
                            type = if (isUserPaying) TransactionType.EXPENSE else TransactionType.INCOME,
                            category = ExpenseCategory.OTHER,
                            paymentMethod = PaymentMethod.BANK_TRANSFER,
                            accountId = syncToPersonalAccountId,
                            timestamp = System.currentTimeMillis(),
                            notes = notes,
                            tags = listOf("settlement"),
                            linkedGroupId = groupId
                        )
                    )
                }
            }
        }
    }

    fun addMember(name: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            splitwiseRepository.addMemberToGroup(
                GroupMember(groupId = groupId, name = name.trim(), isCurrentUser = false)
            )
        }
    }

    fun deleteExpense(expenseId: Long) {
        viewModelScope.launch {
            splitwiseRepository.deleteSplitExpense(expenseId)
        }
    }

    fun deleteGroup(onDeleted: () -> Unit) {
        viewModelScope.launch {
            splitwiseRepository.deleteGroup(groupId)
            onDeleted()
        }
    }
}
