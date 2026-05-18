package com.ksp.adhdplanner.data.repository

import com.ksp.adhdplanner.data.local.dao.TaskDao
import com.ksp.adhdplanner.data.local.entity.TaskEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TaskRepository @Inject constructor(
    private val dao: TaskDao
) {
    fun observeAll(): Flow<List<TaskEntity>> = dao.observeAll()
    fun observePending(): Flow<List<TaskEntity>> = dao.observePending()
    fun observeById(id: Long): Flow<TaskEntity?> = dao.observeById(id)
    fun observeCompletedBetween(start: Long, end: Long): Flow<List<TaskEntity>> =
        dao.observeCompletedBetween(start, end)
    fun observePendingCount(): Flow<Int> = dao.observePendingCount()
    fun observeCompletedCount(): Flow<Int> = dao.observeCompletedCount()

    suspend fun getById(id: Long): TaskEntity? = dao.getById(id)

    suspend fun save(task: TaskEntity): Long {
        val toSave = if (task.id == 0L && task.orderIndex == 0) {
            task.copy(orderIndex = (dao.maxOrder() ?: 0) + 1)
        } else task
        return dao.upsert(toSave)
    }

    suspend fun delete(task: TaskEntity) = dao.delete(task)
    suspend fun deleteById(id: Long) = dao.deleteById(id)

    suspend fun setCompleted(id: Long, done: Boolean) {
        dao.setCompleted(id, done, if (done) System.currentTimeMillis() else null)
    }

    suspend fun snooze(id: Long, untilMillis: Long) = dao.snooze(id, untilMillis)

    suspend fun reorder(orderedIds: List<Long>) {
        orderedIds.forEachIndexed { index, id -> dao.updateOrder(id, index) }
    }

    suspend fun countCompletedBetween(start: Long, end: Long): Int =
        dao.countCompletedBetween(start, end)
}
