package com.darshanmakwana.expensemanager.core.data.repository

import com.darshanmakwana.expensemanager.core.datastore.TransactionListFilterDataStore
import com.darshanmakwana.expensemanager.core.foundation.AppCoroutineDispatchers
import com.darshanmakwana.expensemanager.core.model.AmountRange
import com.darshanmakwana.expensemanager.core.model.Resource
import com.darshanmakwana.expensemanager.core.repository.TransactionListFilterRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class TransactionListFilterRepositoryImpl(
    private val dataStore: TransactionListFilterDataStore,
    private val dispatchers: AppCoroutineDispatchers,
) : TransactionListFilterRepository {

    override fun getAmountRange(): Flow<AmountRange> = dataStore.getAmountRange()

    override suspend fun setAmountRange(range: AmountRange): Resource<Boolean> = withContext(dispatchers.io) {
        dataStore.setAmountRange(range)
        return@withContext Resource.Success(true)
    }
}
