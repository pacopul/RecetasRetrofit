package net.azarquiel.recetasretrofit.screens

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults.topAppBarColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import net.azarquiel.recetasretrofit.R
import net.azarquiel.recetasretrofit.model.Categoria
import net.azarquiel.recetasretrofit.navigation.AppScreens
import net.azarquiel.recetasretrofit.service.WebAccess
import net.azarquiel.recetasretrofit.viewmodel.MainViewModel

@Composable
fun CategoriasScreen(navController: NavHostController, viewModel: MainViewModel) {
    var showLoginDialog by remember { mutableStateOf(false) }
    var showRegisterDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = colorResource(id = R.color.azulo),
        topBar = {
            CategoriasTopBar(
                navController = navController,
                viewModel = viewModel,
                onLoginClick = { showLoginDialog = true }
            )
        },
        content = { padding ->
            CategoriasContent(padding, navController, viewModel)
        }
    )

    if (showLoginDialog) {
        LoginDialog(
            viewModel = viewModel,
            onDismiss = { showLoginDialog = false },
            onSwitchToRegister = {
                showLoginDialog = false
                showRegisterDialog = true
            }
        )
    }

    if (showRegisterDialog) {
        RegisterDialog(
            viewModel = viewModel,
            onDismiss = { showRegisterDialog = false },
            onSwitchToLogin = {
                showRegisterDialog = false
                showLoginDialog = true
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoriasTopBar(
    navController: NavHostController,
    viewModel: MainViewModel,
    onLoginClick: () -> Unit
) {
    val usuarioLogged by viewModel.usuarioLogged.collectAsState()
    val context = LocalContext.current

    TopAppBar(
        title = { Text(text = "Categorías") },
        actions = {
            if (usuarioLogged != null) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = usuarioLogged?.nick ?: "",
                        color = colorResource(id = R.color.azulc),
                        modifier = Modifier.padding(end = 4.dp)
                    )
                    IconButton(
                        onClick = {
                            val usuario = usuarioLogged
                            if (usuario != null) {
                                viewModel.getFavoritosByUsuario(usuario.id) { success, message ->
                                    if (success) {
                                        viewModel.mostrandoFavoritos = true
                                        navController.navigate(AppScreens.RecetasScreen.route)
                                    } else {
                                        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                                    }
                                }
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = "Ver recetas favoritas",
                            tint = Color.Red
                        )
                    }
                    IconButton(onClick = { viewModel.logout() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                            contentDescription = "Cerrar sesión",
                            tint = colorResource(id = R.color.azulc)
                        )
                    }
                }
            } else {
                IconButton(onClick = onLoginClick) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Login / Registro",
                        tint = colorResource(id = R.color.azulc)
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
fun CategoriasContent(
    padding: PaddingValues,
    navController: NavHostController,
    viewModel: MainViewModel
) {
    val categorias by viewModel.categorias.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(vertical = 4.dp)
        ) {
            items(items = categorias) { categoria ->
                CardCategoria(
                    categoria = categoria,
                    onClick = {
                        viewModel.categoriaSelected = categoria
                        viewModel.getSubcategoriasByCategoria(categoria.id)
                        navController.navigate(AppScreens.SubcategoriasScreen.route)
                    }
                )
            }
        }
    }
}

@Composable
fun CardCategoria(categoria: Categoria, onClick: () -> Unit) {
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
            if (categoria.imagen.isNotEmpty()) {
                AsyncImage(
                    model = "${WebAccess.IMG_URL}${categoria.imagen}",
                    contentDescription = categoria.nombre,
                    modifier = Modifier
                        .size(60.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.width(16.dp))
            }
            Text(
                text = categoria.nombre,
                color = colorResource(id = R.color.azulo),
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}

@Composable
fun LoginDialog(
    viewModel: MainViewModel,
    onDismiss: () -> Unit,
    onSwitchToRegister: () -> Unit
) {
    var nick by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    val context = LocalContext.current

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "Iniciar Sesión") },
        text = {
            Column {
                OutlinedTextField(
                    value = nick,
                    onValueChange = { nick = it },
                    label = { Text("Nick") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = pass,
                    onValueChange = { pass = it },
                    label = { Text("Contraseña") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))
                TextButton(
                    onClick = onSwitchToRegister,
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text(text = "¿No tienes cuenta? Regístrate aquí")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (nick.isBlank() || pass.isBlank()) {
                        Toast.makeText(context, "Completa todos los campos", Toast.LENGTH_SHORT).show()
                    } else {
                        viewModel.login(nick, pass) { success, msg ->
                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                            if (success) onDismiss()
                        }
                    }
                }
            ) {
                Text("Entrar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

@Composable
fun RegisterDialog(
    viewModel: MainViewModel,
    onDismiss: () -> Unit,
    onSwitchToLogin: () -> Unit
) {
    var nick by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    val context = LocalContext.current

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "Registro de Usuario") },
        text = {
            Column {
                OutlinedTextField(
                    value = nick,
                    onValueChange = { nick = it },
                    label = { Text("Nick") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = pass,
                    onValueChange = { pass = it },
                    label = { Text("Contraseña") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))
                TextButton(
                    onClick = onSwitchToLogin,
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text(text = "¿Ya tienes cuenta? Inicia sesión aquí")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (nick.isBlank() || pass.isBlank()) {
                        Toast.makeText(context, "Completa todos los campos", Toast.LENGTH_SHORT).show()
                    } else {
                        viewModel.register(nick, pass) { success, msg ->
                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                            if (success) onDismiss()
                        }
                    }
                }
            ) {
                Text("Registrar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}
