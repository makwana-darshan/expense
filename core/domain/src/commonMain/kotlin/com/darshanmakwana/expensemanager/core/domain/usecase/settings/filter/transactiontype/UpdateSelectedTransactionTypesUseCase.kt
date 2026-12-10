package com.darshanmakwana.expensemanager.core.domain.usecase.settings.filter.transactiontype

import com.darshanmakwana.expensemanager.core.model.Resource
import com.darshanmakwana.expensemanager.core.model.TransactionType
import com.darshanmakwana.expensemanager.core.repository.SettingsRepository

class UpdateSelectedTransactionTypesUseCase(
    private val settingsRepository: SettingsRepository,
) {

    suspend operator fun invoke(categoryTypes: List<TransactionType>?): Resource<Boolean> = settingsRepository.setTransactionTypes(categoryTypes)
}
