package com.example.weather_ui.di

import com.example.domain.get_forecast_use_case.GetForecastUseCase
import com.example.domain.get_forecast_use_case.GetForecastUseCaseImpl
import com.example.domain.repository.WeatherRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent

@Module
@InstallIn(ViewModelComponent::class)
object GetForecastUseCaseModule {

    @Provides
    fun provideGetForecastUseCase(repository: WeatherRepository): GetForecastUseCase {
        return GetForecastUseCaseImpl(repository)
    }

}
