package com.darshanmakwana.expensemanager.feature.dashboard

import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.CloudQueue
import androidx.compose.material.icons.outlined.CloudSync
import androidx.compose.material.icons.outlined.DashboardCustomize
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.darshanmakwana.expensemanager.core.common.utils.AppShareLink
import com.darshanmakwana.expensemanager.core.common.utils.DateRangeText
import com.darshanmakwana.expensemanager.core.common.utils.shareAppMessage
import com.darshanmakwana.expensemanager.core.designsystem.components.AmountInfoWidget
import com.darshanmakwana.expensemanager.core.designsystem.components.AmountInfoWidgetCompact
import com.darshanmakwana.expensemanager.core.designsystem.em.EmBadge
import com.darshanmakwana.expensemanager.core.designsystem.em.EmBottomSheet
import com.darshanmakwana.expensemanager.core.designsystem.em.EmButton
import com.darshanmakwana.expensemanager.core.designsystem.em.EmButtonSize
import com.darshanmakwana.expensemanager.core.designsystem.em.EmButtonVariant
import com.darshanmakwana.expensemanager.core.designsystem.em.EmCard
import com.darshanmakwana.expensemanager.core.designsystem.em.EmCardPosition
import com.darshanmakwana.expensemanager.core.designsystem.em.EmCardVariant
import com.darshanmakwana.expensemanager.core.designsystem.em.EmEmptyAction
import com.darshanmakwana.expensemanager.core.designsystem.em.EmEmptyState
import com.darshanmakwana.expensemanager.core.designsystem.em.EmIcon
import com.darshanmakwana.expensemanager.core.designsystem.em.EmIconButton
import com.darshanmakwana.expensemanager.core.designsystem.em.EmPreviews
import com.darshanmakwana.expensemanager.core.designsystem.em.EmProgress
import com.darshanmakwana.expensemanager.core.designsystem.em.EmScaffold
import com.darshanmakwana.expensemanager.core.designsystem.em.EmSectionHeader
import com.darshanmakwana.expensemanager.core.designsystem.em.EmText
import com.darshanmakwana.expensemanager.core.designsystem.em.EmTextField
import com.darshanmakwana.expensemanager.core.designsystem.em.EmTextRole
import com.darshanmakwana.expensemanager.core.designsystem.em.EmTopBar
import com.darshanmakwana.expensemanager.core.designsystem.em.emColorOf
import com.darshanmakwana.expensemanager.core.designsystem.resources.Res
import com.darshanmakwana.expensemanager.core.designsystem.resources.cancel
import com.darshanmakwana.expensemanager.core.designsystem.resources.ic_no_accounts
import com.darshanmakwana.expensemanager.core.designsystem.resources.ic_no_transaction
import com.darshanmakwana.expensemanager.core.designsystem.theme.EmTheme
import com.darshanmakwana.expensemanager.core.designsystem.theme.ExpenseManagerPreviewTheme
import com.darshanmakwana.expensemanager.core.designsystem.ui.components.TransactionItem
import com.darshanmakwana.expensemanager.core.designsystem.ui.utils.displayTitle
import com.darshanmakwana.expensemanager.core.model.AccountType
import com.darshanmakwana.expensemanager.core.model.AutoBackupError
import com.darshanmakwana.expensemanager.core.model.CloudSyncStatus
import com.darshanmakwana.expensemanager.core.model.DashboardSection
import com.darshanmakwana.expensemanager.core.model.DateRangeModel
import com.darshanmakwana.expensemanager.core.model.DateRangeType
import com.darshanmakwana.expensemanager.core.model.DebtEntryKind
import com.darshanmakwana.expensemanager.core.model.ExpenseFlowState
import com.darshanmakwana.expensemanager.feature.account.R as AccountR
import com.darshanmakwana.expensemanager.feature.account.list.DashBoardAccountItem
import com.darshanmakwana.expensemanager.feature.account.list.getRandomAccountUiModel
import com.darshanmakwana.expensemanager.feature.debt.R as DebtR
import com.darshanmakwana.expensemanager.feature.debt.list.DebtTotalsCard
import com.darshanmakwana.expensemanager.feature.transaction.list.getTransactionItem
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource as composeStringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    DashboardScaffoldContent(
        state = state,
        onAction = viewModel::processAction,
    )
}

