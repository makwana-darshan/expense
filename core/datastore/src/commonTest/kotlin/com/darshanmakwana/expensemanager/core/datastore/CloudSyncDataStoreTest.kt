package com.darshanmakwana.expensemanager.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.test.runTest

class CloudSyncDataStoreTest {

    private class InMemoryPreferencesDataStore : DataStore<Preferences> {
        private val mutex = Mutex()
        private val state = MutableStateFlow(emptyPreferences())

        override val data: Flow<Preferences> = state

        override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences): Preferences = mutex.withLock {
            val updated = transform(state.value)
            state.value = updated
            updated
        }
    }

    @Test
    fun queueNoOpsWhenSignedOut() = runTest {
        val store = CloudSyncDataStore(InMemoryPreferencesDataStore())

        store.enqueueUpsert("accounts", "1", 100L)
        store.addAccountDelta("1", -25.0)

        val meta = store.getMetadata()
        assertFalse(meta.isEnabled)
        assertTrue(meta.pendingQueue.isEmpty())
    }

    @Test
    fun coalescesUpsertsDeletesAndAccountDeltas() = runTest {
        val store = CloudSyncDataStore(InMemoryPreferencesDataStore())
        store.setSignedInSession("uid-1", "a@b.com", "Darshan", null)

        store.enqueueUpsert("transactions", "tx1", 100L)
        store.enqueueUpsert("transactions", "tx1", 200L)
        store.addAccountDelta("acc1", -10.0)
        store.addAccountDelta("acc1", -5.0)
        store.addAccountDelta("acc1", 15.0) // Cancels out to zero

        var queue = store.getMetadata().pendingQueue
        assertEquals(mapOf("transactions:tx1" to 200L), queue.upserts)
        assertTrue(queue.accountDeltas.isEmpty())

        // Delete supersedes upsert for same doc
        store.enqueueDelete("transactions", "tx1", 300L)
        queue = store.getMetadata().pendingQueue
        assertTrue(queue.upserts.isEmpty())
        assertEquals(mapOf("transactions:tx1" to 300L), queue.deletes)

        // Newer timestamp is preserved if clearPending uses stale timestamp
        store.clearPendingDelete("transactions", "tx1", 250L)
        assertEquals(1, store.getMetadata().pendingQueue.deletes.size)

        store.clearPendingDelete("transactions", "tx1", 300L)
        assertTrue(store.getMetadata().pendingQueue.isEmpty())
    }

    @Test
    fun switchingUsersClearsPreviousCursorAndQueue() = runTest {
        val store = CloudSyncDataStore(InMemoryPreferencesDataStore())
        store.setSignedInSession("uid-1", "one@example.com", "One", null)
        store.recordSyncCompleted("uid-1", 5000L)
        store.enqueueUpsert("accounts", "a1", 5100L)

        store.setSignedInSession("uid-2", "two@example.com", "Two", null)
        val meta = store.getMetadata()
        assertEquals("uid-2", meta.lastSyncedUid)
        assertNull(meta.lastSyncedAt)
        assertTrue(meta.pendingQueue.isEmpty())

        store.clearSession()
        val cleared = store.getMetadata()
        assertFalse(cleared.isEnabled)
        assertTrue(cleared.autoSyncEnabled)
        assertNull(cleared.lastSyncedUid)
        assertNull(cleared.userEmail)
    }

    @Test
    fun autoSyncDefaultsToEnabledAndPersistsToggle() = runTest {
        val store = CloudSyncDataStore(InMemoryPreferencesDataStore())
        assertTrue(store.getMetadata().autoSyncEnabled)

        store.setAutoSyncEnabled(false)
        assertFalse(store.getMetadata().autoSyncEnabled)

        store.setAutoSyncEnabled(true)
        assertTrue(store.getMetadata().autoSyncEnabled)
    }
}
