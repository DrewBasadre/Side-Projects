package com.floapp.agriflo.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.floapp.agriflo.domain.model.LogType
import com.floapp.agriflo.ui.theme.Brand
import com.floapp.agriflo.ui.theme.BrandHeader
import com.floapp.agriflo.ui.viewmodel.LoggingViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoggingScreen(
    cropId: String,
    onBack: () -> Unit,
    onNeedsDetails: (cropId: String, logId: String, isFertilizer: Boolean) -> Unit,
    viewModel: LoggingViewModel = hiltViewModel()
) {
    var selectedLogType by remember { mutableStateOf<LogType?>(null) }
    var showConfirmation by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val logResult by viewModel.logResult.collectAsStateWithLifecycle()

    LaunchedEffect(logResult) {
        val result = logResult ?: return@LaunchedEffect
        viewModel.clearLogResult()
        onNeedsDetails(cropId, result.logId, result.isFertilizer)
    }

    Scaffold(
        containerColor = Brand.OffWhite,
        topBar = {
            BrandHeader(
                title = "Log Activity",
                subtitle = "What did you do today?",
                showBackButton = true,
                onBack = onBack,
                leadingIcon = Icons.Filled.EditNote
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            Spacer(Modifier.height(4.dp))

            // Hint for fertilizer/pesticide
            if (selectedLogType == LogType.FERTILIZER || selectedLogType == LogType.PESTICIDE) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Filled.Info, null,
                            modifier = Modifier.size(18.dp),
                            tint = Brand.LightGreen
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "You'll be asked to fill in product details for the Digital Resibo.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Brand.TextSecond
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
            }

            Text(
                "Select Activity",
                style = MaterialTheme.typography.labelLarge,
                color = Brand.TextSecond,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(10.dp))

            // 2-column icon grid
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(LogType.values()) { logType ->
                    LogTypeCard(
                        logType = logType,
                        isSelected = selectedLogType == logType,
                        onClick = { selectedLogType = logType }
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            Button(
                onClick = {
                    selectedLogType?.let { logType ->
                        viewModel.logActivity(cropId, logType)
                        if (logType != LogType.FERTILIZER && logType != LogType.PESTICIDE) {
                            showConfirmation = true
                        }
                    }
                },
                enabled = selectedLogType != null,
                modifier = Modifier.fillMaxWidth().height(60.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Brand.LightGreen,
                    disabledContainerColor = Brand.Divider
                )
            ) {
                Icon(Icons.Filled.Check, null, modifier = Modifier.size(24.dp))
                Spacer(Modifier.width(10.dp))
                Text(
                    if (selectedLogType == LogType.FERTILIZER || selectedLogType == LogType.PESTICIDE)
                        "Save & Add Details" else "Save Log",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }

    if (showConfirmation) {
        AlertDialog(
            onDismissRequest = { showConfirmation = false },
            icon = {
                Icon(Icons.Filled.CheckCircle, null, tint = Brand.LightGreen, modifier = Modifier.size(48.dp))
            },
            title = {
                Text("Logged!", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(selectedLogType?.displayNameEn ?: "", style = MaterialTheme.typography.titleMedium, color = Brand.LightGreen)
                    Spacer(Modifier.height(8.dp))
                    Text("Your log has been saved.", style = MaterialTheme.typography.bodySmall, color = Brand.TextHint, textAlign = TextAlign.Center)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showConfirmation = false
                        selectedLogType = null
                        onBack()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Brand.LightGreen)
                ) { Text("Done", fontWeight = FontWeight.Bold) }
            }
        )
    }
}

@Composable
private fun LogTypeCard(logType: LogType, isSelected: Boolean, onClick: () -> Unit) {
    val icon = getLogTypeIcon(logType)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(106.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) Color(0xFFE8F5E9) else Brand.CardBg
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isSelected) 0.dp else 1.dp
        ),
        border = if (isSelected)
            androidx.compose.foundation.BorderStroke(2.dp, Brand.LightGreen)
        else
            androidx.compose.foundation.BorderStroke(1.dp, Brand.Divider)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(androidx.compose.foundation.shape.CircleShape)
                    .background(if (isSelected) Brand.NavIndicator else Color(0xFFF5F5F5)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = logType.displayNameEn,
                    modifier = Modifier.size(26.dp),
                    tint = if (isSelected) Brand.LightGreen else Brand.TextSecond
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                logType.displayNameEn,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                textAlign = TextAlign.Center,
                color = if (isSelected) Brand.LightGreen else Brand.TextPrimary
            )
        }
    }
}

private fun getLogTypeIcon(logType: LogType): ImageVector = when (logType) {
    LogType.FERTILIZER -> Icons.Filled.Grass
    LogType.PEST       -> Icons.Filled.BugReport
    LogType.RAINFALL   -> Icons.Filled.Water
    LogType.IRRIGATION -> Icons.Filled.Opacity
    LogType.HARVEST    -> Icons.Filled.Agriculture
    LogType.PESTICIDE  -> Icons.Filled.Science
    LogType.WEEDING    -> Icons.Filled.ContentCut
    LogType.OTHER      -> Icons.Filled.MoreHoriz
}
