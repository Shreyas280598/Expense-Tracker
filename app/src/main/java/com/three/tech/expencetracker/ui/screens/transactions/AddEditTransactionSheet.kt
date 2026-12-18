package com.three.tech.expencetracker.ui.screens.transactions

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.three.tech.expencetracker.R
import com.three.tech.expencetracker.domain.model.Account
import com.three.tech.expencetracker.domain.model.ExpenseCategory
import com.three.tech.expencetracker.domain.model.PaymentMethod
import com.three.tech.expencetracker.domain.model.RecurrenceInterval
import com.three.tech.expencetracker.domain.model.SplitGroup
import com.three.tech.expencetracker.domain.model.Transaction
import com.three.tech.expencetracker.domain.model.TransactionType
import com.three.tech.expencetracker.ui.theme.LocalFinTechColors
import com.three.tech.expencetracker.ui.util.color
import com.three.tech.expencetracker.ui.util.icon
import com.three.tech.expencetracker.ui.util.localizedName

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditTransactionSheet(
    existingTransaction: Transaction?,
    initialType: TransactionType,
    accounts: List<Account>,
    groups: List<SplitGroup>,
    currencySymbol: String,
    onDismiss: () -> Unit,
    onSave: (existing: Transaction?, newTx: Transaction, splitGroupId: Long?) -> Unit,
    onDelete: ((Transaction) -> Unit)? = null
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val finColors = LocalFinTechColors.current

    var type by remember { mutableStateOf(existingTransaction?.type ?: initialType) }
    var title by remember { mutableStateOf(existingTransaction?.title ?: "") }
    var amountText by remember {
        mutableStateOf(existingTransaction?.amount?.let { if (it > 0) it.toString() else "" } ?: "")
    }
    var category by remember {
        mutableStateOf(
            existingTransaction?.category
                ?: if (initialType == TransactionType.INCOME) ExpenseCategory.SALARY else ExpenseCategory.FOOD
        )
    }
    var paymentMethod by remember { mutableStateOf(existingTransaction?.paymentMethod ?: PaymentMethod.CARD) }
    var accountId by remember {
        mutableStateOf(existingTransaction?.accountId ?: accounts.firstOrNull()?.id ?: 1L)
    }
    var toAccountId by remember {
        mutableStateOf(
            existingTransaction?.toAccountId
                ?: accounts.firstOrNull { it.id != accountId }?.id
        )
    }
    var merchant by remember { mutableStateOf(existingTransaction?.merchantName ?: "") }
    var notes by remember { mutableStateOf(existingTransaction?.notes ?: "") }
    var tagsText by remember { mutableStateOf(existingTransaction?.tags?.joinToString(", ") ?: "") }
    var isRecurring by remember { mutableStateOf(existingTransaction?.isRecurring ?: false) }
    var recurrenceInterval by remember {
        mutableStateOf(existingTransaction?.recurrenceInterval ?: RecurrenceInterval.MONTHLY)
    }
    var splitGroupId by remember { mutableStateOf<Long?>(existingTransaction?.linkedGroupId) }

    val availableCategories = when (type) {
        TransactionType.INCOME -> ExpenseCategory.incomeCategories
        TransactionType.EXPENSE -> ExpenseCategory.expenseCategories
        TransactionType.TRANSFER -> listOf(ExpenseCategory.INVESTMENT, ExpenseCategory.OTHER)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (existingTransaction == null) {
                        stringResource(R.string.record_transaction_title)
                    } else {
                        stringResource(R.string.edit_transaction_title)
                    },
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                if (existingTransaction != null && onDelete != null) {
                    IconButton(onClick = { onDelete(existingTransaction) }) {
                        Icon(
                            imageVector = Icons.Rounded.Delete,
                            contentDescription = stringResource(R.string.action_delete),
                            tint = finColors.negative
                        )
                    }
                }
            }

            // Type selector
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                TransactionType.entries.forEachIndexed { index, txType ->
                    SegmentedButton(
                        selected = type == txType,
                        onClick = {
                            type = txType
                            category = when (txType) {
                                TransactionType.INCOME -> ExpenseCategory.SALARY
                                TransactionType.EXPENSE -> ExpenseCategory.FOOD
                                TransactionType.TRANSFER -> ExpenseCategory.INVESTMENT
                            }
                        },
                        shape = SegmentedButtonDefaults.itemShape(index, TransactionType.entries.size)
                    ) {
                        Text(txType.localizedName())
                    }
                }
            }

            // Amount + quick amounts
            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it },
                label = { Text(stringResource(R.string.amount_with_currency, currencySymbol)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                textStyle = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.fillMaxWidth()
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf(10, 25, 50, 100, 250, 500)) { preset ->
                    FilterChip(
                        selected = false,
                        onClick = { amountText = preset.toString() },
                        label = { Text("$currencySymbol$preset") }
                    )
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text(stringResource(R.string.transaction_title_hint)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Category picker
            Text(stringResource(R.string.category_label), style = MaterialTheme.typography.labelLarge)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(availableCategories) { cat ->
                    val selected = category == cat
                    val color = cat.color()
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { category = cat },
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) color.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(
                            1.dp,
                            if (selected) color else MaterialTheme.colorScheme.outlineVariant
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = cat.icon(),
                                contentDescription = null,
                                tint = color,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = cat.localizedName(),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
            }

            // Account picker
            if (accounts.isNotEmpty()) {
                Text(
                    text = if (type == TransactionType.TRANSFER) {
                        stringResource(R.string.from_account_label)
                    } else {
                        stringResource(R.string.account_label)
                    },
                    style = MaterialTheme.typography.labelLarge
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(accounts) { acc ->
                        FilterChip(
                            selected = accountId == acc.id,
                            onClick = { accountId = acc.id },
                            label = { Text(acc.name) }
                        )
                    }
                }
            } else {
                Text(
                    text = stringResource(R.string.auto_wallet_notice),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (type == TransactionType.TRANSFER && accounts.size > 1) {
                Text(stringResource(R.string.to_account_label), style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(accounts.filter { it.id != accountId }) { acc ->
                        FilterChip(
                            selected = toAccountId == acc.id,
                            onClick = { toAccountId = acc.id },
                            label = { Text(acc.name) }
                        )
                    }
                }
            }

            // Payment method
            Text(stringResource(R.string.payment_method_label), style = MaterialTheme.typography.labelLarge)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(PaymentMethod.entries) { method ->
                    FilterChip(
                        selected = paymentMethod == method,
                        onClick = { paymentMethod = method },
                        label = { Text(method.localizedName()) }
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = merchant,
                    onValueChange = { merchant = it },
                    label = { Text(stringResource(R.string.merchant_label)) },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = tagsText,
                    onValueChange = { tagsText = it },
                    label = { Text(stringResource(R.string.tags_label)) },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text(stringResource(R.string.notes_optional_label)) },
                modifier = Modifier.fillMaxWidth()
            )

            // Recurring toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(stringResource(R.string.recurring_transaction_title), style = MaterialTheme.typography.titleSmall)
                    Text(
                        stringResource(R.string.recurring_transaction_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(checked = isRecurring, onCheckedChange = { isRecurring = it })
            }
            if (isRecurring) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(RecurrenceInterval.entries) { interval ->
                        FilterChip(
                            selected = recurrenceInterval == interval,
                            onClick = { recurrenceInterval = interval },
                            label = { Text(interval.localizedName()) }
                        )
                    }
                }
            }

            // Optional Splitwise Group link when creating new Expense
            if (existingTransaction == null && type == TransactionType.EXPENSE && groups.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f))
                        .padding(12.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = stringResource(R.string.split_with_group_prompt),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item {
                                FilterChip(
                                    selected = splitGroupId == null,
                                    onClick = { splitGroupId = null },
                                    label = { Text(stringResource(R.string.personal_only_chip)) }
                                )
                            }
                            items(groups) { grp ->
                                FilterChip(
                                    selected = splitGroupId == grp.id,
                                    onClick = { splitGroupId = grp.id },
                                    label = { Text(grp.name) }
                                )
                            }
                        }
                    }
                }
            }

            val parsedAmount = amountText.toDoubleOrNull() ?: 0.0
            val fallbackCategoryTitle = category.localizedName()
            Button(
                onClick = {
                    val tags = tagsText.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                    val tx = Transaction(
                        id = existingTransaction?.id ?: 0L,
                        title = title.trim().ifEmpty { fallbackCategoryTitle },
                        amount = parsedAmount,
                        type = type,
                        category = category,
                        paymentMethod = paymentMethod,
                        accountId = accountId,
                        toAccountId = if (type == TransactionType.TRANSFER) toAccountId else null,
                        timestamp = existingTransaction?.timestamp ?: System.currentTimeMillis(),
                        notes = notes.trim(),
                        merchantName = merchant.trim(),
                        tags = tags,
                        isRecurring = isRecurring,
                        recurrenceInterval = if (isRecurring) recurrenceInterval else null,
                        linkedGroupId = splitGroupId
                    )
                    onSave(existingTransaction, tx, splitGroupId)
                },
                enabled = parsedAmount > 0.0,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text(
                    text = if (existingTransaction == null) {
                        stringResource(R.string.save_transaction)
                    } else {
                        stringResource(R.string.update_transaction)
                    },
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.height(18.dp))
        }
    }
}
