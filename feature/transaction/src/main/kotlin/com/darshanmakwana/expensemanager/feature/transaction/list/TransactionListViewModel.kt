package com.darshanmakwana.expensemanager.feature.transaction.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.darshanmakwana.expensemanager.core.common.R as CommonR
import com.darshanmakwana.expensemanager.core.common.utils.toCompleteDateWithDate
import com.darshanmakwana.expensemanager.core.domain.usecase.debt.DebtActivity
import com.darshanmakwana.expensemanager.core.domain.usecase.debt.GetDebtActivityUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.settings.currency.GetCurrencyUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.settings.currency.GetFormattedAmountUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.settings.filter.amount.GetTransactionListAmountRangeUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.settings.filter.amount.UpdateTransactionListAmountRangeUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.transaction.AddTransactionUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.transaction.DeleteTransactionUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.transaction.GetTransactionWithFilterUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.transaction.toTransactionUIModel
import com.darshanmakwana.expensemanager.core.foundation.AppCoroutineDispatchers
import com.darshanmakwana.expensemanager.core.model.Amount
import com.darshanmakwana.expensemanager.core.model.AmountRange
import com.darshanmakwana.expensemanager.core.model.AmountTone
import com.darshanmakwana.expensemanager.core.model.Category
import com.darshanmakwana.expensemanager.core.model.Resource
import com.darshanmakwana.expensemanager.core.model.StoredIcon
import com.darshanmakwana.expensemanager.core.model.Transaction
import com.darshanmakwana.expensemanager.core.model.TransactionGroup
import com.darshanmakwana.expensemanager.core.model.TransactionType
import com.darshanmakwana.expensemanager.core.model.TransactionUiItem
import com.darshanmakwana.expensemanager.core.model.isTransfer
import com.darshanmakwana.expensemanager.core.model.milliToDouble
import com.darshanmakwana.expensemanager.core.model.toMilli
import com.darshanmakwana.expensemanager.core.navigation.AppComposeNavigator
import com.darshanmakwana.expensemanager.core.navigation.ExpenseManagerScreens
import com.darshanmakwana.expensemanager.core.repository.AnalyticsEvents
import com.darshanmakwana.expensemanager.core.repository.AnalyticsParams
import com.darshanmakwana.expensemanager.core.repository.AnalyticsRepository
import com.darshanmakwana.expensemanager.core.repository.ImageStorageRepository
import com.darshanmakwana.expensemanager.core.repository.TransactionRepository
import com.darshanmakwana.expensemanager.core.settings.domain.repository.NumberFormatRepository
import com.darshanmakwana.expensemanager.feature.transaction.search.CategoryDisplayNames
import com.darshanmakwana.expensemanager.feature.transaction.search.amountSearchFields
import com.darshanmakwana.expensemanager.feature.transaction.search.matchesSearch
import kotlin.math.absoluteValue
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Instant
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
class TransactionListViewModel(
    getCurrencyUseCase: GetCurrencyUseCase,
    getFormattedAmountUseCase: GetFormattedAmountUseCase,
    getTransactionWithFilterUseCase: GetTransactionWithFilterUseCase,
    appCoroutineDispatchers: AppCoroutineDispatchers,
    private val appComposeNavigator: AppComposeNavigator,
    private val deleteTransactionUseCase: DeleteTransactionUseCase,
    private val addTransactionUseCase: AddTransactionUseCase,
    private val imageStorageRepository: ImageStorageRepository,
    private val analyticsRepository: AnalyticsRepository,
    getDebtActivityUseCase: GetDebtActivityUseCase,
    getTransactionListAmountRangeUseCase: GetTransactionListAmountRangeUseCase,
    private val updateTransactionListAmountRangeUseCase: UpdateTransactionListAmountRangeUseCase,
    private val numberFormatRepository: NumberFormatRepository,
    categoryDisplayNames: CategoryDisplayNames = CategoryDisplayNames.Stored,
    private val transactionRepository: TransactionRepository? = null,
) : ViewModel() {

    private val _transactions = MutableStateFlow(TransactionListState(emptyList(), isLoading = true))
    val state = _transactions.asStateFlow()

    private val _event = Channel<TransactionListEvent>(Channel.BUFFERED)
    val event = _event.receiveAsFlow()

    private val searchQuery = MutableStateFlow("")
    private val searchScope = MutableStateFlow(SearchScope.ALL_TIME)

    // The transactions currently listed, by id, so a swipe-delete can act on the full model.
    private var visibleTransactions: Map<String, Transaction> = emptyMap()

    // Debt entries listed among the transactions; tapping one opens the debt entry instead.
    private var visibleDebtIds: Set<String> = emptySet()

    // The saved amount range, to fill the sheet when it opens.
    private var amountRange: AmountRange = AmountRange.NONE

    // Deleted but still undoable. Its attachment files are only removed once the undo window
    // has passed; otherwise "Undo" would bring back a transaction pointing at missing photos.
    private var pendingUndo: Transaction? = null

    init {
        // While searching all time, read every date; otherwise the selected period. The other
        // filters (accounts, categories, types) apply either way.
        val allTime = combine(searchQuery, searchScope) { query, scope ->
            query.isNotBlank() && scope == SearchScope.ALL_TIME
        }.distinctUntilChanged()
        val source = allTime.flatMapLatest { all ->
            if (all) getTransactionWithFilterUseCase.allTime() else getTransactionWithFilterUseCase.invoke()
        }
        // Lent / borrowed / repaid entries that moved money in an account, so a balance change
        // always has a row explaining it. Never counted in the day totals or search totals.
        val debts = allTime.flatMapLatest { all -> getDebtActivityUseCase(allTime = all) }
        // The amount range is this list's own filter: Home, Analysis, budgets and the widget
        // don't see it. It narrows search results too.
        val debtsAndRange = combine(debts, getTransactionListAmountRangeUseCase()) { debtActivity, range ->
            debtActivity to range
        }
        val fullLedger = combine(
            transactionRepository?.getAllTransaction() ?: flowOf(null),
            if (transactionRepository != null) getDebtActivityUseCase(allTime = true) else flowOf(null),
        ) { allTx, allDebt ->
            allTx to allDebt
        }

        combine(
            getCurrencyUseCase.invoke(),
            source,
            searchQuery,
            categoryDisplayNames.lookup(),
            combine(debtsAndRange, fullLedger) { dr, fl -> dr to fl },
        ) { currency, transactions, query, displayName, extra ->
            val (debtActivity, range) = extra.first
            val (allTx, allDebt) = extra.second
            amountRange = range

            val ledgerTransactions = allTx ?: transactions.orEmpty()
            val ledgerDebts = allDebt ?: debtActivity
            val remainingBalances = computeAccountRemainingBalances(ledgerTransactions, ledgerDebts)

            // Formatted once here: the search matches the amount as shown, and the rows reuse it.
            val matchingWithAmount = transactions.orEmpty()
                .map { it to getFormattedAmountUseCase.invoke(it.amount.amount, currency) }
                .filter { (transaction, amount) ->
                    transaction.amount.amount.toMilli() in range &&
                        transaction.matches(query, displayName, amount.amountString)
                }
            val matching = matchingWithAmount.map { it.first }
            visibleTransactions = matching.associateBy { it.id }
            val matchingDebts = debtActivity
                .map { it to getFormattedAmountUseCase.invoke(it.entry.amountMilli.milliToDouble(), currency) }
                .filter { (activity, amount) ->
                    activity.entry.amountMilli in range &&
                        matchesSearch(
                            query,
                            listOf(activity.personName, activity.entry.note, activity.account.name) +
                                amountSearchFields(activity.entry.amountMilli.milliToDouble(), amount.amountString),
                        )
                }
            visibleDebtIds = matchingDebts.map { it.first.entry.id }.toSet()

            val summary = if (query.isBlank()) {
                null
            } else {
                // A total that's zero isn't shown (e.g. no income among the results).
                fun totalOf(type: TransactionType): String? = matching
                    .filter { it.type == type }
                    .sumOf { it.amount.amount }
                    .takeIf { it > 0.0 }
                    ?.let { getFormattedAmountUseCase.invoke(it, currency).amountString }
                SearchSummary(
                    count = matching.size,
                    spent = totalOf(TransactionType.EXPENSE),
                    earned = totalOf(TransactionType.INCOME),
                )
            }

            // Only what has actually happened: a recurring rule logs each occurrence on its day.
            val rows = matchingWithAmount.map { (transaction, amount) ->
                val txRemaining = remainingBalances.transactionBalances[transaction.id]
                ListRow(
                    date = transaction.createdOn,
                    transaction = transaction,
                    item = transaction.toTransactionUIModel(
                        amount = amount,
                        fromAccountRemainingBalance = txRemaining?.first?.let {
                            getFormattedAmountUseCase.invoke(it, currency)
                        },
                        toAccountRemainingBalance = txRemaining?.second?.let {
                            getFormattedAmountUseCase.invoke(it, currency)
                        },
                    ),
                )
            } + matchingDebts.map { (activity, amount) ->
                val debtRemaining = remainingBalances.debtBalances[activity.entry.id]
                ListRow(
                    date = activity.entry.date,
                    transaction = null,
                    item = activity.toTransactionUiItem(
                        amount = amount,
                        remainingBalance = debtRemaining?.let {
                            getFormattedAmountUseCase.invoke(it, currency)
                        },
                    ),
                )
            }
            val groupedItem = rows.sortedByDescending { it.date }.groupBy {
                it.date.toCompleteDateWithDate()
            }.map {
                // The day's total counts real transactions only, not debt entries.
                val totalAmount = it.value.mapNotNull { row -> row.transaction }.toTransactionSum()
                TransactionGroup(
                    date = it.key,
                    amountTone = AmountTone.of(totalAmount),
                    totalAmount = getFormattedAmountUseCase.invoke(totalAmount, currency),
                    transactions = it.value.map { row -> row.item },
                )
            }

            _transactions.update {
                it.copy(
                    transactionListItem = groupedItem.convertGroupToTransactionListItems(),
                    isLoading = false,
                    searchSummary = summary,
                    amountFilter = range.takeIf { range.isActive }?.let {
                        fun format(milli: Long?) = milli?.let {
                            getFormattedAmountUseCase.invoke(it.milliToDouble(), currency).amountString
                        }
                        AmountFilterLabel(min = format(it.minMilli), max = format(it.maxMilli))
                    },
                )
            }
        }.flowOn(appCoroutineDispatchers.computation).launchIn(viewModelScope)

        // One search_used per search the user settled on (not per keystroke): how many results
        // and whether it covered all time or the selected period. The text itself isn't sent.
        searchQuery
            .debounce(SEARCH_SETTLE_MS.milliseconds)
            .map { it.trim() }
            .distinctUntilChanged()
            .filter { it.isNotEmpty() }
            .onEach {
                analyticsRepository.logEvent(
                    AnalyticsEvents.SEARCH_USED,
                    mapOf(
                        AnalyticsParams.COUNT to resultsBucket(_transactions.value.searchSummary?.count ?: 0),
                        AnalyticsParams.TYPE to searchScope.value.name.lowercase(),
                    ),
                )
            }
            .launchIn(viewModelScope)
    }

    private fun openCreateScreen(transactionId: String? = null) {
        appComposeNavigator.navigate(
            ExpenseManagerScreens.TransactionCreate(transactionId),
        )
    }

    private fun openRecurringTransactions() {
        appComposeNavigator.navigate(ExpenseManagerScreens.RecurringTransactions)
    }

    private fun closePage() {
        appComposeNavigator.popBackStack()
    }

    private fun search(query: String) {
        searchQuery.value = query
        _transactions.update { it.copy(searchQuery = query) }
    }

    private fun setSearchScope(scope: SearchScope) {
        searchScope.value = scope
        _transactions.update { it.copy(searchScope = scope) }
    }

    private fun showAmountFilter() {
        fun text(milli: Long?) = milli?.let { numberFormatRepository.formatForEditing(it.milliToDouble()) }.orEmpty()
        _transactions.update {
            it.copy(
                amountFilterSheet = AmountFilterSheet(
                    min = text(amountRange.minMilli),
                    max = text(amountRange.maxMilli),
                    canClear = amountRange.isActive,
                ),
            )
        }
    }

    private fun dismissAmountFilter() {
        _transactions.update { it.copy(amountFilterSheet = null) }
    }

    private fun changeAmountFilter(min: String? = null, max: String? = null) {
        _transactions.update { state ->
            val sheet = state.amountFilterSheet ?: return@update state
            val edited = sheet.copy(min = min ?: sheet.min, max = max ?: sheet.max)
            state.copy(amountFilterSheet = edited.copy(showRangeError = !edited.toAmountRange().isValid))
        }
    }

    private fun applyAmountFilter() {
        val range = _transactions.value.amountFilterSheet?.toAmountRange() ?: return
        if (!range.isValid) return
        saveAmountRange(range)
    }

    private fun clearAmountFilter() {
        saveAmountRange(AmountRange.NONE)
    }

    private fun saveAmountRange(range: AmountRange) {
        viewModelScope.launch {
            if (updateTransactionListAmountRangeUseCase(range) is Resource.Success) {
                dismissAmountFilter()
            } else {
                _event.send(TransactionListEvent.ShowMessage(CommonR.string.error_save_failed))
            }
        }
    }

    /** The typed bounds; an empty or unreadable box is no limit. Negative amounts count as positive. */
    private fun AmountFilterSheet.toAmountRange(): AmountRange {
        fun parse(text: String): Long? = text.takeIf { it.isNotBlank() }
            ?.let(numberFormatRepository::parseToDouble)
            ?.absoluteValue
            ?.toMilli()
        return AmountRange(minMilli = parse(min), maxMilli = parse(max))
    }

    private fun deleteTransaction(transactionId: String) {
        val transaction = visibleTransactions[transactionId] ?: return
        viewModelScope.launch {
            // A second delete inside the undo window makes the first one final.
            finalizePendingDelete()
            if (deleteTransactionUseCase(transaction) is Resource.Success) {
                pendingUndo = transaction
                _event.send(TransactionListEvent.ShowUndoDelete)
            } else {
                _event.send(TransactionListEvent.ShowMessage(CommonR.string.error_delete_failed))
            }
        }
    }

    private fun undoDelete() {
        val transaction = pendingUndo ?: return
        pendingUndo = null
        viewModelScope.launch {
            // Re-adding goes through the normal path, so account balances are re-applied.
            if (addTransactionUseCase(transaction) !is Resource.Success) {
                transaction.attachments.forEach { imageStorageRepository.deleteTransactionAttachment(it) }
                _event.send(TransactionListEvent.ShowMessage(CommonR.string.error_save_failed))
            }
        }
    }

    private fun finalizePendingDelete() {
        val transaction = pendingUndo ?: return
        pendingUndo = null
        transaction.attachments.forEach { imageStorageRepository.deleteTransactionAttachment(it) }
    }

    override fun onCleared() {
        finalizePendingDelete()
        super.onCleared()
    }

    fun processAction(action: TransactionListAction) {
        when (action) {
            TransactionListAction.ClosePage -> closePage()

            TransactionListAction.OpenCreateTransaction -> openCreateScreen()

            is TransactionListAction.OpenEdiTransaction -> if (action.transactionId in visibleDebtIds) {
                appComposeNavigator.navigate(ExpenseManagerScreens.DebtEntry(id = action.transactionId))
            } else {
                openCreateScreen(action.transactionId)
            }

            is TransactionListAction.Search -> search(action.query)

            is TransactionListAction.SetSearchScope -> setSearchScope(action.scope)

            TransactionListAction.OpenRecurringTransactions -> openRecurringTransactions()

            is TransactionListAction.DeleteTransaction -> deleteTransaction(action.transactionId)

            TransactionListAction.UndoDelete -> undoDelete()

            TransactionListAction.UndoExpired -> finalizePendingDelete()

            TransactionListAction.ShowAmountFilter -> showAmountFilter()

            TransactionListAction.DismissAmountFilter -> dismissAmountFilter()

            is TransactionListAction.ChangeAmountFilterMin -> changeAmountFilter(min = action.value)

            is TransactionListAction.ChangeAmountFilterMax -> changeAmountFilter(max = action.value)

            TransactionListAction.ApplyAmountFilter -> applyAmountFilter()

            TransactionListAction.ClearAmountFilter -> clearAmountFilter()
        }
    }
}

