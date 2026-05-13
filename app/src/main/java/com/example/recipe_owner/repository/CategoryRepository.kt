package com.example.recipe_owner.repository

import com.example.recipe_owner.data.CategoryDao
import com.example.recipe_owner.data.CategoryEntity
import kotlinx.coroutines.flow.Flow

class CategoryRepository(private val categoryDao: CategoryDao) {

    val allCategories: Flow<List<CategoryEntity>> = categoryDao.getAllCategories()

    suspend fun getAllCategoriesSync(): List<CategoryEntity> {
        return categoryDao.getAllCategoriesSync()
    }

    suspend fun insert(category: CategoryEntity): Long {
        return categoryDao.insert(category)
    }

    suspend fun delete(category: CategoryEntity) {
        categoryDao.delete(category)
    }

    suspend fun deleteById(id: Int) {
        categoryDao.deleteById(id)
    }

    suspend fun getById(id: Int): CategoryEntity? {
        return categoryDao.getById(id)
    }

    suspend fun getByKey(key: String): CategoryEntity? {
        return categoryDao.getByKey(key)
    }

    suspend fun updateByKey(key: String, name: String, colorHex: String, emoji: String) {
        categoryDao.updateByKey(key, name, colorHex, emoji)
    }

    suspend fun updateSortOrder(id: Int, sortOrder: Int) {
        categoryDao.updateSortOrder(id, sortOrder)
    }
}
