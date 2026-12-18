package com.three.tech.expencetracker.ui.screens.vault

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.three.tech.expencetracker.R
import com.three.tech.expencetracker.domain.model.Account
import com.three.tech.expencetracker.domain.model.Budget
import com.three.tech.expencetracker.domain.model.ExpenseCategory
import com.three.tech.expencetracker.domain.model.RecurrenceInterval
import com.three.tech.expencetracker.domain.model.SavingsGoal
import com.three.tech.expencetracker.domain.model.Subscription
import com.three.tech.expencetracker.domain.usecase.ComputeFinancialInsightsUseCase
import com.three.tech.expencetracker.ui.components.AnimatedNeonProgressBar
import com.three.tech.expencetracker.ui.components.GlassBentoCard
import com.three.tech.expencetracker.ui.components.SectionHeader
import com.three.tech.expencetracker.ui.theme.LocalFinTechColors
import com.three.tech.expencetracker.ui.util.color
import com.three.tech.expencetracker.ui.util.formatCompactMoney
import com.three.tech.expencetracker.ui.util.formatDateShort
import com.three.tech.expencetracker.ui.util.formatMoney
import com.three.tech.expencetracker.ui.util.icon
import com.three.tech.expencetracker.ui.util.localizedName

@Composable
fun VaultScreen(
    uiState: VaultUiState,
    onSaveBudget: (Budget) -> Unit,
    onDeleteBudget: (Long) -> Unit,
    onSaveGoal: (SavingsGoal) -> Unit,
    onBoostGoal: (Long, Double) -> Unit,
    onDeleteGoal: (Long) -> Unit,
    onSaveSubscription: (Subscription) -> Unit,
    onToggleSubscription: (Subscription) -> Unit,
    onPaySubscription: (Subscription) -> Unit,
    onDeleteSubscription: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val finColors = LocalFinTechColors.current
    val currency = uiState.preferences.currencySymbol
    var selectedTab by remember { mutableIntStateOf(0) }
    var showAddBudget by remember { mutableStateOf(false) }
    var showAddGoal by remember { mutableStateOf(false) }
    var showAddSubscription by remember { mutableStateOf(false) }

    val tabs = listOf(
        stringResource(R.string.vault_tab_budgets),
        stringResource(R.string.vault_tab_goals),
        stringResource(R.string.vault_tab_subscriptions)
    )

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(R.string.vault_header),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = stringResource(R.string.vault_title),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        item {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                tabs.forEachIndexed { idx, title ->
                    SegmentedButton(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        shape = SegmentedButtonDefaults.itemShape(idx, tabs.size)
                    ) {
                        Text(title, maxLines = 1)
                    }
                }
            }
        }

        when (selectedTab) {
            0 -> {
                item {
                    SectionHeader(
                        title = stringResource(R.string.monthly_category_budgets),
                        actionLabel = stringResource(R.string.add_budget),
                        onActionClick = { showAddBudget = true }
                    )
                }
                if (uiState.budgetProgress.isEmpty()) {
                    item {
                        GlassBentoCard {
                            Text(stringResource(R.string.empty_budgets))
                        }
                    }
                } else {
                    items(uiState.budgetProgress, key = { it.budget.id }) { bp ->
                        val barColor = when {
                            bp.isOverBudget -> finColors.negative
                            bp.isAlertTriggered -> finColors.warning
                            else -> bp.budget.category.color()
                        }
                        GlassBentoCard(accentColor = barColor) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = bp.budget.category.icon(),
                                        contentDescription = null,
                                        tint = barColor,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Column {
                                        Text(
                                            text = bp.budget.category.localizedName(),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = if (bp.isOverBudget) {
                                                stringResource(R.string.over_by_amount, formatMoney(bp.overage, currency))
                                            } else {
                                                stringResource(R.string.remaining_left, formatMoney(bp.remaining, currency))
                                            },
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = if (bp.isOverBudget) finColors.negative else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "${(bp.percentUsed * 100).toInt()}%",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = barColor
                                    )
                                    IconButton(onClick = { onDeleteBudget(bp.budget.id) }) {
                                        Icon(
                                            Icons.Rounded.Delete,
                                            contentDescription = stringResource(R.string.cd_delete_budget),
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            AnimatedNeonProgressBar(progress = bp.percentUsed, color = barColor)
                            Spacer(Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = stringResource(R.string.spent_label, formatMoney(bp.spent, currency)),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = stringResource(R.string.cap_label, formatMoney(bp.budget.monthlyLimit, currency)),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            1 -> {
                item {
                    SectionHeader(
                        title = stringResource(R.string.savings_targets),
                        actionLabel = stringResource(R.string.new_goal),
                        onActionClick = { showAddGoal = true }
                    )
                }
                if (uiState.savingsGoals.isEmpty()) {
                    item {
                        GlassBentoCard {
                            Text(stringResource(R.string.empty_goals))
                        }
                    }
                } else {
                    items(uiState.savingsGoals, key = { it.id }) { goal ->
                        val accent = Color(goal.accentColorHex)
                        GlassBentoCard(accentColor = accent) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = goal.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = stringResource(R.string.target_date_label, formatDateShort(goal.targetDateMillis)),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = { onDeleteGoal(goal.id) }) {
                                    Icon(
                                        Icons.Rounded.Delete,
                                        contentDescription = stringResource(R.string.cd_delete_goal),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            AnimatedNeonProgressBar(progress = goal.progress, color = accent, height = 10.dp)
                            Spacer(Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${formatCompactMoney(goal.currentAmount, currency)} / ${formatCompactMoney(goal.targetAmount, currency)} (${(goal.progress * 100).toInt()}%)",
                                    style = MaterialTheme.typography.labelLarge
                                )
                                FilledTonalButton(
                                    onClick = { onBoostGoal(goal.id, 100.0) },
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("${currency}100")
                                }
                            }
                        }
                    }
                }
            }

            2 -> {
                item {
                    GlassBentoCard(accentColor = MaterialTheme.colorScheme.secondary) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(stringResource(R.string.estimated_monthly_load), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    text = formatMoney(uiState.monthlySubscriptionTotal, currency),
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            FilledTonalButton(onClick = { showAddSubscription = true }) {
                                Icon(Icons.Rounded.Add, contentDescription = null)
                                Spacer(Modifier.width(4.dp))
                                Text(stringResource(R.string.action_add))
                            }
                        }
                    }
                }
                items(uiState.subscriptions, key = { it.id }) { sub ->
                    GlassBentoCard(accentColor = sub.category.color()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = sub.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = stringResource(
                                        R.string.subscription_meta,
                                        formatMoney(sub.amount, currency),
                                        sub.billingCycle.localizedName(),
                                        formatDateShort(sub.nextBillingDateMillis)
                                    ),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = sub.isActive,
                                onCheckedChange = { onToggleSubscription(sub) }
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FilledTonalButton(
                                onClick = { onPaySubscription(sub) }
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(stringResource(R.string.pay_and_log_now))
                            }
                            IconButton(onClick = { onDeleteSubscription(sub.id) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = stringResource(R.string.cd_delete_subscription))
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(84.dp)) }
    }

    if (showAddBudget) {
        AddBudgetSheet(
            onDismiss = { showAddBudget = false },
            onSave = {
                onSaveBudget(it)
                showAddBudget = false
            }
        )
    }

    if (showAddGoal) {
        AddGoalSheet(
            onDismiss = { showAddGoal = false },
            onSave = {
                onSaveGoal(it)
                showAddGoal = false
            }
        )
    }

    if (showAddSubscription) {
        AddSubscriptionSheet(
            accounts = uiState.accounts,
            onDismiss = { showAddSubscription = false },
            onSave = {
                onSaveSubscription(it)
                showAddSubscription = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddBudgetSheet(
    onDismiss: () -> Unit,
    onSave: (Budget) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedCategory by remember { mutableStateOf(ExpenseCategory.FOOD) }
    var limitText by remember { mutableStateOf("400") }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(stringResource(R.string.set_monthly_budget), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ExpenseCategory.expenseCategories) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat.localizedName()) }
                    )
                }
            }
            OutlinedTextField(
                value = limitText,
                onValueChange = { limitText = it },
                label = { Text(stringResource(R.string.monthly_limit_label)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            val limit = limitText.toDoubleOrNull() ?: 0.0
            Button(
                onClick = {
                    onSave(
                        Budget(
                            category = selectedCategory,
                            monthlyLimit = limit,
                            monthKey = ComputeFinancialInsightsUseCase.currentMonthKey()
                        )
                    )
                },
                enabled = limit > 0.0,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.save_budget))
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddGoalSheet(
    onDismiss: () -> Unit,
    onSave: (SavingsGoal) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember { mutableStateOf("") }
    var targetText by remember { mutableStateOf("") }
    var currentText by remember { mutableStateOf("0") }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(stringResource(R.string.create_savings_goal), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(stringResource(R.string.goal_name_hint)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = targetText,
                onValueChange = { targetText = it },
                label = { Text(stringResource(R.string.target_amount_label)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = currentText,
                onValueChange = { currentText = it },
                label = { Text(stringResource(R.string.initial_saved_label)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            val target = targetText.toDoubleOrNull() ?: 0.0
            Button(
                onClick = {
                    onSave(
                        SavingsGoal(
                            name = name.trim(),
                            targetAmount = target,
                            currentAmount = currentText.toDoubleOrNull() ?: 0.0,
                            targetDateMillis = System.currentTimeMillis() + 90L * 86_400_000L,
                            accentColorHex = 0xFF00E5FF
                        )
                    )
                },
                enabled = name.isNotBlank() && target > 0.0,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.save_goal))
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddSubscriptionSheet(
    accounts: List<Account>,
    onDismiss: () -> Unit,
    onSave: (Subscription) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var cycle by remember { mutableStateOf(RecurrenceInterval.MONTHLY) }
    var accountId by remember { mutableStateOf(accounts.firstOrNull()?.id ?: 1L) }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(stringResource(R.string.add_subscription), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(stringResource(R.string.service_name_hint)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it },
                label = { Text(stringResource(R.string.amount_label)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(RecurrenceInterval.entries) { c ->
                    FilterChip(
                        selected = cycle == c,
                        onClick = { cycle = c },
                        label = { Text(c.localizedName()) }
                    )
                }
            }
            if (accounts.isNotEmpty()) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(accounts) { acc ->
                        FilterChip(
                            selected = accountId == acc.id,
                            onClick = { accountId = acc.id },
                            label = { Text(acc.name) }
                        )
                    }
                }
            }
            val amt = amountText.toDoubleOrNull() ?: 0.0
            Button(
                onClick = {
                    onSave(
                        Subscription(
                            name = name.trim(),
                            amount = amt,
                            billingCycle = cycle,
                            nextBillingDateMillis = System.currentTimeMillis() + cycle.days * 86_400_000L,
                            category = ExpenseCategory.SUBSCRIPTIONS,
                            accountId = accountId
                        )
                    )
                },
                enabled = name.isNotBlank() && amt > 0.0,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.save_subscription))
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
