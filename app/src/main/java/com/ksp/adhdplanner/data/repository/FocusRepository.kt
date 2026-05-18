package com.ksp.adhdplanner.data.repository

import com.ksp.adhdplanner.data.local.dao.FocusSessionDao
import com.ksp.adhdplanner.data.local.entity.FocusSessionEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FocusRepository @Inject constructor(
    private val dao: FocusSessionDao
) {
    fun observeRecent(): Flow<List<FocusSessionEntity>> = dao.observeRecent()
    fun observeBetween(start: Long, end: Long): Flow<List<FocusSessionEntity>> =
        dao.observeBetween(start, end)
    fun observeTotalMinutesBetween(start: Long, end: Long): Flow<Int> =
        dao.observeTotalMinutesBetween(start, end)
    fun observeTotalCompleted(): Flow<Int> = dao.observeTotalCompleted()

    suspend fun save(session: FocusSessionEntity): Long = dao.upsert(session)
}
