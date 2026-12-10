package com.darshanmakwana.expensemanager.feature.budget.create

import androidx.compose.runtime.Stable
import com.darshanmakwana.expensemanager.core.model.AccountUiModel
import com.darshanmakwana.expensemanager.core.model.BudgetPeriod
import com.darshanmakwana.expensemanager.core.model.Category
import com.darshanmakwana.expensemanager.core.model.Currency
import com.darshanmakwana.expensemanager.core.model.TextFieldValue
import kotlin.time.Instant

@Stable
data class BudgetCreateState(
    val isLoading: Boolean,
    /** Optional; empty shows the automatic name, which the field offers as its hint. */
    val name: TextFieldValue<String> = TextFieldValue(value = "", onValueChange = null),
    val amount: TextFieldValue<String>,
    val month: TextFieldValue<Instant>,
    val periodType: BudgetPeriod = BudgetPeriod.MONTHLY,
    val isAllAccountSelected: Boolean,
    val selectedAccounts: List<AccountUiModel>,
    val isAllCategorySelected: Boolean,
    val selectedCategories: List<Category>,
    val currency: Currency,
    val showDeleteButton: Boolean,
    val showDeleteDialog: Boolean,
    val showAccountSelectionDialog: Boolean,
    val showCategorySelectionDialog: Boolean,
    val showMonthSelection: Boolean,
)
