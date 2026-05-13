package com.example.recipe_owner.ui.model

import androidx.compose.ui.graphics.Color
import com.example.recipe_owner.data.CategoryEntity

data class CategoryDef(
    val key: String,
    val label: String,
    val color: Color,
    val bgColor: Color,
    val emoji: String,
    val isBuiltIn: Boolean = false
)

object CategoryConfig {

    val builtinKeys = setOf("FOOD", "FITNESS", "SLEEP", "MOOD", "OTHER")

    private val defaults = listOf(
        CategoryDef("FOOD", "饮食", Color(0xFF4CAF50), Color(0xFFE8F5E9), "\uD83C\uDF7D\uFE0F", true),
        CategoryDef("FITNESS", "健身", Color(0xFF2196F3), Color(0xFFE3F2FD), "\uD83C\uDFCB\uFE0F", true),
        CategoryDef("SLEEP", "睡眠", Color(0xFF9C27B0), Color(0xFFF3E5F5), "\uD83C\uDF19", true),
        CategoryDef("MOOD", "心情", Color(0xFFFFC107), Color(0xFFFFF8E1), "\uD83D\uDE0A", true),
        CategoryDef("OTHER", "其他", Color(0xFF78909C), Color(0xFFF5F5F5), "\uD83D\uDD32", true)
    )

    private val defaultMap = defaults.associateBy { it.key }

    val categories: List<CategoryDef> get() = defaults

    fun mergedCategories(userCategories: List<CategoryEntity>): List<CategoryDef> {
        // Apply overrides for built-in categories
        val overrides = userCategories.filter { it.key in builtinKeys }
        val overrideMap = overrides.associateBy { it.key }

        val mergedDefaults = defaults.map { def ->
            val override = overrideMap[def.key]
            if (override != null) {
                val col = parseHex(override.colorHex)
                def.copy(label = override.name, color = col, bgColor = col.copy(alpha = 0.1f), emoji = override.emoji)
            } else def
        }

        // Add user-created categories
        val userDefs = userCategories
            .filter { it.key !in builtinKeys }
            .map { entity ->
                val col = parseHex(entity.colorHex)
                CategoryDef(
                    key = entity.key,
                    label = entity.name,
                    color = col,
                    bgColor = col.copy(alpha = 0.1f),
                    emoji = entity.emoji,
                    isBuiltIn = false
                )
            }

        return mergedDefaults + userDefs
    }

    fun categoryColor(category: String): Color {
        return defaultMap[category]?.color ?: Color(0xFF78909C)
    }

    fun categoryColor(category: String, userCategories: List<CategoryEntity>): Color {
        defaultMap[category]?.let { return it.color }
        val userCat = userCategories.find { it.key == category }
        if (userCat != null) return parseHex(userCat.colorHex)
        return Color(0xFF78909C)
    }

    fun parseHex(hex: String): Color {
        val s = hex.removePrefix("#")
        val l = s.toLongOrNull(16) ?: 0xFF78909C
        return if (s.length == 6) Color(0xFF000000 or l) else Color(l)
    }
}
