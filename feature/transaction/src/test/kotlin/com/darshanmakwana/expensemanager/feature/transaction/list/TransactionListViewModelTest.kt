package com.darshanmakwana.expensemanager.feature.transaction.list

import app.cash.turbine.test
import com.darshanmakwana.expensemanager.core.domain.usecase.debt.DebtActivity
import com.darshanmakwana.expensemanager.core.domain.usecase.debt.GetDebtActivityUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.settings.currency.GetCurrencyUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.settings.currency.GetFormattedAmountUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.settings.filter.amount.GetTransactionListAmountRangeUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.settings.filter.amount.UpdateTransactionListAmountRangeUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.transaction.AddTransactionUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.transaction.DeleteTransactionUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.transaction.GetTransactionWithFilterUseCase
import com.darshanmakwana.expensemanager.core.foundation.AppCoroutineDispatchers
import com.darshanmakwana.expensemanager.core.model.Amount
import com.darshanmakwana.expensemanager.core.model.AmountRange
import com.darshanmakwana.expensemanager.core.model.Currency
import com.darshanmakwana.expensemanager.core.model.DebtEntry
import com.darshanmakwana.expensemanager.core.model.DebtEntryKind
import com.darshanmakwana.expensemanager.core.model.Resource
import com.darshanmakwana.expensemanager.core.model.Transaction
import com.darshanmakwana.expensemanager.core.model.TransactionType
import com.darshanmakwana.expensemanager.core.navigation.AppComposeNavigator
import com.darshanmakwana.expensemanager.core.navigation.ExpenseManagerScreens
import com.darshanmakwana.expensemanager.core.repository.ImageStorageRepository
import com.darshanmakwana.expensemanager.core.repository.TransactionListFilterRepository
import com.darshanmakwana.expensemanager.core.repository.TransactionRepository
import com.darshanmakwana.expensemanager.core.settings.domain.repository.NumberFormatRepository
import com.darshanmakwana.expensemanager.core.testing.BaseCoroutineTest
import com.darshanmakwana.expensemanager.core.testing.FAKE_ACCOUNT
import com.darshanmakwana.expensemanager.core.testing.FAKE_CATEGORY
import com.darshanmakwana.expensemanager.core.testing.FAKE_EXPENSE_TRANSACTION
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@ExperimentalCoroutinesApi
class TransactionListViewModelTest : BaseCoroutineTest() {

    private val getCurrencyUseCase: GetCurrencyUseCase = mock()
    private val getFormattedAmountUseCase: GetFormattedAmountUseCase = mock()
    private val getTransactionWithFilterUseCase: GetTransactionWithFilterUseCase = mock()
    private val deleteTransactionUseCase: DeleteTransactionUseCase = mock()
    private val addTransactionUseCase: AddTransactionUseCase = mock()
    private val imageStorageRepository: ImageStorageRepository = mock()
    private val navigator: AppComposeNavigator = mock()

    // The saved amount range, in memory.
    private val amountFilterRepository = object : TransactionListFilterRepository {
        val saved = MutableStateFlow(AmountRange.NONE)
        override fun getAmountRange(): Flow<AmountRange> = saved
        override suspend fun setAmountRange(range: AmountRange): Resource<Boolean> {
            saved.value = range
            return Resource.Success(true)
        }
    }

    // Plain-number input, as in an English locale.
    private val numberFormatRepository = object : NumberFormatRepository {
        override fun formatForDisplay(value: Double): String = value.toString()
        override fun formatForEditing(localizedValue: String): String = localizedValue
        override fun formatForEditing(value: Double): String = value.toBigDecimal().stripTrailingZeros().toPlainString()
        override fun parseToDouble(localizedValue: String): Double? = localizedValue.toDoubleOrNull()
    }

    private val groceries = FAKE_EXPENSE_TRANSACTION.copy(
        id = "groceries",
        notes = "Weekly groceries",
        attachments = listOf("receipt.jpg"),
        amount = Amount(45.0),
        category = FAKE_CATEGORY,
        fromAccount = FAKE_ACCOUNT,
    )
    private val rent = FAKE_EXPENSE_TRANSACTION.copy(
        id = "rent",
        notes = "Rent",
        amount = Amount(1200.0),
        category = FAKE_CATEGORY,
        fromAccount = FAKE_ACCOUNT,
    )

