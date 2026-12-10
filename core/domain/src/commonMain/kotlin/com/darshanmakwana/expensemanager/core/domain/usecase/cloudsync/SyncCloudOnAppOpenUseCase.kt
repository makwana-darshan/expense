package com.darshanmakwana.expensemanager.core.domain.usecase.cloudsync

import com.darshanmakwana.expensemanager.core.repository.CloudSyncRepository

class SyncCloudOnAppOpenUseCase(
    private val repository: CloudSyncRepository,
) {
    operator fun invoke() = repository.syncOnAppOpen()
}
