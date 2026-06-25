package hr.ferit.zanzovko.dz4

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import hr.ferit.zanzovko.dz4.ui.login.LoginScreen
import hr.ferit.zanzovko.dz4.ui.taskedit.EditTaskScreen
import hr.ferit.zanzovko.dz4.ui.tasklist.TaskListScreen
import hr.ferit.zanzovko.dz4.ui.theme.DZ3Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DZ3Theme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    TaskieApp()
                }
            }
        }
    }
}

@Composable
fun TaskieApp() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "login"
    ) {
        composable(route = "login") {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate("task_list") {
                        popUpTo("login") { inclusive = true }
                    }
                }
            )
        }

        composable(route = "task_list") {
            TaskListScreen(
                onAddClick = {
                    navController.navigate("task_edit")
                },
                onTaskClick = { taskId ->
                    navController.navigate("task_edit?taskId=${Uri.encode(taskId)}")
                }
            )
        }

        composable(
            route = "task_edit?taskId={taskId}",
            arguments = listOf(
                navArgument("taskId") {
                    type = NavType.StringType
                    defaultValue = ""
                }
            )
        ) { backStackEntry ->
            val taskId = backStackEntry.arguments?.getString("taskId").orEmpty()

            EditTaskScreen(
                taskId = taskId,
                onBackClick = { navController.popBackStack() },
                onSaveSuccess = { navController.popBackStack() }
            )
        }
    }
}
