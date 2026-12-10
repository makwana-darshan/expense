package com.darshanmakwana.expensemanager.feature.settings

import com.darshanmakwana.expensemanager.core.settings.domain.model.DateFormatType
import com.darshanmakwana.expensemanager.core.settings.domain.model.TimeFormatType

sealed class SettingAction {

    data object ClosePage : SettingAction()

    data object OpenExport : SettingAction()

    data object OpenRateUs : SettingAction()

    data object ShareApp : SettingAction()

    data object OpenAdvancedSettings : SettingAction()

    data object OpenAboutUs : SettingAction()

    data object OpenNotification : SettingAction()

    data object OpenCurrencyEdit : SettingAction()

    data object ShowThemeSelection : SettingAction()

    data object DismissThemeSelection : SettingAction()

    data object ShowLanguageSelection : SettingAction()

    data object DismissLanguageSelection : SettingAction()

    // Data & Backup section
    data object OpenRecurringTransactions : SettingAction()

    data object OpenDebts : SettingAction()

    /** Backup & restore: the backup screen, which also links to restoring. */
    data object OpenBackup : SettingAction()

    /** Multi-device real-time cloud sync screen. */
    data object OpenCloudSync : SettingAction()

    // Security section
    data object ToggleAppLock : SettingAction()

    data object OpenChangePin : SettingAction()

    data object ToggleBiometricUnlock : SettingAction()

    data class EnterPinDigit(val digit: Char) : SettingAction()

    data object BackspacePinDigit : SettingAction()

    data object DismissPinSheet : SettingAction()

    data object ToggleScreenshotBlock : SettingAction()

    // Developer section (debug builds only)
    data object LoadDemoData : SettingAction()

    data object ConfirmDemoData : SettingAction()

    data object DismissDemoData : SettingAction()

    data class SelectDateFormat(val format: DateFormatType) : SettingAction()

    data class SelectTimeFormat(val format: TimeFormatType) : SettingAction()
}
