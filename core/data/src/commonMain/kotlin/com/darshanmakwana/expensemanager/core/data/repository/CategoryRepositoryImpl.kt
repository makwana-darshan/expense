package com.darshanmakwana.expensemanager.core.data.repository

import com.darshanmakwana.expensemanager.core.data.mappers.toDomainModel
import com.darshanmakwana.expensemanager.core.data.mappers.toEntityModel
import com.darshanmakwana.expensemanager.core.database.dao.CategoryDao
import com.darshanmakwana.expensemanager.core.foundation.AppCoroutineDispatchers
import com.darshanmakwana.expensemanager.core.model.Category
import com.darshanmakwana.expensemanager.core.model.Resource
import com.darshanmakwana.expensemanager.core.repository.CategoryRepository
import com.darshanmakwana.expensemanager.core.repository.CloudSyncChangeObserver
import com.darshanmakwana.expensemanager.core.repository.NoOpCloudSyncChangeObserver
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class CategoryRepositoryImpl(
    private val categoryDao: CategoryDao,
    private val dispatchers: AppCoroutineDispatchers,
    private val cloudSyncObserver: CloudSyncChangeObserver = NoOpCloudSyncChangeObserver,
) : CategoryRepository {

    override fun getCategories(): Flow<List<Category>> {
        return categoryDao.getCategories().map { categories ->
            return@map categories.map { it.toDomainModel() }
        }
    }

    override fun findCategoryFlow(categoryId: String): Flow<Category?> = categoryDao.findByIdFlow(categoryId).map {
        it?.toDomainModel()
    }

    override suspend fun getAllCategory(): Resource<List<Category>> = withContext(dispatchers.io) {
        return@withContext try {
            Resource.Success(categoryDao.getAllValues().map { it.toDomainModel() })
        } catch (e: Exception) {
            Resource.Error(e)
        }
    }

    override suspend fun findCategory(categoryId: String): Resource<Category> = withContext(dispatchers.io) {
        return@withContext try {
            val category = categoryDao.findById(categoryId)

            if (category != null) {
                Resource.Success(category.toDomainModel())
            } else {
                Resource.Error(NoSuchElementException("Category $categoryId not found"))
            }
        } catch (e: Exception) {
            Resource.Error(e)
        }
    }

    override suspend fun addCategory(category: Category): Resource<Boolean> = withContext(dispatchers.io) {
        return@withContext try {
            val response = categoryDao.insert(category.toEntityModel())
            if (response != -1L) {
                cloudSyncObserver.onCategoryUpserted(category)
            }
            Resource.Success(response != -1L)
        } catch (exception: Exception) {
            Resource.Error(exception)
        }
    }

    override suspend fun updateCategory(category: Category): Resource<Boolean> = withContext(dispatchers.io) {
        return@withContext try {
            categoryDao.update(category.toEntityModel())
            cloudSyncObserver.onCategoryUpserted(category)
            Resource.Success(true)
        } catch (exception: Exception) {
            Resource.Error(exception)
        }
    }

    override suspend fun deleteCategory(category: Category): Resource<Boolean> = withContext(dispatchers.io) {
        return@withContext try {
            val response = categoryDao.delete(category.toEntityModel())
            if (response > 0) {
                cloudSyncObserver.onCategoryDeleted(category.id)
            }
            Resource.Success(response != -1)
        } catch (exception: Exception) {
            Resource.Error(exception)
        }
    }
}