    private fun viewModel(
        transactions: List<Transaction> = listOf(groceries, rent),
    ): TransactionListViewModel {
        whenever(getCurrencyUseCase.invoke()).thenReturn(flowOf(Currency("$", "USD")))
        whenever(getFormattedAmountUseCase.invoke(any(), any())).thenReturn(Amount(0.0, "$0"))
        whenever(getTransactionWithFilterUseCase.invoke()).thenReturn(flowOf(transactions))
        // Search reads all dates by default.
        whenever(getTransactionWithFilterUseCase.allTime()).thenReturn(flowOf(transactions))
        return TransactionListViewModel(
            getCurrencyUseCase = getCurrencyUseCase,
            getFormattedAmountUseCase = getFormattedAmountUseCase,
            getTransactionWithFilterUseCase = getTransactionWithFilterUseCase,
            appCoroutineDispatchers = AppCoroutineDispatchers(
                testCoroutineDispatcher.dispatcher,
                testCoroutineDispatcher.dispatcher,
                testCoroutineDispatcher.dispatcher,
            ),
            appComposeNavigator = navigator,
            deleteTransactionUseCase = deleteTransactionUseCase,
            addTransactionUseCase = addTransactionUseCase,
            imageStorageRepository = imageStorageRepository,
            analyticsRepository = mock(),
            getDebtActivityUseCase = mock<GetDebtActivityUseCase>().also {
                whenever(it.invoke(any())).thenReturn(flowOf(emptyList()))
            },
            getTransactionListAmountRangeUseCase = GetTransactionListAmountRangeUseCase(amountFilterRepository),
            updateTransactionListAmountRangeUseCase = UpdateTransactionListAmountRangeUseCase(amountFilterRepository),
            numberFormatRepository = numberFormatRepository,
        )
    }

    private fun TransactionListState.ids() = transactionListItem
        .filterIsInstance<TransactionListItem.TransactionItem>()
        .map { it.date.id }

    @Test
    fun `starts loading and then shows transactions`() = runTest {
        val viewModel = viewModel()
        assertThat(viewModel.state.value.isLoading).isTrue()

        advanceUntilIdle()

        assertThat(viewModel.state.value.isLoading).isFalse()
        assertThat(viewModel.state.value.ids()).containsExactly("groceries", "rent")
    }

    @Test
    fun `tapping a real transaction still opens it for editing`() = runTest {
        val viewModel = viewModel()
        advanceUntilIdle()

        viewModel.processAction(TransactionListAction.OpenEdiTransaction("rent"))

        verify(navigator).navigate(ExpenseManagerScreens.TransactionCreate("rent"))
    }

    @Test
    fun `recurring icon opens the recurring transactions list`() = runTest {
        val viewModel = viewModel()
        advanceUntilIdle()

        viewModel.processAction(TransactionListAction.OpenRecurringTransactions)

        verify(navigator).navigate(ExpenseManagerScreens.RecurringTransactions)
    }

    @Test
    fun `search filters by notes ignoring case`() = runTest {
        val viewModel = viewModel()
        advanceUntilIdle()

        viewModel.processAction(TransactionListAction.Search("GROCER"))
        advanceUntilIdle()

        assertThat(viewModel.state.value.ids()).containsExactly("groceries")
        assertThat(viewModel.state.value.searchQuery).isEqualTo("GROCER")
    }

    @Test
    fun `search shows a summary of what matched and clears it with the search`() = runTest {
        val viewModel = viewModel()
        advanceUntilIdle()
        assertThat(viewModel.state.value.searchSummary).isNull()

        viewModel.processAction(TransactionListAction.Search("rent"))
        advanceUntilIdle()

        val summary = viewModel.state.value.searchSummary!!
        assertThat(summary.count).isEqualTo(1)
        assertThat(summary.spent).isNotNull() // an expense matched
        assertThat(summary.earned).isNull() // no income among the results

        viewModel.processAction(TransactionListAction.Search(""))
        advanceUntilIdle()

        assertThat(viewModel.state.value.searchSummary).isNull()
    }

