package com.three.tech.expencetracker.ui.screens.onboarding

import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.three.tech.expencetracker.R
import com.three.tech.expencetracker.domain.model.ThemeMode
import com.three.tech.expencetracker.domain.model.UserPreferences
import com.three.tech.expencetracker.ui.components.AnimatedNeonProgressBar
import com.three.tech.expencetracker.ui.components.GlassBentoCard
import com.three.tech.expencetracker.ui.components.HealthScoreGauge
import com.three.tech.expencetracker.ui.theme.LocalFinTechColors
import com.three.tech.expencetracker.ui.util.localizedName
import kotlinx.coroutines.launch

private data class OnboardingCurrency(val symbol: String, val code: String)

private val onboardingCurrencies = listOf(
    OnboardingCurrency("$", "USD"),
    OnboardingCurrency("₹", "INR"),
    OnboardingCurrency("€", "EUR"),
    OnboardingCurrency("£", "GBP"),
    OnboardingCurrency("¥", "JPY")
)

@Composable
fun OnboardingScreen(
    preferences: UserPreferences,
    onPreviewThemeMode: (ThemeMode) -> Unit,
    onPreviewDynamicColor: (Boolean) -> Unit,
    onComplete: (
        userName: String,
        currencySymbol: String,
        currencyCode: String,
        themeMode: ThemeMode,
        dynamicColorEnabled: Boolean
    ) -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pagerState = rememberPagerState(pageCount = { 4 })
    val scope = rememberCoroutineScope()

    var userName by remember(preferences.userName) { mutableStateOf(preferences.userName) }
    var selectedCurrency by remember(preferences.currencyCode) {
        mutableStateOf(
            onboardingCurrencies.firstOrNull { it.code == preferences.currencyCode }
                ?: onboardingCurrencies.first()
        )
    }
    var selectedThemeMode by remember(preferences.themeMode) { mutableStateOf(preferences.themeMode) }
    var dynamicColor by remember(preferences.dynamicColorEnabled) {
        mutableStateOf(preferences.dynamicColorEnabled)
    }

    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        primary.copy(alpha = 0.08f),
                        MaterialTheme.colorScheme.background,
                        secondary.copy(alpha = 0.06f)
                    )
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = primary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = stringResource(R.string.brand_quantum_ledger),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = primary
                )
            }
            if (pagerState.currentPage < 3) {
                TextButton(onClick = onSkip) {
                    Text(stringResource(R.string.action_skip))
                }
            }
        }

        // Pager Content
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.weight(1f)
        ) { page ->
            when (page) {
                0 -> TelemetrySlide(currencySymbol = selectedCurrency.symbol)
                1 -> SplitwiseSlide(currencySymbol = selectedCurrency.symbol)
                2 -> VaultSlide(currencySymbol = selectedCurrency.symbol)
                else -> PersonalizeSlide(
                    userName = userName,
                    onUserNameChange = { userName = it },
                    selectedCurrency = selectedCurrency,
                    onCurrencySelect = { selectedCurrency = it },
                    selectedThemeMode = selectedThemeMode,
                    onThemeModeSelect = {
                        selectedThemeMode = it
                        onPreviewThemeMode(it)
                    },
                    dynamicColor = dynamicColor,
                    onDynamicColorChange = {
                        dynamicColor = it
                        onPreviewDynamicColor(it)
                    }
                )
            }
        }

        // Bottom Controls & Animated Indicators
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(4) { index ->
                    val isSelected = pagerState.currentPage == index
                    val width by animateDpAsState(
                        targetValue = if (isSelected) 28.dp else 8.dp,
                        animationSpec = tween(250),
                        label = "dotWidth"
                    )
                    val color by animateColorAsState(
                        targetValue = if (isSelected) primary else MaterialTheme.colorScheme.outlineVariant,
                        label = "dotColor"
                    )
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .width(width)
                            .height(8.dp)
                            .clip(CircleShape)
                            .background(color)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally)
            ) {
                if (pagerState.currentPage > 0) {
                    OutlinedButton(
                        onClick = {
                            scope.launch {
                                pagerState.animateScrollToPage(pagerState.currentPage - 1)
                            }
                        },
                        modifier = Modifier.height(52.dp)
                    ) {
                        Text(stringResource(R.string.action_back))
                    }
                }
                Button(
                    onClick = {
                        if (pagerState.currentPage < 3) {
                            scope.launch {
                                pagerState.animateScrollToPage(pagerState.currentPage + 1)
                            }
                        } else {
                            onComplete(
                                userName,
                                selectedCurrency.symbol,
                                selectedCurrency.code,
                                selectedThemeMode,
                                dynamicColor
                            )
                        }
                    },
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .widthIn(min = 200.dp, max = 320.dp)
                        .height(52.dp)
                ) {
                    if (pagerState.currentPage < 3) {
                        Text(stringResource(R.string.action_continue), fontWeight = FontWeight.Bold)
                        Spacer(Modifier.width(8.dp))
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null)
                    } else {
                        Icon(Icons.Rounded.RocketLaunch, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.onboarding_launch), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun TelemetrySlide(currencySymbol: String) {
    val finColors = LocalFinTechColors.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        SlideHeader(
            badge = stringResource(R.string.onboarding_slide1_badge),
            title = stringResource(R.string.onboarding_slide1_title),
            subtitle = stringResource(R.string.onboarding_slide1_subtitle)
        )

        GlassBentoCard(accentColor = MaterialTheme.colorScheme.primary) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.onboarding_slide1_card_label),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${currencySymbol}16,930.50",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.onboarding_slide1_card_status),
                        style = MaterialTheme.typography.labelMedium,
                        color = finColors.positive
                    )
                }
                HealthScoreGauge(score = 91)
            }
            Spacer(Modifier.height(14.dp))
            AnimatedNeonProgressBar(progress = 0.72f, color = MaterialTheme.colorScheme.primary)
        }

        FeatureBulletRow(
            icon = Icons.Rounded.Insights,
            tint = MaterialTheme.colorScheme.primary,
            title = stringResource(R.string.onboarding_slide1_feat1_title),
            body = stringResource(R.string.onboarding_slide1_feat1_body)
        )
        FeatureBulletRow(
            icon = Icons.Rounded.AccountBalanceWallet,
            tint = finColors.positive,
            title = stringResource(R.string.onboarding_slide1_feat2_title),
            body = stringResource(R.string.onboarding_slide1_feat2_body)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SplitwiseSlide(currencySymbol: String) {
    val finColors = LocalFinTechColors.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        SlideHeader(
            badge = stringResource(R.string.onboarding_slide2_badge),
            title = stringResource(R.string.onboarding_slide2_title),
            subtitle = stringResource(R.string.onboarding_slide2_subtitle)
        )

        GlassBentoCard(accentColor = MaterialTheme.colorScheme.secondary) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.onboarding_slide2_sample_group),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = stringResource(R.string.onboarding_slide2_sample_meta),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.Groups,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(Modifier.height(12.dp))
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(stringResource(R.string.onboarding_slide2_sample_pair), fontWeight = FontWeight.Bold)
                    Text(
                        text = "${currencySymbol}160.00",
                        fontWeight = FontWeight.Bold,
                        color = finColors.positive
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    stringResource(R.string.split_equal),
                    stringResource(R.string.split_exact),
                    stringResource(R.string.split_percentage),
                    stringResource(R.string.split_shares)
                ).forEach { mode ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.14f),
                        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f))
                    ) {
                        Text(
                            text = mode,
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        FeatureBulletRow(
            icon = Icons.Rounded.CheckCircle,
            tint = finColors.positive,
            title = stringResource(R.string.onboarding_slide2_feat1_title),
            body = stringResource(R.string.onboarding_slide2_feat1_body)
        )
    }
}

