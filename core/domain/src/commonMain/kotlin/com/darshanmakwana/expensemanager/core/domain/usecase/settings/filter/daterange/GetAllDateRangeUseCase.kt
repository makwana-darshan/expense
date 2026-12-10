package com.darshanmakwana.expensemanager.core.domain.usecase.settings.filter.daterange

import com.darshanmakwana.expensemanager.core.model.DateRangeModel
import com.darshanmakwana.expensemanager.core.model.Resource
import com.darshanmakwana.expensemanager.core.repository.DateRangeFilterRepository

class GetAllDateRangeUseCase(
    private val dateRangeFilterRepository: DateRangeFilterRepository,
) {
    suspend operator fun invoke(): Resource<List<DateRangeModel>> = dateRangeFilterRepository.getAllDateRanges()
}
