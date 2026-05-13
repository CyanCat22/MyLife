package com.example.recipe_owner.ui.component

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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.example.recipe_owner.ui.model.CategoryConfig
import com.example.recipe_owner.ui.theme.DividerColor
import com.example.recipe_owner.ui.theme.TextPrimary
import com.example.recipe_owner.ui.theme.TextSecondary
import com.example.recipe_owner.ui.theme.TextTertiary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun RecordDetailContent(
    food: FoodEntity,
    images: List<FoodImageEntity>,
    onImageClick: (String) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    val catColor = com.example.recipe_owner.ui.theme.LocalCategoryColorMap.current[food.category] ?: com.example.recipe_owner.ui.model.CategoryConfig.categoryColor(food.category)
    val catLabel = com.example.recipe_owner.ui.model.CategoryConfig.categories.find { it.key == food.category }?.label ?: food.category
    val dateStr = SimpleDateFormat("M月d日 HH:mm", Locale.getDefault()).format(Date(food.timestamp))
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
    ) {
        // Drag handle
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp, bottom = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(width = 36.dp, height = 4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(DividerColor)
            )
        }

        // Close button
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.End
        ) {
            IconButton(onClick = onDismiss) {
                Icon(Icons.Default.Close, contentDescription = "关闭", tint = TextTertiary)
            }
        }

        // Image carousel
        if (images.isNotEmpty()) {
            val pagerState = rememberPagerState(pageCount = { images.size })
            Column {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(320.dp)
                ) { page ->
                    val img = images[page]
                    AsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(img.imagePath)
                            .crossfade(true)
                            .build(),
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(320.dp)
                            .background(DividerColor)
                            .clickable { onImageClick(img.imagePath) },
                        contentScale = ContentScale.Fit
                    )
                }
                // Page indicator
                if (images.size > 1) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        repeat(images.size) { i ->
                            Box(
                                modifier = Modifier
                                    .padding(horizontal = 3.dp)
                                    .size(if (i == pagerState.currentPage) 8.dp else 6.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (i == pagerState.currentPage) catColor
                                        else DividerColor
                                    )
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        // Content area
        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
            // Category badge + time
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(catColor.copy(alpha = 0.12f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = catLabel,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = catColor
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = dateStr,
                    fontSize = 12.sp,
                    color = TextTertiary
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Title
            Text(
                text = food.name,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                lineHeight = 28.sp
            )

            // Description
            if (food.description.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = food.description,
                    fontSize = 15.sp,
                    color = TextSecondary,
                    lineHeight = 22.sp
                )
            }

            // Data value
            if (food.dataValue.isNotEmpty() || food.calories != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(catColor.copy(alpha = 0.06f))
                        .padding(16.dp)
                ) {
                    Column {
                        if (food.dataValue.isNotEmpty()) {
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(
                                    text = food.dataValue,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = catColor
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = dataUnit(food.category),
                                    fontSize = 13.sp,
                                    color = catColor.copy(alpha = 0.7f),
                                    modifier = Modifier.padding(bottom = 4.dp)
                                )
                            }
                        }
                        if (food.calories != null) {
                            if (food.dataValue.isNotEmpty()) Spacer(modifier = Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(
                                    text = "${food.calories}",
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CategoryFood
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "kcal",
                                    fontSize = 13.sp,
                                    color = CategoryFood.copy(alpha = 0.7f),
                                    modifier = Modifier.padding(bottom = 4.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
            HorizontalDivider(color = DividerColor)
            Spacer(modifier = Modifier.height(16.dp))

            // Action buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = {
                        onDismiss()
                        onEdit()
                    },
                    modifier = Modifier.weight(1f).height(44.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = catColor.copy(alpha = 0.12f)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp), tint = catColor)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("编辑", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = catColor)
                }
                Button(
                    onClick = {
                        onDismiss()
                        onDelete()
                    },
                    modifier = Modifier.weight(1f).height(44.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFEE2E2)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(18.dp), tint = Color(0xFFDC2626))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("删除", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Color(0xFFDC2626))
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

private val CategoryFood = Color(0xFF4CAF50)

private fun dataUnit(category: String): String = when (category) {
    "FOOD" -> "kcal"
    "FITNESS" -> "min"
    "SLEEP" -> "h"
    "MOOD" -> "分"
    else -> ""
}
