package com.three.tech.expencetracker.domain.usecase

import com.three.tech.expencetracker.domain.model.Account
import com.three.tech.expencetracker.domain.model.Budget
import com.three.tech.expencetracker.domain.model.BudgetProgress
import com.three.tech.expencetracker.domain.model.CategorySpend
import com.three.tech.expencetracker.domain.model.DailySpend
import com.three.tech.expencetracker.domain.model.FinancialInsights
import com.three.tech.expencetracker.domain.model.Transaction
import com.three.tech.expencetracker.domain.model.TransactionType
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import kotlin.math.roundToInt

enum class AnalyticsPeriod(val displayName: String) {
    THIS_MONTH("This Month"),
    LAST_MONTH("Last Month"),
    LAST_30_DAYS("Last 30 Days")
}

class ComputeFinancialInsightsUseCase @Inject constructor() {

    fun compute(
        accounts: List<Account>,
        transactions: List<Transaction>,
        budgets: List<Budget>,
        period: AnalyticsPeriod = AnalyticsPeriod.THIS_MONTH,
        monthlyIncomeTarget: Double = 5000.0,
        nowMillis: Long = System.currentTimeMillis()
    ): FinancialInsights {
        val totalNetWorth = accounts.sumOf { it.balance }
        val (periodStart, periodEnd, daysElapsed, totalDaysInPeriod) = resolvePeriodBounds(period, nowMillis)

        val periodTx = transactions.filter { it.timestamp in periodStart..periodEnd }
        val expenses = periodTx.filter { it.type == TransactionType.EXPENSE }
        val incomes = periodTx.filter { it.type == TransactionType.INCOME }

        val monthExpense = expenses.sumOf { it.amount }
        val monthIncome = incomes.sumOf { it.amount }
        val netCashFlow = monthIncome - monthExpense

        val referenceIncome = if (monthIncome > 0.0) monthIncome else monthlyIncomeTarget
        val savingsRatePercent = if (monthIncome == 0.0 && monthExpense == 0.0) {
            0f
        } else if (referenceIncome > 0.0) {
            (((referenceIncome - monthExpense) / referenceIncome) * 100.0).toFloat().coerceIn(-100f, 100f)
        } else {
            0f
        }

        val dailyAverageSpend = if (daysElapsed > 0) monthExpense / daysElapsed else 0.0
        val projectedMonthSpend = dailyAverageSpend * totalDaysInPeriod
        val burnRateVsTargetPercent = if (referenceIncome > 0.0) {
            ((projectedMonthSpend / referenceIncome) * 100.0).toFloat()
        } else {
            0f
        }

        val categoryBreakdown = expenses
            .groupBy { it.category }
            .map { (category, list) ->
                val amt = list.sumOf { it.amount }
                CategorySpend(
                    category = category,
                    amount = amt,
                    percentage = if (monthExpense > 0.0) ((amt / monthExpense) * 100.0).toFloat() else 0f,
                    transactionCount = list.size
                )
            }
            .sortedByDescending { it.amount }

        val paymentMethodTotals = expenses
            .groupBy { it.paymentMethod }
            .mapValues { (_, list) -> list.sumOf { it.amount } }

        val dailyTrend = buildDailyTrend(transactions, days = 7, nowMillis = nowMillis)

        val budgetProgressList = computeBudgetProgress(budgets, transactions, nowMillis)
        val healthScore = if (accounts.isEmpty() && transactions.isEmpty()) {
            0
        } else {
            computeHealthScore(
                savingsRatePercent = savingsRatePercent,
                budgetProgress = budgetProgressList,
                totalNetWorth = totalNetWorth
            )
        }

        return FinancialInsights(
            totalNetWorth = totalNetWorth,
            monthIncome = monthIncome,
            monthExpense = monthExpense,
            netCashFlow = netCashFlow,
            savingsRatePercent = savingsRatePercent,
            dailyAverageSpend = dailyAverageSpend,
            projectedMonthSpend = projectedMonthSpend,
            burnRateVsTargetPercent = burnRateVsTargetPercent,
            topCategory = categoryBreakdown.firstOrNull(),
            categoryBreakdown = categoryBreakdown,
            dailyTrend = dailyTrend,
            paymentMethodTotals = paymentMethodTotals,
            healthScore = healthScore
        )
    }