@Composable
private fun DashboardScaffoldContent(
    state: DashboardState,
    onAction: (DashboardAction) -> Unit,
) {
    if (state.showNameSheet) {
        UserNameEditorSheet(
            name = state.nameInput,
            onNameChange = { onAction(DashboardAction.UpdateNameInput(it)) },
            onSave = { onAction(DashboardAction.SaveUserName) },
            onDismiss = { onAction(DashboardAction.DismissNameEditor) },
        )
    }

    val cloudSync = state.cloudSyncState
    EmScaffold(
        topBar = {
            EmTopBar(
                title = state.userName ?: stringResource(id = R.string.home),
                onTitleClick = { onAction(DashboardAction.OpenNameEditor) },
                actions = {
                    if (cloudSync != null && cloudSync.isSignedIn) {
                        when (cloudSync.status) {
                            CloudSyncStatus.SYNCING -> {
                                EmIconButton(
                                    icon = Icons.Outlined.CloudSync,
                                    contentDescription = stringResource(id = R.string.home_cloud_sync_syncing),
                                    onClick = { onAction.invoke(DashboardAction.OpenCloudSync) },
                                    tint = EmTheme.colors.scheme.primary,
                                )
                            }

                            CloudSyncStatus.ERROR -> {
                                EmIconButton(
                                    icon = Icons.Outlined.CloudOff,
                                    contentDescription = stringResource(id = R.string.home_cloud_sync_error),
                                    onClick = { onAction.invoke(DashboardAction.OpenCloudSync) },
                                    tint = EmTheme.colors.scheme.error,
                                )
                            }

                            CloudSyncStatus.REALTIME_ACTIVE -> {
                                EmIconButton(
                                    icon = Icons.Outlined.CloudDone,
                                    contentDescription = stringResource(id = R.string.home_cloud_sync_active),
                                    onClick = { onAction.invoke(DashboardAction.OpenCloudSync) },
                                )
                            }

                            else -> {
                                EmIconButton(
                                    icon = Icons.Outlined.CloudQueue,
                                    contentDescription = stringResource(id = R.string.home_cloud_sync_active),
                                    onClick = { onAction.invoke(DashboardAction.OpenCloudSync) },
                                )
                            }
                        }
                    }
                    // Notification centre (release notes, insights), with a dot while anything is unread.
                    EmIconButton(
                        icon = Icons.Outlined.Notifications,
                        contentDescription = stringResource(id = R.string.notification_centre_title),
                        onClick = { onAction.invoke(DashboardAction.OpenNotifications) },
                        badge = if (state.hasUnreadNotifications) EmBadge.Dot else null,
                    )
                    EmIconButton(
                        icon = Icons.Outlined.Settings,
                        contentDescription = stringResource(id = R.string.settings),
                        onClick = { onAction.invoke(DashboardAction.OpenSettings) },
                    )
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = innerPadding.calculateTopPadding()),
        ) {
            if (cloudSync?.status == CloudSyncStatus.SYNCING) {
                EmProgress(progress = null)
            }
            DashboardScreenContent(
                modifier = Modifier.fillMaxSize(),
                state = state,
                onAction = onAction,
            )
        }
    }
}

@Composable
private fun DashboardScreenContent(
    modifier: Modifier = Modifier,
    state: DashboardState,
    onAction: (DashboardAction) -> Unit,
) {
    val now = remember(state.transactionCount, state.shareBannerHiddenUntil) {
        System.currentTimeMillis()
    }
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(bottom = 78.dp),
    ) {
        state.backupWarning?.let { warning ->
            item(key = "backup_warning", contentType = "backup_warning") {
                AutoBackupWarningCard(
                    error = warning,
                    onFix = { onAction(DashboardAction.FixAutoBackup) },
                    onLater = { onAction(DashboardAction.SnoozeAutoBackupWarning) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = EmTheme.spacing.lg, vertical = EmTheme.spacing.sm),
                )
            }
        }
        item(key = "reminder_banner", contentType = "reminder_banner") {
            // Draws nothing unless reminders are blocked or off (and the user hasn't snoozed it).
            ReminderBannerItem(
                state = state,
                onAction = onAction,
                modifier = Modifier.padding(horizontal = EmTheme.spacing.lg, vertical = EmTheme.spacing.sm),
            )
        }
        // The user's order from Customise dashboard (DashboardSection.DEFAULT_ORDER until changed).
        state.sectionOrder.forEach { section ->
            when (section) {
                DashboardSection.SUMMARY -> summarySection(state)
                DashboardSection.ACCOUNTS -> accountsSection(state, onAction)
                DashboardSection.CATEGORIES -> Unit
                DashboardSection.BUDGETS -> Unit
                DashboardSection.TRANSACTIONS -> transactionsSection(state, onAction)
                DashboardSection.UPCOMING -> Unit
                DashboardSection.DEBTS -> debtsSection(state, onAction)
            }
        }

        if (state.showShareBanner(now)) {
            item(key = "share_banner", contentType = "share_banner") {
                val context = LocalContext.current
                LaunchedEffect(Unit) { onAction(DashboardAction.ShareBannerShown) }
                HomeShareBanner(
                    onShare = {
                        val link = AppShareLink.playStore(AppShareLink.MEDIUM_HOME_BANNER)
                        val shared = context.shareAppMessage(
                            message = context.getString(R.string.home_share_text, link),
                            chooserTitle = context.getString(R.string.home_share_button),
                        )
                        if (shared) onAction(DashboardAction.ShareAppFromBanner)
                    },
                    onDismiss = { onAction(DashboardAction.DismissShareBanner) },
                    modifier = Modifier.padding(
                        start = EmTheme.spacing.lg,
                        end = EmTheme.spacing.lg,
                        top = SectionSpacing,
                    ),
                )
            }
        }

        item(key = "customise_dashboard", contentType = "customise_dashboard") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = EmTheme.spacing.lg),
                contentAlignment = Alignment.Center,
            ) {
                EmButton(
                    text = stringResource(id = R.string.customise_dashboard),
                    onClick = { onAction(DashboardAction.OpenCustomiseDashboard) },
                    variant = EmButtonVariant.Tertiary,
                    leadingIcon = Icons.Outlined.DashboardCustomize,
                )
            }
        }
    }
}

