package com.floapp.agriflo.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack

// ── Brand Color Palette ────────────────────────────────────────────────────
// Extracted precisely from the reference image
object Brand {
    val DarkGreen    = Color(0xFF0B2A12)   // Top of the gradient (very dark forest)
    val MidGreen     = Color(0xFF1A5C26)   // Mid gradient
    val Green        = Color(0xFF1E7C2E)   // Bottom of gradient / primary
    val LightGreen   = Color(0xFF2E7D32)   // Buttons, FAB
    val Gold         = Color(0xFFD4A827)   // Wheat icon accent / highlights
    val GoldLight    = Color(0xFFF5C842)   // Lighter gold for chips
    val GoldSurface  = Color(0xFFFFF8E1)   // Gold-tinted surface
    val White        = Color(0xFFFFFFFF)
    val OffWhite     = Color(0xFFF2F5F2)   // App background
    val CardBg       = Color(0xFFFFFFFF)   // Card background
    val TextPrimary  = Color(0xFF111F14)   // Near-black text
    val TextSecond   = Color(0xFF4A6350)   // Muted green-gray body text
    val TextHint     = Color(0xFF9EB09E)   // Placeholder / hints
    val Divider      = Color(0xFFE8EEE8)
    val Error        = Color(0xFFC62828)
    val Warning      = Color(0xFFF57F17)
    val WarningLight = Color(0xFFFFF3CD)
    val NavBar       = Color(0xFFFFFFFF)
    val NavSelected  = Color(0xFF1E7C2E)
    val NavUnsel     = Color(0xFF9EB09E)
    val NavIndicator = Color(0xFFE8F5E9)

    /** The main header gradient used across every screen */
    val HeaderGradient = Brush.verticalGradient(
        listOf(DarkGreen, Green)
    )

    /** Icon circle background inside the header */
    val IconCircleBg = Color(0x331A5C26)  // semi-transparent dark green

    /** Avatar pill background */
    val AvatarBg = Color(0xFF19622A)
}

// ── Reusable Header Composable ────────────────────────────────────────────────

/**
 * The unified dark-green branded header used on every screen.
 * Matches the reference image exactly:
 * - Dark-to-green gradient background
 * - Optional leading icon in a frosted circle
 * - Bold white title
 * - Optional subtitle
 * - Navigation back arrow (optional)
 * - Right-hand actions slot
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrandHeader(
    title: String,
    subtitle: String? = null,
    leadingIcon: ImageVector? = null,
    leadingIconEmoji: String? = null,
    showBackButton: Boolean = false,
    onBack: (() -> Unit)? = null,
    showAvatar: Boolean = false,
    avatarText: String = "EB",
    onAvatarClick: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Brand.HeaderGradient)
            .statusBarsPadding()
    ) {
        // Main row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // ── Back arrow ────────────────────────────────────────────────
            if (showBackButton && onBack != null) {
                IconButton(onClick = onBack) {
                    androidx.compose.material3.Icon(
                        imageVector = androidx.compose.material.icons.Icons.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Brand.White
                    )
                }
            }

            // ── Leading icon pill ─────────────────────────────────────────
            if (leadingIcon != null || leadingIconEmoji != null) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(Brand.IconCircleBg),
                    contentAlignment = Alignment.Center
                ) {
                    if (leadingIconEmoji != null) {
                        androidx.compose.material3.Text(
                            text = leadingIconEmoji,
                            fontSize = 20.sp
                        )
                    } else if (leadingIcon != null) {
                        androidx.compose.material3.Icon(
                            imageVector = leadingIcon,
                            contentDescription = null,
                            tint = Brand.Gold,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
            } else if (!showBackButton) {
                Spacer(Modifier.width(8.dp))
            }

            // ── Title + subtitle ──────────────────────────────────────────
            Column(Modifier.weight(1f)) {
                androidx.compose.material3.Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Brand.White
                )
                if (subtitle != null) {
                    androidx.compose.material3.Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = Brand.White.copy(alpha = 0.72f),
                        maxLines = 1
                    )
                }
            }

            // ── Custom actions ────────────────────────────────────────────
            Row(content = actions)

            // ── Avatar ────────────────────────────────────────────────────
            if (showAvatar) {
                IconButton(onClick = { onAvatarClick?.invoke() }) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Brand.AvatarBg),
                        contentAlignment = Alignment.Center
                    ) {
                        androidx.compose.material3.Text(
                            text = avatarText,
                            style = MaterialTheme.typography.labelMedium,
                            color = Brand.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
