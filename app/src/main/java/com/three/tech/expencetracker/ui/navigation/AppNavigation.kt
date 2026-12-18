package com.three.tech.expencetracker.ui.navigation

import android.annotation.SuppressLint
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.SpaceDashboard
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.three.tech.expencetracker.R
import com.three.tech.expencetracker.domain.model.Transaction
import com.three.tech.expencetracker.domain.model.TransactionType
import com.three.tech.expencetracker.ui.screens.analytics.AnalyticsScreen
import com.three.tech.expencetracker.ui.screens.analytics.AnalyticsViewModel
import com.three.tech.expencetracker.ui.screens.dashboard.DashboardScreen
import com.three.tech.expencetracker.ui.screens.dashboard.DashboardViewModel
import com.three.tech.expencetracker.ui.screens.settings.SettingsSheet
import com.three.tech.expencetracker.ui.screens.settings.SettingsViewModel
import com.three.tech.expencetracker.ui.screens.splitwise.GroupDetailScreen
import com.three.tech.expencetracker.ui.screens.splitwise.GroupDetailViewModel
import com.three.tech.expencetracker.ui.screens.splitwise.SplitwiseScreen
import com.three.tech.expencetracker.ui.screens.splitwise.SplitwiseViewModel
import com.three.tech.expencetracker.ui.screens.transactions.AddEditTransactionSheet
import com.three.tech.expencetracker.ui.screens.transactions.TransactionsScreen
import com.three.tech.expencetracker.ui.screens.transactions.TransactionsViewModel
import com.three.tech.expencetracker.ui.screens.vault.VaultScreen
import com.three.tech.expencetracker.ui.screens.vault.VaultViewModel
import kotlinx.coroutines.launch

enum class TopTab(
    val route: String,
    @StringRes val labelRes: Int,
    val icon: ImageVector
) {
    DASHBOARD("dashboard", R.string.nav_home, Icons.Rounded.SpaceDashboard),
    ACTIVITY("activity", R.string.nav_activity, Icons.AutoMirrored.Rounded.ReceiptLong),
    ANALYTICS("analytics", R.string.nav_analytics, Icons.Rounded.Insights),
    SPLITWISE("splitwise", R.string.nav_splitwise, Icons.Rounded.Groups),
    VAULT("vault", R.string.nav_vault, Icons.Rounded.AccountBalanceWallet)
}

