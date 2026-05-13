package com.example.recipe_owner.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "food_table")
data class FoodEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val description: String = "",
    val dataValue: String = "",
    val category: String = "FOOD",
    val calories: Int? = null,
    val timestamp: Long = System.currentTimeMillis()
)
