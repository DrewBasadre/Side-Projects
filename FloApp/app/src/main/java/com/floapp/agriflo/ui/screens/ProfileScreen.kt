package com.floapp.agriflo.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.floapp.agriflo.ui.theme.Brand
import com.floapp.agriflo.ui.theme.BrandHeader
import com.floapp.agriflo.ui.viewmodel.FarmerStats
import com.floapp.agriflo.ui.viewmodel.ProfileViewModel

// ── Profile data uses ProfileViewModel properties now ──

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onBack: () -> Unit,
    onOpenSettings: () -> Unit,
    onNavigateToOnboarding: () -> Unit,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val stats by viewModel.stats.collectAsStateWithLifecycle()
    var showResetDialog by remember { mutableStateOf(false) }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Start Anew?") },
            text = { Text("Adding a new profile will definitively remove all saved crops, receipts, and settings to start the app entirely anew. This cannot be undone.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetDialog = false
                        viewModel.clearAllData {
                            onNavigateToOnboarding()
                        }
                    }
                ) {
                    Text("Confirm", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    Scaffold(
        containerColor = Brand.OffWhite,
        topBar = {
            BrandHeader(
                title = "Farmer Profile",
                subtitle = "${viewModel.farmerName} · ${viewModel.farmerLocation.substringBefore(",")}",
                showBackButton = true,
                onBack = onBack,
                leadingIcon = Icons.Filled.Person
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier        = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding  = PaddingValues(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {

            // ── Profile header ──────────────────────────────────────────────
            item { ProfileHeader(
                initials = viewModel.farmerInitials,
                name = viewModel.farmerName,
                location = viewModel.farmerLocation
            ) }

            // ── Stats row ───────────────────────────────────────────────────
            item {
                StatsRow(
                    stats   = stats,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp)
                )
            }

            // ── Section divider ─────────────────────────────────────────────
            item {
                Text(
                    "Account",
                    style    = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color    = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f),
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
                )
            }

            // ── List items ──────────────────────────────────────────────────
            item {
                ProfileListItem(
                    icon    = Icons.Filled.Landscape,
                    label   = "Farm Details & Soil Type",
                    sublabel = "View your registered land and soil data",
                    tint    = MaterialTheme.colorScheme.primary,
                    onClick = { /* TODO: navigate to LandData screen */ }
                )
            }
            item {
                ProfileListItem(
                    icon    = Icons.Filled.PictureAsPdf,
                    label   = "Export Data for Insurance (PDF)",
                    sublabel = "Generate a DA-ready report of all your receipts",
                    tint    = MaterialTheme.colorScheme.tertiary,
                    onClick = { /* TODO: navigate to DigitalResibo export */ }
                )
            }
            item {
                ProfileListItem(
                    icon    = Icons.Filled.Settings,
                    label   = "App Settings",
                    sublabel = "Language, notifications, and preferences",
                    tint    = MaterialTheme.colorScheme.secondary,
                    onClick = onOpenSettings
                )
            }

            // ── Section divider ─────────────────────────────────────────────
            item {
                Text(
                    "About",
                    style    = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color    = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f),
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
                )
            }
            item {
                ProfileListItem(
                    icon    = Icons.Filled.Info,
                    label   = "About Ani.PH",
                    sublabel = "Version 1.4.0 · Powered by BSWM & Open-Meteo",
                    tint    = MaterialTheme.colorScheme.outline,
                    onClick = {}
                )
            }

            // ── Section divider ─────────────────────────────────────────────
            item {
                Text(
                    "Danger Zone",
                    style    = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color    = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
                )
            }
            item {
                ProfileListItem(
                    icon    = Icons.Filled.PersonAdd,
                    label   = "Add New Profile / Start Anew",
                    sublabel = "Clears all farm data to switch to a new user",
                    tint    = MaterialTheme.colorScheme.error,
                    onClick = { showResetDialog = true }
                )
            }
        }
    }
}

// ── Profile header ─────────────────────────────────────────────────────────────

@Composable
private fun ProfileHeader(
    initials: String,
    name: String,
    location: String
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    listOf(
                        MaterialTheme.colorScheme.primaryContainer,
                        MaterialTheme.colorScheme.surface
                    )
                )
            )
            .padding(horizontal = 24.dp, vertical = 28.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {

            // Circular avatar with initials
            Box(
                modifier = Modifier
                    .size(88.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            listOf(
                                MaterialTheme.colorScheme.primary,
                                MaterialTheme.colorScheme.tertiary
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text  = initials,
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(14.dp))

            // Farmer name
            Text(
                text       = name,
                style      = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(4.dp))

            // Location row
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Filled.LocationOn,
                    contentDescription = null,
                    tint     = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(Modifier.width(3.dp))
                Text(
                    location,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
            }

            Spacer(Modifier.height(14.dp))

            // Badges row
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AssistChip(
                    onClick = {},
                    label   = { Text("✅  Verified Farmer", style = MaterialTheme.typography.labelMedium) },
                    colors  = AssistChipDefaults.assistChipColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                )
                AssistChip(
                    onClick = {},
                    label   = { Text("🌿  PhilGAP Ready", style = MaterialTheme.typography.labelMedium) },
                    colors  = AssistChipDefaults.assistChipColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer
                    )
                )
            }
        }
    }
}

// ── Stats row ─────────────────────────────────────────────────────────────────

@Composable
private fun StatsRow(stats: FarmerStats, modifier: Modifier = Modifier) {
    Row(
        modifier            = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        StatCard(
            emoji    = "🌾",
            value    = "${stats.activeCrops}",
            label    = "Active Crops",
            modifier = Modifier.weight(1f)
        )
        StatCard(
            emoji    = "📐",
            value    = String.format("%.1f", stats.totalLandHa),
            label    = "Hectares",
            modifier = Modifier.weight(1f)
        )
        StatCard(
            emoji    = "📋",
            value    = "${stats.totalLogs}",
            label    = "Logs",
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun StatCard(emoji: String, value: String, label: String, modifier: Modifier = Modifier) {
    ElevatedCard(
        modifier  = modifier,
        shape     = RoundedCornerShape(14.dp),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(emoji, fontSize = 22.sp)
            Text(
                value,
                style      = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color      = MaterialTheme.colorScheme.primary
            )
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
        }
    }
}

// ── List item ──────────────────────────────────────────────────────────────────

@Composable
private fun ProfileListItem(
    icon: ImageVector,
    label: String,
    sublabel: String,
    tint: Color,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color   = Color.Transparent
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icon bubble
            Box(
                Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(tint.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
            }

            Spacer(Modifier.width(14.dp))

            Column(Modifier.weight(1f)) {
                Text(label, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                Text(
                    sublabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }

            Icon(
                Icons.AutoMirrored.Filled.ArrowForwardIos,
                contentDescription = null,
                tint     = MaterialTheme.colorScheme.outline,
                modifier = Modifier.size(14.dp)
            )
        }
        HorizontalDivider(
            modifier    = Modifier.padding(start = 74.dp),
            thickness   = 0.5.dp,
            color       = MaterialTheme.colorScheme.outlineVariant
        )
    }
}
