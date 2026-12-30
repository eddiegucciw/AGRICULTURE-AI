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
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import com.agricultureai.app.ui.theme.*

private val GoldAccent = Color(0xFFFFC83D)
private val DeepBlack = Color(0xFF020A06)
private val Glass = Color(0xD9081A10)
private val GlassLight = Color(0xB9132B1B)

@Composable
fun HomeScreen(
    onAI: () -> Unit,
    onExplore: () -> Unit,
    onFarm: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize().background(DeepBlack)) {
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
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())
                .padding(bottom = 18.dp)
        ) {
            HomeTopBar()
            Spacer(Modifier.height(8.dp))
            WelcomeHero(onAI)
            Spacer(Modifier.height(14.dp))
            QuickActions(onAI, onExplore, onFarm)
            Spacer(Modifier.height(14.dp))
            WeatherPanel(onExplore)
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
            Modifier.size(53.dp).clip(RoundedCornerShape(17.dp))
                .background(GlassLight).border(1.4.dp, NeonGreen.copy(.75f), RoundedCornerShape(17.dp)),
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
                .border(2.dp, NeonGreen, CircleShape), contentAlignment = Alignment.Center
        ) { Icon(Icons.Default.Person, "Profile", tint = NeonGreen, modifier = Modifier.size(25.dp)) }
    }
}

@Composable
private fun WelcomeHero(onAI: () -> Unit) {
    Box(
        Modifier.fillMaxWidth().padding(horizontal = 15.dp).height(252.dp)
            .clip(RoundedCornerShape(25.dp)).border(1.2.dp, NeonGreen.copy(.7f), RoundedCornerShape(25.dp))
    ) {
        Image(
            painter = painterResource(R.drawable.dashboard_background),
            contentDescription = "Sunrise over green farmland",
            contentScale = ContentScale.Crop,
            alignment = Alignment.Center,
            modifier = Modifier.fillMaxSize()
        )
        Box(Modifier.fillMaxSize().background(
            Brush.verticalGradient(listOf(Color(0xD9001009), Color(0x63000A05), Color(0xD9000A05)))
        ))
        Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Column {
                Row(
                    Modifier.clip(CircleShape).background(Color(0xA51A4328))
                        .border(1.dp, GoldAccent.copy(.55f), CircleShape).padding(horizontal = 11.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Star, null, tint = GoldAccent, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("YOUR AGRICULTURAL INTELLIGENCE", color = Color(0xFFFFE17B), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(13.dp))
                Text("Good day, Farmer! 🌱", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.ExtraBold)
                Text("What would you like to explore today?", color = Color(0xFFE0EBDD), fontSize = 13.sp)
            }
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(50.dp)).background(Color(0xD9001009))
                    .border(1.5.dp, NeonGreen, RoundedCornerShape(50.dp)).clickable(onClick = onAI)
                    .padding(start = 14.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.AutoAwesome, null, tint = NeonGreen, modifier = Modifier.size(25.dp))
                Spacer(Modifier.width(10.dp))
                Text("Ask Agriculture AI anything...", color = PrimaryText, fontSize = 13.sp, modifier = Modifier.weight(1f))
                Box(Modifier.size(40.dp).clip(CircleShape).background(NeonGreen), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.ArrowForward, "Open AI assistant", tint = DeepBlack)
                }
            }
        }
    }
}

@Composable
private fun QuickActions(onAI: () -> Unit, onExplore: () -> Unit, onFarm: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        QuickAction("Scan Crop", Icons.Default.CameraAlt, Modifier.weight(1f), onAI)
        QuickAction("Weather", Icons.Default.WbSunny, Modifier.weight(1f), onExplore, GoldAccent)
        QuickAction("My Farm", Icons.Default.Home, Modifier.weight(1f), onFarm)
        QuickAction("Market Prices", Icons.Default.ShowChart, Modifier.weight(1f), onExplore)
    }
}

