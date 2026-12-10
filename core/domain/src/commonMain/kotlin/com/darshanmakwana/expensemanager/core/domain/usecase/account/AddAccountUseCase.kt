package com.darshanmakwana.expensemanager.core.domain.usecase.account

import com.darshanmakwana.expensemanager.core.model.Account
import com.darshanmakwana.expensemanager.core.model.Resource
import com.darshanmakwana.expensemanager.core.repository.AccountRepository

class AddAccountUseCase(
    private val repository: AccountRepository,
    private val checkAccountValidationUseCase: CheckAccountValidationUseCase,
) {
    suspend operator fun invoke(account: Account): Resource<Boolean> = when (val validationResult = checkAccountValidationUseCase(account)) {
        is Resource.Error -> {
            validationResult
        }

        is Resource.Success -> {
            repository.addAccount(account)
        }
    }
}
