
package com.agricultureai.app.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.agricultureai.app.ui.theme.*

private val GoldAccent = Color(0xFFFFC83D)
private val DarkBackground = Color(0xFF06120B)
private val DashboardCard = Color(0xFF0B1D13)

@Composable
fun HomeScreen(
    onAI: () -> Unit,
    onExplore: () -> Unit,
    onFarm: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF06140D),
                        Forest,
                        Color(0xFF030B07)
                    )
                )
            )
            .verticalScroll(rememberScrollState())
            .padding(bottom = 20.dp)
    ) {
        HomeTopBar()

        Spacer(Modifier.height(15.dp))

        WelcomePanel()

        Spacer(Modifier.height(14.dp))

        AskAiBar(onAI)

        Spacer(Modifier.height(18.dp))

        QuickActions(
            onAI = onAI,
            onExplore = onExplore,
            onFarm = onFarm
        )

        Spacer(Modifier.height(20.dp))

        WeatherPanel(onExplore)

        Spacer(Modifier.height(22.dp))

        SectionHeading(
            title = "Explore Intelligence",
            action = "View All",
            onClick = onExplore
        )

        Spacer(Modifier.height(12.dp))

        IntelligenceGrid(
            onExplore = onExplore,
            onFarm = onFarm
        )

        Spacer(Modifier.height(20.dp))

        MarketAndAcademy(onExplore)

        Spacer(Modifier.height(20.dp))

        Text(
            text = "INTELLIGENCE FOR A GREENER TOMORROW",
            color = GoldAccent,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.5.sp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun HomeTopBar() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(49.dp)
                .clip(RoundedCornerShape(15.dp))
                .background(
                    Brush.linearGradient(
                        listOf(
                            Color(0xFF173F22),
                            DarkBackground
                        )
                    )
                )
                .border(
                    1.dp,
                    NeonGreen.copy(alpha = 0.65f),
                    RoundedCornerShape(15.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.Spa,
                contentDescription = "Agriculture AI",
                tint = NeonGreen,
                modifier = Modifier.size(31.dp)
            )
        }

        Spacer(Modifier.width(11.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "AGRICULTURE",
                    color = PrimaryText,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.ExtraBold
                )

                Spacer(Modifier.width(4.dp))

                Text(
                    "AI",
                    color = NeonGreen,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            Text(
                "Intelligence for a greener tomorrow",
                color = SecondaryText,
                fontSize = 10.sp
            )
        }

        Icon(
            Icons.Default.NotificationsNone,
            contentDescription = "Notifications",
            tint = PrimaryText,
            modifier = Modifier
                .padding(horizontal = 10.dp)
                .size(25.dp)
        )

        Box(
            modifier = Modifier
                .size(39.dp)
                .clip(CircleShape)
                .background(ElevatedGreen)
                .border(1.5.dp, NeonGreen, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.Person,
                contentDescription = "Profile",
                tint = NeonGreen,
                modifier = Modifier.size(23.dp)
            )
        }
    }
}

@Composable
private fun WelcomePanel() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(23.dp))
            .background(
                Brush.linearGradient(
                    listOf(
                        Color(0xFF173D25),
                        Color(0xFF0B2115),
                        Color(0xFF07150D)
                    )
                )
            )
            .border(
                1.dp,
                NeonGreen.copy(alpha = 0.65f),
                RoundedCornerShape(23.dp)
            )
            .padding(17.dp),
        verticalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        Row(
            modifier = Modifier
                .clip(CircleShape)
                .background(GoldAccent.copy(alpha = 0.12f))
                .border(
                    1.dp,
                    GoldAccent.copy(alpha = 0.45f),
                    CircleShape
                )
                .padding(horizontal = 11.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.Star,
                contentDescription = null,
                tint = GoldAccent,
                modifier = Modifier.size(15.dp)
            )

            Spacer(Modifier.width(6.dp))

            Text(
                "YOUR AGRICULTURAL INTELLIGENCE",
                color = GoldAccent,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Text(
            "Welcome, Farmer! 🌱",
            color = PrimaryText,
            fontSize = 25.sp,
            fontWeight = FontWeight.ExtraBold
        )

        Text(
            "What would you like to explore today?",
            color = SecondaryText,
            fontSize = 14.sp
        )

        Text(
            "GROW  •  INNOVATE  •  THRIVE",
            color = NeonGreen,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.2.sp,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.End
        )
    }
}

@Composable
private fun AskAiBar(onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(50.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(
                        Color(0xFF102B1A),
                        Color(0xFF07150D)
                    )
                )
            )
            .border(
                1.5.dp,
                NeonGreen,
                RoundedCornerShape(50.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            Icons.Default.AutoAwesome,
            contentDescription = null,
            tint = NeonGreen,
            modifier = Modifier.size(25.dp)
        )

        Spacer(Modifier.width(12.dp))

        Text(
            "Ask Agriculture AI anything...",
            color = PrimaryText,
            fontSize = 13.sp,
            modifier = Modifier.weight(1f)
        )

        Box(
            modifier = Modifier
                .size(39.dp)
                .clip(CircleShape)
                .background(NeonGreen),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.ArrowForward,
                contentDescription = "Open AI assistant",
                tint = DarkBackground
            )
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
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 13.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        QuickAction(
            "Scan Crop",
            Icons.Default.CameraAlt,
            Modifier.weight(1f),
            onAI
        )

        QuickAction(
            "Weather",
            Icons.Default.WbSunny,
            Modifier.weight(1f),
            onExplore
        )

        QuickAction(
            "My Farm",
            Icons.Default.Home,
            Modifier.weight(1f),
            onFarm
        )

        QuickAction(
            "Market",
            Icons.Default.ShowChart,
            Modifier.weight(1f),
            onExplore
        )
    }
}

