package com.darshanmakwana.expensemanager.feature.country

import androidx.compose.runtime.Immutable
import com.darshanmakwana.expensemanager.core.model.Country
import com.darshanmakwana.expensemanager.core.model.TextFieldValue

@Immutable
data class CountryState(
    val countries: List<Country>,
    val searchText: TextFieldValue<String>,
    val showClearButton: Boolean,
)
