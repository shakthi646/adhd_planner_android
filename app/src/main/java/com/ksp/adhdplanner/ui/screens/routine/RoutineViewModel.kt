package com.ksp.adhdplanner.ui.screens.routine

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ksp.adhdplanner.data.local.dao.RoutineWithSteps
import com.ksp.adhdplanner.data.local.entity.RoutineEntity
import com.ksp.adhdplanner.data.local.entity.RoutineStepEntity
import com.ksp.adhdplanner.data.repository.RoutineRepository
import com.ksp.adhdplanner.domain.model.RoutineType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RoutineViewModel @Inject constructor(
    private val routineRepo: RoutineRepository
) : ViewModel() {

    val routines: StateFlow<List<RoutineWithSteps>> =
        routineRepo.observeAllWithSteps().stateIn(
            viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList()
        )

    fun toggleStep(step: RoutineStepEntity, routine: RoutineEntity, allSteps: List<RoutineStepEntity>) {
        viewModelScope.launch {
            routineRepo.toggleStep(step)
            val toggledTo = !step.completedToday
            val allDone = allSteps.all {
                if (it.id == step.id) toggledTo else it.completedToday
            } && allSteps.isNotEmpty()
            if (allDone) routineRepo.onRoutineCompleted(routine)
        }
    }

    fun addRoutine(name: String, type: RoutineType) = viewModelScope.launch {
        routineRepo.saveRoutine(RoutineEntity(name = name, type = type))
    }

    fun addStep(routineId: Long, title: String, order: Int) = viewModelScope.launch {
        routineRepo.saveStep(RoutineStepEntity(routineId = routineId, title = title, orderIndex = order))
    }

    fun deleteStep(stepId: Long) = viewModelScope.launch { routineRepo.deleteStepById(stepId) }

    fun deleteRoutine(routine: RoutineEntity) = viewModelScope.launch { routineRepo.deleteRoutine(routine) }

    fun saveRoutineWithSteps(
        existing: RoutineEntity?,
        name: String,
        type: RoutineType,
        stepTitles: List<String>
    ) = viewModelScope.launch {
        val routine = existing?.copy(name = name.trim(), type = type)
            ?: RoutineEntity(name = name.trim(), type = type)
        routineRepo.saveRoutineWithSteps(routine, stepTitles)
    }
}
