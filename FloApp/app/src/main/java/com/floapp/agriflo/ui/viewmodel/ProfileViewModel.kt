package com.floapp.agriflo.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.floapp.agriflo.domain.model.Crop
import com.floapp.agriflo.domain.repository.CropRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import javax.inject.Inject

/**
 * Data class representing aggregated farmer profile statistics
 * derived from the live crop list.
 */
data class FarmerStats(
    val activeCrops: Int,
    val totalLandHa: Double,
    val totalLogs: Int
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val cropRepository: CropRepository
) : ViewModel() {

    /**
     * Live list of all active crops — source of truth for stats.
     * Collected as StateFlow so ProfileScreen can use collectAsStateWithLifecycle().
     */
    val crops: StateFlow<List<Crop>> = cropRepository.getAllActiveCrops()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /**
     * Derived stats computed from the crop list — no extra DB queries needed.
     *
     * - activeCrops : count of active crop records
     * - totalLandHa : sum of all crop land areas (hectares)
     * - totalLogs   : placeholder — in a future release, query CropLogDao for the
     *                 total log count. For now, returns 0 until the DAO query is wired.
     */
    val stats: StateFlow<FarmerStats> = crops
        .map { list ->
            FarmerStats(
                activeCrops  = list.size,
                totalLandHa  = list.sumOf { it.landAreaHa },
                totalLogs    = 0       // TODO: wire to CropLogDao.getTotalLogCount()
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), FarmerStats(0, 0.0, 0))
}
