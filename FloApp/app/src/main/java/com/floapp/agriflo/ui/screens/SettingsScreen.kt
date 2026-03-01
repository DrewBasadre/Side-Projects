package com.floapp.agriflo.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.floapp.agriflo.ui.theme.AppLanguage
import com.floapp.agriflo.ui.theme.Brand
import com.floapp.agriflo.ui.theme.BrandHeader
import com.floapp.agriflo.ui.theme.LocalLanguage
import com.floapp.agriflo.ui.theme.strings
import com.floapp.agriflo.ui.viewmodel.SettingsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val language = LocalLanguage.current
    val str = language.strings()
    val selectedLanguage by viewModel.language.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = Brand.OffWhite,
        topBar = {
            BrandHeader(
                title = str.settingsTitle,
                showBackButton = true,
                onBack = onBack,
                leadingIcon = Icons.Filled.Settings
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(vertical = 8.dp)
        ) {
            item {
                Text(
                    text = str.settingsLanguageSection,
                    style = MaterialTheme.typography.labelLarge,
                    color = Brand.TextSecond,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 12.dp)
                )
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    color = Brand.Divider
                )
            }

            items(AppLanguage.entries) { lang ->
                LanguageOptionRow(
                    languageName = lang.nativeName,
                    isSelected   = lang == selectedLanguage,
                    onClick      = { viewModel.setLanguage(lang) }
                )
            }
        }
    }
}

@Composable
private fun LanguageOptionRow(
    languageName: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = languageName,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (isSelected) Brand.LightGreen else Brand.TextPrimary
        )
        Icon(
            imageVector = if (isSelected) Icons.Filled.CheckCircle else Icons.Outlined.Circle,
            contentDescription = null,
            tint = if (isSelected) Brand.LightGreen else Brand.TextHint
        )
    }
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 16.dp),
        color = Brand.Divider
    )
}
