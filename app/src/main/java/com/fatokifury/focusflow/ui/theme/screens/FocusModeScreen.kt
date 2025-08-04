package com.fatokifury.focusflow.ui.theme.screens // Make sure this package matches yours

import android.media.MediaPlayer
import android.util.Log
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.fatokifury.focusflow.R // Make sure this path is correct for your R file
import com.fatokifury.focusflow.utils.playDingSound // Assuming this utility function exists
import kotlinx.coroutines.delay
import java.util.*


private const val TAG = "FocusModeScreen" // Logcat Tag

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FocusModeScreen(
    navController: NavHostController,
    minutes: Int,
    // context: Context, // No longer strictly needed if using LocalContext.current for MediaPlayer
) {
    val context = LocalContext.current // Get context within Composable
    val focusRequester = remember { FocusRequester() }

    // --- State Variables ---
    var timeLeft by remember { mutableIntStateOf(minutes * 60) }
    var isTimerRunning by remember { mutableStateOf(false) } // Combines isFocusActive and !isPaused
    var hasSessionStarted by remember { mutableStateOf(false) } // True if timer has run at least once

    val mediaPlayer = remember { mutableStateOf<MediaPlayer?>(null) }
    var selectedSound by remember { mutableStateOf("None") }
    val soundOptions = remember { listOf("None", "White Noise", "Rain", "Cafe") }
    var isSoundDropdownExpanded by remember { mutableStateOf(false) }

    // Define static colors for testing when animation is commented out
    val color1 = Color(0xFF1E3A8A) // Or any other static color you prefer
    val color2 = Color(0xFF4F46E5) // Or any other static color


    // --- Timer Text Color Animation ---
    val timerColor by animateColorAsState(
        targetValue = when {
            timeLeft > 60 -> Color.White
            timeLeft > 30 -> Color.Yellow // Consider a less harsh yellow if on a very dark BG
            else -> Color.Red
        },
        animationSpec = tween(1000),
        label = "timer_color_animation"
    )

    // --- MediaPlayer Helper Functions ---
    fun stopSoundPlayer() {
        Log.d(TAG, "stopSoundPlayer called. mediaPlayer.value is null: ${mediaPlayer.value == null}")
        mediaPlayer.value?.let {
            try {
                if (it.isPlaying) {
                    it.stop()
                    Log.d(TAG, "MediaPlayer stopped.")
                }
                it.release() // Release resources
                Log.d(TAG, "MediaPlayer released.")
            } catch (e: IllegalStateException) {
                Log.e(TAG, "Error stopping/releasing MediaPlayer: ${e.message}", e)
            }
        }
        mediaPlayer.value = null
    }

    fun playSoundForSelectedOption(sound: String) {
        Log.d(TAG, "playSoundForSelectedOption called with: $sound")
        stopSoundPlayer() // Stop any previous sound

        if (sound == "None") {
            Log.d(TAG, "Sound is 'None', no sound will be played.")
            return
        }

        val soundResId = when (sound) {
            "White Noise" -> R.raw.white_noise
            "Rain" -> R.raw.rain_sound
            "Cafe" -> R.raw.cafe_ambience
            else -> {
                Log.w(TAG, "Unknown sound option: $sound")
                null
            }
        }

        if (soundResId != null) {
            try {
                mediaPlayer.value = MediaPlayer.create(context, soundResId)?.apply {
                    isLooping = true
                    start()
                    Log.d(TAG, "MediaPlayer created and started for $sound (Res ID: $soundResId)")
                }
                if (mediaPlayer.value == null) {
                    Log.e(TAG, "MediaPlayer.create returned null for $sound (Res ID: $soundResId). Check raw resource.")
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error creating or starting MediaPlayer for $sound: ${e.message}", e)
            }
        }
    }

    // --- MediaPlayer Lifecycle Management ---
    DisposableEffect(Unit) {
        onDispose {
            Log.d(TAG, "FocusModeScreen disposing. Stopping sound player.")
            stopSoundPlayer()
        }
    }

    // --- Timer Logic ---
    LaunchedEffect(isTimerRunning, timeLeft) {
        if (isTimerRunning && timeLeft > 0) {
            delay(1000L)
            if (isTimerRunning) { // Re-check after delay in case state changed
                timeLeft -= 1
            }
        } else if (timeLeft == 0 && hasSessionStarted) {
            Log.d(TAG, "Timer Finished")
            playDingSound(context) // Assuming this is a quick, non-looping sound
            stopSoundPlayer() // Stop ambient sound
            isTimerRunning = false
            hasSessionStarted = false // Reset for a new session
            // Optionally, navigate somewhere or show a completion dialog
        }
    }

    // --- Event Handlers ---
    fun handleStartResume() {
        Log.d(TAG, "Start/Resume clicked. Current selectedSound: $selectedSound")
        if (!hasSessionStarted) { // First start of this session instance
            timeLeft = minutes * 60
            hasSessionStarted = true
        }
        isTimerRunning = true
        if (selectedSound != "None") {
            playSoundForSelectedOption(selectedSound)
        }
    }

    fun handlePause() {
        Log.d(TAG, "Pause clicked.")
        isTimerRunning = false
        stopSoundPlayer()
    }

    fun handleStopReset() {
        Log.d(TAG, "Stop/Reset clicked.")
        isTimerRunning = false
        hasSessionStarted = false
        timeLeft = minutes * 60
        stopSoundPlayer()
    }

    fun handleExitFocusMode() {
        Log.d(TAG, "Exiting Focus Mode via TopAppBar.")
        stopSoundPlayer()
        isTimerRunning = false // Ensure timer loop stops
        navController.popBackStack()
    }

    // --- UI ---
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Focus Mode") },
                navigationIcon = {
                    IconButton(onClick = { handleExitFocusMode() }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Brush.verticalGradient(listOf(color1, color2))),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 16.dp)
            ) {

                // Sound Selection Dropdown
                ExposedDropdownMenuBox(
                    expanded = isSoundDropdownExpanded,
                    onExpandedChange = {
                        isSoundDropdownExpanded = !isSoundDropdownExpanded
                        if (isSoundDropdownExpanded) {
                            focusRequester.requestFocus()
                        }
                        Log.d(
                            TAG,
                            "ExposedDropdownMenuBox onExpandedChange: new value = $isSoundDropdownExpanded"
                        )
                    },modifier = Modifier.padding(bottom = 32.dp)
                ) {
                    OutlinedTextField(
                        value = selectedSound,
                        onValueChange = {}, // Value is changed by DropdownMenuItem clicks
                        readOnly = true,
                        label = { Text("Ambient Sound", color = Color.LightGray) },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(
                                expanded = isSoundDropdownExpanded
                                // No onIconClick here; the box handles expanded state changes
                            )
                        },
                        colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(
                            // Text colors based on focus
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            cursorColor = Color.White,

                            // Border colors
                            focusedBorderColor = Color.White,
                            unfocusedBorderColor = Color.LightGray,
                            disabledBorderColor = Color.Gray,

                            // Label colors
                            focusedLabelColor = Color.White,
                            unfocusedLabelColor = Color.LightGray,

                            // Icon colors
                            focusedTrailingIconColor = Color.White,
                            unfocusedTrailingIconColor = Color.LightGray
                        ),
                        modifier = Modifier
                            .menuAnchor() // This makes the TextField clickable to toggle the dropdown
                            .fillMaxWidth(0.8f)
                        .focusRequester(focusRequester)

                    )
                    ExposedDropdownMenu(
                        expanded = isSoundDropdownExpanded,
                        onDismissRequest = { isSoundDropdownExpanded = false
//                            Log.d(TAG, "ExposedDropdownMenu onDismissRequest: setting expanded to false")
                        }
                    ) {
                        soundOptions.forEach { soundName ->
                            DropdownMenuItem(
                                text = { Text(soundName, color = Color.Black) },
                                onClick = {
                                    selectedSound = soundName
                                    isSoundDropdownExpanded = false
                                    Log.d(TAG, "DropdownMenuItem onClick: selected=$soundName, isTimerRunning=$isTimerRunning, setting expanded=false")
                                    if (isTimerRunning) {
                                        playSoundForSelectedOption(soundName)
                                    }
                                }
                            )
                        }
                    }
                }

                // Timer Display
                Text(
                    text = String.format(Locale.US, "%02d:%02d", timeLeft / 60, timeLeft % 60),
                    style = MaterialTheme.typography.displayLarge,
                    color = timerColor,
                    modifier = Modifier.padding(bottom = 24.dp)
                )

                // Control Buttons
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Button(
                        onClick = { handleStartResume() },
                        enabled = !isTimerRunning,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                    ) {
                        Text(if (hasSessionStarted) "Resume" else "Start Focus")
                    }

                    Button(
                        onClick = { handlePause() },
                        enabled = isTimerRunning,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                    ) {
                        Text("Pause")
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = { handleStopReset() },
                    enabled = hasSessionStarted, // Enable if a session has ever started or is running
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary)
                ) {
                    Text("Stop & Reset")
                }
            }
        }
    }
}
@Preview(showBackground = true)
@Composable
fun FocusModeScreenPreview() {
}