package com.example.myapplication.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// Punto único de configuración de red. Cada API tiene su propio Retrofit.
object RetrofitClient {
    // API propia (MockAPI). REEMPLAZA esta URL por la de tu proyecto MockAPI (ver README).
    private const val MUSA_API_URL = "https://6b121650346a7b14ea74a3f8.mockapi.io/MusaZX/"

    // API externa independiente: colección abierta de The Met (sin clave).
    private const val MET_API_URL = "https://collectionapi.metmuseum.org/"

    private val musaRetrofit: Retrofit = Retrofit.Builder()
        .baseUrl(MUSA_API_URL)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private val metRetrofit: Retrofit = Retrofit.Builder()
        .baseUrl(MET_API_URL)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val comentariosApi: ComentarioApiService = musaRetrofit.create(ComentarioApiService::class.java)
    val metApi: MetApiService = metRetrofit.create(MetApiService::class.java)
}
