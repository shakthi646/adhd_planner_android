package com.ksp.adhdplanner.ui.screens.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ksp.adhdplanner.data.repository.FocusRepository
import com.ksp.adhdplanner.data.repository.RoutineRepository
import com.ksp.adhdplanner.data.repository.TaskRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.util.Calendar
import javax.inject.Inject

data class DayBar(val label: String, val count: Int)

data class StatsState(
    val weekBars: List<DayBar> = emptyList(),
    val totalCompleted: Int = 0,
    val pendingCount: Int = 0,
    val focusMinutesThisWeek: Int = 0,
    val totalFocusSessions: Int = 0,
    val maxStreak: Int = 0
)

@HiltViewModel
class StatsViewModel @Inject constructor(
    taskRepo: TaskRepository,
    focusRepo: FocusRepository,
    routineRepo: RoutineRepository
) : ViewModel() {

    private val weekStartEnd = weekBoundsMillis()

    val state: StateFlow<StatsState> = combine(
        taskRepo.observeAll(),
        taskRepo.observeCompletedCount(),
        taskRepo.observePendingCount(),
        focusRepo.observeTotalMinutesBetween(weekStartEnd.first, weekStartEnd.second),
        focusRepo.observeTotalCompleted()
    ) { tasks, completedCount, pendingCount, focusMins, focusSessions ->
        StatsState(
            weekBars = buildWeekBars(tasks.map { it.completedAt }),
            totalCompleted = completedCount,
            pendingCount = pendingCount,
            focusMinutesThisWeek = focusMins,
            totalFocusSessions = focusSessions,
            maxStreak = 0
        )
    }.combine(routineRepo.observeAllWithSteps()) { stats, routines ->
        stats.copy(maxStreak = routines.maxOfOrNull { it.routine.streak } ?: 0)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), StatsState())

    private fun buildWeekBars(completedTimestamps: List<Long?>): List<DayBar> {
        val cal = Calendar.getInstance()
        val labels = arrayOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
        val today = Calendar.getInstance()
        val bars = MutableList(7) { i ->
            val day = (today.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -(6 - i)) }
            val label = labels[((day.get(Calendar.DAY_OF_WEEK) + 5) % 7)]
            val (start, end) = dayBounds(day.timeInMillis)
            val count = completedTimestamps.count { t -> t != null && t in start..end }
            DayBar(label, count)
        }
        return bars
    }

    private fun dayBounds(millis: Long): Pair<Long, Long> {
        val c = Calendar.getInstance().apply { timeInMillis = millis }
        c.set(Calendar.HOUR_OF_DAY, 0); c.set(Calendar.MINUTE, 0)
        c.set(Calendar.SECOND, 0); c.set(Calendar.MILLISECOND, 0)
        val start = c.timeInMillis
        c.add(Calendar.DAY_OF_YEAR, 1)
        return start to (c.timeInMillis - 1)
    }

    private fun weekBoundsMillis(): Pair<Long, Long> {
        val end = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 23); set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59); set(Calendar.MILLISECOND, 999)
        }
        val start = (end.clone() as Calendar).apply {
            add(Calendar.DAY_OF_YEAR, -6)
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }
        return start.timeInMillis to end.timeInMillis
    }
}
