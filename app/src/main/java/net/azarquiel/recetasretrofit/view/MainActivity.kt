package net.azarquiel.recetasretrofit.view

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import net.azarquiel.recetasretrofit.navigation.AppNavigation
import net.azarquiel.recetasretrofit.ui.theme.RecetasRetrofitTheme
import net.azarquiel.recetasretrofit.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: MainViewModel = viewModel()
            RecetasRetrofitTheme {
                AppNavigation(viewModel)
            }
        }
    }
}


