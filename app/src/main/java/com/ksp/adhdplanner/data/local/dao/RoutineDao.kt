package com.ksp.adhdplanner.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.ksp.adhdplanner.data.local.entity.RoutineEntity
import com.ksp.adhdplanner.data.local.entity.RoutineStepEntity
import kotlinx.coroutines.flow.Flow

data class RoutineWithSteps(
    @androidx.room.Embedded val routine: RoutineEntity,
    @androidx.room.Relation(parentColumn = "id", entityColumn = "routineId")
    val steps: List<RoutineStepEntity>
)

@Dao
interface RoutineDao {

    @Transaction
    @Query("SELECT * FROM routines ORDER BY createdAt ASC")
    fun observeAllWithSteps(): Flow<List<RoutineWithSteps>>

    @Transaction
    @Query("SELECT * FROM routines WHERE id = :id LIMIT 1")
    fun observeWithStepsById(id: Long): Flow<RoutineWithSteps?>

    @Upsert
    suspend fun upsertRoutine(routine: RoutineEntity): Long

    @Upsert
    suspend fun upsertRoutines(routines: List<RoutineEntity>)

    @Upsert
    suspend fun upsertStep(step: RoutineStepEntity)

    @Upsert
    suspend fun upsertSteps(steps: List<RoutineStepEntity>)

    @Delete
    suspend fun deleteRoutine(routine: RoutineEntity)

    @Query("DELETE FROM routine_steps WHERE id = :id")
    suspend fun deleteStepById(id: Long)

    @Query("UPDATE routine_steps SET completedToday = :done, lastCompletedDate = :date WHERE id = :id")
    suspend fun setStepCompleted(id: Long, done: Boolean, date: Long?)

    @Query("UPDATE routines SET streak = :streak, lastCompletedDate = :date WHERE id = :id")
    suspend fun updateStreak(id: Long, streak: Int, date: Long)

    @Query("UPDATE routine_steps SET completedToday = 0 WHERE routineId = :routineId")
    suspend fun resetStepsForRoutine(routineId: Long)

    @Query("DELETE FROM routine_steps WHERE routineId = :routineId")
    suspend fun deleteStepsForRoutine(routineId: Long)

    @Query("SELECT * FROM routines ORDER BY createdAt ASC")
    suspend fun getAllRoutines(): List<RoutineEntity>

    @Query("SELECT * FROM routine_steps ORDER BY routineId ASC, orderIndex ASC")
    suspend fun getAllSteps(): List<RoutineStepEntity>

    @Query("DELETE FROM routines")
    suspend fun deleteAllRoutines()

    @Query("DELETE FROM routine_steps")
    suspend fun deleteAllSteps()
}
