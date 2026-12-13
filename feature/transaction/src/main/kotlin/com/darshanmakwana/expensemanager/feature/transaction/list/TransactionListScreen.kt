package com.darshanmakwana.expensemanager.feature.transaction.list

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.EventRepeat
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.darshanmakwana.expensemanager.core.common.utils.fromCompleteDate
import com.darshanmakwana.expensemanager.core.common.utils.toCompleteDateWithDate
import com.darshanmakwana.expensemanager.core.common.utils.toDate
import com.darshanmakwana.expensemanager.core.common.utils.toDay
import com.darshanmakwana.expensemanager.core.common.utils.toMonthYear
import com.darshanmakwana.expensemanager.core.designsystem.em.EmAmountField
import com.darshanmakwana.expensemanager.core.designsystem.em.EmBadge
import com.darshanmakwana.expensemanager.core.designsystem.em.EmBottomSheet
import com.darshanmakwana.expensemanager.core.designsystem.em.EmButton
import com.darshanmakwana.expensemanager.core.designsystem.em.EmButtonVariant
import com.darshanmakwana.expensemanager.core.designsystem.em.EmCard
import com.darshanmakwana.expensemanager.core.designsystem.em.EmCardPosition
import com.darshanmakwana.expensemanager.core.designsystem.em.EmChip
import com.darshanmakwana.expensemanager.core.designsystem.em.EmEmptyState
import com.darshanmakwana.expensemanager.core.designsystem.em.EmFab
import com.darshanmakwana.expensemanager.core.designsystem.em.EmIconButton
import com.darshanmakwana.expensemanager.core.designsystem.em.EmLoading
import com.darshanmakwana.expensemanager.core.designsystem.em.EmPreviews
import com.darshanmakwana.expensemanager.core.designsystem.em.EmScaffold
import com.darshanmakwana.expensemanager.core.designsystem.em.EmSearchField
import com.darshanmakwana.expensemanager.core.designsystem.em.EmSnackbarDuration
import com.darshanmakwana.expensemanager.core.designsystem.em.EmSnackbarHostState
import com.darshanmakwana.expensemanager.core.designsystem.em.EmSnackbarResult
import com.darshanmakwana.expensemanager.core.designsystem.em.EmText
import com.darshanmakwana.expensemanager.core.designsystem.em.EmTextColor
import com.darshanmakwana.expensemanager.core.designsystem.em.EmTextRole
import com.darshanmakwana.expensemanager.core.designsystem.em.emColorOf
import com.darshanmakwana.expensemanager.core.designsystem.resources.Res
import com.darshanmakwana.expensemanager.core.designsystem.resources.a11y_back
import com.darshanmakwana.expensemanager.core.designsystem.resources.ic_no_transaction
import com.darshanmakwana.expensemanager.core.designsystem.theme.EmTheme
import com.darshanmakwana.expensemanager.core.designsystem.theme.ExpenseManagerPreviewTheme
import com.darshanmakwana.expensemanager.core.designsystem.ui.components.TransactionItem
import com.darshanmakwana.expensemanager.core.designsystem.ui.utils.displayTitle
import com.darshanmakwana.expensemanager.core.designsystem.utils.ObserveAsEvents
import com.darshanmakwana.expensemanager.core.model.Amount
import com.darshanmakwana.expensemanager.core.model.AmountTone
import com.darshanmakwana.expensemanager.core.model.DebtEntryKind
import com.darshanmakwana.expensemanager.core.model.StoredIcon
import com.darshanmakwana.expensemanager.core.model.TransactionGroup
import com.darshanmakwana.expensemanager.core.model.TransactionType
import com.darshanmakwana.expensemanager.core.model.TransactionUiItem
import com.darshanmakwana.expensemanager.feature.filter.FilterView
import com.darshanmakwana.expensemanager.feature.transaction.R
import kotlin.time.Clock
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun TransactionListScreen(
    showBackNavigationIcon: Boolean = false,
    // False inside Home's tabs, where the bottom bar's centre "+" adds a transaction instead.
    showAddButton: Boolean = true,
    isActive: Boolean = true,
    viewModel: TransactionListViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { EmSnackbarHostState() }
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    ObserveAsEvents(viewModel.event) { event ->
        when (event) {
            TransactionListEvent.ShowUndoDelete -> coroutineScope.launch {
                // Replace any undo snackbar still showing; its delete becomes final.
                snackbarHostState.currentSnackbarData?.dismiss()
                val result = snackbarHostState.showSnackbar(
                    message = context.getString(R.string.transaction_deleted),
                    actionLabel = context.getString(R.string.undo),
                    duration = EmSnackbarDuration.Long,
                )
                viewModel.processAction(
                    if (result == EmSnackbarResult.ActionPerformed) {
                        TransactionListAction.UndoDelete
                    } else {
                        TransactionListAction.UndoExpired
                    },
                )
            }

            is TransactionListEvent.ShowMessage -> coroutineScope.launch {
                snackbarHostState.showSnackbar(context.getString(event.messageRes))
            }
        }
    }

    TransactionListScreenContent(
        showBackNavigationIcon = showBackNavigationIcon,
        showAddButton = showAddButton,
        isActive = isActive,
        state = state,
        onAction = viewModel::processAction,
        snackbarHostState = snackbarHostState,
    )
}

