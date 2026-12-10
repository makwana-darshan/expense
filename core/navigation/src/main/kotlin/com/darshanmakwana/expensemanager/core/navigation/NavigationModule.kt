package com.darshanmakwana.expensemanager.core.navigation

import org.koin.dsl.module

val NavigationModule = module {
    single<AppComposeNavigator> { ExpenseManagerComposeNavigator() }
}
