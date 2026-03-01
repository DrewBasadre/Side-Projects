package com.floapp.agriflo.ui.viewmodel

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.floapp.agriflo.data.local.dao.CropDao
import com.floapp.agriflo.data.local.dao.FertilizerReceiptDao
import com.floapp.agriflo.data.local.entity.FertilizerReceiptEntity
import com.floapp.agriflo.data.local.mapper.toDomain
import com.floapp.agriflo.domain.model.CropLog
import com.floapp.agriflo.domain.model.LogType
import com.floapp.agriflo.domain.repository.CropLogRepository
import com.floapp.agriflo.domain.repository.CropRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import com.floapp.agriflo.util.PdfExportUtil
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume

// ── Display models ─────────────────────────────────────────────────────────────

data class FarmInputRow(
    val productName: String,
    val type: String,        // "Fertilizer" or "Pesticide"
    val quantity: Double,
    val unit: String,
    val unitCostPhp: Double,
    val totalPhp: Double,
    val govtApproved: Boolean,
    val date: Long
)

data class DigitalResiboModel(
    val receiptNo: String,
    val dateIssued: String,       // e.g. "March 1, 2026"
    val cropName: String,
    val landAreaHa: Double,
    val farmInputs: List<FarmInputRow>,
    val totalAmount: Double,
    val remarks: String
)

// ── ViewModel ──────────────────────────────────────────────────────────────────

@HiltViewModel
@OptIn(ExperimentalCoroutinesApi::class)
class DigitalResiboViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val cropLogRepository: CropLogRepository,
    private val cropRepository: CropRepository,
    private val fertilizerReceiptDao: FertilizerReceiptDao
) : ViewModel() {

    // ── Active + Harvested crops observed from DB ─────────────────────────────

    val activeCrops: StateFlow<List<com.floapp.agriflo.domain.model.Crop>> =
        cropRepository.getAllActiveCrops()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val harvestedCrops: StateFlow<List<com.floapp.agriflo.domain.model.Crop>> =
        cropRepository.getAllHarvestedCrops()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // Toggle: false = active crops, true = harvested crops
    private val _showHarvested = MutableStateFlow(false)
    val showHarvested: StateFlow<Boolean> = _showHarvested.asStateFlow()

    fun setShowHarvested(value: Boolean) {
        _showHarvested.value = value
        _selectedCropId.value = null  // reset selection when switching tabs
    }

    private val _selectedCropId = MutableStateFlow<String?>(null)
    val selectedCropId: StateFlow<String?> = _selectedCropId.asStateFlow()

    fun selectCrop(cropId: String?) {
        _selectedCropId.value = cropId
    }

    // ── Primary: farm-input receipts built from FERTILIZER + PESTICIDE logs ───

    /**
     * One DigitalResiboModel per active crop, each containing all logged
     * FERTILIZER / PESTICIDE entries as FarmInputRows.
     */
    val cropResibos: StateFlow<List<DigitalResiboModel>> =
        combine(activeCrops, harvestedCrops, _showHarvested, _selectedCropId) { active, harvested, isHarvested, selectedId ->
            val crops = if (isHarvested) harvested else active
            if (selectedId == null) crops else crops.filter { it.id == selectedId }
        }
        .flatMapLatest { filteredCrops ->
            if (filteredCrops.isEmpty()) {
                flowOf(emptyList())
            } else {
                val perCropFlows = filteredCrops.map { crop ->
                    cropLogRepository.getFarmInputsForCrop(crop.id)
                        .map { logs ->
                            buildResibo(
                                crop      = crop,
                                logs      = logs,
                                receiptNo = "ANI-${crop.id.take(6).uppercase()}"
                            )
                        }
                }
                combine(perCropFlows) { it.toList() }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // ── Builder ───────────────────────────────────────────────────────────────

    private fun buildResibo(
        crop: com.floapp.agriflo.domain.model.Crop,
        logs: List<CropLog>,
        receiptNo: String
    ): DigitalResiboModel {
        val rows = logs.mapNotNull { log ->
            val name = log.productName ?: return@mapNotNull null
            val qty  = log.quantity ?: 0.0
            val cost = log.unitCostPhp ?: 0.0
            FarmInputRow(
                productName  = name,
                type         = if (log.logType == LogType.FERTILIZER) "Fertilizer" else "Pesticide",
                quantity     = qty,
                unit         = log.unit ?: "bags",
                unitCostPhp  = cost,
                totalPhp     = qty * cost,
                govtApproved = log.govtApproved ?: false,
                date         = log.timestamp
            )
        }
        val total = rows.sumOf { it.totalPhp }
        val formatter = java.time.format.DateTimeFormatter.ofPattern("MMMM d, yyyy", java.util.Locale.ENGLISH)
        return DigitalResiboModel(
            receiptNo   = receiptNo,
            dateIssued  = LocalDate.now().format(formatter),
            cropName    = "${crop.name} — ${crop.variety}",
            landAreaHa  = crop.landAreaHa,
            farmInputs  = rows,
            totalAmount = total,
            remarks     = ""
        )
    }

    // ── Export ────────────────────────────────────────────────────────────────

    fun exportToPdf(resibo: DigitalResiboModel) {
        viewModelScope.launch {
            val uri = PdfExportUtil.exportResiboToPdf(context, resibo)
            if (uri != null) {
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "application/pdf"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    putExtra(Intent.EXTRA_SUBJECT, "Agri.ph Digital Resibo - ${resibo.receiptNo}")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                val chooser = Intent.createChooser(intent, "Share Digital Resibo").apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(chooser)
            }
        }
    }
}
