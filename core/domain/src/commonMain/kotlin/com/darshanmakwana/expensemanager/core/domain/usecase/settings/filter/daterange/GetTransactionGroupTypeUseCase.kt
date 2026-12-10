package com.darshanmakwana.expensemanager.core.domain.usecase.settings.filter.daterange

import com.darshanmakwana.expensemanager.core.model.DateRangeType
import com.darshanmakwana.expensemanager.core.model.GroupType
import com.darshanmakwana.expensemanager.core.repository.DateRangeFilterRepository

class GetTransactionGroupTypeUseCase(
    private val dateRangeFilterRepository: DateRangeFilterRepository,
) {

    suspend operator fun invoke(dateRangeType: DateRangeType): GroupType = dateRangeFilterRepository.getTransactionGroupType(dateRangeType)
}
