package com.three.tech.expencetracker.ui.screens.analytics

import android.content.Intent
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.three.tech.expencetracker.R
import com.three.tech.expencetracker.domain.usecase.AnalyticsPeriod
import com.three.tech.expencetracker.ui.components.AnimatedNeonProgressBar
import com.three.tech.expencetracker.ui.components.GlassBentoCard
import com.three.tech.expencetracker.ui.components.InteractiveDonutChart
import com.three.tech.expencetracker.ui.components.SpendPulseLineChart
import com.three.tech.expencetracker.ui.theme.LocalFinTechColors
import com.three.tech.expencetracker.ui.util.formatCompactMoney
import com.three.tech.expencetracker.ui.util.formatMoney
import com.three.tech.expencetracker.ui.util.localizedName
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun AnalyticsScreen(
    uiState: AnalyticsUiState,
    onPeriodChange: (AnalyticsPeriod) -> Unit,
    onGenerateCsv: suspend () -> String,
    modifier: Modifier = Modifier
) {
    val finColors = LocalFinTechColors.current
    val currency = uiState.preferences.currencySymbol
    val context = LocalContext.current
    val resources = LocalResources.current
    val scope = rememberCoroutineScope()
    var selectedSlice by remember { mutableStateOf<Int?>(null) }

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
                        text = stringResource(R.string.analytics_header),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = stringResource(R.string.analytics_title),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                FilledTonalButton(
                    onClick = {
                        scope.launch {
                            val csv = onGenerateCsv()
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/csv"
                                putExtra(Intent.EXTRA_SUBJECT, resources.getString(R.string.export_csv_subject))
                                putExtra(Intent.EXTRA_TEXT, csv)
                            }
                            context.startActivity(
                                Intent.createChooser(sendIntent, resources.getString(R.string.export_csv_chooser))
                            )
                        }
                    },
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = stringResource(R.string.cd_export_csv))
                    Spacer(Modifier.padding(horizontal = 3.dp))
                    Text(stringResource(R.string.csv_button))
                }
            }
        }

        // Period Switcher
        item {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                AnalyticsPeriod.entries.forEachIndexed { idx, period ->
                    SegmentedButton(
                        selected = uiState.selectedPeriod == period,
                        onClick = {
                            selectedSlice = null
                            onPeriodChange(period)
                        },
                        shape = SegmentedButtonDefaults.itemShape(idx, AnalyticsPeriod.entries.size)
                    ) {
                        Text(period.localizedName(), maxLines = 1)
                    }
                }
            }
        }

        // Cashflow & Burn Rate Bento Grid
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                GlassBentoCard(
                    accentColor = finColors.positive,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(stringResource(R.string.net_cash_flow), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = formatMoney(uiState.insights.netCashFlow, currency, showSign = true),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (uiState.insights.netCashFlow >= 0) finColors.positive else finColors.negative
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = stringResource(
                            R.string.savings_rate_value,
                            String.format(Locale.US, "%.1f", uiState.insights.savingsRatePercent)
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                GlassBentoCard(
                    accentColor = finColors.warning,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(stringResource(R.string.daily_burn_rate), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = formatCompactMoney(uiState.insights.dailyAverageSpend, currency) + stringResource(R.string.per_day_suffix),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = stringResource(
                            R.string.projected_short,
                            formatCompactMoney(uiState.insights.projectedMonthSpend, currency)
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Interactive Category Donut
        item {
            GlassBentoCard(accentColor = MaterialTheme.colorScheme.secondary) {
                Text(
                    text = stringResource(R.string.category_breakdown),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = stringResource(R.string.category_breakdown_hint),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(14.dp))
                InteractiveDonutChart(
                    breakdown = uiState.insights.categoryBreakdown,
                    totalExpense = uiState.insights.monthExpense,
                    currencySymbol = currency,
                    selectedCategoryIndex = selectedSlice,
                    onSelectCategory = { selectedSlice = it }
                )
            }
        }

        // 7-Day Pulse
        item {
            GlassBentoCard(accentColor = MaterialTheme.colorScheme.primary) {
                Text(
                    text = stringResource(R.string.spending_velocity_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(10.dp))
                SpendPulseLineChart(
                    dailyTrend = uiState.insights.dailyTrend,
                    currencySymbol = currency
                )
            }
        }

        // Payment Method Split
        if (uiState.insights.paymentMethodTotals.isNotEmpty()) {
            item {
                val totalMethodSpend = uiState.insights.paymentMethodTotals.values.sum().coerceAtLeast(1.0)
                GlassBentoCard(accentColor = finColors.info) {
                    Text(
                        text = stringResource(R.string.payment_channels_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(12.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        uiState.insights.paymentMethodTotals.entries
                            .sortedByDescending { it.value }
                            .forEach { (method, total) ->
                                val ratio = (total / totalMethodSpend).toFloat()
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(method.localizedName(), style = MaterialTheme.typography.labelLarge)
                                        Text(
                                            text = "${formatMoney(total, currency)} (${(ratio * 100).toInt()}%)",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    AnimatedNeonProgressBar(
                                        progress = ratio,
                                        color = MaterialTheme.colorScheme.primary,
                                        height = 6.dp
                                    )
                                }
                            }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(84.dp)) }
    }
}
