package com.example.myapplication.data.repository

import com.example.myapplication.data.remote.WeatherApiService
import com.example.myapplication.model.ClimaActual

class ClimaRepository(
    private val api: WeatherApiService
) {
    // Devuelve null si la API responde sin datos de clima.
    suspend fun getClimaActual(): ClimaActual? {
        val actual = api.getClimaActual(
            latitude = MUSEO_LATITUD,
            longitude = MUSEO_LONGITUD,
            current = "temperature_2m,weather_code",
            timezone = "auto"
        ).current ?: return null

        val temperatura = actual.temperature_2m ?: return null
        return ClimaActual(
            temperatura = temperatura,
            codigo = actual.weather_code ?: -1,
            hora = actual.time.orEmpty()
        )
    }

    companion object {
        // Coordenadas aproximadas de Cali. Ajústalas a la ubicación real del museo.
        private const val MUSEO_LATITUD = 3.4516
        private const val MUSEO_LONGITUD = -76.5320
    }
}
