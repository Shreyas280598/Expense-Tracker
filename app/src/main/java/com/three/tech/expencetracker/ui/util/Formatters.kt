package com.three.tech.expencetracker.ui.util

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.BusinessCenter
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LaptopMac
import androidx.compose.material.icons.rounded.LocalDining
import androidx.compose.material.icons.rounded.LocalGroceryStore
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Work
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.three.tech.expencetracker.domain.model.AccountType
import com.three.tech.expencetracker.domain.model.ExpenseCategory
import com.three.tech.expencetracker.domain.model.GroupType
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

fun formatMoney(amount: Double, currencySymbol: String, showSign: Boolean = false): String {
    val absAmount = abs(amount)
    val nf = NumberFormat.getNumberInstance(Locale.getDefault()).apply {
        minimumFractionDigits = 2
        maximumFractionDigits = 2
    }
    val formatted = nf.format(absAmount)
    return when {
        amount < -0.004 -> "-$currencySymbol$formatted"
        showSign && amount > 0.004 -> "+$currencySymbol$formatted"
        else -> "$currencySymbol$formatted"
    }
}

fun formatCompactMoney(amount: Double, currencySymbol: String): String {
    val absVal = abs(amount)
    val prefix = if (amount < -0.004) "-" else ""
    return when {
        absVal >= 1_000_000 -> String.format(Locale.US, "%s%s%.1fM", prefix, currencySymbol, absVal / 1_000_000)
        absVal >= 10_000 -> String.format(Locale.US, "%s%s%.1fK", prefix, currencySymbol, absVal / 1_000)
        else -> formatMoney(amount, currencySymbol)
    }
}

fun formatDateShort(timestamp: Long): String {
    val fmt = SimpleDateFormat("MMM d", Locale.getDefault())
    return fmt.format(Date(timestamp))
}

fun formatDateTime(timestamp: Long): String {
    val fmt = SimpleDateFormat("MMM d, h:mm a", Locale.getDefault())
    return fmt.format(Date(timestamp))
}

fun formatDateSectionHeader(timestamp: Long): String {
    val fmt = SimpleDateFormat("EEEE, MMM d", Locale.getDefault())
    return fmt.format(Date(timestamp))
}

fun ExpenseCategory.icon(): ImageVector = when (this) {
    ExpenseCategory.FOOD -> Icons.Rounded.LocalDining
    ExpenseCategory.GROCERIES -> Icons.Rounded.LocalGroceryStore
    ExpenseCategory.TRANSPORT -> Icons.Rounded.DirectionsCar
    ExpenseCategory.SHOPPING -> Icons.Rounded.ShoppingBag
    ExpenseCategory.HOUSING -> Icons.Rounded.Home
    ExpenseCategory.UTILITIES -> Icons.Rounded.Bolt
    ExpenseCategory.ENTERTAINMENT -> Icons.Rounded.Movie
    ExpenseCategory.HEALTH -> Icons.Rounded.Favorite
    ExpenseCategory.TRAVEL -> Icons.Rounded.Flight
    ExpenseCategory.SUBSCRIPTIONS -> Icons.Rounded.Repeat
    ExpenseCategory.EDUCATION -> Icons.Rounded.School
    ExpenseCategory.SALARY -> Icons.Rounded.Payments
    ExpenseCategory.FREELANCE -> Icons.Rounded.LaptopMac
    ExpenseCategory.INVESTMENT -> Icons.AutoMirrored.Rounded.TrendingUp
    ExpenseCategory.OTHER -> Icons.Rounded.Category
}

fun ExpenseCategory.color(): Color = Color(defaultColorHex)

fun AccountType.icon(): ImageVector = when (this) {
    AccountType.CHECKING -> Icons.Rounded.AccountBalance
    AccountType.SAVINGS -> Icons.Rounded.Savings
    AccountType.CREDIT_CARD -> Icons.Rounded.CreditCard
    AccountType.CASH -> Icons.Rounded.Payments
    AccountType.WALLET -> Icons.Rounded.AccountBalanceWallet
    AccountType.INVESTMENT -> Icons.AutoMirrored.Rounded.TrendingUp
}

fun GroupType.icon(): ImageVector = when (this) {
    GroupType.HOME -> Icons.Rounded.Home
    GroupType.TRIP -> Icons.Rounded.Flight
    GroupType.COUPLE -> Icons.Rounded.Favorite
    GroupType.WORK -> Icons.Rounded.Work
    GroupType.FRIENDS -> Icons.Rounded.Group
    GroupType.OTHER -> Icons.Rounded.BusinessCenter
}
