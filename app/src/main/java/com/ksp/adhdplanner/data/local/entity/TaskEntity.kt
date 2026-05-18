package com.ksp.adhdplanner.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.ksp.adhdplanner.domain.model.Priority
import com.ksp.adhdplanner.domain.model.RepeatType
import com.ksp.adhdplanner.domain.model.TaskCategory

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val notes: String? = null,
    val priority: Priority = Priority.MEDIUM,
    val category: TaskCategory = TaskCategory.PERSONAL,
    val dueAt: Long? = null,
    val reminderAt: Long? = null,
    val repeat: RepeatType = RepeatType.NONE,
    val completed: Boolean = false,
    val completedAt: Long? = null,
    val snoozedUntil: Long? = null,
    val orderIndex: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)
