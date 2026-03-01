package com.floapp.agriflo.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.floapp.agriflo.R
import com.floapp.agriflo.domain.model.CropType
import com.floapp.agriflo.ui.theme.*
import com.floapp.agriflo.ui.viewmodel.AddCropViewModel
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddCropScreen(
    onCropCreated: () -> Unit,
    onBack: () -> Unit = {},
    viewModel: AddCropViewModel = hiltViewModel()
) {
    var currentStep by remember { mutableIntStateOf(1) }
    val totalSteps = 5
    
    val cropType by viewModel.cropType.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = Color(0xFFF2F4F0),
        topBar = {
            Column {
                // Dark green branded header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFF1B3A1F), Color(0xFF2E7D32))
                            )
                        )
                        .statusBarsPadding()
                        .padding(horizontal = 4.dp, vertical = 4.dp)
                ) {
                    TopAppBar(
                        title = {
                            Text(
                                "Add New Crop",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        },
                        navigationIcon = {
                            IconButton(onClick = {
                                if (currentStep > 1) currentStep -= 1 else onBack()
                            }) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Go back", tint = Color.White)
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
                    )
                }
                // Progress indicator row (green lines)
                Row(
                    Modifier
                        .fillMaxWidth()
                        .background(Color.White)
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    repeat(totalSteps) { step ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(
                                    if (step < currentStep) Color(0xFF2E7D32)
                                    else Color(0xFFE0E0E0)
                                )
                        )
                    }
                }
            }
        },
        bottomBar = {
            BottomNavigationBar(
                currentStep = currentStep,
                totalSteps = totalSteps,
                isLoading = isLoading,
                onNext = { currentStep += 1 },
                onSave = { viewModel.saveCrop(onCropCreated) }
            )
        }
    ) { paddingValues ->
        StepContent(
            step = currentStep,
            viewModel = viewModel,
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
        )
    }
}

@Composable
private fun BottomNavigationBar(
    currentStep: Int,
    totalSteps: Int,
    isLoading: Boolean,
    onNext: () -> Unit,
    onSave: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 8.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            if (currentStep < totalSteps) {
                Button(
                    onClick = onNext,
                    modifier = Modifier.height(56.dp).fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Next", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.width(8.dp))
                    Icon(Icons.Filled.ArrowForward, contentDescription = null)
                }
            } else {
                Button(
                    onClick = onSave,
                    modifier = Modifier.height(56.dp).fillMaxWidth(),
                    enabled = !isLoading,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), color = MaterialTheme.colorScheme.onPrimary)
                    } else {
                        Icon(Icons.Filled.Agriculture, null)
                        Spacer(Modifier.width(8.dp))
                        Text("Save Crop", style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        }
    }
}

@Composable
private fun StepContent(
    step: Int,
    viewModel: AddCropViewModel,
    modifier: Modifier = Modifier
) {
    val transitionSpec = slideInHorizontally(
        initialOffsetX = { it },
        animationSpec = tween(300)
    ) togetherWith slideOutHorizontally(
        targetOffsetX = { -it },
        animationSpec = tween(300)
    )

    AnimatedContent(
        targetState = step,
        transitionSpec = { transitionSpec },
        label = "step_animation",
        modifier = modifier
    ) { targetStep ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            when (targetStep) {
                1 -> StepOne(viewModel)
                2 -> StepTwo(viewModel)
                3 -> StepThree(viewModel)
                4 -> StepFourSeedDetails(viewModel)
                5 -> StepFiveLandPrep(viewModel)
            }
        }
    }
}