@Composable
private fun QuickAction(title: String, icon: ImageVector, modifier: Modifier, onClick: () -> Unit, tint: Color = NeonGreen) {
    Column(
        modifier.height(91.dp).clip(RoundedCornerShape(16.dp)).background(GlassLight)
            .border(1.dp, Color(0xFF397451), RoundedCornerShape(16.dp)).clickable(onClick = onClick)
            .padding(horizontal = 3.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center
    ) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(29.dp))
        Spacer(Modifier.height(8.dp))
        Text(title, color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun WeatherPanel(onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 15.dp).clip(RoundedCornerShape(20.dp))
            .background(Glass).border(1.2.dp, NeonGreen.copy(.65f), RoundedCornerShape(20.dp))
            .clickable(onClick = onClick).padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Default.WbCloudy, null, tint = GoldAccent, modifier = Modifier.size(43.dp))
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text("Weather Insights", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(3.dp))
            Text("Live local forecast", color = SecondaryText, fontSize = 10.sp)
            Spacer(Modifier.height(5.dp))
            Text("Connect to live weather", color = NeonGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Text("Temperature, rainfall and wind for your farm location.", color = SecondaryText, fontSize = 9.sp, lineHeight = 13.sp)
        }
        Icon(Icons.Default.ArrowForward, null, tint = NeonGreen, modifier = Modifier.size(24.dp))
    }
}

@Composable
private fun SectionHeading(title: String, action: String, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 17.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Default.Spa, null, tint = NeonGreen, modifier = Modifier.size(27.dp))
        Spacer(Modifier.width(9.dp))
        Text(title, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
        TextButton(onClick = onClick, contentPadding = PaddingValues(horizontal = 4.dp)) {
            Text(action, color = NeonGreen, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Icon(Icons.Default.ArrowForward, null, tint = NeonGreen, modifier = Modifier.size(14.dp))
        }
    }
}

@Composable
private fun IntelligenceGrid(onExplore: () -> Unit, onFarm: () -> Unit) {
    Column(Modifier.padding(horizontal = 15.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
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
private fun IntelligenceCard(title: String, subtitle: String, image: Int, modifier: Modifier, onClick: () -> Unit) {
    Box(
        modifier.height(156.dp).clip(RoundedCornerShape(15.dp)).border(1.dp, Color(0xFF427B55), RoundedCornerShape(15.dp))
            .clickable(onClick = onClick)
    ) {
        Image(painterResource(image), contentDescription = title, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, Color(0x33000A04), Color(0xF0000905)))))
        Column(Modifier.align(Alignment.BottomStart).padding(9.dp)) {
            Text(title, color = Color.White, fontSize = 10.sp, lineHeight = 12.sp, fontWeight = FontWeight.Bold, maxLines = 2)
            Spacer(Modifier.height(3.dp))
            Text(subtitle, color = Color(0xFFE0E9DF), fontSize = 8.sp, lineHeight = 10.sp, maxLines = 2)
        }
        Box(Modifier.align(Alignment.BottomEnd).padding(7.dp).size(24.dp).clip(CircleShape)
            .background(NeonGreen).border(1.dp, Color.White.copy(.35f), CircleShape), contentAlignment = Alignment.Center) {
            Icon(Icons.Default.ArrowForward, null, tint = DeepBlack, modifier = Modifier.size(15.dp))
        }
    }
}

@Composable
private fun MarketAndAcademy(onExplore: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 15.dp), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
        FeaturePanel("Market Insights", "Market data connection", Icons.Default.TrendingUp, GoldAccent,
            R.drawable.intelligence_crop, Modifier.weight(1f), onExplore)
        FeaturePanel("Agri Academy", "Learn and grow", Icons.Default.School, Color(0xFFC36BFF),
            R.drawable.intelligence_soil, Modifier.weight(1f), onExplore)
    }
}

@Composable
private fun FeaturePanel(title: String, subtitle: String, icon: ImageVector, accent: Color, image: Int, modifier: Modifier, onClick: () -> Unit) {
    Column(
        modifier.height(132.dp).clip(RoundedCornerShape(16.dp)).background(Glass)
            .border(1.dp, accent.copy(.55f), RoundedCornerShape(16.dp)).clickable(onClick = onClick).padding(10.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = accent, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(6.dp))
            Text(title, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(painterResource(image), null, contentScale = ContentScale.Crop,
                modifier = Modifier.size(48.dp).clip(RoundedCornerShape(9.dp)))
            Spacer(Modifier.width(7.dp))
            Column(Modifier.weight(1f)) {
                Text(subtitle, color = SecondaryText, fontSize = 9.sp, lineHeight = 12.sp)
                Spacer(Modifier.height(4.dp))
                Text("Explore →", color = accent, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
