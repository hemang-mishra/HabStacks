package com.habstacks.ui.viewmodels

import androidx.lifecycle.ViewModel
import com.habstacks.data.HabitStack
import com.habstacks.data.HabitStackRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import java.util.Calendar
import java.util.Date

data class ScheduledStack(
    val habitStack: HabitStack
)

class ScheduleViewModel(
    private val repository: HabitStackRepository
) : ViewModel() {

    private val _selectedDate = MutableStateFlow(Calendar.getInstance().time)
    val selectedDate: StateFlow<Date> = _selectedDate.asStateFlow()

    val scheduledStacks: Flow<List<ScheduledStack>> = combine(
        repository.getAllHabitStacks(),
        _selectedDate
    ) { stacks, date ->
        filterScheduledStacksForDate(stacks, date)
    }

    private fun filterScheduledStacksForDate(stacks: List<HabitStack>, date: Date): List<ScheduledStack> {
        val calendar = Calendar.getInstance()
        calendar.time = date
        val dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK) // 1 (Sunday) to 7 (Saturday)

        // Get day of month to calculate repeating intervals
        val dayOfYear = calendar.get(Calendar.DAY_OF_YEAR)

        return stacks.filter { stack ->
            val scheduling = stack.scheduling ?: return@filter false
            if (!scheduling.isEnabled) return@filter false

            // Check if this stack should be scheduled on the selected date
            if (scheduling.repeatIntervalDays > 0) {
                // For daily or interval-based repetition
                val startDayOfYear = Calendar.getInstance().apply {
                    timeInMillis = stack.createdAt
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }.get(Calendar.DAY_OF_YEAR)

                // Check if today is a multiple of the repeat interval from the start date
                val daysDiff = if (dayOfYear >= startDayOfYear) {
                    dayOfYear - startDayOfYear
                } else {
                    // Handle year boundary
                    dayOfYear + (365 - startDayOfYear)
                }

                daysDiff % scheduling.repeatIntervalDays == 0
            } else if (scheduling.selectedDays.isNotEmpty()) {
                // For specific days of week
                // Convert from Java Calendar (1=Sunday) to ISO (1=Monday)
                val isoDayOfWeek = if (dayOfWeek == Calendar.SUNDAY) 7 else dayOfWeek - 1
                scheduling.selectedDays.contains(isoDayOfWeek)
            } else {
                false
            }
        }.map { ScheduledStack(it) }
        .sortedBy { it.habitStack.scheduling?.timeHour }
    }

    fun selectDate(date: Date) {
        _selectedDate.value = date
    }
}
