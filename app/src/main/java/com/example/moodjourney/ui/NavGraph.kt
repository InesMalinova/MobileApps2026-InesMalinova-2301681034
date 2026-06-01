package com.example.moodjourney.ui

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

@Composable
fun NavGraph(viewModel: MoodViewModel) {
    val navController = rememberNavController()
    val entries = viewModel.allEntries

    NavHost(
        navController = navController,
        startDestination = "home_screen"
    ) {

        composable("home_screen") {
            HomeScreen(
                entries = entries,
                onNavigateToAddEdit = { navController.navigate(Screen.AddEdit.createRoute()) },
                onNavigateToDetail = { entryId -> navController.navigate(Screen.Detail.createRoute(entryId)) }
            )
        }


        composable(
            route = Screen.AddEdit.ROUTE,
            arguments = listOf(navArgument("entryId") { type = NavType.IntType; defaultValue = -1 })
        ) { backStackEntry ->
            val entryId = backStackEntry.arguments?.getInt("entryId") ?: -1
            AddEditScreen(
                entryId = entryId,
                viewModel = viewModel,
                entries = entries,
                onNavigateBack = { navController.popBackStack() }
            )
        }


        composable(
            route = Screen.Detail.ROUTE,
            arguments = listOf(navArgument("entryId") { type = NavType.IntType })
        ) { backStackEntry ->
            val entryId = backStackEntry.arguments?.getInt("entryId") ?: -1
            DetailScreen(
                entryId = entryId,
                viewModel = viewModel,
                entries = entries,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToEdit = { id -> navController.navigate(Screen.AddEdit.createRoute(id)) }
            )
        }
    }
}