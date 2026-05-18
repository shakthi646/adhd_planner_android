package com.ksp.adhdplanner.data

import com.ksp.adhdplanner.data.local.entity.RoutineEntity
import com.ksp.adhdplanner.data.local.entity.RoutineStepEntity
import com.ksp.adhdplanner.data.local.entity.TaskEntity
import com.ksp.adhdplanner.data.preferences.PreferencesManager
import com.ksp.adhdplanner.data.repository.RoutineRepository
import com.ksp.adhdplanner.data.repository.TaskRepository
import com.ksp.adhdplanner.domain.model.Priority
import com.ksp.adhdplanner.domain.model.RepeatType
import com.ksp.adhdplanner.domain.model.RoutineType
import com.ksp.adhdplanner.domain.model.TaskCategory
import kotlinx.coroutines.flow.first
import java.util.Calendar
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SampleDataSeeder @Inject constructor(
    private val taskRepository: TaskRepository,
    private val routineRepository: RoutineRepository,
    private val prefs: PreferencesManager
) {
    suspend fun seedIfNeeded() {
        if (prefs.seeded.first()) return

        val now = System.currentTimeMillis()
        val cal = Calendar.getInstance().apply { timeInMillis = now }

        val today9 = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 9); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0)
        }.timeInMillis
        val today14 = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 14); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0)
        }.timeInMillis
        val tomorrow = Calendar.getInstance().apply {
            timeInMillis = now; add(Calendar.DAY_OF_YEAR, 1)
            set(Calendar.HOUR_OF_DAY, 10); set(Calendar.MINUTE, 0)
        }.timeInMillis

        val tasks = listOf(
            TaskEntity(
                title = "Reply to morning emails", notes = "Inbox zero before noon",
                priority = Priority.HIGH, category = TaskCategory.WORK,
                dueAt = today9, reminderAt = today9, repeat = RepeatType.DAILY, orderIndex = 1
            ),
            TaskEntity(
                title = "30 min walk", notes = "Vitamin D + dopamine",
                priority = Priority.MEDIUM, category = TaskCategory.HEALTH,
                dueAt = today14, repeat = RepeatType.DAILY, orderIndex = 2
            ),
            TaskEntity(
                title = "Read 10 pages", priority = Priority.LOW,
                category = TaskCategory.LEARNING, orderIndex = 3
            ),
            TaskEntity(
                title = "Call mum", priority = Priority.MEDIUM,
                category = TaskCategory.PERSONAL, dueAt = tomorrow,
                reminderAt = tomorrow, orderIndex = 4
            ),
            TaskEntity(
                title = "Tidy desk", priority = Priority.LOW,
                category = TaskCategory.HOME, orderIndex = 5
            ),
            TaskEntity(
                title = "Plan tomorrow", priority = Priority.MEDIUM,
                category = TaskCategory.PERSONAL, repeat = RepeatType.DAILY, orderIndex = 6,
                completed = true, completedAt = now - 3_600_000L
            )
        )
        tasks.forEach { taskRepository.save(it) }

        val morningId = routineRepository.saveRoutine(
            RoutineEntity(name = "Morning Reset", type = RoutineType.MORNING, streak = 3, lastCompletedDate = now - 86_400_000L)
        )
        routineRepository.saveSteps(
            listOf(
                RoutineStepEntity(routineId = morningId, title = "Hydrate (big glass of water)", orderIndex = 0),
                RoutineStepEntity(routineId = morningId, title = "5 min stretch", orderIndex = 1),
                RoutineStepEntity(routineId = morningId, title = "Quick brain-dump", orderIndex = 2),
                RoutineStepEntity(routineId = morningId, title = "Pick top 3 tasks", orderIndex = 3)
            )
        )

        val nightId = routineRepository.saveRoutine(
            RoutineEntity(name = "Night Wind-down", type = RoutineType.EVENING, streak = 1, lastCompletedDate = now - 86_400_000L)
        )
        routineRepository.saveSteps(
            listOf(
                RoutineStepEntity(routineId = nightId, title = "Phone away", orderIndex = 0),
                RoutineStepEntity(routineId = nightId, title = "Quick tidy", orderIndex = 1),
                RoutineStepEntity(routineId = nightId, title = "Tomorrow's outfit", orderIndex = 2),
                RoutineStepEntity(routineId = nightId, title = "Read 5 minutes", orderIndex = 3)
            )
        )

        prefs.setSeeded(true)
    }
}
