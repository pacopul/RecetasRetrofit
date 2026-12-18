package net.azarquiel.recetasretrofit.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.filled.Favorite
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import net.azarquiel.recetasretrofit.R
import net.azarquiel.recetasretrofit.model.Receta
import net.azarquiel.recetasretrofit.navigation.AppScreens
import net.azarquiel.recetasretrofit.service.WebAccess
import net.azarquiel.recetasretrofit.viewmodel.MainViewModel

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack

@Composable
fun RecetasScreen(navController: NavHostController, viewModel: MainViewModel) {
    Scaffold(
        containerColor = colorResource(id = R.color.azulo),
        topBar = { RecetasTopBar(navController, viewModel) },
        content = { padding ->
            RecetasContent(padding, navController, viewModel)
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecetasTopBar(navController: NavHostController, viewModel: MainViewModel) {
    val title = if (viewModel.mostrandoFavoritos) {
        "Mis favoritos"
    } else {
        viewModel.subcategoriaSelected?.nombre ?: "Recetas"
    }
    TopAppBar(
        title = { Text(text = title) },
        navigationIcon = {
            IconButton(
                onClick = {
                    viewModel.mostrandoFavoritos = false
                    navController.popBackStack()
                }
            ) {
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
fun RecetasContent(
    padding: PaddingValues,
    navController: NavHostController,
    viewModel: MainViewModel
) {
    val recetas by viewModel.recetas.collectAsState()
    val recetasFavoritas by viewModel.recetasFavoritas.collectAsState()
    val usuarioLogged by viewModel.usuarioLogged.collectAsState()
    val favoritosIds by viewModel.favoritosIds.collectAsState()
    val recetasMostradas = if (viewModel.mostrandoFavoritos) recetasFavoritas else recetas

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(vertical = 4.dp)
        ) {
            if (viewModel.mostrandoFavoritos && recetasMostradas.isEmpty()) {
                item {
                    Text(
                        text = "No tienes recetas favoritas",
                        color = colorResource(id = R.color.azulc),
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
            items(items = recetasMostradas) { receta ->
                CardReceta(
                    receta = receta,
                    isFavorite = usuarioLogged != null && favoritosIds.contains(receta.id),
                    onClick = {
                        viewModel.recetaSelected = receta
                        viewModel.getIngredientesByReceta(receta.id)
                        viewModel.getPasosByReceta(receta.id)
                        navController.navigate(AppScreens.DetailScreen.route)
                    }
                )
            }
        }
    }
}

@Composable
fun CardReceta(receta: Receta, isFavorite: Boolean, onClick: () -> Unit) {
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
            if (receta.imagen.isNotEmpty()) {
                AsyncImage(
                    model = "${WebAccess.IMG_URL}${receta.imagen}",
                    contentDescription = receta.nombre,
                    modifier = Modifier
                        .size(70.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.width(16.dp))
            }
            Text(
                text = receta.nombre,
                color = colorResource(id = R.color.azulo),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f)
            )
            if (isFavorite) {
                Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = "Receta favorita",
                    tint = Color.Red
                )
            }
        }
    }
}
