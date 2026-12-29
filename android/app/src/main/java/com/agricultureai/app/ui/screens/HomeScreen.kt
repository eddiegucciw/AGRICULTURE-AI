package com.agricultureai.app.ui.screens
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.agricultureai.app.ui.*
import com.agricultureai.app.ui.theme.*

@Composable
fun HomeScreen(onAI: () -> Unit, onExplore: () -> Unit, onFarm: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)) {
        ScreenHeader("Your agricultural future", "Intelligence for a greener tomorrow")
        InfoCard("Good afternoon, farmer 🌱",
            "Your agricultural intelligence companion is ready. Ask a question, explore a department or start recording your farm.")
        Button(onClick = onAI, modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = NeonGreen)) {
            Icon(Icons.Default.AutoAwesome, null, tint = Forest)
            Spacer(Modifier.width(8.dp))
            Text("Ask Agriculture AI", color = Forest)
        }
        Text("Quick actions", color = PrimaryText, fontSize = 18.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Action("AI", Icons.Default.Psychology, Modifier.weight(1f), onAI)
            Action("Explore", Icons.Default.Explore, Modifier.weight(1f), onExplore)
            Action("My Farm", Icons.Default.Agriculture, Modifier.weight(1f), onFarm)
        }
        Text("Explore intelligence", color = PrimaryText, fontSize = 18.sp)
        InfoCard("Crop intelligence", "Crop identification, pest awareness and plant-health guidance.")
        InfoCard("Livestock intelligence", "Animal care, nutrition, production records and health awareness.")
        InfoCard("Soil intelligence", "Understand soil tests, nutrients, pH and soil improvement.")
        InfoCard("Climate intelligence", "Weather-aware planning and agricultural risk information.")
        InfoCard("Agribusiness intelligence", "Farm economics, market research and business planning.")
        InfoCard("Agricultural academy", "Build practical knowledge through structured learning.")
        Text("Phase 1 foundation • Kenya-first, global-ready", color = SecondaryText, fontSize = 11.sp)
    }
}
@Composable
private fun Action(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier, onClick: () -> Unit) {
    OutlinedButton(onClick = onClick, modifier = modifier.heightIn(min = 70.dp),
        contentPadding = PaddingValues(5.dp)) {
        Column(horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally) {
            Icon(icon, null, tint = NeonGreen)
            Text(label, fontSize = 10.sp)
        }
    }
}
