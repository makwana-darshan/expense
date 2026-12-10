package com.darshanmakwana.expensemanager.core.domain.usecase.settings.onboarding

import com.darshanmakwana.expensemanager.core.repository.SettingsRepository

class SetOnboardingStatusUseCase(private val repository: SettingsRepository) {

    suspend operator fun invoke(onboardingCompleted: Boolean) {
        repository.setOnboardingCompleted(onboardingCompleted)
    }
}
