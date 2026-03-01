package com.floapp.agriflo.ui.viewmodel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.floapp.agriflo.data.local.dao.WeatherCacheDao
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject
@HiltViewModel
class DbCheckViewModel @Inject constructor(
    private val dao: WeatherCacheDao
) : ViewModel() {
    init {
        viewModelScope.launch {
            val count = dao.getForecastCount()
            android.util.Log.e("AgrifloWeather", "Total forecasts in DB: \$count")
            // Fetch ALL 
            val all = dao.getWeatherRange("2000-01-01", "2099-01-01")
            android.util.Log.e("AgrifloWeather", "getWeatherRange returned \$all")
            all.forEach { android.util.Log.e("AgrifloWeather", "Item: \${it.id}, \${it.forecastType}, \${it.date}") }
        }
    }
}