@Composable
private fun TransactionListScreenContent(
    showBackNavigationIcon: Boolean,
    showAddButton: Boolean = true,
    isActive: Boolean = true,
    state: TransactionListState,
    onAction: (TransactionListAction) -> Unit,
    snackbarHostState: EmSnackbarHostState = remember { EmSnackbarHostState() },
) {
    // Search is always visible under the title (no tap to open it, and it doesn't grab focus, so
    // the keyboard only appears when the user taps it). Back clears an active search first.
    BackHandler(enabled = isActive && state.searchQuery.isNotEmpty()) {
        onAction(TransactionListAction.Search(""))
    }

    EmScaffold(
        snackbarHostState = snackbarHostState,
        topBar = {
            // The app draws edge to edge and there's no app bar to take the status-bar inset, so this
            // row keeps clear of the status bar itself.
            Row(
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(
                        start = if (showBackNavigationIcon) EmTheme.spacing.xs else EmTheme.spacing.lg,
                        end = EmTheme.spacing.lg,
                        top = EmTheme.spacing.lg,
                        bottom = EmTheme.spacing.sm,
                    ),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Opened as its own screen (not the Home tab): a way back, at the start of the row.
                if (showBackNavigationIcon) {
                    EmIconButton(
                        icon = Icons.AutoMirrored.Default.ArrowBack,
                        contentDescription = stringResource(Res.string.a11y_back),
                        onClick = { onAction(TransactionListAction.ClosePage) },
                    )
                }
                EmSearchField(
                    query = state.searchQuery,
                    onQueryChange = { onAction(TransactionListAction.Search(it)) },
                    placeholder = stringResource(R.string.search_transactions_hint),
                    modifier = Modifier.weight(1f),
                    // The amount range filter and recurring transactions sit at the end of the search box.
                    trailingAction = {
                        AmountFilterButton(
                            filter = state.amountFilter,
                            onClick = { onAction(TransactionListAction.ShowAmountFilter) },
                        )
                        EmIconButton(
                            icon = Icons.Outlined.EventRepeat,
                            contentDescription = stringResource(R.string.recurring_transactions),
                            onClick = { onAction(TransactionListAction.OpenRecurringTransactions) },
                        )
                    },
                )
            }
        },
        floatingActionButton = {
            if (showAddButton) {
                EmFab(
                    icon = Icons.Default.Add,
                    contentDescription = stringResource(R.string.add_transaction),
                    onClick = { onAction(TransactionListAction.OpenCreateTransaction) },
                )
            }
        },
    ) { innerPadding ->
        TransactionListScreen(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = innerPadding.calculateTopPadding()),
            state = state,
            onDelete = { onAction(TransactionListAction.DeleteTransaction(it.id)) },
            onSearchScopeChange = { onAction(TransactionListAction.SetSearchScope(it)) },
        ) { transaction ->
            onAction(TransactionListAction.OpenEdiTransaction(transaction.id))
        }
    }

    state.amountFilterSheet?.let { sheet ->
        AmountFilterBottomSheet(sheet = sheet, onAction = onAction)
    }
}

// ─────────────────────────────────────────────────────────────────────
//  Main list
// ─────────────────────────────────────────────────────────────────────

