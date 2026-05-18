package com.ksp.adhdplanner.ui.screens.braindump

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ksp.adhdplanner.data.local.entity.TaskEntity
import com.ksp.adhdplanner.data.repository.TaskRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class BrainDumpState(
    val input: String = "",
    val dumped: List<String> = emptyList()
)

@HiltViewModel
class BrainDumpViewModel @Inject constructor(
    private val taskRepo: TaskRepository
) : ViewModel() {

    private val _state = MutableStateFlow(BrainDumpState())
    val state: StateFlow<BrainDumpState> = _state.asStateFlow()

    fun onInputChange(v: String) = _state.update { it.copy(input = v) }

    /**
     * Brain dump entries land directly in Today's focus — fast capture,
     * fast triage from the dashboard (swipe to snooze, long-press to edit).
     */
    fun saveCurrent() {
        val raw = _state.value.input.trim()
        if (raw.isBlank()) return
        viewModelScope.launch {
            taskRepo.save(TaskEntity(title = raw))
            _state.update { it.copy(input = "", dumped = listOf(raw) + it.dumped) }
        }
    }
}
