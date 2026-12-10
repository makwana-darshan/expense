package com.darshanmakwana.expensemanager.core.repository

import com.darshanmakwana.expensemanager.core.model.CloudSyncState
import com.darshanmakwana.expensemanager.core.model.CloudSyncUser
import com.darshanmakwana.expensemanager.core.model.Resource
import kotlinx.coroutines.flow.Flow

interface CloudSyncRepository {

    fun observeSyncState(): Flow<CloudSyncState>

    suspend fun signInWithGoogleIdToken(idToken: String): Resource<CloudSyncUser>

    suspend fun signInWithEmail(email: String, password: String): Resource<CloudSyncUser>

    suspend fun signUpWithEmail(email: String, password: String): Resource<CloudSyncUser>

    suspend fun signOut(): Resource<Unit>

    suspend fun syncNow(): Resource<Unit>

    suspend fun setAutoSyncEnabled(enabled: Boolean)

    fun syncOnAppOpen()

    fun startRealtimeSync()

    fun stopRealtimeSync()
}
