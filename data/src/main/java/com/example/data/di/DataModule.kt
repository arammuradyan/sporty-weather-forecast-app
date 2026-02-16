package com.example.data.di

import com.example.core.dispatcher_providers.DispatcherProvider
import com.example.data.api.ApiConfig
import com.example.data.api.WeatherApiService
import com.example.data.mapper.ForecastResponseMapper
import com.example.data.repository.WeatherRepositoryImpl
import com.example.domain.repository.WeatherRepository
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DataModule {

    private const val BASE_URL = "https://api.weatherapi.com/"

    @OptIn(ExperimentalSerializationApi::class)
    @Provides
    @Singleton
    fun provideJson() = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
        explicitNulls = false
    }

    @Provides
    @Singleton
    fun provideRetrofit(json: Json): Retrofit =
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()


    @Provides
    @Singleton
    fun provideWeatherService(retrofit: Retrofit): WeatherApiService =
        retrofit.create(WeatherApiService::class.java)

    @Provides
    @Singleton
    fun provideWeatherRepository(
        api: WeatherApiService,
        apiConfig: ApiConfig,
        mapper: ForecastResponseMapper,
        dispatcherProvider: DispatcherProvider,
        json: Json
    ): WeatherRepository =
        WeatherRepositoryImpl(
            api = api,
            apiConfig = apiConfig,
            mapper = mapper,
            dispatcherProvider = dispatcherProvider,
            json = json
        )
}
