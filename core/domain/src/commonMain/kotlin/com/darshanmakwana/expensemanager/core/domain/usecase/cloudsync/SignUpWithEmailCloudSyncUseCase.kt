package com.darshanmakwana.expensemanager.core.domain.usecase.cloudsync

import com.darshanmakwana.expensemanager.core.model.CloudSyncUser
import com.darshanmakwana.expensemanager.core.model.Resource
import com.darshanmakwana.expensemanager.core.repository.CloudSyncRepository

class SignUpWithEmailCloudSyncUseCase(
    private val repository: CloudSyncRepository,
) {
    suspend operator fun invoke(email: String, password: String): Resource<CloudSyncUser> {
        if (email.isBlank() || password.length < 6) {
            return Resource.Error(IllegalArgumentException("Enter a valid email and a password of at least 6 characters"))
        }
        return repository.signUpWithEmail(email, password)
    }
}
