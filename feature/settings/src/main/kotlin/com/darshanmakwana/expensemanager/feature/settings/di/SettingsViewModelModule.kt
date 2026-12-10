package com.darshanmakwana.expensemanager.feature.settings.di

import com.darshanmakwana.expensemanager.feature.settings.SettingsViewModel
import com.darshanmakwana.expensemanager.feature.settings.advanced.AdvancedSettingsViewModel
import com.darshanmakwana.expensemanager.feature.settings.autobackup.AutoBackupViewModel
import com.darshanmakwana.expensemanager.feature.settings.cloudsync.CloudSyncViewModel
import com.darshanmakwana.expensemanager.feature.settings.restore.RestoreViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val SettingsViewModelModule = module {
    viewModel {
        SettingsViewModel(
            getDefaultCurrencyUseCase = get(),
            getCurrencyUseCase = get(),
            getCurrentThemeUseCase = get(),
            getCurrentLocaleUseCase = get(),
            settingsRepository = get(),
            dateTimeFormatSettingRepository = get(),
            appComposeNavigator = get(),
            analyticsRepository = get(),
            // Only bound in debug builds.
            demoDataRepository = getOrNull(),
            observeCloudSyncStateUseCase = get(),
        )
    }
    viewModel {
        AutoBackupViewModel(
            autoBackupRepository = get(),
            autoBackupScheduler = get(),
            cloudBackupRepository = get(),
            appComposeNavigator = get(),
            analyticsRepository = get(),
        )
    }
    viewModel {
        CloudSyncViewModel(
            observeCloudSyncStateUseCase = get(),
            signInWithGoogleCloudSyncUseCase = get(),
            signInWithEmailCloudSyncUseCase = get(),
            signUpWithEmailCloudSyncUseCase = get(),
            signOutCloudSyncUseCase = get(),
            triggerCloudSyncUseCase = get(),
            setAutoSyncEnabledUseCase = get(),
            appComposeNavigator = get(),
            analyticsRepository = get(),
        )
    }
    viewModel {
        RestoreViewModel(
            autoBackupRepository = get(),
            backupRepository = get(),
            appComposeNavigator = get(),
            analyticsRepository = get(),
        )
    }
    viewModel {
        AdvancedSettingsViewModel(
            getAllAccountsUseCase = get(),
            getAllCategoryUseCase = get(),
            appComposeNavigator = get(),
            settingsRepository = get(),
            analyticsRepository = get(),
        )
    }
}
