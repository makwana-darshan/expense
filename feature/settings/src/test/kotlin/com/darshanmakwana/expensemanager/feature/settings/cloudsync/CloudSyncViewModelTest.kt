package com.darshanmakwana.expensemanager.feature.settings.cloudsync

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import com.darshanmakwana.expensemanager.core.domain.usecase.cloudsync.ObserveCloudSyncStateUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.cloudsync.SetAutoSyncEnabledUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.cloudsync.SignInWithEmailCloudSyncUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.cloudsync.SignInWithGoogleCloudSyncUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.cloudsync.SignOutCloudSyncUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.cloudsync.SignUpWithEmailCloudSyncUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.cloudsync.TriggerCloudSyncUseCase
import com.darshanmakwana.expensemanager.core.model.CloudSyncState
import com.darshanmakwana.expensemanager.core.model.CloudSyncStatus
import com.darshanmakwana.expensemanager.core.model.CloudSyncUser
import com.darshanmakwana.expensemanager.core.model.Resource
import com.darshanmakwana.expensemanager.core.navigation.AppComposeNavigator
import com.darshanmakwana.expensemanager.core.repository.AnalyticsRepository
import com.darshanmakwana.expensemanager.core.repository.CloudSyncRepository
import com.darshanmakwana.expensemanager.core.testing.BaseCoroutineTest
import com.darshanmakwana.expensemanager.feature.settings.R
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
class CloudSyncViewModelTest : BaseCoroutineTest() {

    private val repository: CloudSyncRepository = mock()
    private val navigator: AppComposeNavigator = mock()
    private val analytics: AnalyticsRepository = mock()
    private val syncFlow = MutableStateFlow(CloudSyncState())

    private fun buildViewModel(): CloudSyncViewModel {
        whenever(repository.observeSyncState()).thenReturn(syncFlow)
        return CloudSyncViewModel(
            observeCloudSyncStateUseCase = ObserveCloudSyncStateUseCase(repository),
            signInWithGoogleCloudSyncUseCase = SignInWithGoogleCloudSyncUseCase(repository),
            signInWithEmailCloudSyncUseCase = SignInWithEmailCloudSyncUseCase(repository),
            signUpWithEmailCloudSyncUseCase = SignUpWithEmailCloudSyncUseCase(repository),
            signOutCloudSyncUseCase = SignOutCloudSyncUseCase(repository),
            triggerCloudSyncUseCase = TriggerCloudSyncUseCase(repository),
            setAutoSyncEnabledUseCase = SetAutoSyncEnabledUseCase(repository),
            appComposeNavigator = navigator,
            analyticsRepository = analytics,
        )
    }

    @Test
    fun `google sign in emits launch event and completes on id token`() = runTest {
        val user = CloudSyncUser(uid = "u1", email = "user@example.com")
        whenever(repository.signInWithGoogleIdToken("tok-123")).thenReturn(Resource.Success(user))
        val vm = buildViewModel()

        vm.event.test {
            vm.processAction(CloudSyncAction.StartGoogleSignIn)
            assertThat(awaitItem()).isEqualTo(CloudSyncEvent.LaunchGoogleSignIn)
            assertThat(vm.state.value.isAuthenticating).isTrue()

            vm.processAction(CloudSyncAction.GoogleIdTokenReceived("tok-123"))
            assertThat(awaitItem()).isEqualTo(CloudSyncEvent.ShowMessageRes(R.string.cloud_sync_sync_completed))
        }

        assertThat(vm.state.value.isAuthenticating).isFalse()
        verify(repository).signInWithGoogleIdToken("tok-123")
    }

    @Test
    fun `email sign in failure keeps sheet open with inline error`() = runTest {
        whenever(repository.signInWithEmail("a@b.com", "wrong"))
            .thenReturn(Resource.Error(IllegalArgumentException("Invalid password")))
        val vm = buildViewModel()

        vm.processAction(CloudSyncAction.OpenEmailSheet(signUp = false))
        vm.processAction(CloudSyncAction.UpdateEmail("a@b.com"))
        vm.processAction(CloudSyncAction.UpdatePassword("wrong"))
        vm.processAction(CloudSyncAction.SubmitEmailAuth)
        advanceUntilIdle()

        assertThat(vm.state.value.showEmailSheet).isTrue()
        assertThat(vm.state.value.isAuthenticating).isFalse()
        assertThat(vm.state.value.inlineErrorMessage).isEqualTo("Invalid password")
    }

    @Test
    fun `sync now and sign out confirmation trigger repository`() = runTest {
        syncFlow.value = CloudSyncState(
            user = CloudSyncUser(uid = "u1", email = "a@b.com"),
            isEnabled = true,
            status = CloudSyncStatus.REALTIME_ACTIVE,
        )
        whenever(repository.syncNow()).thenReturn(Resource.Success(Unit))
        whenever(repository.signOut()).thenReturn(Resource.Success(Unit))
        val vm = buildViewModel()
        advanceUntilIdle()

        vm.event.test {
            vm.processAction(CloudSyncAction.SyncNow)
            assertThat(awaitItem()).isEqualTo(CloudSyncEvent.ShowMessageRes(R.string.cloud_sync_sync_completed))

            vm.processAction(CloudSyncAction.RequestSignOut)
            assertThat(vm.state.value.showSignOutConfirm).isTrue()

            vm.processAction(CloudSyncAction.ConfirmSignOut)
            assertThat(awaitItem()).isEqualTo(CloudSyncEvent.ShowMessageRes(R.string.cloud_sync_signed_out_toast))
        }

        assertThat(vm.state.value.showSignOutConfirm).isFalse()
        verify(repository).syncNow()
        verify(repository).signOut()
    }

    @Test
    fun `toggle auto sync updates repository preference`() = runTest {
        val vm = buildViewModel()

        vm.processAction(CloudSyncAction.ToggleAutoSync(false))
        advanceUntilIdle()
        verify(repository).setAutoSyncEnabled(false)

        vm.processAction(CloudSyncAction.ToggleAutoSync(true))
        advanceUntilIdle()
        verify(repository).setAutoSyncEnabled(true)
    }
}
