package com.floapp.agriflo.data.local.mapper

import com.floapp.agriflo.data.local.entity.*
import com.floapp.agriflo.domain.model.*
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * Extension functions to map between DB entities and domain models.
 * Mappers are pure Kotlin functions with no Android framework dependencies.
 */

private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
private val mapAdapter = moshi.adapter<Map<String, Int>>(
    com.squareup.moshi.Types.newParameterizedType(Map::class.java, String::class.java, Int::class.javaObjectType)
)
private val customTasksAdapter = moshi.adapter<List<CropTask>>(
    com.squareup.moshi.Types.newParameterizedType(List::class.java, CropTask::class.java)
)
private val stringSetAdapter = moshi.adapter<Set<String>>(
    com.squareup.moshi.Types.newParameterizedType(Set::class.java, String::class.java)
)

// ─── CropEntity ↔ Crop ──────────────────────────────────────────────────────

fun CropEntity.toDomain(): Crop {
    val stageDurationsRaw = mapAdapter.fromJson(stageDurationsJson) ?: emptyMap()
    val stageDurations = stageDurationsRaw.entries.associate { (key, value) ->
        CropStageType.valueOf(key) to value
    }
    return Crop(
        id = id,
        name = name,
        variety = variety,
        landAreaHa = landAreaHa,
        plantingDate = Instant.ofEpochMilli(plantingDate).atZone(ZoneId.systemDefault()).toLocalDate(),
        expectedHarvestDate = if (expectedHarvestDate > 0L)
            Instant.ofEpochMilli(expectedHarvestDate).atZone(ZoneId.systemDefault()).toLocalDate()
        else null,
        stageDurations = stageDurations,
        cropType = CropType.valueOf(cropType),
        notes = notes,
        seedAmount = seedAmount,
        seedUnit = seedUnit,
        seedCostPerUnit = seedCostPerUnit,
        isActive = isActive,
        isHarvested = isHarvested,
        harvestedAt = harvestedAt,
        isSynced = synced,
        updatedAt = updatedAt,
        customTasks = try { customTasksAdapter.fromJson(customTasksJson) ?: emptyList() } catch (e: Exception) { emptyList() },
        completedRecommendedTasks = try { stringSetAdapter.fromJson(completedRecommendedTasksJson) ?: emptySet() } catch (e: Exception) { emptySet() }
    )
}

fun Crop.toEntity(): CropEntity {
    val stageDurationsRaw = stageDurations.entries.associate { (k, v) -> k.name to v }
    return CropEntity(
        id = id,
        name = name,
        variety = variety,
        landAreaHa = landAreaHa,
        plantingDate = plantingDate.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli(),
        expectedHarvestDate = expectedHarvestDate
            ?.atStartOfDay(ZoneId.systemDefault())?.toInstant()?.toEpochMilli() ?: 0L,
        stageDurationsJson = mapAdapter.toJson(stageDurationsRaw),
        cropType = cropType.name,
        notes = notes,
        seedAmount = seedAmount,
        seedUnit = seedUnit,
        seedCostPerUnit = seedCostPerUnit,
        isActive = isActive,
        isHarvested = isHarvested,
        harvestedAt = harvestedAt,
        synced = isSynced,
        updatedAt = updatedAt,
        customTasksJson = customTasksAdapter.toJson(customTasks),
        completedRecommendedTasksJson = stringSetAdapter.toJson(completedRecommendedTasks)
    )
}

// ─── CropLogEntity ↔ CropLog ────────────────────────────────────────────────

fun CropLogEntity.toDomain(): CropLog = CropLog(
    id = id,
    cropId = cropId,
    logType = LogType.valueOf(logType),
    note = note,
    imageUri = imageUri,
    quantity = quantity,
    unit = unit,
    timestamp = timestamp,
    isDeleted = isDeleted,
    productName = productName,
    unitCostPhp = unitCostPhp,
    govtApproved = govtApproved,
    remarks = remarks
)

fun CropLog.toEntity(): CropLogEntity = CropLogEntity(
    id = id,
    cropId = cropId,
    logType = logType.name,
    note = note,
    imageUri = imageUri,
    quantity = quantity,
    unit = unit,
    timestamp = timestamp,
    productName = productName,
    unitCostPhp = unitCostPhp,
    govtApproved = govtApproved,
    remarks = remarks
)

// ─── WeatherCacheEntity ↔ WeatherData ───────────────────────────────────────

fun WeatherCacheEntity.toDomain(): WeatherData = WeatherData(
    date = date,
    tempMinC = tempMinC,
    tempMaxC = tempMaxC,
    rainfallMm = rainfallMm,
    humidityPct = humidityPct,
    windSpeedKph = windSpeedKph,
    uvIndex = uvIndex,
    advisory = WeatherAdvisory.valueOf(advisory),
    advisoryDetail = advisoryDetail
)

fun WeatherData.toEntity(id: String, forecastType: String = "DAILY_FORECAST"): WeatherCacheEntity =
    WeatherCacheEntity(
        id = id,
        date = date,
        tempMinC = tempMinC,
        tempMaxC = tempMaxC,
        rainfallMm = rainfallMm,
        humidityPct = humidityPct,
        windSpeedKph = windSpeedKph,
        uvIndex = uvIndex,
        advisory = advisory.name,
        advisoryDetail = advisoryDetail,
        forecastType = forecastType
    )

// ─── HarvestForecastEntity ↔ HarvestForecast ────────────────────────────────

private val assumptionsAdapter = moshi.adapter(ForecastAssumptions::class.java)

fun HarvestForecastEntity.toDomain(): HarvestForecast = HarvestForecast(
    id = id,
    cropId = cropId,
    projectedYieldKg = projectedYieldKg,
    projectedRevenuePhp = projectedRevenuePhp,
    projectedCostPhp = projectedCostPhp,
    netProfitPhp = netProfitPhp,
    riskScore = riskScore,
    riskLabel = RiskLabel.valueOf(riskLabel),
    assumptions = assumptionsAdapter.fromJson(assumptions)!!,
    generatedAt = generatedAt
)

fun HarvestForecast.toEntity(): HarvestForecastEntity = HarvestForecastEntity(
    id = id,
    cropId = cropId,
    projectedYieldKg = projectedYieldKg,
    projectedRevenuePhp = projectedRevenuePhp,
    projectedCostPhp = projectedCostPhp,
    netProfitPhp = netProfitPhp,
    riskScore = riskScore,
    riskLabel = riskLabel.name,
    assumptions = assumptionsAdapter.toJson(assumptions),
    generatedAt = generatedAt
)