    fun computeBudgetProgress(
        budgets: List<Budget>,
        transactions: List<Transaction>,
        nowMillis: Long = System.currentTimeMillis()
    ): List<BudgetProgress> {
        val currentMonthKey = currentMonthKey(nowMillis)
        val (monthStart, monthEnd) = monthRange(nowMillis)
        val monthExpenses = transactions.filter {
            it.type == TransactionType.EXPENSE && it.timestamp in monthStart..monthEnd
        }

        return budgets
            .filter { it.monthKey == currentMonthKey || it.monthKey == "ALL" }
            .map { budget ->
                val spent = monthExpenses
                    .filter { it.category == budget.category }
                    .sumOf { it.amount }
                BudgetProgress(budget = budget, spent = spent)
            }
            .sortedByDescending { it.percentUsed }
    }

    fun buildDailyTrend(
        transactions: List<Transaction>,
        days: Int = 7,
        nowMillis: Long = System.currentTimeMillis()
    ): List<DailySpend> {
        val labelFmt = SimpleDateFormat("EEE", Locale.getDefault())
        val cal = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            add(Calendar.DAY_OF_YEAR, -(days - 1))
        }

        return (0 until days).map {
            val dayStart = cal.timeInMillis
            val dayEnd = dayStart + 86_400_000L - 1L
            val dayTx = transactions.filter { it.timestamp in dayStart..dayEnd }
            val exp = dayTx.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
            val inc = dayTx.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }
            val label = labelFmt.format(Date(dayStart))
            cal.add(Calendar.DAY_OF_YEAR, 1)
            DailySpend(dayEpochMillis = dayStart, label = label, expense = exp, income = inc)
        }
    }

    private fun computeHealthScore(
        savingsRatePercent: Float,
        budgetProgress: List<BudgetProgress>,
        totalNetWorth: Double
    ): Int {
        var score = 60
        score += when {
            savingsRatePercent >= 30f -> 25
            savingsRatePercent >= 15f -> 18
            savingsRatePercent >= 0f -> 8
            else -> -12
        }
        if (budgetProgress.isNotEmpty()) {
            val onTrack = budgetProgress.count { !it.isOverBudget }
            val ratio = onTrack.toFloat() / budgetProgress.size
            score += (ratio * 15f).roundToInt()
        } else {
            score += 8
        }
        if (totalNetWorth > 0.0) score += 5
        return score.coerceIn(10, 99)
    }

    private data class PeriodBounds(
        val start: Long,
        val end: Long,
        val daysElapsed: Int,
        val totalDays: Int
    )

    private fun resolvePeriodBounds(period: AnalyticsPeriod, nowMillis: Long): PeriodBounds {
        val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        return when (period) {
            AnalyticsPeriod.THIS_MONTH -> {
                val dayOfMonth = cal.get(Calendar.DAY_OF_MONTH).coerceAtLeast(1)
                val maxDays = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
                val (start, end) = monthRange(nowMillis)
                PeriodBounds(start, end, dayOfMonth, maxDays)
            }
            AnalyticsPeriod.LAST_MONTH -> {
                cal.add(Calendar.MONTH, -1)
                val maxDays = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
                val (start, end) = monthRange(cal.timeInMillis)
                PeriodBounds(start, end, maxDays, maxDays)
            }
            AnalyticsPeriod.LAST_30_DAYS -> {
                val start = nowMillis - 30L * 86_400_000L
                PeriodBounds(start, nowMillis, 30, 30)
            }
        }
    }

    private fun monthRange(referenceMillis: Long): Pair<Long, Long> {
        val cal = Calendar.getInstance().apply {
            timeInMillis = referenceMillis
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val start = cal.timeInMillis
        cal.add(Calendar.MONTH, 1)
        val end = cal.timeInMillis - 1L
        return start to end
    }

    companion object {
        fun currentMonthKey(nowMillis: Long = System.currentTimeMillis()): String {
            val fmt = SimpleDateFormat("yyyy-MM", Locale.US)
            return fmt.format(Date(nowMillis))
        }
    }
}
