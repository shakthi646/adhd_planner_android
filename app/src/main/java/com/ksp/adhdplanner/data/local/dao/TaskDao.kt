package com.ksp.adhdplanner.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Query
import androidx.room.Upsert
import com.ksp.adhdplanner.data.local.entity.TaskEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {

    @Query("SELECT * FROM tasks ORDER BY orderIndex ASC, createdAt DESC")
    fun observeAll(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE completed = 0 ORDER BY orderIndex ASC, createdAt DESC")
    fun observePending(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): TaskEntity?

    @Query("SELECT * FROM tasks WHERE id = :id LIMIT 1")
    fun observeById(id: Long): Flow<TaskEntity?>

    @Query("""
        SELECT * FROM tasks
        WHERE completed = 1
          AND completedAt BETWEEN :start AND :end
    """)
    fun observeCompletedBetween(start: Long, end: Long): Flow<List<TaskEntity>>

    @Query("SELECT COUNT(*) FROM tasks WHERE completed = 1 AND completedAt BETWEEN :start AND :end")
    suspend fun countCompletedBetween(start: Long, end: Long): Int

    @Query("SELECT COUNT(*) FROM tasks WHERE completed = 0")
    fun observePendingCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM tasks WHERE completed = 1")
    fun observeCompletedCount(): Flow<Int>

    @Upsert
    suspend fun upsert(task: TaskEntity): Long

    @Upsert
    suspend fun upsertAll(tasks: List<TaskEntity>)

    @Delete
    suspend fun delete(task: TaskEntity)

    @Query("DELETE FROM tasks WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("UPDATE tasks SET completed = :done, completedAt = :completedAt WHERE id = :id")
    suspend fun setCompleted(id: Long, done: Boolean, completedAt: Long?)

    @Query("UPDATE tasks SET snoozedUntil = :until WHERE id = :id")
    suspend fun snooze(id: Long, until: Long)

    @Query("UPDATE tasks SET orderIndex = :index WHERE id = :id")
    suspend fun updateOrder(id: Long, index: Int)

    @Query("SELECT MAX(orderIndex) FROM tasks")
    suspend fun maxOrder(): Int?

    @Query("SELECT * FROM tasks ORDER BY orderIndex ASC, createdAt DESC")
    suspend fun getAll(): List<TaskEntity>

    @Query("DELETE FROM tasks")
    suspend fun deleteAll()
}
