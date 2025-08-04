
package com.fatokifury.focusflow // Or your actual package

// Ensure all necessary imports are present
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn // Recommended for lists
import androidx.compose.foundation.lazy.items // Recommended for lists
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

// ViewModel and State imports - ensure these point to your actual files
import com.fatokifury.focusflow.model.AiPlannerUiState
import com.fatokifury.focusflow.model.TaskViewModel // For manual tasks
import com.fatokifury.focusflow.model.AiTask // For AI suggested tasks
import com.fatokifury.focusflow.model.Task // For manually added tasks

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavHostController
import com.fatokifury.focusflow.ui.theme.DarkBackground
import com.fatokifury.focusflow.ui.theme.Pink80
import com.fatokifury.focusflow.ui.theme.Purple80
import com.fatokifury.focusflow.ui.theme.PurpleGrey80
import com.fatokifury.focusflow.ui.theme.DarkSurface
import com.fatokifury.focusflow.ui.theme.LightBackground
import com.fatokifury.focusflow.ui.theme.LightSurface
import com.fatokifury.focusflow.ui.theme.Pink40
import com.fatokifury.focusflow.ui.theme.Purple40
import com.fatokifury.focusflow.ui.theme.PurpleGrey40

val DarkColorScheme = darkColorScheme(
    primary = Purple80,
    secondary = PurpleGrey80,
    tertiary = Pink80,
    background = DarkBackground,  // Use custom background
    surface = DarkSurface,        // Use custom surface
    surfaceVariant = PurpleGrey40, // Good for cards, text fields
    onPrimary = Purple40,
    onSecondary = PurpleGrey40,
    onTertiary = Pink40,
    onBackground = Color(0xFFE6E1E5),
    onSurface = Color(0xFFE6E1E5),
    onSurfaceVariant = Color(0xFFE6E1E5),
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410)
)

val LightColorScheme = lightColorScheme(
    primary = Purple40,
    secondary = PurpleGrey40,
    tertiary = Pink40,
    background = LightBackground, // Use custom background
    surface = LightSurface,       // Use custom surface
    surfaceVariant = PurpleGrey80, // Good for cards, text fields
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color(0xFF1C1B1F),
    onSurface = Color(0xFF1C1B1F),
    onSurfaceVariant = Color(0xFF1C1B1F),
    error = Color(0xFFB3261E),
    onError = Color.White
)

