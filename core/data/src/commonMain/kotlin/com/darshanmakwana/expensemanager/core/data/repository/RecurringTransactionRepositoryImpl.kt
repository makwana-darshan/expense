package com.darshanmakwana.expensemanager.core.data.repository

import com.darshanmakwana.expensemanager.core.data.mappers.toDomainModel
import com.darshanmakwana.expensemanager.core.data.mappers.toEntityModel
import com.darshanmakwana.expensemanager.core.database.dao.RecurringTransactionDao
import com.darshanmakwana.expensemanager.core.foundation.AppCoroutineDispatchers
import com.darshanmakwana.expensemanager.core.model.RecurringTransaction
import com.darshanmakwana.expensemanager.core.repository.CloudSyncChangeObserver
import com.darshanmakwana.expensemanager.core.repository.NoOpCloudSyncChangeObserver
import com.darshanmakwana.expensemanager.core.repository.RecurringTransactionRepository
import kotlin.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class RecurringTransactionRepositoryImpl(
    private val dao: RecurringTransactionDao,
    private val dispatchers: AppCoroutineDispatchers,
    private val cloudSyncObserver: CloudSyncChangeObserver = NoOpCloudSyncChangeObserver,
) : RecurringTransactionRepository {

    override fun getAll(): Flow<List<RecurringTransaction>> = dao.getAll().map { entities -> entities.mapNotNull { it.toDomainModel() } }

    override suspend fun getDue(dueBefore: Instant): List<RecurringTransaction> = withContext(dispatchers.io) {
        dao.getDue(dueBefore).mapNotNull { it.toDomainModel() }
    }

    override suspend fun findById(id: String): RecurringTransaction? = withContext(dispatchers.io) {
        dao.findById(id)?.toDomainModel()
    }

    override suspend fun add(recurring: RecurringTransaction) = withContext(dispatchers.io) {
        dao.insert(recurring.toEntityModel())
        cloudSyncObserver.onRecurringUpserted(recurring)
    }

    override suspend fun update(recurring: RecurringTransaction) = withContext(dispatchers.io) {
        dao.update(recurring.toEntityModel())
        cloudSyncObserver.onRecurringUpserted(recurring)
    }

    override suspend fun delete(id: String) = withContext(dispatchers.io) {
        dao.deleteById(id)
        cloudSyncObserver.onRecurringDeleted(id)
    }

    override suspend fun advance(id: String, nextOccurrence: Int, nextDueDate: Instant, updatedOn: Instant) = withContext(dispatchers.io) {
        dao.advance(id, nextOccurrence, nextDueDate, updatedOn)
        dao.findById(id)?.toDomainModel()?.let { updated ->
            cloudSyncObserver.onRecurringUpserted(updated)
        }
        Unit
    }

    override suspend fun replace(oldId: String, replacement: RecurringTransaction) = withContext(dispatchers.io) {
        dao.replace(oldId, replacement.toEntityModel())
        cloudSyncObserver.onRecurringDeleted(oldId)
        cloudSyncObserver.onRecurringUpserted(replacement)
    }
}
