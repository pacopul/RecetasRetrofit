package net.azarquiel.recetasretrofit.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults.topAppBarColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import net.azarquiel.recetasretrofit.R
import net.azarquiel.recetasretrofit.model.Subcategoria
import net.azarquiel.recetasretrofit.navigation.AppScreens
import net.azarquiel.recetasretrofit.viewmodel.MainViewModel

@Composable
fun SubcategoriasScreen(navController: NavHostController, viewModel: MainViewModel) {
    Scaffold(
        containerColor = colorResource(id = R.color.azulo),
        topBar = { SubcategoriasTopBar(navController, viewModel) },
        content = { padding ->
            SubcategoriasContent(padding, navController, viewModel)
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubcategoriasTopBar(navController: NavHostController, viewModel: MainViewModel) {
    val title = viewModel.categoriaSelected?.nombre ?: "Subcategorías"
    TopAppBar(
        title = { Text(text = title) },
        navigationIcon = {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Atrás",
                    tint = colorResource(id = R.color.azulc)
                )
            }
        },
        colors = topAppBarColors(
            containerColor = colorResource(id = R.color.azulo),
            titleContentColor = colorResource(id = R.color.azulc)
        )
    )
}

@Composable
fun SubcategoriasContent(
    padding: PaddingValues,
    navController: NavHostController,
    viewModel: MainViewModel
) {
    val subcategorias by viewModel.subcategorias.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(vertical = 4.dp)
        ) {
            items(items = subcategorias) { subcategoria ->
                CardSubcategoria(
                    subcategoria = subcategoria,
                    onClick = {
                        viewModel.subcategoriaSelected = subcategoria
                        viewModel.getRecetasBySubcategoria(subcategoria.id)
                        navController.navigate(AppScreens.RecetasScreen.route)
                    }
                )
            }
        }
    }
}

@Composable
fun CardSubcategoria(subcategoria: Subcategoria, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = colorResource(id = R.color.azulc)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = subcategoria.nombre,
                color = colorResource(id = R.color.azulo),
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}