@Composable
private fun VaultSlide(currencySymbol: String) {
    val finColors = LocalFinTechColors.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        SlideHeader(
            badge = stringResource(R.string.onboarding_slide3_badge),
            title = stringResource(R.string.onboarding_slide3_title),
            subtitle = stringResource(R.string.onboarding_slide3_subtitle)
        )

        GlassBentoCard(accentColor = MaterialTheme.colorScheme.tertiary) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(stringResource(R.string.onboarding_slide3_sample_budget), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text("${currencySymbol}310 / ${currencySymbol}450", style = MaterialTheme.typography.labelLarge, color = finColors.warning)
            }
            Spacer(Modifier.height(8.dp))
            AnimatedNeonProgressBar(progress = 0.69f, color = finColors.warning)
            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(stringResource(R.string.onboarding_slide3_sample_goal), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text("70%", style = MaterialTheme.typography.labelLarge, color = finColors.positive)
            }
            Spacer(Modifier.height(8.dp))
            AnimatedNeonProgressBar(progress = 0.70f, color = finColors.positive)
        }

        FeatureBulletRow(
            icon = Icons.Rounded.NotificationsActive,
            tint = finColors.warning,
            title = stringResource(R.string.onboarding_slide3_feat1_title),
            body = stringResource(R.string.onboarding_slide3_feat1_body)
        )
        FeatureBulletRow(
            icon = Icons.Rounded.Repeat,
            tint = MaterialTheme.colorScheme.primary,
            title = stringResource(R.string.onboarding_slide3_feat2_title),
            body = stringResource(R.string.onboarding_slide3_feat2_body)
        )
        FeatureBulletRow(
            icon = Icons.Rounded.Savings,
            tint = finColors.positive,
            title = stringResource(R.string.onboarding_slide3_feat3_title),
            body = stringResource(R.string.onboarding_slide3_feat3_body)
        )
    }
}

