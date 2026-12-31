package com.agricultureai.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.agricultureai.app.ui.screens.*
import com.agricultureai.app.ui.theme.*

private enum class MainTab(val label: String, val icon: ImageVector) {
    Home("Home", Icons.Default.Home),
    AI("AI", Icons.Default.Psychology),
    Explore("Explore", Icons.Default.Explore),
    Farm("My Farm", Icons.Default.Agriculture),
    Profile("Profile", Icons.Default.Person)
}

private sealed interface AppPage {
    data object Main : AppPage
    data object Weather : AppPage
    data object Voice : AppPage
    data class Intelligence(val topic: String) : AppPage
}

@Composable
fun AgricultureApp() {
    var tab by remember { mutableStateOf(MainTab.Home) }
    var page by remember { mutableStateOf<AppPage>(AppPage.Main) }
    var previousPage by remember { mutableStateOf<AppPage>(AppPage.Main) }

    fun open(target: AppPage) {
        previousPage = page
        page = target
    }
    fun back() { page = previousPage }

    Scaffold(
        containerColor = Forest,
        bottomBar = {
            if (page == AppPage.Main) {
                NavigationBar(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = Color(0xFF050E09),
                    tonalElevation = 0.dp
                ) {
                    MainTab.entries.forEach { item ->
                        NavigationBarItem(
                            selected = tab == item,
                            onClick = { tab = item },
                            icon = { Icon(item.icon, item.label) },
                            label = { Text(item.label, fontSize = 10.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = NeonGreen,
                                selectedTextColor = NeonGreen,
                                indicatorColor = Color(0xFF15351F),
                                unselectedIconColor = SecondaryText,
                                unselectedTextColor = SecondaryText
                            )
                        )
                    }
                }
            }
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(if (page == AppPage.Main) padding else PaddingValues(0.dp))) {
            when (val current = page) {
                AppPage.Main -> when (tab) {
                    MainTab.Home -> HomeScreen(
                        onAI = { tab = MainTab.AI },
                        onExplore = { tab = MainTab.Explore },
                        onFarm = { tab = MainTab.Farm },
                        onProfile = { tab = MainTab.Profile },
                        onWeather = { open(AppPage.Weather) },
                        onIntelligence = { open(AppPage.Intelligence(it)) }
                    )
                    MainTab.AI -> AssistantScreen(
                        onOpenWeather = { open(AppPage.Weather) },
                        onOpenVoice = { open(AppPage.Voice) }
                    )
                    MainTab.Explore -> FeatureScreens(
                        onAskAI = { tab = MainTab.AI },
                        onOpenTopic = { open(AppPage.Intelligence(it)) }
                    )
                    MainTab.Farm -> MyFarmScreen()
                    MainTab.Profile -> ProfileScreen()
                }
                AppPage.Weather -> WeatherScreen(onBack = { back() })
                AppPage.Voice -> VoiceAssistantScreen(onBack = { back() })
                is AppPage.Intelligence -> IntelligenceDetailScreen(
                    topic = current.topic,
                    onBack = { back() },
                    onAskAI = { tab = MainTab.AI; page = AppPage.Main }
                )
            }
        }
    }
}

@Composable
fun ScreenHeader(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text("AGRICULTURE AI", color = NeonGreen, fontWeight = FontWeight.ExtraBold,
            fontSize = 13.sp, letterSpacing = 1.5.sp)
        Text(title, color = PrimaryText, fontWeight = FontWeight.Bold, fontSize = 27.sp)
        Text(subtitle, color = SecondaryText, fontSize = 13.sp)
    }
}

@Composable
fun InfoCard(title: String, body: String) {
    Card(
        shape = RoundedCornerShape(17.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceGreen),
        border = BorderStroke(1.dp, GreenBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, color = PrimaryText, fontWeight = FontWeight.SemiBold)
            Text(body, color = SecondaryText, fontSize = 12.sp, lineHeight = 17.sp)
        }
    }
}
