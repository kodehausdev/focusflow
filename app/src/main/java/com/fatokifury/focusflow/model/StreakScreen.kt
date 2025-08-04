package com.fatokifury.focusflow.ui.streak // Or your UI package

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fatokifury.focusflow.FocusFlowApplication // Your Application class
import com.fatokifury.focusflow.data.FocusSessionEvent
import com.fatokifury.focusflow.model.StreakViewModel
import com.fatokifury.focusflow.model.StreakViewModelFactory
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun StreakScreen(
    // You might pass navigation controllers or other parameters here if needed
) {
    // THIS IS WHERE THE SNIPPET GOES:
    val application = LocalContext.current.applicationContext as FocusFlowApplication
    val streakViewModel: StreakViewModel = viewModel(
        factory = StreakViewModelFactory(application.focusRepository)
    )

    // Now you can use the streakViewModel:
    // 1. Collect data from the ViewModel's StateFlow
    val focusEvents by streakViewModel.allFocusEvents.collectAsState()

    // 2. Call ViewModel functions based on UI events (like button clicks)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Your Focus Streaks",
            style = MaterialTheme.typography.headlineMedium
        )

        Button(onClick = {
            streakViewModel.addFocusSession() // Call ViewModel function
        }) {
            Text("Log Completed Focus Session")
        }

        if (focusEvents.isEmpty()) {
            Text("No focus sessions logged yet.")
        } else {
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(focusEvents) { event -> // Loop through the collected events
                    StreakEventItem(event = event)
                }
            }
        }

        Button(onClick = {
            streakViewModel.clearAllSessions() // Another example of calling a ViewModel function
        }) {
            Text("Clear All Sessions (For Testing)")
        }
    }
}

@Composable
fun StreakEventItem(event: FocusSessionEvent) {
    // SimpleDateFormat to format the timestamp
    val sdf = SimpleDateFormat("MMM dd, yyyy HH:mm:ss", Locale.getDefault())
    val formattedDate = sdf.format(Date(event.timestamp))

    ElevatedCard(modifier = Modifier.padding(vertical = 4.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Session ID: ${event.id}")
            Text("Completed: $formattedDate")
        }
    }
}
