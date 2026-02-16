package com.example.domain.get_forecast_use_case

import com.example.core.Result
import com.example.domain.models.ForecastLocation

interface GetForecastUseCase {
    suspend operator fun invoke(
        city: String,
        days: Int = 7
    ): Result<ForecastLocation>
}
