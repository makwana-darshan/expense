package com.darshanmakwana.expensemanager.core.domain.usecase.settings.currency

import com.darshanmakwana.expensemanager.core.model.Currency
import com.darshanmakwana.expensemanager.core.repository.CurrencyRepository
import kotlinx.coroutines.flow.Flow

class GetCurrencyUseCase(private val repository: CurrencyRepository) {
    operator fun invoke(): Flow<Currency> = repository.getSelectedCurrency()
}
