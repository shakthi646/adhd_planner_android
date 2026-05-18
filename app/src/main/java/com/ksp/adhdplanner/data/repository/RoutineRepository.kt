package com.ksp.adhdplanner.data.repository

import com.ksp.adhdplanner.data.local.dao.RoutineDao
import com.ksp.adhdplanner.data.local.dao.RoutineWithSteps
import com.ksp.adhdplanner.data.local.entity.RoutineEntity
import com.ksp.adhdplanner.data.local.entity.RoutineStepEntity
import kotlinx.coroutines.flow.Flow
import java.util.Calendar
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RoutineRepository @Inject constructor(
    private val dao: RoutineDao
) {
    fun observeAllWithSteps(): Flow<List<RoutineWithSteps>> = dao.observeAllWithSteps()
    fun observeWithStepsById(id: Long): Flow<RoutineWithSteps?> = dao.observeWithStepsById(id)

    suspend fun saveRoutine(routine: RoutineEntity): Long = dao.upsertRoutine(routine)
    suspend fun saveStep(step: RoutineStepEntity) = dao.upsertStep(step)
    suspend fun saveSteps(steps: List<RoutineStepEntity>) = dao.upsertSteps(steps)

    suspend fun deleteRoutine(routine: RoutineEntity) = dao.deleteRoutine(routine)
    suspend fun deleteStepById(id: Long) = dao.deleteStepById(id)

    suspend fun saveRoutineWithSteps(routine: RoutineEntity, stepTitles: List<String>): Long {
        val id = if (routine.id == 0L) dao.upsertRoutine(routine)
        else { dao.upsertRoutine(routine); routine.id }
        dao.deleteStepsForRoutine(id)
        val cleaned = stepTitles.map { it.trim() }.filter { it.isNotEmpty() }
        if (cleaned.isNotEmpty()) {
            dao.upsertSteps(
                cleaned.mapIndexed { idx, title ->
                    RoutineStepEntity(routineId = id, title = title, orderIndex = idx)
                }
            )
        }
        return id
    }

    suspend fun toggleStep(step: RoutineStepEntity) {
        val now = System.currentTimeMillis()
        dao.setStepCompleted(step.id, !step.completedToday, if (!step.completedToday) now else null)
    }

    /** Call when a routine's steps are all completed today. Increments streak if last completion was yesterday or today. */
    suspend fun onRoutineCompleted(routine: RoutineEntity) {
        val now = System.currentTimeMillis()
        val last = routine.lastCompletedDate
        val newStreak = when {
            last == null -> 1
            isSameDay(last, now) -> routine.streak.coerceAtLeast(1)
            isYesterday(last, now) -> routine.streak + 1
            else -> 1
        }
        dao.updateStreak(routine.id, newStreak, now)
    }

    suspend fun resetStepsForRoutine(routineId: Long) = dao.resetStepsForRoutine(routineId)

    private fun isSameDay(a: Long, b: Long): Boolean {
        val ca = Calendar.getInstance().apply { timeInMillis = a }
        val cb = Calendar.getInstance().apply { timeInMillis = b }
        return ca.get(Calendar.YEAR) == cb.get(Calendar.YEAR) &&
            ca.get(Calendar.DAY_OF_YEAR) == cb.get(Calendar.DAY_OF_YEAR)
    }

    private fun isYesterday(prev: Long, now: Long): Boolean {
        val cNow = Calendar.getInstance().apply { timeInMillis = now }
        cNow.add(Calendar.DAY_OF_YEAR, -1)
        val cPrev = Calendar.getInstance().apply { timeInMillis = prev }
        return cNow.get(Calendar.YEAR) == cPrev.get(Calendar.YEAR) &&
            cNow.get(Calendar.DAY_OF_YEAR) == cPrev.get(Calendar.DAY_OF_YEAR)
    }
}
