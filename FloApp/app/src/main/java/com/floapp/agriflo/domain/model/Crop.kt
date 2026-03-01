package com.floapp.agriflo.domain.model

import java.time.LocalDate

/**
 * Domain model representing a farmer's crop cycle.
 * This is a pure Kotlin class with no Android dependencies.
 */
data class Crop(
    val id: String,
    val name: String,
    val variety: String,
    val landAreaHa: Double,
    val plantingDate: LocalDate,
    val expectedHarvestDate: LocalDate? = null,   // null = computed from stage durations
    val stageDurations: Map<CropStageType, Int> = emptyMap(), // stage → days; empty = use engine defaults
    val cropType: CropType,
    val notes: String = "",
    val seedAmount: Double? = null,
    val seedUnit: String? = null,
    val seedCostPerUnit: Double? = null,
    val isActive: Boolean = true,
    val isHarvested: Boolean = false,
    val harvestedAt: Long? = null,
    val isSynced: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis(),
    val customTasks: List<CropTask> = emptyList(),
    val completedRecommendedTasks: Set<String> = emptySet()
)

data class CropTask(
    val id: String,
    val text: String,
    val isCompleted: Boolean
)

val Crop.baseSeedCostPhp: Double
    get() = (seedAmount ?: 0.0) * (seedCostPerUnit ?: 0.0)

enum class CropType(val displayName: String) {
    RICE("Palay (Rice)"),
    CORN("Mais (Corn)"),
    VEGETABLE("Gulay (Vegetable)"),
    FRUIT("Prutas (Fruit)"),
    SUGARCANE("Tubo (Sugarcane)"),
    CASSAVA("Kamoteng-kahoy (Cassava)"),
    OTHER("Other")
}
