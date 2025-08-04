object TaskRepository {
    private val tasks = mutableStateListOf<Task>()
    private var nextId = 1

    fun getAllTasks(): List<Task> = tasks

    fun addTask(task: Task) {
        tasks.add(task.copy(id = nextId++))
    }

    fun updateTask(updatedTask: Task) {
        tasks.replaceAll { if (it.id == updatedTask.id) updatedTask else it }
    }

    fun deleteTask(taskId: Int) {
        tasks.removeAll { it.id == taskId }
    }
}
@Preview(showBackground = true)
@Composable
fun TaskListScreenPreview() {
    TaskListScreen(
        onAddTask = {},
        onEditTask = {}