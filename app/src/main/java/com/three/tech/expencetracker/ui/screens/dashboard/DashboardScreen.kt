package com.three.tech.expencetracker.ui.screens.dashboard

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.CallSplit
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.three.tech.expencetracker.R
import com.three.tech.expencetracker.domain.model.Account
import com.three.tech.expencetracker.domain.model.AccountType
import com.three.tech.expencetracker.domain.model.BudgetProgress
import com.three.tech.expencetracker.domain.model.Subscription
import com.three.tech.expencetracker.domain.model.Transaction
import com.three.tech.expencetracker.domain.model.TransactionType
import com.three.tech.expencetracker.ui.components.AnimatedNeonProgressBar
import com.three.tech.expencetracker.ui.components.GlassBentoCard
import com.three.tech.expencetracker.ui.components.HealthScoreGauge
import com.three.tech.expencetracker.ui.components.QuickActionPill
import com.three.tech.expencetracker.ui.components.SectionHeader
import com.three.tech.expencetracker.ui.components.SpendPulseLineChart
import com.three.tech.expencetracker.ui.components.TransactionRowItem
import com.three.tech.expencetracker.ui.theme.LocalFinTechColors
import com.three.tech.expencetracker.ui.util.color
import com.three.tech.expencetracker.ui.util.formatCompactMoney
import com.three.tech.expencetracker.ui.util.formatDateShort
import com.three.tech.expencetracker.ui.util.formatMoney
import com.three.tech.expencetracker.ui.util.icon
import com.three.tech.expencetracker.ui.util.localizedName
import kotlin.math.abs

