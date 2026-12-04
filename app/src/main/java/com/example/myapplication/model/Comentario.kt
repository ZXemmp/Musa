package com.example.myapplication.model

data class Comentario(
    val id: String,
    val obraId: Int,
    val userId: String,
    val autor: String,
    val texto: String,
    val calificacion: Int
)