    @Test
    fun `search covers all time by default and the selected period on request`() = runTest {
        val lastYearsRent = FAKE_EXPENSE_TRANSACTION.copy(
            id = "old-rent",
            notes = "Rent",
            category = FAKE_CATEGORY,
            fromAccount = FAKE_ACCOUNT,
        )
        val viewModel = viewModel()
        advanceUntilIdle()
        // Outside the selected period, so only the all-time source has it.
        whenever(getTransactionWithFilterUseCase.allTime()).thenReturn(flowOf(listOf(groceries, rent, lastYearsRent)))

        viewModel.processAction(TransactionListAction.Search("rent"))
        advanceUntilIdle()
        assertThat(viewModel.state.value.searchScope).isEqualTo(SearchScope.ALL_TIME)
        assertThat(viewModel.state.value.ids()).containsExactly("rent", "old-rent")

        viewModel.processAction(TransactionListAction.SetSearchScope(SearchScope.SELECTED_PERIOD))
        advanceUntilIdle()
        assertThat(viewModel.state.value.ids()).containsExactly("rent")
    }

    @Test
    fun `undo re-adds the deleted transaction and keeps its attachments`() = runTest {
        whenever(deleteTransactionUseCase.invoke(groceries)).thenReturn(Resource.Success(true))
        whenever(addTransactionUseCase.invoke(groceries)).thenReturn(Resource.Success(true))
        val viewModel = viewModel()
        advanceUntilIdle()

        viewModel.event.test {
            viewModel.processAction(TransactionListAction.DeleteTransaction("groceries"))
            assertThat(awaitItem()).isEqualTo(TransactionListEvent.ShowUndoDelete)
        }
        viewModel.processAction(TransactionListAction.UndoDelete)
        advanceUntilIdle()

        verify(addTransactionUseCase).invoke(groceries)
        verify(imageStorageRepository, never()).deleteTransactionAttachment(any())
    }

    @Test
    fun `attachments are removed once the undo window passes`() = runTest {
        whenever(deleteTransactionUseCase.invoke(groceries)).thenReturn(Resource.Success(true))
        val viewModel = viewModel()
        advanceUntilIdle()

        viewModel.processAction(TransactionListAction.DeleteTransaction("groceries"))
        advanceUntilIdle()
        viewModel.processAction(TransactionListAction.UndoExpired)

        verify(imageStorageRepository).deleteTransactionAttachment("receipt.jpg")
        verify(addTransactionUseCase, never()).invoke(any())
    }

    private fun TransactionListViewModel.applyAmountRange(min: String, max: String) {
        processAction(TransactionListAction.ShowAmountFilter)
        processAction(TransactionListAction.ChangeAmountFilterMin(min))
        processAction(TransactionListAction.ChangeAmountFilterMax(max))
        processAction(TransactionListAction.ApplyAmountFilter)
    }

    @Test
    fun `a minimum shows that amount and more`() = runTest {
        val viewModel = viewModel()
        advanceUntilIdle()

        viewModel.applyAmountRange(min = "100", max = "")
        advanceUntilIdle()

        assertThat(viewModel.state.value.ids()).containsExactly("rent")
        assertThat(amountFilterRepository.saved.value).isEqualTo(AmountRange(minMilli = 100_000L))
        assertThat(viewModel.state.value.amountFilter).isEqualTo(AmountFilterLabel(min = "$0", max = null))
        assertThat(viewModel.state.value.amountFilterSheet).isNull()
    }

    @Test
    fun `a maximum shows that amount and less`() = runTest {
        val viewModel = viewModel()
        advanceUntilIdle()

        viewModel.applyAmountRange(min = "", max = "45")
        advanceUntilIdle()

        assertThat(viewModel.state.value.ids()).containsExactly("groceries")
    }

