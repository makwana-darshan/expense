package com.darshanmakwana.expensemanager.feature.settings.cloudsync

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.darshanmakwana.expensemanager.core.domain.usecase.cloudsync.ObserveCloudSyncStateUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.cloudsync.SetAutoSyncEnabledUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.cloudsync.SignInWithEmailCloudSyncUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.cloudsync.SignInWithGoogleCloudSyncUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.cloudsync.SignOutCloudSyncUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.cloudsync.SignUpWithEmailCloudSyncUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.cloudsync.TriggerCloudSyncUseCase
import com.darshanmakwana.expensemanager.core.model.Resource
import com.darshanmakwana.expensemanager.core.navigation.AppComposeNavigator
import com.darshanmakwana.expensemanager.core.repository.AnalyticsRepository
import com.darshanmakwana.expensemanager.core.repository.logSettingChanged
import com.darshanmakwana.expensemanager.feature.settings.R
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CloudSyncViewModel(
    observeCloudSyncStateUseCase: ObserveCloudSyncStateUseCase,
    private val signInWithGoogleCloudSyncUseCase: SignInWithGoogleCloudSyncUseCase,
    private val signInWithEmailCloudSyncUseCase: SignInWithEmailCloudSyncUseCase,
    private val signUpWithEmailCloudSyncUseCase: SignUpWithEmailCloudSyncUseCase,
    private val signOutCloudSyncUseCase: SignOutCloudSyncUseCase,
    private val triggerCloudSyncUseCase: TriggerCloudSyncUseCase,
    private val setAutoSyncEnabledUseCase: SetAutoSyncEnabledUseCase,
    private val appComposeNavigator: AppComposeNavigator,
    private val analyticsRepository: AnalyticsRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(CloudSyncUiState())
    val state = _state.asStateFlow()

    private val _event = Channel<CloudSyncEvent>()
    val event = _event.receiveAsFlow()

    init {
        observeCloudSyncStateUseCase()
            .onEach { syncState -> _state.update { it.copy(syncState = syncState) } }
            .launchIn(viewModelScope)
    }

    fun processAction(action: CloudSyncAction) {
        when (action) {
            CloudSyncAction.ClosePage -> appComposeNavigator.popBackStack()

            CloudSyncAction.StartGoogleSignIn -> {
                if (_state.value.isAuthenticating) return
                _state.update { it.copy(isAuthenticating = true, inlineErrorMessage = null) }
                viewModelScope.launch { _event.send(CloudSyncEvent.LaunchGoogleSignIn) }
            }

            is CloudSyncAction.GoogleIdTokenReceived -> completeGoogleSignIn(action.idToken)

            is CloudSyncAction.GoogleSignInFailed -> {
                _state.update { it.copy(isAuthenticating = false) }
                viewModelScope.launch {
                    val msg = action.message?.takeIf { it.isNotBlank() }
                    if (msg != null) {
                        _event.send(CloudSyncEvent.ShowMessageText(msg))
                    } else {
                        _event.send(CloudSyncEvent.ShowMessageRes(R.string.cloud_sync_google_failed))
                    }
                }
            }

            CloudSyncAction.GoogleNoCredential -> {
                _state.update { it.copy(isAuthenticating = false) }
                viewModelScope.launch {
                    _event.send(CloudSyncEvent.ShowMessageRes(R.string.cloud_sync_no_google_account))
                }
            }

            CloudSyncAction.GoogleSignInCancelled -> {
                _state.update { it.copy(isAuthenticating = false) }
            }

            is CloudSyncAction.OpenEmailSheet -> {
                _state.update {
                    it.copy(
                        showEmailSheet = true,
                        isSignUpMode = action.signUp,
                        inlineErrorMessage = null,
                    )
                }
            }

            CloudSyncAction.DismissEmailSheet -> {
                if (!_state.value.isAuthenticating) {
                    _state.update {
                        it.copy(
                            showEmailSheet = false,
                            password = "",
                            inlineErrorMessage = null,
                        )
                    }
                }
            }

            CloudSyncAction.ToggleEmailMode -> {
                _state.update {
                    it.copy(
                        isSignUpMode = !it.isSignUpMode,
                        inlineErrorMessage = null,
                    )
                }
            }

            is CloudSyncAction.UpdateEmail -> {
                _state.update { it.copy(email = action.value, inlineErrorMessage = null) }
            }

            is CloudSyncAction.UpdatePassword -> {
                _state.update { it.copy(password = action.value, inlineErrorMessage = null) }
            }

            CloudSyncAction.TogglePasswordVisibility -> {
                _state.update { it.copy(showPassword = !it.showPassword) }
            }

            CloudSyncAction.SubmitEmailAuth -> submitEmailAuth()

            CloudSyncAction.SyncNow -> syncNow()

            is CloudSyncAction.ToggleAutoSync -> toggleAutoSync(action.enabled)

            CloudSyncAction.RequestSignOut -> _state.update { it.copy(showSignOutConfirm = true) }

            CloudSyncAction.ConfirmSignOut -> signOut()

            CloudSyncAction.DismissSignOut -> _state.update { it.copy(showSignOutConfirm = false) }
        }
    }

    private fun completeGoogleSignIn(idToken: String) {
        viewModelScope.launch {
            when (val result = signInWithGoogleCloudSyncUseCase(idToken)) {
                is Resource.Success -> {
                    analyticsRepository.logSettingChanged("cloud_sync", "google_signed_in")
                    _state.update { it.copy(isAuthenticating = false, inlineErrorMessage = null) }
                    _event.send(CloudSyncEvent.ShowMessageRes(R.string.cloud_sync_sync_completed))
                }

                is Resource.Error -> {
                    _state.update { it.copy(isAuthenticating = false) }
                    _event.send(
                        CloudSyncEvent.ShowMessageText(
                            result.exception.message ?: "Google sign-in failed",
                        ),
                    )
                }
            }
        }
    }

    private fun submitEmailAuth() {
        val current = _state.value
        if (current.isAuthenticating) return
        _state.update { it.copy(isAuthenticating = true, inlineErrorMessage = null) }

        viewModelScope.launch {
            val result = if (current.isSignUpMode) {
                signUpWithEmailCloudSyncUseCase(current.email, current.password)
            } else {
                signInWithEmailCloudSyncUseCase(current.email, current.password)
            }
            when (result) {
                is Resource.Success -> {
                    analyticsRepository.logSettingChanged(
                        "cloud_sync",
                        if (current.isSignUpMode) "email_signed_up" else "email_signed_in",
                    )
                    _state.update {
                        it.copy(
                            isAuthenticating = false,
                            showEmailSheet = false,
                            password = "",
                            inlineErrorMessage = null,
                        )
                    }
                    _event.send(CloudSyncEvent.ShowMessageRes(R.string.cloud_sync_sync_completed))
                }

                is Resource.Error -> {
                    _state.update {
                        it.copy(
                            isAuthenticating = false,
                            inlineErrorMessage = result.exception.message ?: "Authentication failed",
                        )
                    }
                }
            }
        }
    }

    private fun syncNow() {
        if (_state.value.isSyncingManual) return
        _state.update { it.copy(isSyncingManual = true) }
        viewModelScope.launch {
            val result = triggerCloudSyncUseCase()
            _state.update { it.copy(isSyncingManual = false) }
            when (result) {
                is Resource.Success -> _event.send(CloudSyncEvent.ShowMessageRes(R.string.cloud_sync_sync_completed))
                is Resource.Error -> _event.send(CloudSyncEvent.ShowMessageRes(R.string.cloud_sync_sync_failed))
            }
        }
    }

    private fun toggleAutoSync(enabled: Boolean) {
        viewModelScope.launch {
            setAutoSyncEnabledUseCase(enabled)
            analyticsRepository.logSettingChanged("cloud_sync_auto", enabled.toString())
        }
    }

    private fun signOut() {
        _state.update { it.copy(showSignOutConfirm = false) }
        viewModelScope.launch {
            signOutCloudSyncUseCase()
            analyticsRepository.logSettingChanged("cloud_sync", "signed_out")
            _event.send(CloudSyncEvent.ShowMessageRes(R.string.cloud_sync_signed_out_toast))
        }
    }
}
