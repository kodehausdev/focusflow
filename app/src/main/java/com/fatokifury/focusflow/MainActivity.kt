package com.fatokifury.focusflow

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.navigation.compose.rememberNavController
import com.fatokifury.focusflow.navigation.AppNavigation
import com.fatokifury.focusflow.ui.streak.StreakScreen
import com.fatokifury.focusflow.ui.theme.FocusFlowTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            FocusFlowTheme {
                val navController = rememberNavController()
                AppNavigation(navController)
                StreakScreen()
            }
        }
    }
}







