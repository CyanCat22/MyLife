package com.example.recipe_owner.ui.model

import androidx.compose.ui.graphics.Color

data class CategoryDef(
    val key: String,
    val label: String,
    val color: Color,
    val bgColor: Color,
    val emoji: String
)

object CategoryConfig {
    val categories = listOf(
        CategoryDef("FOOD", "饮食", Color(0xFF4CAF50), Color(0xFFE8F5E9), "\uD83C\uDF7D\uFE0F"),
        CategoryDef("FITNESS", "健身", Color(0xFF2196F3), Color(0xFFE3F2FD), "\uD83C\uDFCB\uFE0F"),
        CategoryDef("SLEEP", "睡眠", Color(0xFF9C27B0), Color(0xFFF3E5F5), "\uD83C\uDF19"),
        CategoryDef("MOOD", "心情", Color(0xFFFFC107), Color(0xFFFFF8E1), "\uD83D\uDE0A"),
        CategoryDef("OTHER", "其他", Color(0xFF78909C), Color(0xFFF5F5F5), "\uD83D\uDD32")
    )

    fun categoryColor(category: String): Color = when (category) {
        "FOOD" -> Color(0xFF4CAF50)
        "FITNESS" -> Color(0xFF2196F3)
        "SLEEP" -> Color(0xFF9C27B0)
        "MOOD" -> Color(0xFFFFC107)
        else -> Color(0xFF78909C)
    }
}
