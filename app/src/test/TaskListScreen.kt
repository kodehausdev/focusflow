@Composable
fun TaskListScreen(
    onAddTask: () -> Unit,
    onEditTask: (Task) -> Unit
) {
    val tasks = remember { mutableStateListOf<Task>() }
    tasks.clear()
    tasks.addAll(TaskRepository.getAllTasks())

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = onAddTask) {
                Icon(Icons.Default.Add, contentDescription = "Add Task")
            }
        }
    ) { padding ->
        LazyColumn(contentPadding = padding) {
            items(tasks) { task ->
                TaskItem(task = task, onEditTask = onEditTask)
            }
        }
    }
}
