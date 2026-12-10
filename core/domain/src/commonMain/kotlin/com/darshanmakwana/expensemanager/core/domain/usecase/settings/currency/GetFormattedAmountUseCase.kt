package com.darshanmakwana.expensemanager.core.domain.usecase.settings.currency

import com.darshanmakwana.expensemanager.core.model.Amount
import com.darshanmakwana.expensemanager.core.model.Currency
import com.darshanmakwana.expensemanager.core.repository.CurrencyRepository

class GetFormattedAmountUseCase(private val repository: CurrencyRepository) {
    operator fun invoke(amount: Double, currency: Currency): Amount = repository.getFormattedCurrency(
        Amount(amount = amount, currency = currency),
    )
}
