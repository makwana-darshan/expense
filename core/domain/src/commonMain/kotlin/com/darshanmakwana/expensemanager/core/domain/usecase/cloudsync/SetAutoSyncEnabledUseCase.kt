package com.darshanmakwana.expensemanager.core.domain.usecase.cloudsync

import com.darshanmakwana.expensemanager.core.repository.CloudSyncRepository

class SetAutoSyncEnabledUseCase(
    private val repository: CloudSyncRepository,
) {
    suspend operator fun invoke(enabled: Boolean) = repository.setAutoSyncEnabled(enabled)
}
