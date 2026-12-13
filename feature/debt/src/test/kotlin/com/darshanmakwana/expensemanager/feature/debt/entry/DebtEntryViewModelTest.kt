package com.darshanmakwana.expensemanager.feature.debt.entry

import androidx.lifecycle.SavedStateHandle
import com.darshanmakwana.expensemanager.core.domain.usecase.account.GetAllAccountsUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.debt.SaveDebtEntryUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.settings.currency.GetCurrencyUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.settings.currency.GetFormattedAmountUseCase
import com.darshanmakwana.expensemanager.core.model.Account
import com.darshanmakwana.expensemanager.core.model.AccountType
import com.darshanmakwana.expensemanager.core.model.Amount
import com.darshanmakwana.expensemanager.core.model.Currency
import com.darshanmakwana.expensemanager.core.model.DebtEntry
import com.darshanmakwana.expensemanager.core.model.DebtEntryKind
import com.darshanmakwana.expensemanager.core.model.DebtPerson
import com.darshanmakwana.expensemanager.core.model.StoredIcon
import com.darshanmakwana.expensemanager.core.navigation.AppComposeNavigator
import com.darshanmakwana.expensemanager.core.navigation.ExpenseManagerArgsNames
import com.darshanmakwana.expensemanager.core.repository.AccountRepository
import com.darshanmakwana.expensemanager.core.repository.AnalyticsRepository
import com.darshanmakwana.expensemanager.core.repository.CurrencyRepository
import com.darshanmakwana.expensemanager.core.repository.DebtRepository
import com.darshanmakwana.expensemanager.core.repository.SettingsRepository
import com.darshanmakwana.expensemanager.core.settings.domain.repository.NumberFormatRepository
import com.darshanmakwana.expensemanager.core.testing.BaseCoroutineTest
import com.google.common.truth.Truth.assertThat
import kotlin.time.Instant
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.argumentCaptor
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

class DebtEntryViewModelTest : BaseCoroutineTest() {

    private val now = Instant.fromEpochMilliseconds(1_700_000_000_000L)
    private val currency = Currency(name = "Indian Rupee", symbol = "₹", code = "INR")
    private val person = DebtPerson("p1", "Rahul", now, now)
    private val entries = listOf(
        DebtEntry("e1", "p1", DebtEntryKind.BORROWED, 5_000_000L, "a1", now, null, "", now, now),
    )
    private val accounts = listOf(
        Account("a1", "Cash", AccountType.REGULAR, StoredIcon("wallet", "#000000"), now, now, amount = 5000.0),
    )

    private val debtRepository: DebtRepository = mock()
    private val accountRepository: AccountRepository = mock()
    private val currencyRepository: CurrencyRepository = mock()
    private val numberFormatRepository: NumberFormatRepository = mock()
    private val settingsRepository: SettingsRepository = mock()
    private val navigator: AppComposeNavigator = mock()
    private val analyticsRepository: AnalyticsRepository = mock()

    override fun onCreate() {
        whenever(debtRepository.getPeople()).thenReturn(MutableStateFlow(listOf(person)))
        whenever(debtRepository.getEntries()).thenReturn(MutableStateFlow(entries))
        whenever(accountRepository.getAccounts()).thenReturn(MutableStateFlow(accounts))
        whenever(currencyRepository.getSelectedCurrency()).thenReturn(MutableStateFlow(currency))
        whenever(currencyRepository.getFormattedCurrency(any())).thenAnswer { invocation ->
            val arg = invocation.getArgument<Amount>(0)
            arg.copy(amountString = "₹${arg.amount.toInt()}")
        }
        whenever(settingsRepository.getDefaultAccount()).thenReturn(MutableStateFlow("a1"))
        whenever(numberFormatRepository.formatForEditing(any<Double>())).thenAnswer { invocation ->
            val value = invocation.getArgument<Double>(0)
            if (value % 1.0 == 0.0) value.toInt().toString() else value.toString()
        }
        whenever(numberFormatRepository.parseToDouble(any())).thenAnswer { invocation ->
            invocation.getArgument<String>(0).toDoubleOrNull()
        }
    }

