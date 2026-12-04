package com.example.myapplication.data.remote

data class ComentarioDto(
    val id: String?,
    val obraId: String?,
    val userId: String?,
    val autor: String?,
    val texto: String?,
    val calificacion: Int?
)

data class ComentarioRequestDto(
    val obraId: String,
    val userId: String,
    val autor: String,
    val texto: String,
    val calificacion: Int
)
