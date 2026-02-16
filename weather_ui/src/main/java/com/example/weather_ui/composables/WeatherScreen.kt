package com.example.weather_ui.composables

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.weather_ui.R
import com.example.weather_ui.models.ConditionUi
import com.example.weather_ui.models.CurrentWeatherUi
import com.example.weather_ui.models.DayWeatherUi
import com.example.weather_ui.models.ForecastDayUi
import com.example.weather_ui.models.ForecastLocationUi
import com.example.weather_ui.models.HourWeatherUi
import com.example.weather_ui.view_model.ForecastIntent
import com.example.weather_ui.view_model.ForecastUiState
import com.example.weather_ui.view_model.ForecastViewModel

@Composable
fun WeatherScreen(
    viewModel: ForecastViewModel = hiltViewModel(),
    innerPadding: PaddingValues
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    WeatherScreenContent(state, innerPadding, onRefresh = { viewModel.onIntent(ForecastIntent.Refresh) })
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatherScreenContent(
    state: ForecastUiState,
    innerPadding: PaddingValues,
    onRefresh: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.bg),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.3f))
        )
        var refreshing by remember { mutableStateOf(false) }

        PullToRefreshBox(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = innerPadding.calculateTopPadding()),
            isRefreshing = refreshing,
            onRefresh = {
                refreshing = true
                onRefresh()
            }
        ) {
            val scrollState = rememberScrollState()
            refreshing = false
            when (state) {
                is ForecastUiState.Loading -> {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(dimensionResource(id = R.dimen.progress_indicator_size))
                    )
                }

                is ForecastUiState.Error -> {
                    Text(
                        modifier = Modifier
                            .align(Alignment.Center),
                        text = stringResource(id = R.string.error_text),
                        textAlign = TextAlign.Center
                    )
                }

                is ForecastUiState.Success -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(dimensionResource(id = R.dimen.padding_medium))
                            .verticalScroll(scrollState)
                            .align(Alignment.Center)
                    ) {
                        val data = state.data
                        val forecast = data.forecast
                        Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.spacer_height_medium)))
                        LocationHeader(city = data.city)

                        Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.spacer_height_large)))
                        CurrentWeather(data.current)

                        Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.spacer_height_large)))
                        DailyForecastCard(dayForecast = forecast)

                        Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.spacer_height_medium)))
                        WeeklyForecastCard(forecast)
                        Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.spacer_height_medium)))
                    }
                }
            }
        }
    }
}

@Composable
fun LocationHeader(
    city: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Icon(
            painter = painterResource(id = R.drawable.ic_location),
            contentDescription = stringResource(id = R.string.location_content_description),
            tint = Color.White,
            modifier = Modifier.size(dimensionResource(id = R.dimen.icon_size_medium))
        )
        Spacer(modifier = Modifier.size(dimensionResource(id = R.dimen.padding_small)))
        Text(
            text = city,
            color = Color.White,
            fontSize = dimensionResource(id = R.dimen.font_size_headline).value.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.size(dimensionResource(id = R.dimen.padding_small)))
    }
}

@Composable
fun CurrentWeather(currentWeather: CurrentWeatherUi) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = LocalContext.current.getString(R.string.temperature_format, currentWeather.tempC),
            color = Color.White,
            fontSize = dimensionResource(id = R.dimen.font_size_display).value.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = currentWeather.condition.text,
            color = Color.White,
            fontSize = dimensionResource(id = R.dimen.font_size_headline).value.sp
        )
    }
}

@Composable
fun DailyForecastCard(dayForecast: List<ForecastDayUi>) {
    val currentDayForecast = dayForecast.firstOrNull() ?: return
    val gradient = Brush.verticalGradient(
        colors = listOf(
            colorResource(id = R.color.white_transparent_90),
            colorResource(id = R.color.white_transparent_60)
        )
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(dimensionResource(id = R.dimen.card_corner_radius)))
            .background(gradient)
            .padding(dimensionResource(id = R.dimen.padding_medium))
    ) {
        Text(
            text = stringResource(id = R.string.daily_forecast_prefix) + currentDayForecast.date,
            color = Color.White,
            fontSize = dimensionResource(id = R.dimen.font_size_body).value.sp
        )
        Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.spacer_height_medium)))
        HourlyForecast(currentDayForecast)
        Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.spacer_height_medium)))
        Text(
            text = stringResource(id = R.string.daily_forecast_title),
            color = Color.White,
            fontSize = dimensionResource(id = R.dimen.font_size_body).value.sp,
            modifier = Modifier.align(Alignment.End)
        )
    }
}

@Composable
fun HourlyForecast(dayForecast: ForecastDayUi) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_large))
    ) {
        items(dayForecast.hour) { data ->
            HourlyForecastItem(
                time = data.hourFormatted,
                icon = data.condition.icon,
                temperature = LocalContext.current.getString(R.string.temperature_format, data.tempC),
                humidity = data.humidity
            )
        }
    }
}

