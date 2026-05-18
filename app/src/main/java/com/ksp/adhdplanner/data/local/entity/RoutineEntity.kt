package com.ksp.adhdplanner.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.ksp.adhdplanner.domain.model.RoutineType

@Entity(tableName = "routines")
data class RoutineEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val type: RoutineType,
    val streak: Int = 0,
    val lastCompletedDate: Long? = null,
    val createdAt: Long = System.currentTimeMillis()
)
