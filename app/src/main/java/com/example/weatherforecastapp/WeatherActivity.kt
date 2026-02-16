package com.example.weatherforecastapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.weather_ui.composables.WeatherScreen
import com.example.weather_ui.view_model.ForecastEvent
import com.example.weather_ui.view_model.ForecastIntent
import com.example.weather_ui.view_model.ForecastViewModel
import com.example.weatherforecastapp.location_helper.LocationHelper
import com.example.weatherforecastapp.ui.composables.LocationPermission
import com.example.weatherforecastapp.ui.composables.SearchBar
import com.example.weatherforecastapp.ui.theme.WeatherForecastAppTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import javax.inject.Inject

@AndroidEntryPoint
class WeatherActivity : ComponentActivity() {

    @Inject
    lateinit var locationHelper: LocationHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.isAppearanceLightStatusBars = true
        controller.isAppearanceLightNavigationBars = true

        setContent {
            WeatherForecastAppTheme {
                val viewModel: ForecastViewModel = hiltViewModel()
                val snackbarHostState = remember { SnackbarHostState() }

                CollectOneTimeEvents(viewModel, snackbarHostState)

                Scaffold(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.safeDrawing),
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    topBar = {
                        TopBar(
                            onQueryChange = {
                                viewModel.onIntent(ForecastIntent.SearchCity(it))
                            },
                            onMyLocationClick = {
                                viewModel.onIntent(ForecastIntent.CurrentLocation)
                            })
                    }
                ) { innerPadding ->
                    LocationPermission(locationHelper) {
                        viewModel.onIntent(ForecastIntent.SearchCity(it))
                    }
                    WeatherScreen(innerPadding = innerPadding)
                }
            }
        }
    }

    @Composable
    private fun TopBar(
        onQueryChange: (String) -> Unit,
        onMyLocationClick: () -> Unit
    ) = SearchBar(
        onQueryChange = onQueryChange,
        onMyLocationClick = onMyLocationClick
    )

    @Composable
    private fun CollectOneTimeEvents(
        viewModel: ForecastViewModel,
        snackbarHostState: SnackbarHostState
    ) {
        var showPermissionDialog by remember { mutableStateOf(false) }

        LaunchedEffect(Unit) {
            viewModel.events.collectLatest { event ->
                when (event) {
                    is ForecastEvent.ShowError -> {
                        snackbarHostState.showSnackbar(
                            message = event.message,
                            duration = SnackbarDuration.Short
                        )
                    }

                    ForecastEvent.ShowCurrentLocationWeather -> showPermissionDialog = true
                }
            }
        }

        if (showPermissionDialog) {
            LocationPermission(locationHelper) { city ->
                viewModel.onIntent(ForecastIntent.SearchCity(city))
                showPermissionDialog = false
            }
        }
    }
}
