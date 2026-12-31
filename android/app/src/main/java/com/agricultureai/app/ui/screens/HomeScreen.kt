package com.agricultureai.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.agricultureai.app.data.ApiProvider
import com.agricultureai.app.data.WeatherResponse
import com.agricultureai.app.ui.ScreenHeader
import com.agricultureai.app.ui.theme.*
import kotlinx.coroutines.launch

private data class HomePlace(val name: String, val latitude: Double, val longitude: Double)
private val homePlaces = listOf(
    HomePlace("Nakuru", -0.3031, 36.0800),
    HomePlace("Gilgil", -0.4950, 36.3100),
    HomePlace("Naivasha", -0.7172, 36.4310),
    HomePlace("Nairobi", -1.2921, 36.8219),
    HomePlace("Eldoret", 0.5143, 35.2698),
    HomePlace("Nyeri", -0.4167, 36.9500),
    HomePlace("Meru", 0.0470, 37.6490),
    HomePlace("Kisumu", -0.0917, 34.7680),
    HomePlace("Mombasa", -4.0435, 39.6682)
)

@Composable
fun HomeScreen(
    onAI: () -> Unit,
    onExplore: () -> Unit,
    onFarm: () -> Unit,
    onProfile: () -> Unit = {},
    onWeather: () -> Unit = {},
    onIntelligence: (String) -> Unit = {}
) {
    val scope = rememberCoroutineScope()
    var place by remember { mutableStateOf(homePlaces.first()) }
    var weather by remember { mutableStateOf<WeatherResponse?>(null) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf(false) }
    var placeMenu by remember { mutableStateOf(false) }

    fun refresh() {
        loading = true
        error = false
        scope.launch {
            try {
                weather = ApiProvider.assistant.weather(place.latitude, place.longitude, place.name)
            } catch (_: Exception) {
                error = true
            } finally {
                loading = false
            }
        }
    }
    LaunchedEffect(Unit) { refresh() }

    Box(Modifier.fillMaxSize().background(Color(0xFF020A06))) {
        Box(Modifier.fillMaxSize().background(
            Brush.radialGradient(listOf(Color(0xFF123A22), Color(0xFF06170D), Color(0xFF020805)), radius = 1200f)
        ))
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(15.dp),
            verticalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Spa, null, tint = NeonGreen, modifier = Modifier.size(43.dp))
                Spacer(Modifier.width(9.dp))
                Column(Modifier.weight(1f)) {
                    Text("AGRICULTURE AI", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                    Text("Intelligence for a greener tomorrow", color = SecondaryText, fontSize = 10.sp)
                }
                IconButton(onClick = onProfile) { Icon(Icons.Default.Person, "Profile", tint = NeonGreen) }
            }
            Column(
                Modifier.fillMaxWidth().background(
                    Brush.linearGradient(listOf(Color(0xFF17492A), Color(0xFF071B10))),
                    RoundedCornerShape(22.dp)
                ).border(1.dp, NeonGreen.copy(.6f), RoundedCornerShape(22.dp)).padding(17.dp),
                verticalArrangement = Arrangement.spacedBy(11.dp)
            ) {
                Text("YOUR AGRICULTURAL INTELLIGENCE", color = Gold, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                Text("Good day, Farmer! 🌱", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                Text("Make informed decisions for a thriving farm.", color = Color.White, fontSize = 12.sp)
                Row(
                    Modifier.fillMaxWidth().background(Color(0xAA06130B), RoundedCornerShape(25.dp))
                        .clickable(onClick = onAI).padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.AutoAwesome, null, tint = NeonGreen)
                    Spacer(Modifier.width(8.dp))
                    Text("Ask Agriculture AI anything…", color = Color.White, modifier = Modifier.weight(1f), fontSize = 12.sp)
                    Icon(Icons.Default.ArrowForward, null, tint = NeonGreen)
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                HomeAction("Scan Crop", Icons.Default.CameraAlt, Modifier.weight(1f), onAI)
                HomeAction("Weather", Icons.Default.WbSunny, Modifier.weight(1f), onWeather)
                HomeAction("My Farm", Icons.Default.Agriculture, Modifier.weight(1f), onFarm)
                HomeAction("Explore", Icons.Default.Explore, Modifier.weight(1f), onExplore)
            }

            Column(
                Modifier.fillMaxWidth().background(Color(0xDD0B2416), RoundedCornerShape(19.dp))
                    .border(1.dp, GreenBorder, RoundedCornerShape(19.dp)).padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Weather snapshot", color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    TextButton(onClick = onWeather) { Text("Open page →", color = NeonGreen, fontSize = 11.sp) }
                }
                Box {
                    OutlinedButton(onClick = { placeMenu = true }) {
                        Icon(Icons.Default.LocationOn, null, tint = NeonGreen)
                        Text(place.name, color = Color.White)
                        Icon(Icons.Default.ArrowDropDown, null, tint = NeonGreen)
                    }
                    DropdownMenu(expanded = placeMenu, onDismissRequest = { placeMenu = false }) {
                        homePlaces.forEach { item ->
                            DropdownMenuItem(text = { Text(item.name) }, onClick = {
                                place = item
                                placeMenu = false
                                refresh()
                            })
                        }
                    }
                }
                when {
                    loading -> LinearProgressIndicator(Modifier.fillMaxWidth(), color = NeonGreen)
                    weather != null -> {
                        Text("${weather!!.temperature_c.toInt()}°C", color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.ExtraBold)
                        Text("Feels like ${weather!!.apparent_temperature_c.toInt()}°C", color = SecondaryText, fontSize = 11.sp)
                        Text("Humidity ${weather!!.humidity_percent}%  •  Rain ${weather!!.precipitation_mm} mm  •  Wind ${weather!!.wind_speed_kmh} km/h", color = Color.White, fontSize = 10.sp)
                    }
                    error -> Text("Weather temporarily unavailable.", color = Gold, fontSize = 11.sp)
                    else -> Text("No weather observation available.", color = SecondaryText, fontSize = 11.sp)
                }
            }

            Text("Explore Intelligence", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
            val topics = listOf(
                "Crop Intelligence" to "Crop health and production",
                "Livestock Intelligence" to "Animal care and production",
                "Poultry Intelligence" to "Flock management",
                "Soil Intelligence" to "Soil and nutrients",
                "Aquaculture" to "Fish and water quality",
                "Farm Management" to "Farm records and planning"
            )
            topics.chunked(2).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    row.forEach { (title, subtitle) ->
                        Column(
                            Modifier.weight(1f).background(Color(0xDD10291A), RoundedCornerShape(15.dp))
                                .border(1.dp, GreenBorder, RoundedCornerShape(15.dp))
                                .clickable { onIntelligence(title) }.padding(12.dp)
                        ) {
                            Icon(Icons.Default.Spa, null, tint = NeonGreen)
                            Spacer(Modifier.height(6.dp))
                            Text(title, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text(subtitle, color = SecondaryText, fontSize = 10.sp)
                        }
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                HomeAction("Market Insights", Icons.Default.ShowChart, Modifier.weight(1f), onExplore)
                HomeAction("Agri Academy", Icons.Default.School, Modifier.weight(1f)) { onIntelligence("Agri Academy") }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun HomeAction(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier,
    action: () -> Unit
) {
    Column(
        modifier.height(76.dp).background(Color(0xDD10291A), RoundedCornerShape(13.dp))
            .border(1.dp, GreenBorder, RoundedCornerShape(13.dp))
            .clickable(onClick = action).padding(5.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(icon, null, tint = NeonGreen, modifier = Modifier.size(24.dp))
        Spacer(Modifier.height(4.dp))
        Text(label, color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.SemiBold)
    }
}
