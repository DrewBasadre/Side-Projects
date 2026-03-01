package com.floapp.agriflo.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.floapp.agriflo.domain.engine.CropCycleEngine
import com.floapp.agriflo.domain.model.Crop
import com.floapp.agriflo.domain.model.CropStage
import com.floapp.agriflo.domain.model.CropStageType
import com.floapp.agriflo.domain.repository.CropRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class CropWheelUiState(
    val cropName: String = "",
    val crop: Crop? = null,
    val cropStage: CropStage? = null,
    val isLoading: Boolean = true,
    val showEarlyHarvestWarning: Boolean = false,
    val harvestComplete: Boolean = false
)

@HiltViewModel
class CropWheelViewModel @Inject constructor(
    private val cropRepository: CropRepository,
    private val cropCycleEngine: CropCycleEngine
) : ViewModel() {

    private val _uiState = MutableStateFlow(CropWheelUiState())
    val uiState: StateFlow<CropWheelUiState> = _uiState.asStateFlow()

    fun loadCrop(cropId: String) {
        viewModelScope.launch {
            cropRepository.getCropById(cropId).collect { crop ->
                if (crop != null) {
                    val stage = cropCycleEngine.computeCurrentStage(
                        plantingDate = crop.plantingDate,
                        stageDurations = crop.stageDurations,
                        observationDate = LocalDate.now()
                    )
                    _uiState.update { it.copy(
                        cropName = crop.name,
                        crop = crop,
                        cropStage = stage,
                        isLoading = false
                    )}
                }
            }
        }
    }

    /** Called when user taps "Harvest This Crop". Shows warning if not yet in HARVEST stage. */
    fun requestHarvest() {
        val stage = _uiState.value.cropStage
        if (stage?.stageType == CropStageType.HARVEST) {
            confirmHarvest()
        } else {
            _uiState.update { it.copy(showEarlyHarvestWarning = true) }
        }
    }

    fun dismissEarlyHarvestWarning() {
        _uiState.update { it.copy(showEarlyHarvestWarning = false) }
    }

    fun confirmHarvest() {
        val cropId = _uiState.value.crop?.id ?: return
        _uiState.update { it.copy(showEarlyHarvestWarning = false) }
        viewModelScope.launch {
            cropRepository.harvestCrop(cropId)
            _uiState.update { it.copy(harvestComplete = true) }
        }
    }

    // ── Task Management ────────────────────────────────────────────────────────
    
    fun toggleRecommendedTask(taskText: String) {
        val crop = _uiState.value.crop ?: return
        val currentSet = crop.completedRecommendedTasks.toMutableSet()
        if (currentSet.contains(taskText)) {
            currentSet.remove(taskText)
        } else {
            currentSet.add(taskText)
        }
        val updatedCrop = crop.copy(completedRecommendedTasks = currentSet)
        viewModelScope.launch {
            cropRepository.updateCrop(updatedCrop)
        }
    }

    fun addCustomTask(taskText: String) {
        if (taskText.isBlank()) return
        val crop = _uiState.value.crop ?: return
        val newTask = com.floapp.agriflo.domain.model.CropTask(
            id = java.util.UUID.randomUUID().toString(),
            text = taskText.trim(),
            isCompleted = false
        )
        val updatedCrop = crop.copy(customTasks = crop.customTasks + newTask)
        viewModelScope.launch {
            cropRepository.updateCrop(updatedCrop)
        }
    }

    fun toggleCustomTask(taskId: String) {
        val crop = _uiState.value.crop ?: return
        val updatedTasks = crop.customTasks.map { task ->
            if (task.id == taskId) task.copy(isCompleted = !task.isCompleted) else task
        }
        val updatedCrop = crop.copy(customTasks = updatedTasks)
        viewModelScope.launch {
            cropRepository.updateCrop(updatedCrop)
        }
    }

    fun deleteCustomTask(taskId: String) {
        val crop = _uiState.value.crop ?: return
        val updatedTasks = crop.customTasks.filter { it.id != taskId }
        val updatedCrop = crop.copy(customTasks = updatedTasks)
        viewModelScope.launch {
            cropRepository.updateCrop(updatedCrop)
        }
    }
}
