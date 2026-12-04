package com.example.myapplication.data.remote

// Respuesta de /public/collection/v1.1/search. objectIDs llega null cuando no hay resultados.
data class MetBusquedaDto(
    val total: Int?,
    val objectIDs: List<Int>?
)

// Respuesta de /public/collection/v1/objects/{id}
data class MetObjetoDto(
    val objectID: Int?,
    val title: String?,
    val artistDisplayName: String?,
    val objectDate: String?,
    val medium: String?,
    val department: String?,
    val objectURL: String?
)