/**
 * Gap above every reorderable Home section. Each section owns exactly this space above itself
 * and nothing below, so the spacing is the same whatever order the user picks.
 */
private val SectionSpacing = 12.dp

/**
 * A section's title row: [SectionSpacing] above and 4dp before the section's content. The header
 * itself has one fixed height with or without "View all", so every section lines up.
 */
@Composable
private fun Modifier.sectionTitle(): Modifier = this
    .fillMaxWidth()
    .padding(top = SectionSpacing, bottom = EmTheme.spacing.xs)
    .padding(start = EmTheme.spacing.lg, end = EmTheme.spacing.xs)

/** Income, expense and balance for the selected period. */
private fun LazyListScope.summarySection(state: DashboardState) {
    item(key = "summary", contentType = "summary") {
        val context = LocalContext.current
        IncomeExpenseBalanceView(
            transactionPeriod = state.transactionPeriod?.let { DateRangeText.nameWithDates(context, it) }.orEmpty(),
            expenseFlowState = state.expenseFlowState,
            isCompact = state.isCompactSummary,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = EmTheme.spacing.lg, end = EmTheme.spacing.lg, top = SectionSpacing),
        )
    }
}

/** Accounts with their balances, in a horizontal row. */
private fun LazyListScope.accountsSection(
    state: DashboardState,
    onAction: (DashboardAction) -> Unit,
) {
    item(key = "account_item", contentType = "accounts") {
        Column {
            EmSectionHeader(
                modifier = Modifier.sectionTitle(),
                title = stringResource(id = AccountR.string.accounts),
                onViewAllClick = {
                    onAction.invoke(DashboardAction.OpenAccountList)
                },
            )
            if (state.accounts.isNotEmpty()) {
                val hasCreditCard = state.accounts.any { it.type == AccountType.CREDIT }
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentHeight(),
                    contentPadding = PaddingValues(horizontal = EmTheme.spacing.lg),
                    horizontalArrangement = Arrangement.spacedBy(EmTheme.spacing.lg),
                ) {
                    items(
                        items = state.accounts,
                        key = { it.id },
                        contentType = { "account" },
                    ) {
                        DashBoardAccountItem(
                            modifier = Modifier
                                .wrapContentWidth(),
                            name = it.name,
                            icon = it.storedIcon.name,
                            customImagePath = it.storedIcon.customImagePath,
                            amount = it.amount.amountString ?: "",
                            availableCreditLimit = it.availableCreditLimit?.amountString
                                ?: "",
                            amountTextColor = emColorOf(it.amountTone),
                            onItemClick = {
                                onAction.invoke(DashboardAction.OpenAccountEdit(it))
                            },
                            onPayBillClick = if (it.type == AccountType.CREDIT) {
                                { onAction.invoke(DashboardAction.PayCardBill(it)) }
                            } else {
                                null
                            },
                            onAddMoneyClick = if (it.type != AccountType.CREDIT) {
                                { onAction.invoke(DashboardAction.AddMoneyToAccount(it)) }
                            } else {
                                null
                            },
                            reservePayBillSpace = hasCreditCard,
                        )
                    }
                }
            } else {
                EmEmptyState(
                    illustration = painterResource(Res.drawable.ic_no_accounts),
                    title = stringResource(id = AccountR.string.no_account_available_short),
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    compact = true,
                )
            }
        }
    }
}

