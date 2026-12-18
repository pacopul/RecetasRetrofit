package net.azarquiel.recetasretrofit.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import net.azarquiel.recetasretrofit.screens.CategoriasScreen
import net.azarquiel.recetasretrofit.screens.DetailScreen
import net.azarquiel.recetasretrofit.screens.RecetasScreen
import net.azarquiel.recetasretrofit.screens.SubcategoriasScreen
import net.azarquiel.recetasretrofit.viewmodel.MainViewModel

@Composable
fun AppNavigation(viewModel: MainViewModel) {
    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = AppScreens.CategoriasScreen.route
    ) {
        composable(AppScreens.CategoriasScreen.route) {
            CategoriasScreen(navController, viewModel)
        }
        composable(AppScreens.SubcategoriasScreen.route) {
            SubcategoriasScreen(navController, viewModel)
        }
        composable(AppScreens.RecetasScreen.route) {
            RecetasScreen(navController, viewModel)
        }
        composable(AppScreens.DetailScreen.route) {
            DetailScreen(navController, viewModel)
        }
    }
}

sealed class AppScreens(val route: String) {
    object CategoriasScreen : AppScreens(route = "CategoriasScreen")
    object SubcategoriasScreen : AppScreens(route = "SubcategoriasScreen")
    object RecetasScreen : AppScreens(route = "RecetasScreen")
    object DetailScreen : AppScreens(route = "DetailScreen")
}
