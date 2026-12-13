package com.darshanmakwana.expensemanager.feature.debt.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.darshanmakwana.expensemanager.core.domain.usecase.debt.DebtLedger
import com.darshanmakwana.expensemanager.core.domain.usecase.debt.GetDebtBalancesUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.settings.currency.GetCurrencyUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.settings.currency.GetFormattedAmountUseCase
import com.darshanmakwana.expensemanager.core.model.DebtEntryKind
import com.darshanmakwana.expensemanager.core.model.milliToDouble
import com.darshanmakwana.expensemanager.core.navigation.AppComposeNavigator
import com.darshanmakwana.expensemanager.core.navigation.ExpenseManagerScreens
import com.darshanmakwana.expensemanager.feature.debt.DebtStatus
import com.darshanmakwana.expensemanager.feature.debt.debtStatusOf
import com.darshanmakwana.expensemanager.feature.debt.isOverdue
import kotlin.math.abs
import kotlin.time.Instant
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update

enum class DebtListFilter {
    ALL,
    YOU_GET,
    YOU_GIVE,
    SETTLED,
}

data class DebtPersonRow(
    val id: String,
    val name: String,
    val status: DebtStatus,
    /** The open balance, formatted without a sign (the status says which way). */
    val amount: String,
    val dueDate: Instant?,
    val isOverdue: Boolean,
)

data class DebtListState(
    val isLoaded: Boolean = false,
    val toGet: String = "",
    val toGive: String = "",
    val hasAnyPeople: Boolean = false,
    val showSearch: Boolean = false,
    val filter: DebtListFilter = DebtListFilter.ALL,
    val searchQuery: String = "",
    val people: List<DebtPersonRow> = emptyList(),
)

sealed class DebtListAction {
    data object ClosePage : DebtListAction()
    data class OpenPerson(val id: String) : DebtListAction()
    data class AddEntry(val kind: DebtEntryKind) : DebtListAction()
    data class SetFilter(val filter: DebtListFilter) : DebtListAction()
    data class SetSearchQuery(val query: String) : DebtListAction()
    data object ClearFilters : DebtListAction()
}

/** People & debts: everyone with their open balance, plus what the user gets / gives in total. */
class DebtListViewModel(
    getDebtBalancesUseCase: GetDebtBalancesUseCase,
    getCurrencyUseCase: GetCurrencyUseCase,
    private val getFormattedAmountUseCase: GetFormattedAmountUseCase,
    private val appComposeNavigator: AppComposeNavigator,
) : ViewModel() {

    private val filter = MutableStateFlow(DebtListFilter.ALL)
    private val searchQuery = MutableStateFlow("")

    private val _state = MutableStateFlow(DebtListState())
    val state = _state.asStateFlow()

    init {
        combine(
            getDebtBalancesUseCase(),
            getCurrencyUseCase(),
            filter,
            searchQuery,
        ) { balances, currency, activeFilter, query ->
            fun format(milli: Long): String = getFormattedAmountUseCase(abs(milli).milliToDouble(), currency).amountString.orEmpty()
            val totals = DebtLedger.totals(balances)
            val allRows = balances.map { balance ->
                DebtPersonRow(
                    id = balance.person.id,
                    name = balance.person.name,
                    status = debtStatusOf(balance.balanceMilli),
                    amount = format(balance.balanceMilli),
                    dueDate = balance.dueDate,
                    isOverdue = isOverdue(balance.dueDate),
                )
            }
            val trimmed = query.trim()
            val visibleRows = allRows.filter { row ->
                val matchesFilter = when (activeFilter) {
                    DebtListFilter.ALL -> true
                    DebtListFilter.YOU_GET -> row.status == DebtStatus.OWES_YOU
                    DebtListFilter.YOU_GIVE -> row.status == DebtStatus.YOU_OWE
                    DebtListFilter.SETTLED -> row.status == DebtStatus.SETTLED
                }
                val matchesQuery = trimmed.isEmpty() || row.name.contains(trimmed, ignoreCase = true)
                matchesFilter && matchesQuery
            }
            DebtListState(
                isLoaded = true,
                toGet = format(totals.toGetMilli),
                toGive = format(totals.toGiveMilli),
                hasAnyPeople = allRows.isNotEmpty(),
                showSearch = allRows.size >= SEARCH_THRESHOLD,
                filter = activeFilter,
                searchQuery = query,
                people = visibleRows,
            )
        }.onEach { newState -> _state.update { newState } }
            .launchIn(viewModelScope)
    }

    fun processAction(action: DebtListAction) {
        when (action) {
            DebtListAction.ClosePage -> appComposeNavigator.popBackStack()

            is DebtListAction.OpenPerson -> appComposeNavigator.navigate(ExpenseManagerScreens.DebtPerson(action.id))

            is DebtListAction.AddEntry -> appComposeNavigator.navigate(
                ExpenseManagerScreens.DebtEntry(kind = action.kind.name),
            )

            is DebtListAction.SetFilter -> filter.value = action.filter

            is DebtListAction.SetSearchQuery -> searchQuery.value = action.query

            DebtListAction.ClearFilters -> {
                filter.value = DebtListFilter.ALL
                searchQuery.value = ""
            }
        }
    }

    private companion object {
        const val SEARCH_THRESHOLD = 4
    }
}