@Composable
fun DashboardScreen(
    uiState: DashboardUiState,
    onAddTransaction: (TransactionType) -> Unit,
    onEditTransaction: (Transaction) -> Unit,
    onOpenSplitwise: () -> Unit,
    onOpenAllTransactions: () -> Unit,
    onOpenVault: () -> Unit,
    onOpenSettings: () -> Unit,
    onSaveAccount: (Account) -> Unit,
    modifier: Modifier = Modifier
) {
    val finColors = LocalFinTechColors.current
    val currency = uiState.preferences.currencySymbol
    var showAddAccountSheet by remember { mutableStateOf(false) }

    val animatedNetWorth by animateFloatAsState(
        targetValue = uiState.insights.totalNetWorth.toFloat(),
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "netWorth"
    )

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Futuristic Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.brand_quantum_ledger),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (uiState.preferences.userName.isBlank()) {
                            stringResource(R.string.welcome_default)
                        } else {
                            stringResource(R.string.welcome_user, uiState.preferences.userName)
                        },
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                FilledTonalIconButton(
                    onClick = onOpenSettings,
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = stringResource(R.string.cd_settings),
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        // Hero Balance & Financial IQ Card
        item {
            val heroBrush = Brush.linearGradient(
                colors = listOf(
                    MaterialTheme.colorScheme.primary.copy(alpha = if (finColors.isDark) 0.24f else 0.14f),
                    MaterialTheme.colorScheme.secondary.copy(alpha = if (finColors.isDark) 0.20f else 0.12f),
                    MaterialTheme.colorScheme.surfaceContainerLow
                )
            )
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(
                    1.2.dp,
                    Brush.linearGradient(
                        listOf(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.55f),
                            MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)
                        )
                    )
                )
            ) {
                Box(
                    modifier = Modifier
                        .background(heroBrush)
                        .padding(20.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.total_net_balance),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = formatMoney(animatedNetWorth.toDouble(), currency),
                                    style = MaterialTheme.typography.displaySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            HealthScoreGauge(score = uiState.insights.healthScore)
                        }

                        // Income / Expense / Splitwise Net Pills
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            HeroMetricPill(
                                label = stringResource(R.string.label_income),
                                value = formatCompactMoney(uiState.insights.monthIncome, currency),
                                tint = finColors.positive,
                                modifier = Modifier.weight(1f)
                            )
                            HeroMetricPill(
                                label = stringResource(R.string.label_expense),
                                value = formatCompactMoney(uiState.insights.monthExpense, currency),
                                tint = finColors.negative,
                                modifier = Modifier.weight(1f)
                            )
                            val splitNet = uiState.splitOverview.netBalance
                            HeroMetricPill(
                                label = if (splitNet >= 0) {
                                    stringResource(R.string.label_split_owed)
                                } else {
                                    stringResource(R.string.label_you_owe)
                                },
                                value = formatCompactMoney(abs(splitNet), currency),
                                tint = if (splitNet >= 0) MaterialTheme.colorScheme.primary else finColors.warning,
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable(onClick = onOpenSplitwise)
                            )
                        }
                    }
                }
            }
        }

        // Quick Actions Strip
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickActionPill(
                    label = stringResource(R.string.label_expense),
                    icon = Icons.Rounded.ArrowUpward,
                    tint = finColors.negative,
                    onClick = { onAddTransaction(TransactionType.EXPENSE) },
                    modifier = Modifier.weight(1f)
                )
                QuickActionPill(
                    label = stringResource(R.string.label_income),
                    icon = Icons.Rounded.ArrowDownward,
                    tint = finColors.positive,
                    onClick = { onAddTransaction(TransactionType.INCOME) },
                    modifier = Modifier.weight(1f)
                )
                QuickActionPill(
                    label = stringResource(R.string.label_transfer),
                    icon = Icons.Rounded.SwapHoriz,
                    tint = finColors.info,
                    onClick = { onAddTransaction(TransactionType.TRANSFER) },
                    modifier = Modifier.weight(1f)
                )
                QuickActionPill(
                    label = stringResource(R.string.quick_split_bill),
                    icon = Icons.AutoMirrored.Rounded.CallSplit,
                    tint = MaterialTheme.colorScheme.secondary,
                    onClick = onOpenSplitwise,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Accounts Carousel
        item {
            SectionHeader(
                title = stringResource(R.string.section_accounts_wallets),
                actionLabel = stringResource(R.string.action_add),
                onActionClick = { showAddAccountSheet = true }
            )
            Spacer(Modifier.height(8.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(uiState.accounts, key = { it.id }) { account ->
                    AccountHoloCard(account = account, currencySymbol = currency)
                }
                item {
                    Surface(
                        modifier = Modifier
                            .width(120.dp)
                            .height(124.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .clickable { showAddAccountSheet = true },
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = stringResource(R.string.new_account),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = stringResource(R.string.new_account),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }

        // 7-Day Spend Pulse Chart
        item {
            GlassBentoCard(accentColor = MaterialTheme.colorScheme.primary) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.spend_pulse_title),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = stringResource(
                                R.string.projected_month_spend,
                                formatCompactMoney(uiState.insights.projectedMonthSpend, currency)
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = stringResource(R.string.percent_saved, uiState.insights.savingsRatePercent.toInt()),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                SpendPulseLineChart(
                    dailyTrend = uiState.insights.dailyTrend,
                    currencySymbol = currency
                )
            }
        }

        // Budget Alerts / Progress Preview
        if (uiState.budgetProgress.isNotEmpty()) {
            item {
                SectionHeader(
                    title = stringResource(R.string.section_monthly_budgets),
                    actionLabel = stringResource(R.string.nav_vault),
                    onActionClick = onOpenVault
                )
                Spacer(Modifier.height(8.dp))
                GlassBentoCard(accentColor = MaterialTheme.colorScheme.tertiary) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        uiState.budgetProgress.take(3).forEach { bp ->
                            BudgetCompactRow(bp = bp, currencySymbol = currency)
                        }
                    }
                }
            }
        }

        // Upcoming Subscriptions
        if (uiState.upcomingSubscriptions.isNotEmpty()) {
            item {
                SectionHeader(
                    title = stringResource(R.string.section_upcoming_recurring),
                    actionLabel = stringResource(R.string.action_manage),
                    onActionClick = onOpenVault
                )
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(uiState.upcomingSubscriptions, key = { it.id }) { sub ->
                        SubscriptionChipCard(sub = sub, currencySymbol = currency, onClick = onOpenVault)
                    }
                }
            }
        }

        // Recent Activity
        item {
            SectionHeader(
                title = stringResource(R.string.section_recent_activity),
                actionLabel = stringResource(R.string.action_see_all),
                onActionClick = onOpenAllTransactions
            )
        }

        if (uiState.recentTransactions.isEmpty()) {
            item {
                GlassBentoCard {
                    Text(
                        text = stringResource(R.string.empty_recent_transactions),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            val accountMap = uiState.accounts.associateBy { it.id }
            items(uiState.recentTransactions, key = { it.id }) { tx ->
                TransactionRowItem(
                    transaction = tx,
                    account = accountMap[tx.accountId],
                    currencySymbol = currency,
                    onClick = { onEditTransaction(tx) }
                )
            }
        }

        item { Spacer(Modifier.height(84.dp)) }
    }

    if (showAddAccountSheet) {
        AddAccountBottomSheet(
            onDismiss = { showAddAccountSheet = false },
            onSave = {
                onSaveAccount(it)
                showAddAccountSheet = false
            }
        )
    }
}

@Composable
private fun HeroMetricPill(
    label: String,
    value: String,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.clip(RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.88f),
        border = BorderStroke(0.8.dp, tint.copy(alpha = 0.40f))
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.82f),
                maxLines = 1
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = tint,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun AccountHoloCard(
    account: Account,
    currencySymbol: String
) {
    val accent = Color(account.accentColorHex)
    val finColors = LocalFinTechColors.current
    Surface(
        modifier = Modifier
            .width(178.dp)
            .height(124.dp),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        listOf(
                            accent.copy(alpha = if (finColors.isDark) 0.18f else 0.12f),
                            Color.Transparent
                        )
                    )
                )
                .padding(14.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = account.type.icon(),
                        contentDescription = account.type.localizedName(),
                        tint = accent,
                        modifier = Modifier.size(20.dp)
                    )
                    if (account.lastFourDigits.isNotBlank()) {
                        Text(
                            text = "•• ${account.lastFourDigits}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Column {
                    Text(
                        text = account.name,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = formatMoney(account.balance, currencySymbol),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun BudgetCompactRow(bp: BudgetProgress, currencySymbol: String) {
    val finColors = LocalFinTechColors.current
    val barColor = when {
        bp.isOverBudget -> finColors.negative
        bp.isAlertTriggered -> finColors.warning
        else -> bp.budget.category.color()
    }
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(
                    imageVector = bp.budget.category.icon(),
                    contentDescription = null,
                    tint = barColor,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = bp.budget.category.localizedName(),
                    style = MaterialTheme.typography.labelLarge
                )
                if (bp.isAlertTriggered) {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsActive,
                        contentDescription = stringResource(R.string.cd_budget_alert),
                        tint = barColor,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
            Text(
                text = "${formatCompactMoney(bp.spent, currencySymbol)} / ${formatCompactMoney(bp.budget.monthlyLimit, currencySymbol)}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        AnimatedNeonProgressBar(progress = bp.percentUsed, color = barColor)
    }
}

@Composable
private fun SubscriptionChipCard(
    sub: Subscription,
    currencySymbol: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .width(168.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Repeat,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = formatDateShort(sub.nextBillingDateMillis),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Text(
                text = sub.name,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${formatMoney(sub.amount, currencySymbol)} / ${sub.billingCycle.localizedName()}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddAccountBottomSheet(
    onDismiss: () -> Unit,
    onSave: (Account) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember { mutableStateOf("") }
    var balanceText by remember { mutableStateOf("") }
    var digits by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf(AccountType.CHECKING) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = stringResource(R.string.add_account_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(stringResource(R.string.account_name_hint)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = balanceText,
                    onValueChange = { balanceText = it },
                    label = { Text(stringResource(R.string.starting_balance_hint)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = digits,
                    onValueChange = { digits = it.take(4) },
                    label = { Text(stringResource(R.string.last_four_hint)) },
                    singleLine = true,
                    modifier = Modifier.width(100.dp)
                )
            }
            Text(stringResource(R.string.account_type_label), style = MaterialTheme.typography.labelLarge)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(AccountType.entries) { type ->
                    FilterChip(
                        selected = selectedType == type,
                        onClick = { selectedType = type },
                        label = { Text(type.localizedName()) }
                    )
                }
            }
            val fallbackName = selectedType.localizedName()
            Button(
                onClick = {
                    val bal = balanceText.toDoubleOrNull() ?: 0.0
                    val colorHex = when (selectedType) {
                        AccountType.CHECKING -> 0xFF00E5FF
                        AccountType.SAVINGS -> 0xFF00E676
                        AccountType.CREDIT_CARD -> 0xFFA855F7
                        AccountType.CASH -> 0xFF22C55E
                        AccountType.WALLET -> 0xFFF59E0B
                        AccountType.INVESTMENT -> 0xFF38BDF8
                    }
                    onSave(
                        Account(
                            name = name.trim().ifEmpty { fallbackName },
                            type = selectedType,
                            balance = bal,
                            accentColorHex = colorHex,
                            lastFourDigits = digits.trim()
                        )
                    )
                },
                enabled = name.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.save_account))
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
