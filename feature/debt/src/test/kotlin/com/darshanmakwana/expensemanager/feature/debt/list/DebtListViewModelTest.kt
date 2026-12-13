package com.darshanmakwana.expensemanager.feature.debt.list

import com.darshanmakwana.expensemanager.core.domain.usecase.debt.GetDebtBalancesUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.settings.currency.GetCurrencyUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.settings.currency.GetFormattedAmountUseCase
import com.darshanmakwana.expensemanager.core.model.Amount
import com.darshanmakwana.expensemanager.core.model.Currency
import com.darshanmakwana.expensemanager.core.model.DebtEntry
import com.darshanmakwana.expensemanager.core.model.DebtEntryKind
import com.darshanmakwana.expensemanager.core.model.DebtPerson
import com.darshanmakwana.expensemanager.core.navigation.AppComposeNavigator
import com.darshanmakwana.expensemanager.core.navigation.ExpenseManagerScreens
import com.darshanmakwana.expensemanager.core.repository.CurrencyRepository
import com.darshanmakwana.expensemanager.core.repository.DebtRepository
import com.darshanmakwana.expensemanager.core.testing.BaseCoroutineTest
import com.darshanmakwana.expensemanager.feature.debt.DebtStatus
import com.google.common.truth.Truth.assertThat
import kotlin.time.Instant
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

class DebtListViewModelTest : BaseCoroutineTest() {

    private val currency = Currency(name = "Indian Rupee", symbol = "₹", code = "INR")
    private val now = Instant.fromEpochMilliseconds(1_700_000_000_000L)

    private val debtRepository: DebtRepository = mock()
    private val currencyRepository: CurrencyRepository = mock()
    private val navigator: AppComposeNavigator = mock()

    private val people = listOf(
        DebtPerson("p1", "Rahul", now, now),
        DebtPerson("p2", "Anita", now, now),
        DebtPerson("p3", "Vikram", now, now),
        DebtPerson("p4", "Meera", now, now),
    )

    private val entries = listOf(
        DebtEntry("e1", "p1", DebtEntryKind.BORROWED, 5_000_000L, "a1", now, null, "", now, now),
        DebtEntry("e2", "p2", DebtEntryKind.LENT, 2_500_000L, "a1", now, null, "", now, now),
        DebtEntry("e3", "p3", DebtEntryKind.LENT, 1_000_000L, "a1", now, null, "", now, now),
        DebtEntry("e4", "p3", DebtEntryKind.RECEIVED, 1_000_000L, "a1", now, null, "", now, now),
        DebtEntry("e5", "p4", DebtEntryKind.BORROWED, 750_000L, "a1", now, null, "", now, now),
    )

    private lateinit var viewModel: DebtListViewModel

    override fun onCreate() {
        whenever(debtRepository.getPeople()).thenReturn(MutableStateFlow(people))
        whenever(debtRepository.getEntries()).thenReturn(MutableStateFlow(entries))
        whenever(currencyRepository.getSelectedCurrency()).thenReturn(MutableStateFlow(currency))
        whenever(currencyRepository.getFormattedCurrency(any())).thenAnswer { invocation ->
            val arg = invocation.getArgument<Amount>(0)
            arg.copy(amountString = "₹${arg.amount.toInt()}")
        }

        viewModel = DebtListViewModel(
            getDebtBalancesUseCase = GetDebtBalancesUseCase(debtRepository),
            getCurrencyUseCase = GetCurrencyUseCase(currencyRepository),
            getFormattedAmountUseCase = GetFormattedAmountUseCase(currencyRepository),
            appComposeNavigator = navigator,
        )
    }

    @Test
    fun filtersAndSearchesPeopleCleanly() = runTest {
        advanceUntilIdle()
        val initial = viewModel.state.value
        assertThat(initial.isLoaded).isTrue()
        assertThat(initial.hasAnyPeople).isTrue()
        assertThat(initial.showSearch).isTrue()
        assertThat(initial.toGet).isEqualTo("₹2500")
        assertThat(initial.toGive).isEqualTo("₹5750")
        assertThat(initial.people).hasSize(4)

        viewModel.processAction(DebtListAction.SetFilter(DebtListFilter.YOU_GIVE))
        advanceUntilIdle()
        assertThat(viewModel.state.value.people.map { it.name }).containsExactly("Rahul", "Meera")
        assertThat(viewModel.state.value.people.all { it.status == DebtStatus.YOU_OWE }).isTrue()

        viewModel.processAction(DebtListAction.SetFilter(DebtListFilter.YOU_GET))
        advanceUntilIdle()
        assertThat(viewModel.state.value.people.map { it.name }).containsExactly("Anita")

        viewModel.processAction(DebtListAction.SetFilter(DebtListFilter.SETTLED))
        advanceUntilIdle()
        assertThat(viewModel.state.value.people.map { it.name }).containsExactly("Vikram")

        viewModel.processAction(DebtListAction.ClearFilters)
        viewModel.processAction(DebtListAction.SetSearchQuery("rah"))
        advanceUntilIdle()
        assertThat(viewModel.state.value.people.map { it.name }).containsExactly("Rahul")
    }

    @Test
    fun addEntryPassesSelectedKind() {
        viewModel.processAction(DebtListAction.AddEntry(DebtEntryKind.BORROWED))
        verify(navigator).navigate(ExpenseManagerScreens.DebtEntry(kind = DebtEntryKind.BORROWED.name))
    }
}
