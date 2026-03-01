package com.floapp.agriflo.ui.screens

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.ui.platform.LocalContext
import com.floapp.agriflo.R
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.floapp.agriflo.domain.model.Crop
import com.floapp.agriflo.ui.theme.Brand
import com.floapp.agriflo.ui.theme.BrandHeader
import com.floapp.agriflo.ui.theme.*
import com.floapp.agriflo.ui.viewmodel.HomeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onCropSelected: (String) -> Unit,
    onAddCrop: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenProfile: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val crops by viewModel.crops.collectAsStateWithLifecycle()
    val harvestedCrops by viewModel.harvestedCrops.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val language = com.floapp.agriflo.ui.theme.LocalLanguage.current
    val str = language.strings()
    var harvestedSectionExpanded by remember { mutableStateOf(false) }

    // Ensure system back finishes the activity when pressed on the root Home screen
    val activity = LocalContext.current as? Activity
    BackHandler {
        activity?.finish()
    }

    Scaffold(
        containerColor = Brand.OffWhite,
        topBar = {
            BrandHeader(
                title = "My Crops",
                leadingIconEmoji = "🌾",
                showAvatar = true,
                avatarText = "EB",
                onAvatarClick = onOpenProfile
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddCrop,
                containerColor = Brand.LightGreen,
                contentColor = Brand.White,
                shape = CircleShape,
                modifier = Modifier.size(60.dp)
            ) {
                Icon(Icons.Filled.Add, null, modifier = Modifier.size(28.dp))
            }
        }
    ) { paddingValues ->
        when {
            isLoading -> {
                Box(
                    Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Brand.LightGreen)
                }
            }

            crops.isEmpty() -> {
                EmptyCropsPlaceholder(
                    modifier = Modifier.padding(paddingValues),
                    onAddCrop = onAddCrop
                )
            }

            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentPadding = PaddingValues(
                        start = 16.dp, end = 16.dp, top = 16.dp, bottom = 100.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // ── Hero stats card ────────────────────────────────────────
                    item {
                        HeroStatsCard(cropCount = crops.size)
                    }

                    // ── Welcome greeting ───────────────────────────────────────
                    item {
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = Color.White,
                            shadowElevation = 1.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Welcome to Agri.PH 🌿", style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }

                    // ── Label ─────────────────────────────────────────────────
                    item {
                        Text(
                            "Your Active Crops",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = FloGray900,
                            modifier = Modifier.padding(top = 4.dp, bottom = 4.dp)
                        )
                    }

                    // ── Crop list ──────────────────────────────────────────────
                    items(crops) { crop ->
                        CropCard(crop = crop, onClick = { onCropSelected(crop.id) })
                    }

                    // ── Harvested Crops Section ────────────────────────────────
                    if (harvestedCrops.isNotEmpty()) {
                        item {
                            Spacer(Modifier.height(8.dp))
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { harvestedSectionExpanded = !harvestedSectionExpanded },
                                shape = RoundedCornerShape(12.dp),
                                color = FloGold100
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("🏆", style = MaterialTheme.typography.titleMedium)
                                        Spacer(Modifier.width(8.dp))
                                        Column {
                                            Text(
                                                "Harvested Crops",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = FloGold700
                                            )
                                            Text(
                                                "${harvestedCrops.size} crop(s) completed",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = FloGold700.copy(alpha = 0.8f)
                                            )
                                        }
                                    }
                                    Icon(
                                        imageVector = if (harvestedSectionExpanded)
                                            Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                        contentDescription = null,
                                        tint = FloGold700
                                    )
                                }
                            }
                        }
                        if (harvestedSectionExpanded) {
                            items(harvestedCrops) { crop ->
                                HarvestedCropCard(crop = crop)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ── Harvested Crop Card ────────────────────────────────────────────────────────

@Composable
private fun HarvestedCropCard(crop: Crop) {
    val harvestedDate = crop.harvestedAt?.let {
        java.text.SimpleDateFormat("MMM dd, yyyy", java.util.Locale.getDefault()).format(java.util.Date(it))
    } ?: "Unknown date"

    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 1.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = FloGold100)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(FloGold500),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "🌾",
                    style = MaterialTheme.typography.headlineSmall
                )
            }
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = crop.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = FloGray900
                )
                Text(
                    text = crop.variety,
                    style = MaterialTheme.typography.bodyMedium,
                    color = FloGray400
                )
                Spacer(Modifier.height(4.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = FloGold200
                ) {
                    Text(
                        text = "Harvested $harvestedDate",
                        style = MaterialTheme.typography.labelSmall,
                        color = FloGold700,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            Icon(
                Icons.Filled.CheckCircle,
                contentDescription = "Harvested",
                tint = FloGold500,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

// ── Hero Stats Card ────────────────────────────────────────────────────────────

@Composable
private fun HeroStatsCard(cropCount: Int) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(Brand.DarkGreen, Color(0xFF2E7D32))
                )
            )
            .padding(20.dp)
    ) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = cropCount.toString(),
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
                Text(
                    text = "ACTIVE CROPS",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White.copy(alpha = 0.8f),
                    letterSpacing = 1.5.sp
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "31°",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "Clear Sky",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.8f)
                )
            }
        }
    }
}

