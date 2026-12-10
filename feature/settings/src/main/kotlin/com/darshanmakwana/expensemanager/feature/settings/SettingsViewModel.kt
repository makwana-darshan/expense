package com.darshanmakwana.expensemanager.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.darshanmakwana.expensemanager.core.common.utils.AppShareLink
import com.darshanmakwana.expensemanager.core.domain.usecase.cloudsync.ObserveCloudSyncStateUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.settings.currency.GetCurrencyUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.settings.currency.GetDefaultCurrencyUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.settings.locale.GetCurrentLocaleUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.settings.theme.GetCurrentThemeUseCase
import com.darshanmakwana.expensemanager.core.model.Resource
import com.darshanmakwana.expensemanager.core.navigation.AppComposeNavigator
import com.darshanmakwana.expensemanager.core.navigation.ExpenseManagerScreens
import com.darshanmakwana.expensemanager.core.repository.AnalyticsEvents
import com.darshanmakwana.expensemanager.core.repository.AnalyticsParams
import com.darshanmakwana.expensemanager.core.repository.AnalyticsRepository
import com.darshanmakwana.expensemanager.core.repository.DemoDataRepository
import com.darshanmakwana.expensemanager.core.repository.SettingsRepository
import com.darshanmakwana.expensemanager.core.repository.logSettingChanged
import com.darshanmakwana.expensemanager.core.settings.domain.repository.DateTimeFormatSettingRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SettingsViewModel(
    getDefaultCurrencyUseCase: GetDefaultCurrencyUseCase,
    getCurrencyUseCase: GetCurrencyUseCase,
    getCurrentThemeUseCase: GetCurrentThemeUseCase,
    getCurrentLocaleUseCase: GetCurrentLocaleUseCase,
    private val settingsRepository: SettingsRepository,
    private val dateTimeFormatSettingRepository: DateTimeFormatSettingRepository,
    private val appComposeNavigator: AppComposeNavigator,
    private val analyticsRepository: AnalyticsRepository,
    /** Null in release builds, which hides the debug-only "Load demo data" option. */
    private val demoDataRepository: DemoDataRepository? = null,
    private val observeCloudSyncStateUseCase: ObserveCloudSyncStateUseCase? = null,
) : ViewModel() {

    private val _event = Channel<SettingEvent>()
    val event = _event.receiveAsFlow()

    private val _state = MutableStateFlow(
        SettingState(
            currency = getDefaultCurrencyUseCase.invoke(),
            theme = null,
            showThemeSelection = false,
            isDemoDataAvailable = demoDataRepository != null,
        ),
    )
    val state = _state.asStateFlow()

    init {
        getCurrencyUseCase.invoke().onEach { currency ->
            _state.update { it.copy(currency = currency) }
        }.launchIn(viewModelScope)

        getCurrentThemeUseCase.invoke().onEach { theme ->
            _state.update { it.copy(theme = theme) }
        }.launchIn(viewModelScope)

        getCurrentLocaleUseCase.invoke().onEach { locale ->
            _state.update { it.copy(locale = locale) }
        }.launchIn(viewModelScope)

        dateTimeFormatSettingRepository.getDateTimeFormat().onEach { format ->
            _state.update { it.copy(dateFormat = format.date, timeFormat = format.time) }
        }.launchIn(viewModelScope)

        // Security section
        settingsRepository.isAppLockEnabled().onEach { enabled ->
            _state.update { it.copy(isAppLockEnabled = enabled) }
        }.launchIn(viewModelScope)

        settingsRepository.isAppLockPinSet().onEach { pinSet ->
            _state.update { it.copy(isAppLockPinSet = pinSet) }
        }.launchIn(viewModelScope)

        settingsRepository.isAppLockBiometricEnabled().onEach { biometricEnabled ->
            _state.update { it.copy(isBiometricUnlockEnabled = biometricEnabled) }
        }.launchIn(viewModelScope)

        settingsRepository.isScreenshotBlocked().onEach { blocked ->
            _state.update { it.copy(isScreenshotBlocked = blocked) }
        }.launchIn(viewModelScope)

        observeCloudSyncStateUseCase?.invoke()?.onEach { cloudSync ->
            _state.update { it.copy(cloudSyncState = cloudSync) }
        }?.launchIn(viewModelScope)
    }

    private fun openCurrencyCustomiseScreen() {
        appComposeNavigator.navigate(ExpenseManagerScreens.CurrencyCustomiseScreen)
    }

    private fun openExportScreen() {
        appComposeNavigator.navigate(ExpenseManagerScreens.ExportScreen)
    }

    private fun openNotificationScreen() {
        appComposeNavigator.navigate(ExpenseManagerScreens.ReminderScreen)
    }

    private fun closePage() {
        appComposeNavigator.popBackStack()
    }

    private fun openAboutUs() {
        appComposeNavigator.navigate(ExpenseManagerScreens.AboutUsScreen)
    }

    private fun openAdvancedSettings() {
        appComposeNavigator.navigate(ExpenseManagerScreens.AdvancedSettingsScreen)
    }

    private fun loadDemoData() {
        val repository = demoDataRepository ?: return
        _state.update { it.copy(showDemoDataConfirmation = false, isDemoDataLoading = true) }
        viewModelScope.launch {
            val result = repository.loadDemoData()
            _state.update { it.copy(isDemoDataLoading = false) }
            _event.send(
                SettingEvent.ShowMessage(
                    if (result.isSuccess) R.string.demo_data_loaded else R.string.demo_data_failed,
                ),
            )
        }
    }

    private fun onToggleAppLock() {
        val current = _state.value
        if (!current.isAppLockEnabled) {
            _state.update {
                it.copy(
                    pinSheetState = PinSetupSheetState(
                        mode = PinFlowMode.ENABLE,
                        step = PinStep.ENTER_NEW,
                    ),
                )
            }
        } else if (current.isAppLockPinSet) {
            _state.update {
                it.copy(
                    pinSheetState = PinSetupSheetState(
                        mode = PinFlowMode.DISABLE,
                        step = PinStep.VERIFY_CURRENT,
                    ),
                )
            }
        } else {
            viewModelScope.launch {
                settingsRepository.setAppLockEnabled(false)
                settingsRepository.setAppLockBiometricEnabled(false)
                _state.update { it.copy(isAppLockEnabled = false, isBiometricUnlockEnabled = false) }
                analyticsRepository.logSettingChanged("app_lock", "false")
                _event.send(SettingEvent.ShowMessage(R.string.app_lock_disabled))
            }
        }
    }

    private fun onOpenChangePin() {
        val startStep = if (_state.value.isAppLockPinSet) {
            PinStep.VERIFY_CURRENT
        } else {
            PinStep.ENTER_NEW
        }
        _state.update {
            it.copy(
                pinSheetState = PinSetupSheetState(
                    mode = PinFlowMode.CHANGE,
                    step = startStep,
                ),
            )
        }
    }

    private fun onEnterPinDigit(digit: Char) {
        if (digit !in '0'..'9') return
        val sheet = _state.value.pinSheetState ?: return
        if (sheet.isProcessing || sheet.enteredPin.length >= PIN_LENGTH) return

        val updatedPin = sheet.enteredPin + digit
        _state.update {
            it.copy(
                pinSheetState = sheet.copy(
                    enteredPin = updatedPin,
                    errorMessageResId = null,
                ),
            )
        }

        if (updatedPin.length == PIN_LENGTH) {
            onPinComplete(sheet.copy(enteredPin = updatedPin, errorMessageResId = null))
        }
    }

    private fun onPinComplete(sheet: PinSetupSheetState) {
        when (sheet.step) {
            PinStep.VERIFY_CURRENT -> {
                _state.update { it.copy(pinSheetState = sheet.copy(isProcessing = true)) }
                viewModelScope.launch {
                    val valid = settingsRepository.verifyAppLockPin(sheet.enteredPin)
                    if (!valid) {
                        _state.update {
                            it.copy(
                                pinSheetState = sheet.copy(
                                    enteredPin = "",
                                    errorMessageResId = R.string.app_lock_pin_incorrect,
                                    isProcessing = false,
                                ),
                            )
                        }
                        return@launch
                    }
                    when (sheet.mode) {
                        PinFlowMode.DISABLE -> {
                            settingsRepository.setAppLockEnabled(false)
                            settingsRepository.clearAppLockPin()
                            settingsRepository.setAppLockBiometricEnabled(false)
                            _state.update {
                                it.copy(
                                    isAppLockEnabled = false,
                                    isAppLockPinSet = false,
                                    isBiometricUnlockEnabled = false,
                                    pinSheetState = null,
                                )
                            }
                            analyticsRepository.logSettingChanged("app_lock", "false")
                            _event.send(SettingEvent.ShowMessage(R.string.app_lock_disabled))
                        }

                        PinFlowMode.CHANGE -> {
                            _state.update {
                                it.copy(
                                    pinSheetState = sheet.copy(
                                        step = PinStep.ENTER_NEW,
                                        enteredPin = "",
                                        errorMessageResId = null,
                                        isProcessing = false,
                                    ),
                                )
                            }
                        }

                        PinFlowMode.ENABLE -> Unit
                    }
                }
            }

            PinStep.ENTER_NEW -> {
                _state.update {
                    it.copy(
                        pinSheetState = sheet.copy(
                            step = PinStep.CONFIRM_NEW,
                            firstNewPin = sheet.enteredPin,
                            enteredPin = "",
                            errorMessageResId = null,
                        ),
                    )
                }
            }

            PinStep.CONFIRM_NEW -> {
                if (sheet.enteredPin != sheet.firstNewPin) {
                    _state.update {
                        it.copy(
                            pinSheetState = sheet.copy(
                                enteredPin = "",
                                errorMessageResId = R.string.app_lock_pin_mismatch,
                            ),
                        )
                    }
                    return
                }
                _state.update { it.copy(pinSheetState = sheet.copy(isProcessing = true)) }
                viewModelScope.launch {
                    when (settingsRepository.setAppLockPin(sheet.enteredPin)) {
                        is Resource.Success -> {
                            if (sheet.mode == PinFlowMode.ENABLE) {
                                settingsRepository.setAppLockEnabled(true)
                                analyticsRepository.logSettingChanged("app_lock", "true")
                            }
                            _state.update {
                                it.copy(
                                    isAppLockEnabled = true,
                                    isAppLockPinSet = true,
                                    pinSheetState = null,
                                )
                            }
                            val msgRes = if (sheet.mode == PinFlowMode.ENABLE) {
                                R.string.app_lock_pin_set
                            } else {
                                R.string.app_lock_pin_changed
                            }
                            _event.send(SettingEvent.ShowMessage(msgRes))
                        }

                        is Resource.Error -> {
                            _state.update {
                                it.copy(
                                    pinSheetState = sheet.copy(
                                        enteredPin = "",
                                        errorMessageResId = R.string.app_lock_pin_save_failed,
                                        isProcessing = false,
                                    ),
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    private fun onBackspacePinDigit() {
        val sheet = _state.value.pinSheetState ?: return
        if (sheet.isProcessing || sheet.enteredPin.isEmpty()) return
        _state.update {
            it.copy(
                pinSheetState = sheet.copy(
                    enteredPin = sheet.enteredPin.dropLast(1),
                    errorMessageResId = null,
                ),
            )
        }
    }

    fun processAction(action: SettingAction) {
        when (action) {
            SettingAction.LoadDemoData -> _state.update { it.copy(showDemoDataConfirmation = true) }

            SettingAction.ConfirmDemoData -> loadDemoData()

            SettingAction.DismissDemoData -> _state.update { it.copy(showDemoDataConfirmation = false) }

            SettingAction.ClosePage -> closePage()

            SettingAction.OpenAboutUs -> openAboutUs()

            SettingAction.OpenAdvancedSettings -> openAdvancedSettings()

            SettingAction.OpenCurrencyEdit -> openCurrencyCustomiseScreen()

            SettingAction.OpenExport -> openExportScreen()

            SettingAction.OpenRecurringTransactions ->
                appComposeNavigator.navigate(ExpenseManagerScreens.RecurringTransactions)

            SettingAction.OpenDebts -> appComposeNavigator.navigate(ExpenseManagerScreens.DebtList)

            SettingAction.OpenBackup -> appComposeNavigator.navigate(ExpenseManagerScreens.AutoBackupScreen)

            SettingAction.OpenCloudSync -> appComposeNavigator.navigate(ExpenseManagerScreens.CloudSync)

            SettingAction.OpenNotification -> openNotificationScreen()

            SettingAction.ShareApp -> {
                viewModelScope.launch {
                    analyticsRepository.logEvent(
                        AnalyticsEvents.SHARE_APP,
                        mapOf(AnalyticsParams.SOURCE to AppShareLink.MEDIUM_SETTINGS),
                    )
                    _event.send(SettingEvent.ShareApp)
                }
            }

            SettingAction.OpenRateUs -> {
                viewModelScope.launch {
                    analyticsRepository.logEvent(AnalyticsEvents.RATE_US_CLICKED, emptyMap())
                    _event.send(SettingEvent.RateUs)
                }
            }

            SettingAction.DismissThemeSelection -> {
                _state.update { it.copy(showThemeSelection = false) }
            }

            SettingAction.ShowThemeSelection -> {
                _state.update { it.copy(showThemeSelection = true) }
            }

            SettingAction.DismissLanguageSelection -> {
                _state.update { it.copy(showLanguageSelection = false) }
            }

            SettingAction.ShowLanguageSelection -> {
                _state.update { it.copy(showLanguageSelection = true) }
            }

            SettingAction.ToggleAppLock -> onToggleAppLock()

            SettingAction.OpenChangePin -> onOpenChangePin()

            SettingAction.ToggleBiometricUnlock -> {
                viewModelScope.launch {
                    val newValue = !_state.value.isBiometricUnlockEnabled
                    settingsRepository.setAppLockBiometricEnabled(newValue)
                    _state.update { it.copy(isBiometricUnlockEnabled = newValue) }
                    analyticsRepository.logSettingChanged("app_lock_biometric", newValue.toString())
                }
            }

            is SettingAction.EnterPinDigit -> onEnterPinDigit(action.digit)

            SettingAction.BackspacePinDigit -> onBackspacePinDigit()

            SettingAction.DismissPinSheet -> _state.update { it.copy(pinSheetState = null) }

            is SettingAction.SelectDateFormat -> viewModelScope.launch {
                dateTimeFormatSettingRepository.saveDateFormat(action.format)
                analyticsRepository.logSettingChanged("date_format", action.format.name.lowercase())
            }

            is SettingAction.SelectTimeFormat -> viewModelScope.launch {
                dateTimeFormatSettingRepository.saveTimeFormat(action.format)
                analyticsRepository.logSettingChanged("time_format", action.format.name.lowercase())
            }

            SettingAction.ToggleScreenshotBlock -> {
                viewModelScope.launch {
                    val newValue = !_state.value.isScreenshotBlocked
                    settingsRepository.setScreenshotBlocked(newValue)
                    _state.update { it.copy(isScreenshotBlocked = newValue) }
                    analyticsRepository.logSettingChanged("block_screenshots", newValue.toString())
                }
            }
        }
    }

    private companion object {
        const val PIN_LENGTH = 4
    }
}
