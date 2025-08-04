@Composable
fun FocusFlowApp() {
    val navController = rememberNavController()

    NavHost(navController, startDestination = "taskList") {
        composable("taskList") {
            TaskListScreen(
                onAddTask = { navController.navigate("taskCreation") },
                onEditTask = { /* Navigate to edit screen */ }
            )
        }
        composable("taskCreation") {
            TaskCreationScreen(
                onTaskCreated = { navController.popBackStack() }
            )
        }
    }
}
