package com.darshanmakwana.expensemanager.core.domain.usecase.account

import com.darshanmakwana.expensemanager.core.model.AccountDeleteImpact
import com.darshanmakwana.expensemanager.core.model.Resource
import com.darshanmakwana.expensemanager.core.repository.AccountRepository

class GetAccountDeleteImpactUseCase(private val repository: AccountRepository) {

    suspend operator fun invoke(accountId: String): Resource<AccountDeleteImpact> = repository.getAccountDeleteImpact(accountId)
}
