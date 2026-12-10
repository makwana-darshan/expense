package com.darshanmakwana.expensemanager.core.domain.usecase.settings

import com.darshanmakwana.expensemanager.core.domain.usecase.settings.currency.GetCurrencyUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.settings.currency.GetDefaultCurrencyUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.settings.currency.GetFormattedAmountUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.settings.currency.PreselectCountryCurrencyUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.settings.currency.SaveCurrencyUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.settings.export.ExportFileUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.settings.locale.ApplyLocaleUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.settings.locale.GetCurrentLocaleUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.settings.locale.GetLocalesUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.settings.locale.SaveLocaleUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.settings.onboarding.GetOnboardingStatusUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.settings.onboarding.GetPreloadStatusUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.settings.onboarding.PreloadDefaultDataUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.settings.onboarding.SetOnboardingStatusUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.settings.onboarding.SetPreloadStatusUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.settings.reminder.GetReminderStatusUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.settings.reminder.GetReminderTimeUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.settings.reminder.SaveReminderTimeUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.settings.reminder.UpdateReminderStatusUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.settings.theme.ApplyThemeUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.settings.theme.GetCurrentThemeUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.settings.theme.GetThemesUseCase
import com.darshanmakwana.expensemanager.core.domain.usecase.settings.theme.SaveThemeUseCase
import org.koin.dsl.module

val SettingsUseCaseModule = module {
    // Currency
    single { GetCurrencyUseCase(get()) }
    single { GetDefaultCurrencyUseCase(get()) }
    single { GetFormattedAmountUseCase(get()) }
    single { SaveCurrencyUseCase(get()) }
    single {
        PreselectCountryCurrencyUseCase(
            currencyRepository = get(),
            countryRepository = get(),
            devicePropertyRepository = get(),
            saveCurrencyUseCase = get(),
        )
    }

    // Export
    single {
        ExportFileUseCase(
            exportRepository = get(),
            getExportTransactionsUseCase = get(),
        )
    }

    // Onboarding
    single { GetOnboardingStatusUseCase(get()) }
    single { GetPreloadStatusUseCase(get()) }
    single { SetOnboardingStatusUseCase(get()) }
    single { SetPreloadStatusUseCase(get()) }
    single {
        PreloadDefaultDataUseCase(
            getPreloadStatusUseCase = get(),
            setPreloadStatusUseCase = get(),
            addCategoryUseCase = get(),
            addAccountUseCase = get(),
        )
    }

    // Reminder
    single { GetReminderStatusUseCase(get()) }
    single { GetReminderTimeUseCase(get()) }
    single { SaveReminderTimeUseCase(get()) }
    single { UpdateReminderStatusUseCase(get()) }

    // Theme
    single { GetCurrentThemeUseCase(get()) }
    single { GetThemesUseCase(get()) }
    single { SaveThemeUseCase(get()) }
    single { ApplyThemeUseCase(get()) }

    // Locale
    single { GetCurrentLocaleUseCase(get()) }
    single { GetLocalesUseCase(get()) }
    single { SaveLocaleUseCase(get()) }
    single { ApplyLocaleUseCase(get()) }
}
