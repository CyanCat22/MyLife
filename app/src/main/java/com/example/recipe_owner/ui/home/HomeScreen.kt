package com.example.recipe_owner.ui.home

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.recipe_owner.data.FoodEntity
import com.example.recipe_owner.data.FoodImageEntity
import com.example.recipe_owner.ui.component.AddRecordFab
import com.example.recipe_owner.ui.model.FoodListState
import com.example.recipe_owner.ui.model.FoodUiState
import com.example.recipe_owner.ui.model.LifeUiState
import com.example.recipe_owner.ui.model.TimelineItem

@Composable
fun HomeScreen(
    lifeState: LifeUiState,
    uiState: FoodUiState,
    foodListState: FoodListState,
    allCategoryDefs: List<com.example.recipe_owner.ui.model.CategoryDef>,
    onSearchToggle: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onCategorySelect: (String) -> Unit,
    onRecordClick: (FoodEntity, List<FoodImageEntity>) -> Unit,
    onDeleteFood: (FoodEntity) -> Unit,
    onEditFood: (FoodEntity) -> Unit,
    onFabClick: () -> Unit
) {
    val listState = rememberLazyListState()
    val fabVisible by remember {
        derivedStateOf {
            val firstItem = listState.firstVisibleItemIndex
            val offset = listState.firstVisibleItemScrollOffset
            firstItem == 0 && offset < 200
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize()
        ) {
            item {
                HeaderSection(
                    greeting = lifeState.greeting,
                    period = lifeState.greetingPeriod,
                    quote = lifeState.quote,
                    totalCalories = foodListState.totalCalories,
                    recordCount = foodListState.recordCount,
                    selectedCategory = lifeState.selectedCategory,
                    isSearchVisible = lifeState.isSearchVisible,
                    searchQuery = lifeState.searchQuery,
                    allCategoryDefs = allCategoryDefs,
                    onSearchToggle = onSearchToggle,
                    onSearchQueryChange = onSearchQueryChange,
                    onCategorySelect = onCategorySelect
                )
            }

            item {
                Spacer(modifier = Modifier.height(12.dp))
                TimelineHeader(recordCount = foodListState.recordCount)
            }

            if (foodListState.timelineItems.isEmpty()) {
                item {
                    EmptyState()
                }
            } else {
                itemsIndexed(foodListState.timelineItems) { _, item ->
                    when (item) {
                        is TimelineItem.DateHeader -> DateHeaderItem(label = item.label, count = item.count)
                        is TimelineItem.FoodEntry -> SwipeToDeleteFoodItem(
                            food = item.food,
                            images = item.images,
                            timeLabel = item.timeLabel,
                            onClick = { onRecordClick(item.food, item.images) },
                            onDelete = { onDeleteFood(item.food) },
                            onEdit = { onEditFood(item.food) }
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(80.dp)) }
        }

        AddRecordFab(
            onClick = onFabClick,
            visible = fabVisible,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 24.dp, bottom = 90.dp)
        )
    }
}
