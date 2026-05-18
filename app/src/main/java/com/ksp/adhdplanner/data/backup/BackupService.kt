package com.ksp.adhdplanner.data.backup

import android.content.Context
import android.net.Uri
import com.ksp.adhdplanner.data.local.dao.FocusSessionDao
import com.ksp.adhdplanner.data.local.dao.RoutineDao
import com.ksp.adhdplanner.data.local.dao.TaskDao
import com.ksp.adhdplanner.data.local.entity.FocusSessionEntity
import com.ksp.adhdplanner.data.local.entity.RoutineEntity
import com.ksp.adhdplanner.data.local.entity.RoutineStepEntity
import com.ksp.adhdplanner.data.local.entity.TaskEntity
import com.ksp.adhdplanner.domain.model.Priority
import com.ksp.adhdplanner.domain.model.RepeatType
import com.ksp.adhdplanner.domain.model.RoutineType
import com.ksp.adhdplanner.domain.model.TaskCategory
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BackupService @Inject constructor(
    @ApplicationContext private val context: Context,
    private val taskDao: TaskDao,
    private val routineDao: RoutineDao,
    private val focusDao: FocusSessionDao
) {

    suspend fun export(uri: Uri): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val tasks = taskDao.getAll()
            val routines = routineDao.getAllRoutines()
            val steps = routineDao.getAllSteps()
            val sessions = focusDao.getAll()

            val payload = JSONObject().apply {
                put("version", BACKUP_VERSION)
                put("exportedAt", System.currentTimeMillis())
                put("tasks", JSONArray().also { arr -> tasks.forEach { arr.put(it.toJson()) } })
                put("routines", JSONArray().also { arr -> routines.forEach { arr.put(it.toJson()) } })
                put("steps", JSONArray().also { arr -> steps.forEach { arr.put(it.toJson()) } })
                put("focusSessions", JSONArray().also { arr -> sessions.forEach { arr.put(it.toJson()) } })
            }

            val bytes = payload.toString(2).toByteArray(Charsets.UTF_8)
            val resolver = context.contentResolver
            resolver.openOutputStream(uri, "w")?.use { it.write(bytes) }
                ?: error("Unable to open output stream")
            tasks.size + routines.size + sessions.size
        }
    }

    suspend fun import(uri: Uri): Result<ImportSummary> = withContext(Dispatchers.IO) {
        runCatching {
            val text = context.contentResolver.openInputStream(uri)?.use { input ->
                input.bufferedReader(Charsets.UTF_8).readText()
            } ?: error("Unable to open input stream")

            val root = JSONObject(text)
            val tasks = root.optJSONArray("tasks").toTaskList()
            val routines = root.optJSONArray("routines").toRoutineList()
            val steps = root.optJSONArray("steps").toStepList()
            val sessions = root.optJSONArray("focusSessions").toSessionList()

            routineDao.deleteAllSteps()
            routineDao.deleteAllRoutines()
            taskDao.deleteAll()
            focusDao.deleteAll()

            if (tasks.isNotEmpty()) taskDao.upsertAll(tasks)
            if (routines.isNotEmpty()) routineDao.upsertRoutines(routines)
            if (steps.isNotEmpty()) routineDao.upsertSteps(steps)
            if (sessions.isNotEmpty()) focusDao.upsertAll(sessions)

            ImportSummary(tasks.size, routines.size, steps.size, sessions.size)
        }
    }

    companion object {
        const val BACKUP_VERSION = 1
    }
}

data class ImportSummary(
    val tasks: Int,
    val routines: Int,
    val steps: Int,
    val focusSessions: Int
)

private fun TaskEntity.toJson() = JSONObject().apply {
    put("id", id)
    put("title", title)
    put("notes", notes ?: JSONObject.NULL)
    put("priority", priority.name)
    put("category", category.name)
    put("dueAt", dueAt ?: JSONObject.NULL)
    put("reminderAt", reminderAt ?: JSONObject.NULL)
    put("repeat", repeat.name)
    put("completed", completed)
    put("completedAt", completedAt ?: JSONObject.NULL)
    put("snoozedUntil", snoozedUntil ?: JSONObject.NULL)
    put("orderIndex", orderIndex)
    put("createdAt", createdAt)
}

