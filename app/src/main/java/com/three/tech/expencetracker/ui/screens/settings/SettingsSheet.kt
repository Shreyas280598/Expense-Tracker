package com.three.tech.expencetracker.ui.screens.settings

import android.os.Build
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.three.tech.expencetracker.R
import com.three.tech.expencetracker.domain.model.ThemeMode
import com.three.tech.expencetracker.domain.model.UserPreferences
import com.three.tech.expencetracker.ui.util.localizedName

private data class CurrencyOption(val symbol: String, val code: String)

private val currencies = listOf(
    CurrencyOption("$", "USD"),
    CurrencyOption("₹", "INR"),
    CurrencyOption("€", "EUR"),
    CurrencyOption("£", "GBP"),
    CurrencyOption("¥", "JPY")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(
    preferences: UserPreferences,
    onUpdateName: (String) -> Unit,
    onUpdateCurrency: (String, String) -> Unit,
    onUpdateIncomeTarget: (Double) -> Unit,
    onUpdateThemeMode: (ThemeMode) -> Unit,
    onUpdateDynamicColor: (Boolean) -> Unit,
    onClearAllData: () -> Unit,
    onReplayOnboarding: () -> Unit = {},
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember(preferences.userName) { mutableStateOf(preferences.userName) }
    var targetText by remember(preferences.monthlyIncomeTarget) {
        mutableStateOf(preferences.monthlyIncomeTarget.toInt().toString())
    }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = stringResource(R.string.settings_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(stringResource(R.string.display_name_label)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = targetText,
                onValueChange = { targetText = it },
                label = { Text(stringResource(R.string.monthly_income_target_label, preferences.currencySymbol)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = {
                    onUpdateName(name)
                    targetText.toDoubleOrNull()?.let(onUpdateIncomeTarget)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.apply_profile))
            }

            Text(stringResource(R.string.currency_label), style = MaterialTheme.typography.labelLarge)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(currencies) { cur ->
                    FilterChip(
                        selected = preferences.currencyCode == cur.code,
                        onClick = { onUpdateCurrency(cur.symbol, cur.code) },
                        label = { Text("${cur.symbol} ${cur.code}") }
                    )
                }
            }

            Text(stringResource(R.string.theme_appearance_label), style = MaterialTheme.typography.labelLarge)
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                ThemeMode.entries.forEachIndexed { idx, mode ->
                    SegmentedButton(
                        selected = preferences.themeMode == mode,
                        onClick = { onUpdateThemeMode(mode) },
                        shape = SegmentedButtonDefaults.itemShape(idx, ThemeMode.entries.size)
                    ) {
                        Text(mode.localizedName())
                    }
                }
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.dynamic_color_title), style = MaterialTheme.typography.titleSmall)
                        Text(
                            stringResource(R.string.dynamic_color_subtitle_long),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = preferences.dynamicColorEnabled,
                        onCheckedChange = onUpdateDynamicColor
                    )
                }
            }

            OutlinedButton(
                onClick = onReplayOnboarding,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.replay_onboarding))
            }

            OutlinedButton(
                onClick = {
                    onClearAllData()
                    onDismiss()
                },
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.clear_all_data))
            }

            Spacer(Modifier.height(18.dp))
        }
    }
}
