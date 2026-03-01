package com.floapp.agriflo.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.floapp.agriflo.ui.viewmodel.DigitalResiboModel
import com.floapp.agriflo.ui.viewmodel.DigitalResiboViewModel
import com.floapp.agriflo.ui.viewmodel.FarmInputRow
import com.floapp.agriflo.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// ── Brand colors matching the PDF ─────────────────────────────────────────────
private val AgriGreen  = Color(0xFF1B5E20)   // dark green header
private val AgriGold   = Color(0xFFFFD600)   // gold accent text
private val AgriGreenL = Color(0xFF2E7D32)   // section header background
private val AgriRowAlt = Color(0xFFE8F5E9)   // alternating row tint

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DigitalResiboScreen(viewModel: DigitalResiboViewModel = hiltViewModel()) {
    val context        = LocalContext.current
    val cropResibos    by viewModel.cropResibos.collectAsStateWithLifecycle()
    val showHarvested  by viewModel.showHarvested.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            Column {
                // ── AGRI.PH branding header ────────────────────────────────────
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(AgriGreen)
                        .padding(vertical = 20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            "AGRI.PH",
                            fontSize      = 36.sp,
                            fontWeight    = FontWeight.ExtraBold,
                            color         = AgriGold,
                            letterSpacing = 4.sp
                        )
                        Text(
                            "Harvest Without Barriers.",
                            style     = MaterialTheme.typography.bodyMedium,
                            fontStyle = FontStyle.Italic,
                            color     = AgriGold.copy(alpha = 0.9f)
                        )
                    }
                }

                // ── Active / Harvested segmented toggle ───────────────────────
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF1A4D1E))
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected  = !showHarvested,
                        onClick   = { viewModel.setShowHarvested(false) },
                        label     = { Text("Active Crops", fontWeight = FontWeight.SemiBold) },
                        leadingIcon = if (!showHarvested) {{ Icon(Icons.Filled.Agriculture, null, Modifier.size(18.dp)) }} else null,
                        colors    = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AgriGold,
                            selectedLabelColor     = AgriGreen,
                            labelColor             = Color.White
                        )
                    )
                    FilterChip(
                        selected  = showHarvested,
                        onClick   = { viewModel.setShowHarvested(true) },
                        label     = { Text("Harvested", fontWeight = FontWeight.SemiBold) },
                        leadingIcon = if (showHarvested) {{ Icon(Icons.Filled.CheckCircle, null, Modifier.size(18.dp)) }} else null,
                        colors    = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AgriGold,
                            selectedLabelColor     = AgriGreen,
                            labelColor             = Color.White
                        )
                    )
                }
            }
        }
    ) { paddingValues ->
        ResiboTab(
            modifier       = Modifier.padding(paddingValues),
            cropResibos    = cropResibos,
            activeCrops    = if (showHarvested)
                                viewModel.harvestedCrops.collectAsStateWithLifecycle().value
                             else
                                viewModel.activeCrops.collectAsStateWithLifecycle().value,
            selectedCropId = viewModel.selectedCropId.collectAsStateWithLifecycle().value,
            onCropSelected = { viewModel.selectCrop(it) },
            onExportPdf    = { viewModel.exportToPdf(it) }
        )
    }
}

