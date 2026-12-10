package com.darshanmakwana.expensemanager.feature.budget.create

import com.darshanmakwana.expensemanager.core.model.AccountUiModel
import com.darshanmakwana.expensemanager.core.model.BudgetPeriod
import com.darshanmakwana.expensemanager.core.model.Category

sealed class BudgetCreateAction {

    data object ClosePage : BudgetCreateAction()

    data class SelectPeriodType(val periodType: BudgetPeriod) : BudgetCreateAction()

    data object ShowMonthSelection : BudgetCreateAction()

    data object CloseMonthSelection : BudgetCreateAction()

    data object OpenAccountSelectionDialog : BudgetCreateAction()

    data object CloseAccountSelectionDialog : BudgetCreateAction()

    data class SelectAccounts(
        val isAllSelected: Boolean,
        val accounts: List<AccountUiModel>,
    ) : BudgetCreateAction()

    data object OpenCategorySelectionDialog : BudgetCreateAction()

    data object CloseCategorySelectionDialog : BudgetCreateAction()

    data class SelectCategories(
        val isAllSelected: Boolean,
        val categories: List<Category>,
    ) : BudgetCreateAction()

    data object ShowDeleteDialog : BudgetCreateAction()

    data object CloseDeleteDialog : BudgetCreateAction()

    data object Save : BudgetCreateAction()

    data object Delete : BudgetCreateAction()
}
