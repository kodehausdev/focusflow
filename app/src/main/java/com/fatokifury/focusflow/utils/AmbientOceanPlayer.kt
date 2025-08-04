import android.media.MediaPlayer
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import com.fatokifury.focusflow.R

@Composable
fun AmbientOceanPlayer() {
    val context = LocalContext.current
    val mediaPlayer = remember {
        MediaPlayer.create(context, R.raw.ocean_waves).apply {
            isLooping = true
            setVolume(0.3f, 0.3f) // Soft and subtle
        }
    }

    DisposableEffect(Unit) {
        mediaPlayer.start()
        onDispose {
            mediaPlayer.release()
        }
    }
}
