package com.floapp.agriflo.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val FloLightColorScheme = lightColorScheme(
    primary              = Brand.LightGreen,
    onPrimary            = Brand.White,
    primaryContainer     = Brand.NavIndicator,
    onPrimaryContainer   = Brand.Green,
    secondary            = Brand.TextSecond,
    onSecondary          = Brand.White,
    secondaryContainer   = Color(0xFFE8EDE8),
    onSecondaryContainer = Brand.TextPrimary,
    tertiary             = Brand.Gold,
    onTertiary           = Brand.TextPrimary,
    error                = Brand.Error,
    onError              = Brand.White,
    errorContainer       = Color(0xFFFFCDD2),
    onErrorContainer     = Brand.Error,
    background           = Brand.OffWhite,
    onBackground         = Brand.TextPrimary,
    surface              = Brand.CardBg,
    onSurface            = Brand.TextPrimary,
    surfaceVariant       = Color(0xFFECF2EC),
    onSurfaceVariant     = Brand.TextSecond,
    outline              = Brand.Divider,
    outlineVariant       = Brand.Divider
)

private val FloDarkColorScheme = darkColorScheme(
    primary              = Brand.MidGreen,
    onPrimary            = Color(0xFF003300),
    primaryContainer     = Brand.DarkGreen,
    onPrimaryContainer   = Color(0xFFA5D6A7),
    secondary            = Brand.TextSecond,
    onSecondary          = Color(0xFF002200),
    background           = Color(0xFF0D160D),
    onBackground         = Color(0xFFDEEEDE),
    surface              = Color(0xFF131D13),
    onSurface            = Color(0xFFDEEEDE),
    tertiary             = Brand.Gold,
    onTertiary           = Color(0xFF1A0000)
)

@Composable
fun FloTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) FloDarkColorScheme else FloLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography  = FloTypography,
        content     = content
    )
}
