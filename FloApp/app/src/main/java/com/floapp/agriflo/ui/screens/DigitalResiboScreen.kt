package com.floapp.agriflo.ui.screens

import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.floapp.agriflo.ui.components.LeafLoadingIndicator
import com.floapp.agriflo.ui.viewmodel.DigitalResiboViewModel
import com.floapp.agriflo.ui.viewmodel.OcrState
import com.floapp.agriflo.ui.viewmodel.ReceiptDisplayModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DigitalResiboScreen(viewModel: DigitalResiboViewModel = hiltViewModel()) {
    val context        = LocalContext.current
    val receipts       by viewModel.receipts.collectAsStateWithLifecycle()
    val ocrState       by viewModel.ocrState.collectAsStateWithLifecycle()

    // ── Source picker dialog state ─────────────────────────────────────────────
    var showSourceDialog by remember { mutableStateOf(false) }

    // ── Camera launcher (TakePicturePreview → thumbnail Bitmap) ──────────────
    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        bitmap?.let { viewModel.processImageBitmap(it) }
    }

    // ── Gallery launcher (PickVisualMedia → Uri → decode to Bitmap) ──────────
    val galleryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            val bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                ImageDecoder.decodeBitmap(ImageDecoder.createSource(context.contentResolver, uri))
            } else {
                @Suppress("DEPRECATION")
                MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
            }
            viewModel.processImageBitmap(bitmap)
        }
    }

    // ── Source picker dialog ───────────────────────────────────────────────────
    if (showSourceDialog) {
        AlertDialog(
            onDismissRequest = { showSourceDialog = false },
            title = { Text("Scan Receipt", fontWeight = FontWeight.Bold) },
            text  = { Text("Choose how you would like to provide the receipt image.") },
            confirmButton = {
                FilledTonalButton(onClick = {
                    showSourceDialog = false
                    cameraLauncher.launch(null)
                }) {
                    Icon(Icons.Filled.CameraAlt, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Take Photo")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = {
                    showSourceDialog = false
                    galleryLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                }) {
                    Icon(Icons.Filled.Image, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Choose from Gallery")
                }
            }
        )
    }

    // ── Main scaffold ─────────────────────────────────────────────────────────
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            "Digital Receipts",
                            style      = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "ML Kit · OCR Scanner",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                },
                navigationIcon = {
                    Box(
                        Modifier
                            .padding(start = 12.dp)
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Filled.Receipt,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick     = { showSourceDialog = true },
                icon        = { Icon(Icons.Filled.DocumentScanner, null) },
                text        = { Text("Scan Receipt", style = MaterialTheme.typography.bodyLarge) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor   = MaterialTheme.colorScheme.onPrimary
            )
        }
    ) { paddingValues ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            // ── Info banner ───────────────────────────────────────────────────
            Card(
                shape  = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.Info,
                        null,
                        tint     = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            "Photograph your fertilizer receipt",
                            style      = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            "ML Kit reads the text — then generate a PDF for DA verification.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                        )
                    }
                }
            }

            // ── OCR state card ────────────────────────────────────────────────
            AnimatedVisibility(
                visible = ocrState !is OcrState.Idle,
                enter   = fadeIn() + expandVertically(),
                exit    = fadeOut() + shrinkVertically()
            ) {
                OcrStateCard(
                    state    = ocrState,
                    onDismiss = { viewModel.clearOcrResult() }
                )
            }

            // ── Receipts list / empty state ───────────────────────────────────
            if (receipts.isEmpty() && ocrState is OcrState.Idle) {
                EmptyReceiptsState()
            } else {
                receipts.forEach { receipt ->
                    ReceiptCard(receipt = receipt, viewModel = viewModel)
                }
            }

            Spacer(Modifier.height(88.dp)) // FAB clearance
        }
    }
}

// ── OCR State Card ─────────────────────────────────────────────────────────────

@Composable
private fun OcrStateCard(state: OcrState, onDismiss: () -> Unit) {
    ElevatedCard(
        shape    = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 4.dp)
    ) {
        when (state) {
            // Processing → animated leaf indicator
            OcrState.Processing -> {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    LeafLoadingIndicator(
                        size  = 56.dp,
                        tint  = MaterialTheme.colorScheme.primary,
                        label = "Reading your receipt…"
                    )
                }
            }

            // Success → show extracted text
            is OcrState.Success -> {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment     = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Filled.CheckCircle,
                                null,
                                tint     = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                "OCR Complete",
                                style      = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color      = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                            Icon(
                                Icons.Filled.Close,
                                contentDescription = "Dismiss",
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    HorizontalDivider()

                    Text(
                        "Extracted Text",
                        style      = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color      = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )

                    Surface(
                        shape  = RoundedCornerShape(10.dp),
                        color  = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text     = state.rawText,
                            style    = MaterialTheme.typography.bodySmall,
                            fontStyle = FontStyle.Normal,
                            modifier = Modifier.padding(12.dp)
                        )
                    }

                    Text(
                        "✅ Receipt saved automatically. Scroll down to view it.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Error
            is OcrState.Error -> {
                Row(
                    Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Filled.ErrorOutline,
                        null,
                        tint     = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            "OCR Failed",
                            style      = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color      = MaterialTheme.colorScheme.error
                        )
                        Text(state.message, style = MaterialTheme.typography.bodySmall)
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Filled.Close, contentDescription = "Dismiss", modifier = Modifier.size(18.dp))
                    }
                }
            }

            OcrState.Idle -> Unit // Hidden via AnimatedVisibility
        }
    }
}

// ── Receipt Card ───────────────────────────────────────────────────────────────

@Composable
private fun ReceiptCard(receipt: ReceiptDisplayModel, viewModel: DigitalResiboViewModel) {
    ElevatedCard(
        modifier  = Modifier.fillMaxWidth(),
        shape     = RoundedCornerShape(14.dp),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.CenterVertically
            ) {
                Text(
                    receipt.productName,
                    style      = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier   = Modifier.weight(1f)
                )
                if (receipt.validated) {
                    Icon(
                        Icons.Filled.Verified,
                        "DA Approved",
                        tint     = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Text(
                receipt.purchaseDate,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
            Text(
                "PHP ${String.format("%.2f", receipt.costPhp)}",
                style      = MaterialTheme.typography.titleMedium,
                color      = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(2.dp))

            if (receipt.pdfExportUri != null) {
                OutlinedButton(
                    onClick  = { viewModel.openPdf(receipt.id) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.PictureAsPdf, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Open PDF")
                }
            } else {
                Button(
                    onClick  = { viewModel.generatePdf(receipt.id) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.Download, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Generate PDF")
                }
            }
        }
    }
}

// ── Empty State ────────────────────────────────────────────────────────────────

@Composable
private fun EmptyReceiptsState() {
    Box(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 48.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("🧾", style = MaterialTheme.typography.displaySmall)
            Text("No receipts yet", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(
                "Tap \"Scan Receipt\" to photograph your first fertilizer receipt and extract the text automatically.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
        }
    }
}