    private fun buildViewModel(handle: SavedStateHandle): DebtEntryViewModel = DebtEntryViewModel(
        savedStateHandle = handle,
        debtRepository = debtRepository,
        saveDebtEntryUseCase = SaveDebtEntryUseCase(debtRepository),
        getAllAccountsUseCase = GetAllAccountsUseCase(accountRepository),
        getCurrencyUseCase = GetCurrencyUseCase(currencyRepository),
        getFormattedAmountUseCase = GetFormattedAmountUseCase(currencyRepository),
        numberFormatRepository = numberFormatRepository,
        settingsRepository = settingsRepository,
        appComposeNavigator = navigator,
        analyticsRepository = analyticsRepository,
    )

    @Test
    fun paidBackShowsOpenBalanceAndQuickFillSavesPartialOrFullRepayment() = runTest {
        whenever(debtRepository.findPerson("p1")).thenReturn(person)
        val viewModel = buildViewModel(
            SavedStateHandle(
                mapOf(
                    ExpenseManagerArgsNames.PERSON_ID to "p1",
                    ExpenseManagerArgsNames.KIND to DebtEntryKind.PAID.name,
                ),
            ),
        )
        advanceUntilIdle()

        val state = viewModel.state.value
        assertThat(state.isLoaded).isTrue()
        assertThat(state.showNumberPad).isFalse()
        assertThat(state.kind).isEqualTo(DebtEntryKind.PAID)
        assertThat(state.fixedPersonName).isEqualTo("Rahul")
        assertThat(state.openBalanceMilli).isEqualTo(-5_000_000L)
        assertThat(state.openBalanceText).isEqualTo("₹5000")

        viewModel.processAction(DebtEntryAction.UseFullBalance)
        assertThat(viewModel.state.value.amount.value).isEqualTo("5000")

        viewModel.processAction(DebtEntryAction.Save)
        advanceUntilIdle()

        val captor = argumentCaptor<DebtEntry>()
        verify(debtRepository).addEntry(captor.capture())
        assertThat(captor.firstValue.kind).isEqualTo(DebtEntryKind.PAID)
        assertThat(captor.firstValue.amountMilli).isEqualTo(5_000_000L)
        assertThat(captor.firstValue.accountId).isEqualTo("a1")
        verify(navigator).popBackStack()
    }

    @Test
    fun settleUpPreselectsPaidBackWithFullBalance() = runTest {
        whenever(debtRepository.findPerson("p1")).thenReturn(person)
        whenever(debtRepository.getAllEntries()).thenReturn(entries)
        val viewModel = buildViewModel(
            SavedStateHandle(
                mapOf(
                    ExpenseManagerArgsNames.PERSON_ID to "p1",
                    ExpenseManagerArgsNames.SETTLE to true,
                ),
            ),
        )
        advanceUntilIdle()

        val state = viewModel.state.value
        assertThat(state.kind).isEqualTo(DebtEntryKind.PAID)
        assertThat(state.amount.value).isEqualTo("5000")
        assertThat(state.showNumberPad).isFalse()
    }

    @Test
    fun pickingExistingPersonPopulatesOpenBalance() = runTest {
        val viewModel = buildViewModel(
            SavedStateHandle(mapOf(ExpenseManagerArgsNames.KIND to DebtEntryKind.PAID.name)),
        )
        advanceUntilIdle()
        assertThat(viewModel.state.value.openBalanceMilli).isEqualTo(0L)

        viewModel.processAction(DebtEntryAction.PickPerson(person))
        assertThat(viewModel.state.value.openBalanceMilli).isEqualTo(-5_000_000L)
        assertThat(viewModel.state.value.openBalanceText).isEqualTo("₹5000")
    }
}
