package com.example.recipe_owner.ui.home

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.recipe_owner.data.FoodEntity
import com.example.recipe_owner.data.FoodImageEntity
import com.example.recipe_owner.repository.FoodRepository
import com.example.recipe_owner.ui.model.AddRecordState
import com.example.recipe_owner.ui.model.EditFoodState
import com.example.recipe_owner.ui.model.FoodListState
import com.example.recipe_owner.ui.model.FoodUiState
import com.example.recipe_owner.ui.model.LifeUiState
import com.example.recipe_owner.ui.model.PhotoViewerState
import com.example.recipe_owner.ui.model.RecordDetailState
import com.example.recipe_owner.ui.model.TimelineItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class HomeViewModel(
    private val repository: FoodRepository
) : ViewModel() {

    private val _lifeState = MutableStateFlow(LifeUiState())
    val lifeState: StateFlow<LifeUiState> = _lifeState.asStateFlow()

    private val _uiState = MutableStateFlow(FoodUiState())
    val uiState: StateFlow<FoodUiState> = _uiState.asStateFlow()

    private val _addState = MutableStateFlow(AddRecordState())
    val addState: StateFlow<AddRecordState> = _addState.asStateFlow()

    private val _addCameraCaptureUri = MutableStateFlow<Uri?>(null)
    val addCameraCaptureUri: StateFlow<Uri?> = _addCameraCaptureUri.asStateFlow()

    private val _editState = MutableStateFlow(EditFoodState())
    val editState: StateFlow<EditFoodState> = _editState.asStateFlow()

    private val _photoViewerState = MutableStateFlow(PhotoViewerState())
    val photoViewerState: StateFlow<PhotoViewerState> = _photoViewerState.asStateFlow()

    private val _detailState = MutableStateFlow(RecordDetailState())
    val detailState: StateFlow<RecordDetailState> = _detailState.asStateFlow()

    private val _cameraCaptureUri = MutableStateFlow<Uri?>(null)
    val cameraCaptureUri: StateFlow<Uri?> = _cameraCaptureUri.asStateFlow()

    val foodListState: StateFlow<FoodListState> = combine(
        repository.allFoods,
        _lifeState.map { it.searchQuery },
        _lifeState.map { it.selectedCategory }
    ) { foods, query, category ->
        var filtered = foods
        if (query.isNotBlank()) {
            filtered = filtered.filter {
                it.name.contains(query, ignoreCase = true) ||
                it.description.contains(query, ignoreCase = true) ||
                it.category.contains(query, ignoreCase = true)
            }
        }
        if (category.isNotBlank()) {
            filtered = filtered.filter { it.category == category }
        }
        filtered
    }.map { foods ->
        val ids = foods.map { it.id }
        val imageMap = if (ids.isNotEmpty()) repository.getImagesForFoods(ids) else emptyMap()
        val dateCounts = mutableMapOf<String, Int>()
        for (food in foods) {
            val label = formatDateLabel(food.timestamp)
            dateCounts[label] = (dateCounts[label] ?: 0) + 1
        }
        val items = mutableListOf<TimelineItem>()
        var lastDate = ""
        for (food in foods) {
            val dateLabel = formatDateLabel(food.timestamp)
            if (dateLabel != lastDate) {
                items.add(TimelineItem.DateHeader(dateLabel, dateCounts[dateLabel] ?: 0))
                lastDate = dateLabel
            }
            val timeLabel = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(food.timestamp))
            items.add(TimelineItem.FoodEntry(food, imageMap[food.id] ?: emptyList(), timeLabel))
        }
        FoodListState(
            timelineItems = items,
            totalCalories = foods.filter { it.category == "FOOD" }.sumOf { it.calories ?: 0 },
            recordCount = foods.size
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = FoodListState()
    )

    init {
        updateGreeting()
    }

    private fun updateGreeting() {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val greeting = when (hour) {
            in 6..11 -> "早上好"
            in 12..17 -> "下午好"
            in 18..23 -> "晚上好"
            else -> "夜深了"
        }
        val period = when (hour) {
            in 6..11 -> "清晨"
            in 12..13 -> "中午"
            in 14..17 -> "午后"
            in 18..21 -> "傍晚"
            in 22..23 -> "夜晚"
            else -> "深夜"
        }
        val quotes = listOf(
            "记录生活，成为更好的自己",
            "每一个今天，都是明天的珍贵回忆",
            "生活值得被温柔记录",
            "慢下来，感受生活的美好",
            "今天的努力，是明天的礼物",
            "用心生活，每一天都是好天气"
        )
        val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        val quote = quotes[dayOfYear % quotes.size]
        _lifeState.update { it.copy(greeting = greeting, greetingPeriod = period, quote = quote) }
    }

    fun setSearchQuery(query: String) {
        _lifeState.update { it.copy(searchQuery = query) }
    }

    fun toggleSearch() {
        _lifeState.update { it.copy(isSearchVisible = !it.isSearchVisible, searchQuery = "") }
    }

    fun selectCategory(category: String) {
        _lifeState.update {
            it.copy(selectedCategory = if (it.selectedCategory == category) "" else category)
        }
    }

    fun selectTab(index: Int) {
        _lifeState.update { it.copy(currentTab = index) }
    }

    fun showAddRecord(category: String) {
        _addState.update {
            AddRecordState.withCurrentTime().copy(isVisible = true, selectedCategory = category)
        }
    }

    fun hideAddRecord() {
        _addState.update { AddRecordState() }
    }

    fun setAddCategory(category: String) {
        _addState.update { it.copy(selectedCategory = category) }
    }

    fun onAddTitleChange(title: String) {
        _addState.update { it.copy(title = title) }
    }

    fun onAddDescriptionChange(desc: String) {
        _addState.update { it.copy(description = desc) }
    }

    fun onAddDataValueChange(value: String) {
        _addState.update { it.copy(dataValue = value) }
    }

    fun setAddDate(millis: Long) {
        _addState.update { it.copy(selectedDateMillis = millis) }
    }

    fun setAddTime(hour: Int, minute: Int) {
        _addState.update { it.copy(selectedHour = hour, selectedMinute = minute) }
    }

    fun onAddImageSelected(uri: Uri) {
        _addState.update { it.copy(selectedImageUris = it.selectedImageUris + uri) }
    }

    fun setAddCameraCaptureUri(uri: Uri) {
        _addCameraCaptureUri.update { uri }
    }

    fun onAddCameraCaptured() {
        val uri = _addCameraCaptureUri.value ?: return
        onAddImageSelected(uri)
        _addCameraCaptureUri.update { null }
    }

    fun removeAddImage(index: Int) {
        _addState.update {
            it.copy(selectedImageUris = it.selectedImageUris.toMutableList().apply { removeAt(index) })
        }
    }

    fun saveRecord() {
        val state = _addState.value
        val title = state.title.trim()

        if (title.isBlank()) {
            _uiState.update { it.copy(errorMessage = "请输入标题") }
            return
        }

        viewModelScope.launch {
            _addState.update { it.copy(isLoading = true) }
            try {
                val cal = Calendar.getInstance().apply {
                    timeInMillis = state.selectedDateMillis
                    set(Calendar.HOUR_OF_DAY, state.selectedHour)
                    set(Calendar.MINUTE, state.selectedMinute)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                val entity = FoodEntity(
                    name = title,
                    description = state.description.trim(),
                    dataValue = state.dataValue.trim(),
                    category = state.selectedCategory,
                    timestamp = cal.timeInMillis
                )
                val recordId = repository.insertFood(entity)

                for (uri in state.selectedImageUris) {
                    val path = repository.saveImageToInternalStorage(uri)
                    if (path != null) {
                        repository.insertImage(FoodImageEntity(foodId = recordId, imagePath = path))
                    }
                }

                if (state.selectedImageUris.isNotEmpty()) {
                    repository.touchFood(recordId)
                }

                _addState.update { AddRecordState() }
                _uiState.update { it.copy(successMessage = "记录添加成功") }
            } catch (e: Exception) {
                _addState.update { it.copy(isLoading = false) }
                _uiState.update { it.copy(errorMessage = "添加失败: ${e.message}") }
            }
        }
    }

    fun onFoodNameChange(name: String) {
        _uiState.update { it.copy(foodName = name, errorMessage = null) }
    }

    fun onCaloriesChange(calories: String) {
        _uiState.update { it.copy(calories = calories, errorMessage = null) }
    }

    fun onImageSelected(uri: Uri) {
        _uiState.update { it.copy(selectedImageUris = it.selectedImageUris + uri) }
    }

    fun removeSelectedImage(index: Int) {
        _uiState.update {
            it.copy(selectedImageUris = it.selectedImageUris.toMutableList().apply { removeAt(index) })
        }
    }

    fun clearSelectedImages() {
        _uiState.update { it.copy(selectedImageUris = emptyList()) }
    }

    fun addFood() {
        val currentState = _uiState.value
        val foodName = currentState.foodName.trim()

        if (foodName.isBlank()) {
            _uiState.update { it.copy(errorMessage = "请输入食物名称") }
            return
        }

        val caloriesInt = currentState.calories.trim().let {
            if (it.isBlank()) null else it.toIntOrNull()
        }
        if (currentState.calories.isNotBlank() && (caloriesInt == null || caloriesInt <= 0)) {
            _uiState.update { it.copy(errorMessage = "请输入有效的热量值") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                val foodId = repository.insertFood(FoodEntity(name = foodName, calories = caloriesInt))

                for (uri in currentState.selectedImageUris) {
                    val path = repository.saveImageToInternalStorage(uri)
                    if (path != null) {
                        repository.insertImage(FoodImageEntity(foodId = foodId, imagePath = path))
                    }
                }

                if (currentState.selectedImageUris.isNotEmpty()) {
                    repository.touchFood(foodId)
                }

                _uiState.update {
                    it.copy(
                        foodName = "",
                        calories = "",
                        isLoading = false,
                        selectedImageUris = emptyList(),
                        successMessage = "添加成功"
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "添加失败: ${e.message}"
                    )
                }
            }
        }
    }

    fun deleteFood(food: FoodEntity) {
        viewModelScope.launch {
            try {
                val images = repository.getImagesForFoodSync(food.id)
                for (img in images) {
                    repository.deleteImageFile(img.imagePath)
                }
                repository.deleteFood(food)
                _uiState.update { it.copy(successMessage = "删除成功") }
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = "删除失败: ${e.message}") }
            }
        }
    }

    fun clearAllFoods() {
        viewModelScope.launch {
            try {
                val ids = repository.getAllFoodIds()
                val imageMap = repository.getImagesForFoods(ids)
                for (images in imageMap.values) {
                    for (img in images) {
                        repository.deleteImageFile(img.imagePath)
                    }
                }
                repository.deleteAllFoods()
                _uiState.update { it.copy(successMessage = "已清空所有记录") }
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = "清空失败: ${e.message}") }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun clearSuccessMessage() {
        _uiState.update { it.copy(successMessage = null) }
    }

    fun startEdit(food: FoodEntity) {
        viewModelScope.launch {
            val cal = Calendar.getInstance().apply { timeInMillis = food.timestamp }
            val images = repository.getImagesForFoodSync(food.id)
            _editState.update {
                EditFoodState(
                    isEditing = true,
                    editingFood = food,
                    editName = food.name,
                    editCalories = food.calories?.toString() ?: "",
                    editDescription = food.description,
                    editDataValue = food.dataValue,
                    editCategory = food.category,
                    editDateMillis = food.timestamp,
                    editHour = cal.get(Calendar.HOUR_OF_DAY),
                    editMinute = cal.get(Calendar.MINUTE),
                    editExistingImages = images
                )
            }
        }
    }

    fun onEditNameChange(name: String) {
        _editState.update { it.copy(editName = name) }
    }

    fun onEditCaloriesChange(calories: String) {
        _editState.update { it.copy(editCalories = calories) }
    }

    fun onEditDescriptionChange(desc: String) {
        _editState.update { it.copy(editDescription = desc) }
    }

    fun onEditDataValueChange(value: String) {
        _editState.update { it.copy(editDataValue = value) }
    }

    fun onEditCategoryChange(category: String) {
        _editState.update { it.copy(editCategory = category) }
    }

    fun onEditDateChange(millis: Long) {
        _editState.update { it.copy(editDateMillis = millis) }
    }

    fun onEditTimeChange(hour: Int, minute: Int) {
        _editState.update { it.copy(editHour = hour, editMinute = minute) }
    }

    fun onEditImageSelected(uri: Uri) {
        _editState.update { it.copy(editNewImageUris = it.editNewImageUris + uri) }
    }

    fun markEditImageForDeletion(imageId: Int) {
        _editState.update {
            it.copy(imagesToDelete = it.imagesToDelete + imageId)
        }
    }

    fun cancelEdit() {
        _editState.update { EditFoodState() }
    }

    fun saveEdit() {
        val currentEdit = _editState.value
        val food = currentEdit.editingFood ?: return
        val name = currentEdit.editName.trim()

        if (name.isBlank()) {
            _uiState.update { it.copy(errorMessage = "请输入名称") }
            return
        }

        val caloriesInt = currentEdit.editCalories.trim().let {
            if (it.isBlank()) null else it.toIntOrNull()
        }
        if (currentEdit.editCalories.isNotBlank() && (caloriesInt == null || caloriesInt <= 0)) {
            _uiState.update { it.copy(errorMessage = "请输入有效的热量值") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                val cal = Calendar.getInstance().apply {
                    timeInMillis = currentEdit.editDateMillis
                    set(Calendar.HOUR_OF_DAY, currentEdit.editHour)
                    set(Calendar.MINUTE, currentEdit.editMinute)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                repository.updateFood(food.id, name, caloriesInt, currentEdit.editDescription, currentEdit.editDataValue, currentEdit.editCategory)
                repository.touchFood(food.id, cal.timeInMillis)

                for (imgId in currentEdit.imagesToDelete) {
                    val img = currentEdit.editExistingImages.find { it.id == imgId }
                    img?.let {
                        repository.deleteImageFile(it.imagePath)
                        repository.deleteImageById(it.id)
                    }
                }

                for (uri in currentEdit.editNewImageUris) {
                    val path = repository.saveImageToInternalStorage(uri)
                    if (path != null) {
                        repository.insertImage(FoodImageEntity(foodId = food.id, imagePath = path))
                    }
                }

                _editState.update { EditFoodState() }
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        successMessage = "修改成功"
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "修改失败: ${e.message}"
                    )
                }
            }
        }
    }

    fun showPhotoViewer(imagePath: String, allImages: List<FoodImageEntity>) {
        val index = allImages.indexOfFirst { it.imagePath == imagePath }
        _photoViewerState.update {
            PhotoViewerState(
                isVisible = true,
                imagePaths = allImages.map { it.imagePath },
                currentIndex = if (index >= 0) index else 0
            )
        }
    }

    fun hidePhotoViewer() {
        _photoViewerState.update { PhotoViewerState() }
    }

    fun showRecordDetail(food: FoodEntity, images: List<FoodImageEntity>) {
        _detailState.update { RecordDetailState(isVisible = true, food = food, images = images) }
    }

    fun hideRecordDetail() {
        _detailState.update { RecordDetailState() }
    }

    fun setCameraCaptureUri(uri: Uri) {
        _cameraCaptureUri.update { uri }
    }

    fun onCameraCaptured() {
        val uri = _cameraCaptureUri.value ?: return
        onImageSelected(uri)
        _cameraCaptureUri.update { null }
    }

    fun searchFoods(keyword: String) {
        viewModelScope.launch {
            try {
                repository.searchFoodsByName(keyword)
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = "搜索失败: ${e.message}") }
            }
        }
    }

    companion object {
        fun provideFactory(repository: FoodRepository): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    if (modelClass.isAssignableFrom(HomeViewModel::class.java)) {
                        return HomeViewModel(repository) as T
                    }
                    throw IllegalArgumentException("Unknown ViewModel class")
                }
            }
        }
    }
}

private fun formatDateLabel(timestamp: Long): String {
    val now = Calendar.getInstance()
    val date = Calendar.getInstance().apply { timeInMillis = timestamp }
    return when {
        now.get(Calendar.YEAR) == date.get(Calendar.YEAR) &&
        now.get(Calendar.DAY_OF_YEAR) == date.get(Calendar.DAY_OF_YEAR) -> "今天"
        now.get(Calendar.YEAR) == date.get(Calendar.YEAR) &&
        now.get(Calendar.DAY_OF_YEAR) - date.get(Calendar.DAY_OF_YEAR) == 1 -> "昨天"
        else -> SimpleDateFormat("yyyy年M月d日", Locale.getDefault()).format(Date(timestamp))
    }
}
