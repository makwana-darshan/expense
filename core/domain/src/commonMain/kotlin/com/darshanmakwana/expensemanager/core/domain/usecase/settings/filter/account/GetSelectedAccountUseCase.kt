package com.darshanmakwana.expensemanager.core.domain.usecase.settings.filter.account

import com.darshanmakwana.expensemanager.core.domain.usecase.account.FindAccountByIdUseCase
import com.darshanmakwana.expensemanager.core.model.Account
import com.darshanmakwana.expensemanager.core.model.Resource
import com.darshanmakwana.expensemanager.core.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class GetSelectedAccountUseCase(
    private val settingsRepository: SettingsRepository,
    private val findAccountByIdUseCase: FindAccountByIdUseCase,
) {

    operator fun invoke(): Flow<List<Account>?> {
        return settingsRepository.getAccounts().map { accountIds ->
            return@map buildList<Account> {
                if (accountIds?.isNotEmpty() == true) {
                    repeat(accountIds.size) {
                        val accountId = accountIds[it]
                        when (val response = findAccountByIdUseCase.invoke(accountId)) {
                            is Resource.Error -> Unit

                            is Resource.Success -> {
                                add(response.data)
                            }
                        }
                    }
                }
            }
        }
    }
}
