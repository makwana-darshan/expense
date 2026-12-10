package com.darshanmakwana.expensemanager.feature.currency

import com.darshanmakwana.expensemanager.core.model.Currency
import com.darshanmakwana.expensemanager.core.settings.domain.model.NumberFormatType

data class CurrencyState(
    val showCurrencySelection: Boolean,
    val numberFormatType: NumberFormatType,
    val currency: Currency,
)