/** One row of the list: a transaction, or a debt entry shown beside them (transaction = null). */
private data class ListRow(val date: Instant, val transaction: Transaction?, val item: TransactionUiItem)

/**
 * A debt entry as a list row. Money leaving the account (lent, paid back) shows like an expense,
 * money coming in (borrowed, got back) like income; the screen titles it "Lent to Ravi" etc.
 */
private fun DebtActivity.toTransactionUiItem(
    amount: Amount,
    remainingBalance: Amount? = null,
): TransactionUiItem = TransactionUiItem(
    id = entry.id,
    amount = amount,
    notes = entry.note.ifBlank { null },
    categoryName = personName,
    transactionType = if (entry.kind.accountSign < 0) TransactionType.EXPENSE else TransactionType.INCOME,
    categoryIcon = StoredIcon(name = DEBT_ROW_ICON, backgroundColor = DEBT_ROW_COLOR),
    date = entry.date.toCompleteDateWithDate(),
    fromAccountName = account.name,
    fromAccountIcon = account.storedIcon,
    debtKind = entry.kind,
    fromAccountRemainingBalance = remainingBalance,
)

internal data class RemainingLedgerBalances(
    val transactionBalances: Map<String, Pair<Double, Double?>>,
    val debtBalances: Map<String, Double>,
)

