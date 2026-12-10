package com.darshanmakwana.expensemanager.feature.settings

import androidx.compose.runtime.Stable
import com.darshanmakwana.expensemanager.core.model.AppLocale
import com.darshanmakwana.expensemanager.core.model.CloudSyncState
import com.darshanmakwana.expensemanager.core.model.Currency
import com.darshanmakwana.expensemanager.core.model.Theme
import com.darshanmakwana.expensemanager.core.settings.domain.model.DateFormatType
import com.darshanmakwana.expensemanager.core.settings.domain.model.TimeFormatType

enum class PinFlowMode {
    ENABLE,
    CHANGE,
    DISABLE,
}

enum class PinStep {
    VERIFY_CURRENT,
    ENTER_NEW,
    CONFIRM_NEW,
}

@Stable
data class PinSetupSheetState(
    val mode: PinFlowMode,
    val step: PinStep,
    val enteredPin: String = "",
    val firstNewPin: String = "",
    val errorMessageResId: Int? = null,
    val isProcessing: Boolean = false,
)

@Stable
data class SettingState(
    val currency: Currency,
    val theme: Theme?,
    val locale: AppLocale? = null,
    val showThemeSelection: Boolean,
    val showLanguageSelection: Boolean = false,
    /** Settings → Date format / Time format. */
    val dateFormat: DateFormatType = DateFormatType.DEFAULT,
    val timeFormat: TimeFormatType = TimeFormatType.DEFAULT,
    // Cloud sync summary
    val cloudSyncState: CloudSyncState? = null,
    // Security section
    val isAppLockEnabled: Boolean = false,
    val isAppLockPinSet: Boolean = false,
    val isBiometricUnlockEnabled: Boolean = false,
    val pinSheetState: PinSetupSheetState? = null,
    val isScreenshotBlocked: Boolean = false,
    // Developer section — debug builds only (see DemoDataRepository).
    val isDemoDataAvailable: Boolean = false,
    val showDemoDataConfirmation: Boolean = false,
    val isDemoDataLoading: Boolean = false,
)
