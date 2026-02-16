package com.example.domain.repository

import com.example.core.Result
import com.example.domain.models.ForecastLocation

interface WeatherRepository {
    suspend fun getForecast(city: String, days: Int): Result<ForecastLocation>
}
