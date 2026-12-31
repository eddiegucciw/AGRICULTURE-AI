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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.agricultureai.app.R
import com.agricultureai.app.data.ApiProvider
import com.agricultureai.app.data.WeatherResponse
import com.agricultureai.app.ui.theme.*
import kotlinx.coroutines.launch

private val GoldAccent = Color(0xFFFFC83D)
private val DeepBlack = Color(0xFF020A06)
private val Glass = Color(0xD9081A10)
private val GlassLight = Color(0xB9132B1B)

private data class FarmLocation(
    val name: String,
    val latitude: Double,
    val longitude: Double
)

private val farmLocations = listOf(
    FarmLocation("Nakuru", -0.3031, 36.0800),
    FarmLocation("Gilgil", -0.4950, 36.3100),
    FarmLocation("Naivasha", -0.7172, 36.4310),
    FarmLocation("Nairobi", -1.2921, 36.8219),
    FarmLocation("Eldoret", 0.5143, 35.2698),
    FarmLocation("Nyeri", -0.4167, 36.9500),
    FarmLocation("Meru", 0.0470, 37.6490),
    FarmLocation("Kisumu", -0.0917, 34.7680),
    FarmLocation("Mombasa", -4.0435, 39.6682),
    FarmLocation("Kakamega", 0.2827, 34.7519)
)

@Composable
fun HomeScreen(
    onAI: () -> Unit,
    onExplore: () -> Unit,
    onFarm: () -> Unit
) {
    var selectedLocation by remember { mutableStateOf(farmLocations[0]) }
    var weather by remember { mutableStateOf<WeatherResponse?>(null) }
    var weatherLoading by remember { mutableStateOf(false) }
    var weatherError by remember { mutableStateOf<String?>(null) }
    var locationMenu by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()

    fun loadWeather(location: FarmLocation) {
        weatherLoading = true
        weatherError = null

        scope.launch {
            try {
                weather = ApiProvider.assistant.weather(
                    latitude = location.latitude,
                    longitude = location.longitude,
                    location = location.name
                )
            } catch (error: Exception) {
                weatherError = "Weather information is temporarily unavailable."
            } finally {
                weatherLoading = false
            }
        }
    }

    LaunchedEffect(Unit) {
        loadWeather(selectedLocation)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepBlack)
    ) {
        Image(
            painter = painterResource(R.drawable.dashboard_background),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Box(
            Modifier.fillMaxSize().background(
                Brush.verticalGradient(
                    0f to Color(0xB8000905),
                    0.28f to Color(0xC9000B06),
                    0.62f to Color(0xE6000B06),
                    1f to Color(0xF5000804)
                )
            )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 18.dp)
        ) {
            HomeTopBar()

            Spacer(Modifier.height(8.dp))

            WelcomeHero(onAI)

            Spacer(Modifier.height(14.dp))

            QuickActions(onAI, onExplore, onFarm)

            Spacer(Modifier.height(14.dp))

            WeatherPanel(
                weather = weather,
                loading = weatherLoading,
                error = weatherError,
                selectedLocation = selectedLocation.name,
                locationMenu = locationMenu,
                onLocationMenu = { locationMenu = it },
                locations = farmLocations,
                onLocationSelected = {
                    selectedLocation = it
                    locationMenu = false
                    loadWeather(it)
                },
                onRefresh = { loadWeather(selectedLocation) }
            )

            Spacer(Modifier.height(18.dp))

            SectionHeading("Explore Intelligence", "View All", onExplore)

            Spacer(Modifier.height(10.dp))

            IntelligenceGrid(onExplore, onFarm)

            Spacer(Modifier.height(16.dp))

            MarketAndAcademy(onExplore)

            Spacer(Modifier.height(18.dp))
        }
    }
}

@Composable
private fun HomeTopBar() {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 17.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(53.dp)
                .clip(RoundedCornerShape(17.dp))
                .background(GlassLight)
                .border(1.4.dp, NeonGreen.copy(.75f), RoundedCornerShape(17.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Spa, null, tint = NeonGreen, modifier = Modifier.size(36.dp))
        }

        Spacer(Modifier.width(10.dp))

        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("AGRICULTURE", color = PrimaryText, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.width(4.dp))
                Text("AI", color = NeonGreen, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
            }
            Text("Intelligence for a greener tomorrow", color = SecondaryText, fontSize = 10.sp)
        }

        Icon(Icons.Default.NotificationsNone, "Notifications", tint = PrimaryText, modifier = Modifier.size(26.dp))
        Spacer(Modifier.width(13.dp))

        Box(
            Modifier.size(42.dp).clip(CircleShape).background(GlassLight)
                .border(2.dp, NeonGreen, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Person, "Profile", tint = NeonGreen, modifier = Modifier.size(25.dp))
        }
    }
}

