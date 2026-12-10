package com.darshanmakwana.expensemanager.core.data.di

import com.darshanmakwana.expensemanager.core.data.repository.AccountRepositoryImpl
import com.darshanmakwana.expensemanager.core.data.repository.BudgetRepositoryImpl
import com.darshanmakwana.expensemanager.core.data.repository.CategoryRepositoryImpl
import com.darshanmakwana.expensemanager.core.data.repository.CurrencyRepositoryImpl
import com.darshanmakwana.expensemanager.core.data.repository.DateRangeFilterRepositoryImpl
import com.darshanmakwana.expensemanager.core.data.repository.DebtRepositoryImpl
import com.darshanmakwana.expensemanager.core.data.repository.OnboardingRepositoryImpl
import com.darshanmakwana.expensemanager.core.data.repository.RecurringTransactionRepositoryImpl
import com.darshanmakwana.expensemanager.core.data.repository.ReminderTimeRepositoryImpl
import com.darshanmakwana.expensemanager.core.data.repository.SettingsRepositoryImpl
import com.darshanmakwana.expensemanager.core.data.repository.TransactionListFilterRepositoryImpl
import com.darshanmakwana.expensemanager.core.data.repository.TransactionRepositoryImpl
import com.darshanmakwana.expensemanager.core.repository.AccountRepository
import com.darshanmakwana.expensemanager.core.repository.BudgetRepository
import com.darshanmakwana.expensemanager.core.repository.CategoryRepository
import com.darshanmakwana.expensemanager.core.repository.CloudSyncChangeObserver
import com.darshanmakwana.expensemanager.core.repository.CurrencyRepository
import com.darshanmakwana.expensemanager.core.repository.DateRangeFilterRepository
import com.darshanmakwana.expensemanager.core.repository.DebtRepository
import com.darshanmakwana.expensemanager.core.repository.NoOpCloudSyncChangeObserver
import com.darshanmakwana.expensemanager.core.repository.OnboardingRepository
import com.darshanmakwana.expensemanager.core.repository.RecurringTransactionRepository
import com.darshanmakwana.expensemanager.core.repository.ReminderTimeRepository
import com.darshanmakwana.expensemanager.core.repository.SettingsRepository
import com.darshanmakwana.expensemanager.core.repository.TransactionListFilterRepository
import com.darshanmakwana.expensemanager.core.repository.TransactionRepository
import org.koin.dsl.module

/**
 * The repositories whose code is shared (OpenSpec change wire-koin-for-ios): Android's
 * RepositoryModule includes this module, and so does the iOS graph in :shared.
 */
val SharedRepositoryModule = module {
    single<DateRangeFilterRepository> {
        DateRangeFilterRepositoryImpl(
            dataStore = get(),
            dispatcher = get(),
        )
    }
    single<DebtRepository> {
        DebtRepositoryImpl(
            dao = get(),
            dispatchers = get(),
            cloudSyncObserver = getOrNull<CloudSyncChangeObserver>() ?: NoOpCloudSyncChangeObserver,
        )
    }
    single<RecurringTransactionRepository> {
        RecurringTransactionRepositoryImpl(
            dao = get(),
            dispatchers = get(),
            cloudSyncObserver = getOrNull<CloudSyncChangeObserver>() ?: NoOpCloudSyncChangeObserver,
        )
    }
    single<CurrencyRepository> {
        CurrencyRepositoryImpl(
            dispatchers = get(),
            dataStore = get(),
            numberFormatRepository = get(),
        )
    }
    single<AccountRepository> {
        AccountRepositoryImpl(
            accountDao = get(),
            dispatchers = get(),
            cloudSyncObserver = getOrNull<CloudSyncChangeObserver>() ?: NoOpCloudSyncChangeObserver,
        )
    }
    single<BudgetRepository> {
        BudgetRepositoryImpl(
            budgetDao = get(),
            dispatchers = get(),
            cloudSyncObserver = getOrNull<CloudSyncChangeObserver>() ?: NoOpCloudSyncChangeObserver,
        )
    }
    single<ReminderTimeRepository> {
        ReminderTimeRepositoryImpl(
            dataStore = get(),
            deviceLocalDataStore = get(),
            dispatchers = get(),
        )
    }
    single<OnboardingRepository> { OnboardingRepositoryImpl(dataStore = get(), dispatchers = get()) }
    single<SettingsRepository> {
        SettingsRepositoryImpl(
            dataStore = get(),
            dispatchers = get(),
        )
    }
    single<TransactionListFilterRepository> {
        TransactionListFilterRepositoryImpl(
            dataStore = get(),
            dispatchers = get(),
        )
    }
    single<TransactionRepository> {
        TransactionRepositoryImpl(
            transactionDao = get(),
            accountDao = get(),
            categoryDao = get(),
            dispatchers = get(),
            cloudSyncObserver = getOrNull<CloudSyncChangeObserver>() ?: NoOpCloudSyncChangeObserver,
        )
    }
    single<CategoryRepository> {
        CategoryRepositoryImpl(
            categoryDao = get(),
            dispatchers = get(),
            cloudSyncObserver = getOrNull<CloudSyncChangeObserver>() ?: NoOpCloudSyncChangeObserver,
        )
    }
}