@Composable
private fun TransactionListScreen(
    state: TransactionListState,
    modifier: Modifier = Modifier,
    onDelete: ((TransactionUiItem) -> Unit)? = null,
    onSearchScopeChange: (SearchScope) -> Unit = {},
    onItemClick: ((TransactionUiItem) -> Unit)? = null,
) {
    val flatItems = remember(state.transactionListItem) {
        buildFlatItems(state.transactionListItem)
    }

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(bottom = 88.dp), // clear the FAB
    ) {
        item(key = "filter_view", contentType = "filter") {
            FilterView(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = EmTheme.spacing.sm),
            )
        }

        state.searchSummary?.let { summary ->
            item(key = "search_summary", contentType = "search_summary") {
                SearchSummaryRow(
                    summary = summary,
                    scope = state.searchScope,
                    onScopeChange = onSearchScopeChange,
                )
            }
        }

        if (state.isLoading) {
            item(key = "loading", contentType = "loading") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 80.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    EmLoading()
                }
            }
        } else if (flatItems.isEmpty()) {
            item(key = "empty", contentType = "empty") {
                EmEmptyState(
                    illustration = painterResource(Res.drawable.ic_no_transaction),
                    title = when {
                        state.searchQuery.isNotBlank() -> stringResource(id = R.string.no_matching_transactions)
                        state.amountFilter != null -> stringResource(id = R.string.no_transactions_in_amount_range)
                        else -> stringResource(id = R.string.no_transactions_available)
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 80.dp),
                )
            }
        } else {
            items(
                items = flatItems,
                key = { it.key },
                contentType = { it.contentType },
            ) { entry ->
                when (entry) {
                    is FlatListItem.Header -> {
                        TransactionHeaderItem(
                            date = entry.item.date,
                            tone = entry.item.amountTone,
                            totalAmount = entry.item.totalAmount,
                        )
                    }

                    is FlatListItem.Transaction -> {
                        val item = entry.item
                        val debtKind = item.debtKind
                        val clickHandler = remember(item, onItemClick) {
                            onItemClick?.let { click -> { click(item) } }
                        }
                        val deleteHandler = remember(item, debtKind, onDelete) {
                            if (debtKind != null) null else onDelete?.let { delete -> { delete(item) } }
                        }
                        EmCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = EmTheme.spacing.lg, vertical = EmTheme.spacing.xxs),
                            position = entry.position,
                        ) {
                            val isTransfer = item.toAccountName?.isNotBlank() == true
                            val fromRemainingLabel = item.fromAccountRemainingBalance?.amountString?.let { balance ->
                                if (isTransfer) balance else stringResource(R.string.remaining_balance, balance)
                            }
                            val toRemainingLabel = item.toAccountRemainingBalance?.amountString
                            TransactionItem(
                                modifier = Modifier.fillMaxWidth(),
                                // A debt entry reads "Lent to Ravi"; categoryName holds the person's name.
                                categoryName = if (debtKind != null) {
                                    stringResource(debtKind.rowTitleRes(), item.categoryName)
                                } else {
                                    item.displayTitle()
                                },
                                categoryColor = if (debtKind != null) {
                                    item.categoryIcon.backgroundColor
                                } else {
                                    item.fromAccountIcon.backgroundColor
                                },
                                categoryIcon = if (debtKind != null) {
                                    item.categoryIcon.name
                                } else {
                                    item.fromAccountIcon.name
                                },
                                amount = item.amount,
                                date = item.date,
                                notes = null,
                                transactionType = item.transactionType,
                                isRecurring = item.isRecurring,
                                fromAccountName = item.fromAccountName,
                                fromAccountIcon = item.fromAccountIcon.name,
                                fromAccountColor = item.fromAccountIcon.backgroundColor,
                                toAccountName = item.toAccountName,
                                toAccountIcon = item.toAccountIcon?.name,
                                toAccountColor = item.toAccountIcon?.backgroundColor,
                                fromAccountRemainingLabel = fromRemainingLabel,
                                toAccountRemainingLabel = toRemainingLabel,
                                onClick = clickHandler ?: {},
                                // Swipe to reveal edit/delete (also offered to TalkBack as actions). Debt entries
                                // are deleted from their own screen, where the account effect is explained.
                                onEdit = clickHandler,
                                onDelete = deleteHandler,
                            )
                        }
                    }
                }
            }
        }
    }
}

private sealed interface FlatListItem {
    val key: String
    val contentType: String

    data class Header(
        override val key: String,
        val item: TransactionListItem.HeaderItem,
    ) : FlatListItem {
        override val contentType: String get() = "header"
    }

    data class Transaction(
        override val key: String,
        val item: TransactionUiItem,
        val position: EmCardPosition,
    ) : FlatListItem {
        override val contentType: String get() = "transaction"
    }
}

