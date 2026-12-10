package com.darshanmakwana.expensemanager.core.domain.usecase.settings.theme

import com.darshanmakwana.expensemanager.core.model.Theme
import com.darshanmakwana.expensemanager.core.repository.ThemeRepository

class GetThemesUseCase(private val repository: ThemeRepository) {

    operator fun invoke(): List<Theme> = repository.getThemes()
}
