package com.darshanmakwana.expensemanager.core.data.repository

import com.darshanmakwana.expensemanager.core.data.repository.security.PinHasher
import com.darshanmakwana.expensemanager.core.datastore.SettingsDataStore
import com.darshanmakwana.expensemanager.core.foundation.AppCoroutineDispatchers
import com.darshanmakwana.expensemanager.core.model.DashboardSection
import com.darshanmakwana.expensemanager.core.model.LandingPage
import com.darshanmakwana.expensemanager.core.model.Resource
import com.darshanmakwana.expensemanager.core.model.TransactionType
import com.darshanmakwana.expensemanager.core.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class SettingsRepositoryImpl(
    private val dataStore: SettingsDataStore,
    private val dispatchers: AppCoroutineDispatchers,
) : SettingsRepository {
    override fun getTransactionTypes(): Flow<List<TransactionType>?> = dataStore.getTransactionType()

    override suspend fun setTransactionTypes(transactionTypes: List<TransactionType>?): Resource<Boolean> = withContext(dispatchers.io) {
        dataStore.setTransactionType(transactionTypes)
        return@withContext Resource.Success(true)
    }

    override fun getAccounts(): Flow<List<String>?> = dataStore.getAccounts()

    override suspend fun setAccounts(accounts: List<String>?): Resource<Boolean> = withContext(dispatchers.io) {
        dataStore.setAccounts(accounts)
        return@withContext Resource.Success(true)
    }

    override fun getCategories(): Flow<List<String>?> = dataStore.getCategories()

    override suspend fun setCategories(categories: List<String>?): Resource<Boolean> = withContext(dispatchers.io) {
        dataStore.setCategories(categories)
        return@withContext Resource.Success(true)
    }

    override fun isPreloaded(): Flow<Boolean> = dataStore.isPreloaded()

    override suspend fun setPreloaded(preloaded: Boolean): Resource<Boolean> = withContext(dispatchers.io) {
        dataStore.setPreloaded(preloaded)
        return@withContext Resource.Success(true)
    }

    override fun isOnboardingCompleted(): Flow<Boolean> = dataStore.isOnboardingCompleted()

    override suspend fun setOnboardingCompleted(isOnboardingCompleted: Boolean): Resource<Boolean> = withContext(dispatchers.io) {
        dataStore.setOnboardingCompleted(isOnboardingCompleted)
        return@withContext Resource.Success(true)
    }

    override fun getDefaultAccount(): Flow<String?> = dataStore.getDefaultAccount()

    override suspend fun setDefaultAccount(accountId: String): Resource<Boolean> = withContext(dispatchers.io) {
        dataStore.setDefaultAccount(accountId)
        return@withContext Resource.Success(true)
    }

    override fun getDefaultExpenseCategory(): Flow<String?> = dataStore.getDefaultExpenseCategory()

    override suspend fun setDefaultExpenseCategory(categoryId: String): Resource<Boolean> = withContext(dispatchers.io) {
        dataStore.setDefaultExpenseCategory(categoryId)
        return@withContext Resource.Success(true)
    }

    override fun getDefaultIncomeCategory(): Flow<String?> = dataStore.getDefaultIncomeCategory()

    override suspend fun setDefaultIncomeCategory(categoryId: String): Resource<Boolean> = withContext(dispatchers.io) {
        dataStore.setDefaultIncomeCategory(categoryId)
        return@withContext Resource.Success(true)
    }

    override fun getHomeSummaryCompact(): Flow<Boolean> = dataStore.getHomeSummaryCompact()

    override suspend fun setHomeSummaryCompact(compact: Boolean): Resource<Boolean> = withContext(dispatchers.io) {
        dataStore.setHomeSummaryCompact(compact)
        return@withContext Resource.Success(true)
    }

    override fun getLandingPage(): Flow<LandingPage> = dataStore.getLandingPage().map { LandingPage.fromStored(it) }

    override suspend fun setLandingPage(page: LandingPage): Resource<Boolean> = withContext(dispatchers.io) {
        dataStore.setLandingPage(page.name)
        return@withContext Resource.Success(true)
    }

    override fun getDashboardOrder(): Flow<List<DashboardSection>> = dataStore.getDashboardOrder().map { DashboardSection.fromStored(it) }

    override suspend fun setDashboardOrder(order: List<DashboardSection>): Resource<Boolean> = withContext(dispatchers.io) {
        dataStore.setDashboardOrder(order.map { it.name })
        return@withContext Resource.Success(true)
    }

    override fun isAppLockEnabled(): Flow<Boolean> = dataStore.isAppLockEnabled()

    override suspend fun setAppLockEnabled(enabled: Boolean): Resource<Boolean> = withContext(dispatchers.io) {
        dataStore.setAppLockEnabled(enabled)
        return@withContext Resource.Success(true)
    }

    override fun isAppLockPinSet(): Flow<Boolean> = dataStore.getAppLockPinHash().map { !it.isNullOrBlank() }

    override suspend fun setAppLockPin(pin: String): Resource<Boolean> = withContext(dispatchers.computation) {
        if (!PinHasher.isValidPin(pin)) {
            return@withContext Resource.Error(IllegalArgumentException("PIN must be ${PinHasher.PIN_LENGTH} digits"))
        }
        val hashed = PinHasher.hash(pin)
        withContext(dispatchers.io) {
            dataStore.setAppLockPinHash(hashed)
        }
        return@withContext Resource.Success(true)
    }

    override suspend fun verifyAppLockPin(pin: String): Boolean = withContext(dispatchers.computation) {
        val stored = withContext(dispatchers.io) {
            dataStore.getAppLockPinHash().first()
        } ?: return@withContext false
        PinHasher.verify(pin, stored)
    }

    override suspend fun clearAppLockPin(): Resource<Boolean> = withContext(dispatchers.io) {
        dataStore.setAppLockPinHash(null)
        return@withContext Resource.Success(true)
    }

    override fun isAppLockBiometricEnabled(): Flow<Boolean> = dataStore.isAppLockBiometricEnabled()

    override suspend fun setAppLockBiometricEnabled(enabled: Boolean): Resource<Boolean> = withContext(dispatchers.io) {
        dataStore.setAppLockBiometricEnabled(enabled)
        return@withContext Resource.Success(true)
    }

    override fun isScreenshotBlocked(): Flow<Boolean> = dataStore.isScreenshotBlocked()

    override suspend fun setScreenshotBlocked(blocked: Boolean): Resource<Boolean> = withContext(dispatchers.io) {
        dataStore.setScreenshotBlocked(blocked)
        return@withContext Resource.Success(true)
    }

    override fun isAutoOpenCalculator(): Flow<Boolean> = dataStore.isAutoOpenCalculator()

    override suspend fun setAutoOpenCalculator(enabled: Boolean): Resource<Boolean> = withContext(dispatchers.io) {
        dataStore.setAutoOpenCalculator(enabled)
        return@withContext Resource.Success(true)
    }

    override fun getUserName(): Flow<String?> = dataStore.getUserName()

    override suspend fun setUserName(name: String?): Resource<Boolean> = withContext(dispatchers.io) {
        dataStore.setUserName(name)
        return@withContext Resource.Success(true)
    }

    override fun isUserNamePrompted(): Flow<Boolean> = dataStore.isUserNamePrompted()

    override suspend fun setUserNamePrompted(prompted: Boolean): Resource<Boolean> = withContext(dispatchers.io) {
        dataStore.setUserNamePrompted(prompted)
        return@withContext Resource.Success(true)
    }
}
