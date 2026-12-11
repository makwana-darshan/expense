package com.darshanmakwana.expensemanager.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.darshanmakwana.expensemanager.core.designsystem.em.EmFab
import com.darshanmakwana.expensemanager.core.designsystem.em.EmNavigationBar
import com.darshanmakwana.expensemanager.core.designsystem.em.EmNavigationBarItem
import com.darshanmakwana.expensemanager.core.designsystem.em.EmScaffold
import com.darshanmakwana.expensemanager.core.designsystem.utils.BackHandler
import com.darshanmakwana.expensemanager.core.navigation.ExpenseManagerScreens
import com.darshanmakwana.expensemanager.core.repository.ActivityComponentProvider
import com.darshanmakwana.expensemanager.feature.account.create.AccountCreateScreen
import com.darshanmakwana.expensemanager.feature.account.list.AccountListScreen
import com.darshanmakwana.expensemanager.feature.account.reorder.AccountReOrderScreen
import com.darshanmakwana.expensemanager.feature.analysis.AnalysisScreen
import com.darshanmakwana.expensemanager.feature.budget.create.BudgetCreateScreen
import com.darshanmakwana.expensemanager.feature.budget.details.BudgetDetailScreen
import com.darshanmakwana.expensemanager.feature.budget.list.BudgetListScreen
import com.darshanmakwana.expensemanager.feature.currency.CurrencyCustomiseScreen
import com.darshanmakwana.expensemanager.feature.dashboard.DashboardScreen
import com.darshanmakwana.expensemanager.feature.dashboard.customise.DashboardReOrderScreen
import com.darshanmakwana.expensemanager.feature.dashboard.notifications.NotificationCentreScreen
import com.darshanmakwana.expensemanager.feature.debt.entry.DebtEntryScreen
import com.darshanmakwana.expensemanager.feature.debt.list.DebtListScreen
import com.darshanmakwana.expensemanager.feature.debt.person.DebtPersonScreen
import com.darshanmakwana.expensemanager.feature.export.ExportScreen
import com.darshanmakwana.expensemanager.feature.reminder.ReminderScreen
import com.darshanmakwana.expensemanager.feature.settings.SettingsScreen
import com.darshanmakwana.expensemanager.feature.settings.advanced.AdvancedSettingsScreen
import com.darshanmakwana.expensemanager.feature.settings.autobackup.AutoBackupScreen
import com.darshanmakwana.expensemanager.feature.settings.cloudsync.CloudSyncScreen
import com.darshanmakwana.expensemanager.feature.settings.restore.RestoreScreen
import com.darshanmakwana.expensemanager.feature.transaction.R as TransactionR
import com.darshanmakwana.expensemanager.feature.transaction.create.TransactionCreateScreen
import com.darshanmakwana.expensemanager.feature.transaction.list.TransactionListScreen
import com.darshanmakwana.expensemanager.feature.transaction.recurring.RecurringTransactionsScreen
import com.darshanmakwana.expensemanager.feature.transaction.recurring.edit.RecurringTransactionEditScreen
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun HomePageNavHostContainer(
    backupRepository: ActivityComponentProvider,
    navHostController: NavHostController,
    landingScreen: ExpenseManagerScreens,
) {
    NavHost(
        navController = navHostController,
        startDestination = landingScreen,
    ) {
        this.expenseManagerNavigation(backupRepository)
    }
}

fun NavGraphBuilder.expenseManagerNavigation(
    componentProvider: ActivityComponentProvider,
) {
    composable<ExpenseManagerScreens.Home> {
        HomeScreen()
    }
    composable<ExpenseManagerScreens.AutoBackupScreen> {
        AutoBackupScreen()
    }
    composable<ExpenseManagerScreens.CloudSync> {
        CloudSyncScreen()
    }
    composable<ExpenseManagerScreens.RestoreScreen> {
        RestoreScreen()
    }
    composable<ExpenseManagerScreens.RecurringTransactions> {
        RecurringTransactionsScreen()
    }
    composable<ExpenseManagerScreens.RecurringTransactionEdit> {
        RecurringTransactionEditScreen()
    }
    composable<ExpenseManagerScreens.DebtList> {
        DebtListScreen()
    }
    composable<ExpenseManagerScreens.DebtPerson> {
        DebtPersonScreen()
    }
    composable<ExpenseManagerScreens.DebtEntry> {
        DebtEntryScreen()
    }
    composable<ExpenseManagerScreens.TransactionList> {
        TransactionListScreen(showBackNavigationIcon = true)
    }
    composable<ExpenseManagerScreens.TransactionCreate> {
        TransactionCreateScreen(shareRepository = componentProvider.getShareRepository())
    }
    composable<ExpenseManagerScreens.AccountList> {
        AccountListScreen()
    }
    composable<ExpenseManagerScreens.AccountCreate> {
        AccountCreateScreen()
    }
    composable<ExpenseManagerScreens.BudgetList> {
        BudgetListScreen()
    }
    composable<ExpenseManagerScreens.BudgetCreate> {
        BudgetCreateScreen()
    }
    composable<ExpenseManagerScreens.BudgetDetails> {
        BudgetDetailScreen()
    }
    composable<ExpenseManagerScreens.AnalysisScreen> {
        AnalysisScreen()
    }
    composable<ExpenseManagerScreens.Settings> {
        SettingsScreen(
            shareRepository = componentProvider.getShareRepository(),
        )
    }
    composable<ExpenseManagerScreens.ExportScreen> {
        ExportScreen()
    }
    composable<ExpenseManagerScreens.ReminderScreen> {
        ReminderScreen(
            shareRepository = componentProvider.getShareRepository(),
        )
    }
    composable<ExpenseManagerScreens.CurrencyCustomiseScreen> {
        CurrencyCustomiseScreen()
    }
    composable<ExpenseManagerScreens.AdvancedSettingsScreen> {
        AdvancedSettingsScreen()
    }
    composable<ExpenseManagerScreens.AccountReOrderScreen> {
        AccountReOrderScreen()
    }
    composable<ExpenseManagerScreens.DashboardReOrder> {
        DashboardReOrderScreen()
    }
    composable<ExpenseManagerScreens.NotificationCentre> {
        NotificationCentreScreen()
    }
}