    @Test
    fun `both bounds show only amounts inside the range`() = runTest {
        val viewModel = viewModel()
        advanceUntilIdle()

        viewModel.applyAmountRange(min = "50", max = "1000")
        advanceUntilIdle()

        assertThat(viewModel.state.value.ids()).isEmpty()

        viewModel.applyAmountRange(min = "40", max = "1200")
        advanceUntilIdle()

        assertThat(viewModel.state.value.ids()).containsExactly("groceries", "rent")
    }

    @Test
    fun `the range also narrows search results`() = runTest {
        val viewModel = viewModel()
        advanceUntilIdle()

        viewModel.applyAmountRange(min = "100", max = "")
        viewModel.processAction(TransactionListAction.Search("e")) // matches both notes
        advanceUntilIdle()

        assertThat(viewModel.state.value.ids()).containsExactly("rent")
        assertThat(viewModel.state.value.searchSummary?.count).isEqualTo(1)
    }

    @Test
    fun `a minimum above the maximum shows an error and is not saved`() = runTest {
        val viewModel = viewModel()
        advanceUntilIdle()

        viewModel.applyAmountRange(min = "500", max = "100")
        advanceUntilIdle()

        assertThat(viewModel.state.value.amountFilterSheet?.showRangeError).isTrue()
        assertThat(amountFilterRepository.saved.value).isEqualTo(AmountRange.NONE)
        assertThat(viewModel.state.value.ids()).containsExactly("groceries", "rent")
    }

    @Test
    fun `clearing the range shows everything again`() = runTest {
        val viewModel = viewModel()
        advanceUntilIdle()
        viewModel.applyAmountRange(min = "100", max = "")
        advanceUntilIdle()

        viewModel.processAction(TransactionListAction.ClearAmountFilter)
        advanceUntilIdle()

        assertThat(amountFilterRepository.saved.value).isEqualTo(AmountRange.NONE)
        assertThat(viewModel.state.value.amountFilter).isNull()
        assertThat(viewModel.state.value.ids()).containsExactly("groceries", "rent")
    }

    @Test
    fun `the sheet opens with the saved range`() = runTest {
        amountFilterRepository.saved.value = AmountRange(minMilli = 100_000L, maxMilli = 250_500L)
        val viewModel = viewModel()
        advanceUntilIdle()

        viewModel.processAction(TransactionListAction.ShowAmountFilter)

        assertThat(viewModel.state.value.amountFilterSheet)
            .isEqualTo(AmountFilterSheet(min = "100", max = "250.5", canClear = true))
    }

    @Test
    fun `remaining balances track account balances after each expense, income, transfer, and debt`() {
        val online = FAKE_ACCOUNT.copy(id = "online", name = "online", amount = 6593.0)
        val cash = FAKE_ACCOUNT.copy(id = "cash", name = "Cash", amount = 3035.0)
        val t1 = kotlin.time.Instant.fromEpochMilliseconds(1_000L)
        val t2 = kotlin.time.Instant.fromEpochMilliseconds(2_000L)
        val t3 = kotlin.time.Instant.fromEpochMilliseconds(3_000L)
        val t4 = kotlin.time.Instant.fromEpochMilliseconds(4_000L)

        // Chronological effect:
        // t1: online income +1000 -> online=7543
        // t2: cash -> online transfer 50 -> cash=3035, online=7593
        // t3: debt paid 1000 from online -> online=6593? No, put debt at t3 and expense at t4:
        // t3: online debt paid 900 -> online=6693
        // t4: online expense 100 -> online=6593
        val incomeTx = groceries.copy(
            id = "tx_income",
            type = TransactionType.INCOME,
            amount = Amount(1000.0),
            fromAccount = online,
            createdOn = t1,
        )
        val transferTx = groceries.copy(
            id = "tx_transfer",
            type = TransactionType.TRANSFER,
            amount = Amount(50.0),
            fromAccount = cash,
            toAccount = online,
            createdOn = t2,
        )
        val debt = DebtActivity(
            entry = DebtEntry(
                id = "debt_1",
                personId = "p1",
                kind = DebtEntryKind.PAID,
                amountMilli = 900_000L,
                accountId = online.id,
                date = t3,
                dueDate = null,
                note = "",
                createdOn = t3,
                updatedOn = t3,
            ),
            personName = "Arvind",
            account = online,
        )
        val expenseTx = groceries.copy(
            id = "tx_expense",
            type = TransactionType.EXPENSE,
            amount = Amount(100.0),
            fromAccount = online,
            createdOn = t4,
        )

        val result = computeAccountRemainingBalances(
            transactions = listOf(incomeTx, transferTx, expenseTx),
            debts = listOf(debt),
        )

        assertThat(result.transactionBalances["tx_expense"]).isEqualTo(6593.0 to null)
        assertThat(result.debtBalances["debt_1"]).isEqualTo(6693.0)
        assertThat(result.transactionBalances["tx_transfer"]).isEqualTo(3035.0 to 7593.0)
        assertThat(result.transactionBalances["tx_income"]).isEqualTo(7543.0 to null)
    }

