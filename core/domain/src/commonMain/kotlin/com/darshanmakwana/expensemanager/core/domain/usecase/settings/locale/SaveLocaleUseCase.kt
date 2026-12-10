package com.darshanmakwana.expensemanager.core.domain.usecase.settings.locale

import com.darshanmakwana.expensemanager.core.model.AppLocale
import com.darshanmakwana.expensemanager.core.model.Resource
import com.darshanmakwana.expensemanager.core.repository.LocaleRepository

class SaveLocaleUseCase(private val repository: LocaleRepository) {

    suspend operator fun invoke(locale: AppLocale): Resource<Boolean> = Resource.Success(repository.saveLocale(locale))
}
