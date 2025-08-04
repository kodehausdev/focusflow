package com.fatokifury.focusflow.ui.theme.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.getValue
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.unit.sp

@Composable
fun DreamyStartFocusButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "button_glow")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowAlpha"
    )

    Box(
        modifier = modifier
            .shadow(16.dp, shape = RoundedCornerShape(50))
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFF7F5AF0), Color(0xFF5E60CE)) // dreamy purples
                ),
                shape = RoundedCornerShape(50)
            )
            .padding(horizontal = 24.dp, vertical = 12.dp)
            .graphicsLayer {
                alpha = glowAlpha
                shadowElevation = 8f
                shape = RoundedCornerShape(50)
                clip = true
            }
            .clickable(onClick = onClick)
    ) {
        Text(
            text = "Start Focus",
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.align(Alignment.Center)
        )
    }
}

@Preview(showBackground = true)
@Composable
    fun DreamyStartFocusButtonPreview() {
        DreamyStartFocusButton(onClick = {})
    }
