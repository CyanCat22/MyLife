package com.example.recipe_owner.ui.model

import com.example.recipe_owner.data.FoodEntity
import com.example.recipe_owner.data.FoodImageEntity

sealed class TimelineItem {
    data class DateHeader(val label: String, val count: Int = 0) : TimelineItem()
    data class FoodEntry(
        val food: FoodEntity,
        val images: List<FoodImageEntity>,
        val timeLabel: String
    ) : TimelineItem()
}
