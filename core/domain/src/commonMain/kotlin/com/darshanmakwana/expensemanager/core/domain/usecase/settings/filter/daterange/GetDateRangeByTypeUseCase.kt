package com.darshanmakwana.expensemanager.core.domain.usecase.settings.filter.daterange

import com.darshanmakwana.expensemanager.core.model.DateRangeModel
import com.darshanmakwana.expensemanager.core.model.DateRangeType
import com.darshanmakwana.expensemanager.core.repository.DateRangeFilterRepository

class GetDateRangeByTypeUseCase(
    private val dateRangeFilterRepository: DateRangeFilterRepository,
) {
    suspend operator fun invoke(type: DateRangeType): DateRangeModel = dateRangeFilterRepository.getDateRangeModel(type)
}
