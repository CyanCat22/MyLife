package com.example.recipe_owner.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.recipe_owner.data.CategoryEntity
import com.example.recipe_owner.repository.CategoryRepository
import com.example.recipe_owner.ui.model.CategoryConfig
import com.example.recipe_owner.ui.model.CategoryDef
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfileUiState(
    val showDialog: Boolean = false,
    val editKey: String? = null,
    val editName: String = "",
    val editColor: String = "#4CAF50",
    val editEmoji: String = "\uD83C\uDF7D\uFE0F"
)

class ProfileViewModel(
    private val categoryRepository: CategoryRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    val userCategoryDefs: StateFlow<List<CategoryDef>> = categoryRepository.allCategories
        .map { entities ->
            CategoryConfig.mergedCategories(entities)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CategoryConfig.categories)

    fun showAddDialog() {
        _uiState.update {
            ProfileUiState(showDialog = true, editKey = null, editName = "", editColor = "#607D8B", editEmoji = "\uD83D\uDCCC")
        }
    }

    fun showEditDialog(def: CategoryDef) {
        _uiState.update {
            ProfileUiState(
                showDialog = true,
                editKey = def.key,
                editName = def.label,
                editColor = colorToHex(def.color),
                editEmoji = def.emoji
            )
        }
    }

    fun hideDialog() {
        _uiState.update { ProfileUiState() }
    }

    fun updateDialogName(name: String) {
        _uiState.update { it.copy(editName = name) }
    }

    fun updateDialogColor(color: String) {
        _uiState.update { it.copy(editColor = color) }
    }

    fun updateDialogEmoji(emoji: String) {
        _uiState.update { it.copy(editEmoji = emoji) }
    }

    fun saveCategoryDirect(name: String, colorHex: String, emoji: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            val key = name.trim()
            val existing = categoryRepository.getByKey(key)
            if (existing != null) {
                categoryRepository.updateByKey(key, name.trim(), colorHex, emoji)
            } else {
                categoryRepository.insert(CategoryEntity(key = key, name = name.trim(), colorHex = colorHex, emoji = emoji))
            }
        }
    }

    fun saveCategory() {
        val s = _uiState.value
        if (s.editName.isBlank()) return
        viewModelScope.launch {
            val key = s.editKey ?: s.editName.trim()
            val existing = categoryRepository.getByKey(key)
            if (existing != null) {
                categoryRepository.updateByKey(key, s.editName.trim(), s.editColor, s.editEmoji)
            } else {
                val maxOrder = (categoryRepository.getAllCategoriesSync().maxOfOrNull { it.sortOrder } ?: -1) + 1
                categoryRepository.insert(CategoryEntity(key = key, name = s.editName.trim(), colorHex = s.editColor, emoji = s.editEmoji, sortOrder = maxOrder))
            }
            _uiState.update { ProfileUiState() }
        }
    }

    fun reorderCategories(orderedKeys: List<String>) {
        viewModelScope.launch {
            val cats = categoryRepository.getAllCategoriesSync()
            val keyToCat = cats.associateBy { it.key }
            orderedKeys.forEachIndexed { index, key ->
                keyToCat[key]?.let { categoryRepository.updateSortOrder(it.id, index) }
            }
        }
    }

    fun moveCategory(fromIndex: Int, toIndex: Int) {
        viewModelScope.launch {
            val cats = categoryRepository.getAllCategoriesSync()
            if (fromIndex < 0 || fromIndex >= cats.size || toIndex < 0 || toIndex >= cats.size) return@launch
            val moved = cats[fromIndex]
            val target = cats[toIndex]
            categoryRepository.updateSortOrder(moved.id, target.sortOrder)
            categoryRepository.updateSortOrder(target.id, moved.sortOrder)
        }
    }

    fun deleteCategory(def: CategoryDef) {
        viewModelScope.launch {
            val entity = categoryRepository.getByKey(def.key)
            if (entity != null) {
                categoryRepository.delete(entity)
            }
            if (def.key in com.example.recipe_owner.ui.model.CategoryConfig.builtinKeys) {
                categoryRepository.insert(CategoryEntity(key = def.key, name = def.label, colorHex = "#78909C", emoji = "\uD83D\uDD32", isDeleted = true))
            }
        }
    }

    companion object {
        fun provideFactory(categoryRepository: CategoryRepository): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    if (modelClass.isAssignableFrom(ProfileViewModel::class.java)) {
                        return ProfileViewModel(categoryRepository) as T
                    }
                    throw IllegalArgumentException("Unknown ViewModel class")
                }
            }
        }
    }
}

private fun colorToHex(color: androidx.compose.ui.graphics.Color): String {
    val r = (color.red * 255).toInt()
    val g = (color.green * 255).toInt()
    val b = (color.blue * 255).toInt()
    return "#%02X%02X%02X".format(r, g, b)
}
