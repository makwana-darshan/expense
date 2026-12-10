package com.darshanmakwana.expensemanager.core.domain.usecase.settings.locale

import com.darshanmakwana.expensemanager.core.model.AppLocale
import com.darshanmakwana.expensemanager.core.repository.LocaleRepository
import kotlinx.coroutines.flow.Flow

class GetCurrentLocaleUseCase(private val repository: LocaleRepository) {

    operator fun invoke(): Flow<AppLocale> = repository.getSelectedLocale()
}
