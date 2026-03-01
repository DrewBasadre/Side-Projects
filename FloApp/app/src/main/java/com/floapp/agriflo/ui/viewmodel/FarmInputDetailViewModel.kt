package com.floapp.agriflo.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.floapp.agriflo.domain.repository.CropLogRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FarmInputDetailViewModel @Inject constructor(
    private val cropLogRepository: CropLogRepository
) : ViewModel() {

    private val _saved = MutableStateFlow(false)
    val saved: StateFlow<Boolean> = _saved.asStateFlow()

    /**
     * Persists the product detail fields into the CropLog that was just created
     * in LoggingScreen. Called when the user taps "Save Details".
     */
    fun saveDetails(
        logId: String,
        productName: String,
        unitCostPhp: Double,
        govtApproved: Boolean,
        remarks: String,
        unit: String,
        quantity: Double
    ) {
        viewModelScope.launch {
            cropLogRepository.updateLogDetails(
                id          = logId,
                productName = productName.trim(),
                unitCostPhp = unitCostPhp,
                govtApproved = govtApproved,
                remarks     = remarks.trim(),
                unit        = unit,
                quantity    = quantity
            )
            _saved.value = true
        }
    }

    fun resetSaved() { _saved.value = false }
}
