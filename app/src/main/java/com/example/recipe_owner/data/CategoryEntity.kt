package com.example.recipe_owner.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "category_table",
    indices = [Index(value = ["key"], unique = true)]
)
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val key: String,
    val name: String,
    val colorHex: String,
    val emoji: String,
    val sortOrder: Int = 0,
    val isDeleted: Boolean = false
)
