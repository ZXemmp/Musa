package com.example.myapplication.data.remote

data class WeatherResponseDto(
    val current: CurrentWeatherDto?
)

data class CurrentWeatherDto(
    val time: String?,
    val temperature_2m: Double?,
    val weather_code: Int?
)
