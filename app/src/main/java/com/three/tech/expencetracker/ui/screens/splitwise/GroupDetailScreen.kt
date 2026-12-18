package com.three.tech.expencetracker.ui.screens.splitwise

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.three.tech.expencetracker.R
import com.three.tech.expencetracker.domain.model.Account
import com.three.tech.expencetracker.domain.model.ExpenseCategory
import com.three.tech.expencetracker.domain.model.GroupMember
import com.three.tech.expencetracker.domain.model.SettlementSuggestion
import com.three.tech.expencetracker.domain.model.SplitExpense
import com.three.tech.expencetracker.domain.model.SplitType
import com.three.tech.expencetracker.domain.usecase.SplitCalculationResult
import com.three.tech.expencetracker.ui.components.GlassBentoCard
import com.three.tech.expencetracker.ui.theme.LocalFinTechColors
import com.three.tech.expencetracker.ui.util.color
import com.three.tech.expencetracker.ui.util.formatDateTime
import com.three.tech.expencetracker.ui.util.formatMoney
import com.three.tech.expencetracker.ui.util.icon
import com.three.tech.expencetracker.ui.util.localizedMessage
import com.three.tech.expencetracker.ui.util.localizedName
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroupDetailScreen(
    uiState: GroupDetailUiState,
    onBack: () -> Unit,
    onPreviewSplit: (Double, SplitType, Map<Long, Double>) -> SplitCalculationResult,
    onAddSplitExpense: (
        title: String,
        totalAmount: Double,
        paidByMemberId: Long,
        splitType: SplitType,
        category: ExpenseCategory,
        participantInputs: Map<Long, Double>,
        notes: String,
        syncAccountId: Long?
    ) -> String?,
    onRecordSettlement: (fromId: Long, toId: Long, amount: Double, notes: String, syncAccountId: Long?) -> Unit,
    onAddMember: (String) -> Unit,
    onDeleteExpense: (Long) -> Unit,
    onDeleteGroup: (() -> Unit) -> Unit
) {
    val summary = uiState.summary
    val currency = uiState.preferences.currencySymbol
    val finColors = LocalFinTechColors.current

    var selectedTab by remember { mutableIntStateOf(0) }
    var showAddExpenseSheet by remember { mutableStateOf(false) }
    var settleSuggestion by remember { mutableStateOf<SettlementSuggestion?>(null) }
    var showCustomSettleSheet by remember { mutableStateOf(false) }
    var showAddMemberDialog by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(summary?.group?.name ?: stringResource(R.string.default_group_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.cd_back))
                    }
                },
                actions = {
                    IconButton(onClick = { showAddMemberDialog = true }) {
                        Icon(Icons.Rounded.PersonAdd, contentDescription = stringResource(R.string.cd_add_member))
                    }
                    IconButton(onClick = { showDeleteConfirm = true }) {
                        Icon(Icons.Rounded.Delete, contentDescription = stringResource(R.string.cd_delete_group))
                    }
                }
            )
        },
        floatingActionButton = {
            if (summary != null) {
                FloatingActionButton(
                    onClick = { showAddExpenseSheet = true },
                    containerColor = MaterialTheme.colorScheme.primary
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = stringResource(R.string.cd_add_split_expense))
                }
            }
        }
    ) { innerPadding ->
        if (summary == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text(stringResource(R.string.loading_group))
            }
            return@Scaffold
        }

        val memberMap = summary.members.associateBy { it.id }
        val currentUser = summary.members.firstOrNull { it.isCurrentUser }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Group Hero Summary
            item {
                val net = summary.userNetBalance
                val netColor = when {
                    net > 0.01 -> finColors.positive
                    net < -0.01 -> finColors.negative
                    else -> MaterialTheme.colorScheme.primary
                }
                GlassBentoCard(accentColor = netColor) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.total_group_spend, formatMoney(summary.totalGroupSpend, currency)),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = when {
                                    net > 0.01 -> stringResource(R.string.you_are_owed_amount, formatMoney(net, currency))
                                    net < -0.01 -> stringResource(R.string.you_owe_amount, formatMoney(abs(net), currency))
                                    else -> stringResource(R.string.all_settled_up)
                                },
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = netColor
                            )
                        }
                        FilledTonalButton(
                            onClick = {
                                settleSuggestion = summary.simplifiedDebts.firstOrNull()
                                showCustomSettleSheet = true
                            }
                        ) {
                            Icon(Icons.Rounded.Handshake, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(R.string.action_settle))
                        }
                    }
                }
            }

            // Segmented Tabs
            item {
                val tabs = listOf(
                    stringResource(R.string.tab_expenses_count, summary.expenses.size),
                    stringResource(R.string.tab_balances_debts)
                )
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    tabs.forEachIndexed { idx, label ->
                        SegmentedButton(
                            selected = selectedTab == idx,
                            onClick = { selectedTab = idx },
                            shape = SegmentedButtonDefaults.itemShape(idx, tabs.size)
                        ) {
                            Text(label, maxLines = 1)
                        }
                    }
                }
            }

            if (selectedTab == 0) {
                if (summary.expenses.isEmpty()) {
                    item {
                        GlassBentoCard {
                            Text(
                                text = stringResource(R.string.empty_group_expenses),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    items(summary.expenses, key = { it.id }) { exp ->
                        SplitExpenseRow(
                            expense = exp,
                            memberMap = memberMap,
                            currentUserId = currentUser?.id,
                            currencySymbol = currency,
                            onDelete = { onDeleteExpense(exp.id) }
                        )
                    }
                }
            } else {
                // Simplified Debts Section
                item {
                    GlassBentoCard(accentColor = MaterialTheme.colorScheme.primary) {
                        Text(
                            text = stringResource(R.string.simplified_debts_title),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(10.dp))
                        if (summary.simplifiedDebts.isEmpty()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = finColors.positive)
                                Text(stringResource(R.string.group_completely_settled))
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                summary.simplifiedDebts.forEach { debt ->
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text(debt.fromMember.name, fontWeight = FontWeight.Bold)
                                                Icon(
                                                    Icons.AutoMirrored.Rounded.ArrowForward,
                                                    contentDescription = stringResource(R.string.cd_owes),
                                                    modifier = Modifier.size(16.dp),
                                                    tint = MaterialTheme.colorScheme.primary
                                                )
                                                Text(debt.toMember.name, fontWeight = FontWeight.Bold)
                                            }
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Text(
                                                    text = formatMoney(debt.amount, currency),
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                                FilledTonalButton(
                                                    onClick = {
                                                        settleSuggestion = debt
                                                        showCustomSettleSheet = true
                                                    },
                                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                                                ) {
                                                    Text(stringResource(R.string.action_settle))
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Individual Member Net Balances
                item {
                    GlassBentoCard(accentColor = MaterialTheme.colorScheme.secondary) {
                        Text(
                            text = stringResource(R.string.member_net_balances),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(10.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            summary.memberBalances.forEach { mb ->
                                val col = when {
                                    mb.netBalance > 0.01 -> finColors.positive
                                    mb.netBalance < -0.01 -> finColors.negative
                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(32.dp)
                                                .clip(CircleShape)
                                                .background(col.copy(alpha = 0.16f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = mb.member.name.take(1).uppercase(),
                                                style = MaterialTheme.typography.labelLarge,
                                                color = col
                                            )
                                        }
                                        Text(mb.member.name, style = MaterialTheme.typography.titleSmall)
                                    }
                                    Text(
                                        text = when {
                                            mb.netBalance > 0.01 -> "+${formatMoney(mb.netBalance, currency)}"
                                            mb.netBalance < -0.01 -> "-${formatMoney(abs(mb.netBalance), currency)}"
                                            else -> stringResource(R.string.settled_label)
                                        },
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = col
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(84.dp)) }
        }

        if (showAddExpenseSheet) {
            AddSplitExpenseSheet(
                members = summary.members,
                accounts = uiState.accounts,
                currencySymbol = currency,
                onPreviewSplit = onPreviewSplit,
                onDismiss = { showAddExpenseSheet = false },
                onSave = { title, amt, paidBy, splitType, cat, inputs, notes, syncAcc ->
                    val err = onAddSplitExpense(title, amt, paidBy, splitType, cat, inputs, notes, syncAcc)
                    if (err == null) showAddExpenseSheet = false
                    err
                }
            )
        }

        if (showCustomSettleSheet) {
            SettleUpSheet(
                members = summary.members,
                accounts = uiState.accounts,
                initialSuggestion = settleSuggestion,
                currencySymbol = currency,
                onDismiss = { showCustomSettleSheet = false },
                onConfirm = { fromId, toId, amt, notes, syncAcc ->
                    onRecordSettlement(fromId, toId, amt, notes, syncAcc)
                    showCustomSettleSheet = false
                }
            )
        }

        if (showAddMemberDialog) {
            var memberName by remember { mutableStateOf("") }
            AlertDialog(
                onDismissRequest = { showAddMemberDialog = false },
                title = { Text(stringResource(R.string.add_group_member_title)) },
                text = {
                    OutlinedTextField(
                        value = memberName,
                        onValueChange = { memberName = it },
                        label = { Text(stringResource(R.string.friend_name_hint)) },
                        singleLine = true
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            onAddMember(memberName)
                            showAddMemberDialog = false
                        },
                        enabled = memberName.isNotBlank()
                    ) {
                        Text(stringResource(R.string.action_add))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddMemberDialog = false }) { Text(stringResource(R.string.action_cancel)) }
                }
            )
        }

        if (showDeleteConfirm) {
            AlertDialog(
                onDismissRequest = { showDeleteConfirm = false },
                title = { Text(stringResource(R.string.delete_group_confirm_title, summary.group.name)) },
                text = { Text(stringResource(R.string.delete_group_confirm_body)) },
                confirmButton = {
                    Button(onClick = {
                        showDeleteConfirm = false
                        onDeleteGroup(onBack)
                    }) {
                        Text(stringResource(R.string.action_delete))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteConfirm = false }) { Text(stringResource(R.string.action_cancel)) }
                }
            )
        }
    }
}

@Composable
private fun SplitExpenseRow(
    expense: SplitExpense,
    memberMap: Map<Long, GroupMember>,
    currentUserId: Long?,
    currencySymbol: String,
    onDelete: () -> Unit
) {
    val finColors = LocalFinTechColors.current
    val payerName = memberMap[expense.paidByMemberId]?.name ?: stringResource(R.string.someone_fallback)
    val userShare = expense.shares.firstOrNull { it.memberId == currentUserId }?.amountOwed ?: 0.0
    val userPaid = expense.paidByMemberId == currentUserId

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (expense.isSettlement) finColors.positive.copy(alpha = 0.16f)
                        else expense.category.color().copy(alpha = 0.16f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (expense.isSettlement) Icons.Rounded.Handshake else expense.category.icon(),
                    contentDescription = null,
                    tint = if (expense.isSettlement) finColors.positive else expense.category.color(),
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (expense.isSettlement) {
                        val toId = expense.shares.firstOrNull()?.memberId
                        val toName = memberMap[toId]?.name ?: stringResource(R.string.member_fallback)
                        stringResource(R.string.payer_paid_receiver, payerName, toName)
                    } else {
                        expense.title
                    },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = if (expense.isSettlement) {
                        stringResource(R.string.settlement_timestamp, formatDateTime(expense.timestamp))
                    } else {
                        stringResource(
                            R.string.payer_paid_amount_split,
                            payerName,
                            formatMoney(expense.totalAmount, currencySymbol),
                            expense.splitType.localizedName(),
                            formatDateTime(expense.timestamp)
                        )
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (!expense.isSettlement && currentUserId != null) {
                val netForUser = if (userPaid) expense.totalAmount - userShare else -userShare
                if (abs(netForUser) > 0.01) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = if (netForUser > 0) stringResource(R.string.you_lent) else stringResource(R.string.you_borrowed),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = formatMoney(abs(netForUser), currencySymbol),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = if (netForUser > 0) finColors.positive else finColors.negative
                        )
                    }
                }
            } else if (expense.isSettlement) {
                Text(
                    text = formatMoney(expense.totalAmount, currencySymbol),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = finColors.positive
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Rounded.Delete,
                    contentDescription = stringResource(R.string.cd_delete_expense),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddSplitExpenseSheet(
    members: List<GroupMember>,
    accounts: List<Account>,
    currencySymbol: String,
    onPreviewSplit: (Double, SplitType, Map<Long, Double>) -> SplitCalculationResult,
    onDismiss: () -> Unit,
    onSave: (
        title: String,
        totalAmount: Double,
        paidByMemberId: Long,
        splitType: SplitType,
        category: ExpenseCategory,
        participantInputs: Map<Long, Double>,
        notes: String,
        syncAccountId: Long?
    ) -> String?
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val finColors = LocalFinTechColors.current

    var title by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var paidById by remember {
        mutableStateOf(members.firstOrNull { it.isCurrentUser }?.id ?: members.firstOrNull()?.id ?: 0L)
    }
    var splitType by remember { mutableStateOf(SplitType.EQUAL) }
    var category by remember { mutableStateOf(ExpenseCategory.FOOD) }
    var notes by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    var syncToPersonal by remember { mutableStateOf(false) }
    var selectedAccountId by remember { mutableStateOf(accounts.firstOrNull()?.id) }

    val selectedMemberIds = remember(members) {
        mutableStateMapOf<Long, Boolean>().apply {
            members.forEach { put(it.id, true) }
        }
    }
    val customInputs = remember(members) {
        mutableStateMapOf<Long, String>().apply {
            val equalPct = if (members.isNotEmpty()) 100.0 / members.size else 100.0
            members.forEach { put(it.id, String.format(java.util.Locale.US, "%.1f", equalPct)) }
        }
    }

    val parsedAmount = amountText.toDoubleOrNull() ?: 0.0
    val activeInputs = members
        .filter { selectedMemberIds[it.id] == true }
        .associate { member ->
            val v = when (splitType) {
                SplitType.EQUAL -> 1.0
                SplitType.SHARES -> (customInputs[member.id]?.toDoubleOrNull() ?: 1.0).coerceAtLeast(0.0)
                SplitType.EXACT, SplitType.PERCENTAGE -> customInputs[member.id]?.toDoubleOrNull() ?: 0.0
            }
            member.id to v
        }

    val preview = if (parsedAmount > 0.0) onPreviewSplit(parsedAmount, splitType, activeInputs) else null

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(stringResource(R.string.add_split_expense), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text(stringResource(R.string.split_description_hint)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = amountText,
                onValueChange = {
                    amountText = it
                    errorMessage = null
                },
                label = { Text(stringResource(R.string.total_amount_currency, currencySymbol)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Text(stringResource(R.string.paid_by_label), style = MaterialTheme.typography.labelLarge)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(members, key = { it.id }) { m ->
                    FilterChip(
                        selected = paidById == m.id,
                        onClick = { paidById = m.id },
                        label = { Text(m.name) }
                    )
                }
            }

            Text(stringResource(R.string.split_method_label), style = MaterialTheme.typography.labelLarge)
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SplitType.entries.forEachIndexed { idx, st ->
                    SegmentedButton(
                        selected = splitType == st,
                        onClick = {
                            splitType = st
                            errorMessage = null
                            val activeCount = members.count { selectedMemberIds[it.id] == true }.coerceAtLeast(1)
                            members.forEach { m ->
                                customInputs[m.id] = when (st) {
                                    SplitType.EQUAL, SplitType.SHARES -> "1"
                                    SplitType.PERCENTAGE -> String.format(java.util.Locale.US, "%.1f", 100.0 / activeCount)
                                    SplitType.EXACT -> if (parsedAmount > 0.0) {
                                        String.format(java.util.Locale.US, "%.2f", parsedAmount / activeCount)
                                    } else "0"
                                }
                            }
                        },
                        shape = SegmentedButtonDefaults.itemShape(idx, SplitType.entries.size)
                    ) {
                        Text(st.localizedName(), maxLines = 1)
                    }
                }
            }

            // Participants & Per-Member Inputs
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                members.forEach { member ->
                    val checked = selectedMemberIds[member.id] == true
                    val previewShare = (preview as? SplitCalculationResult.Success)
                        ?.shares?.firstOrNull { it.memberId == member.id }?.amountOwed
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Checkbox(
                                checked = checked,
                                onCheckedChange = { selectedMemberIds[member.id] = it }
                            )
                            Text(member.name, style = MaterialTheme.typography.bodyLarge)
                        }
                        if (checked) {
                            if (splitType == SplitType.EQUAL) {
                                Text(
                                    text = previewShare?.let { formatMoney(it, currencySymbol) } ?: "—",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            } else {
                                OutlinedTextField(
                                    value = customInputs[member.id] ?: "",
                                    onValueChange = {
                                        customInputs[member.id] = it
                                        errorMessage = null
                                    },
                                    label = {
                                        Text(
                                            when (splitType) {
                                                SplitType.EXACT -> currencySymbol
                                                SplitType.PERCENTAGE -> "%"
                                                SplitType.SHARES -> "x"
                                                else -> ""
                                            }
                                        )
                                    },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    singleLine = true,
                                    modifier = Modifier.width(110.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (preview is SplitCalculationResult.Error) {
                Text(
                    text = preview.localizedMessage(),
                    style = MaterialTheme.typography.labelMedium,
                    color = finColors.negative
                )
            }
            errorMessage?.let {
                Text(text = it, style = MaterialTheme.typography.labelMedium, color = finColors.negative)
            }

            Text(stringResource(R.string.category_label), style = MaterialTheme.typography.labelLarge)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ExpenseCategory.expenseCategories) { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = { category = cat },
                        label = { Text(cat.localizedName()) }
                    )
                }
            }

            if (accounts.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.log_in_personal_tracker), style = MaterialTheme.typography.titleSmall)
                        Text(
                            stringResource(R.string.sync_share_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(checked = syncToPersonal, onCheckedChange = { syncToPersonal = it })
                }
                if (syncToPersonal) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(accounts) { acc ->
                            FilterChip(
                                selected = selectedAccountId == acc.id,
                                onClick = { selectedAccountId = acc.id },
                                label = { Text(acc.name) }
                            )
                        }
                    }
                }
            }

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text(stringResource(R.string.notes_optional_label)) },
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    val err = onSave(
                        title,
                        parsedAmount,
                        paidById,
                        splitType,
                        category,
                        activeInputs,
                        notes,
                        if (syncToPersonal) selectedAccountId else null
                    )
                    if (err != null) errorMessage = err
                },
                enabled = parsedAmount > 0.0 && preview is SplitCalculationResult.Success,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(stringResource(R.string.save_split_expense), fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettleUpSheet(
    members: List<GroupMember>,
    accounts: List<Account>,
    initialSuggestion: SettlementSuggestion?,
    currencySymbol: String,
    onDismiss: () -> Unit,
    onConfirm: (fromId: Long, toId: Long, amount: Double, notes: String, syncAccountId: Long?) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var fromId by remember {
        mutableStateOf(
            initialSuggestion?.fromMember?.id
                ?: members.firstOrNull { it.isCurrentUser }?.id
                ?: members.firstOrNull()?.id ?: 0L
        )
    }
    var toId by remember {
        mutableStateOf(
            initialSuggestion?.toMember?.id
                ?: members.firstOrNull { it.id != fromId }?.id ?: 0L
        )
    }
    var amountText by remember {
        mutableStateOf(initialSuggestion?.amount?.let { String.format(java.util.Locale.US, "%.2f", it) } ?: "")
    }
    val defaultNote = stringResource(R.string.default_settlement_note)
    var notes by remember(defaultNote) { mutableStateOf(defaultNote) }
    var syncToPersonal by remember { mutableStateOf(false) }
    var selectedAccountId by remember { mutableStateOf(accounts.firstOrNull()?.id) }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(stringResource(R.string.settle_up_title), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(stringResource(R.string.payer_who_paid), style = MaterialTheme.typography.labelLarge)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(members) { m ->
                    FilterChip(
                        selected = fromId == m.id,
                        onClick = { fromId = m.id },
                        label = { Text(m.name) }
                    )
                }
            }
            Text(stringResource(R.string.recipient_who_received), style = MaterialTheme.typography.labelLarge)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(members.filter { it.id != fromId }) { m ->
                    FilterChip(
                        selected = toId == m.id,
                        onClick = { toId = m.id },
                        label = { Text(m.name) }
                    )
                }
            }
            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it },
                label = { Text(stringResource(R.string.settlement_amount_currency, currencySymbol)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text(stringResource(R.string.note_label)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            if (accounts.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(stringResource(R.string.also_log_personal), style = MaterialTheme.typography.titleSmall)
                    Switch(checked = syncToPersonal, onCheckedChange = { syncToPersonal = it })
                }
                if (syncToPersonal) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(accounts) { acc ->
                            FilterChip(
                                selected = selectedAccountId == acc.id,
                                onClick = { selectedAccountId = acc.id },
                                label = { Text(acc.name) }
                            )
                        }
                    }
                }
            }
            val amt = amountText.toDoubleOrNull() ?: 0.0
            Button(
                onClick = {
                    onConfirm(fromId, toId, amt, notes, if (syncToPersonal) selectedAccountId else null)
                },
                enabled = amt > 0.0 && fromId != toId,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(stringResource(R.string.record_settlement), fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
