package com.darshanmakwana.expensemanager.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlin.math.abs
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class PendingSyncQueue(
    val upserts: Map<String, Long> = emptyMap(),
    val deletes: Map<String, Long> = emptyMap(),
    val accountDeltas: Map<String, Double> = emptyMap(),
) {
    val totalPendingCount: Int
        get() = upserts.size + deletes.size + accountDeltas.count { abs(it.value) >= 1e-9 }

    fun isEmpty(): Boolean = totalPendingCount == 0
}

data class CloudSyncLocalMetadata(
    val isEnabled: Boolean = false,
    val autoSyncEnabled: Boolean = true,
    val lastSyncedUid: String? = null,
    val lastSyncedAt: Long? = null,
    val userEmail: String? = null,
    val userDisplayName: String? = null,
    val userPhotoUrl: String? = null,
    val pendingQueue: PendingSyncQueue = PendingSyncQueue(),
)

/**
 * Device-local cloud sync metadata and offline pending queue (stored in [DeviceLocalStore],
 * excluded from Android Auto Backup so another device starts with its own sync cursor).
 */
class CloudSyncDataStore(
    private val dataStore: DataStore<Preferences>,
) {
    private val json = Json { ignoreUnknownKeys = true }

    fun observeMetadata(): Flow<CloudSyncLocalMetadata> = dataStore.data.map { prefs ->
        CloudSyncLocalMetadata(
            isEnabled = prefs[KEY_ENABLED] ?: false,
            autoSyncEnabled = prefs[KEY_AUTO_SYNC_ENABLED] ?: true,
            lastSyncedUid = prefs[KEY_LAST_SYNCED_UID],
            lastSyncedAt = prefs[KEY_LAST_SYNCED_AT],
            userEmail = prefs[KEY_USER_EMAIL],
            userDisplayName = prefs[KEY_USER_DISPLAY_NAME],
            userPhotoUrl = prefs[KEY_USER_PHOTO_URL],
            pendingQueue = decodeQueue(prefs[KEY_PENDING_QUEUE_JSON]),
        )
    }

    suspend fun setAutoSyncEnabled(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[KEY_AUTO_SYNC_ENABLED] = enabled
        }
    }

    suspend fun getMetadata(): CloudSyncLocalMetadata = observeMetadata().first()

    suspend fun setSignedInSession(
        uid: String,
        email: String?,
        displayName: String?,
        photoUrl: String?,
    ) {
        dataStore.edit { prefs ->
            prefs[KEY_ENABLED] = true
            val previousUid = prefs[KEY_LAST_SYNCED_UID]
            if (previousUid != null && previousUid != uid) {
                prefs.remove(KEY_LAST_SYNCED_AT)
                prefs.remove(KEY_PENDING_QUEUE_JSON)
            }
            prefs[KEY_LAST_SYNCED_UID] = uid
            if (email != null) prefs[KEY_USER_EMAIL] = email else prefs.remove(KEY_USER_EMAIL)
            if (displayName != null) prefs[KEY_USER_DISPLAY_NAME] = displayName else prefs.remove(KEY_USER_DISPLAY_NAME)
            if (photoUrl != null) prefs[KEY_USER_PHOTO_URL] = photoUrl else prefs.remove(KEY_USER_PHOTO_URL)
        }
    }

    suspend fun recordSyncCompleted(uid: String, syncedAtMillis: Long) {
        dataStore.edit { prefs ->
            prefs[KEY_ENABLED] = true
            prefs[KEY_LAST_SYNCED_UID] = uid
            prefs[KEY_LAST_SYNCED_AT] = syncedAtMillis
        }
    }

    suspend fun enqueueUpsert(collection: String, id: String, updatedAt: Long) {
        updatePendingQueue { queue ->
            val key = opKey(collection, id)
            val newUpserts = queue.upserts.toMutableMap().apply { put(key, updatedAt) }
            val newDeletes = queue.deletes.toMutableMap().apply { remove(key) }
            queue.copy(upserts = newUpserts, deletes = newDeletes)
        }
    }

    suspend fun enqueueDelete(collection: String, id: String, deletedAt: Long) {
        updatePendingQueue { queue ->
            val key = opKey(collection, id)
            val newUpserts = queue.upserts.toMutableMap().apply { remove(key) }
            val newDeletes = queue.deletes.toMutableMap().apply { put(key, deletedAt) }
            queue.copy(upserts = newUpserts, deletes = newDeletes)
        }
    }

    suspend fun addAccountDelta(accountId: String, delta: Double) {
        if (abs(delta) < 1e-9) return
        updatePendingQueue { queue ->
            val newDeltas = queue.accountDeltas.toMutableMap()
            val updated = (newDeltas[accountId] ?: 0.0) + delta
            if (abs(updated) < 1e-9) {
                newDeltas.remove(accountId)
            } else {
                newDeltas[accountId] = updated
            }
            queue.copy(accountDeltas = newDeltas)
        }
    }

    suspend fun clearPendingUpsert(collection: String, id: String, expectedTimestamp: Long) {
        updatePendingQueue { queue ->
            val key = opKey(collection, id)
            val current = queue.upserts[key]
            if (current != null && current <= expectedTimestamp) {
                queue.copy(upserts = queue.upserts - key)
            } else {
                queue
            }
        }
    }

    suspend fun clearPendingDelete(collection: String, id: String, expectedTimestamp: Long) {
        updatePendingQueue { queue ->
            val key = opKey(collection, id)
            val current = queue.deletes[key]
            if (current != null && current <= expectedTimestamp) {
                queue.copy(deletes = queue.deletes - key)
            } else {
                queue
            }
        }
    }

    suspend fun clearAccountDelta(accountId: String, appliedDelta: Double) {
        updatePendingQueue { queue ->
            val current = queue.accountDeltas[accountId] ?: return@updatePendingQueue queue
            val remaining = current - appliedDelta
            val newDeltas = queue.accountDeltas.toMutableMap()
            if (abs(remaining) < 1e-9) {
                newDeltas.remove(accountId)
            } else {
                newDeltas[accountId] = remaining
            }
            queue.copy(accountDeltas = newDeltas)
        }
    }

    suspend fun clearAllPending() {
        dataStore.edit { prefs -> prefs.remove(KEY_PENDING_QUEUE_JSON) }
    }

    suspend fun clearSession() {
        dataStore.edit { prefs ->
            prefs[KEY_ENABLED] = false
            prefs.remove(KEY_AUTO_SYNC_ENABLED)
            prefs.remove(KEY_LAST_SYNCED_UID)
            prefs.remove(KEY_LAST_SYNCED_AT)
            prefs.remove(KEY_USER_EMAIL)
            prefs.remove(KEY_USER_DISPLAY_NAME)
            prefs.remove(KEY_USER_PHOTO_URL)
            prefs.remove(KEY_PENDING_QUEUE_JSON)
        }
    }

    private suspend fun updatePendingQueue(transform: (PendingSyncQueue) -> PendingSyncQueue) {
        dataStore.edit { prefs ->
            if (prefs[KEY_ENABLED] != true) return@edit
            val current = decodeQueue(prefs[KEY_PENDING_QUEUE_JSON])
            val updated = transform(current)
            if (updated.isEmpty()) {
                prefs.remove(KEY_PENDING_QUEUE_JSON)
            } else {
                prefs[KEY_PENDING_QUEUE_JSON] = json.encodeToString(PendingSyncQueue.serializer(), updated)
            }
        }
    }

    private fun decodeQueue(raw: String?): PendingSyncQueue {
        if (raw.isNullOrBlank()) return PendingSyncQueue()
        return runCatching {
            json.decodeFromString(PendingSyncQueue.serializer(), raw)
        }.getOrDefault(PendingSyncQueue())
    }

    companion object {
        fun opKey(collection: String, id: String): String = "$collection:$id"

        fun parseOpKey(key: String): Pair<String, String>? {
            val idx = key.indexOf(':')
            if (idx <= 0 || idx >= key.lastIndex) return null
            return key.substring(0, idx) to key.substring(idx + 1)
        }

        private val KEY_ENABLED = booleanPreferencesKey("cloud_sync_enabled")
        private val KEY_AUTO_SYNC_ENABLED = booleanPreferencesKey("cloud_sync_auto_sync_enabled")
        private val KEY_LAST_SYNCED_UID = stringPreferencesKey("cloud_sync_last_uid")
        private val KEY_LAST_SYNCED_AT = longPreferencesKey("cloud_sync_last_synced_at")
        private val KEY_USER_EMAIL = stringPreferencesKey("cloud_sync_user_email")
        private val KEY_USER_DISPLAY_NAME = stringPreferencesKey("cloud_sync_user_display_name")
        private val KEY_USER_PHOTO_URL = stringPreferencesKey("cloud_sync_user_photo_url")
        private val KEY_PENDING_QUEUE_JSON = stringPreferencesKey("cloud_sync_pending_queue")
    }
}