@Composable
fun HomeScreen(
    viewModel: HomeViewModel = koinViewModel(),
) {
    val context = LocalActivity.current

    val homeScreenBottomBarItems by viewModel.homeScreenBottomBarItems.collectAsStateWithLifecycle()
    val landingTab by viewModel.landingTab.collectAsStateWithLifecycle()

    val appContext = LocalContext.current

    fun hasNotificationPermission(): Boolean = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
        ContextCompat.checkSelfPermission(
            appContext,
            Manifest.permission.POST_NOTIFICATIONS,
        ) == PackageManager.PERMISSION_GRANTED

    var canNotify by remember { mutableStateOf(hasNotificationPermission()) }
    val shouldOfferReminderPrimer by viewModel.shouldOfferReminderPrimer.collectAsStateWithLifecycle()

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted ->
            canNotify = granted
            viewModel.onNotificationPermissionResult(granted)
            if (granted) {
                // The user just said yes in the system dialog, so switching the reminder on is
                // what they asked for.
                viewModel.turnOnNotification()
            }
        },
    )

    LaunchedEffect(Unit) {
        // Never force the reminder on and never show the system dialog cold. If we can already
        // notify, only reschedule (which respects a reminder the user switched off). Otherwise
        // the explainer below asks once, right after the first saved transaction.
        if (canNotify) {
            viewModel.restartReminderIfEnabled()
        }
    }

    val firstSavePending by viewModel.firstSavePending.collectAsStateWithLifecycle()

    // After the first expense there's nothing to ask when notifications are already allowed.
    LaunchedEffect(firstSavePending, canNotify) {
        if (firstSavePending && canNotify) viewModel.onFirstSaveNothingToAsk()
    }

    if (shouldOfferReminderPrimer && !canNotify) {
        LaunchedEffect(Unit) { viewModel.onReminderPrimerShown() }
        ReminderPrimerSheet(
            onTurnOn = {
                viewModel.onReminderPrimerAccepted()
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            },
            onNotNow = viewModel::onReminderPrimerDismissed,
        )
    }

    BackHandler {
        // Back goes to the tab the app opens on (Home unless changed in Settings), then exits.
        val startTab = landingTab ?: HomeScreenBottomBarItems.Home
        if (homeScreenBottomBarItems != startTab) {
            viewModel.setUISystem(startTab)
        } else {
            context?.finish()
        }
    }

    // Until the "Open the app on" setting has loaded (a few ms; DataStore is already warm from
    // the splash screen), draw nothing rather than flash Home before switching tabs.
    if (landingTab == null) return

    EmScaffold(
        bottomBar = {
            EmNavigationBar {
                HomeScreenBottomBarItems.entries.forEach { uiSystem ->
                    HomeTabItem(uiSystem, homeScreenBottomBarItems == uiSystem) {
                        viewModel.setUISystem(uiSystem)
                    }
                }
            }
        },
        floatingActionButton = {
            // One "add transaction" button above the bar, bottom-right where people expect it.
            // Analysis has nothing to add and its charts run to the bottom, so it's left out.
            if (homeScreenBottomBarItems != HomeScreenBottomBarItems.Analysis) {
                EmFab(
                    icon = Icons.Rounded.Add,
                    contentDescription = stringResource(TransactionR.string.add_transaction),
                    onClick = viewModel::openAddTransaction,
                )
            }
        },
    ) { paddingValues ->
        val visitedTabs = remember { java.util.EnumSet.noneOf(HomeScreenBottomBarItems::class.java) }
        visitedTabs.add(homeScreenBottomBarItems)

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = paddingValues.calculateBottomPadding()),
        ) {
            HomeScreenBottomBarItems.entries.forEach { tab ->
                val active = homeScreenBottomBarItems == tab
                if (active || visitedTabs.contains(tab)) {
                    key(tab) {
                        ActiveTabContainer(active = active) {
                            when (tab) {
                                HomeScreenBottomBarItems.Home -> {
                                    DashboardScreen()
                                }

                                HomeScreenBottomBarItems.Analysis -> {
                                    AnalysisScreen()
                                }

                                HomeScreenBottomBarItems.Transaction -> {
                                    TransactionListScreen(
                                        showAddButton = false,
                                        isActive = active,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ActiveTabContainer(
    active: Boolean,
    content: @Composable () -> Unit,
) {
    Layout(content = content) { measurables, constraints ->
        if (!active) {
            layout(0, 0) {}
        } else {
            val placeables = measurables.map { it.measure(constraints) }
            val width = placeables.maxOfOrNull { it.width } ?: constraints.minWidth
            val height = placeables.maxOfOrNull { it.height } ?: constraints.minHeight
            layout(width, height) {
                placeables.forEach { it.placeRelative(0, 0) }
            }
        }
    }
}

@Composable
private fun RowScope.HomeTabItem(
    item: HomeScreenBottomBarItems,
    selected: Boolean,
    onClick: () -> Unit,
) {
    EmNavigationBarItem(
        selected = selected,
        onClick = onClick,
        painter = painterResource(item.iconResourceID),
        label = stringResource(item.labelResourceID),
    )
}
