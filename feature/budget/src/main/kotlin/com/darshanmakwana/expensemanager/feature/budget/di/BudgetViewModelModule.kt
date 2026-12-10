package com.darshanmakwana.expensemanager.feature.budget.di

import com.darshanmakwana.expensemanager.feature.budget.create.BudgetCreateViewModel
import com.darshanmakwana.expensemanager.feature.budget.details.BudgetDetailViewModel
import com.darshanmakwana.expensemanager.feature.budget.list.BudgetListViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val BudgetViewModelModule = module {
    viewModel {
        BudgetCreateViewModel(
            savedStateHandle = get(),
            getCurrencyUseCase = get(),
            getDefaultCurrencyUseCase = get(),
            findBudgetByIdUseCase = get(),
            findAccountByIdUseCase = get(),
            findCategoryByIdUseCase = get(),
            addBudgetUseCase = get(),
            updateBudgetUseCase = get(),
            deleteBudgetUseCase = get(),
            appComposeNavigator = get(),
            numberFormatRepository = get(),
            analyticsRepository = get(),
        )
    }
    viewModel {
        BudgetDetailViewModel(
            savedStateHandle = get(),
            getBudgetDetailUseCase = get(),
            getCurrencyUseCase = get(),
            getFormattedAmountUseCase = get(),
            appComposeNavigator = get(),
        )
    }
    viewModel {
        BudgetListViewModel(
            getBudgetsUseCase = get(),
            appComposeNavigator = get(),
        )
    }
}
