package com.agricultureai.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.agricultureai.app.data.ApiProvider
import com.agricultureai.app.data.WeatherResponse
import com.agricultureai.app.ui.ScreenHeader
import com.agricultureai.app.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun WeatherScreen(
    latitude: Double,
    longitude: Double,
    location: String
) {
    var weather by remember { mutableStateOf<WeatherResponse?>(null) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    fun refresh() {
        loading = true
        error = null
        scope.launch {
            try {
                weather = ApiProvider.assistant.weather(latitude, longitude, location)
            } catch (_: Exception) {
                error = "Weather service is temporarily unavailable. Check your connection and retry."
            } finally {
                loading = false
            }
        }
    }

    LaunchedEffect(latitude, longitude) { refresh() }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        ScreenHeader("Weather Intelligence", "Weather observations for $location")
        if (loading) LinearProgressIndicator(Modifier.fillMaxWidth(), color = NeonGreen)
        weather?.let { data ->
            Card(colors = CardDefaults.cardColors(containerColor = SurfaceGreen)) {
                Column(Modifier.padding(18.dp)) {
                    Text("${data.temperature_c}°C", color = PrimaryText,
                        style = MaterialTheme.typography.displayMedium)
                    Text("Feels like ${data.apparent_temperature_c}°C", color = SecondaryText)
                    Spacer(Modifier.height(12.dp))
                    Text("Humidity: ${data.humidity_percent}%", color = PrimaryText)
                    Text("Precipitation: ${data.precipitation_mm} mm", color = PrimaryText)
                    Text("Wind: ${data.wind_speed_kmh} km/h", color = PrimaryText)
                    Spacer(Modifier.height(8.dp))
                    Text("Observed ${data.observed_at} • ${data.source}",
                        color = SecondaryText, style = MaterialTheme.typography.bodySmall)
                }
            }
            Text(
                "Farm planning note: these are current weather observations, not a guarantee of conditions on every part of your farm. Consider local field conditions before scheduling spraying, irrigation or other weather-sensitive work.",
                color = SecondaryText
            )
        }
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        OutlinedButton(onClick = { refresh() }) {
            Icon(Icons.Default.Refresh, null)
            Spacer(Modifier.width(6.dp))
            Text("Refresh weather")
        }
    }
}
