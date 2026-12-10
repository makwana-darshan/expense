package com.darshanmakwana.expensemanager.core.domain.usecase.transaction

import com.darshanmakwana.expensemanager.core.model.Resource
import com.darshanmakwana.expensemanager.core.model.Transaction
import com.darshanmakwana.expensemanager.core.repository.TransactionRepository

class FindTransactionByIdUseCase(
    private val repository: TransactionRepository,
) {
    suspend fun invoke(id: String?): Resource<Transaction> {
        if (id.isNullOrEmpty()) {
            return Resource.Error(IllegalArgumentException("Id shouldn't be null"))
        }
        return repository.findTransactionById(id)
    }
}
