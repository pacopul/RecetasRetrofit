package net.azarquiel.recetasretrofit.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import net.azarquiel.recetasretrofit.R
import net.azarquiel.recetasretrofit.model.Ingrediente
import net.azarquiel.recetasretrofit.model.Paso
import net.azarquiel.recetasretrofit.service.WebAccess
import net.azarquiel.recetasretrofit.viewmodel.MainViewModel

@Composable
fun DetailScreen(navController: NavHostController, viewModel: MainViewModel) {
    Scaffold(
        containerColor = colorResource(id = R.color.azulo),
        topBar = { DetailTopBar(navController, viewModel) },
        content = { padding ->
            DetailContent(padding, viewModel)
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailTopBar(navController: NavHostController, viewModel: MainViewModel) {
    val title = viewModel.recetaSelected?.nombre ?: "Detalle de Receta"
    val receta = viewModel.recetaSelected
    val usuarioLogged by viewModel.usuarioLogged.collectAsState()
    val favoritosIds by viewModel.favoritosIds.collectAsState()
    val context = LocalContext.current

    val isFavorite = receta != null && favoritosIds.contains(receta.id)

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
        actions = {
            if (receta != null) {
                IconButton(
                    onClick = {
                        if (usuarioLogged == null) {
                            Toast.makeText(
                                context,
                                "Debes iniciar sesión para añadir a favoritos",
                                Toast.LENGTH_SHORT
                            ).show()
                        } else {
                            viewModel.toggleFavorito(receta.id) { _, msg ->
                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Favorito",
                        tint = if (isFavorite) Color.Red else colorResource(id = R.color.azulc)
                    )
                }
            }
        },
        colors = topAppBarColors(
            containerColor = colorResource(id = R.color.azulo),
            titleContentColor = colorResource(id = R.color.azulc)
        )
    )
}

@Composable
fun DetailContent(
    padding: PaddingValues,
    viewModel: MainViewModel
) {
    val receta = viewModel.recetaSelected
    val ingredientes by viewModel.ingredientes.collectAsState()
    val pasos by viewModel.pasos.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding),
        contentPadding = PaddingValues(16.dp)
    ) {
        // Cabecera de la receta
        receta?.let {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = colorResource(id = R.color.azulc)
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (it.imagen.isNotEmpty()) {
                            AsyncImage(
                                model = "${WebAccess.IMG_URL}${it.imagen}",
                                contentDescription = it.nombre,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(180.dp)
                                    .clip(RoundedCornerShape(8.dp)),
                                contentScale = ContentScale.Crop
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                        }
                        Text(
                            text = it.nombre,
                            color = colorResource(id = R.color.azulo),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }

        // Sección Ingredientes
        item {
            Text(
                text = "Ingredientes",
                color = colorResource(id = R.color.azulc),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }

        items(items = ingredientes) { ingrediente ->
            CardIngrediente(ingrediente = ingrediente)
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Pasos de preparación",
                color = colorResource(id = R.color.azulc),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }

        itemsIndexed(items = pasos) { index, paso ->
            CardPaso(numero = index + 1, paso = paso)
        }
    }
}

@Composable
fun CardIngrediente(ingrediente: Ingrediente) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = colorResource(id = R.color.azulc)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            // Primera Row: Viñeta y Nombre del ingrediente
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "• ",
                    color = colorResource(id = R.color.azulo),
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = ingrediente.nombre,
                    color = colorResource(id = R.color.azulo),
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold
                )
            }
            // Segunda Row: Cantidad del ingrediente
            if (ingrediente.cantidad.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, top = 2.dp)
                ) {
                    Text(
                        text = ingrediente.cantidad,
                        color = colorResource(id = R.color.azulo),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}

@Composable
fun CardPaso(numero: Int, paso: Paso) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = colorResource(id = R.color.azulc)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Text(
                text = "$numero. ",
                color = colorResource(id = R.color.azulo),
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = paso.descripcion,
                color = colorResource(id = R.color.azulo),
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
