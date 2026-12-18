package net.azarquiel.recetasretrofit.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import net.azarquiel.recetasretrofit.model.Categoria
import net.azarquiel.recetasretrofit.model.Favorito
import net.azarquiel.recetasretrofit.model.Ingrediente
import net.azarquiel.recetasretrofit.model.Paso
import net.azarquiel.recetasretrofit.model.Receta
import net.azarquiel.recetasretrofit.model.Subcategoria
import net.azarquiel.recetasretrofit.model.Usuario
import net.azarquiel.recetasretrofit.service.WebAccess

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val service = WebAccess.recetasService

    var categoriaSelected: Categoria? = null
    var subcategoriaSelected: Subcategoria? = null
    var recetaSelected: Receta? = null
    var mostrandoFavoritos = false

    private val _usuarioLogged = MutableStateFlow<Usuario?>(null)
    val usuarioLogged: StateFlow<Usuario?> = _usuarioLogged

    private val _favoritosIds = MutableStateFlow<Set<Int>>(emptySet())
    val favoritosIds: StateFlow<Set<Int>> = _favoritosIds

    private val _recetasFavoritas = MutableStateFlow<List<Receta>>(emptyList())
    val recetasFavoritas: StateFlow<List<Receta>> = _recetasFavoritas

    private val _categorias = MutableStateFlow<List<Categoria>>(emptyList())
    val categorias: StateFlow<List<Categoria>> = _categorias

    private val _subcategorias = MutableStateFlow<List<Subcategoria>>(emptyList())
    val subcategorias: StateFlow<List<Subcategoria>> = _subcategorias

    private val _recetas = MutableStateFlow<List<Receta>>(emptyList())
    val recetas: StateFlow<List<Receta>> = _recetas

    private val _ingredientes = MutableStateFlow<List<Ingrediente>>(emptyList())
    val ingredientes: StateFlow<List<Ingrediente>> = _ingredientes

    private val _pasos = MutableStateFlow<List<Paso>>(emptyList())
    val pasos: StateFlow<List<Paso>> = _pasos

    init {
        getCategorias()
    }

    fun getCategorias() {
        viewModelScope.launch {
            val response = service.getCategorias()
            if (response.isSuccessful) {
                _categorias.value = response.body()?.categorias ?: emptyList()
            }
        }
    }

    fun getSubcategoriasByCategoria(idCategoria: Int) {
        viewModelScope.launch {
            val response = service.getSubcategoriasByCategoria(idCategoria)
            if (response.isSuccessful) {
                _subcategorias.value = response.body()?.subcategorias ?: emptyList()
            }
        }
    }

    fun getRecetasBySubcategoria(idSubcategoria: Int) {
        viewModelScope.launch {
            val response = service.getRecetasBySubcategoria(idSubcategoria)
            if (response.isSuccessful) {
                _recetas.value = response.body()?.recetas ?: emptyList()
            }
        }
    }

    fun getIngredientesByReceta(idReceta: Int) {
        viewModelScope.launch {
            val response = service.getIngredientesByReceta(idReceta)
            if (response.isSuccessful) {
                _ingredientes.value = response.body()?.ingredientes ?: emptyList()
            }
        }
    }

    fun getPasosByReceta(idReceta: Int) {
        viewModelScope.launch {
            val response = service.getPasosByReceta(idReceta)
            if (response.isSuccessful) {
                _pasos.value = response.body()?.pasos ?: emptyList()
            }
        }
    }

    fun login(nick: String, pass: String, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            try {
                val response = service.login(Usuario(nick = nick, pass = pass))
                if (response.isSuccessful) {
                    val user = response.body()?.usuario
                    if (user != null && user.id > 0) {
                        _usuarioLogged.value = user
                        getFavoritosByUsuario(user.id) { loaded, message ->
                            val resultMessage = if (loaded) {
                                "Bienvenido, ${user.nick}"
                            } else {
                                "Bienvenido, ${user.nick}. $message"
                            }
                            onResult(true, resultMessage)
                        }
                    } else {
                        onResult(false, "Usuario o contraseña incorrectos")
                    }
                } else {
                    onResult(false, "Error de inicio de sesión: ${response.code()}")
                }
            } catch (e: Exception) {
                onResult(false, "Error de conexión: ${e.message}")
            }
        }
    }

    fun register(nick: String, pass: String, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            try {
                val response = service.register(Usuario(nick = nick, pass = pass))
                if (response.isSuccessful) {
                    val user = response.body()?.usuario
                    if (user != null && user.id > 0) {
                        _usuarioLogged.value = user
                        getFavoritosByUsuario(user.id) { loaded, message ->
                            val resultMessage = if (loaded) {
                                "Usuario registrado con éxito"
                            } else {
                                "Usuario registrado con éxito. $message"
                            }
                            onResult(true, resultMessage)
                        }
                    } else {
                        onResult(false, "Error en el registro")
                    }
                } else {
                    onResult(false, "Error al registrar usuario: ${response.code()}")
                }
            } catch (e: Exception) {
                onResult(false, "Error de conexión: ${e.message}")
            }
        }
    }

    fun logout() {
        _usuarioLogged.value = null
        _favoritosIds.value = emptySet()
        _recetasFavoritas.value = emptyList()
    }

    fun getFavoritosByUsuario(
        idUsuario: Int,
        onResult: ((Boolean, String) -> Unit)? = null
    ) {
        viewModelScope.launch {
            try {
                val response = service.getFavoritosByUsuario(idUsuario)
                if (response.isSuccessful) {
                    val recetas = response.body()?.recetas ?: emptyList()
                    _recetasFavoritas.value = recetas
                    _favoritosIds.value = recetas.map { it.id }.toSet()
                    onResult?.invoke(true, "")
                } else {
                    onResult?.invoke(false, "No se pudieron cargar los favoritos (${response.code()})")
                }
            } catch (e: Exception) {
                onResult?.invoke(false, "Error de conexión al cargar favoritos: ${e.message}")
            }
        }
    }

    fun toggleFavorito(idReceta: Int, onResult: ((Boolean, String) -> Unit)? = null) {
        val user = _usuarioLogged.value
        if (user == null || user.id <= 0) {
            onResult?.invoke(false, "Debes iniciar sesión para guardar favoritos")
            return
        }

        val isFav = _favoritosIds.value.contains(idReceta)
        val favorito = Favorito(idusuario = user.id, idreceta = idReceta)

        viewModelScope.launch {
            try {
                if (isFav) {
                    val response = service.deleteFavorito(favorito)
                    if (response.isSuccessful) {
                        _favoritosIds.value = _favoritosIds.value - idReceta
                        _recetasFavoritas.value = _recetasFavoritas.value.filterNot { it.id == idReceta }
                        onResult?.invoke(true, "Receta eliminada de favoritos")
                    } else {
                        onResult?.invoke(false, "Error al quitar de favoritos")
                    }
                } else {
                    val response = service.addFavorito(favorito)
                    if (response.isSuccessful) {
                        _favoritosIds.value = _favoritosIds.value + idReceta
                        recetaSelected
                            ?.takeIf { it.id == idReceta }
                            ?.let { receta ->
                                _recetasFavoritas.value = (_recetasFavoritas.value + receta)
                                    .distinctBy { it.id }
                            }
                        onResult?.invoke(true, "Receta añadida a favoritos")
                    } else {
                        onResult?.invoke(false, "Error al añadir a favoritos")
                    }
                }
            } catch (e: Exception) {
                onResult?.invoke(false, "Error de red: ${e.message}")
            }
        }
    }
}
