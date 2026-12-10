package com.darshanmakwana.expensemanager.core.data.mappers

import com.darshanmakwana.expensemanager.core.data.dto.CountryResponseDto
import com.darshanmakwana.expensemanager.core.data.dto.CurrencyResponseDto
import com.darshanmakwana.expensemanager.core.model.Country
import com.darshanmakwana.expensemanager.core.model.Currency

fun CountryResponseDto.toDomainModel(): Country? {
    val currency = currencyResponseDto?.toDomainModel()

    currency ?: return null

    return Country(
        name = name ?: "",
        countryCode = countryCode ?: "",
        currencyCode = currencyCode ?: "",
        currency = currency,
    )
}

fun CurrencyResponseDto.toDomainModel(): Currency = Currency(
    name = name ?: "",
    symbol = symbol ?: "",
    code = code ?: "",
)