// ── Tab 1: Digital Resibo ──────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ResiboTab(
    modifier: Modifier,
    cropResibos: List<DigitalResiboModel>,
    activeCrops: List<com.floapp.agriflo.domain.model.Crop>,
    selectedCropId: String?,
    onCropSelected: (String?) -> Unit,
    onExportPdf: (DigitalResiboModel) -> Unit
) {
    val scrollState = rememberScrollState()
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(top = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // ── Crop Filter Row ───────────────────────────────────────────────────
        if (activeCrops.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedCropId == null,
                    onClick = { onCropSelected(null) },
                    label = { Text("All", fontWeight = FontWeight.SemiBold) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = AgriGreenL,
                        selectedLabelColor = Color.White
                    )
                )
                activeCrops.forEach { crop ->
                    FilterChip(
                        selected = selectedCropId == crop.id,
                        onClick = { onCropSelected(crop.id) },
                        label = { Text("${crop.name} — ${crop.variety}") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AgriGreenL,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }
        }

        Column(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            if (cropResibos.isEmpty()) {
                EmptyResiboState()
            } else {
                cropResibos.forEach { resibo ->
                    ResiboCard(resibo = resibo, onExportPdf = { onExportPdf(resibo) })
                }
            }
            Spacer(Modifier.height(32.dp))
        }
    }
}

// ── Full DIGITAL RESIBO card ───────────────────────────────────────────────────

@Composable
private fun ResiboCard(resibo: DigitalResiboModel, onExportPdf: () -> Unit) {
    Card(
        modifier  = Modifier.fillMaxWidth(),
        shape     = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(Modifier.fillMaxWidth()) {

            // ── Receipt header row ─────────────────────────────────────────────
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(AgriRowAlt)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text(
                        "DIGITAL RESIBO",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize   = 18.sp,
                        color      = AgriGreen,
                        textAlign  = TextAlign.Center,
                        modifier   = Modifier.padding(bottom = 8.dp)
                    )
                    IconButton(
                        onClick = onExportPdf,
                        modifier = Modifier.align(Alignment.CenterEnd)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PictureAsPdf,
                            contentDescription = "Export to PDF",
                            tint = AgriGreen
                        )
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text("RECEIPT NO.", style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold, color = AgriGreen)
                        Text(resibo.receiptNo, style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("DATE ISSUED:", style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold, color = AgriGreen)
                        Text(resibo.dateIssued, style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold)
                    }
                }
            }

            // ── Section 1: Farmer Information ─────────────────────────────────
            SectionHeader("SECTION 1 — FARMER INFORMATION")
            Column(Modifier.fillMaxWidth().background(Color.White).padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)) {
                ResiboRow2("Full Name:", "Ethan Baltazar", "Contact No.:", "+63 912 345 6789")
                ResiboRow3("Barangay:", "San Roque", "Municipality:", "Cabanatuan", "Province:", "Nueva Ecija")
                ResiboRow3("Farm Area:", "${resibo.landAreaHa} ha", "Land Type:", "Irrigated", "Region:", "Region III")
            }

            // ── Section 2: Farm Input Details ─────────────────────────────────
            SectionHeader("SECTION 2 — FARM INPUT DETAILS")
            Column(Modifier.fillMaxWidth().background(Color.White)) {
                // Table header
                Row(
                    Modifier
                        .fillMaxWidth()
                        .background(AgriGreenL)
                        .padding(horizontal = 6.dp, vertical = 6.dp)
                ) {
                    TableHeaderCell("Product Name", 2f)
                    TableHeaderCell("Type", 1.2f)
                    TableHeaderCell("Qty", 0.8f)
                    TableHeaderCell("Unit Cost", 1.2f)
                    TableHeaderCell("Total", 1.2f)
                    TableHeaderCell("Gov't\nApprv?", 1f)
                }

                if (resibo.farmInputs.isEmpty()) {
                    Box(Modifier.fillMaxWidth().padding(vertical = 16.dp),
                        contentAlignment = Alignment.Center) {
                        Text(
                            "No fertilizer/pesticide activities logged yet.\nLog an activity in the crop wheel to add entries.",
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        )
                    }
                } else {
                    resibo.farmInputs.forEachIndexed { idx, row ->
                        FarmInputTableRow(row = row, isAlt = idx % 2 == 1)
                    }
                }

                // Total amount footer
                Row(
                    Modifier
                        .fillMaxWidth()
                        .background(AgriGreen)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("TOTAL AMOUNT:", fontWeight = FontWeight.ExtraBold,
                        color = Color.White, fontSize = 13.sp)
                    Text(
                        "PHP %.2f".format(resibo.totalAmount),
                        fontWeight = FontWeight.ExtraBold,
                        color = AgriGold,
                        fontSize = 15.sp
                    )
                }
            }

            // ── Section 3: Compliance & Verification ──────────────────────────
            SectionHeader("SECTION 3 — COMPLIANCE & VERIFICATION")
            Column(
                Modifier.fillMaxWidth().background(Color.White)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween) {
                    CheckboxRow("Products verified against FPA registered list", Modifier.weight(1f))
                    Spacer(Modifier.width(8.dp))
                    CheckboxRow("PCIC crop insurance claim attached", Modifier.weight(1f))
                }
                Row(Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween) {
                    CheckboxRow("PhilGAP documentation requirements met", Modifier.weight(1f))
                    Spacer(Modifier.width(8.dp))
                    CheckboxRow("DA extension officer endorsed", Modifier.weight(1f))
                }

                Spacer(Modifier.height(4.dp))
                Text("REMARKS / NOTES:", style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold, color = AgriGreen)
                Box(
                    Modifier.fillMaxWidth().height(60.dp)
                        .border(0.5.dp, Color.Gray.copy(alpha = 0.4f), RoundedCornerShape(6.dp))
                        .padding(8.dp)
                ) {
                    Text(
                        resibo.remarks.ifBlank { "" },
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            // ── Footer ────────────────────────────────────────────────────────
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(AgriGreen)
                    .padding(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Agri.ph — Harvest Without Barriers",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White)
                Text(
                    "This document is system-generated by the Agri.ph platform. For verification, contact your nearest DA extension office.",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center,
                    fontSize = 8.sp
                )
                Text("agri.ph | Department of Agriculture Partner | PhilGAP Compliant",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 8.sp)
            }
        }
    }
}

