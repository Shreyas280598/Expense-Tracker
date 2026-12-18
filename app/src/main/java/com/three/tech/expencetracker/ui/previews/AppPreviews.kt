package com.three.tech.expencetracker.ui.previews

import android.content.res.Configuration
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.three.tech.expencetracker.domain.model.Account
import com.three.tech.expencetracker.domain.model.AccountType
import com.three.tech.expencetracker.domain.model.Budget
import com.three.tech.expencetracker.domain.model.BudgetProgress
import com.three.tech.expencetracker.domain.model.CategorySpend
import com.three.tech.expencetracker.domain.model.DailySpend
import com.three.tech.expencetracker.domain.model.ExpenseCategory
import com.three.tech.expencetracker.domain.model.FinancialInsights
import com.three.tech.expencetracker.domain.model.GroupMember
import com.three.tech.expencetracker.domain.model.GroupSummary
import com.three.tech.expencetracker.domain.model.GroupType
import com.three.tech.expencetracker.domain.model.MemberBalance
import com.three.tech.expencetracker.domain.model.OverallSplitOverview
import com.three.tech.expencetracker.domain.model.PaymentMethod
import com.three.tech.expencetracker.domain.model.SettlementSuggestion
import com.three.tech.expencetracker.domain.model.SplitGroup
import com.three.tech.expencetracker.domain.model.ThemeMode
import com.three.tech.expencetracker.domain.model.Transaction
import com.three.tech.expencetracker.domain.model.TransactionType
import com.three.tech.expencetracker.domain.model.UserPreferences
import com.three.tech.expencetracker.ui.screens.dashboard.DashboardScreen
import com.three.tech.expencetracker.ui.screens.dashboard.DashboardUiState
import com.three.tech.expencetracker.ui.screens.onboarding.OnboardingScreen
import com.three.tech.expencetracker.ui.screens.splash.QuantumSplashScreen
import com.three.tech.expencetracker.ui.screens.splitwise.SplitwiseScreen
import com.three.tech.expencetracker.ui.screens.splitwise.SplitwiseUiState
import com.three.tech.expencetracker.ui.theme.ExpenceTrackerTheme

@Preview(name = "Dashboard Dark Cyber", showSystemUi = true)
@Composable
fun DashboardDarkPreview() {
    val now = 1766000000000L
    val state = DashboardUiState(
        preferences = UserPreferences(userName = "Alex", themeMode = ThemeMode.DARK, dynamicColorEnabled = false),
        accounts = listOf(
            Account(1L, "Neo Checking", AccountType.CHECKING, 4280.50, accentColorHex = 0xFF00E5FF, lastFourDigits = "4821"),
            Account(2L, "Quantum Vault", AccountType.SAVINGS, 12650.00, accentColorHex = 0xFF00E676, lastFourDigits = "9034")
        ),
        recentTransactions = listOf(
            Transaction(1L, "Kuro Sushi", 96.40, TransactionType.EXPENSE, ExpenseCategory.FOOD, PaymentMethod.CARD, 1L, timestamp = now),
            Transaction(2L, "Tech Corp Payroll", 4800.0, TransactionType.INCOME, ExpenseCategory.SALARY, PaymentMethod.BANK_TRANSFER, 1L, timestamp = now)
        ),
        budgetProgress = listOf(
            BudgetProgress(Budget(1L, ExpenseCategory.FOOD, 450.0, "2026-12"), 310.0)
        ),
        insights = FinancialInsights(
            totalNetWorth = 16930.50,
            monthIncome = 5750.0,
            monthExpense = 2264.50,
            netCashFlow = 3485.50,
            savingsRatePercent = 60.6f,
            projectedMonthSpend = 3400.0,
            healthScore = 88,
            dailyTrend = listOf(
                DailySpend(now, "Mon", 45.0, 0.0),
                DailySpend(now, "Tue", 120.0, 0.0),
                DailySpend(now, "Wed", 60.0, 950.0),
                DailySpend(now, "Thu", 210.0, 0.0),
                DailySpend(now, "Fri", 95.0, 0.0),
                DailySpend(now, "Sat", 140.0, 0.0),
                DailySpend(now, "Sun", 85.0, 0.0)
            ),
            categoryBreakdown = listOf(
                CategorySpend(ExpenseCategory.HOUSING, 1650.0, 72f, 1),
                CategorySpend(ExpenseCategory.FOOD, 310.0, 14f, 4)
            )
        ),
        splitOverview = OverallSplitOverview(totalOwedToUser = 320.0, totalUserOwes = 45.0)
    )
    ExpenceTrackerTheme(themeMode = ThemeMode.DARK, dynamicColor = false) {
        Surface {
            DashboardScreen(
                uiState = state,
                onAddTransaction = {},
                onEditTransaction = {},
                onOpenSplitwise = {},
                onOpenAllTransactions = {},
                onOpenVault = {},
                onOpenSettings = {},
                onSaveAccount = {},
                modifier = Modifier.statusBarsPadding()
            )
        }
    }
}

@Preview(name = "Splitwise Light Frosted", showSystemUi = true)
@Composable
fun SplitwiseLightPreview() {
    val you = GroupMember(1L, 1L, "You", isCurrentUser = true)
    val maya = GroupMember(2L, 1L, "Maya")
    val state = SplitwiseUiState(
        preferences = UserPreferences(themeMode = ThemeMode.LIGHT, dynamicColorEnabled = false),
        overview = OverallSplitOverview(
            totalOwedToUser = 240.0,
            totalUserOwes = 45.0,
            groupSummaries = listOf(
                GroupSummary(
                    group = SplitGroup(1L, "Kyoto Cyber Escape", "Trip", GroupType.TRIP),
                    members = listOf(you, maya),
                    expenses = emptyList(),
                    memberBalances = listOf(MemberBalance(you, 240.0), MemberBalance(maya, -240.0)),
                    simplifiedDebts = listOf(SettlementSuggestion(maya, you, 240.0)),
                    userNetBalance = 240.0,
                    totalGroupSpend = 760.0
                )
            )
        )
    )
    ExpenceTrackerTheme(themeMode = ThemeMode.LIGHT, dynamicColor = false) {
        Surface {
            SplitwiseScreen(
                uiState = state,
                onOpenGroup = {},
                onCreateGroup = { _, _, _, _ -> },
                modifier = Modifier.statusBarsPadding()
            )
        }
    }
}

@Preview(name = "Quantum Splash Dark", showSystemUi = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun QuantumSplashPreview() {
    ExpenceTrackerTheme(themeMode = ThemeMode.DARK, dynamicColor = false) {
        Surface {
            QuantumSplashScreen(
                isAppReady = true,
                onSplashComplete = {},
                animateOnStart = false
            )
        }
    }
}

@Preview(name = "Onboarding Telemetry Dark", showSystemUi = true)
@Composable
fun OnboardingPreview() {
    ExpenceTrackerTheme(themeMode = ThemeMode.DARK, dynamicColor = false) {
        Surface {
            OnboardingScreen(
                preferences = UserPreferences(themeMode = ThemeMode.DARK, dynamicColorEnabled = false),
                onPreviewThemeMode = {},
                onPreviewDynamicColor = {},
                onComplete = { _, _, _, _, _ -> },
                onSkip = {}
            )
        }
    }
}
