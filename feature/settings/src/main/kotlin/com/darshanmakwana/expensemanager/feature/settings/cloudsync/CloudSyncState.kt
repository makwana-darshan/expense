package com.darshanmakwana.expensemanager.feature.settings.cloudsync

import androidx.compose.runtime.Stable
import com.darshanmakwana.expensemanager.core.model.CloudSyncState

@Stable
data class CloudSyncUiState(
    val syncState: CloudSyncState = CloudSyncState(),
    val isAuthenticating: Boolean = false,
    val isSyncingManual: Boolean = false,
    val showEmailSheet: Boolean = false,
    val isSignUpMode: Boolean = false,
    val email: String = "",
    val password: String = "",
    val showPassword: Boolean = false,
    val showSignOutConfirm: Boolean = false,
    val inlineErrorMessage: String? = null,
)
