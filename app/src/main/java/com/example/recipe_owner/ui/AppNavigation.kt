package com.example.recipe_owner.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.recipe_owner.ui.calendar.CalendarScreen
import com.example.recipe_owner.ui.calendar.CalendarViewModel
import com.example.recipe_owner.ui.component.BottomNavBar
import com.example.recipe_owner.ui.component.EditRecordDialog
import com.example.recipe_owner.ui.component.PhotoViewerDialog
import com.example.recipe_owner.ui.component.RecordDetailContent
import com.example.recipe_owner.ui.profile.ProfileScreen
import com.example.recipe_owner.ui.profile.ProfileViewModel
import com.example.recipe_owner.ui.home.AddRecordForm
import com.example.recipe_owner.ui.home.HomeScreen
import com.example.recipe_owner.ui.home.HomeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigation(viewModel: HomeViewModel, calendarViewModel: CalendarViewModel, profileViewModel: ProfileViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    val lifeState by viewModel.lifeState.collectAsState()
    val foodListState by viewModel.foodListState.collectAsState()
    val editState by viewModel.editState.collectAsState()
    val photoViewerState by viewModel.photoViewerState.collectAsState()
    val addState by viewModel.addState.collectAsState()
    val detailState by viewModel.detailState.collectAsState()
    val calendarUiState by calendarViewModel.uiState.collectAsState()
    val userCategoryDefs by profileViewModel.userCategoryDefs.collectAsState()
    val profileUiState by profileViewModel.uiState.collectAsState()

    val allCategoryDefs = remember(userCategoryDefs) {
        userCategoryDefs
    }
    val categoryColorMap = remember(allCategoryDefs) {
        allCategoryDefs.associate { it.key to it.color }
    }

    val snackbarHostState = remember { SnackbarHostState() }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val context = LocalContext.current

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia()
    ) { uris: List<Uri> ->
        for (uri in uris) viewModel.onImageSelected(uri)
    }

    val addImagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia()
    ) { uris: List<Uri> ->
        for (uri in uris) viewModel.onAddImageSelected(uri)
    }

    val addCameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success: Boolean ->
        if (success) viewModel.onAddCameraCaptured()
    }

    val editImagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        uri?.let { viewModel.onEditImageSelected(it) }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success: Boolean ->
        if (success) viewModel.onCameraCaptured()
    }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearError()
        }
    }

    LaunchedEffect(uiState.successMessage) {
        uiState.successMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearSuccessMessage()
        }
    }

    if (photoViewerState.isVisible) {
        PhotoViewerDialog(
            imagePaths = photoViewerState.imagePaths,
            currentIndex = photoViewerState.currentIndex,
            onDismiss = viewModel::hidePhotoViewer
        )
    }

    if (editState.isEditing && editState.editingFood != null) {
        EditRecordDialog(
            editState = editState,
            onNameChange = viewModel::onEditNameChange,
            onCaloriesChange = viewModel::onEditCaloriesChange,
            onDescriptionChange = viewModel::onEditDescriptionChange,
            onDataValueChange = viewModel::onEditDataValueChange,
            onCategoryChange = viewModel::onEditCategoryChange,
            onDateChange = viewModel::onEditDateChange,
            onTimeChange = viewModel::onEditTimeChange,
            onPickImage = { editImagePickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
            onDeleteExistingImage = viewModel::markEditImageForDeletion,
            onSave = viewModel::saveEdit,
            onDismiss = viewModel::cancelEdit,
            allCategoryDefs = allCategoryDefs
        )
    }

    if (addState.isVisible) {
        ModalBottomSheet(
            onDismissRequest = viewModel::hideAddRecord,
            sheetState = sheetState,
            containerColor = Color.White
        ) {
            AddRecordForm(
                addState = addState,
                onCategorySelect = viewModel::setAddCategory,
                onTitleChange = viewModel::onAddTitleChange,
                onDescriptionChange = viewModel::onAddDescriptionChange,
                onDataValueChange = viewModel::onAddDataValueChange,
                onPickImage = { addImagePickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                onPickCamera = {
                    val dir = java.io.File(context.filesDir, "images").apply { mkdirs() }
                    val file = java.io.File(dir, "camera_${java.util.UUID.randomUUID()}.jpg")
                    val uri = androidx.core.content.FileProvider.getUriForFile(
                        context,
                        "${context.packageName}.fileprovider",
                        file
                    )
                    viewModel.setAddCameraCaptureUri(uri)
                    addCameraLauncher.launch(uri)
                },
                onRemoveImage = viewModel::removeAddImage,
                onSave = viewModel::saveRecord,
                onDismiss = viewModel::hideAddRecord,
                onDateChange = viewModel::setAddDate,
                onTimeChange = viewModel::setAddTime,
                allCategoryDefs = allCategoryDefs
            )
        }
    }

    if (detailState.isVisible && detailState.food != null) {
        val currentFood = detailState.food!!
        val currentImages = detailState.images
        ModalBottomSheet(
            onDismissRequest = viewModel::hideRecordDetail,
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = Color.White
        ) {
            RecordDetailContent(
                food = currentFood,
                images = currentImages,
                onImageClick = { path -> viewModel.showPhotoViewer(path, currentImages) },
                onEdit = {
                    viewModel.hideRecordDetail()
                    viewModel.startEdit(currentFood)
                },
                onDelete = {
                    viewModel.hideRecordDetail()
                    viewModel.deleteFood(currentFood)
                },
                onDismiss = viewModel::hideRecordDetail
            )
        }
    }

    CompositionLocalProvider(com.example.recipe_owner.ui.theme.LocalCategoryColorMap provides categoryColorMap) {
        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                BottomNavBar(selectedTab = lifeState.currentTab, onTabSelected = viewModel::selectTab)
            }
        ) { paddingValues ->
            Box(modifier = Modifier.padding(paddingValues).fillMaxSize()) {
                when (lifeState.currentTab) {
                0 -> HomeScreen(
                    lifeState = lifeState,
                    uiState = uiState,
                    foodListState = foodListState,
                    allCategoryDefs = allCategoryDefs,
                    onSearchToggle = viewModel::toggleSearch,
                    onSearchQueryChange = viewModel::setSearchQuery,
                    onCategorySelect = viewModel::selectCategory,
                    onRecordClick = viewModel::showRecordDetail,
                    onDeleteFood = viewModel::deleteFood,
                    onEditFood = viewModel::startEdit,
                    onFabClick = { viewModel.showAddRecord(lifeState.selectedCategory.ifEmpty { "FOOD" }) }
                )
                1 -> PlaceholderScreen("统计", Color(0xFF2196F3))
                2 -> CalendarScreen(
                    uiState = calendarUiState,
                    onPreviousMonth = calendarViewModel::previousMonth,
                    onNextMonth = calendarViewModel::nextMonth,
                    onDaySelected = calendarViewModel::selectDay
                )
                3 -> ProfileScreen(
                    categories = allCategoryDefs,
                    uiState = profileUiState,
                    onAddCategory = profileViewModel::showAddDialog,
                    onEditCategory = profileViewModel::showEditDialog,
                    onSaveCategory = profileViewModel::saveCategory,
                    onDeleteCategory = profileViewModel::deleteCategory,
                    onMoveCategory = profileViewModel::moveCategory,
                    onReorderCategories = profileViewModel::reorderCategories,
                    onDismissDialog = profileViewModel::hideDialog,
                    onDialogNameChange = profileViewModel::updateDialogName,
                    onDialogColorChange = profileViewModel::updateDialogColor,
                    onDialogEmojiChange = profileViewModel::updateDialogEmoji
                )
            }
        }
    }
    }
}

@Composable
private fun PlaceholderScreen(title: String, color: Color) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                Icons.Default.Star,
                contentDescription = null,
                tint = color.copy(alpha = 0.3f),
                modifier = Modifier.size(64.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = title,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF757575)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "功能开发中...",
                fontSize = 14.sp,
                color = Color(0xFF757575).copy(alpha = 0.6f)
            )
        }
    }
}
