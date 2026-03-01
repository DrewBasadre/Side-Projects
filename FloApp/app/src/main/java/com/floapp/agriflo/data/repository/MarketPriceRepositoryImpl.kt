package com.floapp.agriflo.data.repository

import com.floapp.agriflo.data.remote.MarketPriceApiService
import com.floapp.agriflo.domain.model.CropType
import com.floapp.agriflo.domain.repository.MarketPriceRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MarketPriceRepositoryImpl @Inject constructor(
    private val apiService: MarketPriceApiService
) : MarketPriceRepository {

    override suspend fun getCurrentMarketPrice(cropType: CropType): Double {
        return apiService.fetchCurrentPricePhp(cropType)
    }
}
