package com.example.recipe_owner.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FoodImageDao {

    @Insert
    suspend fun insert(image: FoodImageEntity)

    @Insert
    suspend fun insertAll(images: List<FoodImageEntity>)

    @Query("DELETE FROM food_image_table WHERE id = :id")
    suspend fun deleteById(id: Int)

    @Query("DELETE FROM food_image_table WHERE foodId = :foodId")
    suspend fun deleteByFoodId(foodId: Int)

    @Query("SELECT * FROM food_image_table WHERE foodId = :foodId")
    fun getImagesForFood(foodId: Int): Flow<List<FoodImageEntity>>

    @Query("SELECT * FROM food_image_table WHERE foodId = :foodId")
    suspend fun getImagesForFoodSync(foodId: Int): List<FoodImageEntity>

    @Query("SELECT * FROM food_image_table WHERE foodId IN (:foodIds)")
    suspend fun getImagesForFoods(foodIds: List<Int>): List<FoodImageEntity>
}