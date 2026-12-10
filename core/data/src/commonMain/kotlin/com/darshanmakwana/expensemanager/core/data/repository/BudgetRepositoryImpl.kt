package com.darshanmakwana.expensemanager.core.data.repository

import com.darshanmakwana.expensemanager.core.data.mappers.toDomainModel
import com.darshanmakwana.expensemanager.core.data.mappers.toEntityModel
import com.darshanmakwana.expensemanager.core.database.dao.BudgetDao
import com.darshanmakwana.expensemanager.core.database.entity.BudgetEntity
import com.darshanmakwana.expensemanager.core.foundation.AppCoroutineDispatchers
import com.darshanmakwana.expensemanager.core.model.Budget
import com.darshanmakwana.expensemanager.core.model.Resource
import com.darshanmakwana.expensemanager.core.repository.BudgetRepository
import com.darshanmakwana.expensemanager.core.repository.CloudSyncChangeObserver
import com.darshanmakwana.expensemanager.core.repository.NoOpCloudSyncChangeObserver
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class BudgetRepositoryImpl(
    private val budgetDao: BudgetDao,
    private val dispatchers: AppCoroutineDispatchers,
    private val cloudSyncObserver: CloudSyncChangeObserver = NoOpCloudSyncChangeObserver,
) : BudgetRepository {

    override fun getBudgets(): Flow<List<Budget>> {
        return budgetDao.getBudgets().map { budgets ->
            return@map budgets.map { budget ->
                val accounts = budgetDao.getBudgetAccounts(budget.id)
                val categories = budgetDao.getBudgetCategories(budget.id)
                budget.toDomainModel(
                    accounts = accounts.map { it.accountId },
                    categories = categories.map { it.categoryId },
                )
            }
        }
    }

    override fun findBudgetByIdFlow(budgetId: String): Flow<Budget?> = budgetDao.findByIdFlow(budgetId).map {
        it?.let {
            convertBudgetModel(it)
        }
    }

    override suspend fun findBudgetById(budgetId: String): Resource<Budget> = withContext(dispatchers.io) {
        return@withContext try {
            val budget = budgetDao.findById(budgetId)
            if (budget != null) {
                Resource.Success(convertBudgetModel(budget))
            } else {
                Resource.Error(NoSuchElementException("Budget $budgetId not found"))
            }
        } catch (e: Exception) {
            Resource.Error(e)
        }
    }

    private suspend fun convertBudgetModel(budget: BudgetEntity): Budget {
        val accounts = budgetDao.getBudgetAccounts(budget.id)
        val categories = budgetDao.getBudgetCategories(budget.id)
        return budget.toDomainModel(
            accounts = accounts.map { it.accountId },
            categories = categories.map { it.categoryId },
        )
    }

    override suspend fun addBudget(budget: Budget): Resource<Boolean> = withContext(dispatchers.io) {
        return@withContext try {
            val response = budgetDao.insertBudget(
                budget.toEntityModel(),
                budget.categories,
                budget.accounts,
            )
            if (response != -1L) {
                cloudSyncObserver.onBudgetUpserted(budget)
            }
            Resource.Success(response != -1L)
        } catch (exception: Exception) {
            Resource.Error(exception)
        }
    }

    override suspend fun updateBudget(budget: Budget): Resource<Boolean> = withContext(dispatchers.io) {
        return@withContext try {
            budgetDao.updateBudget(
                budget.toEntityModel(),
                budget.categories,
                budget.accounts,
            )
            cloudSyncObserver.onBudgetUpserted(budget)
            Resource.Success(true)
        } catch (exception: Exception) {
            Resource.Error(exception)
        }
    }

    override suspend fun deleteBudget(budget: Budget): Resource<Boolean> = withContext(dispatchers.io) {
        return@withContext try {
            val response = budgetDao.delete(budget.toEntityModel())
            if (response > 0) {
                cloudSyncObserver.onBudgetDeleted(budget.id)
            }
            Resource.Success(response > 0)
        } catch (exception: Exception) {
            Resource.Error(exception)
        }
    }
}
