package com.agricultureai.app.ui.screens
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.agricultureai.app.ui.*

@Composable
fun ProfileScreen() {
    var language by remember { mutableStateOf("English") }
    var alerts by remember { mutableStateOf(true) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(13.dp)) {
        ScreenHeader("Profile", "Your account and application preferences")
        InfoCard("Your AGRICULTURE AI profile", "Account sign-in and cloud profile setup will be connected in the authentication milestone.")
        InfoCard("Initial market", "Kenya • KES • English (Kenya). Country and currency are configurable for international rollout.")
        Text("Language")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = language == "English", onClick = { language = "English" }, label = { Text("English") })
            FilterChip(selected = language == "Kiswahili", onClick = { language = "Kiswahili" }, label = { Text("Kiswahili") })
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Notifications")
            Switch(checked = alerts, onCheckedChange = { alerts = it })
        }
        InfoCard("Privacy and security", "Account controls, data export, deletion and consent management must be added before production release.")
        InfoCard("About", "AGRICULTURE AI • Android foundation • Version 0.1.0")
    }
}
