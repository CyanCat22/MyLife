package com.example.recipe_owner.ui.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.recipe_owner.data.FoodEntity
import com.example.recipe_owner.data.FoodImageEntity
import com.example.recipe_owner.repository.FoodRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import java.util.Calendar

data class CalendarUiState(
    val year: Int = Calendar.getInstance().get(Calendar.YEAR),
    val month: Int = Calendar.getInstance().get(Calendar.MONTH),
    val selectedDay: Int? = null,
    val markedDays: Set<Int> = emptySet(),
    val selectedDayRecords: List<CalendarRecord> = emptyList(),
    val monthRecords: Int = 0
)

data class CalendarRecord(
    val food: FoodEntity,
    val images: List<FoodImageEntity>,
    val timeLabel: String
)

class CalendarViewModel(
    private val repository: FoodRepository
) : ViewModel() {

    private val _year = MutableStateFlow(Calendar.getInstance().get(Calendar.YEAR))
    private val _month = MutableStateFlow(Calendar.getInstance().get(Calendar.MONTH))
    private val _selectedDay = MutableStateFlow<Int?>(Calendar.getInstance().get(Calendar.DAY_OF_MONTH))

    private val monthRecords: StateFlow<List<FoodEntity>> = combine(_year, _month) { year, month ->
        val (start, end) = monthRange(year, month)
        repository.getFoodsByDateRange(start, end)
    }.flatMapLatest { it }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val uiState: StateFlow<CalendarUiState> = combine(
        _year, _month, _selectedDay, monthRecords
    ) { year, month, selectedDay, records ->
        val markedDays = records.map { it.timestamp.toDayOfMonth() }.toSet()
        val dayRecords = if (selectedDay == null) emptyList()
        else records.filter { it.timestamp.toDayOfMonth() == selectedDay }
        CalendarUiState(
            year = year,
            month = month,
            selectedDay = selectedDay,
            markedDays = markedDays,
            selectedDayRecords = dayRecords.map { food ->
                CalendarRecord(
                    food = food,
                    images = emptyList(),
                    timeLabel = formatTime(food.timestamp)
                )
            },
            monthRecords = records.size
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CalendarUiState())

    fun previousMonth() {
        val cal = Calendar.getInstance().apply { set(_year.value, _month.value, 1) }
        cal.add(Calendar.MONTH, -1)
        _year.value = cal.get(Calendar.YEAR)
        _month.value = cal.get(Calendar.MONTH)
        _selectedDay.value = null
    }

    fun nextMonth() {
        val cal = Calendar.getInstance().apply { set(_year.value, _month.value, 1) }
        cal.add(Calendar.MONTH, 1)
        _year.value = cal.get(Calendar.YEAR)
        _month.value = cal.get(Calendar.MONTH)
        _selectedDay.value = null
    }

    fun selectDay(day: Int) {
        _selectedDay.update { if (it == day) null else day }
    }

    companion object {
        fun provideFactory(repository: FoodRepository): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    if (modelClass.isAssignableFrom(CalendarViewModel::class.java)) {
                        return CalendarViewModel(repository) as T
                    }
                    throw IllegalArgumentException("Unknown ViewModel class")
                }
            }
        }
    }
}

private fun monthRange(year: Int, month: Int): Pair<Long, Long> {
    val start = Calendar.getInstance().apply {
        set(year, month, 1, 0, 0, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis
    val end = Calendar.getInstance().apply {
        set(year, month, 1, 0, 0, 0)
        set(Calendar.MILLISECOND, 0)
        add(Calendar.MONTH, 1)
    }.timeInMillis
    return start to end
}

private fun Long.toDayOfMonth(): Int {
    val cal = Calendar.getInstance().apply { timeInMillis = this@toDayOfMonth }
    return cal.get(Calendar.DAY_OF_MONTH)
}

private fun formatTime(timestamp: Long): String {
    val sdf = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault())
    return sdf.format(java.util.Date(timestamp))
}
