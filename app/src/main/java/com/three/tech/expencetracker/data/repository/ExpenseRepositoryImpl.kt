package com.three.tech.expencetracker.data.repository

import android.content.Context
import androidx.room.withTransaction
import com.three.tech.expencetracker.R
import com.three.tech.expencetracker.data.local.dao.AccountDao
import com.three.tech.expencetracker.data.local.dao.BudgetDao
import com.three.tech.expencetracker.data.local.dao.SavingsGoalDao
import com.three.tech.expencetracker.data.local.dao.SubscriptionDao
import com.three.tech.expencetracker.data.local.dao.TransactionDao
import com.three.tech.expencetracker.data.local.db.ExpenseTrackerDatabase
import com.three.tech.expencetracker.data.mapper.toDomain
import com.three.tech.expencetracker.data.mapper.toEntity
import com.three.tech.expencetracker.domain.model.Account
import com.three.tech.expencetracker.domain.model.AccountType
import com.three.tech.expencetracker.domain.model.Budget
import com.three.tech.expencetracker.domain.model.PaymentMethod
import com.three.tech.expencetracker.domain.model.RecurrenceInterval
import com.three.tech.expencetracker.domain.model.SavingsGoal
import com.three.tech.expencetracker.domain.model.Subscription
import com.three.tech.expencetracker.domain.model.Transaction
import com.three.tech.expencetracker.domain.model.TransactionType
import com.three.tech.expencetracker.domain.repository.ExpenseRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Calendar
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ExpenseRepositoryImpl @Inject constructor(
    @ApplicationContext private val appContext: Context,
    private val database: ExpenseTrackerDatabase,
    private val accountDao: AccountDao,
    private val transactionDao: TransactionDao,
    private val budgetDao: BudgetDao,
    private val savingsGoalDao: SavingsGoalDao,
    private val subscriptionDao: SubscriptionDao
) : ExpenseRepository {

    override fun observeAccounts(): Flow<List<Account>> =
        accountDao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun getAccountsOnce(): List<Account> =
        accountDao.getAllOnce().map { it.toDomain() }

    override suspend fun upsertAccount(account: Account): Long =
        accountDao.upsert(account.toEntity())

    override suspend fun deleteAccount(accountId: Long) =
        accountDao.deleteById(accountId)

    override fun observeTransactions(): Flow<List<Transaction>> =
        transactionDao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun getTransactionsOnce(): List<Transaction> =
        transactionDao.getAllOnce().map { it.toDomain() }

    override suspend fun addTransaction(transaction: Transaction): Long {
        return database.withTransaction {
            val id = transactionDao.insert(transaction.toEntity())
            applyBalanceEffect(transaction, sign = 1)
            id
        }
    }

    override suspend fun updateTransaction(oldTransaction: Transaction, newTransaction: Transaction) {
        database.withTransaction {
            applyBalanceEffect(oldTransaction, sign = -1)
            transactionDao.update(newTransaction.toEntity())
            applyBalanceEffect(newTransaction, sign = 1)
        }
    }

    override suspend fun deleteTransaction(transaction: Transaction) {
        database.withTransaction {
            transactionDao.deleteById(transaction.id)
            applyBalanceEffect(transaction, sign = -1)
        }
    }

    private suspend fun applyBalanceEffect(tx: Transaction, sign: Int) {
        when (tx.type) {
            TransactionType.EXPENSE -> accountDao.adjustBalance(tx.accountId, -tx.amount * sign)
            TransactionType.INCOME -> accountDao.adjustBalance(tx.accountId, tx.amount * sign)
            TransactionType.TRANSFER -> {
                accountDao.adjustBalance(tx.accountId, -tx.amount * sign)
                tx.toAccountId?.let { targetId ->
                    accountDao.adjustBalance(targetId, tx.amount * sign)
                }
            }
        }
    }

    override fun observeBudgets(): Flow<List<Budget>> =
        budgetDao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun upsertBudget(budget: Budget): Long =
        budgetDao.upsert(budget.toEntity())

    override suspend fun deleteBudget(budgetId: Long) =
        budgetDao.deleteById(budgetId)

    override fun observeSavingsGoals(): Flow<List<SavingsGoal>> =
        savingsGoalDao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun upsertSavingsGoal(goal: SavingsGoal): Long =
        savingsGoalDao.upsert(goal.toEntity())

    override suspend fun addFundsToGoal(goalId: Long, amount: Double) =
        savingsGoalDao.addFunds(goalId, amount)

    override suspend fun deleteSavingsGoal(goalId: Long) =
        savingsGoalDao.deleteById(goalId)

    override fun observeSubscriptions(): Flow<List<Subscription>> =
        subscriptionDao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun upsertSubscription(subscription: Subscription): Long =
        subscriptionDao.upsert(subscription.toEntity())

    override suspend fun paySubscription(subscription: Subscription) {
        database.withTransaction {
            val resolvedAccountId = if (accountDao.getById(subscription.accountId) != null) {
                subscription.accountId
            } else {
                val existing = accountDao.getAllOnce().firstOrNull()
                existing?.id ?: accountDao.upsert(
                    Account(
                        name = appContext.getString(R.string.default_main_wallet),
                        type = AccountType.CHECKING,
                        balance = 0.0,
                        accentColorHex = 0xFF00E5FF,
                        isDefault = true
                    ).toEntity()
                )
            }
            val tx = Transaction(
                title = subscription.name,
                amount = subscription.amount,
                type = TransactionType.EXPENSE,
                category = subscription.category,
                paymentMethod = PaymentMethod.CARD,
                accountId = resolvedAccountId,
                timestamp = System.currentTimeMillis(),
                merchantName = subscription.name,
                notes = "Subscription payment (${subscription.billingCycle.displayName})",
                tags = listOf("subscription"),
                isRecurring = true,
                recurrenceInterval = subscription.billingCycle
            )
            transactionDao.insert(tx.toEntity())
            applyBalanceEffect(tx, sign = 1)

            val cal = Calendar.getInstance().apply {
                timeInMillis = maxOf(subscription.nextBillingDateMillis, System.currentTimeMillis())
                when (subscription.billingCycle) {
                    RecurrenceInterval.WEEKLY -> add(Calendar.WEEK_OF_YEAR, 1)
                    RecurrenceInterval.MONTHLY -> add(Calendar.MONTH, 1)
                    RecurrenceInterval.YEARLY -> add(Calendar.YEAR, 1)
                }
            }
            subscriptionDao.upsert(
                subscription.copy(nextBillingDateMillis = cal.timeInMillis).toEntity()
            )
        }
    }

    override suspend fun deleteSubscription(subscriptionId: Long) =
        subscriptionDao.deleteById(subscriptionId)

    override suspend fun clearAllExpenseData() {
        database.withTransaction {
            transactionDao.deleteAll()
            budgetDao.deleteAll()
            savingsGoalDao.deleteAll()
            subscriptionDao.deleteAll()
            accountDao.deleteAll()
        }
    }
}
