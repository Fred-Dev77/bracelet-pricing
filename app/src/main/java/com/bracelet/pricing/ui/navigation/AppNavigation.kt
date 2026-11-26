package com.bracelet.pricing.ui.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import com.bracelet.pricing.di.AppContainer
import com.bracelet.pricing.ui.calculator.CalculatorScreen
import com.bracelet.pricing.ui.calculator.CalculatorViewModel
import com.bracelet.pricing.ui.calculator.CalculatorViewModelFactory
import com.bracelet.pricing.ui.history.HistoryScreen
import com.bracelet.pricing.ui.history.HistoryViewModel
import com.bracelet.pricing.ui.history.HistoryViewModelFactory
import com.bracelet.pricing.ui.inventory.InventoryScreen
import com.bracelet.pricing.ui.inventory.InventoryViewModel
import com.bracelet.pricing.ui.inventory.InventoryViewModelFactory
import com.bracelet.pricing.ui.motion.BlurredIconSwap
import com.bracelet.pricing.ui.motion.LocalMotionEnvironment
import com.bracelet.pricing.ui.motion.MotionAction
import com.bracelet.pricing.ui.motion.MotionTokens
import com.bracelet.pricing.ui.settings.SettingsScreen
import com.bracelet.pricing.ui.settings.SettingsViewModel
import com.bracelet.pricing.ui.settings.SettingsViewModelFactory
import com.bracelet.pricing.ui.theme.CardRenderStyle
import com.bracelet.pricing.ui.theme.LocalThemeVisualSpec

/**
 * Top-level application navigation composable hosting the persistent 4-tab bottom navigation bar
 * with blurred icon swaps, sub-300ms emphasized transitions, and dynamic scroll parallax feedback.
 */
@Composable
fun AppNavigation(
    navController: NavHostController,
    container: AppContainer,
    onScrollParallaxChange: (Float) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val calculatorViewModel: CalculatorViewModel = viewModel(
        factory = CalculatorViewModelFactory(
            container.calculatePricingUseCase,
            container.calculateSizingUseCase,
            container.saveAndDeductStockUseCase,
            container.getHistoryUseCase,
            container.stockUseCases
        )
    )

    val inventoryViewModel: InventoryViewModel = viewModel(
        factory = InventoryViewModelFactory(container.stockUseCases)
    )

    val historyViewModel: HistoryViewModel = viewModel(
        factory = HistoryViewModelFactory(container.getHistoryUseCase)
    )

    val settingsViewModel: SettingsViewModel = viewModel(
        factory = SettingsViewModelFactory(
            container.appPreferencesRepository,
            container.appLockController
        )
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: Screen.Calculator.route
    val spec = LocalThemeVisualSpec.current
    val motion = LocalMotionEnvironment.current
    val haptic = LocalHapticFeedback.current
    val navDividerWidth = if (spec.cardStyle == CardRenderStyle.NEO_BRUTALISM || spec.cardStyle == CardRenderStyle.PIXEL_ART) {
        2.dp
    } else {
        1.dp
    }

    Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            Column {
                HorizontalDivider(thickness = navDividerWidth, color = spec.chromeBarBorderColor)
                NavigationBar(
                    containerColor = spec.chromeBarColor,
                    tonalElevation = 0.dp
                ) {
                    Screen.bottomNavItems.forEach { screen ->
                        val selected = currentRoute == screen.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                if (currentRoute != screen.route) {
                                    motion.record(MotionAction.TAB_SWITCH)
                                    if (motion.hapticsEnabled) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    }
                                    onScrollParallaxChange(0f)
                                    navController.navigate(screen.route) {
                                        popUpTo(Screen.Calculator.route) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = {
                                BlurredIconSwap(
                                    targetState = selected,
                                    action = MotionAction.TAB_SWITCH
                                ) { isSelected ->
                                    Icon(
                                        imageVector = if (isSelected) screen.selectedIcon else screen.unselectedIcon,
                                        contentDescription = screen.title,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            },
                            label = {
                                Text(
                                    text = screen.title,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                            )
                        )
                    }
                }
            }
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Calculator.route,
            enterTransition = {
                val intensity = motion.intensityFor(MotionAction.TAB_SWITCH)
                if (motion.isReduced) {
                    fadeIn(MotionTokens.microTween(intensity))
                } else {
                    fadeIn(MotionTokens.shortTween(intensity)) +
                        slideInVertically(MotionTokens.shortTween(intensity)) { (it * 0.025f * intensity).toInt() }
                }
            },
            exitTransition = {
                val intensity = motion.intensityFor(MotionAction.TAB_SWITCH)
                fadeOut(MotionTokens.microTween(intensity))
            },
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
        ) {
            composable(Screen.Calculator.route) {
                CalculatorScreen(
                    viewModel = calculatorViewModel,
                    onScrollOffsetChange = onScrollParallaxChange
                )
            }

            composable(Screen.Inventory.route) {
                InventoryScreen(
                    viewModel = inventoryViewModel,
                    onScrollOffsetChange = onScrollParallaxChange
                )
            }

            composable(Screen.History.route) {
                HistoryScreen(
                    viewModel = historyViewModel,
                    onSelectCalculation = { id ->
                        calculatorViewModel.loadCalculation(id)
                        navController.navigate(Screen.Calculator.route) {
                            popUpTo(Screen.Calculator.route) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onScrollOffsetChange = onScrollParallaxChange
                )
            }

            composable(Screen.Settings.route) {
                SettingsScreen(
                    viewModel = settingsViewModel,
                    onScrollOffsetChange = onScrollParallaxChange
                )
            }
        }
    }
}
