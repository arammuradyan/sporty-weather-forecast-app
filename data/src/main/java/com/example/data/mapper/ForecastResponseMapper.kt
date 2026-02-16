package com.example.data.mapper

import com.example.data.models.ForecastDayDto
import com.example.data.models.ForecastDto
import com.example.data.models.ForecastResponseDto
import com.example.data.models.HourDto
import com.example.data.models.LocationDto
import com.example.core.mapper.Mapper
import com.example.core.utils.emptyString
import com.example.data.models.ConditionDto
import com.example.data.models.CurrentWeatherDto
import com.example.data.models.DayDto
import com.example.domain.models.Condition
import com.example.domain.models.CurrentWeather
import com.example.domain.models.Day
import com.example.domain.models.Forecast
import com.example.domain.models.ForecastDay
import com.example.domain.models.ForecastLocation
import com.example.domain.models.Hour
import com.example.domain.models.Location
import javax.inject.Inject

class ForecastResponseMapper @Inject constructor(): Mapper<ForecastResponseDto, ForecastLocation> {

    override fun map(data: ForecastResponseDto): ForecastLocation {
        return ForecastLocation(
            location = data.location?.let { mapLocation(it) },
            forecast = data.forecast?.let { mapForecast(it) },
            current = mapCurrentWeather(data.current)
        )
    }

    private fun mapLocation(dto: LocationDto): Location {
        return Location(
            name = dto.name,
            lat = dto.lat,
            lon = dto.lon
        )
    }

    private fun mapForecast(dto: ForecastDto): Forecast {
        return Forecast(
            forecastDay = dto.forecastDay?.map { it?.let { mapForecastDay(it) } }
        )
    }

    private fun mapForecastDay(dto: ForecastDayDto): ForecastDay {
        return ForecastDay(
            date = dto.date,
            dateEpoch = dto.dateEpoch,
            day = dto.day?.let { mapDay(it) },
            hour = dto.hour?.map { it?.let { mapHour(it) } }
        )
    }

    private fun mapDay(dto: DayDto): Day {
        return Day(
            avgTempC = dto.avgTempC,
            condition = mapCondition(dto.condition)
        )
    }

    private fun mapHour(dto: HourDto): Hour {
        return Hour(
            timeEpoch = dto.timeEpoch,
            tempC = dto.tempC,
            condition = mapCondition(dto.condition),
            humidity = dto.humidity
        )
    }

    private fun mapCurrentWeather(dto: CurrentWeatherDto?): CurrentWeather {
        return CurrentWeather(
            tempC = dto?.tempC,
            condition = mapCondition(dto?.condition)
        )
    }

    private fun mapCondition(dto: ConditionDto?): Condition {
        return Condition(
            text = dto?.text ?: emptyString(),
            icon = dto?.icon ?: emptyString()
        )
    }
}
