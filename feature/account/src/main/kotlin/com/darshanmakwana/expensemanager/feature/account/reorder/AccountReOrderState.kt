package com.darshanmakwana.expensemanager.feature.account.reorder

import com.darshanmakwana.expensemanager.core.model.Account

data class AccountReOrderState(
    val accounts: List<Account>,
    val showSaveButton: Boolean,
)
