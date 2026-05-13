package com.example.recipe_owner.ui.calendar

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.recipe_owner.ui.model.CategoryConfig
import com.example.recipe_owner.ui.theme.DividerColor
import com.example.recipe_owner.ui.theme.Purple40
import com.example.recipe_owner.ui.theme.Purple50
import com.example.recipe_owner.ui.theme.Purple60
import com.example.recipe_owner.ui.theme.Purple95
import com.example.recipe_owner.ui.theme.TextPrimary
import com.example.recipe_owner.ui.theme.TextSecondary
import com.example.recipe_owner.ui.theme.TextTertiary
import java.util.Calendar

private val weekDayLabels = listOf("日", "一", "二", "三", "四", "五", "六")
private val monthLabels = listOf("1月", "2月", "3月", "4月", "5月", "6月", "7月", "8月", "9月", "10月", "11月", "12月")

@Composable
fun CalendarScreen(uiState: CalendarUiState, onPreviousMonth: () -> Unit, onNextMonth: () -> Unit, onDaySelected: (Int) -> Unit) {
    val daysGrid = remember(uiState.year, uiState.month) { buildDaysGrid(uiState.year, uiState.month) }

    LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        item {
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onPreviousMonth) {
                    Icon(Icons.Default.KeyboardArrowLeft, contentDescription = "上月", tint = Purple40)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${uiState.year}年${monthLabels[uiState.month]}",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    if (uiState.monthRecords > 0) {
                        Text(
                            text = "${uiState.monthRecords}条记录",
                            fontSize = 11.sp,
                            color = TextTertiary
                        )
                    }
                }
                IconButton(onClick = onNextMonth) {
                    Icon(Icons.Default.KeyboardArrowRight, contentDescription = "下月", tint = Purple40)
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        weekDayLabels.forEach { label ->
                            Text(
                                text = label,
                                modifier = Modifier.weight(1f),
                                textAlign = TextAlign.Center,
                                fontSize = 12.sp,
                                color = TextTertiary,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    HorizontalDivider(color = DividerColor, thickness = 0.5.dp)
                    Spacer(modifier = Modifier.height(4.dp))
                    daysGrid.chunked(7).forEach { week ->
                        Row(modifier = Modifier.fillMaxWidth()) {
                            week.forEach { day ->
                                DayCell(
                                    day = day,
                                    isMarked = day != null && day in uiState.markedDays,
                                    isSelected = day != null && day == uiState.selectedDay,
                                    onDayClick = { if (day != null) onDaySelected(day) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }

        if (uiState.selectedDay != null) {
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "${uiState.year}年${uiState.month + 1}月${uiState.selectedDay}日 记录",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            if (uiState.selectedDayRecords.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "当日无记录", fontSize = 14.sp, color = TextTertiary)
                    }
                }
            } else {
                items(uiState.selectedDayRecords) { record ->
                    CalendarRecordCard(record = record)
                }
            }
        }

        item { Spacer(modifier = Modifier.height(80.dp)) }
    }
}

@Composable
private fun DayCell(
    day: Int?,
    isMarked: Boolean,
    isSelected: Boolean,
    onDayClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg by animateColorAsState(
        targetValue = when {
            isSelected -> Purple50
            day != null -> Color.Transparent
            else -> Color.Transparent
        },
        label = "dayBg"
    )
    val textColor = when {
        isSelected -> Color.White
        day != null -> TextPrimary
        else -> Color.Transparent
    }

    Box(
        modifier = modifier.aspectRatio(1f).padding(2.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(bg)
                .clickable(enabled = day != null) { onDayClick() },
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (day != null) {
                    Text(
                        text = "$day",
                        fontSize = 13.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        color = textColor
                    )
                    if (isMarked && !isSelected) {
                        Box(
                            modifier = Modifier
                                .size(4.dp)
                                .clip(CircleShape)
                                .background(Purple60)
                        )
                    }
                    if (isSelected) {
                        Box(
                            modifier = Modifier
                                .size(4.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.7f))
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarRecordCard(record: CalendarRecord) {
    val catColor = com.example.recipe_owner.ui.theme.LocalCategoryColorMap.current[record.food.category] ?: com.example.recipe_owner.ui.model.CategoryConfig.categoryColor(record.food.category)
    val catLabel = com.example.recipe_owner.ui.model.CategoryConfig.categories.find { it.key == record.food.category }?.label ?: record.food.category

    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(catColor)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = record.food.name, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                if (record.food.description.isNotEmpty()) {
                    Text(text = record.food.description, fontSize = 12.sp, color = TextSecondary, maxLines = 1)
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(catColor.copy(alpha = 0.1f))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(text = catLabel, fontSize = 10.sp, fontWeight = FontWeight.Medium, color = catColor)
            }
            Spacer(modifier = Modifier.width(6.dp))
            Text(text = record.timeLabel, fontSize = 11.sp, color = TextTertiary)
        }
    }
}

private fun buildDaysGrid(year: Int, month: Int): List<Int?> {
    val cal = Calendar.getInstance().apply { set(year, month, 1) }
    val firstDayOfWeek = cal.get(Calendar.DAY_OF_WEEK) // 1=Sun
    val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    val cells = mutableListOf<Int?>()
    repeat(firstDayOfWeek - 1) { cells.add(null) }
    for (d in 1..daysInMonth) cells.add(d)
    while (cells.size % 7 != 0) cells.add(null)
    return cells
}