// ── Section header ─────────────────────────────────────────────────────────────

@Composable
private fun SectionHeader(title: String) {
    Box(
        Modifier
            .fillMaxWidth()
            .background(AgriGreenL)
            .padding(horizontal = 12.dp, vertical = 7.dp)
    ) {
        Text(title, fontWeight = FontWeight.Bold, color = Color.White,
            fontSize = 11.sp, letterSpacing = 0.3.sp)
    }
}

// ── Resibo info rows ───────────────────────────────────────────────────────────

@Composable
private fun ResiboRow2(label1: String, val1: String, label2: String, val2: String) {
    Row(Modifier.fillMaxWidth()) {
        Column(Modifier.weight(1f)) {
            LabelVal(label1, val1)
        }
        Spacer(Modifier.width(8.dp))
        Column(Modifier.weight(1f)) {
            LabelVal(label2, val2)
        }
    }
}

@Composable
private fun ResiboRow3(l1: String, v1: String, l2: String, v2: String, l3: String, v3: String) {
    Row(Modifier.fillMaxWidth()) {
        Column(Modifier.weight(1f)) { LabelVal(l1, v1) }
        Column(Modifier.weight(1f)) { LabelVal(l2, v2) }
        Column(Modifier.weight(1f)) { LabelVal(l3, v3) }
    }
}

@Composable
private fun LabelVal(label: String, value: String) {
    Text(label, style = MaterialTheme.typography.labelSmall,
        color = AgriGreen, fontWeight = FontWeight.Bold)
    Text(value, style = MaterialTheme.typography.bodySmall,
        modifier = Modifier.padding(bottom = 4.dp))
}

// ── Table header cell ─────────────────────────────────────────────────────────

@Composable
private fun RowScope.TableHeaderCell(text: String, weight: Float) {
    Text(
        text,
        style      = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        color      = Color.White,
        fontSize   = 10.sp,
        textAlign  = TextAlign.Center,
        modifier   = Modifier.weight(weight)
    )
}

// ── Farm input table row ──────────────────────────────────────────────────────

@Composable
private fun FarmInputTableRow(row: FarmInputRow, isAlt: Boolean) {
    val dateStr = SimpleDateFormat("M/d", Locale.getDefault()).format(Date(row.date))
    Row(
        Modifier
            .fillMaxWidth()
            .background(if (isAlt) AgriRowAlt else Color.White)
            .padding(horizontal = 6.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(2f)) {
            Text(row.productName, style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold, maxLines = 2)
            Text(dateStr, style = MaterialTheme.typography.labelSmall,
                color = Color.Gray, fontSize = 9.sp)
        }
        Text(row.type, style = MaterialTheme.typography.labelSmall, modifier = Modifier.weight(1.2f),
            fontSize = 10.sp, textAlign = TextAlign.Center)
        Text("%.1f ${row.unit}".format(row.quantity), style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.weight(0.8f), fontSize = 9.sp, textAlign = TextAlign.Center)
        Text("₱%.0f".format(row.unitCostPhp), style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.weight(1.2f), fontSize = 10.sp, textAlign = TextAlign.Center)
        Text("₱%.0f".format(row.totalPhp), fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.weight(1.2f), fontSize = 10.sp, textAlign = TextAlign.Center)
        Text(
            if (row.govtApproved) "✅" else "❌",
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.Center,
            fontSize  = 12.sp
        )
    }
    HorizontalDivider(thickness = 0.5.dp, color = Color.Gray.copy(alpha = 0.15f))
}

// ── Compliance checkboxes ─────────────────────────────────────────────────────

@Composable
private fun CheckboxRow(label: String, modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .size(14.dp)
                .border(1.5.dp, Color.Gray.copy(alpha = 0.6f), RoundedCornerShape(2.dp))
        )
        Spacer(Modifier.width(6.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, fontSize = 10.sp)
    }
}

// ── Empty state ────────────────────────────────────────────────────────────────

@Composable
private fun EmptyResiboState() {
    Column(
        modifier             = Modifier.fillMaxWidth().padding(vertical = 48.dp),
        horizontalAlignment  = Alignment.CenterHorizontally,
        verticalArrangement  = Arrangement.spacedBy(10.dp)
    ) {
        Text("🧾", style = MaterialTheme.typography.displaySmall)
        Text("No Resibo Yet", style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Text(
            "Add a crop, then log a Fertilizer or Pesticide activity.\nYour Digital Resibo will appear here automatically.",
            style     = MaterialTheme.typography.bodyMedium,
            color     = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            textAlign = TextAlign.Center,
            modifier  = Modifier.padding(horizontal = 32.dp)
        )
    }
}
