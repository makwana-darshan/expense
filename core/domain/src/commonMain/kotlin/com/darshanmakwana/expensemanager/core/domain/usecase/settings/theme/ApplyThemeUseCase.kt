package com.darshanmakwana.expensemanager.core.domain.usecase.settings.theme

import com.darshanmakwana.expensemanager.core.repository.ThemeRepository

class ApplyThemeUseCase(private val repository: ThemeRepository) {

    suspend operator fun invoke() {
        repository.applyTheme()
    }
}
