package com.darshanmakwana.expensemanager.feature.filter

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.darshanmakwana.expensemanager.core.common.utils.DateRangeText
import com.darshanmakwana.expensemanager.core.domain.usecase.settings.filter.account.GetSelectedAccountUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.settings.filter.account.UpdateSelectedAccountUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.settings.filter.category.GetSelectedCategoriesUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.settings.filter.category.UpdateSelectedCategoryUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.settings.filter.daterange.GetDateRangeUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.settings.filter.daterange.MoveDateRangeBackwardUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.settings.filter.daterange.MoveDateRangeForwardUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.settings.filter.transactiontype.GetSelectedTransactionTypesUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.settings.filter.transactiontype.UpdateSelectedTransactionTypesUseCase
import com.darshanmakwana.expensemanager.core.model.AccountUiModel
import com.darshanmakwana.expensemanager.core.model.Amount
import com.darshanmakwana.expensemanager.core.model.Category
import com.darshanmakwana.expensemanager.core.model.DateRangeType
import com.darshanmakwana.expensemanager.core.model.TransactionType
import com.darshanmakwana.expensemanager.core.model.toAccountUiModel
import com.darshanmakwana.expensemanager.core.repository.AnalyticsEvents
import com.darshanmakwana.expensemanager.core.repository.AnalyticsParams
import com.darshanmakwana.expensemanager.core.repository.AnalyticsRepository
import com.darshanmakwana.expensemanager.feature.filter.type.addOrRemove
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class FilterViewModel(
    getSelectedTransactionTypesUseCase: GetSelectedTransactionTypesUseCase,
    getSelectedAccountUseCase: GetSelectedAccountUseCase,
    getSelectedCategoriesUseCase: GetSelectedCategoriesUseCase,
    getDateRangeUseCase: GetDateRangeUseCase,
    private val moveDateRangeBackwardUseCase: MoveDateRangeBackwardUseCase,
    private val moveDateRangeForwardUseCase: MoveDateRangeForwardUseCase,
    private val analyticsRepository: AnalyticsRepository,
    private val updateSelectedTransactionTypesUseCase: UpdateSelectedTransactionTypesUseCase,
    private val updateSelectedCategoryUseCase: UpdateSelectedCategoryUseCase,
    private val updateSelectedAccountUseCase: UpdateSelectedAccountUseCase,
) : ViewModel() {

    private val _filterState = MutableStateFlow(
        FilterState(
            date = "",
            dateRangeType = DateRangeType.THIS_MONTH,
            selectedTransactionTypes = emptyList(),
            selectedAccounts = emptyList(),
            selectedCategories = emptyList(),
            showBackward = true,
            showForward = true,
            showDateFilter = false,
            showTypeFilter = false,
        ),
    )
    val filterState = _filterState.asStateFlow()

    init {
        getSelectedTransactionTypesUseCase.invoke().onEach { types ->
            _filterState.update {
                it.copy(
                    selectedTransactionTypes = types,
                )
            }
        }.launchIn(viewModelScope)

        getSelectedAccountUseCase.invoke().onEach { accounts ->
            _filterState.update {
                it.copy(
                    selectedAccounts = accounts?.map { account ->
                        account.toAccountUiModel(Amount(amount = account.amount))
                    } ?: emptyList(),
                )
            }
        }.launchIn(viewModelScope)

        getSelectedCategoriesUseCase.invoke().onEach { categories ->
            if (categories.isNotEmpty()) {
                updateSelectedCategoryUseCase.invoke(emptyList())
            }
            _filterState.update {
                it.copy(selectedCategories = emptyList())
            }
        }.launchIn(viewModelScope)

        getDateRangeUseCase.invoke().onEach {
            val dateRangeType = it.type

            // "" for all time: the screen shows the name then (it needs a Context).
            val date = DateRangeText.description(it)
            var showForward = false
            var showBackward = false

            when (it.type) {
                DateRangeType.TODAY,
                DateRangeType.THIS_WEEK,
                DateRangeType.THIS_MONTH,
                DateRangeType.THIS_YEAR,
                -> {
                    showForward = true
                    showBackward = true
                }

                DateRangeType.ALL,
                DateRangeType.CUSTOM,
                -> {
                    showForward = false
                    showBackward = false
                }
            }

            _filterState.update { state ->
                state.copy(
                    showForward = showForward,
                    showBackward = showBackward,
                    dateRangeType = dateRangeType,
                    date = date,
                )
            }
        }.launchIn(viewModelScope)
    }

    private fun moveDateRangeForward() {
        viewModelScope.launch {
            moveDateRangeForwardUseCase.invoke(_filterState.value.dateRangeType)
        }
    }

    private fun moveDateRangeBackward() {
        viewModelScope.launch {
            moveDateRangeBackwardUseCase.invoke(_filterState.value.dateRangeType)
        }
    }

    private fun removeTransaction(transactionType: TransactionType) {
        viewModelScope.launch {
            updateSelectedTransactionTypesUseCase.invoke(
                _filterState.value.selectedTransactionTypes.addOrRemove(transactionType),
            )
        }
    }

    private fun removeAccount(accountUiModel: AccountUiModel) {
        viewModelScope.launch {
            updateSelectedAccountUseCase.invoke(
                _filterState.value.selectedAccounts.addOrRemove(accountUiModel).map { it.id },
            )
        }
    }

    private fun removeCategory(category: Category) {
        viewModelScope.launch {
            updateSelectedCategoryUseCase.invoke(
                _filterState.value.selectedCategories.addOrRemove(category).map { it.id },
            )
        }
    }

    /** The < / > arrows next to the period: which way, and in which kind of period. */
    private fun logPeriodMoved(direction: String) {
        analyticsRepository.logEvent(
            AnalyticsEvents.DATE_RANGE_MOVED,
            mapOf(
                AnalyticsParams.METHOD to direction,
                AnalyticsParams.TYPE to _filterState.value.dateRangeType.name.lowercase(),
            ),
        )
    }

    fun processAction(action: FilterAction) {
        when (action) {
            FilterAction.MoveDateBackward -> {
                logPeriodMoved(MOVED_BACK)
                moveDateRangeBackward()
            }

            FilterAction.MoveDateForward -> {
                logPeriodMoved(MOVED_FORWARD)
                moveDateRangeForward()
            }

            is FilterAction.RemoveAccount -> removeAccount(action.account)

            is FilterAction.RemoveCategory -> removeCategory(action.category)

            is FilterAction.RemoveTransactionType -> removeTransaction(action.transactionType)

            FilterAction.ShowDateFilter -> {
                _filterState.update { it.copy(showDateFilter = true) }
            }

            FilterAction.DismissDateFilter -> {
                _filterState.update { it.copy(showDateFilter = false) }
            }

            FilterAction.ShowTypeFilter -> {
                _filterState.update { it.copy(showTypeFilter = true) }
            }

            FilterAction.DismissTypeFilter -> {
                _filterState.update { it.copy(showTypeFilter = false) }
            }
        }
    }
}

private const val MOVED_BACK = "back"
private const val MOVED_FORWARD = "forward"