@Composable
private fun PersonalizeSlide(
    userName: String,
    onUserNameChange: (String) -> Unit,
    selectedCurrency: OnboardingCurrency,
    onCurrencySelect: (OnboardingCurrency) -> Unit,
    selectedThemeMode: ThemeMode,
    onThemeModeSelect: (ThemeMode) -> Unit,
    dynamicColor: Boolean,
    onDynamicColorChange: (Boolean) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SlideHeader(
            badge = stringResource(R.string.onboarding_slide4_badge),
            title = stringResource(R.string.onboarding_slide4_title),
            subtitle = stringResource(R.string.onboarding_slide4_subtitle)
        )

        OutlinedTextField(
            value = userName,
            onValueChange = onUserNameChange,
            label = { Text(stringResource(R.string.onboarding_name_label)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Text(stringResource(R.string.onboarding_currency_label), style = MaterialTheme.typography.labelLarge)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            onboardingCurrencies.forEach { cur ->
                FilterChip(
                    selected = selectedCurrency.code == cur.code,
                    onClick = { onCurrencySelect(cur) },
                    label = { Text("${cur.symbol} ${cur.code}") },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Text(stringResource(R.string.theme_appearance_label), style = MaterialTheme.typography.labelLarge)
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            ThemeMode.entries.forEachIndexed { idx, mode ->
                SegmentedButton(
                    selected = selectedThemeMode == mode,
                    onClick = { onThemeModeSelect(mode) },
                    shape = SegmentedButtonDefaults.itemShape(idx, ThemeMode.entries.size)
                ) {
                    Text(mode.localizedName())
                }
            }
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            GlassBentoCard(contentPadding = 14.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.dynamic_color_title), style = MaterialTheme.typography.titleSmall)
                        Text(
                            stringResource(R.string.dynamic_color_subtitle_short),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(checked = dynamicColor, onCheckedChange = onDynamicColorChange)
                }
            }
        }
    }
}

@Composable
private fun SlideHeader(
    badge: String,
    title: String,
    subtitle: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Surface(
            shape = RoundedCornerShape(50),
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
        ) {
            Text(
                text = badge,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
            )
        }
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun FeatureBulletRow(
    icon: ImageVector,
    tint: Color,
    title: String,
    body: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(tint.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text(text = body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
