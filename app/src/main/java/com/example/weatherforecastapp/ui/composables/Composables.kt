package com.example.weatherforecastapp.ui.composables

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresPermission
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.content.ContextCompat
import com.example.core.utils.emptyString
import com.example.weatherforecastapp.R
import com.example.weatherforecastapp.location_helper.LocationHelper
import com.example.weatherforecastapp.ui.theme.WeatherForecastAppTheme

@Composable
fun LocationPermission(
    locationHelper: LocationHelper,
    onCityReceived: (String) -> Unit
) {
    val context = LocalContext.current
    val launcher =
        rememberLauncherForActivityResult(contract = ActivityResultContracts.RequestPermission()) { isGranted ->
            if (isGranted) {
                getCurrentCity(locationHelper, onCityReceived)
            } else {
                onCityReceived(LocationHelper.DEFAULT_CITY)
            }
        }

    LaunchedEffect(Unit) {
        val permissionStatus =
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            )
        if (permissionStatus == PackageManager.PERMISSION_GRANTED) {
            getCurrentCity(locationHelper, onCityReceived)
        } else {
            launcher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }
}

@RequiresPermission(allOf = [Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION])
private fun getCurrentCity(
    locationHelper: LocationHelper,
    onCityReceived: (String) -> Unit
) {
    locationHelper.getCurrentCity { city ->
        onCityReceived(city)
    }
}

@Composable
fun SearchBar(
    onQueryChange: (String) -> Unit,
    onMyLocationClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
    ) {
        var query by rememberSaveable { mutableStateOf("") }

        TextField(
            value = query,
            onValueChange = {
                query = it
                onQueryChange(it)
            },
            modifier = Modifier
                .padding(dimensionResource(id = R.dimen.search_bar_padding))
                .height(dimensionResource(id = R.dimen.search_bar_height)).weight(1f),
            placeholder = { Text(stringResource(id = R.string.search_placeholder)) },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = stringResource(id = R.string.search_content_description)
                )
            },
            singleLine = true,
            shape = RoundedCornerShape(dimensionResource(id = R.dimen.search_bar_corner_radius)),
            colors = TextFieldDefaults.colors(
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color.Black,
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                disabledIndicatorColor = Color.Transparent
            )
        )
        MyLocationIconButton {
            query = emptyString()
            onMyLocationClick()
        }
    }

}

@Composable
fun MyLocationIconButton(
    onMyLocationClick: () -> Unit
) {
    IconButton(
        onClick = onMyLocationClick,
        modifier = Modifier
            .padding(end = dimensionResource(id = R.dimen.search_bar_padding))
            .background(color = Color.White, shape = CircleShape)
            .wrapContentSize()
    ) {
        Icon(
            imageVector = Icons.Filled.MyLocation,
            contentDescription = "",
            tint = MaterialTheme.colorScheme.primary
        )
    }
}

@Preview(showBackground = true)
@Composable
fun SearchBarPreview() {
    WeatherForecastAppTheme {
        SearchBar(onQueryChange = {}){}
    }
}
