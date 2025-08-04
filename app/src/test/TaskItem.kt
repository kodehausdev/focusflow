@Composable
fun TaskItem(
    task: Task,
    onEditTask: (Task) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
            .clickable { onEditTask(task) },
        elevation = 4.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = task.title, style = MaterialTheme.typography.h6)
            if (task.description.isNotEmpty()) {
                Text(text = task.description, style = MaterialTheme.typography.body2)
            }
            Text(text = "Priority: ${task.priority}", style = MaterialTheme.typography.body2)
            task.dueDate?.let {
                Text(text = "Due: ${it.format(DateTimeFormatter.ofPattern("MMM dd, yyyy"))}", style = MaterialTheme.typography.body2)
            }
        }
    }
}
