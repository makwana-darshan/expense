package com.darshanmakwana.expensemanager.feature.reminder.di

import com.darshanmakwana.expensemanager.feature.reminder.ReminderViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val ReminderViewModelModule = module {
    viewModel {
        ReminderViewModel(
            getReminderTimeUseCase = get(),
            getReminderStatusUseCase = get(),
            updateReminderStatusUseCase = get(),
            notificationScheduler = get(),
            appComposeNavigator = get(),
            saveReminderTimeUseCase = get(),
            versionCheckerRepository = get(),
            reminderTimeRepository = get(),
            analyticsRepository = get(),
        )
    }
}
