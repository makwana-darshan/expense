package com.darshanmakwana.expensemanager.core.domain.usecase.country

import com.darshanmakwana.expensemanager.core.model.Country
import com.darshanmakwana.expensemanager.core.repository.CountryRepository

class GetCountriesUseCase(private val repository: CountryRepository) {
    suspend operator fun invoke(): List<Country> = repository.readCountries()
}
