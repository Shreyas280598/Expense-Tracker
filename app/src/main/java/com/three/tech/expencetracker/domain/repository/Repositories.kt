package com.three.tech.expencetracker.domain.repository

import com.three.tech.expencetracker.domain.model.Account
import com.three.tech.expencetracker.domain.model.Budget
import com.three.tech.expencetracker.domain.model.GroupMember
import com.three.tech.expencetracker.domain.model.SavingsGoal
import com.three.tech.expencetracker.domain.model.SplitExpense
import com.three.tech.expencetracker.domain.model.SplitGroup
import com.three.tech.expencetracker.domain.model.Subscription
import com.three.tech.expencetracker.domain.model.ThemeMode
import com.three.tech.expencetracker.domain.model.Transaction
import com.three.tech.expencetracker.domain.model.UserPreferences
import kotlinx.coroutines.flow.Flow

interface ExpenseRepository {
    fun observeAccounts(): Flow<List<Account>>
    suspend fun getAccountsOnce(): List<Account>
    suspend fun upsertAccount(account: Account): Long
    suspend fun deleteAccount(accountId: Long)

    fun observeTransactions(): Flow<List<Transaction>>
    suspend fun getTransactionsOnce(): List<Transaction>
    suspend fun addTransaction(transaction: Transaction): Long
    suspend fun updateTransaction(oldTransaction: Transaction, newTransaction: Transaction)
    suspend fun deleteTransaction(transaction: Transaction)

    fun observeBudgets(): Flow<List<Budget>>
    suspend fun upsertBudget(budget: Budget): Long
    suspend fun deleteBudget(budgetId: Long)

    fun observeSavingsGoals(): Flow<List<SavingsGoal>>
    suspend fun upsertSavingsGoal(goal: SavingsGoal): Long
    suspend fun addFundsToGoal(goalId: Long, amount: Double)
    suspend fun deleteSavingsGoal(goalId: Long)

    fun observeSubscriptions(): Flow<List<Subscription>>
    suspend fun upsertSubscription(subscription: Subscription): Long
    suspend fun paySubscription(subscription: Subscription)
    suspend fun deleteSubscription(subscriptionId: Long)

    suspend fun clearAllExpenseData()
}

interface SplitwiseRepository {
    fun observeGroups(): Flow<List<SplitGroup>>
    fun observeGroup(groupId: Long): Flow<SplitGroup?>
    fun observeMembers(groupId: Long): Flow<List<GroupMember>>
    fun observeAllMembers(): Flow<List<GroupMember>>
    fun observeExpenses(groupId: Long): Flow<List<SplitExpense>>
    fun observeAllExpenses(): Flow<List<SplitExpense>>

    suspend fun createGroupWithMembers(group: SplitGroup, members: List<GroupMember>): Long
    suspend fun addMemberToGroup(member: GroupMember): Long
    suspend fun deleteGroup(groupId: Long)

    suspend fun addSplitExpense(expense: SplitExpense): Long
    suspend fun deleteSplitExpense(expenseId: Long)
    suspend fun recordSettlement(
        groupId: Long,
        fromMemberId: Long,
        toMemberId: Long,
        amount: Double,
        notes: String = "Settlement"
    ): Long

    suspend fun clearAllSplitwiseData()
}

interface PreferencesRepository {
    fun observePreferences(): Flow<UserPreferences>
    suspend fun updateUserName(name: String)
    suspend fun updateCurrency(symbol: String, code: String)
    suspend fun updateMonthlyIncomeTarget(target: Double)
    suspend fun updateThemeMode(themeMode: ThemeMode)
    suspend fun updateDynamicColorEnabled(enabled: Boolean)
    suspend fun setOnboardingCompleted(completed: Boolean)
}
