package com.darshanmakwana.expensemanager.core.domain.usecase.cloudsync

import com.darshanmakwana.expensemanager.core.model.Resource
import com.darshanmakwana.expensemanager.core.repository.CloudSyncRepository

class TriggerCloudSyncUseCase(
    private val repository: CloudSyncRepository,
) {
    suspend operator fun invoke(): Resource<Unit> = repository.syncNow()
}
