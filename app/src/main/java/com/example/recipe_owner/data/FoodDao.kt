package com.example.recipe_owner.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FoodDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFood(food: FoodEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFoods(foods: List<FoodEntity>)

    @Delete
    suspend fun deleteFood(food: FoodEntity)

    @Query("DELETE FROM food_table")
    suspend fun deleteAllFoods()

    @Query("SELECT * FROM food_table ORDER BY timestamp DESC")
    fun getAllFood(): Flow<List<FoodEntity>>

    @Query("SELECT * FROM food_table WHERE id = :id")
    suspend fun getFoodById(id: Int): FoodEntity?

    @Query("SELECT * FROM food_table WHERE name LIKE '%' || :query || '%' OR description LIKE '%' || :query || '%' ORDER BY timestamp DESC")
    fun searchFoodsFlow(query: String): Flow<List<FoodEntity>>

    @Query("SELECT * FROM food_table WHERE name LIKE '%' || :name || '%' ORDER BY timestamp DESC")
    suspend fun searchFoodsByName(name: String): List<FoodEntity>

    @Query("SELECT * FROM food_table WHERE category = :category ORDER BY timestamp DESC")
    fun getFoodsByCategory(category: String): Flow<List<FoodEntity>>

    @Query("SELECT * FROM food_table WHERE timestamp BETWEEN :startOfDay AND :endOfDay ORDER BY timestamp DESC")
    fun getFoodsByDateRange(startOfDay: Long, endOfDay: Long): Flow<List<FoodEntity>>

    @Query("SELECT * FROM food_table WHERE timestamp BETWEEN :startOfDay AND :endOfDay ORDER BY timestamp DESC")
    suspend fun getFoodsByDateRangeSync(startOfDay: Long, endOfDay: Long): List<FoodEntity>

    @Query("UPDATE food_table SET name = :name, calories = :calories, description = :description, dataValue = :dataValue, category = :category WHERE id = :id")
    suspend fun updateFood(id: Int, name: String, calories: Int?, description: String, dataValue: String, category: String)

    @Query("UPDATE food_table SET timestamp = :timestamp WHERE id = :id")
    suspend fun touchFood(id: Int, timestamp: Long)

    @Query("SELECT id FROM food_table")
    suspend fun getAllFoodIds(): List<Int>

    @Query("SELECT DISTINCT category FROM food_table")
    suspend fun getAllCategories(): List<String>
}
