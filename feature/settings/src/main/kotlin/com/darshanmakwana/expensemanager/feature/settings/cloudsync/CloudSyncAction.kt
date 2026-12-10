package com.darshanmakwana.expensemanager.feature.settings.cloudsync

sealed class CloudSyncAction {
    data object ClosePage : CloudSyncAction()

    data object StartGoogleSignIn : CloudSyncAction()
    data class GoogleIdTokenReceived(val idToken: String) : CloudSyncAction()
    data class GoogleSignInFailed(val message: String?) : CloudSyncAction()
    data object GoogleNoCredential : CloudSyncAction()
    data object GoogleSignInCancelled : CloudSyncAction()

    data class OpenEmailSheet(val signUp: Boolean = false) : CloudSyncAction()
    data object DismissEmailSheet : CloudSyncAction()
    data object ToggleEmailMode : CloudSyncAction()
    data class UpdateEmail(val value: String) : CloudSyncAction()
    data class UpdatePassword(val value: String) : CloudSyncAction()
    data object TogglePasswordVisibility : CloudSyncAction()
    data object SubmitEmailAuth : CloudSyncAction()

    data object SyncNow : CloudSyncAction()
    data class ToggleAutoSync(val enabled: Boolean) : CloudSyncAction()

    data object RequestSignOut : CloudSyncAction()
    data object ConfirmSignOut : CloudSyncAction()
    data object DismissSignOut : CloudSyncAction()
}
