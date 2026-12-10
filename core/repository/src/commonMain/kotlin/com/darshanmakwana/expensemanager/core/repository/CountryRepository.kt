package com.darshanmakwana.expensemanager.core.repository

import com.darshanmakwana.expensemanager.core.model.Country

interface CountryRepository {

    suspend fun readCountries(): List<Country>
}
