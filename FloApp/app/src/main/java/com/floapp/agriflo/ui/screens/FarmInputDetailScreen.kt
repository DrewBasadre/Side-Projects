package com.floapp.agriflo.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.floapp.agriflo.ui.theme.*
import com.floapp.agriflo.ui.viewmodel.FarmInputDetailViewModel

private val UNIT_OPTIONS = listOf("bags", "kg", "L", "g", "mL", "sacks")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FarmInputDetailScreen(
    cropId: String,
    logId: String,
    isFertilizer: Boolean,  // true = Fertilizer, false = Pesticide
    onBack: () -> Unit,
    viewModel: FarmInputDetailViewModel = hiltViewModel()
) {
    val saved by viewModel.saved.collectAsStateWithLifecycle()

    // Form state
    var productName by remember { mutableStateOf("") }
    var productType by remember { mutableStateOf("") }
    var quantityText by remember { mutableStateOf("") }
    var selectedUnit by remember { mutableStateOf(UNIT_OPTIONS[0]) }
    var unitExpanded by remember { mutableStateOf(false) }
    var unitCostText by remember { mutableStateOf("") }
    var govtApproved by remember { mutableStateOf(false) }
    var remarks by remember { mutableStateOf("") }

    // Navigate back after save
    LaunchedEffect(saved) {
        if (saved) {
            viewModel.resetSaved()
            onBack()
        }
    }

    val inputLabel = if (isFertilizer) "Fertilizer" else "Pesticide"
    val inputEmoji = if (isFertilizer) "🌱" else "🧪"

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(inputEmoji, style = MaterialTheme.typography.headlineSmall)
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(
                                "$inputLabel Details",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "This will appear in your Digital Resibo",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // ── AGRI.PH header banner ─────────────────────────────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.horizontalGradient(listOf(FloGreen700, FloGreen500))
                    )
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.Grass,
                        contentDescription = null,
                        tint = FloWhite,
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            "Farm Input Record",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = FloWhite
                        )
                        Text(
                            "Fill in the details to generate your Digital Resibo",
                            style = MaterialTheme.typography.bodySmall,
                            color = FloWhite.copy(alpha = 0.85f)
                        )
                    }
                }
            }

            // ── Section: Product Info ──────────────────────────────────────────
            SectionLabel("Product Information")

            OutlinedTextField(
                value = productName,
                onValueChange = { productName = it },
                label = { Text("Product Name *") },
                placeholder = { Text(if (isFertilizer) "e.g. Urea 46-0-0, Complete 14-14-14" else "e.g. Chlorpyrifos 500 EC") },
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = { Icon(Icons.Filled.LocalFlorist, null) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )

            OutlinedTextField(
                value = productType,
                onValueChange = { productType = it },
                label = { Text(if (isFertilizer) "Fertilizer Type" else "Pesticide Type") },
                placeholder = { Text(if (isFertilizer) "e.g. Granular, Liquid, Foliar" else "e.g. Fungicide, Insecticide, Herbicide") },
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = { Icon(Icons.Filled.Category, null) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )

            // ── Section: Quantity & Cost ───────────────────────────────────────
            SectionLabel("Quantity & Cost")

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = quantityText,
                    onValueChange = { quantityText = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("Quantity *") },
                    placeholder = { Text("0.0") },
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    leadingIcon = { Icon(Icons.Filled.Scale, null) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )

                // Unit dropdown
                ExposedDropdownMenuBox(
                    expanded = unitExpanded,
                    onExpandedChange = { unitExpanded = it },
                    modifier = Modifier.weight(1f)
                ) {
                    OutlinedTextField(
                        value = selectedUnit,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Unit") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = unitExpanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    ExposedDropdownMenu(
                        expanded = unitExpanded,
                        onDismissRequest = { unitExpanded = false }
                    ) {
                        UNIT_OPTIONS.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option) },
                                onClick = {
                                    selectedUnit = option
                                    unitExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            OutlinedTextField(
                value = unitCostText,
                onValueChange = { unitCostText = it.filter { c -> c.isDigit() || c == '.' } },
                label = { Text("Unit Cost (PHP) *") },
                placeholder = { Text("0.00") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                leadingIcon = { Text("₱", modifier = Modifier.padding(start = 4.dp), fontWeight = FontWeight.Bold) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )

            // Total row
            val quantity = quantityText.toDoubleOrNull() ?: 0.0
            val unitCost = unitCostText.toDoubleOrNull() ?: 0.0
            val total = quantity * unitCost
            if (total > 0) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = FloGreen50),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        Modifier.padding(horizontal = 16.dp, vertical = 10.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Total Cost",
                            style = MaterialTheme.typography.titleSmall,
                            color = FloGreen700
                        )
                        Text(
                            "PHP %.2f".format(total),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = FloGreen700
                        )
                    }
                }
            }

            // ── Section: Compliance ───────────────────────────────────────────
            SectionLabel("Compliance")

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (govtApproved) FloGreen50 else MaterialTheme.colorScheme.surfaceVariant
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            "Government / FPA Approved",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            "Is this product registered with the Fertilizer and Pesticide Authority?",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                    Switch(
                        checked = govtApproved,
                        onCheckedChange = { govtApproved = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = FloGreen700)
                    )
                }
            }

            // ── Section: Remarks ──────────────────────────────────────────────
            SectionLabel("Remarks / Application Notes")

            OutlinedTextField(
                value = remarks,
                onValueChange = { remarks = it },
                label = { Text("Remarks (optional)") },
                placeholder = { Text("e.g. Applied at the rate of 2 bags/ha, broadcast method") },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 96.dp),
                maxLines = 5,
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(Modifier.height(8.dp))

            // ── Save button ───────────────────────────────────────────────────
            val isValid = productName.isNotBlank() && quantityText.isNotBlank() && unitCostText.isNotBlank()

            Button(
                onClick = {
                    viewModel.saveDetails(
                        logId        = logId,
                        productName  = productName.trim().ifBlank { productType.trim() }.ifBlank { inputLabel },
                        unitCostPhp  = unitCost,
                        govtApproved = govtApproved,
                        remarks      = remarks,
                        unit         = selectedUnit,
                        quantity     = quantity
                    )
                },
                enabled  = isValid,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = FloGreen700)
            ) {
                Icon(Icons.Filled.Save, null, modifier = Modifier.size(24.dp))
                Spacer(Modifier.width(8.dp))
                Text("Save Details", style = MaterialTheme.typography.titleMedium)
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text,
        style      = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.SemiBold,
        color      = MaterialTheme.colorScheme.primary,
        modifier   = Modifier.padding(top = 4.dp, bottom = 2.dp)
    )
}
