package com.floapp.agriflo.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.floapp.agriflo.domain.model.RiskLabel
import com.floapp.agriflo.domain.model.LogType
import com.floapp.agriflo.domain.model.CropLog
import com.floapp.agriflo.ui.theme.Brand
import com.floapp.agriflo.ui.theme.BrandHeader
import com.floapp.agriflo.ui.theme.*
import com.floapp.agriflo.ui.viewmodel.HarvestForecastViewModel
import java.text.NumberFormat
import java.util.Locale
import java.text.SimpleDateFormat
import java.util.Date

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HarvestForecastScreen(
    cropId: String,
    onBack: () -> Unit,
    viewModel: HarvestForecastViewModel = hiltViewModel()
) {
    LaunchedEffect(cropId) { viewModel.loadForecast(cropId) }
    val forecast by viewModel.forecast.collectAsStateWithLifecycle()
    val logs by viewModel.logs.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val phpFormatter = NumberFormat.getCurrencyInstance(Locale("fil", "PH"))
    val dateFormatter = remember { SimpleDateFormat("MMM dd, yyyy - hh:mm a", Locale.getDefault()) }

    Scaffold(
        containerColor = Brand.OffWhite,
        topBar = {
            BrandHeader(
                title = "Harvest Forecast",
                showBackButton = true,
                onBack = onBack,
                leadingIcon = Icons.Filled.Analytics,
                actions = {
                    IconButton(onClick = { viewModel.regenerateForecast(cropId) }) {
                        Icon(Icons.Filled.Refresh, "Regenerate", tint = Brand.White)
                    }
                }
            )
        }
    ) { paddingValues ->
        if (isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        val f = forecast
        if (f == null) {
            Box(Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("📊", style = MaterialTheme.typography.headlineLarge)
                    Spacer(Modifier.height(8.dp))
                    Text("No forecast yet", style = MaterialTheme.typography.titleMedium)
                    Button(onClick = { viewModel.regenerateForecast(cropId) }) {
                        Text("Generate Forecast")
                    }
                }
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Risk badge
            val riskPair = when (f.riskLabel) {
                RiskLabel.LOW -> FloGreen200 to "🟢"
                RiskLabel.MEDIUM -> FloGold200 to "🟡"
                RiskLabel.HIGH -> FloRed100 to "🔴"
            }
            val riskColor = riskPair.first
            val riskEmoji = riskPair.second
            Card(shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = riskColor),
                modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.padding(20.dp).fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text("$riskEmoji ${f.riskLabel.displayNameEn}",
                            style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    }
                    Text("${(f.riskScore * 100).toInt()}% risk",
                        style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                }
            }

            // Financial summary
            ForecastMetricCard("🌾 Expected Yield",
                "${f.projectedYieldKg.toInt()} kg",
                "Projected Yield")
            ForecastMetricCard("💰 Expected Revenue",
                phpFormatter.format(f.projectedRevenuePhp),
                "Projected Revenue")
            ForecastMetricCard("📦 Input Cost",
                phpFormatter.format(f.projectedCostPhp),
                "Total Input Cost")
            ForecastMetricCard(
                if (f.netProfitPhp >= 0) "✅ Net Profit" else "⚠️ Net Loss",
                phpFormatter.format(f.netProfitPhp),
                "Net Profit / Loss",
                highlight = true,
                containerColor = if (f.netProfitPhp >= 0) FloGreen200 else FloRed100
            )

            // Assumptions
            ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Forecast Assumptions", style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold)
                    Divider()
                    AssumptionRow("Land Area", "${f.assumptions.landAreaHa} ha")
                    AssumptionRow("Crop Type", f.assumptions.cropType.displayName)
                    AssumptionRow("Baseline Yield", "${f.assumptions.averageYieldKgPerHa} kg/ha")
                    AssumptionRow("Farm Gate Price", phpFormatter.format(f.assumptions.farmGatePricePhpPerKg) + "/kg")
                    AssumptionRow("Seed Cost", phpFormatter.format(f.assumptions.seedCostPhp))
                    AssumptionRow("Fertilizer Cost", phpFormatter.format(f.assumptions.fertilizerCostPhp))
                    AssumptionRow("Pesticide Cost", phpFormatter.format(f.assumptions.pesticideCostPhp))
                    AssumptionRow("Weather Risk", "${(f.assumptions.weatherRiskFactor * 100).toInt()}%")
                    AssumptionRow("Fertilizer Compliance", "${(f.assumptions.fertilizerComplianceScore * 100).toInt()}%")
                }
            }
            
            // Activity Log
            Text("Activity History", style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 16.dp))
                
            if (logs.isEmpty()) {
                Text(
                    "No activities logged yet for this crop.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    modifier = Modifier.padding(bottom = 32.dp)
                )
            } else {
                logs.sortedByDescending { it.timestamp }.forEach { log ->
                    ActivityLogItem(log, dateFormatter)
                }
                Spacer(Modifier.height(32.dp))
            }
        }
    }
}

@Composable
private fun ForecastMetricCard(
    label: String, value: String, sublabel: String,
    highlight: Boolean = false,
    containerColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.surface
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(if (highlight) 4.dp else 1.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(label, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(sublabel, style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
            Spacer(Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
private fun AssumptionRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun ActivityLogItem(log: CropLog, dateFormatter: SimpleDateFormat) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = getLogTypeIcon(log.logType),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(32.dp)
            )
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(log.logType.displayNameEn, style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(2.dp))
                Text(
                    dateFormatter.format(Date(log.timestamp)),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                )
                // ── Product detail row for fertilizer/pesticide ──────────────
                if ((log.logType == LogType.FERTILIZER || log.logType == LogType.PESTICIDE) &&
                    log.productName != null) {
                    Spacer(Modifier.height(6.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                "📦 ${log.productName}",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            val qtyStr = log.quantity?.let { q ->
                                "${"%.1f".format(q)} ${log.unit ?: ""}".trim()
                            }
                            val costStr = log.unitCostPhp?.let { c ->
                                val total = (log.quantity ?: 1.0) * c
                                "₱%.0f/unit  ·  Total: ₱%.0f".format(c, total)
                            }
                            if (qtyStr != null || costStr != null) {
                                Text(
                                    listOfNotNull(qtyStr, costStr).joinToString("  ·  "),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                )
                            }
                            if (log.govtApproved == true) {
                                Text("✅ Gov't Approved",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun getLogTypeIcon(logType: LogType): ImageVector = when (logType) {
    LogType.FERTILIZER -> Icons.Filled.Grass
    LogType.PEST -> Icons.Filled.BugReport
    LogType.RAINFALL -> Icons.Filled.Water
    LogType.IRRIGATION -> Icons.Filled.Opacity
    LogType.HARVEST -> Icons.Filled.Agriculture
    LogType.PESTICIDE -> Icons.Filled.Science
    LogType.WEEDING -> Icons.Filled.ContentCut
    LogType.OTHER -> Icons.Filled.MoreHoriz
}
