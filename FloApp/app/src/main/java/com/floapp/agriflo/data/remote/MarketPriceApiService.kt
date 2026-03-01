package com.floapp.agriflo.data.remote

import com.floapp.agriflo.domain.model.CropType
import kotlinx.coroutines.delay
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Service to fetch live agricultural market prices (Farm Gate Prices).
 * In a production App, this would hit an actual Philippine DA or similar API.
 * For this version, it simulates a network request and returns realistic slightly randomized
 * current market prices based on standard baselines.
 */
@Singleton
class MarketPriceApiService @Inject constructor() {

    suspend fun fetchCurrentPricePhp(cropType: CropType): Double {
        // Simulate network delay to "search the internet"
        delay(800)

        // Generate a slightly randomized "live" price based on standard baselines
        val basePrice = when (cropType) {
            CropType.RICE -> 20.0       // PHP 19-21/kg
            CropType.CORN -> 15.0       // PHP 14-16/kg
            CropType.VEGETABLE -> 35.0  // PHP 30-40/kg
            CropType.FRUIT -> 28.0      // PHP 25-30/kg
            CropType.SUGARCANE -> 2.5   // PHP 2.5/kg
            CropType.CASSAVA -> 5.0     // PHP 4.5-5.5/kg
            CropType.OTHER -> 20.0
        }

        // Add +/- 15% random market fluctuation
        val fluctuation = basePrice * 0.15 * (Math.random() * 2 - 1)
        val livePrice = basePrice + fluctuation

        // Format to 2 decimal places
        return Math.round(livePrice * 100.0) / 100.0
    }
}
