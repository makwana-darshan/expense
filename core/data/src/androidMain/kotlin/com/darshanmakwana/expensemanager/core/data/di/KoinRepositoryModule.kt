package com.darshanmakwana.expensemanager.core.data.di

import com.darshanmakwana.expensemanager.core.data.repository.AnalyticsRepositoryImpl
import com.darshanmakwana.expensemanager.core.data.repository.AutoBackupRepositoryImpl
import com.darshanmakwana.expensemanager.core.data.repository.BackupRepositoryImpl
import com.darshanmakwana.expensemanager.core.data.repository.CalendarWeeksRepositoryImpl
import com.darshanmakwana.expensemanager.core.data.repository.CloudBackupRepositoryImpl
import com.darshanmakwana.expensemanager.core.data.repository.CloudSyncRepositoryImpl
import com.darshanmakwana.expensemanager.core.data.repository.CountryRepositoryImpl
import com.darshanmakwana.expensemanager.core.data.repository.DevicePropertyRepositoryImpl
import com.darshanmakwana.expensemanager.core.data.repository.ExportRepositoryImpl
import com.darshanmakwana.expensemanager.core.data.repository.FeedbackRepositoryImpl
import com.darshanmakwana.expensemanager.core.data.repository.FirebaseSettingsRepositoryImpl
import com.darshanmakwana.expensemanager.core.data.repository.ImageStorageRepositoryImpl
import com.darshanmakwana.expensemanager.core.data.repository.LocaleRepositoryImpl
import com.darshanmakwana.expensemanager.core.data.repository.ShareRepositoryImpl
import com.darshanmakwana.expensemanager.core.data.repository.SharedReceiptRepositoryImpl
import com.darshanmakwana.expensemanager.core.data.repository.ThemeRepositoryImpl
import com.darshanmakwana.expensemanager.core.data.repository.VersionCheckerRepositoryImpl
import com.darshanmakwana.expensemanager.core.data.repository.androidWeekRules
import com.darshanmakwana.expensemanager.core.data.repository.export.CsvExportStrategy
import com.darshanmakwana.expensemanager.core.data.repository.export.PdfExportStrategy
import com.darshanmakwana.expensemanager.core.data.utils.convertFileToString
import com.darshanmakwana.expensemanager.core.repository.AnalyticsRepository
import com.darshanmakwana.expensemanager.core.repository.AutoBackupRepository
import com.darshanmakwana.expensemanager.core.repository.BackupRepository
import com.darshanmakwana.expensemanager.core.repository.CalendarWeeksRepository
import com.darshanmakwana.expensemanager.core.repository.CloudBackupRepository
import com.darshanmakwana.expensemanager.core.repository.CloudSyncChangeObserver
import com.darshanmakwana.expensemanager.core.repository.CloudSyncRepository
import com.darshanmakwana.expensemanager.core.repository.CountryRepository
import com.darshanmakwana.expensemanager.core.repository.DevicePropertyRepository
import com.darshanmakwana.expensemanager.core.repository.ExportRepository
import com.darshanmakwana.expensemanager.core.repository.FeedbackRepository
import com.darshanmakwana.expensemanager.core.repository.FirebaseSettingsRepository
import com.darshanmakwana.expensemanager.core.repository.ImageStorageRepository
import com.darshanmakwana.expensemanager.core.repository.LocaleRepository
import com.darshanmakwana.expensemanager.core.repository.ShareRepository
import com.darshanmakwana.expensemanager.core.repository.SharedReceiptRepository
import com.darshanmakwana.expensemanager.core.repository.ThemeRepository
import com.darshanmakwana.expensemanager.core.repository.VersionCheckerRepository
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val RepositoryModule = module {
    // The repositories shared with iOS (OpenSpec change wire-koin-for-ios); the rest are Android.
    includes(SharedRepositoryModule)

    single<CalendarWeeksRepository> { CalendarWeeksRepositoryImpl(rules = { androidWeekRules() }) }
    single<BackupRepository> {
        BackupRepositoryImpl(
            context = androidContext(),
            database = get(),
            dispatchers = get(),
        )
    }
    single<CloudBackupRepository> {
        CloudBackupRepositoryImpl(
            context = androidContext(),
            backupRepository = get(),
            dispatchers = get(),
        )
    }
    single {
        CloudSyncRepositoryImpl(
            firebaseAuth = get(),
            firestore = get(),
            cloudSyncDataStore = get(),
            accountDao = get(),
            categoryDao = get(),
            transactionDao = get(),
            budgetDao = get(),
            recurringTransactionDao = get(),
            debtDao = get(),
            dispatchers = get(),
        )
    }
    single<CloudSyncRepository> { get<CloudSyncRepositoryImpl>() }
    single<CloudSyncChangeObserver> { get<CloudSyncRepositoryImpl>() }
    single<AutoBackupRepository> {
        AutoBackupRepositoryImpl(
            context = androidContext(),
            dataStore = get(),
            backupRepository = get(),
            dispatchers = get(),
        )
    }
    single<ThemeRepository> {
        ThemeRepositoryImpl(
            dataStore = get(),
            versionCheckerRepository = get(),
            dispatchers = get(),
        )
    }
    single<LocaleRepository> {
        LocaleRepositoryImpl(
            dataStore = get(),
            dispatchers = get(),
        )
    }
    single<AnalyticsRepository> {
        AnalyticsRepositoryImpl(
            firebaseAnalytics = get(),
        )
    }
    single<CountryRepository> {
        val context = androidContext()
        CountryRepositoryImpl(
            json = get(),
            dispatchers = get(),
            readJson = { context.convertFileToString(fileName = "countries.json") },
        )
    }
    single<DevicePropertyRepository> { DevicePropertyRepositoryImpl(androidContext()) }
    single<FeedbackRepository> {
        FeedbackRepositoryImpl(
            context = androidContext(),
            feedbackDataStore = get(),
            firebaseCrashlytics = get(),
        )
    }
    single<FirebaseSettingsRepository> { FirebaseSettingsRepositoryImpl(firebaseRemoteConfig = get()) }
    single<ImageStorageRepository> { ImageStorageRepositoryImpl(context = androidContext()) }
    single<SharedReceiptRepository> { SharedReceiptRepositoryImpl() }
    single<VersionCheckerRepository> { VersionCheckerRepositoryImpl() }

    single<ExportRepository> {
        ExportRepositoryImpl(
            dispatchers = get(),
            strategies = listOf(
                CsvExportStrategy(context = androidContext()),
                PdfExportStrategy(context = androidContext()),
            ),
        )
    }
    single<ShareRepository> {
        ShareRepositoryImpl(
            context = androidContext(),
            firebaseSettingsRepository = get(),
        )
    }
}
