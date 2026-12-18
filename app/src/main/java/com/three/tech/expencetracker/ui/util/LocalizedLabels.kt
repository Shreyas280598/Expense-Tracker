package com.three.tech.expencetracker.ui.util

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.three.tech.expencetracker.R
import com.three.tech.expencetracker.domain.model.AccountType
import com.three.tech.expencetracker.domain.model.ExpenseCategory
import com.three.tech.expencetracker.domain.model.GroupType
import com.three.tech.expencetracker.domain.model.PaymentMethod
import com.three.tech.expencetracker.domain.model.RecurrenceInterval
import com.three.tech.expencetracker.domain.model.SplitType
import com.three.tech.expencetracker.domain.model.ThemeMode
import com.three.tech.expencetracker.domain.model.TransactionType
import com.three.tech.expencetracker.domain.usecase.AnalyticsPeriod
import com.three.tech.expencetracker.domain.usecase.SplitCalculationResult
import com.three.tech.expencetracker.domain.usecase.SplitErrorType

@StringRes
fun ExpenseCategory.labelRes(): Int = when (this) {
    ExpenseCategory.FOOD -> R.string.cat_food
    ExpenseCategory.GROCERIES -> R.string.cat_groceries
    ExpenseCategory.TRANSPORT -> R.string.cat_transport
    ExpenseCategory.SHOPPING -> R.string.cat_shopping
    ExpenseCategory.HOUSING -> R.string.cat_housing
    ExpenseCategory.UTILITIES -> R.string.cat_utilities
    ExpenseCategory.ENTERTAINMENT -> R.string.cat_entertainment
    ExpenseCategory.HEALTH -> R.string.cat_health
    ExpenseCategory.TRAVEL -> R.string.cat_travel
    ExpenseCategory.SUBSCRIPTIONS -> R.string.cat_subscriptions
    ExpenseCategory.EDUCATION -> R.string.cat_education
    ExpenseCategory.SALARY -> R.string.cat_salary
    ExpenseCategory.FREELANCE -> R.string.cat_freelance
    ExpenseCategory.INVESTMENT -> R.string.cat_investment
    ExpenseCategory.OTHER -> R.string.cat_other
}

@Composable
fun ExpenseCategory.localizedName(): String = stringResource(labelRes())

@StringRes
fun PaymentMethod.labelRes(): Int = when (this) {
    PaymentMethod.CARD -> R.string.pm_card
    PaymentMethod.UPI -> R.string.pm_upi
    PaymentMethod.CASH -> R.string.pm_cash
    PaymentMethod.BANK_TRANSFER -> R.string.pm_bank_transfer
    PaymentMethod.WALLET -> R.string.pm_wallet
    PaymentMethod.CRYPTO -> R.string.pm_crypto
}

@Composable
fun PaymentMethod.localizedName(): String = stringResource(labelRes())

@StringRes
fun RecurrenceInterval.labelRes(): Int = when (this) {
    RecurrenceInterval.WEEKLY -> R.string.rec_weekly
    RecurrenceInterval.MONTHLY -> R.string.rec_monthly
    RecurrenceInterval.YEARLY -> R.string.rec_yearly
}

@Composable
fun RecurrenceInterval.localizedName(): String = stringResource(labelRes())

@StringRes
fun AccountType.labelRes(): Int = when (this) {
    AccountType.CHECKING -> R.string.acc_checking
    AccountType.SAVINGS -> R.string.acc_savings
    AccountType.CREDIT_CARD -> R.string.acc_credit_card
    AccountType.CASH -> R.string.acc_cash
    AccountType.WALLET -> R.string.acc_wallet
    AccountType.INVESTMENT -> R.string.acc_investment
}

@Composable
fun AccountType.localizedName(): String = stringResource(labelRes())

@StringRes
fun TransactionType.labelRes(): Int = when (this) {
    TransactionType.EXPENSE -> R.string.tx_type_expense
    TransactionType.INCOME -> R.string.tx_type_income
    TransactionType.TRANSFER -> R.string.tx_type_transfer
}

@Composable
fun TransactionType.localizedName(): String = stringResource(labelRes())

@StringRes
fun GroupType.labelRes(): Int = when (this) {
    GroupType.HOME -> R.string.grp_home
    GroupType.TRIP -> R.string.grp_trip
    GroupType.COUPLE -> R.string.grp_couple
    GroupType.WORK -> R.string.grp_work
    GroupType.FRIENDS -> R.string.grp_friends
    GroupType.OTHER -> R.string.grp_other
}

@Composable
fun GroupType.localizedName(): String = stringResource(labelRes())

@StringRes
fun SplitType.labelRes(): Int = when (this) {
    SplitType.EQUAL -> R.string.split_equal
    SplitType.EXACT -> R.string.split_exact
    SplitType.PERCENTAGE -> R.string.split_percentage
    SplitType.SHARES -> R.string.split_shares
}

@Composable
fun SplitType.localizedName(): String = stringResource(labelRes())

@StringRes
fun AnalyticsPeriod.labelRes(): Int = when (this) {
    AnalyticsPeriod.THIS_MONTH -> R.string.period_this_month
    AnalyticsPeriod.LAST_MONTH -> R.string.period_last_month
    AnalyticsPeriod.LAST_30_DAYS -> R.string.period_last_30_days
}

@Composable
fun AnalyticsPeriod.localizedName(): String = stringResource(labelRes())

@StringRes
fun ThemeMode.labelRes(): Int = when (this) {
    ThemeMode.SYSTEM -> R.string.theme_system
    ThemeMode.DARK -> R.string.theme_dark
    ThemeMode.LIGHT -> R.string.theme_light
}

@Composable
fun ThemeMode.localizedName(): String = stringResource(labelRes())

@Composable
fun SplitCalculationResult.Error.localizedMessage(): String = when (errorType) {
    SplitErrorType.AMOUNT_NOT_POSITIVE -> stringResource(R.string.split_err_amount_positive)
    SplitErrorType.NO_MEMBERS -> stringResource(R.string.split_err_select_member)
    SplitErrorType.EXACT_MISMATCH -> stringResource(R.string.split_err_exact_mismatch, param ?: "")
    SplitErrorType.PERCENT_SUM -> stringResource(R.string.split_err_percent_sum, param ?: "")
    SplitErrorType.SHARES_NOT_POSITIVE -> stringResource(R.string.split_err_shares_positive)
}
