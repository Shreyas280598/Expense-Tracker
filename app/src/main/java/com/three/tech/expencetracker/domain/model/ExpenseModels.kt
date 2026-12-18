package com.three.tech.expencetracker.domain.model

enum class TransactionType {
    EXPENSE,
    INCOME,
    TRANSFER
}

enum class ExpenseCategory(
    val displayName: String,
    val isIncomeDefault: Boolean = false,
    val defaultColorHex: Long
) {
    FOOD("Food & Dining", false, 0xFFFF6B6B),
    GROCERIES("Groceries", false, 0xFF4ECDC4),
    TRANSPORT("Transport", false, 0xFF45B7D1),
    SHOPPING("Shopping", false, 0xFFA78BFA),
    HOUSING("Housing & Rent", false, 0xFFF59E0B),
    UTILITIES("Utilities", false, 0xFF38BDF8),
    ENTERTAINMENT("Entertainment", false, 0xFFEC4899),
    HEALTH("Health & Fitness", false, 0xFF10B981),
    TRAVEL("Travel", false, 0xFF06B6D4),
    SUBSCRIPTIONS("Subscriptions", false, 0xFF8B5CF6),
    EDUCATION("Education", false, 0xFF6366F1),
    SALARY("Salary", true, 0xFF22C55E),
    FREELANCE("Freelance", true, 0xFF14B8A6),
    INVESTMENT("Investments", true, 0xFF3B82F6),
    OTHER("Other", false, 0xFF94A3B8);

    companion object {
        val expenseCategories: List<ExpenseCategory>
            get() = entries.filter { !it.isIncomeDefault }

        val incomeCategories: List<ExpenseCategory>
            get() = entries.filter { it.isIncomeDefault } + OTHER
    }
}

enum class PaymentMethod(val displayName: String) {
    CARD("Card"),
    UPI("UPI / Instant"),
    CASH("Cash"),
    BANK_TRANSFER("Bank Transfer"),
    WALLET("Digital Wallet"),
    CRYPTO("Crypto")
}

enum class RecurrenceInterval(val displayName: String, val days: Int) {
    WEEKLY("Weekly", 7),
    MONTHLY("Monthly", 30),
    YEARLY("Yearly", 365)
}

enum class AccountType(val displayName: String) {
    CHECKING("Checking"),
    SAVINGS("Savings"),
    CREDIT_CARD("Credit Card"),
    CASH("Cash"),
    WALLET("Digital Wallet"),
    INVESTMENT("Investment")
}

data class Account(
    val id: Long = 0L,
    val name: String,
    val type: AccountType,
    val balance: Double,
    val creditLimit: Double? = null,
    val accentColorHex: Long = 0xFF00E5FF,
    val lastFourDigits: String = "",
    val isDefault: Boolean = false
)

data class Transaction(
    val id: Long = 0L,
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

data class Budget(
    val id: Long = 0L,
    val category: ExpenseCategory,
    val monthlyLimit: Double,
    val monthKey: String,
    val alertThresholdPercent: Int = 80
)

data class BudgetProgress(
    val budget: Budget,
    val spent: Double
) {
    val remaining: Double get() = (budget.monthlyLimit - spent).coerceAtLeast(0.0)
    val overage: Double get() = (spent - budget.monthlyLimit).coerceAtLeast(0.0)
    val percentUsed: Float
        get() = if (budget.monthlyLimit > 0.0) (spent / budget.monthlyLimit).toFloat() else 0f
    val isOverBudget: Boolean get() = spent > budget.monthlyLimit
    val isAlertTriggered: Boolean get() = percentUsed * 100f >= budget.alertThresholdPercent
}

data class SavingsGoal(
    val id: Long = 0L,
    val name: String,
    val targetAmount: Double,
    val currentAmount: Double,
    val targetDateMillis: Long,
    val accentColorHex: Long = 0xFF00E5FF
) {
    val progress: Float
        get() = if (targetAmount > 0.0) (currentAmount / targetAmount).toFloat().coerceIn(0f, 1f) else 0f
    val remaining: Double get() = (targetAmount - currentAmount).coerceAtLeast(0.0)
    val isCompleted: Boolean get() = currentAmount >= targetAmount
}

data class Subscription(
    val id: Long = 0L,
    val name: String,
    val amount: Double,
    val billingCycle: RecurrenceInterval,
    val nextBillingDateMillis: Long,
    val category: ExpenseCategory,
    val accountId: Long,
    val isActive: Boolean = true
)

data class CategorySpend(
    val category: ExpenseCategory,
    val amount: Double,
    val percentage: Float,
    val transactionCount: Int
)

data class DailySpend(
    val dayEpochMillis: Long,
    val label: String,
    val expense: Double,
    val income: Double
)

data class FinancialInsights(
    val totalNetWorth: Double = 0.0,
    val monthIncome: Double = 0.0,
    val monthExpense: Double = 0.0,
    val netCashFlow: Double = 0.0,
    val savingsRatePercent: Float = 0f,
    val dailyAverageSpend: Double = 0.0,
    val projectedMonthSpend: Double = 0.0,
    val burnRateVsTargetPercent: Float = 0f,
    val topCategory: CategorySpend? = null,
    val categoryBreakdown: List<CategorySpend> = emptyList(),
    val dailyTrend: List<DailySpend> = emptyList(),
    val paymentMethodTotals: Map<PaymentMethod, Double> = emptyMap(),
    val healthScore: Int = 75
)

enum class ThemeMode(val displayName: String) {
    SYSTEM("System"),
    DARK("Dark"),
    LIGHT("Light")
}

data class UserPreferences(
    val userName: String = "",
    val currencySymbol: String = "$",
    val currencyCode: String = "USD",
    val monthlyIncomeTarget: Double = 5000.0,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val dynamicColorEnabled: Boolean = true,
    val hasCompletedOnboarding: Boolean = false
)
