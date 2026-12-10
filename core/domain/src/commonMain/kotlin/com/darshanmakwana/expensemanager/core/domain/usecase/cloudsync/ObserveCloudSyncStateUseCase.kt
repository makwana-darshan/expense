package com.darshanmakwana.expensemanager.core.domain.usecase.cloudsync

import com.darshanmakwana.expensemanager.core.model.CloudSyncState
import com.darshanmakwana.expensemanager.core.repository.CloudSyncRepository
import kotlinx.coroutines.flow.Flow

class ObserveCloudSyncStateUseCase(
    private val repository: CloudSyncRepository,
) {
    operator fun invoke(): Flow<CloudSyncState> = repository.observeSyncState()
}
