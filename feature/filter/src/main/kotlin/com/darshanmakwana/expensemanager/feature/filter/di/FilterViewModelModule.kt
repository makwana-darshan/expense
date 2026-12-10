package com.darshanmakwana.expensemanager.feature.filter.di

import com.darshanmakwana.expensemanager.feature.filter.FilterViewModel
import com.darshanmakwana.expensemanager.feature.filter.datefilter.DateFilterViewModel
import com.darshanmakwana.expensemanager.feature.filter.type.FilterTypeSelectionViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val FilterViewModelModule = module {
    viewModel {
        FilterViewModel(
            getSelectedTransactionTypesUseCase = get(),
            getSelectedAccountUseCase = get(),
            getSelectedCategoriesUseCase = get(),
            getDateRangeUseCase = get(),
            moveDateRangeBackwardUseCase = get(),
            moveDateRangeForwardUseCase = get(),
            analyticsRepository = get(),
            updateSelectedTransactionTypesUseCase = get(),
            updateSelectedCategoryUseCase = get(),
            updateSelectedAccountUseCase = get(),
        )
    }
    viewModel {
        DateFilterViewModel(
            getDateRangeUseCase = get(),
            getAllDateRangeUseCase = get(),
            saveDateRangeUseCase = get(),
            analyticsRepository = get(),
        )
    }
    viewModel {
        FilterTypeSelectionViewModel(
            getSelectedTransactionTypesUseCase = get(),
            getSelectedAccountUseCase = get(),
            getSelectedCategoriesUseCase = get(),
            getAllAccountsUseCase = get(),
            getAllCategoryUseCase = get(),
            updateSelectedTransactionTypesUseCase = get(),
            updateSelectedCategoryUseCase = get(),
            updateSelectedAccountUseCase = get(),
            analyticsRepository = get(),
        )
    }
}
