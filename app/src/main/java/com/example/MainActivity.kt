package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.AppDatabase
import com.example.data.ProjectRepository
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.RunPreviewScreen
import com.example.ui.screens.StudioEditorScreen
import com.example.ui.theme.AppForgeTheme
import com.example.ui.viewmodel.HomeViewModel
import com.example.ui.viewmodel.StudioEditorViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppForgeTheme {
                AppForgeNavRoot()
            }
        }
    }
}

private object Routes {
    const val HOME = "home"
    const val EDITOR = "editor/{projectId}"
    const val RUN = "run/{projectId}"

    fun editor(projectId: Long) = "editor/$projectId"
    fun run(projectId: Long) = "run/$projectId"
}

@Composable
private fun AppForgeNavRoot() {
    val context = LocalContext.current.applicationContext
    val repository = remember {
        val db = AppDatabase.getInstance(context)
        ProjectRepository(db.appProjectDao(), context)
    }
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.HOME
    ) {
        composable(Routes.HOME) {
            val homeViewModel: HomeViewModel = viewModel(
                factory = HomeViewModel.Factory(repository)
            )
            HomeScreen(
                viewModel = homeViewModel,
                onOpenProject = { projectId ->
                    navController.navigate(Routes.editor(projectId))
                },
                onRunProject = { projectId ->
                    navController.navigate(Routes.run(projectId))
                }
            )
        }

        composable(
            route = Routes.EDITOR,
            arguments = listOf(navArgument("projectId") { type = NavType.LongType })
        ) { backStackEntry ->
            val projectId = backStackEntry.arguments?.getLong("projectId") ?: return@composable
            val editorViewModel: StudioEditorViewModel = viewModel(
                key = "editor_$projectId",
                factory = StudioEditorViewModel.Factory(projectId, repository, context)
            )
            StudioEditorScreen(
                viewModel = editorViewModel,
                onBack = { navController.popBackStack() },
                onRunApp = { id -> navController.navigate(Routes.run(id)) }
            )
        }

        composable(
            route = Routes.RUN,
            arguments = listOf(navArgument("projectId") { type = NavType.LongType })
        ) { backStackEntry ->
            val projectId = backStackEntry.arguments?.getLong("projectId") ?: return@composable
            RunPreviewScreen(
                projectId = projectId,
                repository = repository,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
