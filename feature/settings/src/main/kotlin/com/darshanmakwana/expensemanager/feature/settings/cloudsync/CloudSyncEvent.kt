package com.darshanmakwana.expensemanager.feature.settings.cloudsync

import androidx.annotation.StringRes

sealed class CloudSyncEvent {
    data object LaunchGoogleSignIn : CloudSyncEvent()
    data class ShowMessageRes(@StringRes val messageResId: Int) : CloudSyncEvent()
    data class ShowMessageText(val message: String) : CloudSyncEvent()
}
