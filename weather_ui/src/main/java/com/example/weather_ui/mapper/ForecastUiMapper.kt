package com.example.weather_ui.mapper

import com.example.core.mapper.Mapper
import com.example.core.utils.getFullUrl
import com.example.core.utils.orDefault
import com.example.core.utils.roundToString
import com.example.core.utils.toDayOfWeek
import com.example.core.utils.toHour
import com.example.domain.models.Condition
import com.example.domain.models.CurrentWeather
import com.example.domain.models.Day
import com.example.domain.models.Forecast
import com.example.domain.models.ForecastDay
import com.example.domain.models.ForecastLocation
import com.example.domain.models.Hour
import com.example.weather_ui.models.ConditionUi
import com.example.weather_ui.models.CurrentWeatherUi
import com.example.weather_ui.models.DayWeatherUi
import com.example.weather_ui.models.ForecastDayUi
import com.example.weather_ui.models.ForecastLocationUi
import com.example.weather_ui.models.HourWeatherUi
import javax.inject.Inject

class ForecastUiMapper @Inject constructor() : Mapper<ForecastLocation, ForecastLocationUi> {

    override fun map(data: ForecastLocation): ForecastLocationUi {
        return ForecastLocationUi(
            city = data.location?.name.orDefault(),
            forecast = mapForecast(data.forecast),
            current = mapCurrentWeather(data.current)
        )
    }

    private fun mapForecast(forecast: Forecast?) =
        forecast?.forecastDay?.map {
            mapForecastDay(it)
        } ?: emptyList()

    private fun mapForecastDay(day: ForecastDay?): ForecastDayUi =
        ForecastDayUi(
            date = day?.date.orDefault(),
            dayOfWeek = day?.dateEpoch.toDayOfWeek(),
            day = mapDay(day?.day),
            hour = day?.hour?.map { mapHour(it) } ?: emptyList()
        )

    private fun mapDay(day: Day?): DayWeatherUi {
        return DayWeatherUi(
            avgTempC = day?.avgTempC.roundToString(),
            condition = mapCondition(day?.condition)
        )
    }

    private fun mapHour(hour: Hour?): HourWeatherUi {
        return HourWeatherUi(
            hourFormatted = hour?.timeEpoch.toHour(),
            tempC = hour?.tempC.roundToString(),
            condition = mapCondition(hour?.condition),
            humidity = hour?.humidity?.toString().orDefault()
        )
    }

    private fun mapCurrentWeather(current: CurrentWeather?): CurrentWeatherUi {
        return CurrentWeatherUi(
            tempC = current?.tempC.roundToString(),
            condition = mapCondition(current?.condition)
        )
    }

    private fun mapCondition(condition: Condition?): ConditionUi {
        return ConditionUi(
            text = condition?.text.orDefault(),
            icon = condition?.icon.getFullUrl()
        )
    }
}
