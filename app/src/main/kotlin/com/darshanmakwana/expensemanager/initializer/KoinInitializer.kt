package com.darshanmakwana.expensemanager.initializer

import android.content.Context
import androidx.startup.Initializer
import com.darshanmakwana.expensemanager.core.data.di.ActivityModule
import com.darshanmakwana.expensemanager.core.data.di.AppModule
import com.darshanmakwana.expensemanager.core.data.di.DispatcherModule
import com.darshanmakwana.expensemanager.core.data.di.RepositoryModule
import com.darshanmakwana.expensemanager.core.database.di.DatabaseModule
import com.darshanmakwana.expensemanager.core.datastore.di.DatastoreModule
import com.darshanmakwana.expensemanager.core.domain.usecase.di.UseCaseModule
import com.darshanmakwana.expensemanager.core.navigation.NavigationModule
import com.darshanmakwana.expensemanager.core.notification.NotificationModule
import com.darshanmakwana.expensemanager.di.AnalyticsModule
import com.darshanmakwana.expensemanager.di.ViewModelModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.KoinApplication
import org.koin.core.context.startKoin
import org.koin.core.module.Module

/** The app's Koin modules, in load order (also started by StoreFilesTest and AndroidKoinGraphTest). */
internal val appKoinModules: List<Module> = listOf(
    AppModule,
    ActivityModule,
    DispatcherModule,
    DatastoreModule,
    RepositoryModule,
    UseCaseModule,
    DatabaseModule,
    NavigationModule,
    ViewModelModule,
    NotificationModule,
    AnalyticsModule,
)

class KoinInitializer : Initializer<KoinApplication> {
    override fun create(context: Context): KoinApplication = startKoin {
        androidLogger()
        androidContext(context)
        modules(appKoinModules)
    }

    override fun dependencies(): List<Class<out Initializer<*>?>?> = emptyList()
}
