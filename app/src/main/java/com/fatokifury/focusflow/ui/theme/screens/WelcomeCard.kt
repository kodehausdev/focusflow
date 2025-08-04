import android.R.attr.onClick
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.unit.dp

@Composable
fun WelcomeCard(onClick: () -> Unit) {
    val infiniteTransition = rememberInfiniteTransition(label = "float_anim")
    val floatOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 10f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "floatOffset"
    )

    Box(
        modifier = Modifier
            .offset(y = floatOffset.dp)
            .background(Color.Green)
    )


    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(16.dp)
    ) {
        Text(
            text = "Welcome back, Seyi 🌞",
            style = MaterialTheme.typography.headlineMedium.copy(
                shadow = Shadow(
                    color = Color.Black.copy(alpha = 0.5f),
                    offset = Offset(2f, 2f),
                    blurRadius = 8f
                )
            )
        )

    }
}
//            Text(
//                text = "Welcome back, Seyi ☀️",
//                style = MaterialTheme.typography.headlineSmall,
//                color = Color.White
//            )
//        }
//    }

//            Spacer(modifier = Modifier.height(16.dp))
//            GlowingStartButton(onClick = onStartClick)
//        }