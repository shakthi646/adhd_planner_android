package com.ksp.adhdplanner.ui.screens.addtask

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ksp.adhdplanner.data.local.entity.TaskEntity
import com.ksp.adhdplanner.data.repository.TaskRepository
import com.ksp.adhdplanner.domain.model.Priority
import com.ksp.adhdplanner.domain.model.RepeatType
import com.ksp.adhdplanner.domain.model.TaskCategory
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AddTaskUiState(
    val id: Long = 0L,
    val title: String = "",
    val notes: String = "",
    val priority: Priority = Priority.MEDIUM,
    val category: TaskCategory = TaskCategory.PERSONAL,
    val dueAt: Long? = null,
    val reminderAt: Long? = null,
    val repeat: RepeatType = RepeatType.NONE,
    val saving: Boolean = false,
    val saved: Boolean = false,
    val isEdit: Boolean = false
)

@HiltViewModel
class AddTaskViewModel @Inject constructor(
    private val taskRepo: TaskRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val taskId: Long = savedStateHandle.get<String>("id")?.toLongOrNull() ?: -1L

    private val _state = MutableStateFlow(AddTaskUiState())
    val state: StateFlow<AddTaskUiState> = _state.asStateFlow()

    init {
        if (taskId > 0) {
            viewModelScope.launch {
                taskRepo.getById(taskId)?.let { task ->
                    _state.value = AddTaskUiState(
                        id = task.id, title = task.title, notes = task.notes.orEmpty(),
                        priority = task.priority, category = task.category, dueAt = task.dueAt,
                        reminderAt = task.reminderAt, repeat = task.repeat, isEdit = true
                    )
                }
            }
        }
    }

    fun onTitleChange(v: String) = _state.update { it.copy(title = v) }
    fun onNotesChange(v: String) = _state.update { it.copy(notes = v) }
    fun onPriorityChange(p: Priority) = _state.update { it.copy(priority = p) }
    fun onCategoryChange(c: TaskCategory) = _state.update { it.copy(category = c) }
    fun onDueChange(t: Long?) = _state.update { it.copy(dueAt = t) }
    fun onReminderChange(t: Long?) = _state.update { it.copy(reminderAt = t) }
    fun onRepeatChange(r: RepeatType) = _state.update { it.copy(repeat = r) }

    fun save() {
        val s = _state.value
        if (s.title.isBlank()) return
        viewModelScope.launch {
            _state.update { it.copy(saving = true) }
            taskRepo.save(
                TaskEntity(
                    id = s.id,
                    title = s.title.trim(),
                    notes = s.notes.trim().takeIf { it.isNotBlank() },
                    priority = s.priority,
                    category = s.category,
                    dueAt = s.dueAt,
                    reminderAt = s.reminderAt,
                    repeat = s.repeat
                )
            )
            _state.update { it.copy(saving = false, saved = true) }
        }
    }

    fun delete() {
        val s = _state.value
        if (s.id <= 0) return
        viewModelScope.launch {
            taskRepo.deleteById(s.id)
            _state.update { it.copy(saved = true) }
        }
    }
}
