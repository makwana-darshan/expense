package com.darshanmakwana.expensemanager.core.domain.usecase.settings.theme

import com.darshanmakwana.expensemanager.core.model.Theme
import com.darshanmakwana.expensemanager.core.repository.ThemeRepository
import kotlinx.coroutines.flow.Flow

class GetCurrentThemeUseCase(private val repository: ThemeRepository) {

    operator fun invoke(): Flow<Theme> = repository.getSelectedTheme()
}
