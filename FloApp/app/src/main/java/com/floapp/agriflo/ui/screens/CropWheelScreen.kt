package com.floapp.agriflo.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.floapp.agriflo.domain.model.*
import com.floapp.agriflo.domain.model.CropTask.*
import com.floapp.agriflo.ui.theme.Brand
import com.floapp.agriflo.ui.theme.BrandHeader
import com.floapp.agriflo.ui.theme.*
import com.floapp.agriflo.ui.viewmodel.CropWheelViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val CropWheelDarkGreen = Color(0xFF1B3A1F)
private val CropWheelGreen = Color(0xFF2E7D32)
private val CropWheelGreenLight = Color(0xFF388E3C)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CropWheelScreen(
    cropId: String,
    onBack: () -> Unit,
    onLogActivity: () -> Unit,
    onViewForecast: () -> Unit,
    viewModel: CropWheelViewModel = hiltViewModel()
) {
    LaunchedEffect(cropId) { viewModel.loadCrop(cropId) }
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    // Navigate back when harvest confirmed
    LaunchedEffect(state.harvestComplete) {
        if (state.harvestComplete) onBack()
    }

    // ── Early harvest warning dialog ───────────────────────────────────────────
    if (state.showEarlyHarvestWarning) {
        AlertDialog(
            onDismissRequest = { viewModel.dismissEarlyHarvestWarning() },
            icon = {
                Icon(
                    imageVector = Icons.Filled.Warning,
                    contentDescription = null,
                    tint = FloGold500
                )
            },
            title = {
                Text(
                    "Early Harvest Warning",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    "Your crop hasn't reached the optimal Harvest stage yet. Harvesting early may result in lower yield and quality.\n\nAre you sure you want to harvest now?",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.confirmHarvest() },
                    colors = ButtonDefaults.buttonColors(containerColor = FloRed500)
                ) {
                    Text("Yes, Harvest Now", color = Color.White)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { viewModel.dismissEarlyHarvestWarning() }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Calculate an example harvest date ~120 days from today
    val targetDate = remember {
        LocalDate.now().plusDays(112)
            .format(DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.ENGLISH))
    }

    Scaffold(
        containerColor = Brand.OffWhite,
        topBar = {
            BrandHeader(
                title = state.cropName,
                subtitle = "Growth & Activity Overview",
                showBackButton = true,
                onBack = onViewForecast,
                leadingIcon = Icons.Filled.Eco,
                actions = {
                    IconButton(onClick = {}) {
                        Icon(Icons.Filled.MoreVert, null, tint = Brand.White)
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
        ) {
            // ── Harvest Countdown Card ─────────────────────────────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(listOf(CropWheelGreen, CropWheelGreenLight))
                    )
                    .padding(horizontal = 20.dp, vertical = 20.dp)
            ) {
                Column {
                    Text(
                        "ESTIMATED HARVEST IN",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.8f),
                        letterSpacing = 1.sp
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            "112",
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            fontSize = 52.sp
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            "days",
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color.White.copy(alpha = 0.9f),
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        Spacer(Modifier.width(16.dp))
                        Text(
                            "08",
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            fontSize = 52.sp
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            "hrs",
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color.White.copy(alpha = 0.9f),
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }
                    Text(
                        "Target Date: $targetDate",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.7f)
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                // ── Growth Timeline Card ───────────────────────────────────────
                state.cropStage?.let { stage ->
                    GrowthTimelineCard(stage = stage)

                    // ── Alerts ─────────────────────────────────────────────────
                    stage.alerts.forEach { alert ->
                        AlertChip(alert = alert)
                    }

                    // ── Recommended Actions ───────────────────────────
                    if (stage.recommendedActions.isNotEmpty()) {
                        RecommendedTasksCard(
                            actions = stage.recommendedActions,
                            completedTasks = state.crop?.completedRecommendedTasks ?: emptySet(),
                            onToggle = { viewModel.toggleRecommendedTask(it) }
                        )
                    }
                }

                // ── User's Custom Tasks ─────────────────────────────────────────
                CurrentTasksCard(
                    tasks = state.crop?.customTasks ?: emptyList(),
                    onAdd = { viewModel.addCustomTask(it) },
                    onToggle = { viewModel.toggleCustomTask(it) },
                    onDelete = { viewModel.deleteCustomTask(it) }
                )

                // ── Action Buttons ─────────────────────────────────────────────
                Spacer(Modifier.height(8.dp))

                Button(
                    onClick = onLogActivity,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CropWheelGreen)
                ) {
                    Icon(Icons.Filled.EditNote, null, tint = Color.White)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "Log Activity",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                OutlinedButton(
                    onClick = onViewForecast,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CropWheelGreen),
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, CropWheelGreen)
                ) {
                    Icon(Icons.Filled.Analytics, null, tint = CropWheelGreen)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "Harvest Forecast",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = CropWheelGreen
                    )
                }

                // ── Harvest Crop button ─────────────────────────────────────
                Button(
                    onClick = { viewModel.requestHarvest() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = FloRed500)
                ) {
                    Icon(Icons.Filled.Agriculture, null, tint = Color.White)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "Harvest This Crop",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

// ── Growth Timeline Card ───────────────────────────────────────────────────────

@Composable
private fun GrowthTimelineCard(stage: CropStage) {
    val stages = CropStageType.values()
    val currentIdx = stage.stageType.ordinal

    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = Color.White)
    ) {
        Column(Modifier.padding(20.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Growth Timeline",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Stage ${currentIdx + 1} of ${stages.size}",
                    style = MaterialTheme.typography.bodySmall,
                    color = CropWheelGreen,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(Modifier.height(16.dp))

            // ── Timeline dots ──────────────────────────────────────────────────
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Simple named stage labels: PREP, VEGETATIVE, REPRO, RIPENING
                val stageLabels = listOf("PREP", "VEGETATIVE", "REPRO", "RIPENING")
                val displayStages = stageLabels.take(stages.size.coerceAtMost(stageLabels.size))

                displayStages.forEachIndexed { idx, label ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(if (idx == currentIdx) 28.dp else 22.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        idx < currentIdx -> CropWheelGreen
                                        idx == currentIdx -> FloGold500
                                        else -> Color(0xFFE0E0E0)
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (idx < currentIdx) {
                                Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(14.dp))
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            label,
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 9.sp,
                            color = if (idx <= currentIdx) FloGray700 else FloGray400,
                            textAlign = TextAlign.Center
                        )
                    }

                    if (idx < displayStages.lastIndex) {
                        Box(
                            modifier = Modifier
                                .weight(0.3f)
                                .height(2.dp)
                                .background(
                                    if (idx < currentIdx) CropWheelGreen else Color(0xFFE0E0E0)
                                )
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            Text(
                "${stage.daysRemainingInStage} days remaining in this stage",
                style = MaterialTheme.typography.bodySmall,
                color = FloGray400
            )
        }
    }
}

// ── Recommended Tasks Card ───────────────────────────────────────────────────

@Composable
private fun RecommendedTasksCard(
    actions: List<String>,
    completedTasks: Set<String>,
    onToggle: (String) -> Unit
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = Color.White)
    ) {
        Column(Modifier.padding(20.dp)) {
            Text(
                "Recommended Tasks",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(12.dp))
            actions.forEachIndexed { idx, action ->
                val isChecked = completedTasks.contains(action)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onToggle(action) }
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(
                                if (isChecked) CropWheelGreen else Color(0xFFF5F5F5)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isChecked) {
                            Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(16.dp))
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Text(
                        action,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isChecked) FloGray400 else FloGray900,
                        textDecoration = if (isChecked)
                            androidx.compose.ui.text.style.TextDecoration.LineThrough
                        else null,
                        modifier = Modifier.weight(1f)
                    )
                }
                if (idx < actions.lastIndex) {
                    HorizontalDivider(color = Color(0xFFF0F0F0))
                }
            }
        }
    }
}

// ── Custom Current Tasks Card ────────────────────────────────────────────────

@Composable
private fun CurrentTasksCard(
    tasks: List<CropTask>,
    onAdd: (String) -> Unit,
    onToggle: (String) -> Unit,
    onDelete: (String) -> Unit
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = Color.White)
    ) {
        Column(Modifier.padding(20.dp)) {
            Text(
                "Current Tasks",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "Add your personal notes or checklist here",
                style = MaterialTheme.typography.bodySmall,
                color = FloGray400
            )
            Spacer(Modifier.height(12.dp))

            if (tasks.isEmpty()) {
                Text(
                    "No current tasks added.",
                    style = MaterialTheme.typography.bodyMedium,
                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                    color = FloGray400,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            } else {
                tasks.forEach { task ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .clickable { onToggle(task.id) }
                                .padding(end = 12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(
                                        if (task.isCompleted) CropWheelGreen else Color(0xFFF5F5F5)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (task.isCompleted) {
                                    Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(16.dp))
                                }
                            }
                        }

                        Text(
                            task.text,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (task.isCompleted) FloGray400 else FloGray900,
                            textDecoration = if (task.isCompleted)
                                androidx.compose.ui.text.style.TextDecoration.LineThrough
                            else null,
                            modifier = Modifier.weight(1f)
                        )

                        IconButton(onClick = { onDelete(task.id) }) {
                            Icon(Icons.Filled.Delete, null, tint = FloGray400, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Add new task input
            var newTaskText by remember { mutableStateOf("") }
            OutlinedTextField(
                value = newTaskText,
                onValueChange = { newTaskText = it },
                placeholder = { Text("Add new task...", style = MaterialTheme.typography.bodyMedium, color = FloGray400) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(
                    onDone = {
                        if (newTaskText.isNotBlank()) {
                            onAdd(newTaskText)
                            newTaskText = ""
                        }
                    }
                ),
                trailingIcon = {
                    IconButton(
                        onClick = {
                            if (newTaskText.isNotBlank()) {
                                onAdd(newTaskText)
                                newTaskText = ""
                            }
                        }
                    ) {
                        Icon(Icons.Filled.Add, "Add Task", tint = CropWheelGreen)
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CropWheelGreen,
                    unfocusedBorderColor = Color(0xFFE0E0E0)
                )
            )
        }
    }
}

// ── Alert chip ─────────────────────────────────────────────────────────────────

@Composable
private fun AlertChip(alert: CropAlert) {
    val (bgColor, borderColor, textColor) = when (alert.urgency) {
        AlertUrgency.HIGH -> Triple(FloRed100, FloRed500, FloRed500)
        AlertUrgency.MEDIUM -> Triple(FloGold100, FloGold500, FloGold700)
        AlertUrgency.LOW -> Triple(FloGreen50, CropWheelGreen, CropWheelGreen)
    }
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = bgColor,
        border = androidx.compose.foundation.BorderStroke(1.dp, borderColor.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Warning, null, tint = textColor, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(10.dp))
            Text(alert.message, style = MaterialTheme.typography.bodyMedium, color = textColor)
        }
    }
}
