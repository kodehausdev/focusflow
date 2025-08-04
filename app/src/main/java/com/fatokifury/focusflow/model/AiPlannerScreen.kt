//package com.fatokifury.focusflow.model // Or your actual package for screens
//
//import androidx.compose.foundation.layout.*
//import androidx.compose.material3.*
//import androidx.compose.runtime.Composable
//import androidx.compose.runtime.getValue // For collecting StateFlow
//import androidx.compose.runtime.mutableStateOf
//import androidx.compose.runtime.remember
//import androidx.compose.runtime.setValue
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.unit.dp
//import androidx.lifecycle.compose.collectAsStateWithLifecycle // Recommended way to collect StateFlow
//import androidx.lifecycle.viewmodel.compose.viewModel
//
//@Composable
//fun AiPlannerScreen(
//    modifier: Modifier = Modifier, // Add modifier parameter
//    aiPlannerViewModel: AiPlannerViewModel = viewModel()
//) {
//    // Collect the UI state from the ViewModel
//    val uiState by aiPlannerViewModel.uiState.collectAsStateWithLifecycle()
//
//    // Local state for the TextField
//    var userPromptText by remember { mutableStateOf("") }
//
//    Column(
//        modifier = modifier // Use the passed modifier
//            .fillMaxSize()
//            .padding(16.dp),
//        horizontalAlignment = Alignment.CenterHorizontally
//    ) {
//        Text("AI Powered Planner", style = MaterialTheme.typography.headlineSmall)
//        Spacer(modifier = Modifier.height(16.dp))
//
//        OutlinedTextField(
//            value = userPromptText,
//            onValueChange = { userPromptText = it },
//            label = { Text("What do you want to plan or achieve?") },
//            modifier = Modifier.fillMaxWidth(),
//            singleLine = false, // Allow multiple lines for better prompt input
//            maxLines = 5
//        )
//        Spacer(modifier = Modifier.height(8.dp))
//
//        Button(
//            onClick = {
//                if (userPromptText.isNotBlank()) {
//                    aiPlannerViewModel.generatePlanFromPrompt(userPromptText)
//                }
//            },
//            // Disable button if loading or if prompt is empty
//            enabled = uiState !is AiPlannerUiState.Loading && userPromptText.isNotBlank()
//        ) {
//            // Change button text based on loading state
//            Text(if (uiState is AiPlannerUiState.Loading) "Generating..." else "Generate Plan")
//        }
//
//        // Handle different UI states
//        when (val state = uiState) {
//            is AiPlannerUiState.Idle -> {
//                // Optionally show a placeholder or initial message
//                Spacer(modifier = Modifier.height(16.dp))
//                Text("Enter your goal above and click 'Generate Plan'.")
//            }
//            is AiPlannerUiState.Loading -> {
//                Spacer(modifier = Modifier.height(16.dp))
//                CircularProgressIndicator()
//            }
//            is AiPlannerUiState.Success -> {
//                Spacer(modifier = Modifier.height(16.dp))
//                Text("Suggested Plan:", style = MaterialTheme.typography.titleMedium)
//                Spacer(modifier = Modifier.height(8.dp))
//                Surface(
//                    modifier = Modifier.fillMaxWidth(),
//                    tonalElevation = 2.dp,
//                    shape = MaterialTheme.shapes.medium
//                ) {
//                    Column(modifier = Modifier.fillMaxWidth()) {
//                        state.tasks.forEach { task ->
//                            Surface(
//                                modifier = Modifier
//                                    .fillMaxWidth()
//                                    .padding(vertical = 4.dp),
//                                tonalElevation = 1.dp,
//                                shape = MaterialTheme.shapes.medium
//                            ) {
//                                Column(modifier = Modifier.padding(12.dp)) {
//                                    Text(text = "• ${task.task}", style = MaterialTheme.typography.bodyLarge)
//                                    task.details?.let {
//                                        Text(text = it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
//                                    }
//                                }
//                            }
//                        }
//                    }
//                }
//                // TODO: Add buttons to "Add to My Tasks" or "Regenerate"
//            }
//            is AiPlannerUiState.Error -> {
//                Spacer(modifier = Modifier.height(16.dp))
//                Text(state.message, color = MaterialTheme.colorScheme.error)
//            }
//        }
//    }
//}