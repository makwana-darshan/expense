package com.darshanmakwana.expensemanager.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.darshanmakwana.expensemanager.R
import com.darshanmakwana.expensemanager.core.model.LandingPage

enum class HomeScreenBottomBarItems(
    @StringRes val labelResourceID: Int,
    @DrawableRes val iconResourceID: Int,
) {
    Home(R.string.title_home, R.drawable.ic_home),
    Transaction(R.string.transaction, R.drawable.ic_transfer),
}

/** The tab for Settings → Defaults → "Open the app on". */
fun LandingPage.toBottomBarItem(): HomeScreenBottomBarItems = when (this) {
    LandingPage.HOME -> HomeScreenBottomBarItems.Home
    LandingPage.ANALYSIS -> HomeScreenBottomBarItems.Home
    LandingPage.TRANSACTIONS -> HomeScreenBottomBarItems.Transaction
    LandingPage.CATEGORIES -> HomeScreenBottomBarItems.Home
}