@Composable
private fun WelcomeHero(onAI: () -> Unit) {
    Box(
        Modifier.fillMaxWidth().padding(horizontal = 15.dp).height(252.dp)
            .clip(RoundedCornerShape(25.dp))
            .border(1.2.dp, NeonGreen.copy(.7f), RoundedCornerShape(25.dp))
    ) {
        Image(
            painter = painterResource(R.drawable.dashboard_background),
            contentDescription = "Farmland",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Box(
            Modifier.fillMaxSize().background(
                Brush.verticalGradient(
                    listOf(Color(0xD9001009), Color(0x63000A05), Color(0xD9000A05))
                )
            )
        )

        Column(
            Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Row(
                    Modifier.clip(CircleShape)
                        .background(Color(0xA51A4328))
                        .border(1.dp, GoldAccent.copy(.55f), CircleShape)
                        .padding(horizontal = 11.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Star, null, tint = GoldAccent, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        "YOUR AGRICULTURAL INTELLIGENCE",
                        color = Color(0xFFFFE17B),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(Modifier.height(13.dp))

                Text(
                    "Good day, Farmer! 🌱",
                    color = Color.White,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.ExtraBold
                )

                Text(
                    "What would you like to explore today?",
                    color = Color(0xFFE0EBDD),
                    fontSize = 13.sp
                )
            }

            Row(
                Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(50.dp))
                    .background(Color(0xD9001009))
                    .border(1.5.dp, NeonGreen, RoundedCornerShape(50.dp))
                    .clickable(onClick = onAI)
                    .padding(start = 14.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.AutoAwesome, null, tint = NeonGreen, modifier = Modifier.size(25.dp))
                Spacer(Modifier.width(10.dp))
                Text(
                    "Ask Agriculture AI anything...",
                    color = PrimaryText,
                    fontSize = 13.sp,
                    modifier = Modifier.weight(1f)
                )
                Box(
                    Modifier.size(40.dp).clip(CircleShape).background(NeonGreen),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.ArrowForward, "Open AI assistant", tint = DeepBlack)
                }
            }
        }
    }
}

@Composable
private fun QuickActions(
    onAI: () -> Unit,
    onExplore: () -> Unit,
    onFarm: () -> Unit
) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        QuickAction("Scan Crop", Icons.Default.CameraAlt, Modifier.weight(1f), onAI)
        QuickAction("Weather", Icons.Default.WbSunny, Modifier.weight(1f), onExplore, GoldAccent)
        QuickAction("My Farm", Icons.Default.Home, Modifier.weight(1f), onFarm)
        QuickAction("Market Prices", Icons.Default.ShowChart, Modifier.weight(1f), onExplore)
    }
}

