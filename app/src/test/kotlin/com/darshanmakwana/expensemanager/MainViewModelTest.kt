package com.darshanmakwana.expensemanager

import com.darshanmakwana.expensemanager.core.domain.usecase.cloudsync.SyncCloudOnAppOpenUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.settings.currency.PreselectCountryCurrencyUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.settings.onboarding.GetOnboardingStatusUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.settings.onboarding.SetOnboardingStatusUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.settings.theme.GetCurrentThemeUseCase
import com.darshanmakwana.expensemanager.core.repository.AnalyticsRepository
import com.darshanmakwana.expensemanager.core.repository.CloudSyncRepository
import com.darshanmakwana.expensemanager.core.repository.SettingsRepository
import com.darshanmakwana.expensemanager.core.repository.ThemeRepository
import com.darshanmakwana.expensemanager.core.testing.BaseCoroutineTest
import com.google.common.truth.Truth
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

@ExperimentalCoroutinesApi
class MainViewModelTest : BaseCoroutineTest() {

    private val settingsRepository: SettingsRepository = mock {
        whenever(it.isAppLockEnabled()).thenReturn(flowOf(true))
        whenever(it.isAppLockPinSet()).thenReturn(flowOf(true))
        whenever(it.isAppLockBiometricEnabled()).thenReturn(flowOf(false))
        whenever(it.isScreenshotBlocked()).thenReturn(flowOf(false))
        whenever(it.isOnboardingCompleted()).thenReturn(flowOf(true))
    }
    private val themeRepository: ThemeRepository = mock {
        whenever(it.getSelectedTheme()).thenReturn(emptyFlow())
    }
    private val preselectCountryCurrencyUseCase: PreselectCountryCurrencyUseCase = mock()
    private val cloudSyncRepository: CloudSyncRepository = mock()

    private fun viewModel() = MainViewModel(
        getCurrentThemeUseCase = GetCurrentThemeUseCase(themeRepository),
        getOnboardingStatusUseCase = GetOnboardingStatusUseCase(settingsRepository),
        setOnboardingStatusUseCase = SetOnboardingStatusUseCase(settingsRepository),
        preselectCountryCurrencyUseCase = preselectCountryCurrencyUseCase,
        settingsRepository = settingsRepository,
        analyticsRepository = mock<AnalyticsRepository>(),
        syncCloudOnAppOpenUseCase = SyncCloudOnAppOpenUseCase(cloudSyncRepository),
    )

    @Test
    fun firstLaunchAutoCompletesOnboardingAndPreselectsCurrency() = runTest {
        whenever(settingsRepository.isOnboardingCompleted()).thenReturn(flowOf(false))
        val viewModel = viewModel()
        advanceUntilIdle()

        Truth.assertThat(viewModel.onboardingStatus.value).isTrue()
        org.mockito.kotlin.verify(preselectCountryCurrencyUseCase).invoke()
        org.mockito.kotlin.verify(settingsRepository).setOnboardingCompleted(true)
    }

    @Test
    fun appOpenAndForegroundResumeTriggerAutoSync() {
        val viewModel = viewModel()
        org.mockito.kotlin.verify(cloudSyncRepository, org.mockito.kotlin.times(1)).syncOnAppOpen()

        // Without leaving to background, foreground does not trigger a duplicate sync.
        viewModel.onAppForegrounded(now = 1_000L)
        org.mockito.kotlin.verify(cloudSyncRepository, org.mockito.kotlin.times(1)).syncOnAppOpen()

        // Leaving to background and returning to the app triggers auto sync again.
        viewModel.onAppBackgrounded(now = 2_000L)
        viewModel.onAppForegrounded(now = 3_000L)
        org.mockito.kotlin.verify(cloudSyncRepository, org.mockito.kotlin.times(2)).syncOnAppOpen()
    }

    @Test
    fun staysUnlockedAfterShortTripToBackground() {
        val viewModel = viewModel()
        viewModel.onAuthenticationSuccess()

        viewModel.onAppBackgrounded(now = 1_000L)
        viewModel.onAppForegrounded(now = 1_000L + MainViewModel.RELOCK_TIMEOUT_MS - 1)

        Truth.assertThat(viewModel.isAuthenticated.value).isTrue()
    }

    @Test
    fun relocksAfterTimeoutInBackground() {
        val viewModel = viewModel()
        viewModel.onAuthenticationSuccess()

        viewModel.onAppBackgrounded(now = 1_000L)
        viewModel.onAppForegrounded(now = 1_000L + MainViewModel.RELOCK_TIMEOUT_MS)

        Truth.assertThat(viewModel.isAuthenticated.value).isFalse()
    }

    @Test
    fun foregroundWithoutBackgroundDoesNothing() {
        val viewModel = viewModel()
        viewModel.onAuthenticationSuccess()

        viewModel.onAppForegrounded(now = Long.MAX_VALUE)

        Truth.assertThat(viewModel.isAuthenticated.value).isTrue()
    }