@Composable
fun HourlyForecastItem(
    time: String,
    icon: String,
    temperature: String,
    humidity: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_small))
    ) {
        Text(
            text = time,
            color = Color.White,
            fontSize = dimensionResource(id = R.dimen.font_size_body).value.sp
        )
        WeatherIcon(
            iconUrl = icon,
            modifier = Modifier.size(dimensionResource(id = R.dimen.icon_size_large))
        )
        Text(
            text = temperature,
            color = Color.White,
            fontSize = dimensionResource(id = R.dimen.font_size_title).value.sp,
            fontWeight = FontWeight.Bold
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                painter = painterResource(id = R.drawable.ic_water_drop),
                contentDescription = stringResource(id = R.string.precipitation_content_description),
                tint = Color.White,
                modifier = Modifier.size(dimensionResource(id = R.dimen.icon_size_small))
            )
            Spacer(modifier = Modifier.size(dimensionResource(id = R.dimen.padding_extra_small)))
            Text(
                text = LocalContext.current.getString(R.string.percent_format, humidity),
                color = Color.White,
                fontSize = dimensionResource(id = R.dimen.font_size_caption).value.sp
            )
        }
    }
}

@Composable
fun WeeklyForecastCard(days: List<ForecastDayUi>) {
    val gradient = Brush.verticalGradient(
        colors = listOf(
            colorResource(id = R.color.white_transparent_90),
            colorResource(id = R.color.white_transparent_60)
        )
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(dimensionResource(id = R.dimen.card_corner_radius)))
            .background(gradient)
            .padding(dimensionResource(id = R.dimen.padding_medium))
    ) {
        Text(
            text = stringResource(id = R.string.weekly_forecast_title),
            color = Color.White,
            fontSize = dimensionResource(id = R.dimen.font_size_body).value.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.spacer_height_medium)))
        WeeklyForecast(days)
    }
}

@Composable
fun WeeklyForecast(days: List<ForecastDayUi>) {
    Column(
        verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.spacer_height_medium))
    ) {
        days.forEach {
            WeeklyForecastItem(it)
        }
    }
}

@Composable
fun WeeklyForecastItem(data: ForecastDayUi) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = data.dayOfWeek,
            color = Color.White,
            fontSize = dimensionResource(id = R.dimen.font_size_body_large).value.sp,
            modifier = Modifier.weight(2f)
        )
        WeatherIcon(
            iconUrl = data.day.condition.icon,
            modifier = Modifier
                .size(dimensionResource(id = R.dimen.icon_size_large))
                .weight(1f)
        )
        Text(
            text = LocalContext.current.getString(R.string.temperature_format, data.day.avgTempC),
            color = Color.White,
            fontSize = dimensionResource(id = R.dimen.font_size_body_large).value.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun WeatherIcon(iconUrl: String, modifier: Modifier = Modifier) {
    if (iconUrl.isEmpty()) return
    val imageRequest = ImageRequest
        .Builder(LocalContext.current)
        .data(iconUrl)
        .crossfade(true)
        .build()
    AsyncImage(
        model = imageRequest,
        contentDescription = stringResource(id = R.string.weather_icon_content_description),
        modifier = modifier,
        contentScale = ContentScale.Fit
    )
}

@Preview(showBackground = true)
@Composable
fun WeatherScreenPreview() {
    val sampleData = ForecastUiState.Success(
        ForecastLocationUi(
            city = "New York",
            current = CurrentWeatherUi(
                tempC = "15",
                condition = ConditionUi(text = "Sunny", icon = "https://cdn.weatherapi.com/weather/64x64/day/113.png"),
            ),
            forecast = listOf(
                ForecastDayUi(
                    date = "2024-05-21",
                    dayOfWeek = "Tuesday",
                    day = DayWeatherUi(
                        avgTempC = "18",
                        condition = ConditionUi(
                            text = "Partly cloudy",
                            icon = "https://cdn.weatherapi.com/weather/64x64/day/116.png"
                        )
                    ),
                    hour = listOf(
                        HourWeatherUi(
                            hourFormatted = "12:00",
                            tempC = "17",
                            condition = ConditionUi(
                                text = "Sunny",
                                icon = "//https:cdn.weatherapi.com/weather/64x64/day/113.png"
                            ),
                            humidity = "60"
                        ),
                        HourWeatherUi(
                            hourFormatted = "15:00",
                            tempC = "19",
                            condition = ConditionUi(
                                text = "Sunny",
                                icon = "//https:cdn.weatherapi.com/weather/64x64/day/113.png"
                            ),
                            humidity = "55"
                        )
                    )
                )
            )
        )
    )
    WeatherScreenContent(sampleData, PaddingValues(), {})
}
