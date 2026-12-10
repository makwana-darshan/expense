package com.darshanmakwana.expensemanager.core.domain.usecase.account

import com.darshanmakwana.expensemanager.core.model.Account
import com.darshanmakwana.expensemanager.core.repository.AccountRepository
import kotlinx.coroutines.flow.Flow

class GetAllAccountsUseCase(private val repository: AccountRepository) {
    operator fun invoke(): Flow<List<Account>> = repository.getAccounts()
}
