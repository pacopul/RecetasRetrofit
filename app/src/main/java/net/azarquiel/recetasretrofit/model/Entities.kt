package net.azarquiel.recetasretrofit.model

data class Categoria(
    var id: Int = 0,
    var nombre: String = "",
    var url: String = "",
    var imagen: String = ""
)

data class Subcategoria(
    var id: Int = 0,
    var nombre: String = "",
    var url: String = "",
    var idcategoria: Int = 0
)

data class Receta(
    var id: Int = 0,
    var imagen: String = "",
    var nombre: String = "",
    var url: String = "",
    var idsubcategoria: Int = 0
)

data class Ingrediente(
    var id: Int = 0,
    var idingrediente: Int = 0,
    var nombre: String = "",
    var cantidad: String = ""
)

data class Paso(
    var id: Int = 0,
    var idreceta: Int = 0,
    var descripcion: String = ""
)

data class Usuario(
    var id: Int = 0,
    var nick: String = "",
    var pass: String = ""
)

data class Favorito(
    var id: Int = 0,
    var idusuario: Int = 0,
    var idreceta: Int = 0
)

data class Respuesta(
    val categorias: List<Categoria>? = null,
    val subcategorias: List<Subcategoria>? = null,
    val recetas: List<Receta>? = null,
    val receta: Receta? = null,
    val ingredientes: List<Ingrediente>? = null,
    val pasos: List<Paso>? = null,
    val favorito: Favorito? = null,
    val usuario: Usuario? = null
)
