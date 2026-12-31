package com.agricultureai.app.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.agricultureai.app.data.ApiProvider
import com.agricultureai.app.data.LocationProvider
import com.agricultureai.app.data.WeatherResponse
import com.agricultureai.app.ui.theme.*
import kotlinx.coroutines.launch

private data class WeatherPlace(
    val name: String,
    val lat: Double,
    val lon: Double
)

private val weatherPlaces = listOf(
    WeatherPlace("Nakuru, Kenya", -0.3031, 36.0800),
    WeatherPlace("Gilgil, Kenya", -0.4950, 36.3100),
    WeatherPlace("Naivasha, Kenya", -0.7172, 36.4310),
    WeatherPlace("Nairobi, Kenya", -1.2921, 36.8219),
    WeatherPlace("Eldoret, Kenya", 0.5143, 35.2698),
    WeatherPlace("Mombasa, Kenya", -4.0435, 39.6682)
)

@Composable
fun WeatherScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selected by remember {
        mutableStateOf(weatherPlaces.first())
    }

    var weather by remember {
        mutableStateOf<WeatherResponse?>(null)
    }

    var loading by remember { mutableStateOf(false) }
    var locating by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var locationStatus by remember {
        mutableStateOf("Selected location")
    }
    var placeMenu by remember { mutableStateOf(false) }

    fun load(place: WeatherPlace) {
        loading = true
        error = null

        scope.launch {
            try {
                weather = ApiProvider.assistant.weather(
                    place.lat,
                    place.lon,
                    place.name
                )
            } catch (e: Exception) {
                error = "Weather data couldn't be loaded. Check your connection and retry."
            } finally {
                loading = false
            }
        }
    }

    // Obtain a fresh phone GPS fix.
    // This function is declared before the permission launcher
    // so that the callback can safely reference it.
    fun fetchPhoneLocation() {
        locating = true
        error = null

        scope.launch {
            try {
                val provider = LocationProvider(context)

                val fix = provider.currentLocation()
                    ?: provider.lastKnownLocation()

                if (fix == null) {
                    error = "The phone couldn't obtain a location fix. Turn on Location and try again, or choose a location manually."
                } else {
                    val phonePlace = WeatherPlace(
                        name = "Phone location (±${fix.accuracyMeters?.toInt() ?: "?"} m)",
                        lat = fix.latitude,
                        lon = fix.longitude
                    )

                    selected = phonePlace
                    locationStatus = "Using phone GPS"
                    load(phonePlace)
                }
            } catch (e: SecurityException) {
                error = "Location permission is needed to use the phone's location."
            } catch (e: Exception) {
                error = "Unable to obtain your phone location. Please try again."
            } finally {
                locating = false
            }
        }
    }

    // Runtime permission callback.
    val locationPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val granted = result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                result[Manifest.permission.ACCESS_COARSE_LOCATION] == true

        if (granted) {
            fetchPhoneLocation()
        } else {
            error = "Location permission was declined. Choose a location manually."
        }
    }

    // Check permission before attempting GPS.
    fun requestPhoneLocation() {
        val fine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val coarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (fine || coarse) {
            fetchPhoneLocation()
        } else {
            locationPermission.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    LaunchedEffect(Unit) {
        load(selected)
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(Color(0xFF020A06))
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF103B23),
                            Color(0xFF04150C),
                            Color(0xFF020704)
                        ),
                        radius = 1200f
                    )
                )
        )

        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 15.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            // HEADER
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = NeonGreen
                    )
                }

                Column(Modifier.weight(1f)) {
                    Text(
                        "Weather & Climate",
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold
                    )

                    Text(
                        "Farm-focused weather intelligence",
                        color = SecondaryText,
                        fontSize = 11.sp
                    )
                }

                IconButton(
                    onClick = { load(selected) },
                    enabled = !loading
                ) {
                    Icon(
                        Icons.Default.Refresh,
                        contentDescription = "Refresh weather",
                        tint = NeonGreen
                    )
                }
            }

            // CURRENT WEATHER
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xD90C2B1A)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        NeonGreen.copy(alpha = 0.65f),
                        RoundedCornerShape(22.dp)
                    )
            ) {
                Column(
                    Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box {
                            OutlinedButton(
                                onClick = { placeMenu = true }
                            ) {
                                Icon(
                                    Icons.Default.LocationOn,
                                    contentDescription = null,
                                    tint = NeonGreen
                                )

                                Spacer(Modifier.width(5.dp))

                                Text(
                                    selected.name,
                                    color = Color.White,
                                    fontSize = 11.sp
                                )

                                Icon(
                                    Icons.Default.ArrowDropDown,
                                    contentDescription = null,
                                    tint = NeonGreen
                                )
                            }

                            DropdownMenu(
                                expanded = placeMenu,
                                onDismissRequest = {
                                    placeMenu = false
                                }
                            ) {
                                weatherPlaces.forEach { place ->
                                    DropdownMenuItem(
                                        text = { Text(place.name) },
                                        onClick = {
                                            selected = place
                                            locationStatus = "Manually selected"
                                            placeMenu = false
                                            load(place)
                                        }
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.weight(1f))

                        TextButton(
                            onClick = { requestPhoneLocation() },
                            enabled = !locating
                        ) {
                            if (locating) {
                                CircularProgressIndicator(
                                    Modifier.size(15.dp),
                                    strokeWidth = 2.dp,
                                    color = NeonGreen
                                )
                            } else {
                                Icon(
                                    Icons.Default.MyLocation,
                                    contentDescription = null,
                                    tint = NeonGreen
                                )
                            }

                            Text(
                                "GPS",
                                color = NeonGreen,
                                fontSize = 11.sp
                            )
                        }
                    }

                    Text(
                        locationStatus,
                        color = SecondaryText,
                        fontSize = 10.sp
                    )

                    when {
                        loading -> {
                            LinearProgressIndicator(
                                Modifier.fillMaxWidth(),
                                color = NeonGreen
                            )

                            Text(
                                "Retrieving current weather…",
                                color = SecondaryText,
                                fontSize = 12.sp
                            )
                        }

                        weather != null -> {
                            val data = weather!!

                            Text(
                                "${data.temperature_c.toInt()}°C",
                                color = Color.White,
                                fontSize = 48.sp,
                                fontWeight = FontWeight.ExtraBold
                            )

                            Text(
                                "Feels like ${data.apparent_temperature_c.toInt()}°C",
                                color = Color.White,
                                fontSize = 13.sp
                            )

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                MetricPill(
                                    "Humidity",
                                    "${data.humidity_percent}%"
                                )

                                MetricPill(
                                    "Rain now",
                                    "${data.precipitation_mm} mm"
                                )

                                MetricPill(
                                    "Wind",
                                    "${data.wind_speed_kmh} km/h"
                                )
                            }

                            Text(
                                "Weather code: ${data.weather_code}",
                                color = SecondaryText,
                                fontSize = 10.sp
                            )

                            Text(
                                "Observed ${data.observed_at} • Source: ${data.source}",
                                color = SecondaryText,
                                fontSize = 9.sp
                            )
                        }

                        else -> {
                            Text(
                                error ?: "No weather data available.",
                                color = Color(0xFFFFD17A),
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }

            // FARM WEATHER GUIDANCE
            WeatherSection(
                title = "Farm weather guidance",
                body = "Current observations help with planning, but they do not establish conditions across every field. Check local conditions before weather-sensitive work."
            )

            // FORECAST
            WeatherSection(
                title = "Forecast",
                body = "A reliable hourly and seven-day forecast is not yet exposed by the current backend endpoint. Forecast cards will appear once that endpoint is implemented. No forecast values are fabricated."
            )

            // AGRICULTURAL CLIMATE
            WeatherSection(
                title = "Agri-climate metrics",
                body = "Soil moisture, evapotranspiration, dew point and UV index require additional verified data sources. They are not inferred from the current weather observation."
            )

            if (error != null) {
                Text(
                    error!!,
                    color = Color(0xFFFFC17A),
                    fontSize = 11.sp
                )
            }

            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun MetricPill(
    label: String,
    value: String
) {
    Column(
        Modifier
            .width(104.dp)
            .background(
                Color(0x552B513A),
                RoundedCornerShape(9.dp)
            )
            .padding(8.dp)
    ) {
        Text(
            label,
            color = SecondaryText,
            fontSize = 9.sp
        )

        Text(
            value,
            color = Color.White,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun WeatherSection(
    title: String,
    body: String
) {
    Column(
        Modifier
            .fillMaxWidth()
            .background(
                Color(0xD9091E13),
                RoundedCornerShape(17.dp)
            )
            .border(
                1.dp,
                GreenBorder,
                RoundedCornerShape(17.dp)
            )
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            title,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp
        )

        Text(
            body,
            color = SecondaryText,
            fontSize = 11.sp,
            lineHeight = 16.sp
        )
    }
}
