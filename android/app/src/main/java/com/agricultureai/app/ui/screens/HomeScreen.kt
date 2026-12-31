package com.agricultureai.app.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.agricultureai.app.R
import com.agricultureai.app.data.ApiProvider
import com.agricultureai.app.data.WeatherResponse
import com.agricultureai.app.ui.theme.*
import kotlinx.coroutines.launch

private data class FarmPlace(val name: String, val lat: Double, val lon: Double)

private val places = listOf(
    FarmPlace("Gilgil", -0.4950, 36.3100),
    FarmPlace("Nakuru", -0.3031, 36.0800),
    FarmPlace("Naivasha", -0.7172, 36.4310),
    FarmPlace("Nairobi", -1.2921, 36.8219),
    FarmPlace("Eldoret", 0.5143, 35.2698),
    FarmPlace("Nyeri", -0.4167, 36.9500),
    FarmPlace("Meru", 0.0470, 37.6490),
    FarmPlace("Kisumu", -0.0917, 34.7680),
    FarmPlace("Mombasa", -4.0435, 39.6682)
)

@Composable
fun HomeScreen(
    onAI: () -> Unit,
    onExplore: () -> Unit,
    onFarm: () -> Unit,
    onProfile: () -> Unit = {}
) {
    var selected by remember { mutableStateOf(places.first()) }
    var weather by remember { mutableStateOf<WeatherResponse?>(null) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var menu by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    fun refresh(place: FarmPlace) {
        loading = true
        error = null
        scope.launch {
            try {
                weather = ApiProvider.assistant.weather(place.lat, place.lon, place.name)
            } catch (_: Exception) {
                error = "Weather is temporarily unavailable. Check your connection."
            } finally {
                loading = false
            }
        }
    }

    LaunchedEffect(Unit) { refresh(selected) }

    Box(Modifier.fillMaxSize().background(Color(0xFF020A06))) {
        Image(
            painter = painterResource(R.drawable.dashboard_background),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(Modifier.fillMaxSize().background(
            Brush.verticalGradient(listOf(Color(0xB9000905), Color(0xE6000B06), Color(0xF5000804)))
        ))
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 20.dp)
        ) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 17.dp, vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier.size(48.dp).clip(RoundedCornerShape(15.dp))
                        .background(Color(0xB9132B1B))
                        .border(1.dp, NeonGreen, RoundedCornerShape(15.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Spa, null, tint = NeonGreen, modifier = Modifier.size(32.dp))
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text("AGRICULTURE AI", color = PrimaryText, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                    Text("Intelligence for a greener tomorrow", color = SecondaryText, fontSize = 10.sp)
                }
                IconButton(onClick = onProfile) {
                    Icon(Icons.Default.Person, "Profile", tint = NeonGreen)
                }
            }

            Box(
                Modifier.fillMaxWidth().padding(horizontal = 15.dp).height(230.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .border(1.dp, NeonGreen.copy(.7f), RoundedCornerShape(24.dp))
            ) {
                Image(
                    painter = painterResource(R.drawable.dashboard_background),
                    contentDescription = "Agricultural landscape",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(Modifier.fillMaxSize().background(
                    Brush.verticalGradient(listOf(Color(0xD9001009), Color(0x55000A05), Color(0xE0000A05)))
                ))
                Column(
                    Modifier.fillMaxSize().padding(17.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("YOUR AGRICULTURAL INTELLIGENCE", color = Color(0xFFFFD66B), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(12.dp))
                        Text("Good day, Farmer! 🌱", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.ExtraBold)
                        Text("Make informed decisions for a thriving farm.", color = Color.White, fontSize = 12.sp)
                    }
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(30.dp))
                            .background(Color(0xE908170F))
                            .border(1.dp, NeonGreen, RoundedCornerShape(30.dp))
                            .clickable(onClick = onAI).padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.AutoAwesome, null, tint = NeonGreen)
                        Spacer(Modifier.width(9.dp))
                        Text("Ask Agriculture AI anything…", color = Color.White, modifier = Modifier.weight(1f), fontSize = 12.sp)
                        Icon(Icons.Default.ArrowForward, null, tint = NeonGreen)
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                HomeAction("Scan Crop", Icons.Default.CameraAlt, Modifier.weight(1f), onAI)
                HomeAction("Weather", Icons.Default.WbSunny, Modifier.weight(1f)) { onExplore() }
                HomeAction("My Farm", Icons.Default.Home, Modifier.weight(1f), onFarm)
                HomeAction("Markets", Icons.Default.ShowChart, Modifier.weight(1f), onExplore)
            }

            Spacer(Modifier.height(15.dp))
            Column(
                Modifier.fillMaxWidth().padding(horizontal = 15.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xE6091B12))
                    .border(1.dp, NeonGreen.copy(.6f), RoundedCornerShape(20.dp))
                    .padding(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.WbCloudy, null, tint = Color(0xFFFFC83D), modifier = Modifier.size(30.dp))
                    Spacer(Modifier.width(9.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Weather Insights", color = Color.White, fontWeight = FontWeight.Bold)
                        Text("Current observations • Open-Meteo", color = SecondaryText, fontSize = 10.sp)
                    }
                    IconButton(onClick = { refresh(selected) }, enabled = !loading) {
                        Icon(Icons.Default.Refresh, "Refresh weather", tint = NeonGreen)
                    }
                }
                Box {
                    TextButton(onClick = { menu = true }) {
                        Icon(Icons.Default.LocationOn, null, tint = NeonGreen)
                        Text(selected.name, color = NeonGreen)
                        Icon(Icons.Default.ArrowDropDown, null, tint = NeonGreen)
                    }
                    DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                        places.forEach { place ->
                            DropdownMenuItem(
                                text = { Text(place.name) },
                                onClick = { selected = place; menu = false; refresh(place) }
                            )
                        }
                    }
                }
                when {
                    loading -> LinearProgressIndicator(Modifier.fillMaxWidth(), color = NeonGreen)
                    weather != null -> {
                        Text("${weather!!.temperature_c.toInt()}°C", color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.ExtraBold)
                        Text("Feels like ${weather!!.apparent_temperature_c.toInt()}°C", color = SecondaryText, fontSize = 11.sp)
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            WeatherValue("Humidity", "${weather!!.humidity_percent}%", Modifier.weight(1f))
                            WeatherValue("Rain", "${weather!!.precipitation_mm} mm", Modifier.weight(1f))
                            WeatherValue("Wind", "${weather!!.wind_speed_kmh} km/h", Modifier.weight(1f))
                        }
                        Text("Observed ${weather!!.observed_at} • ${weather!!.source}", color = SecondaryText, fontSize = 9.sp)
                    }
                    else -> Text(error ?: "Weather data unavailable.", color = Color(0xFFFFD27A), fontSize = 12.sp)
                }
            }

            Spacer(Modifier.height(18.dp))
            Text("Explore Intelligence", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 17.dp))
            Spacer(Modifier.height(10.dp))
            val groups = listOf(
                "Crop Intelligence" to "Crop production and plant health",
                "Livestock Intelligence" to "Animal care and production",
                "Poultry Intelligence" to "Flock and poultry management",
                "Soil Intelligence" to "Soil testing and nutrients",
                "Aquaculture" to "Fish farming and water quality",
                "Farm Management" to "Farm records and activities"
            )
            groups.chunked(2).forEach { pair ->
                Row(Modifier.fillMaxWidth().padding(horizontal = 15.dp), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    pair.forEach { (title, subtitle) ->
                        Column(
                            Modifier.weight(1f).padding(bottom = 9.dp)
                                .clip(RoundedCornerShape(15.dp))
                                .background(Color(0xD9132B1B))
                                .border(1.dp, Color(0xFF397451), RoundedCornerShape(15.dp))
                                .clickable { if (title == "Farm Management") onFarm() else onExplore() }
                                .padding(13.dp)
                        ) {
                            Icon(Icons.Default.Spa, null, tint = NeonGreen)
                            Spacer(Modifier.height(7.dp))
                            Text(title, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text(subtitle, color = SecondaryText, fontSize = 10.sp)
                        }
                    }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth().padding(horizontal = 15.dp), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                HomeFeature("Market Insights", "Verified market information", Icons.Default.ShowChart, Modifier.weight(1f), onExplore)
                HomeFeature("Agri Academy", "Learn practical farming", Icons.Default.School, Modifier.weight(1f), onExplore)
            }
        }
    }
}