private fun RoutineEntity.toJson() = JSONObject().apply {
    put("id", id)
    put("name", name)
    put("type", type.name)
    put("streak", streak)
    put("lastCompletedDate", lastCompletedDate ?: JSONObject.NULL)
    put("createdAt", createdAt)
}

private fun RoutineStepEntity.toJson() = JSONObject().apply {
    put("id", id)
    put("routineId", routineId)
    put("title", title)
    put("orderIndex", orderIndex)
    put("completedToday", completedToday)
    put("lastCompletedDate", lastCompletedDate ?: JSONObject.NULL)
}

private fun FocusSessionEntity.toJson() = JSONObject().apply {
    put("id", id)
    put("durationMinutes", durationMinutes)
    put("startedAt", startedAt)
    put("endedAt", endedAt)
    put("completed", completed)
    put("label", label ?: JSONObject.NULL)
}

private fun JSONObject.optLongOrNull(key: String): Long? =
    if (isNull(key)) null else optLong(key)

private fun JSONObject.optStringOrNull(key: String): String? {
    if (isNull(key) || !has(key)) return null
    val s = optString(key, "")
    return s.ifEmpty { null }
}

private fun JSONArray?.toTaskList(): List<TaskEntity> {
    if (this == null) return emptyList()
    return List(length()) { i ->
        val o = getJSONObject(i)
        TaskEntity(
            id = o.optLong("id"),
            title = o.optString("title"),
            notes = o.optStringOrNull("notes"),
            priority = runCatching { Priority.valueOf(o.optString("priority")) }.getOrDefault(Priority.MEDIUM),
            category = runCatching { TaskCategory.valueOf(o.optString("category")) }.getOrDefault(TaskCategory.PERSONAL),
            dueAt = o.optLongOrNull("dueAt"),
            reminderAt = o.optLongOrNull("reminderAt"),
            repeat = runCatching { RepeatType.valueOf(o.optString("repeat")) }.getOrDefault(RepeatType.NONE),
            completed = o.optBoolean("completed"),
            completedAt = o.optLongOrNull("completedAt"),
            snoozedUntil = o.optLongOrNull("snoozedUntil"),
            orderIndex = o.optInt("orderIndex"),
            createdAt = o.optLong("createdAt", System.currentTimeMillis())
        )
    }
}

private fun JSONArray?.toRoutineList(): List<RoutineEntity> {
    if (this == null) return emptyList()
    return List(length()) { i ->
        val o = getJSONObject(i)
        RoutineEntity(
            id = o.optLong("id"),
            name = o.optString("name"),
            type = runCatching { RoutineType.valueOf(o.optString("type")) }.getOrDefault(RoutineType.CUSTOM),
            streak = o.optInt("streak"),
            lastCompletedDate = o.optLongOrNull("lastCompletedDate"),
            createdAt = o.optLong("createdAt", System.currentTimeMillis())
        )
    }
}

private fun JSONArray?.toStepList(): List<RoutineStepEntity> {
    if (this == null) return emptyList()
    return List(length()) { i ->
        val o = getJSONObject(i)
        RoutineStepEntity(
            id = o.optLong("id"),
            routineId = o.optLong("routineId"),
            title = o.optString("title"),
            orderIndex = o.optInt("orderIndex"),
            completedToday = o.optBoolean("completedToday"),
            lastCompletedDate = o.optLongOrNull("lastCompletedDate")
        )
    }
}

private fun JSONArray?.toSessionList(): List<FocusSessionEntity> {
    if (this == null) return emptyList()
    return List(length()) { i ->
        val o = getJSONObject(i)
        FocusSessionEntity(
            id = o.optLong("id"),
            durationMinutes = o.optInt("durationMinutes"),
            startedAt = o.optLong("startedAt"),
            endedAt = o.optLong("endedAt"),
            completed = o.optBoolean("completed"),
            label = o.optStringOrNull("label")
        )
    }
}