private sealed interface LedgerBalanceEvent {
    val instant: Instant
    val id: String

    data class Tx(val transaction: Transaction) : LedgerBalanceEvent {
        override val instant: Instant get() = transaction.createdOn
        override val id: String get() = transaction.id
    }

    data class Debt(val activity: DebtActivity) : LedgerBalanceEvent {
        override val instant: Instant get() = activity.entry.date
        override val id: String get() = activity.entry.id
    }
}

/**
 * Walks backwards from each account's live balance across all transactions and debt movements
 * so every row displays the remaining balance of the account(s) used right after that entry.
 */
internal fun computeAccountRemainingBalances(
    transactions: List<Transaction>,
    debts: List<DebtActivity>,
): RemainingLedgerBalances {
    if (transactions.isEmpty() && debts.isEmpty()) {
        return RemainingLedgerBalances(emptyMap(), emptyMap())
    }
    val runningBalances = mutableMapOf<String, Double>()
    transactions.forEach { tx ->
        if (tx.fromAccount.id.isNotBlank()) {
            runningBalances.putIfAbsent(tx.fromAccount.id, tx.fromAccount.amount)
        }
        tx.toAccount?.let { to ->
            if (to.id.isNotBlank()) {
                runningBalances.putIfAbsent(to.id, to.amount)
            }
        }
    }
    debts.forEach { debt ->
        if (debt.account.id.isNotBlank()) {
            runningBalances.putIfAbsent(debt.account.id, debt.account.amount)
        }
    }

    val events = buildList<LedgerBalanceEvent>(transactions.size + debts.size) {
        transactions.forEach { add(LedgerBalanceEvent.Tx(it)) }
        debts.forEach { add(LedgerBalanceEvent.Debt(it)) }
    }.sortedWith(compareByDescending<LedgerBalanceEvent> { it.instant }.thenByDescending { it.id })

    val txBalances = HashMap<String, Pair<Double, Double?>>(transactions.size)
    val debtBalances = HashMap<String, Double>(debts.size)

    events.forEach { event ->
        when (event) {
            is LedgerBalanceEvent.Tx -> {
                val tx = event.transaction
                val fromId = tx.fromAccount.id
                val fromAfter = runningBalances[fromId] ?: tx.fromAccount.amount
                val toAccount = tx.toAccount?.takeIf { tx.type.isTransfer() && it.id.isNotBlank() }
                val toAfter = toAccount?.let { runningBalances[it.id] ?: it.amount }

                txBalances[tx.id] = fromAfter to toAfter

                if (fromId.isNotBlank()) {
                    val deltaFrom = when (tx.type) {
                        TransactionType.INCOME -> tx.amount.amount
                        TransactionType.EXPENSE, TransactionType.TRANSFER -> -tx.amount.amount
                    }
                    runningBalances[fromId] = fromAfter - deltaFrom
                }
                if (toAccount != null && toAfter != null) {
                    runningBalances[toAccount.id] = toAfter - tx.amount.amount
                }
            }

            is LedgerBalanceEvent.Debt -> {
                val debt = event.activity
                val accountId = debt.account.id
                val after = runningBalances[accountId] ?: debt.account.amount
                debtBalances[debt.entry.id] = after

                if (accountId.isNotBlank()) {
                    val delta = debt.entry.kind.accountSign * debt.entry.amountMilli.milliToDouble()
                    runningBalances[accountId] = after - delta
                }
            }
        }
    }

    return RemainingLedgerBalances(txBalances, debtBalances)
}

