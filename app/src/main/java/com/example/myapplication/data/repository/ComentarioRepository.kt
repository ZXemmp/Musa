package com.example.myapplication.data.repository

import com.example.myapplication.data.remote.ComentarioApiService
import com.example.myapplication.data.remote.ComentarioDto
import com.example.myapplication.data.remote.ComentarioRequestDto
import com.example.myapplication.model.Comentario

class ComentarioRepository(
    private val api: ComentarioApiService
) {
    suspend fun getComentarios(obraId: Int): List<Comentario> =
        api.getComentarios(obraId.toString())
            .mapNotNull { it.toComentario() }
            .filter { it.obraId == obraId }

    suspend fun crear(obraId: Int, userId: Long, autor: String, texto: String, calificacion: Int) {
        api.createComentario(
            ComentarioRequestDto(
                obraId = obraId.toString(),
                userId = userId.toString(),
                autor = autor,
                texto = texto,
                calificacion = calificacion
            )
        )
    }

    suspend fun actualizar(comentario: Comentario, texto: String, calificacion: Int) {
        api.updateComentario(
            id = comentario.id,
            comentario = ComentarioRequestDto(
                obraId = comentario.obraId.toString(),
                userId = comentario.userId,
                autor = comentario.autor,
                texto = texto,
                calificacion = calificacion
            )
        )
    }

    suspend fun eliminar(comentario: Comentario) {
        api.deleteComentario(comentario.id)
    }

    private fun ComentarioDto.toComentario(): Comentario? {
        val idRemoto = id ?: return null
        val obra = obraId?.toIntOrNull() ?: return null
        return Comentario(
            id = idRemoto,
            obraId = obra,
            userId = userId.orEmpty(),
            autor = autor?.takeIf { it.isNotBlank() } ?: "Visitante",
            texto = texto.orEmpty(),
            calificacion = calificacion ?: 0
        )
    }
}
