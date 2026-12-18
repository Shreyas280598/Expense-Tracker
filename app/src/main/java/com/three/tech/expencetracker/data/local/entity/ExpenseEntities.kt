package com.three.tech.expencetracker.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.three.tech.expencetracker.domain.model.AccountType
import com.three.tech.expencetracker.domain.model.ExpenseCategory
import com.three.tech.expencetracker.domain.model.PaymentMethod
import com.three.tech.expencetracker.domain.model.RecurrenceInterval
import com.three.tech.expencetracker.domain.model.TransactionType

@Entity(tableName = "accounts")
data class AccountEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val type: AccountType,
    val balance: Double,
    val creditLimit: Double? = null,
    val accentColorHex: Long,
    val lastFourDigits: String = "",
    val isDefault: Boolean = false
)

@Entity(
    tableName = "transactions",
    indices = [
        Index(value = ["timestamp"]),
        Index(value = ["accountId"]),
        Index(value = ["category"])
    ]
)
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val amount: Double,
    val type: TransactionType,
    val category: ExpenseCategory,
    val paymentMethod: PaymentMethod,
    val accountId: Long,
    val toAccountId: Long? = null,
    val timestamp: Long,
    val notes: String = "",
    val merchantName: String = "",
    val tags: List<String> = emptyList(),
    val isRecurring: Boolean = false,
    val recurrenceInterval: RecurrenceInterval? = null,
    val linkedGroupId: Long? = null
)

@Entity(
    tableName = "budgets",
    indices = [Index(value = ["category", "monthKey"], unique = true)]
)
data class BudgetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val category: ExpenseCategory,
    val monthlyLimit: Double,
    val monthKey: String,
    val alertThresholdPercent: Int = 80
)

@Entity(tableName = "savings_goals")
data class SavingsGoalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val targetAmount: Double,
    val currentAmount: Double,
    val targetDateMillis: Long,
    val accentColorHex: Long
)

@Entity(tableName = "subscriptions")
data class SubscriptionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val amount: Double,
    val billingCycle: RecurrenceInterval,
    val nextBillingDateMillis: Long,
    val category: ExpenseCategory,
    val accountId: Long,
    val isActive: Boolean = true
)
