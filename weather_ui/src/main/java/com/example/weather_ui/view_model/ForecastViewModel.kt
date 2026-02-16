package com.example.weather_ui.view_model

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.Result
import com.example.core.dispatcher_providers.DispatcherProvider
import com.example.domain.get_forecast_use_case.GetForecastUseCase
import com.example.weather_ui.mapper.ForecastUiMapper
import com.example.weather_ui.models.ForecastLocationUi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class ForecastIntent {
    data class SearchCity(val city: String) : ForecastIntent()
    data object CurrentLocation : ForecastIntent()
    data object Refresh : ForecastIntent()
}

sealed class ForecastUiState {
    data object Loading : ForecastUiState()
     data class Success(val data: ForecastLocationUi) : ForecastUiState()
    data class Error(val message: String) : ForecastUiState()
}

sealed class ForecastEvent {
    data class ShowError(val message: String) : ForecastEvent()
    data object ShowCurrentLocationWeather : ForecastEvent()
}

@OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
@HiltViewModel
class ForecastViewModel @Inject constructor(
    private val getForecastUseCase: GetForecastUseCase,
    private val mapper: ForecastUiMapper,
    private val dispatcherProvider: DispatcherProvider
) : ViewModel() {

    private val _state = MutableStateFlow<ForecastUiState>(ForecastUiState.Loading)
    val state: StateFlow<ForecastUiState> = _state

    private val _searchIntents = MutableSharedFlow<String>(extraBufferCapacity = 1)
    private val _actionIntents = MutableSharedFlow<ForecastIntent>(extraBufferCapacity = 1)

    private val _events = MutableSharedFlow<ForecastEvent>()
    val events: SharedFlow<ForecastEvent> = _events

    init {
        // Handle search with debounce
        viewModelScope.launch(dispatcherProvider.mainDispatcher) {
            _searchIntents
                .debounce(DEBOUNCE_DELAY)
                .distinctUntilChanged()
                .flatMapLatest { city -> searchCity(city) }
                .catch { handleError(it) }
                .collect { _state.value = it }
        }

        // Handle actions immediately
        viewModelScope.launch(dispatcherProvider.mainDispatcher) {
            _actionIntents
                .flatMapLatest { intent ->
                    when (intent) {
                        is ForecastIntent.CurrentLocation -> showCurrentLocationWeather()
                        is ForecastIntent.Refresh -> refresh()
                        else -> flow {}
                    }
                }
                .catch { handleError(it) }
                .collect { _state.value = it }
        }
    }

    fun onIntent(intent: ForecastIntent) {
        viewModelScope.launch(dispatcherProvider.mainDispatcher) {
            when (intent) {
                is ForecastIntent.SearchCity -> _searchIntents.emit(intent.city)
                else -> _actionIntents.emit(intent)
            }
        }
    }

    private fun searchCity(city: String): Flow<ForecastUiState> = flow {
        if (city.isBlank()) return@flow
        emit(ForecastUiState.Loading)
        when (val result = getForecastUseCase(city)) {
            is Result.Success -> emit(ForecastUiState.Success(mapper.map(result.data)))
            is Result.Error -> emit(ForecastUiState.Error(result.message))
        }
    }.onEach { state ->
        if (state is ForecastUiState.Error) {
            _events.emit(ForecastEvent.ShowError(state.message))
        }
    }

    private fun showCurrentLocationWeather(): Flow<ForecastUiState> = flow {
        _events.emit(ForecastEvent.ShowCurrentLocationWeather)
    }

    private fun refresh(): Flow<ForecastUiState> {
        val currentCity = (_state.value as? ForecastUiState.Success)?.data?.city ?: DEFAULT_CITY
        return searchCity(currentCity)
    }

    private suspend fun handleError(e: Throwable) {
        val message = e.message ?: UNKNOWN_ERROR
        _state.value = ForecastUiState.Error(message)
        _events.emit(ForecastEvent.ShowError(message))
    }

    companion object {
        private const val DEBOUNCE_DELAY = 500L
        private const val UNKNOWN_ERROR = "Unknown error"
        private const val DEFAULT_CITY = "London"
    }
}