@Composable
private fun StepOne(viewModel: AddCropViewModel) {
    val selectedCropType by viewModel.cropType.collectAsStateWithLifecycle()
    val cropName by viewModel.cropName.collectAsStateWithLifecycle()
    val customCropType by viewModel.customCropType.collectAsStateWithLifecycle()

    Text("What type of crop are you planting?", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
    
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier.heightIn(max = 300.dp).fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(CropType.values()) { type ->
            val isSelected = selectedCropType == type
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { viewModel.setCropType(type) }
                    .border(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                        shape = RoundedCornerShape(16.dp)
                    ),
                colors = CardDefaults.cardColors(
                    containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                )
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val iconResOrVector = getCropTypeIcon(type)
                    if (iconResOrVector is Int) {
                        Icon(
                            painter = painterResource(id = iconResOrVector),
                            contentDescription = type.displayName,
                            tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(48.dp)
                        )
                    } else if (iconResOrVector is ImageVector) {
                        Icon(
                            imageVector = iconResOrVector,
                            contentDescription = type.displayName,
                            tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(48.dp)
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        type.displayName,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        textAlign = TextAlign.Center,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }

    if (selectedCropType == CropType.OTHER) {
        OutlinedTextField(
            value = customCropType,
            onValueChange = viewModel::setCustomCropType,
            label = { Text("Describe Other Crop") },
            placeholder = { Text("e.g. Onion, Tomato") },
            modifier = Modifier.fillMaxWidth(),
            textStyle = MaterialTheme.typography.bodyLarge
        )
    }

    Spacer(Modifier.height(8.dp))
    Text("Give this crop planting a name", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    OutlinedTextField(
        value = cropName,
        onValueChange = viewModel::setCropName,
        label = { Text("Crop Name") },
        placeholder = { Text("e.g. Field A Palay") },
        modifier = Modifier.fillMaxWidth(),
        textStyle = MaterialTheme.typography.bodyLarge
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StepTwo(viewModel: AddCropViewModel) {
    val selectedCropType by viewModel.cropType.collectAsStateWithLifecycle()
    val variety by viewModel.variety.collectAsStateWithLifecycle()
    val customVariety by viewModel.customVariety.collectAsStateWithLifecycle()
    var expanded by remember { mutableStateOf(false) }

    val commonVarieties = getCommonVarietiesFor(selectedCropType)

    Text("What is the variety?", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
    Text("Select from the list or choose 'Others' to type your own.", color = MaterialTheme.colorScheme.onSurfaceVariant)

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it }
    ) {
        OutlinedTextField(
            value = variety,
            onValueChange = {},
            readOnly = true,
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier.fillMaxWidth().menuAnchor(),
            label = { Text("Variety") },
            textStyle = MaterialTheme.typography.bodyLarge
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            commonVarieties.forEach { v ->
                DropdownMenuItem(
                    text = { Text(v, style = MaterialTheme.typography.bodyLarge) },
                    onClick = { viewModel.setVariety(v); expanded = false }
                )
            }
            DropdownMenuItem(
                text = { Text("Others", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold) },
                onClick = { viewModel.setVariety("Others"); expanded = false }
            )
        }
    }

    if (variety == "Others") {
        OutlinedTextField(
            value = customVariety,
            onValueChange = viewModel::setCustomVariety,
            label = { Text("Custom Variety Name") },
            placeholder = { Text("e.g. RC 216") },
            modifier = Modifier.fillMaxWidth(),
            textStyle = MaterialTheme.typography.bodyLarge
        )
    }
}

@Composable
private fun StepThree(viewModel: AddCropViewModel) {
    val landArea by viewModel.landAreaHa.collectAsStateWithLifecycle()
    val plantingDate by viewModel.plantingDate.collectAsStateWithLifecycle()

    Text("Planting Details", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
    
    OutlinedTextField(
        value = landArea,
        onValueChange = { viewModel.setLandAreaHa(it.filter { c -> c.isDigit() || c == '.' }) },
        label = { Text("Land Area (ha)") },
        placeholder = { Text("e.g. 0.5") },
        suffix = { Text("ha") },
        modifier = Modifier.fillMaxWidth(),
        textStyle = MaterialTheme.typography.bodyLarge
    )

    Spacer(Modifier.height(16.dp))
    Text("When is the planting date?", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    PlantingDateField(
        date = plantingDate,
        onDateSelected = viewModel::setPlantingDate
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StepFourSeedDetails(viewModel: AddCropViewModel) {
    val seedAmount by viewModel.seedAmount.collectAsStateWithLifecycle()
    val seedUnit by viewModel.seedUnit.collectAsStateWithLifecycle()
    val seedCostPerUnit by viewModel.seedCostPerUnit.collectAsStateWithLifecycle()
    var expanded by remember { mutableStateOf(false) }

    val units = listOf("kg", "bags", "sacks", "grams", "pieces")

    Text("Seed Details & Cost", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
    Text("Knowing your seed input cost helps us predict your net profit accurately.", color = MaterialTheme.colorScheme.onSurfaceVariant)
    
    Spacer(Modifier.height(16.dp))

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(
            value = seedAmount,
            onValueChange = { viewModel.setSeedAmount(it.filter { c -> c.isDigit() || c == '.' }) },
            label = { Text("Amount") },
            placeholder = { Text("e.g. 2") },
            modifier = Modifier.weight(1.5f),
            textStyle = MaterialTheme.typography.bodyLarge
        )

        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = it },
            modifier = Modifier.weight(1f)
        ) {
            OutlinedTextField(
                value = seedUnit,
                onValueChange = {},
                readOnly = true,
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                modifier = Modifier.fillMaxWidth().menuAnchor(),
                label = { Text("Unit") },
                textStyle = MaterialTheme.typography.bodyLarge
            )
            ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                units.forEach { u ->
                    DropdownMenuItem(
                        text = { Text(u) },
                        onClick = { viewModel.setSeedUnit(u); expanded = false }
                    )
                }
            }
        }
    }

    Spacer(Modifier.height(16.dp))

    OutlinedTextField(
        value = seedCostPerUnit,
        onValueChange = { viewModel.setSeedCostPerUnit(it.filter { c -> c.isDigit() || c == '.' }) },
        label = { Text("Cost per $seedUnit (PHP)") },
        placeholder = { Text("e.g. 1500") },
        leadingIcon = { Text("₱", modifier = Modifier.padding(start = 12.dp, end = 4.dp), style = MaterialTheme.typography.titleMedium) },
        modifier = Modifier.fillMaxWidth(),
        textStyle = MaterialTheme.typography.bodyLarge
    )
}

@Composable
private fun StepFiveLandPrep(viewModel: AddCropViewModel) {
    val landPrepared by viewModel.landPrepared.collectAsStateWithLifecycle()

    Text("Land Preparation", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
    Text("Have you already prepared the land for this crop? If yes, we will skip the Land Preparation stage in the Crop Wheel.",
        color = MaterialTheme.colorScheme.onSurfaceVariant)
        
    Spacer(Modifier.height(16.dp))

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        SelectionCard(
            text = "Yes, already prepared",
            icon = Icons.Filled.CheckCircle,
            isSelected = landPrepared == true,
            onClick = { viewModel.setLandPrepared(true) },
            modifier = Modifier.weight(1f)
        )
        SelectionCard(
            text = "No, not yet",
            icon = Icons.Filled.HourglassEmpty,
            isSelected = landPrepared == false,
            onClick = { viewModel.setLandPrepared(false) },
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun SelectionCard(text: String, icon: ImageVector, isSelected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(16.dp)
            ),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(48.dp)
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                textAlign = TextAlign.Center,
                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

private fun getCropTypeIcon(type: CropType): Any = when (type) {
    CropType.RICE -> R.drawable.ic_rice
    CropType.CORN -> R.drawable.ic_corn
    CropType.VEGETABLE -> R.drawable.ic_vegetable
    CropType.FRUIT -> R.drawable.ic_fruit
    CropType.SUGARCANE -> R.drawable.ic_sugarcane
    CropType.CASSAVA -> R.drawable.ic_cassava
    CropType.OTHER -> Icons.Filled.MoreHoriz
}

private fun getCommonVarietiesFor(type: CropType): List<String> = when (type) {
    CropType.RICE -> listOf("NSIC Rc222 (Tubigan 18)", "NSIC Rc216 (Tubigan 17)", "PSB Rc18 (Ala)", "NSIC Rc160 (Tubigan 14)")
    CropType.CORN -> listOf("Pioneer 30G01", "DK 6919", "Dekalb 8282", "NK 6124")
    CropType.VEGETABLE -> listOf("Ampalaya (Galaxy)", "Talong (Morena)", "Sitaw (Sandigan)", "Okra (Smooth Green)")
    CropType.FRUIT -> listOf("Mango (Carabao)", "Banana (Lakatan)", "Banana (Cavendish)")
    CropType.SUGARCANE -> listOf("VMC 84-524", "Phil 99-1793", "Phil 2000-07")
    CropType.CASSAVA -> listOf("KU 50", "Rayong 72", "Lakan 1")
    CropType.OTHER -> emptyList()
}

// ── PlantingDateField ──────────────────────────────────────────────────────────
private val DISPLAY_FORMATTER = DateTimeFormatter.ofPattern("MMM dd, yyyy", Locale.getDefault())

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlantingDateField(
    date: LocalDate,
    onDateSelected: (LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    var showDialog by remember { mutableStateOf(false) }

    OutlinedTextField(
        value          = date.format(DISPLAY_FORMATTER),
        onValueChange  = {},
        readOnly       = true,
        label          = { Text("Planting Date") },
        leadingIcon    = { Icon(Icons.Filled.DateRange, contentDescription = null) },
        trailingIcon   = {
            IconButton(onClick = { showDialog = true }) {
                Icon(
                    imageVector        = Icons.Filled.CalendarMonth,
                    contentDescription = "Pick a date",
                    tint               = MaterialTheme.colorScheme.primary
                )
            }
        },
        modifier       = modifier.fillMaxWidth(),
        textStyle      = MaterialTheme.typography.bodyLarge,
        colors         = OutlinedTextFieldDefaults.colors(
            focusedBorderColor   = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
        )
    )

    if (showDialog) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = date
                .atStartOfDay(ZoneOffset.UTC)
                .toInstant()
                .toEpochMilli()
        )

        DatePickerDialog(
            onDismissRequest = { showDialog = false },
            confirmButton = {
                TextButton(onClick = {
                    val millis = datePickerState.selectedDateMillis
                    if (millis != null) {
                        val selected = Instant
                            .ofEpochMilli(millis)
                            .atZone(ZoneOffset.UTC)
                            .toLocalDate()
                        onDateSelected(selected)
                    }
                    showDialog = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(
                state  = datePickerState,
                title  = {
                    Text("Select Planting Date",
                        modifier = Modifier.padding(start = 24.dp, top = 16.dp),
                        style    = MaterialTheme.typography.labelLarge)
                },
                headline = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        val preview = Instant.ofEpochMilli(millis)
                            .atZone(ZoneOffset.UTC)
                            .toLocalDate()
                            .format(DISPLAY_FORMATTER)
                        Text(preview,
                            modifier = Modifier.padding(start = 24.dp, bottom = 12.dp),
                            style    = MaterialTheme.typography.headlineMedium)
                    }
                },
                showModeToggle = true
            )
        }
    }
}
