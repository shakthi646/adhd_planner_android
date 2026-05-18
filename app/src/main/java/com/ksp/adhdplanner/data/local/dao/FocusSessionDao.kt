package com.ksp.adhdplanner.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.ksp.adhdplanner.data.local.entity.FocusSessionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FocusSessionDao {

    @Upsert
    suspend fun upsert(session: FocusSessionEntity): Long

    @Query("SELECT * FROM focus_sessions ORDER BY startedAt DESC LIMIT 30")
    fun observeRecent(): Flow<List<FocusSessionEntity>>

    @Query("SELECT * FROM focus_sessions ORDER BY startedAt ASC")
    suspend fun getAll(): List<FocusSessionEntity>

    @Upsert
    suspend fun upsertAll(sessions: List<FocusSessionEntity>)

    @Query("DELETE FROM focus_sessions")
    suspend fun deleteAll()

    @Query("SELECT * FROM focus_sessions WHERE startedAt BETWEEN :start AND :end ORDER BY startedAt DESC")
    fun observeBetween(start: Long, end: Long): Flow<List<FocusSessionEntity>>

    @Query("SELECT COALESCE(SUM(durationMinutes), 0) FROM focus_sessions WHERE completed = 1 AND startedAt BETWEEN :start AND :end")
    fun observeTotalMinutesBetween(start: Long, end: Long): Flow<Int>

    @Query("SELECT COUNT(*) FROM focus_sessions WHERE completed = 1")
    fun observeTotalCompleted(): Flow<Int>
}
