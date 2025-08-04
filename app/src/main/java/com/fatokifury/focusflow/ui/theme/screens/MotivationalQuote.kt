import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Modifier
@Composable
fun MotivationalQuote(modifier: Modifier = Modifier) {
    val quotes = listOf(
        "Stay focused. The results will come.",
        "Your only limit is your mind.",
        "Small steps every day lead to big results.",
        "Discipline is the bridge between goals and success."
    )

    val randomQuote = remember { quotes.random() }

    Text(
        text = "\"$randomQuote\"",
        style = MaterialTheme.typography.bodyLarge,
        modifier = modifier
            .padding(16.dp),
        color = Color.White
    )
}
