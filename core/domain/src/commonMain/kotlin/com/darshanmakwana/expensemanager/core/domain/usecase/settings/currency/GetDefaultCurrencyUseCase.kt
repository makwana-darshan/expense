package com.darshanmakwana.expensemanager.core.domain.usecase.settings.currency

import com.darshanmakwana.expensemanager.core.model.Currency
import com.darshanmakwana.expensemanager.core.repository.CurrencyRepository

class GetDefaultCurrencyUseCase(private val repository: CurrencyRepository) {
    operator fun invoke(): Currency = repository.getDefaultCurrency()
}
