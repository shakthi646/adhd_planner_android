package com.ksp.adhdplanner.ui.screens.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ksp.adhdplanner.data.local.entity.TaskEntity
import com.ksp.adhdplanner.data.preferences.PreferencesManager
import com.ksp.adhdplanner.data.repository.RoutineRepository
import com.ksp.adhdplanner.data.repository.TaskRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

data class DashboardState(
    val userName: String = "Friend",
    val tasks: List<TaskEntity> = emptyList(),
    val todayCompleted: Int = 0,
    val todayTotal: Int = 0,
    val streak: Int = 0
) {
    val todayProgress: Float
        get() = if (todayTotal == 0) 0f else (todayCompleted.toFloat() / todayTotal.toFloat()).coerceIn(0f, 1f)
}

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val taskRepo: TaskRepository,
    routineRepo: RoutineRepository,
    prefs: PreferencesManager
) : ViewModel() {

    val state: StateFlow<DashboardState> = combine(
        taskRepo.observeAll(),
        routineRepo.observeAllWithSteps(),
        prefs.userName
    ) { tasks, routines, name ->
        val (start, end) = todayBounds()
        val now = System.currentTimeMillis()
        // Union, not sum: open-now ∪ completed-today. Same task is never counted twice.
        val openNow = tasks.count {
            !it.completed && (it.snoozedUntil == null || it.snoozedUntil <= now)
        }
        val completedToday = tasks.count {
            it.completed && (it.completedAt ?: 0L) in start..end
        }
        val total = (openNow + completedToday).coerceAtLeast(1)
        val maxStreak = routines.maxOfOrNull { it.routine.streak } ?: 0
        DashboardState(
            userName = name,
            tasks = tasks,
            todayCompleted = completedToday,
            todayTotal = total,
            streak = maxStreak
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), DashboardState())

    fun toggleComplete(task: TaskEntity) = viewModelScope.launch {
        taskRepo.setCompleted(task.id, !task.completed)
    }

    fun snooze(task: TaskEntity, hours: Int = 1) = viewModelScope.launch {
        taskRepo.snooze(task.id, System.currentTimeMillis() + hours * 3_600_000L)
    }

    fun snoozeUntilTomorrow(task: TaskEntity) = viewModelScope.launch {
        val cal = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, 1)
            set(Calendar.HOUR_OF_DAY, 9)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        taskRepo.snooze(task.id, cal.timeInMillis)
    }

    fun wake(task: TaskEntity) = viewModelScope.launch {
        taskRepo.snooze(task.id, 0L)
    }

    fun delete(task: TaskEntity) = viewModelScope.launch {
        taskRepo.delete(task)
    }

    fun reorder(orderedIds: List<Long>) = viewModelScope.launch {
        taskRepo.reorder(orderedIds)
    }

    private fun todayBounds(): Pair<Long, Long> {
        val c = Calendar.getInstance()
        c.set(Calendar.HOUR_OF_DAY, 0); c.set(Calendar.MINUTE, 0)
        c.set(Calendar.SECOND, 0); c.set(Calendar.MILLISECOND, 0)
        val start = c.timeInMillis
        c.add(Calendar.DAY_OF_YEAR, 1)
        val end = c.timeInMillis - 1
        return start to end
    }
}
