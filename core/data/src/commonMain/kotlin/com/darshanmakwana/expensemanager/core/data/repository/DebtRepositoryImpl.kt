package com.darshanmakwana.expensemanager.core.data.repository

import com.darshanmakwana.expensemanager.core.database.dao.DebtDao
import com.darshanmakwana.expensemanager.core.database.entity.DebtEntryEntity
import com.darshanmakwana.expensemanager.core.database.entity.DebtPersonEntity
import com.darshanmakwana.expensemanager.core.foundation.AppCoroutineDispatchers
import com.darshanmakwana.expensemanager.core.model.DebtEntry
import com.darshanmakwana.expensemanager.core.model.DebtEntryKind
import com.darshanmakwana.expensemanager.core.model.DebtPerson
import com.darshanmakwana.expensemanager.core.repository.CloudSyncChangeObserver
import com.darshanmakwana.expensemanager.core.repository.DebtRepository
import com.darshanmakwana.expensemanager.core.repository.NoOpCloudSyncChangeObserver
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class DebtRepositoryImpl(
    private val dao: DebtDao,
    private val dispatchers: AppCoroutineDispatchers,
    private val cloudSyncObserver: CloudSyncChangeObserver = NoOpCloudSyncChangeObserver,
) : DebtRepository {

    override fun getPeople(): Flow<List<DebtPerson>> = dao.getPeople().map { people -> people.map { it.toDomain() } }

    override fun getEntries(): Flow<List<DebtEntry>> = dao.getEntries().map { entries -> entries.mapNotNull { it.toDomain() } }

    override fun getEntries(personId: String): Flow<List<DebtEntry>> = dao.getEntriesForPerson(personId).map { entries -> entries.mapNotNull { it.toDomain() } }

    override suspend fun getAllEntries(): List<DebtEntry> = withContext(dispatchers.io) {
        dao.getEntriesOnce().mapNotNull { it.toDomain() }
    }

    override suspend fun findPerson(id: String): DebtPerson? = withContext(dispatchers.io) {
        dao.findPerson(id)?.toDomain()
    }

    override suspend fun findEntry(id: String): DebtEntry? = withContext(dispatchers.io) {
        dao.findEntry(id)?.toDomain()
    }

    override suspend fun savePerson(person: DebtPerson) = withContext(dispatchers.io) {
        if (dao.findPerson(person.id) == null) {
            dao.upsertPerson(person.toEntity())
        } else {
            dao.updatePerson(person.toEntity())
        }
        cloudSyncObserver.onDebtPersonUpserted(person)
    }

    override suspend fun deletePerson(id: String) = withContext(dispatchers.io) {
        val entries = dao.getEntriesForPersonOnce(id).mapNotNull { it.toDomain() }
        dao.deletePerson(id)
        cloudSyncObserver.onDebtPersonDeleted(id, entries)
    }

    override suspend fun addEntry(entry: DebtEntry) = withContext(dispatchers.io) {
        dao.insertEntry(entry.toEntity())
        cloudSyncObserver.onDebtEntryAdded(entry)
    }

    override suspend fun updateEntry(entry: DebtEntry): Boolean = withContext(dispatchers.io) {
        val previous = dao.findEntry(entry.id)?.toDomain()
        val updated = dao.updateEntry(entry.toEntity())
        if (updated) {
            cloudSyncObserver.onDebtEntryUpdated(previous, entry)
        }
        updated
    }

    override suspend fun deleteEntry(id: String) = withContext(dispatchers.io) {
        val existing = dao.findEntry(id)?.toDomain()
        dao.deleteEntry(id)
        if (existing != null) {
            cloudSyncObserver.onDebtEntryDeleted(existing)
        }
    }
}

internal fun DebtPersonEntity.toDomain() = DebtPerson(
    id = id,
    name = name,
    createdOn = createdOn,
    updatedOn = updatedOn,
)

internal fun DebtPerson.toEntity() = DebtPersonEntity(
    id = id,
    name = name,
    createdOn = createdOn,
    updatedOn = updatedOn,
)

/** Null for a kind this version doesn't know (a backup from a newer app); it's skipped. */
internal fun DebtEntryEntity.toDomain(): DebtEntry? {
    val kind = DebtEntryKind.entries.find { it.name == kind } ?: return null
    return DebtEntry(
        id = id,
        personId = personId,
        kind = kind,
        amountMilli = amountMilli,
        accountId = accountId,
        date = date,
        dueDate = dueDate,
        note = note,
        createdOn = createdOn,
        updatedOn = updatedOn,
    )
}

internal fun DebtEntry.toEntity() = DebtEntryEntity(
    id = id,
    personId = personId,
    kind = kind.name,
    amountMilli = amountMilli,
    accountId = accountId,
    date = date,
    dueDate = dueDate,
    note = note,
    createdOn = createdOn,
    updatedOn = updatedOn,
)
