package com.example.recipe_owner.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.recipe_owner.data.FoodEntity
import com.example.recipe_owner.data.FoodImageEntity
import com.example.recipe_owner.ui.component.DeleteConfirmDialog
import com.example.recipe_owner.ui.model.CategoryConfig
import com.example.recipe_owner.ui.theme.DividerColor
import com.example.recipe_owner.ui.theme.Purple95
import com.example.recipe_owner.ui.theme.TextPrimary
import com.example.recipe_owner.ui.theme.TextSecondary
import com.example.recipe_owner.ui.theme.TextTertiary

@Composable
fun DateHeaderItem(label: String, count: Int = 0) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 24.dp, end = 24.dp, top = 20.dp, bottom = 4.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(Purple50.copy(alpha = 0.3f))
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = label,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )
            if (count > 0) {
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(Purple50.copy(alpha = 0.1f))
                        .padding(horizontal = 7.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "${count}条",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = Purple50
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        HorizontalDivider(thickness = 1.dp, color = DividerColor)
    }
}

@Composable
fun SwipeToDeleteFoodItem(
    food: FoodEntity,
    images: List<FoodImageEntity>,
    timeLabel: String,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    onEdit: () -> Unit
) {
    var showDeleteConfirm by remember { mutableStateOf(false) }

    if (showDeleteConfirm) {
        DeleteConfirmDialog(
            foodName = food.name,
            onConfirm = {
                onDelete()
                showDeleteConfirm = false
            },
            onDismiss = { showDeleteConfirm = false }
        )
    }

    TimelineRecordCard(
        food = food,
        images = images,
        timeLabel = timeLabel,
        onClick = onClick,
        onEdit = onEdit,
        onDeleteClick = { showDeleteConfirm = true }
    )
}

@Composable
fun TimelineRecordCard(
    food: FoodEntity,
    images: List<FoodImageEntity>,
    timeLabel: String,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDeleteClick: () -> Unit = {}
) {
    val catColor = com.example.recipe_owner.ui.theme.LocalCategoryColorMap.current[food.category] ?: com.example.recipe_owner.ui.model.CategoryConfig.categoryColor(food.category)
    val catLabel = com.example.recipe_owner.ui.model.CategoryConfig.categories.find { it.key == food.category }?.label ?: food.category

    Row(modifier = Modifier.padding(horizontal = 24.dp, vertical = 6.dp)) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(28.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(catColor)
            )
            Box(
                modifier = Modifier
                    .width(2.dp)
                    .height(if (images.isEmpty()) 70.dp else 140.dp)
                    .background(DividerColor)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Card(
            modifier = Modifier.weight(1f).clickable { onClick() },
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .background(catColor)
                )
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(catColor.copy(alpha = 0.1f))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = timeLabel,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = catColor.copy(alpha = 0.8f)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = food.name,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = onEdit, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Default.Edit, contentDescription = "编辑", tint = TextTertiary, modifier = Modifier.size(15.dp))
                        }
                        IconButton(onClick = onDeleteClick, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Default.Delete, contentDescription = "删除", tint = TextTertiary, modifier = Modifier.size(15.dp))
                        }
                    }

                    if (food.description.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = food.description,
                            fontSize = 13.sp,
                            color = TextSecondary,
                            lineHeight = 18.sp
                        )
                    }

                    if (food.dataValue.isNotEmpty() || food.calories != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(catColor.copy(alpha = 0.1f))
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = catLabel,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = catColor.copy(alpha = 0.8f)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            if (food.dataValue.isNotEmpty()) {
                                Text(
                                    text = food.dataValue,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = catColor
                                )
                            }
                            if (food.calories != null) {
                                if (food.dataValue.isNotEmpty()) Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "${food.calories} kcal",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Green50
                                )
                            }
                        }
                    }

                    if (images.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        TimelineImagesRow(images = images)
                    }
                }
            }
        }
    }
}

private val Green50 = Color(0xFF4CAF50)
private val Purple50 = Color(0xFF8B5CF6)

@Composable
fun TimelineImagesRow(
    images: List<FoodImageEntity>
) {
    val context = LocalContext.current
    val maxVisible = if (images.size <= 3) images.size else 2
    val overflowCount = images.size - maxVisible

    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        images.take(maxVisible).forEach { img ->
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(img.imagePath)
                    .crossfade(true)
                    .build(),
                contentDescription = null,
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Purple95),
                contentScale = ContentScale.Fit
            )
        }
        if (overflowCount > 0) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(DividerColor),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "+$overflowCount",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextTertiary
                )
            }
        }
    }
}
