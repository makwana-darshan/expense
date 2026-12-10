package com.darshanmakwana.expensemanager.core.domain.usecase.cloudsync

import com.darshanmakwana.expensemanager.core.model.CloudSyncUser
import com.darshanmakwana.expensemanager.core.model.Resource
import com.darshanmakwana.expensemanager.core.repository.CloudSyncRepository

class SignInWithGoogleCloudSyncUseCase(
    private val repository: CloudSyncRepository,
) {
    suspend operator fun invoke(idToken: String): Resource<CloudSyncUser> {
        if (idToken.isBlank()) {
            return Resource.Error(IllegalArgumentException("Google ID token cannot be blank"))
        }
        return repository.signInWithGoogleIdToken(idToken)
    }
}
