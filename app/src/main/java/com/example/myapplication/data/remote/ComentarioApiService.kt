package com.example.myapplication.data.remote

import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ComentarioApiService {
    // CONSULTAR (GET)
    @GET("comentarios")
    suspend fun getComentarios(
        @Query("obraId") obraId: String
    ): List<ComentarioDto>

    // CREAR (POST)
    @POST("comentarios")
    suspend fun createComentario(
        @Body comentario: ComentarioRequestDto
    ): ComentarioDto

    // ACTUALIZAR (PUT)
    @PUT("comentarios/{id}")
    suspend fun updateComentario(
        @Path("id") id: String,
        @Body comentario: ComentarioRequestDto
    ): ComentarioDto

    // ELIMINAR (DELETE)
    @DELETE("comentarios/{id}")
    suspend fun deleteComentario(
        @Path("id") id: String
    ): ComentarioDto
}
