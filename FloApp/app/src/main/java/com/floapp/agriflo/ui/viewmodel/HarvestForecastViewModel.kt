package com.floapp.agriflo.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.floapp.agriflo.domain.engine.CropCycleEngine
import com.floapp.agriflo.domain.engine.HarvestPredictionEngine
import com.floapp.agriflo.domain.model.*
import com.floapp.agriflo.domain.repository.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class HarvestForecastViewModel @Inject constructor(
    private val harvestForecastRepository: HarvestForecastRepository,
    private val cropRepository: CropRepository,
    private val cropLogRepository: CropLogRepository,
    private val marketPriceRepository: MarketPriceRepository,
    private val weatherRepository: WeatherRepository,
    private val harvestPredictionEngine: HarvestPredictionEngine
) : ViewModel() {

    private val _forecast = MutableStateFlow<HarvestForecast?>(null)
    val forecast: StateFlow<HarvestForecast?> = _forecast.asStateFlow()

    private val _logs = MutableStateFlow<List<CropLog>>(emptyList())
    val logs: StateFlow<List<CropLog>> = _logs.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _currentCrop = MutableStateFlow<Crop?>(null)
    val currentCrop: StateFlow<Crop?> = _currentCrop.asStateFlow()

    fun loadForecast(cropId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _forecast.value = harvestForecastRepository.getLatestForecastForCrop(cropId)
            _isLoading.value = false
        }

        viewModelScope.launch {
            cropLogRepository.getLogsForCrop(cropId).collect { logs ->
                _logs.value = logs
            }
        }

        viewModelScope.launch {
            cropRepository.getCropById(cropId).collect { crop ->
                _currentCrop.value = crop
            }
        }
    }

    fun regenerateForecast(cropId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            val crop = cropRepository.getCropById(cropId).firstOrNull() ?: run {
                _isLoading.value = false; return@launch
            }

            val liveMarketPrice = marketPriceRepository.getCurrentMarketPrice(crop.cropType)
            val fertCost = cropLogRepository.getTotalCostByType(cropId, LogType.FERTILIZER)
            val pestCost = cropLogRepository.getTotalCostByType(cropId, LogType.PESTICIDE)

            val weatherData = weatherRepository.getWeatherRange(
                from = LocalDate.now().minusDays(14).toString(),
                to = LocalDate.now().toString()
            )
            val forecast = harvestPredictionEngine.computeForecast(
                crop = crop,
                fertilizerCostPhp = fertCost,
                pesticideCostPhp = pestCost,
                recentWeatherData = weatherData,
                liveMarketPricePhp = liveMarketPrice
            )
            harvestForecastRepository.saveForecast(forecast)
            _forecast.value = forecast
            _isLoading.value = false
        }
    }
}
