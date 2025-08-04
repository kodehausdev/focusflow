package com.fatokifury.focusflow.ui.theme.screens // Or your actual package

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.fatokifury.focusflow.ui.theme.FocusFlowTheme
import java.text.SimpleDateFormat
import java.util.*
import kotlinx.coroutines.delay
import androidx.compose.foundation.background
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.Icon // Material 3 Icon
import androidx.compose.runtime.Composable

import androidx.compose.ui.graphics.Brush
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.fatokifury.focusflow.ui.StreakViewModel


// Reusable PillButton (if not already in its own file)
@Composable
fun PillButton(
    text: String,
    icon: @Composable (() -> Unit)? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    backgroundColor: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = MaterialTheme.colorScheme.onPrimary,
    elevationValue: Dp = 2.dp // Slightly softer default shadow
) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(percent = 50),
        colors = ButtonDefaults.buttonColors(
            containerColor = backgroundColor,
            contentColor = contentColor
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = elevationValue,
            pressedElevation = elevationValue / 2
        ),
        modifier = modifier.height(56.dp) // Good tappable height
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            icon?.invoke() // More idiomatic way to call composable lambda
            if (icon != null) {
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge // Or your preferred button text style
            )
        }
    }
}

@Composable
fun StreakCard(
    modifier: Modifier = Modifier,
    streakDays: Int = 0
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.1f)
        ),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp) // No extra elevation unless desired
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "🔥 $streakDays-day streak",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White
            )
            Text(
                text = "Streaks",
                style = MaterialTheme.typography.labelLarge,
                color = Color.White.copy(alpha = 0.8f)
            )
        }
    }
}

@Composable
fun TaskPreviewCard(
    modifier: Modifier = Modifier,
    taskText: String = "No upcoming tasks" // Default text
) {
    Card(
        modifier = modifier, // Weight will be applied by the parent Row
        shape = RoundedCornerShape(16.dp), // Consistent rounding
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.1f))
    ) {
        Column(
            modifier = Modifier.padding(32.dp),
            horizontalAlignment = Alignment.Start // Align text to start
        ) {
            Text(
                text = "Upcoming Task",
                style = MaterialTheme.typography.labelMedium,
                color = Color.White.copy(alpha = 0.7f)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = taskText,
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White,
                maxLines = 2 // Prevent very long tasks from breaking layout too much
            )
        }
    }
}

@Composable
fun AiAssistantCard(
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier, // Weight will be applied by the parent Row
        shape = RoundedCornerShape(16.dp), // Consistent rounding
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.1f))
    ) {
        Column(
            modifier = Modifier.padding(32.dp),
            horizontalAlignment = Alignment.Start // Align text to start
        ) {
            Text(
                text = "AI Assistant",
                style = MaterialTheme.typography.labelMedium,
                color = Color.White.copy(alpha = 0.7f)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Ask Gemini for help", // Slightly shorter
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White,
                maxLines = 2
            )
        }
    }
}

// DateTimeSection - if you want it separate or integrated into Welcome
@Composable
fun DateTimeSection(modifier: Modifier = Modifier) {
    var currentTime by remember { mutableStateOf(Calendar.getInstance().timeInMillis) }
    // No need for currentDate if date doesn't change every second
    val currentDate = Calendar.getInstance().timeInMillis // Capture date once or update less frequently

    val dateFormat = remember { SimpleDateFormat("EEEE, dd MMMM", Locale.getDefault()) }
    val timeFormat = remember { SimpleDateFormat("hh:mm a", Locale.getDefault()) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L) // Update time every second
            currentTime = Calendar.getInstance().timeInMillis
            // No need to update currentDate every second unless your app runs past midnight often
            // and you need immediate date refresh. If so, put it here.
        }
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            text = dateFormat.format(currentDate),
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.9f)
        )
        Text(
            text = timeFormat.format(currentTime),
            style = MaterialTheme.typography.bodySmall, // Can be smaller
            color = Color.White.copy(alpha = 0.9f)
        )
    }
}


@Preview(showBackground = true, backgroundColor = 0xFF1E3A8A)
@Composable
fun StreakCardPreview() {
    FocusFlowTheme {
        StreakCard(streakDays = 5, modifier = Modifier.padding(8.dp))
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF1E3A8A)
@Composable
fun TaskPreviewCardPreview() {
    FocusFlowTheme {
        TaskPreviewCard(modifier = Modifier.padding(8.dp).width(200.dp), taskText = "Design new icons for the app")
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF1E3A8A)
@Composable
fun AiAssistantCardPreview() {
    FocusFlowTheme {
        AiAssistantCard(modifier = Modifier.padding(8.dp).width(200.dp))
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF1E3A8A)
@Composable
fun DateTimeSectionPreview() {
    FocusFlowTheme {
        DateTimeSection(modifier = Modifier.padding(8.dp))
    }
}



@Composable
fun HomeScreen(
    navController: NavHostController,
    streakViewModel: StreakViewModel = viewModel()
){
    val screenHorizontalPadding = 8.dp
    val contentVerticalSpacing = 16.dp

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF1E3A8A), Color(0xFF4F46E5))
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = screenHorizontalPadding)
        ) {
            StreakCard(
                modifier = Modifier.padding(horizontal = screenHorizontalPadding),
                streakDays = currentStreakValue
            )

            Spacer(modifier = Modifier.height(contentVerticalSpacing))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = screenHorizontalPadding),
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = "Welcome back,",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Friend👋",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 2.dp)
                )
                Text(
                    text = "Let's make today count!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.8f),
                    modifier = Modifier.padding(top = 4.dp)
                )
                Spacer(modifier = Modifier.height(contentVerticalSpacing / 2))
                DateTimeSection()
            }

            Spacer(modifier = Modifier.height(contentVerticalSpacing))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = screenHorizontalPadding),
                horizontalArrangement = Arrangement.spacedBy(screenHorizontalPadding)
            ) {
                TaskPreviewCard(
                    modifier = Modifier.weight(1f),
                    taskText = "Plan tomorrow's focus session"
                )
                AiAssistantCard(
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = screenHorizontalPadding)
                    .padding(bottom = screenHorizontalPadding),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                PillButton(
                    text = "Start Focus",
                    icon = { Icon(Icons.Filled.PlayArrow, contentDescription = "Start Focus") },
                    onClick = { navController.navigate("focus_mode/25") },
                    modifier = Modifier.fillMaxWidth(),
                    backgroundColor = Color(0xFFFFA000),
                    contentColor = Color.White
                )
                Spacer(modifier = Modifier.height(screenHorizontalPadding))
                PillButton(
                    text = "Manage Tasks",
                    icon = { Icon(Icons.AutoMirrored.Filled.ListAlt, contentDescription = "Manage Tasks") },
                    onClick = { navController.navigate("task") },
                    modifier = Modifier.fillMaxWidth(),
                    backgroundColor = Color(0xFF03A9F4),
                    contentColor = Color.White
                )
            }
        }
    }
}


@Preview(showBackground = false) // Set showBackground to false to see the gradient
@Composable
fun HomeScreenPreview() {
    FocusFlowTheme {
        HomeScreen(navController = rememberNavController())
    }
}


