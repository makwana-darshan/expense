package com.darshanmakwana.expensemanager.core.domain.usecase.settings.onboarding

import com.darshanmakwana.expensemanager.core.repository.SettingsRepository

class SetPreloadStatusUseCase(private val repository: SettingsRepository) {

    suspend operator fun invoke(preloaded: Boolean) {
        repository.setPreloaded(preloaded)
    }
}
