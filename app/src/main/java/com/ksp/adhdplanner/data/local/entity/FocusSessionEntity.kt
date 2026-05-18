package com.ksp.adhdplanner.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "focus_sessions")
data class FocusSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val durationMinutes: Int,
    val startedAt: Long,
    val endedAt: Long,
    val completed: Boolean,
    val label: String? = null
)
