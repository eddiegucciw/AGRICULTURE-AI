package com.agricultureai.app.ui.screens
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.agricultureai.app.ui.InfoCard
import com.agricultureai.app.ui.ScreenHeader

@Composable
fun ExploreScreen() {
    val items = listOf(
        "Crop intelligence" to "Crop identification, pest awareness and plant-health guidance.",
        "Livestock intelligence" to "Animal care, feeding, breeding and production records.",
        "Poultry intelligence" to "Flock management, housing, nutrition and health awareness.",
        "Aquaculture intelligence" to "Fish farming, pond management and water-quality learning.",
        "Soil intelligence" to "Soil tests, pH, nutrients and soil improvement.",
        "Climate and weather" to "Weather information and climate-risk awareness.",
        "Farm management" to "Organize farm activities, records and tasks.",
        "Agribusiness intelligence" to "Market research, costs and business planning.",
        "Agricultural research" to "Scientific knowledge and research summaries.",
        "Agricultural engineering" to "Machinery, irrigation and farm technology.",
        "Agricultural academy" to "Practical learning and agricultural education.",
        "Agricultural marketplace" to "Connections across the agricultural value chain."
    )
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(11.dp)) {
        ScreenHeader("Explore", "Discover agricultural intelligence in one place")
        items.forEach { (title, body) -> InfoCard(title, body) }
    }
}
