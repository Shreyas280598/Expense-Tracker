package com.three.tech.expencetracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.three.tech.expencetracker.ui.navigation.ExpenseTrackerAppRoot
import com.three.tech.expencetracker.ui.screens.onboarding.OnboardingScreen
import com.three.tech.expencetracker.ui.screens.onboarding.OnboardingViewModel
import com.three.tech.expencetracker.ui.screens.splash.QuantumSplashScreen
import com.three.tech.expencetracker.ui.theme.ExpenceTrackerTheme
import dagger.hilt.android.AndroidEntryPoint

private enum class AppEntryPhase {
    SPLASH,
    ONBOARDING,
    MAIN
}

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val mainViewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        splashScreen.setKeepOnScreenCondition { !mainViewModel.uiState.value.isPreferencesLoaded }
        enableEdgeToEdge()

        setContent {
            val mainState by mainViewModel.uiState.collectAsStateWithLifecycle()
            var entryPhase by remember { mutableStateOf(AppEntryPhase.SPLASH) }

            ExpenceTrackerTheme(
                themeMode = mainState.preferences.themeMode,
                dynamicColor = mainState.preferences.dynamicColorEnabled
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AnimatedContent(
                        targetState = entryPhase,
                        transitionSpec = {
                            fadeIn(animationSpec = tween(420)) togetherWith
                                fadeOut(animationSpec = tween(320))
                        },
                        label = "appEntryTransition"
                    ) { phase ->
                        when (phase) {
                            AppEntryPhase.SPLASH -> {
                                QuantumSplashScreen(
                                    isAppReady = mainState.isPreferencesLoaded,
                                    onSplashComplete = {
                                        entryPhase = if (mainState.preferences.hasCompletedOnboarding) {
                                            AppEntryPhase.MAIN
                                        } else {
                                            AppEntryPhase.ONBOARDING
                                        }
                                    }
                                )
                            }

                            AppEntryPhase.ONBOARDING -> {
                                val onboardingViewModel: OnboardingViewModel = hiltViewModel()
                                val prefs by onboardingViewModel.preferences.collectAsStateWithLifecycle()
                                OnboardingScreen(
                                    preferences = prefs,
                                    onPreviewThemeMode = onboardingViewModel::previewThemeMode,
                                    onPreviewDynamicColor = onboardingViewModel::previewDynamicColor,
                                    onComplete = { name, symbol, code, mode, dynamic ->
                                        onboardingViewModel.completeOnboarding(
                                            userName = name,
                                            currencySymbol = symbol,
                                            currencyCode = code,
                                            themeMode = mode,
                                            dynamicColorEnabled = dynamic,
                                            onFinished = { entryPhase = AppEntryPhase.MAIN }
                                        )
                                    },
                                    onSkip = {
                                        onboardingViewModel.skipOnboarding {
                                            entryPhase = AppEntryPhase.MAIN
                                        }
                                    }
                                )
                            }

                            AppEntryPhase.MAIN -> {
                                ExpenseTrackerAppRoot(
                                    onReplayOnboarding = {
                                        entryPhase = AppEntryPhase.ONBOARDING
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
