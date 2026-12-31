package com.agricultureai.app.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop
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
import com.agricultureai.app.data.VoiceAssistant
import com.agricultureai.app.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun VoiceAssistantScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var transcript by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("Your voice assistant is ready") }
    var listening by remember { mutableStateOf(false) }
    var voice by remember { mutableStateOf<VoiceAssistant?>(null) }
    val scale by rememberInfiniteTransition(label = "voicePulse").animateFloat(
        initialValue = 0.94f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(1150, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ), label = "pulseScale"
    )

    DisposableEffect(context) {
        voice = VoiceAssistant(
            context,
            onResult = { transcript = it; listening = false },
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

    Box(
        Modifier.fillMaxSize().background(
            Brush.radialGradient(listOf(Color(0xFF123D25), Color(0xFF03140B), Color.Black), radius = 1100f)
        )
    ) {
        Column(
            Modifier.fillMaxSize().padding(horizontal = 22.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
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
                Modifier.size(240.dp).scale(if (listening) scale else 1f)
                    .background(Color(0x2225E879), CircleShape)
                    .border(1.5.dp, NeonGreen.copy(.75f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    Modifier.size(192.dp).background(Color(0x5523A65B), CircleShape)
                        .border(1.dp, Color(0xFF9BFF9D), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        Modifier.size(142.dp).background(
                            Brush.radialGradient(listOf(Color(0xFFB7FF83), Color(0xFF168B4B), Color(0xFF06351E))),
                            CircleShape
                        ).border(1.dp, NeonGreen, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("AI", color = Color.White, fontSize = 43.sp, fontWeight = FontWeight.Black)
                    }
                }
            }
            Spacer(Modifier.height(32.dp))
            Text("AGRICULTURE AI", color = NeonGreen, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 2.sp)
            Text("VOICE ASSISTANT", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
            Spacer(Modifier.height(13.dp))
            Text(status, color = SecondaryText, fontSize = 13.sp)
            if (transcript.isNotBlank()) {
                Spacer(Modifier.height(18.dp))
                Text(
                    transcript,
                    color = Color.White,
                    fontSize = 15.sp,
                    modifier = Modifier.fillMaxWidth().background(Color(0x55213B2A), RoundedCornerShape(15.dp)).padding(14.dp)
                )
                Text("Return to the AI chat to send this recognised request.", color = SecondaryText, fontSize = 10.sp)
            }
            Spacer(Modifier.height(24.dp))
            FilledIconButton(
                onClick = {
                    if (listening) voice?.stopListening()
                    else {
                        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
                        if (granted) voice?.startListening()
                        else permission.launch(Manifest.permission.RECORD_AUDIO)
                    }
                },
                modifier = Modifier.size(76.dp),
                colors = IconButtonDefaults.filledIconButtonColors(containerColor = if (listening) Color(0xFF9A3C32) else NeonGreen)
            ) {
                Icon(
                    if (listening) Icons.Default.Stop else Icons.Default.Mic,
                    if (listening) "Stop listening" else "Start listening",
                    tint = if (listening) Color.White else Color(0xFF061008),
                    modifier = Modifier.size(34.dp)
                )
            }
            Text(if (listening) "TAP TO STOP" else "TAP TO SPEAK", color = NeonGreen, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            Text("Speak naturally about your crops, livestock, soil or farm.", color = SecondaryText, fontSize = 11.sp)
        }
    }
}
