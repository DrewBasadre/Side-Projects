package com.floapp.agriflo.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * A reusable animated leaf loading indicator.
 *
 * The leaf icon pulses (scale 0.85f → 1.15f) and gently sways (rotate -12° ↔ +12°)
 * using an infinite repeatable transition — simulating a living, breathing plant.
 *
 * Usage — replace a standard CircularProgressIndicator:
 *
 *   // Before:
 *   CircularProgressIndicator()
 *
 *   // After:
 *   LeafLoadingIndicator()
 *
 *   // With label:
 *   LeafLoadingIndicator(label = "Agri AI is thinking…")
 *
 *   // Custom size and color:
 *   LeafLoadingIndicator(size = 64.dp, tint = FloGreen700)
 */
@Composable
fun LeafLoadingIndicator(
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    tint: Color = MaterialTheme.colorScheme.primary,
    label: String? = null
) {
    // Single infinite transition driving both animations simultaneously
    val infiniteTransition = rememberInfiniteTransition(label = "leaf_loader")

    // Pulse: scale oscillates 0.85f → 1.15f with a smooth ease-in-out
    val scale by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue  = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "leaf_scale"
    )

    // Sway: rotation oscillates -12° ↔ +12° with a slightly slower period so
    // the two animations feel organic rather than perfectly synchronized.
    val rotation by infiniteTransition.animateFloat(
        initialValue = -12f,
        targetValue  =  12f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1100, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "leaf_rotation"
    )

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector        = Icons.Rounded.Eco,
            contentDescription = "Loading…",
            tint               = tint,
            modifier           = Modifier
                .size(size)
                .scale(scale)
                .rotate(rotation)
        )

        if (label != null) {
            Text(
                text  = label,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = tint
            )
        }
    }
}
