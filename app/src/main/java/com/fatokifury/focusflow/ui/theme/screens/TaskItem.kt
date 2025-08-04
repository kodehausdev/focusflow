import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.fatokifury.focusflow.model.Task

@Composable
fun TaskItem(task: Task, onToggleComplete: (Int) -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp, horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = task.isCompleted,
            onCheckedChange = { onToggleComplete(task.id) }
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            task.title?.let { Text(text = it, style = MaterialTheme.typography.bodyLarge) }
            if (task.description.isNotBlank()) {
                Text(text = task.description, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}