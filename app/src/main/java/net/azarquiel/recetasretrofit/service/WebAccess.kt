package net.azarquiel.recetasretrofit.service

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object WebAccess {
    const val BASE_URL = "http://localhost/api/apirecetas/"
    const val IMG_URL = "http://localhost/api/apirecetas"

    val recetasService: RecetasService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(RecetasService::class.java)
    }
}
