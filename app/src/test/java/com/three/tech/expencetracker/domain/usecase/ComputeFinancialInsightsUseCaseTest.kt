package com.three.tech.expencetracker.domain.usecase

import com.three.tech.expencetracker.domain.model.Account
import com.three.tech.expencetracker.domain.model.AccountType
import com.three.tech.expencetracker.domain.model.Budget
import com.three.tech.expencetracker.domain.model.ExpenseCategory
import com.three.tech.expencetracker.domain.model.PaymentMethod
import com.three.tech.expencetracker.domain.model.Transaction
import com.three.tech.expencetracker.domain.model.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ComputeFinancialInsightsUseCaseTest {

    private val insightsUseCase = ComputeFinancialInsightsUseCase()
    private val csvUseCase = ExportTransactionsCsvUseCase()

    @Test
    fun `computes net worth, cashflow, and category breakdown`() {
        val now = System.currentTimeMillis()
        val accounts = listOf(
            Account(id = 1L, name = "Checking", type = AccountType.CHECKING, balance = 3000.0),
            Account(id = 2L, name = "Card", type = AccountType.CREDIT_CARD, balance = -500.0)
        )
        val transactions = listOf(
            Transaction(
                id = 1L,
                title = "Salary",
                amount = 4000.0,
                type = TransactionType.INCOME,
                category = ExpenseCategory.SALARY,
                paymentMethod = PaymentMethod.BANK_TRANSFER,
                accountId = 1L,
                timestamp = now
            ),
            Transaction(
                id = 2L,
                title = "Dinner",
                amount = 100.0,
                type = TransactionType.EXPENSE,
                category = ExpenseCategory.FOOD,
                paymentMethod = PaymentMethod.CARD,
                accountId = 2L,
                timestamp = now
            ),
            Transaction(
                id = 3L,
                title = "Groceries",
                amount = 300.0,
                type = TransactionType.EXPENSE,
                category = ExpenseCategory.GROCERIES,
                paymentMethod = PaymentMethod.CARD,
                accountId = 2L,
                timestamp = now
            )
        )
        val budgets = listOf(
            Budget(
                id = 1L,
                category = ExpenseCategory.FOOD,
                monthlyLimit = 200.0,
                monthKey = ComputeFinancialInsightsUseCase.currentMonthKey(now)
            )
        )

        val insights = insightsUseCase.compute(
            accounts = accounts,
            transactions = transactions,
            budgets = budgets,
            period = AnalyticsPeriod.THIS_MONTH,
            nowMillis = now
        )

        assertEquals(2500.0, insights.totalNetWorth, 0.001)
        assertEquals(4000.0, insights.monthIncome, 0.001)
        assertEquals(400.0, insights.monthExpense, 0.001)
        assertEquals(3600.0, insights.netCashFlow, 0.001)
        assertEquals(90.0f, insights.savingsRatePercent, 0.01f)
        assertEquals(ExpenseCategory.GROCERIES, insights.topCategory?.category)

        val budgetProgress = insightsUseCase.computeBudgetProgress(budgets, transactions, now)
        assertEquals(1, budgetProgress.size)
        assertEquals(100.0, budgetProgress.first().spent, 0.001)
        assertEquals(0.5f, budgetProgress.first().percentUsed, 0.01f)
    }

    @Test
    fun `csv export escapes commas and includes header`() {
        val accounts = listOf(Account(id = 1L, name = "Main", type = AccountType.CHECKING, balance = 100.0))
        val tx = listOf(
            Transaction(
                id = 1L,
                title = "Coffee, Bagel",
                amount = 12.50,
                type = TransactionType.EXPENSE,
                category = ExpenseCategory.FOOD,
                paymentMethod = PaymentMethod.CARD,
                accountId = 1L,
                timestamp = 1700000000000L,
                notes = "Morning \"run\""
            )
        )
        val csv = csvUseCase.export(tx, accounts)
        assertTrue(csv.startsWith("Date,Title,Type,Category,Amount"))
        assertTrue(csv.contains("\"Coffee, Bagel\""))
        assertTrue(csv.contains("\"Morning \"\"run\"\"\""))
    }
}
