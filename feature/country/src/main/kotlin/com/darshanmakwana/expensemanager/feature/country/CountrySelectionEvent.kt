package com.darshanmakwana.expensemanager.feature.country

import com.darshanmakwana.expensemanager.core.model.Country

sealed class CountrySelectionEvent {

    data class CountrySelected(val country: Country) : CountrySelectionEvent()

    data object Dismiss : CountrySelectionEvent()
}
