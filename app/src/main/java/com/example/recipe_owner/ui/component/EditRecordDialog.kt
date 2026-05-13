package com.example.recipe_owner.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.recipe_owner.data.FoodImageEntity
import com.example.recipe_owner.ui.model.CategoryConfig
import com.example.recipe_owner.ui.model.EditFoodState

private val Green50 = Color(0xFFE8F5E9)
private val DividerColor = Color(0xFFEEEEEE)

@Composable
fun EditRecordDialog(
    editState: EditFoodState,
    onNameChange: (String) -> Unit,
    onCaloriesChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onDataValueChange: (String) -> Unit,
    onPickImage: () -> Unit,
    onDeleteExistingImage: (Int) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit
) {
    val food = editState.editingFood ?: return
    val catColor = CategoryConfig.categoryColor(food.category)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("编辑记录", fontWeight = FontWeight.Bold) },
        text = {
            Column {
                OutlinedTextField(
                    value = editState.editName,
                    onValueChange = onNameChange,
                    label = { Text("标题") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = fieldColors(catColor)
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = editState.editDescription,
                    onValueChange = onDescriptionChange,
                    label = { Text("描述") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3,
                    colors = fieldColors(catColor)
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = editState.editDataValue,
                    onValueChange = onDataValueChange,
                    label = { Text("数值") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = fieldColors(catColor)
                )
                if (food.category == "FOOD") {
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = editState.editCalories,
                        onValueChange = { value ->
                            if (value.all { it.isDigit() }) onCaloriesChange(value)
                        },
                        label = { Text("热量 (kcal)") },
                        placeholder = { Text("选填") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = fieldColors(catColor)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                TextButton(onClick = onPickImage) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("添加图片", color = catColor)
                }

                val remainingImages = editState.editExistingImages.filter { it.id !in editState.imagesToDelete }
                if (remainingImages.isNotEmpty() || editState.editNewImageUris.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        for (img in remainingImages) {
                            Box {
                                AsyncImage(
                                    model = ImageRequest.Builder(LocalContext.current).data(img.imagePath).crossfade(true).build(),
                                    contentDescription = "图片",
                                    modifier = Modifier.size(56.dp).clip(RoundedCornerShape(6.dp)).background(Green50),
                                    contentScale = ContentScale.Crop
                                )
                                Box(
                                    modifier = Modifier.align(Alignment.TopEnd).size(18.dp).clip(CircleShape)
                                        .background(Color.Black.copy(alpha = 0.5f))
                                        .clickable { onDeleteExistingImage(img.id) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = "删除", tint = Color.White, modifier = Modifier.size(12.dp))
                                }
                            }
                        }
                        for (uri in editState.editNewImageUris) {
                            AsyncImage(
                                model = ImageRequest.Builder(LocalContext.current).data(uri).crossfade(true).build(),
                                contentDescription = "新图片",
                                modifier = Modifier.size(56.dp).clip(RoundedCornerShape(6.dp)).background(Green50),
                                contentScale = ContentScale.Crop
                            )
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onSave) { Text("保存", color = catColor) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("取消") } }
    )
}

@Composable
private fun fieldColors(accentColor: Color) = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = accentColor,
    unfocusedBorderColor = DividerColor,
    cursorColor = accentColor,
    focusedLabelColor = accentColor
)