@OptIn(ExperimentalMaterial3Api::class) // For CardDefaults.cardElevation
@Composable
fun TaskScreen(
    // <--- PASS NAVCONTROLLER
    aiPlannerUiState: AiPlannerUiState, // Renamed for clarity from just 'uiState'
    onSuggestWithAiClicked: (prompt: String) -> Unit, // Renamed for clarity
    onAiSuggestionAddClicked: (aiTaskTitle: String, aiTaskDetails: String?) -> Unit, // For adding an AI task
    manualTaskViewModel: TaskViewModel, // For managing the user's manual task list
    navController: NavHostController
) {
    // State for the manual task list, observed from manualTaskViewModel
    val userTasks by manualTaskViewModel.tasks.collectAsState()

    // Local state for UI input fields
    var userPromptForAi by remember { mutableStateOf("") }
    var manualTaskTitle by remember { mutableStateOf("") }
    var manualTaskDescription by remember { mutableStateOf("") }

    // Using LazyColumn for better performance with potentially long lists
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // --- AI Planner Section ---

        item {
            AnimatedVisibility(visible = true, enter = fadeIn() + slideInVertically()) {
                Text(
                    "Plan Your Day with AI",
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "What do you need help planning?",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(Modifier.height(8.dp))

                    OutlinedTextField(
                        value = userPromptForAi,
                        onValueChange = { userPromptForAi = it },
                        label = { Text("e.g. My Saturday, or Meeting with team at 2pm") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = { onSuggestWithAiClicked(userPromptForAi) },
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = "Suggest with AI")
                        Spacer(Modifier.width(4.dp))
                        Text("Get AI Plan")
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp)) // Added space after AI card
        }

        // --- Display AI Suggestions ---
// Inside TaskScreen.kt, within the LazyColumn, item for "Display AI Suggestions"

        // --- Display AI Suggestions ---
        item {
            when (aiPlannerUiState) {
                is AiPlannerUiState.Loading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
                is AiPlannerUiState.Success -> {
                    // Check if the list of tasks within the Success state is empty
                    if (aiPlannerUiState.tasks.isNotEmpty()) {
                        AnimatedVisibility(visible = true, enter = fadeIn() + slideInVertically()) {
                            Column(modifier = Modifier.padding(top = 8.dp)) {
                                Text(
                                    "Suggestions from Gemini",
                                    style = MaterialTheme.typography.titleMedium,
                                    modifier = Modifier.padding(bottom = 8.dp)
                                )
                                aiPlannerUiState.tasks.forEach { aiTask ->
                                    AiSuggestionCard(
                                        aiTask = aiTask,
                                        onAddClicked = { title, details ->
                                            onAiSuggestionAddClicked(title, details)
                                        }
                                    )
                                }
                            }
                        }
                    } else { // This means it's AiPlannerUiState.Success but tasks list is empty
                        Text(
                            "No AI suggestions for that prompt.",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(vertical = 16.dp)
                        )
                    }
                }
// In TaskScreen.kt, when handling aiPlannerUiState:
// ...
                is AiPlannerUiState.Error -> {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = aiPlannerUiState.message, // This will now be the user-friendly message
                        color = MaterialTheme.colorScheme.error, // Or a less alarming color if you prefer
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    )
                }
// ...

                AiPlannerUiState.Idle -> {
                    Text(
                        "Enter a prompt and let AI suggest tasks ✨",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(vertical = 16.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(24.dp)) // Space before manual tasks
        }



        // --- Manual Task Management Section ---
        item {
            Text("Your Tasks", style = MaterialTheme.typography.titleLarge) // Slightly larger title
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = manualTaskTitle,
                onValueChange = { manualTaskTitle = it },
                label = { Text("Title") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = manualTaskDescription,
                onValueChange = { manualTaskDescription = it },
                label = { Text("Description (Optional)") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    if (manualTaskTitle.isNotBlank()) {
                        manualTaskViewModel.addTask(manualTaskTitle, manualTaskDescription)
                        manualTaskTitle = "" // Clear fields
                        manualTaskDescription = ""
                    }
                },
                modifier = Modifier.fillMaxWidth() // Make button full width for consistency
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Task")
                Spacer(Modifier.width(4.dp))
                Text("Add Task Manually")
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Display the list of manually added user tasks
        if (userTasks.isEmpty()) {
            item {
                Text(
                    "No manual tasks yet. Add some!",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
        } else {
            items(userTasks, key = { task -> task.id }) { task -> // Use task.id as a key for performance
                UserTaskCard(
                    task = task,
                    onToggleCompletion = { manualTaskViewModel.toggleTaskCompletion(task.id) },
                    onDeleteTask = { manualTaskViewModel.deleteTask(task.id) } // Assuming you have deleteTask
                )
                Spacer(modifier = Modifier.height(8.dp)) // Space between task cards
            }
        }

        // Add some bottom padding for scrollable content
        item {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun AiSuggestionCard(aiTask: AiTask, onAddClicked: (title: String, details: String?) -> Unit) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp), // Reduced vertical padding slightly
            shape = RoundedCornerShape(12.dp), // Slightly smaller corner radius
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp) // Consistent elevation
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp), // Slightly smaller padding
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp)
                ) { // Add padding to separate from button
                    Text(aiTask.task.orEmpty(), style = MaterialTheme.typography.titleMedium)
                    aiTask.details?.takeIf { it.isNotBlank() }?.let {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(it, style = MaterialTheme.typography.bodySmall)
                    }
                }
                IconButton(onClick = {
                    onAddClicked(aiTask.task.orEmpty(), aiTask.details)
                }) {
                    Icon(Icons.Default.Add, contentDescription = "Add suggested task")
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp)) // Space between cards
    }
        @Composable
        fun UserTaskCard(
            task: Task, // Assuming Task is your data class for manual tasks
            onToggleCompletion: () -> Unit,
            onDeleteTask: () -> Unit // Example: Adding a delete action
        ) {

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = task.isCompleted,
                        onCheckedChange = { onToggleCompletion() },
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(task.title.orEmpty(), style = MaterialTheme.typography.titleSmall)
                        if (task.description.isNotBlank()) { // Show description only if not blank
                            Text(task.description, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    onDeleteTask
                    IconButton(onClick = onDeleteTask) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Delete task",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }


//@Composable
//fun TaskScreen(
//    uiState: AiPlannerUiState,
//    onSuggestClicked: (String) -> Unit,
//    onAddTaskClicked: (String, String) -> Unit
//) {
//    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
//        Text("Manage Your Tasks", style = MaterialTheme.typography.headlineSmall)
//        Spacer(modifier = Modifier.height(16.dp))
//
//        Text("Your Tasks", style = MaterialTheme.typography.titleMedium)
//        // Hardcoded user tasks for now
//        TaskItem(task = "Setup project", details = "Initial project setup", completed = true)
//        TaskItem(task = "Design UI", details = "Create mockups for screens")
//        TaskItem(task = "Develop Focus Screen", details = "Implement timer and task display")
//
//        Spacer(modifier = Modifier.height(24.dp))
//
//        Text("AI Task Assistant", style = MaterialTheme.typography.titleMedium)
//
//        var userPrompt by remember { mutableStateOf("") }
//
//        OutlinedTextField(
//            value = userPrompt,
//            onValueChange = { userPrompt = it },
//            label = { Text("Describe what you need help planning...") },
//            modifier = Modifier.fillMaxWidth()
//        )
//
//        Spacer(modifier = Modifier.height(8.dp))
//
//        Button(
//            onClick = { onSuggestClicked(userPrompt) },
//            modifier = Modifier.align(Alignment.End)
//        ) {
//            Text("Get Suggestions")
//        }
//
//        Spacer(modifier = Modifier.height(24.dp))
//
//        Text("AI Suggestions", style = MaterialTheme.typography.titleMedium)
//
//        when (uiState) {
//            is AiPlannerUiState.Loading -> CircularProgressIndicator()
//            is AiPlannerUiState.Success -> {
//                Column {
//                    uiState.tasks.forEach { aiTask ->
//                        AiSuggestionCard(aiTask, onAddTaskClicked)
//                    }
//                }
//            }
//            is AiPlannerUiState.Error -> Text("Error: ${uiState.message}", color = Color.Red)
//            AiPlannerUiState.Idle -> {}
//        }
//    }
//}
//
//@Composable
//fun AiSuggestionCard(task: AiTask, onAddClicked: (String, String) -> Unit) {
//    Card(
//        modifier = Modifier
//            .fillMaxWidth()
//            .padding(vertical = 8.dp),
//        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
//    ) {
//        Row(
//            modifier = Modifier
//                .fillMaxWidth()
//                .padding(16.dp),
//            horizontalArrangement = Arrangement.SpaceBetween,
//            verticalAlignment = Alignment.CenterVertically
//        ) {
//            Column(modifier = Modifier.weight(1f)) {
//                Text(task.task.orEmpty(), style = MaterialTheme.typography.titleSmall)
//                task.details?.takeIf { it.isNotBlank() }?.let {
//                    Text(it, style = MaterialTheme.typography.bodySmall)
//                }
//            }
//            IconButton(onClick = {
//                onAddClicked(task.task.orEmpty(), task.details.orEmpty())
//            }) {
//                Icon(Icons.Default.Add, contentDescription = "Add task")
//            }
//        }
//    }
//}
//
//@Composable
//fun TaskItem(task: String, details: String = "", completed: Boolean = false) {
//    Row(
//        modifier = Modifier
//            .fillMaxWidth()
//            .padding(vertical = 8.dp),
//        verticalAlignment = Alignment.CenterVertically
//    ) {
//        Checkbox(
//            checked = completed,
//            onCheckedChange = {},
//            modifier = Modifier.padding(end = 8.dp)
//        )
//        Column {
//            Text(task, style = MaterialTheme.typography.titleSmall)
//            if (details.isNotBlank()) {
//                Text(details, style = MaterialTheme.typography.bodySmall)
//            }
//        }
//    }
//}

