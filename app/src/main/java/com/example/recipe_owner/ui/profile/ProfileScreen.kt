package com.example.recipe_owner.ui.profile

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.List
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.IntOffset
import kotlin.math.abs
import kotlin.math.roundToInt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.zIndex
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.recipe_owner.ui.model.CategoryConfig
import com.example.recipe_owner.ui.model.CategoryDef
import com.example.recipe_owner.ui.theme.Purple50
import com.example.recipe_owner.ui.theme.TextPrimary
import com.example.recipe_owner.ui.theme.TextSecondary
import com.example.recipe_owner.ui.theme.TextTertiary

private val presetColors = listOf(
    "#4CAF50", "#2196F3", "#9C27B0", "#FFC107", "#FF5722",
    "#E91E63", "#00BCD4", "#795548", "#607D8B", "#3F51B5",
    "#CDDC39", "#FF9800", "#F44336", "#673AB7", "#009688",
    "#8BC34A", "#03A9F4", "#E040FB", "#FF6F00", "#00C853"
)

private val presetEmojis = listOf(
    "\uD83C\uDF7D\uFE0F", "\uD83C\uDFCB\uFE0F", "\uD83C\uDF19", "\uD83D\uDE0A", "\uD83D\uDD32",
    "\uD83D\uDC36", "\uD83D\uDC31", "\uD83C\uDF3F", "\uD83C\uDFC3", "\uD83D\uDCDA",
    "\uD83C\uDFA8", "\uD83C\uDFB5", "\u2708\uFE0F", "\uD83D\uDCF1", "\uD83D\uDCBB",
    "\uD83C\uDFE0", "\uD83D\uDCB0", "\uD83C\uDFC1", "\u26BD\uFE0F", "\uD83C\uDF3B",
    "\uD83C\uDF4E", "\uD83C\uDF4A", "\u2615", "\uD83C\uDF55", "\uD83C\uDF6B",
    "\uD83D\uDC1F", "\uD83D\uDC26", "\uD83D\uDC33", "\uD83D\uDC3C", "\uD83D\uDC2D",
    "\uD83C\uDFC0", "\uD83C\uDFBE", "\uD83C\uDFB6", "\uD83C\uDFAE", "\uD83C\uDFAC",
    "\uD83D\uDCF7", "\uD83D\uDCDC", "\uD83D\uDCD6", "\u270F\uFE0F", "\uD83D\uDD8D\uFE0F",
    "\uD83D\uDE80", "\uD83D\uDE8B", "\uD83D\uDE97", "\u26FD\uFE0F", "\uD83D\uDEF4",
    "\uD83C\uDF1F", "\u2600\uFE0F", "\u2601\uFE0F", "\u2B50", "\uD83C\uDF08",
    "\u2764\uFE0F", "\uD83D\uDC93", "\uD83D\uDE0D", "\uD83D\uDE18", "\uD83D\uDE02",
    "\uD83D\uDE2E", "\uD83D\uDE12", "\uD83D\uDE22", "\uD83D\uDE29", "\uD83D\uDC4D",
    "\uD83D\uDC4E", "\uD83D\uDC4F", "\uD83C\uDF89", "\uD83C\uDF88", "\uD83C\uDF81",
    "\uD83C\uDF8A", "\uD83D\uDEAA", "\uD83D\uDD12", "\uD83D\uDD13", "\uD83D\uDD11",
    "\uD83D\uDEB7", "\u26A0\uFE0F", "\u2139\uFE0F", "\u267B\uFE0F", "\uD83D\uDD04",
    "\uD83D\uDCA1", "\uD83D\uDD25", "\uD83D\uDCA6", "\uD83D\uDCA8", "\uD83C\uDF0D",
    "\uD83C\uDF0E", "\uD83C\uDF0F", "\uD83C\uDF1E", "\uD83C\uDF15", "\u2604\uFE0F",
    "\uD83C\uDF2B\uFE0F", "\uD83C\uDF2C\uFE0F", "\uD83C\uDF24\uFE0F", "\uD83C\uDF25\uFE0F", "\u26C8\uFE0F",
    "\uD83C\uDF27\uFE0F", "\uD83C\uDF0A", "\uD83C\uDFC4", "\uD83D\uDEB4", "\uD83C\uDFD4\uFE0F",
    "\u26F3", "\uD83C\uDFF8", "\uD83C\uDFA3", "\uD83C\uDFB2", "\uD83C\uDFB0",
    "\uD83C\uDFB9", "\uD83C\uDFBC", "\uD83C\uDFA9", "\uD83D\uDC51", "\uD83D\uDC5C",
    "\uD83D\uDCB8", "\uD83D\uDCB3", "\uD83D\uDEE0\uFE0F", "\uD83D\uDD2A", "\uD83D\uDCA3"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    categories: List<CategoryDef>,
    uiState: ProfileUiState,
    onAddCategory: () -> Unit,
    onEditCategory: (CategoryDef) -> Unit,
    onSaveCategory: () -> Unit,
    onDeleteCategory: (CategoryDef) -> Unit,
    onMoveCategory: (Int, Int) -> Unit,
    onReorderCategories: (List<String>) -> Unit,
    onDismissDialog: () -> Unit,
    onDialogNameChange: (String) -> Unit,
    onDialogColorChange: (String) -> Unit,
    onDialogEmojiChange: (String) -> Unit
) {
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var pendingDeleteDef by remember { mutableStateOf<CategoryDef?>(null) }

    if (showDeleteConfirm && pendingDeleteDef != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false; pendingDeleteDef = null },
            title = { Text("删除分类", fontWeight = FontWeight.Bold) },
            text = {
                val msg = if (pendingDeleteDef!!.key in CategoryConfig.builtinKeys)
                    "确定要删除「${pendingDeleteDef!!.label}」分类？删除后该分类将不再显示。"
                else
                    "确定要删除「${pendingDeleteDef!!.label}」分类？已有该分类的记录不会受影响。"
                Text(msg, fontSize = 15.sp)
            },
            confirmButton = {
                TextButton(onClick = {
                    onDeleteCategory(pendingDeleteDef!!)
                    showDeleteConfirm = false
                    pendingDeleteDef = null
                }) { Text("删除", color = Color(0xFFDC2626)) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false; pendingDeleteDef = null }) { Text("取消") }
            }
        )
    }

    if (uiState.showDialog) {
        AlertDialog(
            onDismissRequest = onDismissDialog,
            title = {
                Text(
                    if (uiState.editKey == null) "新建分类" else "编辑分类",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    OutlinedTextField(
                        value = uiState.editName,
                        onValueChange = onDialogNameChange,
                        label = { Text("分类名称") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("选择颜色", fontSize = 13.sp, color = TextSecondary)
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        presetColors.forEach { hex ->
                            val isSelected = hex == uiState.editColor
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(parseHex(hex))
                                    .then(if (isSelected) Modifier.border(3.dp, Color.White, CircleShape) else Modifier)
                                    .then(if (isSelected) Modifier.border(4.dp, parseHex(hex).copy(alpha = 0.4f), CircleShape) else Modifier)
                                    .clickable { onDialogColorChange(hex) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("选择图标", fontSize = 13.sp, color = TextSecondary)
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        presetEmojis.forEach { emoji ->
                            val isSelected = emoji == uiState.editEmoji
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) parseHex(uiState.editColor).copy(alpha = 0.15f) else Color.Transparent)
                                    .clickable { onDialogEmojiChange(emoji) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = emoji, fontSize = 18.sp)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = onSaveCategory,
                    enabled = uiState.editName.isNotBlank()
                ) { Text("保存") }
            },
            dismissButton = { TextButton(onClick = onDismissDialog) { Text("取消") } }
        )
    }

    var dragIndex by remember { mutableIntStateOf(-1) }
    var dragOffset by remember { mutableFloatStateOf(0f) }
    val localCategories = remember(categories) { mutableStateListOf<CategoryDef>().also { it.addAll(categories) } }
    val ITEM_HEIGHT_PX = with(LocalDensity.current) { 72.dp.toPx() }

    // Keep local list in sync when categories change externally (add/delete)
    LaunchedEffect(categories) {
        if (dragIndex < 0) {
            localCategories.clear()
            localCategories.addAll(categories)
        }
    }

    LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        item {
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("分类管理", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                Button(
                    onClick = onAddCategory,
                    colors = ButtonDefaults.buttonColors(containerColor = Purple50),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("新建", fontSize = 13.sp)
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        itemsIndexed(localCategories) { index, def ->
            val isDragging = dragIndex == index
            val offsetY by animateFloatAsState(
                targetValue = if (isDragging) dragOffset else 0f,
                label = "drag"
            )

            Box(
                modifier = Modifier
                    .zIndex(if (isDragging) 1f else 0f)
                    .then(
                        if (isDragging) Modifier.offset { IntOffset(0, offsetY.roundToInt()) }
                        else Modifier
                    )
            ) {
                val isBuiltIn = def.key in CategoryConfig.builtinKeys
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = if (isDragging) 4.dp else 1.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(start = 4.dp, end = 12.dp, top = 12.dp, bottom = 12.dp).fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Drag handle
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .pointerInput(index) {
                                    detectDragGestures(
                                        onDragStart = {
                                            dragIndex = index
                                            dragOffset = 0f
                                        },
                                        onDrag = { change, dragAmount ->
                                            change.consume()
                                            dragOffset += dragAmount.y
                                            val threshold = ITEM_HEIGHT_PX * 0.5f
                                            if (abs(dragOffset) > threshold) {
                                                val direction = if (dragOffset > 0) 1 else -1
                                                val newIdx = (index + direction).coerceIn(0, localCategories.size - 1)
                                                if (newIdx != index) {
                                                    val item = localCategories.removeAt(index)
                                                    localCategories.add(newIdx, item)
                                                    dragIndex = newIdx
                                                    dragOffset = 0f
                                                }
                                            }
                                        },
                                        onDragEnd = {
                                            if (dragIndex >= 0) {
                                                onReorderCategories(localCategories.map { it.key })
                                            }
                                            dragIndex = -1
                                            dragOffset = 0f
                                        },
                                        onDragCancel = {
                                            localCategories.clear()
                                            localCategories.addAll(categories)
                                            dragIndex = -1
                                            dragOffset = 0f
                                        }
                                    )
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.List,
                                contentDescription = "拖拽排序",
                                tint = TextTertiary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        // Clickable content area
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onEditCategory(def) },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(def.bgColor),
                                contentAlignment = Alignment.Center
                            ) { Text(text = def.emoji, fontSize = 20.sp) }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = def.label, fontSize = 15.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                                Text(
                                    text = if (isBuiltIn) "默认分类" else "自定义分类",
                                    fontSize = 11.sp,
                                    color = TextTertiary
                                )
                            }
                            Box(
                                modifier = Modifier.size(12.dp).clip(CircleShape).background(def.color)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            IconButton(onClick = { pendingDeleteDef = def; showDeleteConfirm = true }, modifier = Modifier.size(32.dp)) {
                                Icon(Icons.Default.Delete, contentDescription = "删除", tint = Color(0xFFDC2626), modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(80.dp)) }
    }
}

private fun parseHex(hex: String): Color {
    val s = hex.removePrefix("#")
    val l = s.toLongOrNull(16) ?: 0xFF78909C
    return if (s.length == 6) Color(0xFF000000 or l) else Color(l)
}