@SuppressLint("UnusedBoxWithConstraintsScope")
@Composable
fun ExpenseTrackerAppRoot(
    onReplayOnboarding: () -> Unit = {}
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDest = backStackEntry?.destination
    val isTopLevelRoute = TopTab.entries.any { tab ->
        currentDest?.hierarchy?.any { it.route == tab.route } == true
    }

    val dashboardViewModel: DashboardViewModel = hiltViewModel()
    val transactionsViewModel: TransactionsViewModel = hiltViewModel()
    val settingsViewModel: SettingsViewModel = hiltViewModel()

    val txState by transactionsViewModel.uiState.collectAsStateWithLifecycle()
    val settingsPrefs by settingsViewModel.preferences.collectAsStateWithLifecycle()

    var showTransactionSheet by remember { mutableStateOf(false) }
    var editingTransaction by remember { mutableStateOf<Transaction?>(null) }
    var initialTxType by remember { mutableStateOf(TransactionType.EXPENSE) }
    var showSettingsSheet by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val resources = LocalResources.current

    fun openNewTransaction(type: TransactionType = TransactionType.EXPENSE) {
        editingTransaction = null
        initialTxType = type
        showTransactionSheet = true
    }

    fun openEditTransaction(tx: Transaction) {
        editingTransaction = tx
        initialTxType = tx.type
        showTransactionSheet = true
    }

    fun navigateToTab(tab: TopTab) {
        navController.navigate(tab.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                if (isTopLevelRoute && !useNavRail) {
                    NavigationBar {
                        TopTab.entries.forEach { tab ->
                            val selected = currentDest?.hierarchy?.any { it.route == tab.route } == true
                            val label = stringResource(tab.labelRes)
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTab(tab) },
                                icon = { Icon(tab.icon, contentDescription = label) },
                                label = { Text(label, maxLines = 1) }
                            )
                        }
                    }
                }
            },
            floatingActionButton = {
                val showFab = currentDest?.route == TopTab.DASHBOARD.route ||
                    currentDest?.route == TopTab.ACTIVITY.route
                if (showFab) {
                    FloatingActionButton(
                        onClick = { openNewTransaction(TransactionType.EXPENSE) },
                        containerColor = MaterialTheme.colorScheme.primary
                    ) {
                        Icon(
                            Icons.Rounded.Add,
                            contentDescription = stringResource(R.string.cd_add_transaction)
                        )
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isTopLevelRoute && useNavRail) {
                    NavigationRail {
                        TopTab.entries.forEach { tab ->
                            val selected = currentDest?.hierarchy?.any { it.route == tab.route } == true
                            val label = stringResource(tab.labelRes)
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(tab) },
                                icon = { Icon(tab.icon, contentDescription = label) },
                                label = { Text(label) }
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = TopTab.DASHBOARD.route,
                    modifier = Modifier
                        .weight(1f)
                        .then(if (isTopLevelRoute) Modifier.statusBarsPadding() else Modifier)
                ) {
                    composable(TopTab.DASHBOARD.route) {
                        val state by dashboardViewModel.uiState.collectAsStateWithLifecycle()
                        DashboardScreen(
                            uiState = state,
                            onAddTransaction = { openNewTransaction(it) },
                            onEditTransaction = { openEditTransaction(it) },
                            onOpenSplitwise = { navigateToTab(TopTab.SPLITWISE) },
                            onOpenAllTransactions = { navigateToTab(TopTab.ACTIVITY) },
                            onOpenVault = { navigateToTab(TopTab.VAULT) },
                            onOpenSettings = { showSettingsSheet = true },
                            onSaveAccount = dashboardViewModel::saveAccount
                        )
                    }

                    composable(TopTab.ACTIVITY.route) {
                        TransactionsScreen(
                            uiState = txState,
                            onSearchQueryChange = transactionsViewModel::setSearchQuery,
                            onTypeFilterChange = transactionsViewModel::setTypeFilter,
                            onCategoryFilterChange = transactionsViewModel::setCategoryFilter,
                            onAccountFilterChange = transactionsViewModel::setAccountFilter,
                            onEditTransaction = { openEditTransaction(it) }
                        )
                    }

                    composable(TopTab.ANALYTICS.route) {
                        val analyticsViewModel: AnalyticsViewModel = hiltViewModel()
                        val state by analyticsViewModel.uiState.collectAsStateWithLifecycle()
                        AnalyticsScreen(
                            uiState = state,
                            onPeriodChange = analyticsViewModel::selectPeriod,
                            onGenerateCsv = analyticsViewModel::generateCsvReport
                        )
                    }

                    composable(TopTab.SPLITWISE.route) {
                        val splitViewModel: SplitwiseViewModel = hiltViewModel()
                        val state by splitViewModel.uiState.collectAsStateWithLifecycle()
                        SplitwiseScreen(
                            uiState = state,
                            onOpenGroup = { groupId ->
                                navController.navigate("group_detail/$groupId")
                            },
                            onCreateGroup = splitViewModel::createGroup
                        )
                    }

                    composable(TopTab.VAULT.route) {
                        val vaultViewModel: VaultViewModel = hiltViewModel()
                        val state by vaultViewModel.uiState.collectAsStateWithLifecycle()
                        VaultScreen(
                            uiState = state,
                            onSaveBudget = vaultViewModel::saveBudget,
                            onDeleteBudget = vaultViewModel::deleteBudget,
                            onSaveGoal = vaultViewModel::saveGoal,
                            onBoostGoal = vaultViewModel::boostGoal,
                            onDeleteGoal = vaultViewModel::deleteGoal,
                            onSaveSubscription = vaultViewModel::saveSubscription,
                            onToggleSubscription = vaultViewModel::toggleSubscriptionActive,
                            onPaySubscription = vaultViewModel::paySubscriptionNow,
                            onDeleteSubscription = vaultViewModel::deleteSubscription
                        )
                    }

                    composable(
                        route = "group_detail/{groupId}",
                        arguments = listOf(navArgument("groupId") { type = NavType.LongType })
                    ) {
                        val detailViewModel: GroupDetailViewModel = hiltViewModel()
                        val state by detailViewModel.uiState.collectAsStateWithLifecycle()
                        GroupDetailScreen(
                            uiState = state,
                            onBack = { navController.popBackStack() },
                            onPreviewSplit = detailViewModel::previewSplit,
                            onAddSplitExpense = detailViewModel::addSplitExpense,
                            onRecordSettlement = detailViewModel::recordSettlement,
                            onAddMember = detailViewModel::addMember,
                            onDeleteExpense = detailViewModel::deleteExpense,
                            onDeleteGroup = detailViewModel::deleteGroup
                        )
                    }
                }
            }
        }
    }

    if (showTransactionSheet) {
        AddEditTransactionSheet(
            existingTransaction = editingTransaction,
            initialType = initialTxType,
            accounts = txState.accounts,
            groups = txState.groups,
            currencySymbol = txState.preferences.currencySymbol,
            onDismiss = { showTransactionSheet = false },
            onSave = { existing, newTx, splitGroupId ->
                transactionsViewModel.saveTransaction(existing, newTx, splitGroupId)
                showTransactionSheet = false
            },
            onDelete = { deleted ->
                transactionsViewModel.deleteTransaction(deleted)
                showTransactionSheet = false
                scope.launch {
                    val res = snackbarHostState.showSnackbar(
                        message = resources.getString(R.string.deleted_transaction_msg, deleted.title),
                        actionLabel = resources.getString(R.string.action_undo),
                        duration = SnackbarDuration.Short
                    )
                    if (res == SnackbarResult.ActionPerformed) {
                        transactionsViewModel.restoreTransaction(deleted)
                    }
                }
            }
        )
    }

    if (showSettingsSheet) {
        SettingsSheet(
            preferences = settingsPrefs,
            onUpdateName = settingsViewModel::updateUserName,
            onUpdateCurrency = settingsViewModel::updateCurrency,
            onUpdateIncomeTarget = settingsViewModel::updateIncomeTarget,
            onUpdateThemeMode = settingsViewModel::updateThemeMode,
            onUpdateDynamicColor = settingsViewModel::updateDynamicColor,
            onClearAllData = settingsViewModel::clearAllData,
            onReplayOnboarding = {
                showSettingsSheet = false
                onReplayOnboarding()
            },
            onDismiss = { showSettingsSheet = false }
        )
    }
}
