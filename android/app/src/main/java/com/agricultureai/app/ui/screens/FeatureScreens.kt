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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.agricultureai.app.ui.InfoCard
import com.agricultureai.app.ui.ScreenHeader
import com.agricultureai.app.ui.theme.*

private val intelligenceTopics = listOf(
    "Crop Intelligence" to "Crop selection, planting, crop health, nutrition and harvest planning.",
    "Livestock Intelligence" to "Animal welfare, housing, feeding, breeding and herd records.",
    "Poultry Intelligence" to "Flock care, biosecurity, housing, feeding and production.",
    "Soil Intelligence" to "Soil testing, pH, nutrients, erosion and soil improvement.",
    "Aquaculture" to "Fish production, pond management and water-quality learning.",
    "Farm Management" to "Farm records, planning, labour, inputs and operational decisions.",
    "Agribusiness" to "Farm budgeting, value addition, business planning and market awareness.",
    "Agri Academy" to "Practical agricultural learning and knowledge development."
)

@Composable
fun FeatureScreens(
    onAskAI: (String) -> Unit,
    onOpenTopic: (String) -> Unit = {}
) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(11.dp)
    ) {
        ScreenHeader("Explore Intelligence", "Explore specialist agricultural knowledge")
        intelligenceTopics.forEach { (title, description) ->
            Row(
                Modifier.fillMaxWidth().background(Color(0xDD10291A), RoundedCornerShape(16.dp))
                    .border(1.dp, GreenBorder, RoundedCornerShape(16.dp))
                    .clickable { onOpenTopic(title) }.padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(11.dp)
            ) {
                Icon(
                    when (title) {
                        "Crop Intelligence" -> Icons.Default.Spa
                        "Livestock Intelligence" -> Icons.Default.Pets
                        "Poultry Intelligence" -> Icons.Default.Egg
                        "Soil Intelligence" -> Icons.Default.Landscape
                        "Aquaculture" -> Icons.Default.Water
                        "Farm Management" -> Icons.Default.Agriculture
                        "Agribusiness" -> Icons.Default.Storefront
                        else -> Icons.Default.School
                    },
                    null, tint = NeonGreen
                )
                Column(Modifier.weight(1f)) {
                    Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text(description, color = SecondaryText, fontSize = 11.sp, lineHeight = 15.sp)
                }
                Icon(Icons.Default.ChevronRight, null, tint = Gold)
            }
        }
        InfoCard("Evidence-led guidance", "Recommendations should consider your location, farm conditions and the limits of available information.")
    }
}

@Composable
fun IntelligenceDetailScreen(
    topic: String,
    onBack: () -> Unit,
    onAskAI: () -> Unit
) {
    val details = intelligenceTopics.firstOrNull { it.first == topic }?.second
        ?: "Explore practical agricultural information and planning support."
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(17.dp),
        verticalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        OutlinedButton(onClick = onBack) {
            Icon(Icons.Default.ArrowBack, null, tint = NeonGreen)
            Spacer(Modifier.width(6.dp))
            Text("Back", color = NeonGreen)
        }
        ScreenHeader(topic, "Agricultural intelligence")
        InfoCard("What this section covers", details)
        InfoCard("How to get useful guidance", "Share your county or growing conditions, the scale of your operation, what you have observed and what outcome you want. The assistant can then help identify relevant questions and practical next steps.")
        InfoCard("Important", "AI guidance is decision support, not a substitute for local agricultural extension services, laboratory testing or a qualified veterinary professional when specialist assessment is needed.")
        Button(
            onClick = onAskAI,
            colors = ButtonDefaults.buttonColors(containerColor = NeonGreen),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.AutoAwesome, null, tint = Color.Black)
            Spacer(Modifier.width(8.dp))
            Text("Discuss $topic with AI", color = Color.Black, fontWeight = FontWeight.Bold)
        }
    }
}
