package com.example.domain.get_forecast_use_case

import com.example.core.Result
import com.example.domain.models.ForecastLocation
import com.example.domain.repository.WeatherRepository
import javax.inject.Inject

class GetForecastUseCaseImpl @Inject constructor(
    private val repository: WeatherRepository
) : GetForecastUseCase {

    override suspend fun invoke(
        city: String,
        days: Int
    ): Result<ForecastLocation> {
        return repository.getForecast(city, days)
    }
}
