package com.example.recipe_owner.repository

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import com.example.recipe_owner.data.FoodDao
import com.example.recipe_owner.data.FoodEntity
import com.example.recipe_owner.data.FoodImageDao
import com.example.recipe_owner.data.FoodImageEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

class FoodRepository(
    private val foodDao: FoodDao,
    private val foodImageDao: FoodImageDao,
    private val appContext: Context
) {
    val allFoods: Flow<List<FoodEntity>> = foodDao.getAllFood()

    fun getFoodsByCategory(category: String): Flow<List<FoodEntity>> {
        return foodDao.getFoodsByCategory(category)
    }

    fun getFoodsByDateRange(startOfDay: Long, endOfDay: Long): Flow<List<FoodEntity>> {
        return foodDao.getFoodsByDateRange(startOfDay, endOfDay)
    }

    suspend fun insertFood(food: FoodEntity): Int {
        val rowId = foodDao.insertFood(food)
        return rowId.toInt()
    }

    suspend fun deleteFood(food: FoodEntity) {
        foodDao.deleteFood(food)
    }

    suspend fun deleteAllFoods() {
        foodDao.deleteAllFoods()
    }

    suspend fun getFoodById(id: Int): FoodEntity? {
        return foodDao.getFoodById(id)
    }

    suspend fun updateFood(id: Int, name: String, calories: Int?, description: String, dataValue: String, category: String) {
        foodDao.updateFood(id, name, calories, description, dataValue, category)
    }

    suspend fun touchFood(id: Int) {
        foodDao.touchFood(id, System.currentTimeMillis())
    }

    suspend fun touchFood(id: Int, timestamp: Long) {
        foodDao.touchFood(id, timestamp)
    }

    suspend fun saveImageToInternalStorage(uri: Uri): String? = withContext(Dispatchers.IO) {
        try {
            val dir = File(appContext.filesDir, "images").apply { mkdirs() }
            val file = File(dir, "${UUID.randomUUID()}.jpg")
            val maxDimension = 1920

            // Decode bounds first
            val boundsStream = appContext.contentResolver.openInputStream(uri) ?: return@withContext null
            val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeStream(boundsStream, null, opts)
            boundsStream.close()

            val sampleSize = (maxOf(opts.outWidth, opts.outHeight) / maxDimension).coerceAtLeast(1)
            val srcStream = appContext.contentResolver.openInputStream(uri) ?: return@withContext null
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val bitmap = BitmapFactory.decodeStream(srcStream, null, decodeOpts)
            srcStream.close()

            if (bitmap == null) {
                val fallback = appContext.contentResolver.openInputStream(uri) ?: return@withContext null
                file.outputStream().use { fallback.copyTo(it) }
                fallback.close()
            } else {
                file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, 80, it) }
                bitmap.recycle()
            }
            file.absolutePath
        } catch (e: Exception) {
            null
        }
    }

    fun deleteImageFile(path: String) {
        try {
            File(path).delete()
        } catch (_: Exception) { }
    }

    suspend fun insertImage(image: FoodImageEntity) {
        foodImageDao.insert(image)
    }

    suspend fun deleteImageById(id: Int) {
        foodImageDao.deleteById(id)
    }

    fun getImagesForFood(foodId: Int): Flow<List<FoodImageEntity>> {
        return foodImageDao.getImagesForFood(foodId)
    }

    suspend fun getImagesForFoodSync(foodId: Int): List<FoodImageEntity> {
        return foodImageDao.getImagesForFoodSync(foodId)
    }

    suspend fun getImagesForFoods(foodIds: List<Int>): Map<Int, List<FoodImageEntity>> {
        val images = foodImageDao.getImagesForFoods(foodIds)
        return images.groupBy { it.foodId }
    }

    suspend fun getAllFoodIds(): List<Int> {
        return foodDao.getAllFoodIds()
    }

    fun searchFoodsFlow(query: String): Flow<List<FoodEntity>> {
        return foodDao.searchFoodsFlow(query)
    }

    suspend fun searchFoodsByName(name: String): List<FoodEntity> {
        return foodDao.searchFoodsByName(name)
    }

    suspend fun getFoodsByDateRangeSync(startOfDay: Long, endOfDay: Long): List<FoodEntity> {
        return foodDao.getFoodsByDateRangeSync(startOfDay, endOfDay)
    }

    fun createTempImageUri(): Pair<Uri, File> {
        val dir = File(appContext.filesDir, "images").apply { mkdirs() }
        val file = File(dir, "temp_${UUID.randomUUID()}.jpg")
        val uri = Uri.fromFile(file)
        return uri to file
    }
}
