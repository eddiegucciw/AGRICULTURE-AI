package com.agricultureai.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.agricultureai.app.ui.InfoCard
import com.agricultureai.app.ui.ScreenHeader
import com.agricultureai.app.ui.theme.*

@Composable
fun FeatureScreens(
    onAskAI: (String) -> Unit
) {
    var selected by remember { mutableStateOf("Agricultural Guide") }
    val topics = listOf(
        "Agricultural Guide" to "Practical guidance for planning and managing a farm.",
        "Crop Intelligence" to "Crop selection, planting, nutrition and crop-health awareness.",
        "Livestock Intelligence" to "Animal housing, feeding, breeding and welfare.",
        "Poultry Intelligence" to "Flock management, biosecurity and production.",
        "Aquaculture" to "Pond management, fish production and water-quality learning.",
        "Soil Intelligence" to "Soil testing, pH, nutrients and soil improvement.",
        "Agribusiness" to "Farm budgets, costs, business planning and market awareness."
    )

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ScreenHeader("Explore Agriculture", "Choose an area of agricultural intelligence")
        topics.forEach { (title, description) ->
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceGreen),
                modifier = Modifier.fillMaxWidth(),
                onClick = { selected = title }
            ) {
                Column(Modifier.padding(15.dp)) {
                    Text(title, color = PrimaryText, style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(4.dp))
                    Text(description, color = SecondaryText)
                }
            }
        }
        InfoCard(
            selected,
            "Selected topic. Open the assistant to explore this area with guidance adapted to your farm."
        )
        Button(
            onClick = { onAskAI("Help me with $selected. Ask for the information you need to give practical advice.") },
            colors = ButtonDefaults.buttonColors(containerColor = NeonGreen)
        ) {
            Icon(Icons.Default.AutoAwesome, null, tint = Color.Black)
            Spacer(Modifier.width(8.dp))
            Text("Explore with AI", color = Color.Black)
        }
    }
}