private fun buildFlatItems(items: List<TransactionListItem>): List<FlatListItem> {
    val result = ArrayList<FlatListItem>(items.size)
    val pending = mutableListOf<TransactionUiItem>()
    var currentDate = ""

    fun flush() {
        val size = pending.size
        if (size > 0) {
            for (index in 0 until size) {
                val tx = pending[index]
                result.add(
                    FlatListItem.Transaction(
                        key = "tx_${currentDate}_${tx.id}",
                        item = tx,
                        position = EmCardPosition(index, size),
                    ),
                )
            }
            pending.clear()
        }
    }

    for (item in items) {
        when (item) {
            is TransactionListItem.HeaderItem -> {
                flush()
                currentDate = item.date
                result.add(
                    FlatListItem.Header(
                        key = "header_${item.date}",
                        item = item,
                    ),
                )
            }

            is TransactionListItem.TransactionItem -> {
                pending.add(item.date)
            }

            TransactionListItem.Divider -> {
                flush()
            }
        }
    }
    flush()
    return result
}

/**
 * Shown while searching: how many transactions matched and what they add up to, which answers
 * "how much did I spend on X?". The chip switches between all time (the default) and the period
 * selected in the filter above.
 * Opens the amount range sheet. While a range is saved the icon is highlighted with a dot, and
 * reads the range for screen readers; the sheet shows it and has Clear.
 */
@Composable
private fun AmountFilterButton(
    filter: AmountFilterLabel?,
    onClick: () -> Unit,
) {
    EmIconButton(
        icon = Icons.Outlined.Payments,
        contentDescription = if (filter == null) {
            stringResource(R.string.amount_filter_title)
        } else {
            stringResource(R.string.amount_filter_active, filter.text())
        },
        onClick = onClick,
        badge = if (filter != null) EmBadge.Dot else null,
        tint = if (filter != null) EmTheme.colors.scheme.primary else Color.Unspecified,
    )
}

@Composable
private fun AmountFilterLabel.text(): String = when {
    min != null && max != null -> stringResource(R.string.amount_filter_between, min, max)
    min != null -> stringResource(R.string.amount_filter_at_least, min)
    else -> stringResource(R.string.amount_filter_up_to, max.orEmpty())
}

@Composable
private fun AmountFilterBottomSheet(
    sheet: AmountFilterSheet,
    onAction: (TransactionListAction) -> Unit,
) {
    EmBottomSheet(
        onDismissRequest = { onAction(TransactionListAction.DismissAmountFilter) },
        title = stringResource(R.string.amount_filter_title),
        actions = {
            EmButton(
                text = stringResource(R.string.clear),
                onClick = { onAction(TransactionListAction.ClearAmountFilter) },
                variant = EmButtonVariant.Secondary,
                enabled = sheet.canClear || sheet.min.isNotBlank() || sheet.max.isNotBlank(),
                modifier = Modifier.weight(1f),
            )
            EmButton(
                text = stringResource(R.string.amount_filter_apply),
                onClick = { onAction(TransactionListAction.ApplyAmountFilter) },
                enabled = !sheet.showRangeError,
                modifier = Modifier.weight(1f),
            )
        },
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(EmTheme.spacing.md)) {
            EmAmountField(
                value = sheet.min,
                onValueChange = { onAction(TransactionListAction.ChangeAmountFilterMin(it)) },
                label = stringResource(R.string.amount_filter_min),
                isError = sheet.showRangeError,
                modifier = Modifier.weight(1f),
            )
            EmAmountField(
                value = sheet.max,
                onValueChange = { onAction(TransactionListAction.ChangeAmountFilterMax(it)) },
                label = stringResource(R.string.amount_filter_max),
                isError = sheet.showRangeError,
                imeAction = ImeAction.Done,
                modifier = Modifier.weight(1f),
            )
        }
        EmText(
            text = stringResource(
                if (sheet.showRangeError) R.string.amount_filter_range_error else R.string.amount_filter_help,
            ),
            role = EmTextRole.Supporting,
            color = if (sheet.showRangeError) EmTextColor.Error else EmTextColor.Supporting,
            modifier = Modifier.padding(top = EmTheme.spacing.sm),
        )
    }
}