    @Test
    fun `state exposes formatted remaining account balance for saved transactions even when filtered`() = runTest {
        val online = FAKE_ACCOUNT.copy(id = "online", name = "online", amount = 6543.0)
        val olderExpense = groceries.copy(
            id = "older",
            amount = Amount(100.0),
            fromAccount = online,
            createdOn = kotlin.time.Instant.fromEpochMilliseconds(1_000L),
        )
        val newerExpense = groceries.copy(
            id = "newer",
            amount = Amount(50.0),
            fromAccount = online,
            createdOn = kotlin.time.Instant.fromEpochMilliseconds(2_000L),
        )

        val transactionRepository: TransactionRepository = mock()
        whenever(transactionRepository.getAllTransaction()).thenReturn(flowOf(listOf(olderExpense, newerExpense)))
        whenever(getCurrencyUseCase.invoke()).thenReturn(flowOf(Currency("₹", "INR")))
        whenever(getFormattedAmountUseCase.invoke(any(), any())).thenAnswer { invocation ->
            val value = invocation.getArgument<Double>(0)
            Amount(value, "₹${value.toInt()}")
        }
        // Filtered view shows only the older expense, yet its remaining balance accounts for the newer one.
        whenever(getTransactionWithFilterUseCase.invoke()).thenReturn(flowOf(listOf(olderExpense)))
        whenever(getTransactionWithFilterUseCase.allTime()).thenReturn(flowOf(listOf(olderExpense)))

        val vm = TransactionListViewModel(
            getCurrencyUseCase = getCurrencyUseCase,
            getFormattedAmountUseCase = getFormattedAmountUseCase,
            getTransactionWithFilterUseCase = getTransactionWithFilterUseCase,
            appCoroutineDispatchers = AppCoroutineDispatchers(
                testCoroutineDispatcher.dispatcher,
                testCoroutineDispatcher.dispatcher,
                testCoroutineDispatcher.dispatcher,
            ),
            appComposeNavigator = navigator,
            deleteTransactionUseCase = deleteTransactionUseCase,
            addTransactionUseCase = addTransactionUseCase,
            imageStorageRepository = imageStorageRepository,
            analyticsRepository = mock(),
            getDebtActivityUseCase = mock<GetDebtActivityUseCase>().also {
                whenever(it.invoke(any())).thenReturn(flowOf(emptyList()))
            },
            getTransactionListAmountRangeUseCase = GetTransactionListAmountRangeUseCase(amountFilterRepository),
            updateTransactionListAmountRangeUseCase = UpdateTransactionListAmountRangeUseCase(amountFilterRepository),
            numberFormatRepository = numberFormatRepository,
            transactionRepository = transactionRepository,
        )

        advanceUntilIdle()

        val items = vm.state.value.transactionListItem
            .filterIsInstance<TransactionListItem.TransactionItem>()
            .map { it.date }
        assertThat(items).hasSize(1)
        assertThat(items.first().fromAccountRemainingBalance?.amountString).isEqualTo("₹6593")
    }
}
