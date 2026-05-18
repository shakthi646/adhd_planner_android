package com.ksp.adhdplanner.data.local

import androidx.room.TypeConverter
import com.ksp.adhdplanner.domain.model.Priority
import com.ksp.adhdplanner.domain.model.RepeatType
import com.ksp.adhdplanner.domain.model.RoutineType
import com.ksp.adhdplanner.domain.model.TaskCategory

class Converters {
    @TypeConverter fun priorityToString(p: Priority): String = p.name
    @TypeConverter fun stringToPriority(s: String): Priority = Priority.valueOf(s)

    @TypeConverter fun categoryToString(c: TaskCategory): String = c.name
    @TypeConverter fun stringToCategory(s: String): TaskCategory = TaskCategory.valueOf(s)

    @TypeConverter fun repeatToString(r: RepeatType): String = r.name
    @TypeConverter fun stringToRepeat(s: String): RepeatType = RepeatType.valueOf(s)

    @TypeConverter fun routineTypeToString(r: RoutineType): String = r.name
    @TypeConverter fun stringToRoutineType(s: String): RoutineType = RoutineType.valueOf(s)
}
