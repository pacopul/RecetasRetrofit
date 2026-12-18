package net.azarquiel.recetasretrofit.service

import net.azarquiel.recetasretrofit.model.Favorito
import net.azarquiel.recetasretrofit.model.Receta
import net.azarquiel.recetasretrofit.model.Respuesta
import net.azarquiel.recetasretrofit.model.Usuario
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.HTTP
import retrofit2.http.POST
import retrofit2.http.Path

interface RecetasService {
    @GET("categorias")
    suspend fun getCategorias(): Response<Respuesta>

    @GET("subcategorias")
    suspend fun getSubcategorias(): Response<Respuesta>

    @GET("categoria/{idcategoria}/subcategorias")
    suspend fun getSubcategoriasByCategoria(@Path("idcategoria") idcategoria: Int): Response<Respuesta>

    @GET("subcategoria/{idsubcategoria}/recetas")
    suspend fun getRecetasBySubcategoria(@Path("idsubcategoria") idsubcategoria: Int): Response<Respuesta>

    @GET("receta/{idreceta}/ingredientes")
    suspend fun getIngredientesByReceta(@Path("idreceta") idreceta: Int): Response<Respuesta>

    @GET("receta/{idreceta}/pasos")
    suspend fun getPasosByReceta(@Path("idreceta") idreceta: Int): Response<Respuesta>

    @POST("login")
    suspend fun login(@Body usuario: Usuario): Response<Respuesta>

    @POST("registro")
    suspend fun register(@Body usuario: Usuario): Response<Respuesta>

    @GET("usuario/{idusuario}/favoritos")
    suspend fun getFavoritosByUsuario(@Path("idusuario") idusuario: Int): Response<Respuesta>

    @POST("favorito")
    suspend fun addFavorito(@Body favorito: Favorito): Response<Respuesta>

    @HTTP(method = "DELETE", path = "favorito", hasBody = true)
    suspend fun deleteFavorito(@Body favorito: Favorito): Response<Respuesta>

    @POST("receta")
    suspend fun newReceta(@Body receta: Receta): Response<Respuesta>
}
