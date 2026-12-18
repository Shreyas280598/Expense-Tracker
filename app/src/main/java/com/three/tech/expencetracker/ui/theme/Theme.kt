package com.three.tech.expencetracker.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.three.tech.expencetracker.domain.model.ThemeMode

@Immutable
data class FinTechColors(
    val positive: Color,
    val negative: Color,
    val warning: Color,
    val info: Color,
    val glassSurface: Color,
    val glassBorder: Color,
    val isDark: Boolean
)

val LocalFinTechColors = staticCompositionLocalOf {
    FinTechColors(
        positive = PositiveDark,
        negative = NegativeDark,
        warning = WarningDark,
        info = InfoDark,
        glassSurface = ObsidianSurfaceLow,
        glassBorder = ObsidianOutline,
        isDark = true
    )
}

private val CyberDarkColorScheme = darkColorScheme(
    primary = CyberCyan80,
    onPrimary = CyberOnCyan80,
    primaryContainer = CyberCyanContainer80,
    onPrimaryContainer = CyberOnCyanContainer80,
    secondary = NeonViolet80,
    onSecondary = NeonOnViolet80,
    secondaryContainer = NeonVioletContainer80,
    onSecondaryContainer = NeonOnVioletContainer80,
    tertiary = AuroraMint80,
    onTertiary = AuroraOnMint80,
    tertiaryContainer = AuroraMintContainer80,
    onTertiaryContainer = AuroraOnMintContainer80,
    background = ObsidianBg,
    onBackground = TextPrimaryDark,
    surface = ObsidianSurface,
    onSurface = TextPrimaryDark,
    surfaceVariant = ObsidianSurfaceHigh,
    onSurfaceVariant = TextSecondaryDark,
    surfaceContainerLowest = ObsidianBg,
    surfaceContainerLow = ObsidianSurfaceLow,
    surfaceContainer = ObsidianSurface,
    surfaceContainerHigh = ObsidianSurfaceHigh,
    surfaceContainerHighest = ObsidianSurfaceHighest,
    outline = ObsidianOutline,
    outlineVariant = ObsidianOutlineVariant,
    error = NegativeDark
)

private val CyberLightColorScheme = lightColorScheme(
    primary = CyberTeal40,
    onPrimary = CyberOnTeal40,
    primaryContainer = CyberTealContainer40,
    onPrimaryContainer = CyberOnTealContainer40,
    secondary = IndigoViolet40,
    onSecondary = IndigoOnViolet40,
    secondaryContainer = IndigoVioletContainer40,
    onSecondaryContainer = IndigoOnVioletContainer40,
    tertiary = Emerald40,
    onTertiary = EmeraldOn40,
    tertiaryContainer = EmeraldContainer40,
    onTertiaryContainer = EmeraldOnContainer40,
    background = FrostBg,
    onBackground = TextPrimaryLight,
    surface = FrostSurface,
    onSurface = TextPrimaryLight,
    surfaceVariant = FrostSurfaceHigh,
    onSurfaceVariant = TextSecondaryLight,
    surfaceContainerLowest = FrostSurface,
    surfaceContainerLow = FrostSurfaceLow,
    surfaceContainer = FrostSurface,
    surfaceContainerHigh = FrostSurfaceHigh,
    surfaceContainerHighest = FrostSurfaceHighest,
    outline = FrostOutline,
    outlineVariant = FrostOutlineVariant,
    error = NegativeLight
)

@Composable
fun ExpenceTrackerTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }

    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> CyberDarkColorScheme
        else -> CyberLightColorScheme
    }

    val finTechColors = FinTechColors(
        positive = if (darkTheme) PositiveDark else PositiveLight,
        negative = if (darkTheme) NegativeDark else NegativeLight,
        warning = if (darkTheme) WarningDark else WarningLight,
        info = if (darkTheme) InfoDark else InfoLight,
        glassSurface = if (darkTheme) {
            colorScheme.surfaceContainerLow.copy(alpha = 0.92f)
        } else {
            colorScheme.surface.copy(alpha = 0.95f)
        },
        glassBorder = colorScheme.primary.copy(alpha = if (darkTheme) 0.24f else 0.16f),
        isDark = darkTheme
    )

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
            WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !darkTheme
        }
    }

    CompositionLocalProvider(LocalFinTechColors provides finTechColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
