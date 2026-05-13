package com.example.recipe_owner.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.recipe_owner.ui.model.CategoryConfig
import com.example.recipe_owner.ui.theme.Green50
import com.example.recipe_owner.ui.theme.Purple40
import com.example.recipe_owner.ui.theme.Purple60
import com.example.recipe_owner.ui.theme.Purple80
import com.example.recipe_owner.ui.theme.Purple90
import com.example.recipe_owner.ui.theme.Purple50
import com.example.recipe_owner.ui.theme.Purple95
import com.example.recipe_owner.ui.theme.TextSecondary
import com.example.recipe_owner.ui.theme.TextPrimary
import com.example.recipe_owner.ui.theme.TextTertiary

@Composable
fun HeaderSection(
    greeting: String,
    period: String,
    quote: String,
    totalCalories: Int,
    recordCount: Int,
    selectedCategory: String,
    isSearchVisible: Boolean,
    searchQuery: String,
    allCategoryDefs: List<com.example.recipe_owner.ui.model.CategoryDef> = com.example.recipe_owner.ui.model.CategoryConfig.categories,
    onSearchToggle: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onCategorySelect: (String) -> Unit
) {
    Column {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(Purple95, Purple90, Purple80.copy(alpha = 0.3f)),
                        start = Offset.Zero,
                        end = Offset(1000f, 800f)
                    ),
                    shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)
                )
                .shadow(8.dp, RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
        ) {
            Column(modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 20.dp, bottom = 16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = greeting,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = Purple40
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Purple60.copy(alpha = 0.15f))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = period,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Purple60
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = quote,
                            fontSize = 13.sp,
                            color = TextSecondary,
                            lineHeight = 18.sp
                        )
                    }
                    IconButton(
                        onClick = onSearchToggle,
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.8f))
                    ) {
                        Icon(
                            Icons.Default.Search,
                            contentDescription = "搜索",
                            tint = Purple40,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                AnimatedVisibility(
                    visible = isSearchVisible,
                    enter = expandVertically(animationSpec = tween(250)) + fadeIn(tween(200)),
                    exit = shrinkVertically(animationSpec = tween(200)) + fadeOut(tween(150))
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = onSearchQueryChange,
                        placeholder = { Text("搜索记录...", color = TextTertiary) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Purple50,
                            unfocusedBorderColor = Color.Transparent,
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White
                        ),
                        shape = RoundedCornerShape(14.dp),
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { onSearchQueryChange("") }) {
                                    Icon(Icons.Default.Close, contentDescription = "清除", tint = TextTertiary)
                                }
                            }
                        }
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatCard(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Default.List,
                        label = "今日记录",
                        value = "$recordCount",
                        unit = "条",
                        containerColor = Purple60.copy(alpha = 0.12f),
                        valueColor = Purple40
                    )
                    StatCard(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Default.DateRange,
                        label = "今日热量",
                        value = "$totalCalories",
                        unit = "kcal",
                        containerColor = Green50.copy(alpha = 0.12f),
                        valueColor = Green50
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                CategoryFilterRow(
                    categories = allCategoryDefs,
                    selectedCategory = selectedCategory,
                    onCategorySelect = onCategorySelect
                )
            }
        }
    }
}

@Composable
private fun StatCard(
    modifier: Modifier = Modifier,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    unit: String,
    containerColor: Color,
    valueColor: Color
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.7f))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(containerColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = valueColor, modifier = Modifier.size(18.dp))
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(text = value + unit, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            Text(text = label, fontSize = 11.sp, color = TextTertiary)
        }
    }
}

@Composable
private fun CategoryFilterRow(
    categories: List<com.example.recipe_owner.ui.model.CategoryDef> = com.example.recipe_owner.ui.model.CategoryConfig.categories,
    selectedCategory: String,
    onCategorySelect: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        categories.forEach { c ->
            val isSelected = c.key == selectedCategory
            val bg by animateColorAsState(
                targetValue = if (isSelected) c.color else Color.White.copy(alpha = 0.6f),
                label = c.key
            )
            val tc by animateColorAsState(
                targetValue = if (isSelected) Color.White else c.color,
                label = "${c.key}t"
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(22.dp))
                    .background(bg)
                    .clickable { onCategorySelect(c.key) }
                    .padding(horizontal = 14.dp, vertical = 7.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(if (isSelected) Color.White.copy(alpha = 0.6f) else c.color)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = c.label,
                        fontSize = 13.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                        color = tc
                    )
                }
            }
        }
    }
}

@Composable
fun TimelineHeader(recordCount: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "时间轴",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            if (recordCount > 0) {
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "$recordCount",
                    fontSize = 11.sp,
                    color = Color.White,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier
                        .background(Purple50, CircleShape)
                        .padding(horizontal = 7.dp, vertical = 2.dp)
                )
            }
        }
    }
}

@Composable
fun EmptyState() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 80.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(Purple95),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.List,
                contentDescription = null,
                tint = Purple60,
                modifier = Modifier.size(32.dp)
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "今天还没有记录",
            fontSize = 17.sp,
            fontWeight = FontWeight.Medium,
            color = TextPrimary
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "点击下方 + 按钮开始记录生活",
            fontSize = 14.sp,
            color = TextTertiary
        )
    }
}
