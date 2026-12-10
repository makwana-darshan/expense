package com.darshanmakwana.expensemanager.core.domain.usecase.budget

import com.darshanmakwana.expensemanager.core.model.Budget
import com.darshanmakwana.expensemanager.core.model.Resource
import com.darshanmakwana.expensemanager.core.repository.BudgetRepository

class FindBudgetByIdUseCase(private val repository: BudgetRepository) {

    suspend operator fun invoke(budgetId: String?): Resource<Budget> {
        if (budgetId.isNullOrBlank()) {
            return Resource.Error(Exception("Provide valid budget id value"))
        }

        return repository.findBudgetById(budgetId)
    }
}
