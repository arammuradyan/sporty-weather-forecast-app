package com.example.weather_ui.models

data class ForecastLocationUi(
    val city: String,
    val forecast: List<ForecastDayUi>,
    val current: CurrentWeatherUi
)

data class ForecastDayUi(
    val date: String,
    val dayOfWeek: String,
    val day: DayWeatherUi,
    val hour: List<HourWeatherUi>
)

data class DayWeatherUi(
    val avgTempC: String,
    val condition: ConditionUi
)

data class CurrentWeatherUi(
    val tempC: String,
    val condition: ConditionUi
)

data class HourWeatherUi(
    val hourFormatted: String,
    val tempC: String,
    val condition: ConditionUi,
    val humidity: String
)

data class ConditionUi(
    val text: String,
    val icon: String
)
