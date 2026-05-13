package com.example.recipe_owner.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao {

    @Query("SELECT * FROM category_table WHERE isDeleted = 0 ORDER BY sortOrder ASC, id ASC")
    fun getAllCategories(): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM category_table WHERE isDeleted = 0 ORDER BY sortOrder ASC, id ASC")
    suspend fun getAllCategoriesSync(): List<CategoryEntity>

    @Query("SELECT * FROM category_table WHERE key = :key LIMIT 1")
    suspend fun getByKey(key: String): CategoryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(category: CategoryEntity): Long

    @Query("UPDATE category_table SET name = :name, colorHex = :colorHex, emoji = :emoji WHERE key = :key")
    suspend fun updateByKey(key: String, name: String, colorHex: String, emoji: String)

    @Query("UPDATE category_table SET sortOrder = :sortOrder WHERE id = :id")
    suspend fun updateSortOrder(id: Int, sortOrder: Int)

    @Delete
    suspend fun delete(category: CategoryEntity)

    @Query("DELETE FROM category_table WHERE id = :id")
    suspend fun deleteById(id: Int)

    @Query("SELECT * FROM category_table WHERE id = :id")
    suspend fun getById(id: Int): CategoryEntity?
}
