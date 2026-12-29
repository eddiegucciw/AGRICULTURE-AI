package com.agricultureai.app.ui.screens
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.agricultureai.app.ui.*
import com.agricultureai.app.ui.theme.NeonGreen
import com.agricultureai.app.ui.theme.Forest

@Composable
fun MyFarmScreen() {
    var farm by remember { mutableStateOf("") }
    var activity by remember { mutableStateOf("") }
    var saved by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(13.dp)) {
        ScreenHeader("My Farm", "Manage, monitor and grow your farm smarter")
        InfoCard("Your farm workspace", "Phase 1 local workspace. Cloud synchronization and secure account-linked records are next.")
        OutlinedTextField(farm, { farm = it; saved = false }, Modifier.fillMaxWidth(),
            label = { Text("Farm name") }, placeholder = { Text("e.g. Green Valley Farm") })
        OutlinedTextField(activity, { activity = it; saved = false }, Modifier.fillMaxWidth(),
            label = { Text("Main crop or activity") }, placeholder = { Text("e.g. Tomatoes, dairy cattle") })
        Button(onClick = { saved = farm.isNotBlank() && activity.isNotBlank() },
            enabled = farm.isNotBlank() && activity.isNotBlank(),
            colors = ButtonDefaults.buttonColors(containerColor = NeonGreen)) {
            Text("Save local draft", color = Forest)
        }
        if (saved) Text("Draft saved for this session.", color = NeonGreen)
        InfoCard("Farm records", "Fields, crops, livestock, inputs, harvests and farm tasks will be added in the farm-record milestone.")
    }
}
