package com.darshanmakwana.expensemanager.core.repository

import com.darshanmakwana.expensemanager.core.model.Amount
import com.darshanmakwana.expensemanager.core.model.Currency
import kotlinx.coroutines.flow.Flow

interface CurrencyRepository {

    suspend fun saveCurrency(currency: Currency): Boolean

    fun getDefaultCurrency(): Currency

    /** False until a currency is saved; until then the app falls back to [getDefaultCurrency]. */
    fun isCurrencyChosen(): Flow<Boolean>

    fun getSelectedCurrency(): Flow<Currency>

    fun getFormattedCurrency(amount: Amount): Amount
}