/**
 * What people owe the user and what the user owes. With no open debts it shows an empty card
 * that records a first loan in one tap (Lent / Borrowed).
 */
private fun LazyListScope.debtsSection(
    state: DashboardState,
    onAction: (DashboardAction) -> Unit,
) {
    if (!state.debtsLoaded) return
    val debts = state.debtTotals
    item(key = "debts_item", contentType = "debts") {
        Column {
            EmSectionHeader(
                modifier = Modifier.sectionTitle(),
                title = stringResource(id = R.string.home_debts_title),
                onViewAllClick = { onAction.invoke(DashboardAction.OpenDebts) },
            )
            if (debts != null) {
                DebtTotalsCard(
                    toGet = debts.toGet,
                    toGive = debts.toGive,
                    onClick = { onAction.invoke(DashboardAction.OpenDebts) },
                    modifier = Modifier.padding(horizontal = EmTheme.spacing.lg),
                )
            } else {
                EmCard(modifier = Modifier.padding(horizontal = EmTheme.spacing.lg)) {
                    EmEmptyState(
                        icon = Icons.Outlined.People,
                        title = stringResource(id = DebtR.string.debt_empty_title),
                        body = stringResource(id = DebtR.string.debt_empty_message),
                        action = EmEmptyAction(stringResource(id = DebtR.string.debt_add_lent)) {
                            onAction.invoke(DashboardAction.AddDebt(DebtEntryKind.LENT))
                        },
                        secondaryAction = EmEmptyAction(stringResource(id = DebtR.string.debt_add_borrowed)) {
                            onAction.invoke(DashboardAction.AddDebt(DebtEntryKind.BORROWED))
                        },
                        compact = true,
                    )
                }
            }
        }
    }
}

/** The latest transactions in the selected period. */
private fun LazyListScope.transactionsSection(
    state: DashboardState,
    onAction: (DashboardAction) -> Unit,
) {
    item(key = "transactions_header", contentType = "section_header") {
        EmSectionHeader(
            modifier = Modifier.sectionTitle(),
            title = stringResource(id = R.string.transaction),
            onViewAllClick = {
                onAction.invoke(DashboardAction.OpenTransactionList)
            },
        )
    }
    if (state.transactions.isNotEmpty()) {
        itemsIndexed(
            items = state.transactions,
            key = { _, item -> item.id },
            contentType = { _, _ -> "transaction" },
        ) { index, transaction ->
            val onClick = remember(transaction, onAction) {
                { onAction.invoke(DashboardAction.OpenTransactionEdit(transaction)) }
            }
            EmCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = EmTheme.spacing.lg, vertical = EmTheme.spacing.xxs),
                position = EmCardPosition.of(index, state.transactions),
            ) {
                TransactionItem(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onClick),
                    categoryName = transaction.displayTitle(),
                    categoryColor = transaction.fromAccountIcon.backgroundColor,
                    categoryIcon = transaction.fromAccountIcon.name,
                    amount = transaction.amount,
                    date = transaction.date,
                    notes = null,
                    transactionType = transaction.transactionType,
                    isRecurring = transaction.isRecurring,
                    fromAccountName = transaction.fromAccountName,
                    fromAccountIcon = transaction.fromAccountIcon.name,
                    fromAccountColor = transaction.fromAccountIcon.backgroundColor,
                    toAccountName = transaction.toAccountName,
                    toAccountIcon = transaction.toAccountIcon?.name,
                    toAccountColor = transaction.toAccountIcon?.backgroundColor,
                )
            }
        }
    } else {
        item(key = "transactions_empty", contentType = "empty") {
            EmEmptyState(
                illustration = painterResource(Res.drawable.ic_no_transaction),
                title = stringResource(id = R.string.no_transactions_available),
                modifier = Modifier
                    .fillMaxSize()
                    .height(320.dp)
                    .padding(horizontal = EmTheme.spacing.lg),
            )
        }
    }
}

