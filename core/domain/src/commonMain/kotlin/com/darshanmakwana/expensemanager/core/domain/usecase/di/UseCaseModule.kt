package com.darshanmakwana.expensemanager.core.domain.usecase.di

import com.darshanmakwana.expensemanager.core.domain.usecase.account.AccountUseCaseModule
import com.darshanmakwana.expensemanager.core.domain.usecase.budget.BudgetUseCaseModule
import com.darshanmakwana.expensemanager.core.domain.usecase.category.CategoryUseCaseModule
import com.darshanmakwana.expensemanager.core.domain.usecase.cloudsync.CloudSyncUseCaseModule
import com.darshanmakwana.expensemanager.core.domain.usecase.country.CountryUseCaseModule
import com.darshanmakwana.expensemanager.core.domain.usecase.debt.DebtUseCaseModule
import com.darshanmakwana.expensemanager.core.domain.usecase.recurring.RecurringUseCaseModule
import com.darshanmakwana.expensemanager.core.domain.usecase.settings.SettingsUseCaseModule
import com.darshanmakwana.expensemanager.core.domain.usecase.settings.filter.FilterUseCaseModule
import com.darshanmakwana.expensemanager.core.domain.usecase.transaction.TransactionUseCaseModule
import org.koin.dsl.module

val UseCaseModule = module {
    includes(
        AccountUseCaseModule,
        BudgetUseCaseModule,
        CategoryUseCaseModule,
        CloudSyncUseCaseModule,
        CountryUseCaseModule,
        SettingsUseCaseModule,
        TransactionUseCaseModule,
        RecurringUseCaseModule,
        FilterUseCaseModule,
        DebtUseCaseModule,
    )
}
