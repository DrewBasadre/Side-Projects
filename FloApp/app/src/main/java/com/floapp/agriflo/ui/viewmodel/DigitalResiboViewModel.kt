package com.floapp.agriflo.ui.viewmodel

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import androidx.core.net.toUri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.floapp.agriflo.data.local.dao.FertilizerReceiptDao
import com.floapp.agriflo.data.local.entity.FertilizerReceiptEntity
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import java.time.LocalDate
import java.util.UUID
import javax.inject.Inject
import kotlin.coroutines.resume

// ── Display model ─────────────────────────────────────────────────────────────

data class ReceiptDisplayModel(
    val id: String,
    val productName: String,
    val purchaseDate: String,
    val costPhp: Double,
    val validated: Boolean,
    val pdfExportUri: String?
)

// ── Sealed UI state ───────────────────────────────────────────────────────────

sealed interface OcrState {
    /** No active OCR session. */
    object Idle : OcrState

    /** Camera/gallery image has been picked and OCR is in progress. */
    object Processing : OcrState

    /**
     * OCR completed successfully.
     * @param rawText The full raw text returned by ML Kit.
     */
    data class Success(val rawText: String) : OcrState

    /** ML Kit returned an error. */
    data class Error(val message: String) : OcrState
}

// ── ViewModel ──────────────────────────────────────────────────────────────────

@HiltViewModel
class DigitalResiboViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val fertilizerReceiptDao: FertilizerReceiptDao
) : ViewModel() {

    // ── Public state ─────────────────────────────────────────────────────────

    private val _ocrState = MutableStateFlow<OcrState>(OcrState.Idle)
    val ocrState: StateFlow<OcrState> = _ocrState.asStateFlow()

    /** Kept for legacy compatibility — true while OCR is in progress. */
    val isScanning: StateFlow<Boolean> = _ocrState
        .map { it is OcrState.Processing }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    val receipts: StateFlow<List<ReceiptDisplayModel>> = fertilizerReceiptDao.getAllReceipts()
        .map { entities ->
            entities.map { e ->
                ReceiptDisplayModel(
                    id           = e.id,
                    productName  = e.productName,
                    purchaseDate = e.purchaseDate,
                    costPhp      = e.costPhp,
                    validated    = e.validated,
                    pdfExportUri = e.pdfExportUri
                )
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // ── OCR entry point ───────────────────────────────────────────────────────

    /**
     * Called from the screen when the user picks or captures an image.
     *
     * Pass the Bitmap returned by:
     *   - [ActivityResultContracts.TakePicturePreview] (camera thumbnail), or
     *   - [ActivityResultContracts.PickVisualMedia] decoded via ContentResolver.
     *
     * The ViewModel handles ML Kit processing entirely — no ML Kit imports
     * are needed in the Screen composable.
     */
    fun processImageBitmap(bitmap: Bitmap) {
        viewModelScope.launch {
            _ocrState.value = OcrState.Processing

            val result = runOcr(bitmap)
            result.fold(
                onSuccess = { rawText ->
                    _ocrState.value = OcrState.Success(rawText)
                    saveReceiptFromOcr(rawText)
                },
                onFailure = { exception ->
                    _ocrState.value = OcrState.Error(
                        exception.localizedMessage ?: "OCR failed — please try again."
                    )
                }
            )
        }
    }

    /** Reset OCR state (e.g. when user dismisses the result card). */
    fun clearOcrResult() {
        _ocrState.value = OcrState.Idle
    }

    // ── ML Kit OCR utility ─────────────────────────────────────────────────────

    /**
     * Runs Google ML Kit Latin text recognition on a [Bitmap] and returns
     * the full extracted text as a [Result].
     *
     * Implementation notes:
     *  - Uses [TextRecognizerOptions.DEFAULT_OPTIONS] (bundled Latin model, no
     *    network required — works fully offline).
     *  - [suspendCancellableCoroutine] bridges the ML Kit callback API into a
     *    Kotlin coroutine so the caller can simply `await` the result.
     *  - The recognizer is closed after each call to release native resources.
     */
    private suspend fun runOcr(bitmap: Bitmap): Result<String> =
        suspendCancellableCoroutine { continuation ->
            val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
            val image = InputImage.fromBitmap(bitmap, 0)

            recognizer.process(image)
                .addOnSuccessListener { visionText ->
                    recognizer.close()
                    val text = visionText.text.trim()
                    if (text.isEmpty()) {
                        continuation.resume(Result.failure(Exception("No text found in the image.")))
                    } else {
                        continuation.resume(Result.success(text))
                    }
                }
                .addOnFailureListener { exception ->
                    recognizer.close()
                    continuation.resume(Result.failure(exception))
                }

            // If the coroutine is cancelled, clean up the recognizer
            continuation.invokeOnCancellation { recognizer.close() }
        }

    // ── Receipt persistence ───────────────────────────────────────────────────

    /**
     * Parses the raw OCR text and saves a [FertilizerReceiptEntity] to Room.
     *
     * The parser uses simple keyword heuristics — good enough for printed
     * Philippine fertilizer receipts (DA/BSWM format). Extend the regex
     * patterns here as you encounter more receipt formats.
     */
    private suspend fun saveReceiptFromOcr(rawText: String) {
        // Heuristic: grab first non-empty line as a product name candidate
        val productName = rawText
            .lineSequence()
            .firstOrNull { it.isNotBlank() }
            ?.take(60)
            ?.trim()
            ?: "Unknown Product"

        // Heuristic: look for PHP / ₱ / P followed by digits
        val costRegex = Regex("""(?:PHP|₱|P)\s*([\d,]+(?:\.\d{1,2})?)""", RegexOption.IGNORE_CASE)
        val costPhp = costRegex.find(rawText)
            ?.groupValues?.get(1)
            ?.replace(",", "")
            ?.toDoubleOrNull()
            ?: 0.0

        val entity = FertilizerReceiptEntity(
            id           = UUID.randomUUID().toString(),
            cropId       = null,
            productName  = productName,
            supplierName = "",
            quantityKg   = 0.0,
            costPhp      = costPhp,
            purchaseDate = LocalDate.now().toString(),
            imageUri     = "",
            rawOcrText   = rawText,
            validated    = false,
            pdfExportUri = null
        )
        fertilizerReceiptDao.insertReceipt(entity)
    }

    // ── PDF actions ───────────────────────────────────────────────────────────

    fun generatePdf(receiptId: String) {
        viewModelScope.launch {
            // TODO: Implement iText7 PDF generation
            fertilizerReceiptDao.updatePdfUri(receiptId, "/storage/emulated/0/Flo/receipts/$receiptId.pdf")
        }
    }

    fun openPdf(receiptId: String) {
        viewModelScope.launch {
            val receipt = fertilizerReceiptDao.getReceiptById(receiptId) ?: return@launch
            val pdfUri = receipt.pdfExportUri ?: return@launch
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(pdfUri.toUri(), "application/pdf")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }
}
