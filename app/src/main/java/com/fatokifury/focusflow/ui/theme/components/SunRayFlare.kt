package com.fatokifury.focusflow.ui.theme.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.unit.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.geometry.Offset

@Composable
fun SunRayFlare(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "sunray_pulse")
    val flareAlpha by infiniteTransition.animateFloat(
        initialValue = 0.1f,
        targetValue = 0.4f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3000),
            repeatMode = RepeatMode.Reverse
        ),
        label = "flareAlpha"
    )

    Box(
        modifier = modifier
            .size(260.dp)
            .graphicsLayer {
                alpha = flareAlpha
            }
            .background(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFFFF99),
                        Color.Transparent
                    ),
                    radius = 400f,
                    center = Offset.Unspecified // <--- 🔥 Use this!
                ),
                shape = CircleShape
            )
    )
}
