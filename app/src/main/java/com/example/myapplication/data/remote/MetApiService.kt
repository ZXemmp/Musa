package com.example.myapplication.data.remote

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

// API externa: colección abierta de The Met Museum (Nueva York). GET, sin clave.
// La búsqueda usa v1.1: la v1 fue retirada el 2026-10-01.
interface MetApiService {
    @GET("public/collection/v1.1/search")
    suspend fun buscar(
        @Query("q") termino: String,
        @Query("hasImages") hasImages: Boolean
    ): MetBusquedaDto

    @GET("public/collection/v1/objects/{id}")
    suspend fun getObjeto(
        @Path("id") id: Int
    ): MetObjetoDto
}
