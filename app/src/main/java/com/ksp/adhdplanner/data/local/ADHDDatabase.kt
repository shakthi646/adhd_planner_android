package com.ksp.adhdplanner.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.ksp.adhdplanner.data.local.dao.FocusSessionDao
import com.ksp.adhdplanner.data.local.dao.RoutineDao
import com.ksp.adhdplanner.data.local.dao.TaskDao
import com.ksp.adhdplanner.data.local.entity.FocusSessionEntity
import com.ksp.adhdplanner.data.local.entity.RoutineEntity
import com.ksp.adhdplanner.data.local.entity.RoutineStepEntity
import com.ksp.adhdplanner.data.local.entity.TaskEntity

@Database(
    entities = [
        TaskEntity::class,
        RoutineEntity::class,
        RoutineStepEntity::class,
        FocusSessionEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class ADHDDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
    abstract fun routineDao(): RoutineDao
    abstract fun focusSessionDao(): FocusSessionDao

    companion object {
        const val NAME = "adhd_planner.db"
    }
}
