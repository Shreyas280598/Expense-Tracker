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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.three.tech.expencetracker.R
import com.three.tech.expencetracker.domain.model.GroupSummary
import com.three.tech.expencetracker.domain.model.GroupType
import com.three.tech.expencetracker.ui.components.GlassBentoCard
import com.three.tech.expencetracker.ui.components.SectionHeader
import com.three.tech.expencetracker.ui.theme.LocalFinTechColors
import com.three.tech.expencetracker.ui.util.formatCompactMoney
import com.three.tech.expencetracker.ui.util.formatMoney
import com.three.tech.expencetracker.ui.util.icon
import com.three.tech.expencetracker.ui.util.localizedName
import kotlin.math.abs

@Composable
fun SplitwiseScreen(
    uiState: SplitwiseUiState,
    onOpenGroup: (Long) -> Unit,
    onCreateGroup: (name: String, description: String, type: GroupType, friends: List<String>) -> Unit,
    modifier: Modifier = Modifier
) {
    val finColors = LocalFinTechColors.current
    val currency = uiState.preferences.currencySymbol
    val overview = uiState.overview
    var showCreateGroupSheet by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.splitwise_header),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = stringResource(R.string.splitwise_title),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                FilledTonalButton(
                    onClick = { showCreateGroupSheet = true },
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text(stringResource(R.string.new_group))
                }
            }
        }

        // Overall Split Balance Card
        item {
            val net = overview.netBalance
            val netColor = when {
                net > 0.01 -> finColors.positive
                net < -0.01 -> finColors.negative
                else -> MaterialTheme.colorScheme.primary
            }
            GlassBentoCard(accentColor = netColor) {
                Text(
                    text = stringResource(R.string.overall_net_split),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = when {
                        net > 0.01 -> stringResource(R.string.you_are_owed_amount, formatMoney(net, currency))
                        net < -0.01 -> stringResource(R.string.you_owe_amount, formatMoney(abs(net), currency))
                        else -> stringResource(R.string.all_groups_settled)
                    },
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = netColor
                )
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        color = finColors.positive.copy(alpha = 0.12f),
                        border = BorderStroke(0.8.dp, finColors.positive.copy(alpha = 0.30f))
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(stringResource(R.string.owed_to_you), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                text = formatMoney(overview.totalOwedToUser, currency),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = finColors.positive
                            )
                        }
                    }
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        color = finColors.negative.copy(alpha = 0.12f),
                        border = BorderStroke(0.8.dp, finColors.negative.copy(alpha = 0.30f))
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(stringResource(R.string.you_owe_lower), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                text = formatMoney(overview.totalUserOwes, currency),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = finColors.negative
                            )
                        }
                    }
                }
            }
        }

        item {
            SectionHeader(
                title = stringResource(R.string.your_groups_count, overview.groupSummaries.size),
                actionLabel = stringResource(R.string.action_create),
                onActionClick = { showCreateGroupSheet = true }
            )
        }

        if (overview.groupSummaries.isEmpty()) {
            item {
                GlassBentoCard {
                    Text(
                        text = stringResource(R.string.empty_split_groups),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(overview.groupSummaries, key = { it.group.id }) { summary ->
                SplitGroupCard(
                    summary = summary,
                    currencySymbol = currency,
                    onClick = { onOpenGroup(summary.group.id) }
                )
            }
        }

        item { Spacer(Modifier.height(84.dp)) }
    }

    if (showCreateGroupSheet) {
        CreateGroupSheet(
            onDismiss = { showCreateGroupSheet = false },
            onSave = { name, desc, type, friends ->
                onCreateGroup(name, desc, type, friends)
                showCreateGroupSheet = false
            }
        )
    }
}

@Composable
private fun SplitGroupCard(
    summary: GroupSummary,
    currencySymbol: String,
    onClick: () -> Unit
) {
    val finColors = LocalFinTechColors.current
    val net = summary.userNetBalance
    val statusColor = when {
        net > 0.01 -> finColors.positive
        net < -0.01 -> finColors.negative
        else -> MaterialTheme.colorScheme.primary
    }

    GlassBentoCard(
        accentColor = statusColor,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = summary.group.type.icon(),
                    contentDescription = summary.group.type.localizedName(),
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = summary.group.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = stringResource(
                        R.string.group_meta,
                        summary.members.size,
                        formatCompactMoney(summary.totalGroupSpend, currencySymbol)
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                if (abs(net) <= 0.01) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(
                            Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = finColors.positive,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = stringResource(R.string.settled_label),
                            style = MaterialTheme.typography.labelLarge,
                            color = finColors.positive
                        )
                    }
                } else {
                    Text(
                        text = if (net > 0) stringResource(R.string.owed_to_you_lower) else stringResource(R.string.you_owe_lower),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = formatMoney(abs(net), currencySymbol),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = statusColor
                    )
                }
            }
        }
        if (summary.simplifiedDebts.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))
            val topDebt = summary.simplifiedDebts.first()
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh
            ) {
                val baseDebt = "${topDebt.fromMember.name} → ${topDebt.toMember.name}: ${formatMoney(topDebt.amount, currencySymbol)}"
                val suffix = if (summary.simplifiedDebts.size > 1) {
                    stringResource(R.string.more_debts_suffix, summary.simplifiedDebts.size - 1)
                } else {
                    ""
                }
                Text(
                    text = baseDebt + suffix,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CreateGroupSheet(
    onDismiss: () -> Unit,
    onSave: (name: String, description: String, type: GroupType, friends: List<String>) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf(GroupType.TRIP) }
    var friendsText by remember { mutableStateOf("") }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(stringResource(R.string.create_split_group), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(stringResource(R.string.group_name_hint)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text(stringResource(R.string.description_optional_label)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Text(stringResource(R.string.group_type_label), style = MaterialTheme.typography.labelLarge)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(GroupType.entries) { type ->
                    FilterChip(
                        selected = selectedType == type,
                        onClick = { selectedType = type },
                        label = { Text(type.localizedName()) }
                    )
                }
            }
            OutlinedTextField(
                value = friendsText,
                onValueChange = { friendsText = it },
                label = { Text(stringResource(R.string.members_hint)) },
                placeholder = { Text(stringResource(R.string.members_placeholder)) },
                modifier = Modifier.fillMaxWidth()
            )
            val friends = friendsText.split(",").map { it.trim() }.filter { it.isNotEmpty() }
            Button(
                onClick = { onSave(name, description, selectedType, friends) },
                enabled = name.isNotBlank() && friends.isNotEmpty(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.create_group_count, friends.size + 1))
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
