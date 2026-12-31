package com.agricultureai.app.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.Manifest
import android.content.pm.PackageManager
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.agricultureai.app.data.*
import com.agricultureai.app.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun VoiceAssistantScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var transcript by remember { mutableStateOf("") }
    var answer by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("Your voice assistant is ready") }
    var listening by remember { mutableStateOf(false) }
    var thinking by remember { mutableStateOf(false) }
    var voice by remember { mutableStateOf<VoiceAssistant?>(null) }

    fun ask(text: String) {
        if (text.isBlank() || thinking) return
        transcript = text
        thinking = true
        status = "Thinking about your question…"
        scope.launch {
            try {
                val response = ApiProvider.assistant.chat(ChatRequest(message = text))
                answer = response.answer
                voice?.speak(response.answer)
                status = "Response ready"
            } catch (_: Exception) {
                answer = "I couldn't reach the agricultural assistant service. Please check your connection and try again."
                status = "Assistant service unavailable"
            } finally {
                thinking = false
            }
        }
    }

    DisposableEffect(context) {
        voice = VoiceAssistant(
            context,
            onResult = { spoken -> listening = false; ask(spoken) },
            onState = {
                status = it
                listening = it.contains("Listening", ignoreCase = true) ||
                    it.contains("listening", ignoreCase = true)
            }
        )
        onDispose { voice?.release(); voice = null }
    }

    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) voice?.startListening()
        else status = "Microphone permission is needed for voice input."
    }

    val pulse by rememberInfiniteTransition(label = "voicePulse").animateFloat(
        .95f, 1.06f,
        infiniteRepeatable(tween(1050, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulse"
    )

    Box(Modifier.fillMaxSize().background(
        Brush.radialGradient(listOf(Color(0xFF123D25), Color(0xFF03140B), Color.Black), radius = 1150f)
    )) {
        Column(Modifier.fillMaxSize().padding(horizontal = 22.dp, vertical = 17.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                OutlinedButton(
                    onClick = onBack,
                    shape = RoundedCornerShape(30.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, NeonGreen.copy(.7f)),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = Color(0x55204B35))
                ) {
                    Icon(Icons.Default.ArrowBack, null, tint = NeonGreen)
                    Spacer(Modifier.width(7.dp))
                    Text("Back", color = NeonGreen)
                }
            }
            Spacer(Modifier.weight(1f))
            Box(
                Modifier.size(232.dp).scale(if (listening || thinking) pulse else 1f)
                    .background(Color(0x2225E879), CircleShape)
                    .border(1.5.dp, NeonGreen.copy(.75f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Box(Modifier.size(184.dp).background(Color(0x5523A65B), CircleShape)
                    .border(1.dp, Color(0xFF9BFF9D), CircleShape), contentAlignment = Alignment.Center) {
                    Box(
                        Modifier.size(138.dp).background(
                            Brush.radialGradient(listOf(Color(0xFFB7FF83), Color(0xFF168B4B), Color(0xFF06351E))),
                            CircleShape
                        ).border(1.dp, NeonGreen, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Spa, null, tint = Color.White, modifier = Modifier.size(67.dp))
                    }
                }
            }
            Spacer(Modifier.height(30.dp))
            Text("AGRICULTURE AI", color = NeonGreen, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 2.sp)
            Text("VOICE ASSISTANT", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
            Spacer(Modifier.height(13.dp))
            Text(status, color = SecondaryText, fontSize = 12.sp)
            if (transcript.isNotBlank()) {
                Spacer(Modifier.height(16.dp))
                VoiceTextCard("YOU SAID", transcript)
            }
            if (answer.isNotBlank()) {
                Spacer(Modifier.height(9.dp))
                VoiceTextCard("AGRICULTURE AI", answer)
            }
            Spacer(Modifier.height(22.dp))
            FilledIconButton(
                onClick = {
                    if (listening) voice?.stopListening()
                    else {
                        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
                        if (granted) voice?.startListening()
                        else permission.launch(Manifest.permission.RECORD_AUDIO)
                    }
                },
                enabled = !thinking,
                modifier = Modifier.size(76.dp),
                colors = IconButtonDefaults.filledIconButtonColors(containerColor = if (listening) Color(0xFF9A3C32) else NeonGreen)
            ) {
                Icon(if (listening) Icons.Default.Stop else Icons.Default.Mic,
                    if (listening) "Stop listening" else "Start listening",
                    tint = if (listening) Color.White else Color(0xFF061008),
                    modifier = Modifier.size(34.dp))
            }
            Text(
                when { thinking -> "THINKING"; listening -> "TAP TO STOP"; else -> "TAP TO SPEAK" },
                color = NeonGreen, fontSize = 10.sp, fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.weight(1f))
            Text("Ask naturally about crops, livestock, soil, weather or your farm.", color = SecondaryText, fontSize = 10.sp)
        }
    }
}

@Composable
private fun VoiceTextCard(label: String, content: String) {
    Column(
        Modifier.fillMaxWidth().background(Color(0x66213B2A), RoundedCornerShape(14.dp))
            .border(1.dp, GreenBorder, RoundedCornerShape(14.dp)).padding(12.dp)
    ) {
        Text(label, color = NeonGreen, fontSize = 9.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(4.dp))
        Text(content, color = Color.White, fontSize = 12.sp, lineHeight = 17.sp, maxLines = 7)
    }
}
