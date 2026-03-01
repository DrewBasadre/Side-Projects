package com.floapp.agriflo.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.floapp.agriflo.domain.model.Crop
import com.floapp.agriflo.domain.repository.CropRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val cropRepository: CropRepository
) : ViewModel() {

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    val crops: StateFlow<List<Crop>> = cropRepository.getAllActiveCrops()
        .onStart { _isLoading.value = true }
        .onEach  { _isLoading.value = false }
        .stateIn(
            scope            = viewModelScope,
            // IMPORTANT: Eagerly — not WhileSubscribed.
            // The splash screen reads isLoading.value synchronously in
            // setKeepOnScreenCondition, which runs BEFORE setContent() / Compose.
            // WhileSubscribed would never start the upstream Room Flow until
            // there is a Compose subscriber, leaving isLoading = true forever
            // and causing the splash screen to hang indefinitely.
            // Eagerly starts the Flow the moment this ViewModel is created
            // (inside MainActivity's `by viewModels()` call), so Room emits
            // its first batch before setKeepOnScreenCondition even evaluates.
            started          = SharingStarted.Eagerly,
            initialValue     = emptyList()
        )

    val harvestedCrops: StateFlow<List<Crop>> = cropRepository.getAllHarvestedCrops()
        .stateIn(
            scope        = viewModelScope,
            started      = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )
}
