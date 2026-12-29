package com.agricultureai.app.ui
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.agricultureai.app.ui.screens.*
import com.agricultureai.app.ui.theme.*

private enum class Destination(val label: String, val icon: ImageVector) {
    Home("Home", Icons.Default.Home),
    AI("AI", Icons.Default.Psychology),
    Explore("Explore", Icons.Default.Explore),
    Farm("My Farm", Icons.Default.Agriculture),
    Profile("Profile", Icons.Default.Person)
}

@Composable
fun AgricultureApp() {
    var selected by remember { mutableStateOf(Destination.Home) }
    Scaffold(
        containerColor = Forest,
        bottomBar = {
            NavigationBar(containerColor = Color(0xFF08150E)) {
                Destination.entries.forEach { item ->
                    NavigationBarItem(
                        selected = selected == item,
                        onClick = { selected = item },
                        icon = { Icon(item.icon, contentDescription = item.label) },
                        label = { Text(item.label, fontSize = 10.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = NeonGreen, selectedTextColor = NeonGreen,
                            indicatorColor = ElevatedGreen,
                            unselectedIconColor = SecondaryText,
                            unselectedTextColor = SecondaryText
                        )
                    )
                }
            }
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding).background(Forest)) {
            when (selected) {
                Destination.Home -> HomeScreen(
                    { selected = Destination.AI },
                    { selected = Destination.Explore },
                    { selected = Destination.Farm }
                )
                Destination.AI -> AssistantScreen()
                Destination.Explore -> ExploreScreen()
                Destination.Farm -> MyFarmScreen()
                Destination.Profile -> ProfileScreen()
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
