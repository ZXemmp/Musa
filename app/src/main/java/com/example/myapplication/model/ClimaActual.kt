package com.example.myapplication.model

data class ClimaActual(
    val temperatura: Double,
    val codigo: Int,
    val hora: String
) {
    // Códigos WMO que devuelve Open-Meteo
    val descripcion: String
        get() = when (codigo) {
            0 -> "Despejado"
            1, 2 -> "Parcialmente nublado"
            3 -> "Nublado"
            45, 48 -> "Niebla"
            in 51..67, in 80..82 -> "Lluvia o llovizna"
            in 71..77, 85, 86 -> "Nieve"
            in 95..99 -> "Tormenta"
            else -> "Condición variable"
        }

    val esLluvioso: Boolean
        get() = codigo in 51..67 || codigo in 80..82 || codigo in 95..99
}
