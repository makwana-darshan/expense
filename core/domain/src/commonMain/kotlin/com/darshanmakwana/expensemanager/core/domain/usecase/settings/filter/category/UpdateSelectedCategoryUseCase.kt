package com.darshanmakwana.expensemanager.core.domain.usecase.settings.filter.category

import com.darshanmakwana.expensemanager.core.model.Resource
import com.darshanmakwana.expensemanager.core.repository.SettingsRepository

class UpdateSelectedCategoryUseCase(
    private val settingsRepository: SettingsRepository,
) {

    suspend operator fun invoke(categories: List<String>?): Resource<Boolean> = settingsRepository.setCategories(categories)
}