@Composable
fun IncomeExpenseBalanceView(
    expenseFlowState: ExpenseFlowState,
    transactionPeriod: String,
    modifier: Modifier = Modifier,
    isCompact: Boolean = false,
) {
    if (isCompact) {
        AmountInfoWidgetCompact(
            modifier = modifier,
            expenseAmount = expenseFlowState.expense,
            incomeAmount = expenseFlowState.income,
            balanceAmount = expenseFlowState.balance,
            transactionPeriod = transactionPeriod,
        )
    } else {
        AmountInfoWidget(
            modifier = modifier,
            expenseAmount = expenseFlowState.expense,
            incomeAmount = expenseFlowState.income,
            balanceAmount = expenseFlowState.balance,
            transactionPeriod = transactionPeriod,
        )
    }
}

@EmPreviews
@Composable
fun DashboardScaffoldContentPreview() {
    ExpenseManagerPreviewTheme(padding = 0.dp) {
        DashboardScaffoldContent(
            state = DashboardState(
                expenseFlowState = ExpenseFlowState(),
                accounts = getRandomAccountUiModel(5),
                transactions = listOf(
                    getTransactionItem("1"),
                    getTransactionItem("2"),
                    getTransactionItem("3"),
                ),
                transactionPeriod = DateRangeModel(DateRangeType.ALL, listOf(0L, Long.MAX_VALUE)),
            ),
            onAction = {},
        )
    }
}

/**
 * Shown on Home while automatic backups are failing, so a broken backup never goes unnoticed.
 * "Fix" opens Automatic backup; "Later" hides it for a few days. It goes away by itself once a
 * backup succeeds or a new folder is chosen.
 */
@Composable
private fun AutoBackupWarningCard(
    error: AutoBackupError,
    onFix: () -> Unit,
    onLater: () -> Unit,
    modifier: Modifier = Modifier,
) {
    EmCard(modifier = modifier, variant = EmCardVariant.Error) {
        Column(
            modifier = Modifier.padding(
                start = EmTheme.spacing.lg,
                end = EmTheme.spacing.sm,
                top = EmTheme.spacing.lg,
                bottom = EmTheme.spacing.sm,
            ),
        ) {
            Row(verticalAlignment = Alignment.Top) {
                EmIcon(
                    icon = Icons.Outlined.CloudOff,
                    contentDescription = null,
                    modifier = Modifier.padding(top = EmTheme.spacing.xxs),
                )
                Spacer(modifier = Modifier.width(EmTheme.spacing.md))
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = EmTheme.spacing.sm),
                ) {
                    EmText(
                        text = stringResource(id = R.string.auto_backup_warning_title),
                        role = EmTextRole.SectionTitle,
                    )
                    EmText(
                        text = stringResource(
                            id = when (error) {
                                AutoBackupError.FOLDER_UNAVAILABLE -> R.string.auto_backup_warning_folder
                                AutoBackupError.WRITE_FAILED -> R.string.auto_backup_warning_write
                            },
                        ),
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                EmButton(
                    text = stringResource(id = R.string.auto_backup_warning_later),
                    onClick = onLater,
                    variant = EmButtonVariant.Tertiary,
                )
                EmButton(
                    text = stringResource(id = R.string.auto_backup_warning_fix),
                    onClick = onFix,
                    variant = EmButtonVariant.Tertiary,
                )
            }
        }
    }
}

@Composable
private fun UserNameEditorSheet(
    name: String,
    onNameChange: (String) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit,
) {
    EmBottomSheet(
        onDismissRequest = onDismiss,
        title = stringResource(id = R.string.user_name_sheet_title),
        actions = {
            EmButton(
                text = composeStringResource(Res.string.cancel),
                onClick = onDismiss,
                variant = EmButtonVariant.Secondary,
                size = EmButtonSize.Medium,
                modifier = Modifier.weight(1f),
            )
            EmButton(
                text = stringResource(id = R.string.user_name_save),
                onClick = onSave,
                size = EmButtonSize.Medium,
                modifier = Modifier.weight(1f),
            )
        },
    ) {
        EmTextField(
            value = name,
            onValueChange = onNameChange,
            label = stringResource(id = R.string.user_name_label),
            placeholder = stringResource(id = R.string.user_name_placeholder),
            leadingIcon = Icons.Outlined.Person,
            singleLine = true,
            selectAllOnFocus = true,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                imeAction = ImeAction.Done,
            ),
            keyboardActions = KeyboardActions(onDone = { onSave() }),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