    @Test
    fun backgroundWhileLockedDoesNotArmTimer() {
        val viewModel = viewModel()

        // e.g. leaving for the system PIN screen while the lock is showing
        viewModel.onAppBackgrounded(now = 0L)
        viewModel.onAuthenticationSuccess()
        viewModel.onAppForegrounded(now = MainViewModel.RELOCK_TIMEOUT_MS * 10)

        Truth.assertThat(viewModel.isAuthenticated.value).isTrue()
    }

    // region app_opened source

    @Test
    fun launchReportsTheIntentSourceOnce() {
        val viewModel = viewModel()
        viewModel.onOpenIntent(AppOpenSource.REMINDER)

        Truth.assertThat(viewModel.takeOpenSource(now = 0L)).isEqualTo(AppOpenSource.REMINDER)
        // Rotation or a theme change resumes again without a new open.
        Truth.assertThat(viewModel.takeOpenSource(now = 1_000L)).isNull()
    }

    @Test
    fun comingBackAfterAWhileIsAResume() {
        val viewModel = viewModel()
        viewModel.onOpenIntent(AppOpenSource.LAUNCHER)
        viewModel.takeOpenSource(now = 0L)

        viewModel.onStoppedForOpenTracking(now = 10_000L)

        Truth.assertThat(viewModel.takeOpenSource(now = 10_000L + MainViewModel.OPEN_GRACE_MS))
            .isEqualTo(AppOpenSource.RESUME)
    }

    @Test
    fun aQuickTripToTheCameraOrShareSheetIsNotAnOpen() {
        val viewModel = viewModel()
        viewModel.onOpenIntent(AppOpenSource.LAUNCHER)
        viewModel.takeOpenSource(now = 0L)

        viewModel.onStoppedForOpenTracking(now = 10_000L)

        Truth.assertThat(viewModel.takeOpenSource(now = 15_000L)).isNull()
    }

    @Test
    fun aNotificationTapWhileInTheBackgroundReportsTheNotification() {
        val viewModel = viewModel()
        viewModel.onOpenIntent(AppOpenSource.LAUNCHER)
        viewModel.takeOpenSource(now = 0L)
        viewModel.onStoppedForOpenTracking(now = 10_000L)

        viewModel.onOpenIntent("weekly_summary")

        Truth.assertThat(viewModel.takeOpenSource(now = 12_000L)).isEqualTo("weekly_summary")
    }

    @Test
    fun aRestoredAppWithoutAnIntentIsReportedAsRestored() {
        Truth.assertThat(viewModel().takeOpenSource(now = 0L)).isEqualTo(AppOpenSource.RESTORED)
    }

    // endregion

    // region PIN unlock

    @Test
    fun enteringMatchingFourDigitPinAuthenticatesUser() = runTest {
        whenever(settingsRepository.verifyAppLockPin("1234")).thenReturn(true)
        val viewModel = viewModel()

        viewModel.onPinDigit('1')
        viewModel.onPinDigit('2')
        viewModel.onPinDigit('3')
        Truth.assertThat(viewModel.pinInput.value).isEqualTo("123")
        Truth.assertThat(viewModel.isAuthenticated.value).isFalse()

        viewModel.onPinDigit('4')
        advanceUntilIdle()

        Truth.assertThat(viewModel.isAuthenticated.value).isTrue()
        Truth.assertThat(viewModel.pinInput.value).isEmpty()
        Truth.assertThat(viewModel.pinError.value).isFalse()
    }

    @Test
    fun enteringWrongFourDigitPinShowsErrorAndClearsInput() = runTest {
        whenever(settingsRepository.verifyAppLockPin("9999")).thenReturn(false)
        val viewModel = viewModel()

        "9999".forEach { viewModel.onPinDigit(it) }
        advanceUntilIdle()

        Truth.assertThat(viewModel.isAuthenticated.value).isFalse()
        Truth.assertThat(viewModel.pinInput.value).isEmpty()
        Truth.assertThat(viewModel.pinError.value).isTrue()
    }

    @Test
    fun backspaceRemovesLastEnteredDigit() {
        val viewModel = viewModel()
        viewModel.onPinDigit('1')
        viewModel.onPinDigit('2')

        viewModel.onPinBackspace()

        Truth.assertThat(viewModel.pinInput.value).isEqualTo("1")
    }

    // endregion

    // region app-open greeting

    @Test
    fun greetingIsArmedOnLaunchAndRearmedAfterGracePeriod() {
        val viewModel = viewModel()
        Truth.assertThat(viewModel.pendingAppOpenGreeting.value).isTrue()

        viewModel.onAppOpenGreetingHandled()
        Truth.assertThat(viewModel.pendingAppOpenGreeting.value).isFalse()

        // Quick return from share sheet / picker does not re-arm the greeting.
        viewModel.onAppBackgrounded(now = 1_000L)
        viewModel.onAppForegrounded(now = 1_000L + MainViewModel.OPEN_GRACE_MS - 1)
        Truth.assertThat(viewModel.pendingAppOpenGreeting.value).isFalse()

        // Returning after OPEN_GRACE_MS re-arms the greeting.
        viewModel.onAppBackgrounded(now = 50_000L)
        viewModel.onAppForegrounded(now = 50_000L + MainViewModel.OPEN_GRACE_MS)
        Truth.assertThat(viewModel.pendingAppOpenGreeting.value).isTrue()
    }

    // endregion
}
