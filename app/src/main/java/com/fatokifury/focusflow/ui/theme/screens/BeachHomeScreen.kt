package com.fatokifury.focusflow.ui.theme.screens
import androidx.compose.runtime.getValue

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.fatokifury.focusflow.R

@Composable
fun BeachBackground() {
    val infiniteTransition = rememberInfiniteTransition(label = "ripple_float")

    // Animate a slow up-down wave motion
    val offsetY by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 10f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3000),
            repeatMode = RepeatMode.Reverse
        ),
        label = "rippleOffset"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        // 🌅 Dreamy Dusk Beach Image
        Image(
            painter = painterResource(id = R.drawable.focus_dusk_bg), // Your dreamy background
            contentDescription = "Dreamy Dusk Background",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // 🌊 Animated soft ripple overlay
        Image(
            painter = painterResource(id = R.drawable.ripple_overlay), // A soft transparent PNG
            contentDescription = null,
            modifier = Modifier
                .fillMaxSize()
                .offset(y = offsetY.dp)
                .alpha(0.20f), // Very gentle ripple effect
            contentScale = ContentScale.Crop
        )
    }
}





@Preview(showBackground = true)
    @Composable
    fun BeachBackgroundPreview() {
        BeachBackground()
    }



