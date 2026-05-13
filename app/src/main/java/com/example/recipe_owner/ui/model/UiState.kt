package com.example.recipe_owner.ui.model

import android.net.Uri
import com.example.recipe_owner.data.FoodEntity
import com.example.recipe_owner.data.FoodImageEntity

data class LifeUiState(
    val greeting: String = "",
    val greetingPeriod: String = "",
    val quote: String = "",
    val selectedCategory: String = "",
    val currentTab: Int = 0,
    val searchQuery: String = "",
    val isSearchVisible: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

data class FoodUiState(
    val foodName: String = "",
    val calories: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val selectedImageUris: List<Uri> = emptyList()
)

data class AddRecordState(
    val isVisible: Boolean = false,
    val selectedCategory: String = "FOOD",
    val title: String = "",
    val description: String = "",
    val dataValue: String = "",
    val isLoading: Boolean = false,
    val selectedImageUris: List<Uri> = emptyList(),
    val selectedDateMillis: Long = System.currentTimeMillis(),
    val selectedHour: Int = 0,
    val selectedMinute: Int = 0
) {
    companion object {
        fun withCurrentTime() = AddRecordState(
            selectedHour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY),
            selectedMinute = java.util.Calendar.getInstance().get(java.util.Calendar.MINUTE)
        )
    }
}

data class EditFoodState(
    val isEditing: Boolean = false,
    val editingFood: FoodEntity? = null,
    val editName: String = "",
    val editCalories: String = "",
    val editDescription: String = "",
    val editDataValue: String = "",
    val editCategory: String = "FOOD",
    val editDateMillis: Long = System.currentTimeMillis(),
    val editHour: Int = 0,
    val editMinute: Int = 0,
    val editNewImageUris: List<Uri> = emptyList(),
    val editExistingImages: List<FoodImageEntity> = emptyList(),
    val imagesToDelete: List<Int> = emptyList()
)

data class PhotoViewerState(
    val isVisible: Boolean = false,
    val imagePaths: List<String> = emptyList(),
    val currentIndex: Int = 0
)

data class RecordDetailState(
    val isVisible: Boolean = false,
    val food: FoodEntity? = null,
    val images: List<FoodImageEntity> = emptyList()
)

data class FoodListState(
    val timelineItems: List<TimelineItem> = emptyList(),
    val totalCalories: Int = 0,
    val recordCount: Int = 0
)
