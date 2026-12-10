package com.darshanmakwana.expensemanager.core.domain.usecase.settings.onboarding

import com.darshanmakwana.expensemanager.core.repository.SettingsRepository
import kotlinx.coroutines.flow.first

class GetOnboardingStatusUseCase(private val repository: SettingsRepository) {
    suspend operator fun invoke(): Boolean = repository.isOnboardingCompleted().first()
}
