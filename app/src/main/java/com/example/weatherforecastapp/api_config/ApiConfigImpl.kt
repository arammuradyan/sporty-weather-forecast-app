package com.example.weatherforecastapp.api_config

import com.example.data.api.ApiConfig
import com.example.weatherforecastapp.BuildConfig
import javax.inject.Inject

class ApiConfigImpl @Inject constructor() : ApiConfig {
    override val apiKey: String = BuildConfig.WEATHER_API_KEY
}
