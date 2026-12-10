package com.darshanmakwana.expensemanager.core.domain.usecase.cloudsync

import com.darshanmakwana.expensemanager.core.model.CloudSyncUser
import com.darshanmakwana.expensemanager.core.model.Resource
import com.darshanmakwana.expensemanager.core.repository.CloudSyncRepository

class SignInWithEmailCloudSyncUseCase(
    private val repository: CloudSyncRepository,
) {
    suspend operator fun invoke(email: String, password: String): Resource<CloudSyncUser> {
        if (email.isBlank() || password.isBlank()) {
            return Resource.Error(IllegalArgumentException("Email and password are required"))
        }
        return repository.signInWithEmail(email, password)
    }
}
