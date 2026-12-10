package com.darshanmakwana.expensemanager.core.domain.usecase.settings.theme

import com.darshanmakwana.expensemanager.core.model.Resource
import com.darshanmakwana.expensemanager.core.model.Theme

class SaveThemeUseCase(private val repository: com.darshanmakwana.expensemanager.core.repository.ThemeRepository) {

    suspend operator fun invoke(theme: Theme): Resource<Boolean> = Resource.Success(repository.saveTheme(theme))
}
