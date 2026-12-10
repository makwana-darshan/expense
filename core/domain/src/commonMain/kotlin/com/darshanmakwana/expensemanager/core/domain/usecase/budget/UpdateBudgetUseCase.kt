package com.darshanmakwana.expensemanager.core.domain.usecase.budget

import com.darshanmakwana.expensemanager.core.model.Budget
import com.darshanmakwana.expensemanager.core.model.Resource
import com.darshanmakwana.expensemanager.core.repository.BudgetRepository

class UpdateBudgetUseCase(
    private val repository: BudgetRepository,
    private val checkBudgetValidateUseCase: CheckBudgetValidateUseCase,
) {

    suspend operator fun invoke(budget: Budget): Resource<Boolean> = when (val validationResult = checkBudgetValidateUseCase(budget)) {
        is Resource.Error -> {
            validationResult
        }

        is Resource.Success -> {
            repository.updateBudget(budget)
        }
    }
}
