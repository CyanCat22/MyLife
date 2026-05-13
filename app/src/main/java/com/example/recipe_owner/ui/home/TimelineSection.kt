package com.example.recipe_owner.ui.home

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.recipe_owner.data.FoodEntity
import com.example.recipe_owner.data.FoodImageEntity
import com.example.recipe_owner.ui.component.DeleteConfirmDialog
import com.example.recipe_owner.ui.model.CategoryConfig
import kotlin.math.abs
import kotlin.math.roundToInt

private val Green50 = Color(0xFFE8F5E9)
private val Green400 = Color(0xFF66BB6A)
private val CategoryFood = Color(0xFF4CAF50)
private val TextPrimary = Color(0xFF212121)
private val TextSecondary = Color(0xFF757575)
private val DividerColor = Color(0xFFE0E0E0)

@Composable
fun DateHeaderItem(label: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 8.dp)
    ) {
        Text(
            text = label,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )
        Spacer(modifier = Modifier.height(6.dp))
        HorizontalDivider(
            thickness = 1.dp,
            color = DividerColor
        )
    }
}

private val SwipeThreshold = 150f

@Composable
fun SwipeToDeleteFoodItem(
    food: FoodEntity,
    images: List<FoodImageEntity>,
    timeLabel: String,
    onDelete: () -> Unit,
    onEdit: () -> Unit,
    onImageClick: (String) -> Unit
) {
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var dragOffset by remember { mutableFloatStateOf(0f) }

    val animatedOffset by animateFloatAsState(
        targetValue = dragOffset,
        animationSpec = tween(200),
        label = "swipeOffset"
    )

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

    Box(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(Color(0xFFE8F5E9)),
            contentAlignment = Alignment.CenterEnd
        ) {
            Icon(
                Icons.Default.Delete,
                contentDescription = "删除",
                modifier = Modifier.padding(end = 24.dp),
                tint = Color.White
            )
        }

        Box(
            modifier = Modifier
                .offset { IntOffset(animatedOffset.roundToInt(), 0) }
            //监听事件左滑删除
//                .pointerInput(Unit) {
//                    detectHorizontalDragGestures(
//                        onDragEnd = {
//                            if (abs(dragOffset) > SwipeThreshold) {
//                                showDeleteConfirm = true
//                            }
//                            dragOffset = 0f
//                        },
//                        onDragCancel = { dragOffset = 0f },
//                        onHorizontalDrag = { _, dragAmount ->
//                            dragOffset = (dragOffset + dragAmount).coerceIn(-300f, 300f)
//                        }
//                    )
//                }
        ) {
            TimelineRecordCard(
                food = food,
                images = images,
                timeLabel = timeLabel,
                onEdit = onEdit,
                onImageClick = onImageClick,
                onDeleteClick = { showDeleteConfirm = true }
            )
        }
    }
}

@Composable
fun TimelineRecordCard(
    food: FoodEntity,
    images: List<FoodImageEntity>,
    timeLabel: String,
    onEdit: () -> Unit,
    onImageClick: (String) -> Unit,
    onDeleteClick: () -> Unit = {}
) {
    val catColor = CategoryConfig.categoryColor(food.category)
    val catLabel = CategoryConfig.categories.find { it.key == food.category }?.label ?: ""

    Row(modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(24.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .shadow(2.dp, CircleShape)
                    .clip(CircleShape)
                    .background(
                        brush = Brush.radialGradient(
                            colors = listOf(catColor.copy(alpha = 0.9f), catColor),
                            center = Offset(0.3f, 0.3f),
                            radius = 0.5f
                        )
                    )
            )
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(if (images.isEmpty()) 60.dp else 130.dp)
                    .background(Color(0xFFE0E0E0))
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        Card(
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = food.name,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = timeLabel,
                        fontSize = 11.sp,
                        color = TextSecondary.copy(alpha = 0.5f)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    IconButton(onClick = onEdit, modifier = Modifier.size(26.dp)) {
                        Icon(Icons.Default.Edit, contentDescription = "编辑", tint = TextSecondary.copy(alpha = 0.2f), modifier = Modifier.size(13.dp))
                    }
                    IconButton(onClick = onDeleteClick, modifier = Modifier.size(26.dp)) {
                        Icon(Icons.Default.Delete, contentDescription = "删除", tint = TextSecondary.copy(alpha = 0.2f), modifier = Modifier.size(13.dp))
                    }
                }

                if (food.description.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = food.description,
                        fontSize = 13.sp,
                        color = TextSecondary,
                        lineHeight = 18.sp
                    )
                }

                if (food.dataValue.isNotEmpty() || food.calories != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(catColor.copy(alpha = 0.1f))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = catLabel,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium,
                                color = catColor.copy(alpha = 0.7f)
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
                                color = CategoryFood
                            )
                        }
                    }
                }

                if (images.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    TimelineImagesRow(images = images, onImageClick = onImageClick)
                }
            }
        }
    }
}

@Composable
fun TimelineImagesRow(
    images: List<FoodImageEntity>,
    onImageClick: (String) -> Unit
) {
    val maxVisible = if (images.size <= 3) images.size else 2
    val overflowCount = images.size - maxVisible

    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        images.take(maxVisible).forEach { img ->
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(img.imagePath)
                    .crossfade(true)
                    .build(),
                contentDescription = null,
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Green50)
                    .clickable { onImageClick(img.imagePath) },
                contentScale = ContentScale.Crop
            )
        }
        if (overflowCount > 0) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFFF5F5F5))
                    .clickable { onImageClick(images[0].imagePath) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "+$overflowCount",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextSecondary.copy(alpha = 0.6f)
                )
            }
        }
    }
}
