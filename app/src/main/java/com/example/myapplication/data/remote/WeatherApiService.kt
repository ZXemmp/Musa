package com.example.myapplication.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

interface WeatherApiService {
    // Clima actual para planear la visita (GET, sin clave)
    @GET("v1/forecast")
    suspend fun getClimaActual(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String,
        @Query("timezone") timezone: String
    ): WeatherResponseDto
}
