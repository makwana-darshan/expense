package com.darshanmakwana.expensemanager.core.domain.usecase.settings.locale

import com.darshanmakwana.expensemanager.core.model.AppLocale
import com.darshanmakwana.expensemanager.core.repository.LocaleRepository

class GetLocalesUseCase(private val repository: LocaleRepository) {

    operator fun invoke(): List<AppLocale> = repository.getLocales()
}