@Composable
private fun QuickAction(
    title: String,
    icon: ImageVector,
    modifier: Modifier,
    onClick: () -> Unit,
    tint: Color = NeonGreen
) {
    Column(
        modifier.height(91.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(GlassLight)
            .border(1.dp, Color(0xFF397451), RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 3.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(29.dp))
        Spacer(Modifier.height(8.dp))
        Text(
            title,
            color = Color.White,
            fontSize = 9.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun WeatherPanel(
    weather: WeatherResponse?,
    loading: Boolean,
    error: String?,
    selectedLocation: String,
    locationMenu: Boolean,
    onLocationMenu: (Boolean) -> Unit,
    locations: List<FarmLocation>,
    onLocationSelected: (FarmLocation) -> Unit,
    onRefresh: () -> Unit
) {
    Column(
        Modifier.fillMaxWidth().padding(horizontal = 15.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(Glass)
            .border(1.2.dp, NeonGreen.copy(.65f), RoundedCornerShape(20.dp))
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.WbCloudy, null, tint = GoldAccent, modifier = Modifier.size(35.dp))
            Spacer(Modifier.width(10.dp))

            Column(Modifier.weight(1f)) {
                Text("Weather Insights", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text("Live weather • Open-Meteo", color = SecondaryText, fontSize = 10.sp)
            }

            IconButton(onClick = onRefresh, enabled = !loading) {
                Icon(Icons.Default.Refresh, "Refresh weather", tint = NeonGreen)
            }
        }

        Box {
            TextButton(onClick = { onLocationMenu(true) }) {
                Icon(Icons.Default.LocationOn, null, tint = NeonGreen, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(selectedLocation, color = NeonGreen, fontSize = 12.sp)
                Icon(Icons.Default.ArrowDropDown, null, tint = NeonGreen)
            }

            DropdownMenu(
                expanded = locationMenu,
                onDismissRequest = { onLocationMenu(false) }
            ) {
                locations.forEach { location ->
                    DropdownMenuItem(
                        text = { Text(location.name) },
                        onClick = { onLocationSelected(location) }
                    )
                }
            }
        }

        when {
            loading -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = NeonGreen,
                        strokeWidth = 2.dp
                    )
                    Spacer(Modifier.width(9.dp))
                    Text("Fetching current weather…", color = SecondaryText, fontSize = 11.sp)
                }
            }

            weather != null -> {
                Text(
                    "${weather.temperature_c.toInt()}°C",
                    color = Color.White,
                    fontSize = 34.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    "Feels like ${weather.apparent_temperature_c.toInt()}°C",
                    color = SecondaryText,
                    fontSize = 11.sp
                )

                Spacer(Modifier.height(10.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    WeatherMetric("Humidity", "${weather.humidity_percent}%", Modifier.weight(1f))
                    WeatherMetric("Rain", "${weather.precipitation_mm} mm", Modifier.weight(1f))
                    WeatherMetric("Wind", "${weather.wind_speed_kmh} km/h", Modifier.weight(1f))
                }

                Spacer(Modifier.height(7.dp))
                Text(
                    "Observed: ${weather.observed_at} • ${weather.source}",
                    color = SecondaryText,
                    fontSize = 9.sp
                )
            }

            else -> {
                Text(
                    error ?: "Weather information is unavailable.",
                    color = Color(0xFFFFD27A),
                    fontSize = 11.sp
                )
                TextButton(onClick = onRefresh) {
                    Text("Try again", color = NeonGreen)
                }
            }
        }
    }
}

@Composable
private fun WeatherMetric(label: String, value: String, modifier: Modifier) {
    Column(
        modifier.clip(RoundedCornerShape(10.dp))
            .background(Color(0x77203A29))
            .padding(8.dp)
    ) {
        Text(label, color = SecondaryText, fontSize = 9.sp)
        Text(value, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun SectionHeading(title: String, action: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 17.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Default.Spa, null, tint = NeonGreen, modifier = Modifier.size(27.dp))
        Spacer(Modifier.width(9.dp))
        Text(
            title,
            color = Color.White,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f)
        )
        TextButton(onClick = onClick, contentPadding = PaddingValues(horizontal = 4.dp)) {
            Text(action, color = NeonGreen, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Icon(Icons.Default.ArrowForward, null, tint = NeonGreen, modifier = Modifier.size(14.dp))
        }
    }
}

@Composable
private fun IntelligenceGrid(onExplore: () -> Unit, onFarm: () -> Unit) {
    Column(
        Modifier.padding(horizontal = 15.dp),
        verticalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            IntelligenceCard("Crop Intelligence", "Plants, pests & diseases", R.drawable.intelligence_crop, Modifier.weight(1f), onExplore)
            IntelligenceCard("Livestock Intelligence", "Animals & health", R.drawable.intelligence_livestock, Modifier.weight(1f), onExplore)
            IntelligenceCard("Soil Intelligence", "Soil & nutrients", R.drawable.intelligence_soil, Modifier.weight(1f), onExplore)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            IntelligenceCard("Poultry Intelligence", "Flock management", R.drawable.intelligence_poultry, Modifier.weight(1f), onExplore)
            IntelligenceCard("Aquaculture Intelligence", "Fish farming", R.drawable.intelligence_aquaculture, Modifier.weight(1f), onExplore)
            IntelligenceCard("Farm Management", "Plan & track tasks", R.drawable.intelligence_farm_management, Modifier.weight(1f), onFarm)
        }
    }
}

@Composable
private fun IntelligenceCard(
    title: String,
    subtitle: String,
    image: Int,
    modifier: Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier.height(156.dp)
            .clip(RoundedCornerShape(15.dp))
            .border(1.dp, Color(0xFF427B55), RoundedCornerShape(15.dp))
            .clickable(onClick = onClick)
    ) {
        Image(
            painterResource(image),
            contentDescription = title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            Modifier.fillMaxSize().background(
                Brush.verticalGradient(
                    listOf(Color.Transparent, Color(0x33000A04), Color(0xF0000905))
                )
            )
        )
        Column(Modifier.align(Alignment.BottomStart).padding(9.dp)) {
            Text(title, color = Color.White, fontSize = 10.sp, lineHeight = 12.sp, fontWeight = FontWeight.Bold, maxLines = 2)
            Spacer(Modifier.height(3.dp))
            Text(subtitle, color = Color(0xFFE0E9DF), fontSize = 8.sp, lineHeight = 10.sp, maxLines = 2)
        }
        Box(
            Modifier.align(Alignment.BottomEnd).padding(7.dp).size(24.dp)
                .clip(CircleShape).background(NeonGreen),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.ArrowForward, null, tint = DeepBlack, modifier = Modifier.size(15.dp))
        }
    }
}

@Composable
private fun MarketAndAcademy(onExplore: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 15.dp),
        horizontalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        FeaturePanel(
            "Market Insights",
            "Verified data connection pending",
            Icons.Default.TrendingUp,
            GoldAccent,
            R.drawable.intelligence_crop,
            Modifier.weight(1f),
            onExplore
        )

        FeaturePanel(
            "Agri Academy",
            "Learn and grow",
            Icons.Default.School,
            Color(0xFFC36BFF),
            R.drawable.intelligence_soil,
            Modifier.weight(1f),
            onExplore
        )
    }
}

@Composable
private fun FeaturePanel(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    image: Int,
    modifier: Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier.height(132.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Glass)
            .border(1.dp, accent.copy(.55f), RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(10.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = accent, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(6.dp))
            Text(title, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painterResource(image),
                null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(48.dp).clip(RoundedCornerShape(9.dp))
            )
            Spacer(Modifier.width(7.dp))
            Column(Modifier.weight(1f)) {
                Text(subtitle, color = SecondaryText, fontSize = 9.sp, lineHeight = 12.sp)
                Spacer(Modifier.height(4.dp))
                Text("Explore →", color = accent, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
