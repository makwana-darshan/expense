package com.darshanmakwana.expensemanager.core.database.utils

import androidx.room3.ColumnTypeConverter
import com.darshanmakwana.expensemanager.core.model.AccountType

object AccountTypeConverter {

    @ColumnTypeConverter
    fun ordinalToAccountType(value: Int?): AccountType? = value?.let { AccountType.entries[value] }

    @ColumnTypeConverter
    fun accountTypeToOrdinal(accountType: AccountType?): Int? = accountType?.ordinal
}