// ── Empty state ────────────────────────────────────────────────────────────────

@Composable
private fun EmptyCropsPlaceholder(
    modifier: Modifier = Modifier,
    onAddCrop: () -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Big circle with + icon
        Box(
            modifier = Modifier
                .size(100.dp)
                .clip(CircleShape)
                .background(FloGreen50),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(Color.Transparent),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Filled.Add,
                    contentDescription = null,
                    tint = Brand.LightGreen,
                    modifier = Modifier.size(48.dp)
                )
                // Draw circular border
                Surface(
                    modifier = Modifier.size(72.dp),
                    shape = CircleShape,
                    color = Color.Transparent,
                    border = androidx.compose.foundation.BorderStroke(2.dp, Brand.LightGreen)
                ) {}
            }
        }

        Spacer(Modifier.height(24.dp))

        Text(
            "Start your first crop",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = FloGray900
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "Track your planting progress, monitor weather conditions, and get timely alerts for harvest.",
            style = MaterialTheme.typography.bodyMedium,
            color = FloGray400,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
        Spacer(Modifier.height(32.dp))

        Button(
            onClick = onAddCrop,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(28.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Brand.LightGreen)
        ) {
            Text(
                "+ Add My First Crop",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }
}

// ── Crop Card ──────────────────────────────────────────────────────────────────

private val CropAvatarColors = listOf(
    Color(0xFF2E7D32), Color(0xFF1565C0), Color(0xFFF57F17),
    Color(0xFF6A1B9A), Color(0xFF00838F), Color(0xFFC62828)
)

@Composable
private fun CropCard(crop: Crop, onClick: () -> Unit) {
    val avatarColor = CropAvatarColors[crop.name.hashCode().and(0x7FFFFFFF) % CropAvatarColors.size]

    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Colored icon avatar
            val iconResOrVector = getCropTypeIcon(crop.cropType)
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(avatarColor),
                contentAlignment = Alignment.Center
            ) {
                if (iconResOrVector is Int) {
                    Icon(
                        painter = androidx.compose.ui.res.painterResource(id = iconResOrVector),
                        contentDescription = crop.cropType.displayName,
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                } else if (iconResOrVector is androidx.compose.ui.graphics.vector.ImageVector) {
                    Icon(
                        imageVector = iconResOrVector,
                        contentDescription = crop.cropType.displayName,
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            Spacer(Modifier.width(16.dp))

            Column(Modifier.weight(1f)) {
                Text(
                    text = crop.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = FloGray900
                )
                Text(
                    text = crop.variety,
                    style = MaterialTheme.typography.bodyMedium,
                    color = FloGray400
                )
                Spacer(Modifier.height(4.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = FloGreen50
                ) {
                    Text(
                        text = "${crop.landAreaHa} Ha",
                        style = MaterialTheme.typography.labelSmall,
                        color = Brand.LightGreen,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Icon(
                Icons.Filled.ChevronRight,
                contentDescription = null,
                tint = FloGray400,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

private fun getCropTypeIcon(type: com.floapp.agriflo.domain.model.CropType): Any = when (type) {
    com.floapp.agriflo.domain.model.CropType.RICE -> R.drawable.ic_rice
    com.floapp.agriflo.domain.model.CropType.CORN -> R.drawable.ic_corn
    com.floapp.agriflo.domain.model.CropType.VEGETABLE -> R.drawable.ic_vegetable
    com.floapp.agriflo.domain.model.CropType.FRUIT -> R.drawable.ic_fruit
    com.floapp.agriflo.domain.model.CropType.SUGARCANE -> R.drawable.ic_sugarcane
    com.floapp.agriflo.domain.model.CropType.CASSAVA -> R.drawable.ic_cassava
    com.floapp.agriflo.domain.model.CropType.OTHER -> Icons.Filled.MoreHoriz
}