@Composable
private fun QuickAction(
    title: String,
    icon: ImageVector,
    modifier: Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .height(103.dp)
            .clip(RoundedCornerShape(17.dp))
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF142B1B),
                        Color(0xFF08150E)
                    )
                )
            )
            .border(
                1.dp,
                GreenBorder,
                RoundedCornerShape(17.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 3.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            icon,
            contentDescription = title,
            tint = if (title == "Weather") GoldAccent else NeonGreen,
            modifier = Modifier.size(29.dp)
        )

        Spacer(Modifier.height(9.dp))

        Text(
            title,
            color = PrimaryText,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun WeatherPanel(onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(
                        Color(0xFF173A22),
                        Color(0xFF0B2115),
                        Color(0xFF07150D)
                    )
                )
            )
            .border(
                1.dp,
                NeonGreen.copy(alpha = 0.7f),
                RoundedCornerShape(20.dp)
            )
            .clickable(onClick = onClick)
            .padding(15.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Default.WbCloudy,
                contentDescription = null,
                tint = GoldAccent,
                modifier = Modifier.size(43.dp)
            )

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "Weather Insights",
                    color = PrimaryText,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )

                Text(
                    "Local forecast and farm conditions",
                    color = SecondaryText,
                    fontSize = 10.sp
                )
            }

            Icon(
                Icons.Default.ArrowForward,
                contentDescription = null,
                tint = NeonGreen
            )
        }

        Spacer(Modifier.height(12.dp))

        HorizontalDivider(
            color = GreenBorder.copy(alpha = 0.8f)
        )

        Spacer(Modifier.height(10.dp))

        Text(
            "Connect to live weather",
            color = NeonGreen,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )

        Text(
            "Get rainfall, temperature and wind information for your farming location.",
            color = SecondaryText,
            fontSize = 11.sp,
            lineHeight = 16.sp
        )
    }
}

@Composable
private fun SectionHeading(
    title: String,
    action: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            Icons.Default.Spa,
            contentDescription = null,
            tint = NeonGreen,
            modifier = Modifier.size(25.dp)
        )

        Spacer(Modifier.width(9.dp))

        Text(
            title,
            color = PrimaryText,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f)
        )

        TextButton(onClick = onClick) {
            Text(
                action,
                color = NeonGreen,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )

            Icon(
                Icons.Default.ArrowForward,
                contentDescription = null,
                tint = NeonGreen,
                modifier = Modifier.size(15.dp)
            )
        }
    }
}

@Composable
private fun IntelligenceGrid(
    onExplore: () -> Unit,
    onFarm: () -> Unit
) {
    Column(
        modifier = Modifier.padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            IntelligenceCard(
                "Crop Intelligence",
                "Plants, pests & diseases",
                Icons.Default.Grass,
                Modifier.weight(1f),
                onExplore
            )

            IntelligenceCard(
                "Livestock",
                "Animals & health",
                Icons.Default.Pets,
                Modifier.weight(1f),
                onExplore
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            IntelligenceCard(
                "Soil Intelligence",
                "Soil & nutrients",
                Icons.Default.WaterDrop,
                Modifier.weight(1f),
                onExplore
            )

            IntelligenceCard(
                "Poultry",
                "Flock management",
                Icons.Default.Egg,
                Modifier.weight(1f),
                onExplore
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            IntelligenceCard(
                "Aquaculture",
                "Fish farming",
                Icons.Default.SetMeal,
                Modifier.weight(1f),
                onExplore
            )

            IntelligenceCard(
                "Farm Management",
                "Plan & track tasks",
                Icons.Default.Agriculture,
                Modifier.weight(1f),
                onFarm
            )
        }
    }
}

@Composable
private fun IntelligenceCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    modifier: Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .height(145.dp)
            .clip(RoundedCornerShape(17.dp))
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF173321),
                        DashboardCard,
                        Color(0xFF07130C)
                    )
                )
            )
            .border(
                1.dp,
                GreenBorder,
                RoundedCornerShape(17.dp)
            )
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Box(
            modifier = Modifier
                .size(39.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(NeonGreen.copy(alpha = 0.10f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = NeonGreen,
                modifier = Modifier.size(25.dp)
            )
        }

        Column {
            Text(
                title,
                color = PrimaryText,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 2
            )

            Spacer(Modifier.height(3.dp))

            Text(
                subtitle,
                color = SecondaryText,
                fontSize = 9.sp,
                maxLines = 2
            )
        }
    }
}

@Composable
private fun MarketAndAcademy(onExplore: () -> Unit) {
    Row(
        modifier = Modifier.padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        FeaturePanel(
            title = "Market Insights",
            subtitle = "Commodity prices and trends",
            icon = Icons.Default.TrendingUp,
            accent = GoldAccent,
            modifier = Modifier.weight(1f),
            onClick = onExplore
        )

        FeaturePanel(
            title = "Agri Academy",
            subtitle = "Learn and grow",
            icon = Icons.Default.School,
            accent = Color(0xFFB66CFF),
            modifier = Modifier.weight(1f),
            onClick = onExplore
        )
    }
}

@Composable
private fun FeaturePanel(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .height(145.dp)
            .clip(RoundedCornerShape(17.dp))
            .background(DashboardCard)
            .border(
                1.dp,
                accent.copy(alpha = 0.55f),
                RoundedCornerShape(17.dp)
            )
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(27.dp)
        )

        Column {
            Text(
                title,
                color = PrimaryText,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )

            Spacer(Modifier.height(4.dp))

            Text(
                subtitle,
                color = SecondaryText,
                fontSize = 10.sp
            )
        }

        Text(
            "Explore  →",
            color = accent,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
