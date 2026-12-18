package com.three.tech.expencetracker.ui.screens.transactions

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.three.tech.expencetracker.R
import com.three.tech.expencetracker.domain.model.ExpenseCategory
import com.three.tech.expencetracker.domain.model.Transaction
import com.three.tech.expencetracker.domain.model.TransactionType
import com.three.tech.expencetracker.ui.components.GlassBentoCard
import com.three.tech.expencetracker.ui.components.TransactionRowItem
import com.three.tech.expencetracker.ui.theme.LocalFinTechColors
import com.three.tech.expencetracker.ui.util.formatCompactMoney
import com.three.tech.expencetracker.ui.util.formatDateSectionHeader
import com.three.tech.expencetracker.ui.util.localizedName
import java.util.Calendar

@Composable
fun TransactionsScreen(
    uiState: TransactionsUiState,
    onSearchQueryChange: (String) -> Unit,
    onTypeFilterChange: (TransactionType?) -> Unit,
    onCategoryFilterChange: (ExpenseCategory?) -> Unit,
    onAccountFilterChange: (Long?) -> Unit,
    onEditTransaction: (Transaction) -> Unit,
    modifier: Modifier = Modifier
) {
    val finColors = LocalFinTechColors.current
    val currency = uiState.preferences.currencySymbol
    val accountMap = uiState.accounts.associateBy { it.id }

    val grouped = uiState.transactions.groupBy { tx ->
        val cal = Calendar.getInstance().apply {
            timeInMillis = tx.timestamp
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        cal.timeInMillis
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(R.string.activity_ledger_header),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = stringResource(R.string.transactions_title),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Search bar
        item {
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = { Text(stringResource(R.string.search_transactions_hint)) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = stringResource(R.string.action_search)) },
                trailingIcon = {
                    if (uiState.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.action_clear))
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Type & Account Filter Chips
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = uiState.selectedType == null,
                            onClick = { onTypeFilterChange(null) },
                            label = { Text(stringResource(R.string.label_all)) }
                        )
                    }
                    items(TransactionType.entries) { type ->
                        FilterChip(
                            selected = uiState.selectedType == type,
                            onClick = {
                                onTypeFilterChange(if (uiState.selectedType == type) null else type)
                            },
                            label = { Text(type.localizedName()) }
                        )
                    }
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(uiState.accounts, key = { it.id }) { acc ->
                        FilterChip(
                            selected = uiState.selectedAccountId == acc.id,
                            onClick = {
                                onAccountFilterChange(if (uiState.selectedAccountId == acc.id) null else acc.id)
                            },
                            label = { Text(acc.name) }
                        )
                    }
                    items(ExpenseCategory.entries.take(8)) { cat ->
                        FilterChip(
                            selected = uiState.selectedCategory == cat,
                            onClick = {
                                onCategoryFilterChange(if (uiState.selectedCategory == cat) null else cat)
                            },
                            label = { Text(cat.localizedName()) }
                        )
                    }
                }
            }
        }

        // Summary Strip
        item {
            GlassBentoCard(contentPadding = 14.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.entries_count, uiState.transactions.size),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = stringResource(R.string.filtered_summary),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Column {
                            Text(stringResource(R.string.summary_in), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                text = "+${formatCompactMoney(uiState.totalFilteredIncome, currency)}",
                                style = MaterialTheme.typography.labelLarge,
                                color = finColors.positive
                            )
                        }
                        Column {
                            Text(stringResource(R.string.summary_out), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                text = "-${formatCompactMoney(uiState.totalFilteredExpense, currency)}",
                                style = MaterialTheme.typography.labelLarge,
                                color = finColors.negative
                            )
                        }
                    }
                }
            }
        }

        if (grouped.isEmpty()) {
            item {
                GlassBentoCard {
                    Text(
                        text = stringResource(R.string.empty_filtered_transactions),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            grouped.forEach { (dayStart, dayTransactions) ->
                item(key = "header_$dayStart") {
                    Text(
                        text = formatDateSectionHeader(dayStart),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
                items(dayTransactions, key = { it.id }) { tx ->
                    TransactionRowItem(
                        transaction = tx,
                        account = accountMap[tx.accountId],
                        currencySymbol = currency,
                        onClick = { onEditTransaction(tx) }
                    )
                }
            }
        }

        item { Spacer(Modifier.height(84.dp)) }
    }
}