@Composable
private fun HomeAction(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier, action: () -> Unit) {
    Column(
        modifier.height(82.dp).clip(RoundedCornerShape(14.dp))
            .background(Color(0xB9132B1B))
            .border(1.dp, Color(0xFF397451), RoundedCornerShape(14.dp))
            .clickable(onClick = action).padding(5.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(icon, null, tint = NeonGreen, modifier = Modifier.size(25.dp))
        Spacer(Modifier.height(5.dp))
        Text(label, color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun WeatherValue(label: String, value: String, modifier: Modifier) {
    Column(modifier.clip(RoundedCornerShape(9.dp)).background(Color(0x77203A29)).padding(8.dp)) {
        Text(label, color = SecondaryText, fontSize = 9.sp)
        Text(value, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun HomeFeature(title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier, action: () -> Unit) {
    Column(
        modifier.clip(RoundedCornerShape(15.dp)).background(Color(0xD9132B1B))
            .border(1.dp, GreenBorder, RoundedCornerShape(15.dp))
            .clickable(onClick = action).padding(13.dp)
    ) {
        Icon(icon, null, tint = Color(0xFFFFC83D))
        Spacer(Modifier.height(7.dp))
        Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        Text(subtitle, color = SecondaryText, fontSize = 10.sp)
    }
}