private const val DEBT_ROW_ICON = "diversity"
private const val DEBT_ROW_COLOR = "#FF7E57C2"

private const val SEARCH_SETTLE_MS = 1_500L

/** Search results for analytics: 0, 1-5, 6-20, 21+. */
internal fun resultsBucket(count: Int): String = when {
    count <= 0 -> "0"
    count <= 5 -> "1-5"
    count <= 20 -> "6-20"
    else -> "21+"
}

/**
 * Notes (title), account names and the amount ([formattedAmount] as shown, e.g.
 * "₹1,200.00", or the plain number, e.g. "1200").
 */
internal fun Transaction.matches(
    query: String,
    @Suppress("UNUSED_PARAMETER") displayName: (Category) -> String = { it.name },
    formattedAmount: String? = null,
): Boolean = matchesSearch(
    query,
    listOf(notes, fromAccount.name, toAccount?.name) +
        amountSearchFields(amount.amount, formattedAmount),
)

fun List<Transaction>.toTransactionSum() = this.sumOf {
    when (it.type) {
        TransactionType.INCOME -> {
            it.amount.amount
        }

        TransactionType.EXPENSE -> {
            it.amount.amount * -1
        }

        TransactionType.TRANSFER -> {
            0.0
        }
    }
}

fun List<TransactionGroup>.convertGroupToTransactionListItems(): List<TransactionListItem> = buildList {
    this@convertGroupToTransactionListItems.forEach {
        add(
            TransactionListItem.HeaderItem(
                date = it.date,
                amountTone = it.amountTone,
                totalAmount = it.totalAmount.amountString ?: "",
            ),
        )

        it.transactions.forEach {
            add(TransactionListItem.TransactionItem(date = it))
        }

        add(TransactionListItem.Divider)
    }
}

sealed class TransactionListItem {

    data class HeaderItem(
        val date: String,
        val amountTone: AmountTone,
        val totalAmount: String,
    ) : TransactionListItem()

    data class TransactionItem(
        val date: TransactionUiItem,
    ) : TransactionListItem()

    data object Divider : TransactionListItem()
}