@Composable
private fun SearchSummaryRow(
    summary: SearchSummary,
    scope: SearchScope,
    onScopeChange: (SearchScope) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = EmTheme.spacing.xl,
                end = EmTheme.spacing.lg,
                top = EmTheme.spacing.xs,
                bottom = EmTheme.spacing.sm,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            EmText(
                text = pluralStringResource(R.plurals.search_result_count, summary.count, summary.count),
                role = EmTextRole.SectionTitle,
            )
            val totals = listOfNotNull(
                summary.spent?.let { stringResource(R.string.search_spent, it) },
                summary.earned?.let { stringResource(R.string.search_earned, it) },
            )
            if (totals.isNotEmpty()) {
                EmText(
                    text = totals.joinToString(" · "),
                    role = EmTextRole.Supporting,
                    color = EmTextColor.Supporting,
                )
            }
        }
        Spacer(modifier = Modifier.width(EmTheme.spacing.md))
        EmChip(
            label = stringResource(R.string.search_all_time),
            selected = scope == SearchScope.ALL_TIME,
            onClick = {
                onScopeChange(
                    if (scope == SearchScope.ALL_TIME) SearchScope.SELECTED_PERIOD else SearchScope.ALL_TIME,
                )
            },
        )
    }
}

// ─────────────────────────────────────────────────────────────────────
//  Improved date header
// ─────────────────────────────────────────────────────────────────────

@Composable
fun TransactionHeaderItem(
    date: String,
    tone: AmountTone,
    totalAmount: String,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = EmTheme.spacing.xl, vertical = EmTheme.spacing.lg),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            EmText(text = date.fromCompleteDate().toDate(), role = EmTextRole.Display)

            Spacer(Modifier.width(EmTheme.spacing.md))

            Column(
                modifier = Modifier.weight(1f),
            ) {
                EmText(
                    text = date.fromCompleteDate().toMonthYear(),
                    role = EmTextRole.Label,
                    color = EmTextColor.Supporting,
                )
                EmText(
                    text = date.fromCompleteDate().toDay(),
                    role = EmTextRole.Supporting,
                    color = EmTextColor.Supporting,
                )
            }

            EmText(text = totalAmount, role = EmTextRole.SectionTitle, color = emColorOf(tone))
        }
    }
}

@Preview
@Composable
fun TransactionListItemEmptyStatePreview() {
    ExpenseManagerPreviewTheme(padding = 0.dp) {
        TransactionListScreen(
            state = TransactionListState(emptyList()),
            modifier = Modifier.fillMaxSize(),
        )
    }
}

val DUMMY_DATA = listOf(
    getTransactionUiState("12/10/2023"),
    getTransactionUiState("13/10/2023"),
    getTransactionUiState("14/10/2023"),
)

fun getTransactionItem(id: String) = TransactionUiItem(
    id = id,
    notes = "Sample Description",
    amount = Amount(amount = 300.0, amountString = "300.00 ₹"),
    categoryName = "Clothing",
    transactionType = TransactionType.EXPENSE,
    categoryIcon = StoredIcon(
        name = "agriculture",
        backgroundColor = "#000000",
    ),
    fromAccountName = "DB Bank xxxx",
    fromAccountIcon = StoredIcon(
        name = "account_balance",
        backgroundColor = "#000000",
    ),
    date = Clock.System.now().toCompleteDateWithDate(),
)

private fun getTransactionUiState(date: String) = TransactionGroup(
    date = date,
    amountTone = AmountTone.NEGATIVE,
    totalAmount = Amount(amount = 300.0, amountString = "300.00 ₹"),
    transactions = buildList {
        repeat(3) {
            add(getTransactionItem(it.toString()))
        }
    },
)

@EmPreviews
@Composable
fun TransactionListItemSuccessStatePreview() {
    ExpenseManagerPreviewTheme(padding = 0.dp) {
        TransactionListScreenContent(
            state = TransactionListState(DUMMY_DATA.convertGroupToTransactionListItems()),
            showBackNavigationIcon = true,
            onAction = {},
        )
    }
}

@EmPreviews
@Composable
fun TransactionListAmountFilterPreview() {
    ExpenseManagerPreviewTheme(padding = 0.dp) {
        TransactionListScreenContent(
            state = TransactionListState(
                transactionListItem = DUMMY_DATA.convertGroupToTransactionListItems(),
                amountFilter = AmountFilterLabel(min = "₹100.00", max = "₹500.00"),
            ),
            showBackNavigationIcon = true,
            onAction = {},
        )
    }
}

/** Row title of a debt entry listed among transactions, e.g. "Lent to %1$s". */
private fun DebtEntryKind.rowTitleRes(): Int = when (this) {
    DebtEntryKind.LENT -> R.string.debt_row_lent
    DebtEntryKind.BORROWED -> R.string.debt_row_borrowed
    DebtEntryKind.RECEIVED -> R.string.debt_row_received
    DebtEntryKind.PAID -> R.string.debt_row_paid
}
