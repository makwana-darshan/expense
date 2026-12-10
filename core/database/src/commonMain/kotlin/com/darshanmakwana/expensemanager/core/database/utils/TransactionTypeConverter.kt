package com.darshanmakwana.expensemanager.core.database.utils

import androidx.room3.ColumnTypeConverter
import com.darshanmakwana.expensemanager.core.model.TransactionType

object TransactionTypeConverter {

    @ColumnTypeConverter
    fun ordinalToTransactionType(value: Int?): TransactionType? = value?.let { TransactionType.entries[it] }

    @ColumnTypeConverter
    fun transactionTypeToOrdinal(transactionType: TransactionType?): Int? = transactionType?.ordinal
}
