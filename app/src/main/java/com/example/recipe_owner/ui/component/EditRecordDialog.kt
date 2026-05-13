package com.example.recipe_owner.ui.component

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.example.recipe_owner.ui.model.CategoryDef
import com.example.recipe_owner.ui.model.EditFoodState
import com.example.recipe_owner.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Green50 = Color(0xFFE8F5E9)
private val DividerColor = Color(0xFFEEEEEE)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditRecordDialog(
    editState: EditFoodState,
    onNameChange: (String) -> Unit,
    onCaloriesChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onDataValueChange: (String) -> Unit,
    onCategoryChange: (String) -> Unit,
    onDateChange: (Long) -> Unit,
    onTimeChange: (Int, Int) -> Unit,
    onPickImage: () -> Unit,
    onDeleteExistingImage: (Int) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit,
    allCategoryDefs: List<CategoryDef> = CategoryConfig.categories
) {
    val food = editState.editingFood ?: return
    val currentCat = allCategoryDefs.find { it.key == editState.editCategory } ?: allCategoryDefs.first()
    val catColor = currentCat.color
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    val dateFormat = SimpleDateFormat("yyyy年M月d日", Locale.getDefault())
    val displayDate = dateFormat.format(Date(editState.editDateMillis))
    val displayTime = String.format(Locale.getDefault(), "%02d:%02d", editState.editHour, editState.editMinute)

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = editState.editDateMillis
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { onDateChange(it) }
                    showDatePicker = false
                }) { Text("确定") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("取消") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showTimePicker) {
        val timePickerState = rememberTimePickerState(
            initialHour = editState.editHour,
            initialMinute = editState.editMinute,
            is24Hour = true
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text("选择时间", fontWeight = FontWeight.Bold) },
            text = { TimePicker(state = timePickerState) },
            confirmButton = {
                TextButton(onClick = {
                    onTimeChange(timePickerState.hour, timePickerState.minute)
                    showTimePicker = false
                }) { Text("确定") }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) { Text("取消") }
            }
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("编辑记录", fontWeight = FontWeight.Bold) },
        text = {
            Column {
                // Category selector
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    allCategoryDefs.forEach { c ->
                        val isSelected = c.key == editState.editCategory
                        val bg by animateColorAsState(
                            targetValue = if (isSelected) c.color else c.color.copy(alpha = 0.08f),
                            label = c.key
                        )
                        val tc by animateColorAsState(
                            targetValue = if (isSelected) Color.White else c.color,
                            label = "${c.key}t"
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(bg)
                                .clickable { onCategoryChange(c.key) }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(text = c.label, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = tc)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))

                // Date/time row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { showDatePicker = true },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.DateRange, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(displayDate, fontSize = 12.sp, color = TextSecondary)
                    }
                    OutlinedButton(
                        onClick = { showTimePicker = true },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(displayTime, fontSize = 12.sp, color = TextSecondary)
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))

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
                if (food.category == "FOOD" || editState.editCategory == "FOOD") {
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
