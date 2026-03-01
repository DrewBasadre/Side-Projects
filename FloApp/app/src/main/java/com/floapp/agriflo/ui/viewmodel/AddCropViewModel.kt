package com.floapp.agriflo.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.floapp.agriflo.domain.model.Crop
import com.floapp.agriflo.domain.model.CropType
import com.floapp.agriflo.domain.repository.CropRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeParseException
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class AddCropViewModel @Inject constructor(
    private val cropRepository: CropRepository
) : ViewModel() {

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // Multi-Step Form State
    private val _cropType = MutableStateFlow(CropType.RICE)
    val cropType: StateFlow<CropType> = _cropType.asStateFlow()

    private val _customCropType = MutableStateFlow("")
    val customCropType: StateFlow<String> = _customCropType.asStateFlow()

    private val _cropName = MutableStateFlow("")
    val cropName: StateFlow<String> = _cropName.asStateFlow()

    private val _variety = MutableStateFlow("")
    val variety: StateFlow<String> = _variety.asStateFlow()

    private val _customVariety = MutableStateFlow("")
    val customVariety: StateFlow<String> = _customVariety.asStateFlow()

    private val _landAreaHa = MutableStateFlow("")
    val landAreaHa: StateFlow<String> = _landAreaHa.asStateFlow()

    private val _plantingDate = MutableStateFlow(LocalDate.now())
    val plantingDate: StateFlow<LocalDate> = _plantingDate.asStateFlow()

    private val _landPrepared = MutableStateFlow<Boolean?>(null)
    val landPrepared: StateFlow<Boolean?> = _landPrepared.asStateFlow()

    private val _seedAmount = MutableStateFlow("")
    val seedAmount: StateFlow<String> = _seedAmount.asStateFlow()

    private val _seedUnit = MutableStateFlow("kg")
    val seedUnit: StateFlow<String> = _seedUnit.asStateFlow()

    private val _seedCostPerUnit = MutableStateFlow("")
    val seedCostPerUnit: StateFlow<String> = _seedCostPerUnit.asStateFlow()

    // Updaters
    fun setCropType(type: CropType) { _cropType.value = type }
    fun setCustomCropType(custom: String) { _customCropType.value = custom }
    fun setCropName(name: String) { _cropName.value = name }
    fun setVariety(v: String) { _variety.value = v }
    fun setCustomVariety(cv: String) { _customVariety.value = cv }
    fun setLandAreaHa(area: String) { _landAreaHa.value = area }
    fun setPlantingDate(date: LocalDate) { _plantingDate.value = date }
    fun setLandPrepared(prepared: Boolean) { _landPrepared.value = prepared }

    fun setSeedAmount(amount: String) { _seedAmount.value = amount }
    fun setSeedUnit(unit: String) { _seedUnit.value = unit }
    fun setSeedCostPerUnit(cost: String) { _seedCostPerUnit.value = cost }

    fun saveCrop(onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            
            val type = _cropType.value
            val finalName = _cropName.value.ifBlank {
                if (type == CropType.OTHER) _customCropType.value else type.displayName
            }
            
            val finalVariety = if (_variety.value == "Others") _customVariety.value else _variety.value.ifBlank { "Standard" }
            val finalLandArea = _landAreaHa.value.toDoubleOrNull() ?: 0.5
            
            // Adjust durations if land is already prepared (skip LAND_PREPARATION)
            val customDurations = if (_landPrepared.value == true) {
                mapOf(com.floapp.agriflo.domain.model.CropStageType.LAND_PREPARATION to 0)
            } else {
                emptyMap()
            }

            val crop = Crop(
                id = UUID.randomUUID().toString(),
                name = finalName,
                variety = finalVariety,
                cropType = type,
                plantingDate = _plantingDate.value,
                landAreaHa = finalLandArea,
                stageDurations = customDurations,
                notes = "",
                seedAmount = _seedAmount.value.toDoubleOrNull(),
                seedUnit = _seedUnit.value,
                seedCostPerUnit = _seedCostPerUnit.value.toDoubleOrNull(),
                isActive = true,
                isSynced = false,
                updatedAt = System.currentTimeMillis()
            )
            
            cropRepository.addCrop(crop)
            _isLoading.value = false
            onSuccess()
        }
    }
}
