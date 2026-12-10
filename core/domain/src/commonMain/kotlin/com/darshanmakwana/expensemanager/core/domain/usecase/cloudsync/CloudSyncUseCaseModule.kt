package com.darshanmakwana.expensemanager.core.domain.usecase.cloudsync

import org.koin.dsl.module

val CloudSyncUseCaseModule = module {
    single { ObserveCloudSyncStateUseCase(get()) }
    single { SignInWithGoogleCloudSyncUseCase(get()) }
    single { SignInWithEmailCloudSyncUseCase(get()) }
    single { SignUpWithEmailCloudSyncUseCase(get()) }
    single { SignOutCloudSyncUseCase(get()) }
    single { TriggerCloudSyncUseCase(get()) }
    single { SyncCloudOnAppOpenUseCase(get()) }
    single { SetAutoSyncEnabledUseCase(get()) }
}
