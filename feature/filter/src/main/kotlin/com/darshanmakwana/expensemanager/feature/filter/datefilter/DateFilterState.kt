package com.darshanmakwana.expensemanager.feature.filter.datefilter

import androidx.compose.runtime.Stable
import com.darshanmakwana.expensemanager.core.model.DateRangeModel
import com.darshanmakwana.expensemanager.core.model.DateRangeType
import com.darshanmakwana.expensemanager.core.model.TextFieldValue
import kotlin.time.Instant

@Stable
data class DateFilterState(
    val dateRangeType: TextFieldValue<DateRangeType>,
    val fromDate: TextFieldValue<Instant>,
    val toDate: TextFieldValue<Instant>,
    val dateRangeTypeList: List<DateRangeModel>,
    val showCustomRangeSelection: Boolean,
    val showDateFilter: Boolean,
    val dateFilterType: DateFilterType,
)
