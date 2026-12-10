package com.darshanmakwana.expensemanager.core.model

import androidx.compose.runtime.Stable

enum class CloudSyncStatus {
    SIGNED_OUT,
    IDLE,
    SYNCING,
    REALTIME_ACTIVE,
    ERROR,
}

@Stable
data class CloudSyncUser(
    val uid: String,
    val email: String? = null,
    val displayName: String? = null,
    val photoUrl: String? = null,
)

@Stable
data class CloudSyncState(
    val user: CloudSyncUser? = null,
    val isEnabled: Boolean = false,
    val isAutoSyncEnabled: Boolean = true,
    val status: CloudSyncStatus = CloudSyncStatus.SIGNED_OUT,
    val lastSyncedAt: Long? = null,
    val pendingChangesCount: Int = 0,
    val errorMessage: String? = null,
) {
    val isSignedIn: Boolean get() = user != null
}
