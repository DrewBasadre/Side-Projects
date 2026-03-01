package com.floapp.agriflo.domain.repository

import com.floapp.agriflo.domain.model.CropType

interface MarketPriceRepository {
    suspend fun getCurrentMarketPrice(cropType: CropType): Double
}
