package com.ksp.adhdplanner.ui.screens.focus

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ksp.adhdplanner.data.local.entity.FocusSessionEntity
import com.ksp.adhdplanner.data.preferences.PreferencesManager
import com.ksp.adhdplanner.data.repository.FocusRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

enum class TimerStatus { IDLE, RUNNING, PAUSED, FINISHED }

data class FocusUiState(
    val totalSeconds: Int = 25 * 60,
    val remainingSeconds: Int = 25 * 60,
    val status: TimerStatus = TimerStatus.IDLE,
    val startedAt: Long? = null,
    val presetMinutes: Int = 25,
    val totalCompleted: Int = 0
) {
    val progress: Float
        get() = if (totalSeconds == 0) 0f else remainingSeconds.toFloat() / totalSeconds.toFloat()
}

@HiltViewModel
class FocusViewModel @Inject constructor(
    private val focusRepo: FocusRepository,
    private val prefs: PreferencesManager
) : ViewModel() {

    private val _state = MutableStateFlow(FocusUiState())
    val state: StateFlow<FocusUiState> = _state.asStateFlow()

    val recent = focusRepo.observeRecent().stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList()
    )

    private var tickJob: Job? = null

    init {
        viewModelScope.launch {
            prefs.pomodoroMinutes.collect { minutes ->
                if (_state.value.status == TimerStatus.IDLE) {
                    _state.update {
                        it.copy(
                            presetMinutes = minutes,
                            totalSeconds = minutes * 60,
                            remainingSeconds = minutes * 60
                        )
                    }
                }
            }
        }
        viewModelScope.launch {
            focusRepo.observeTotalCompleted().collect { count ->
                _state.update { it.copy(totalCompleted = count) }
            }
        }
    }

    fun setPreset(minutes: Int) {
        viewModelScope.launch { prefs.setPomodoroMinutes(minutes) }
        if (_state.value.status == TimerStatus.IDLE) {
            _state.update {
                it.copy(
                    presetMinutes = minutes,
                    totalSeconds = minutes * 60,
                    remainingSeconds = minutes * 60
                )
            }
        }
    }

    fun start() {
        if (_state.value.status == TimerStatus.RUNNING) return
        val startedAt = if (_state.value.status == TimerStatus.IDLE) System.currentTimeMillis()
        else _state.value.startedAt
        _state.update { it.copy(status = TimerStatus.RUNNING, startedAt = startedAt) }
        tickJob?.cancel()
        tickJob = viewModelScope.launch {
            while (_state.value.remainingSeconds > 0 && _state.value.status == TimerStatus.RUNNING) {
                delay(1000)
                _state.update {
                    if (it.status == TimerStatus.RUNNING) it.copy(remainingSeconds = (it.remainingSeconds - 1).coerceAtLeast(0))
                    else it
                }
            }
            if (_state.value.remainingSeconds == 0 && _state.value.status == TimerStatus.RUNNING) {
                finish(completed = true)
            }
        }
    }

    fun pause() {
        if (_state.value.status != TimerStatus.RUNNING) return
        tickJob?.cancel()
        _state.update { it.copy(status = TimerStatus.PAUSED) }
    }

    fun reset() {
        tickJob?.cancel()
        _state.update {
            it.copy(
                status = TimerStatus.IDLE,
                remainingSeconds = it.totalSeconds,
                startedAt = null
            )
        }
    }

    private fun finish(completed: Boolean) {
        val s = _state.value
        val startedAt = s.startedAt ?: System.currentTimeMillis()
        viewModelScope.launch {
            focusRepo.save(
                FocusSessionEntity(
                    durationMinutes = if (completed) s.totalSeconds / 60
                    else (s.totalSeconds - s.remainingSeconds) / 60,
                    startedAt = startedAt,
                    endedAt = System.currentTimeMillis(),
                    completed = completed
                )
            )
        }
        _state.update {
            it.copy(
                status = TimerStatus.FINISHED,
                remainingSeconds = if (completed) 0 else it.remainingSeconds
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        tickJob?.cancel()
    }
}

fun todayBoundsMillis(): Pair<Long, Long> {
    val c = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
    }
    val start = c.timeInMillis
    c.add(Calendar.DAY_OF_YEAR, 1)
    return start to (c.timeInMillis - 1)
}
