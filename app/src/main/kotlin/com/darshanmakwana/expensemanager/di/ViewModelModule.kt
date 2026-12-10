package com.darshanmakwana.expensemanager.di

import com.darshanmakwana.expensemanager.MainViewModel
import com.darshanmakwana.expensemanager.core.designsystem.components.CommonViewModelModule
import com.darshanmakwana.expensemanager.core.settings.di.CoreSettingsModule
import com.darshanmakwana.expensemanager.feature.about.di.AboutViewModelModule
import com.darshanmakwana.expensemanager.feature.account.di.AccountViewModelModule
import com.darshanmakwana.expensemanager.feature.analysis.di.AnalysisViewModelModule
import com.darshanmakwana.expensemanager.feature.budget.di.BudgetViewModelModule
import com.darshanmakwana.expensemanager.feature.country.di.CountryViewModelModule
import com.darshanmakwana.expensemanager.feature.currency.di.CurrencyViewModelModule
import com.darshanmakwana.expensemanager.feature.dashboard.di.DashboardViewModelModule
import com.darshanmakwana.expensemanager.feature.debt.di.DebtViewModelModule
import com.darshanmakwana.expensemanager.feature.export.di.ExportViewModelModule
import com.darshanmakwana.expensemanager.feature.filter.di.FilterViewModelModule
import com.darshanmakwana.expensemanager.feature.language.di.LanguageViewModelModule
import com.darshanmakwana.expensemanager.feature.reminder.di.ReminderViewModelModule
import com.darshanmakwana.expensemanager.feature.settings.di.SettingsViewModelModule
import com.darshanmakwana.expensemanager.feature.theme.di.ThemeViewModelModule
import com.darshanmakwana.expensemanager.feature.transaction.di.TransactionViewModelModule
import com.darshanmakwana.expensemanager.ui.HomeViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val MainViewModelModule = module {
    viewModel {
        MainViewModel(
            getCurrentThemeUseCase = get(),
            getOnboardingStatusUseCase = get(),
            setOnboardingStatusUseCase = get(),
            preselectCountryCurrencyUseCase = get(),
            settingsRepository = get(),
            analyticsRepository = get(),
            syncCloudOnAppOpenUseCase = get(),
        )
    }
    viewModel {
        HomeViewModel(
            updateReminderStatusUseCase = get(),
            notificationScheduler = get(),
            analyticsRepository = get(),
            reminderTimeRepository = get(),
            feedbackRepository = get(),
            appComposeNavigator = get(),
            settingsRepository = get(),
        )
    }
}

val ViewModelModule = module {
    includes(
        MainViewModelModule,
        AccountViewModelModule,
        AnalysisViewModelModule,
        BudgetViewModelModule,
        DebtViewModelModule,
        DashboardViewModelModule,
        TransactionViewModelModule,
        SettingsViewModelModule,
        ThemeViewModelModule,
        LanguageViewModelModule,
        ExportViewModelModule,
        ReminderViewModelModule,
        CurrencyViewModelModule,
        AboutViewModelModule,
        FilterViewModelModule,
        CountryViewModelModule,
        CommonViewModelModule,
        CoreSettingsModule,
    )
}
