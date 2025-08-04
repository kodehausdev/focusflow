// AppNavigation.kt
package com.fatokifury.focusflow.navigation // Or your actual package

import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

// Import your screens
import com.fatokifury.focusflow.TaskScreen

// Import ViewModels
import com.fatokifury.focusflow.model.AiPlannerViewModel
import com.fatokifury.focusflow.model.TaskViewModel
import com.fatokifury.focusflow.ui.theme.screens.FocusModeScreen
import com.fatokifury.focusflow.ui.theme.screens.HomeScreen

@Composable
fun AppNavigation(navController: NavHostController = rememberNavController()) {
    NavHost(
        navController = navController,
        startDestination = "home" // <--- CHANGE START DESTINATION TO "home"
    ) {
        // --- Add Route for HomeScreen ---
        composable("home") { // Define a route name for your HomeScreen
            HomeScreen(navController = navController)
        }

        composable("task") {
            val aiPlannerViewModel: AiPlannerViewModel = viewModel()
            val manualTaskViewModel: TaskViewModel = viewModel()
            val currentAiPlannerUiState by aiPlannerViewModel.uiState.collectAsState()

            TaskScreen(
                navController = navController, // Pass navController if TaskScreen needs it for further navigation
                aiPlannerUiState = currentAiPlannerUiState,
                onSuggestWithAiClicked = { prompt ->
                    aiPlannerViewModel.generatePlanFromPrompt(prompt)
                },
                onAiSuggestionAddClicked = { aiTaskTitle, aiTaskDetails ->
                    manualTaskViewModel.addTask(aiTaskTitle, aiTaskDetails ?: "")
                },
                manualTaskViewModel = manualTaskViewModel
            )
        }

        composable(
            route = "focus_mode/{minutes}", // Match the route used in HomeScreen's onClick
            arguments = listOf(navArgument("minutes") {
                type = NavType.IntType
            })
        ) { backStackEntry ->
            val minutesArg = backStackEntry.arguments?.getInt("minutes") ?: 25 // Default if not found
            FocusModeScreen(
                navController = navController,
                minutes = minutesArg
            )
        }
    }
}
