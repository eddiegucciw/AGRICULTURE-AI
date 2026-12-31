package com.agricultureai.app.ui.screens

import android.Manifest
import android.content.Context
import android.net.Uri
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import android.content.pm.PackageManager
import com.agricultureai.app.data.*
import com.agricultureai.app.ui.theme.*
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream

private data class UiMessage(val text: String, val user: Boolean)

@Composable
fun AssistantScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val repository = remember { ChatRepository(context) }
    val listState = rememberLazyListState()
    val messages = remember {
        mutableStateListOf<UiMessage>().apply {
            repository.load().forEach { add(UiMessage(it.content, it.isUser)) }
            if (isEmpty()) add(UiMessage(
                "Hello! I'm Agriculture AI. Tell me about your farm, crop or livestock challenge and we'll work through it together.",
                false
            ))
        }
    }

    var input by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("Agricultural intelligence ready") }
    var showMore by remember { mutableStateOf(false) }
    var showGuide by remember { mutableStateOf(false) }
    var showExpert by remember { mutableStateOf(false) }
    var showRecommendations by remember { mutableStateOf(false) }
    var showCalculator by remember { mutableStateOf(false) }

    fun persist() {
        repository.save(messages.map { SavedChatMessage(it.text, it.user) })
    }

    fun send(questionRaw: String = input) {
        val question = questionRaw.trim()
        if (question.length < 2 || busy) return
        val history = messages.takeLast(12).map {
            ChatTurn(if (it.user) "user" else "assistant", it.text.take(4000))
        }
        messages.add(UiMessage(question, true))
        input = ""
        persist()
        busy = true
        status = "Thinking…"
        scope.launch {
            try {
                val result = ApiProvider.assistant.chat(
                    ChatRequest(message = question, history = history)
                )
                messages.add(UiMessage(
                    result.answer + if (result.disclaimer.isNotBlank()) "\n\n${result.disclaimer}" else "",
                    false
                ))
                status = if (result.mode == "live-model") "Connected • Live agricultural AI" else result.mode
            } catch (_: Exception) {
                messages.add(UiMessage(
                    "I couldn't reach the assistant service. Check your connection and try again. If the issue continues, the backend may be unavailable.",
                    false
                ))
                status = "Assistant service unavailable"
            } finally {
                persist()
                busy = false
            }
        }
    }

    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null && !busy) {
            scope.launch {
                busy = true
                status = "Analysing image…"
                try {
                    val bytes = context.contentResolver.openInputStream(uri)?.use { stream ->
                        val output = ByteArrayOutputStream()
                        stream.copyTo(output)
                        output.toByteArray()
                    } ?: throw IllegalStateException("Unable to read selected image.")
                    require(bytes.size <= 8 * 1024 * 1024) { "Please select an image smaller than 8 MB." }
                    val mime = context.contentResolver.getType(uri) ?: "image/jpeg"
                    require(mime in listOf("image/jpeg", "image/png", "image/webp")) {
                        "Please select a JPEG, PNG or WebP image."
                    }
                    val response = ApiProvider.assistant.analyseImage(
                        ImageAnalysisRequest(
                            image_base64 = Base64.encodeToString(bytes, Base64.NO_WRAP),
                            mime_type = mime,
                            question = "Describe visible agricultural observations, possible explanations and sensible next steps. Do not claim a confirmed diagnosis."
                        )
                    )
                    messages.add(UiMessage("Image assessment:\n${response.answer}\n\n${response.disclaimer}", false))
                } catch (e: Exception) {
                    messages.add(UiMessage("Image analysis could not be completed: ${e.message ?: "service unavailable"}", false))
                } finally {
                    persist()
                    busy = false
                    status = "Agricultural intelligence ready"
                }
            }
        }
    }

    var voiceAssistant by remember { mutableStateOf<VoiceAssistant?>(null) }
    DisposableEffect(context) {
        voiceAssistant = VoiceAssistant(
            context,
            onResult = { spoken -> input = spoken },
            onState = { state -> status = state }
        )
        onDispose {
            voiceAssistant?.release()
            voiceAssistant = null
        }
    }

    val voicePermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) voiceAssistant?.startListening()
        else status = "Microphone permission was not granted"
    }

    LaunchedEffect(messages.size, busy) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.lastIndex)
    }

    Box(Modifier.fillMaxSize().background(Color(0xFF020B07))) {
        Column(
            Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 7.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(48.dp).clip(CircleShape).background(Color(0xB50A261A))
                        .border(1.dp, NeonGreen, CircleShape),
                    contentAlignment = Alignment.Center
                ) { Icon(Icons.Default.Spa, null, tint = NeonGreen, modifier = Modifier.size(31.dp)) }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text("AGRICULTURE AI", color = PrimaryText, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
                    Text("Your Intelligent Agricultural Companion", color = SecondaryText, fontSize = 9.sp)
                    Text(status, color = NeonGreen, fontSize = 9.sp, maxLines = 1)
                }
                IconButton(onClick = {
                    messages.clear()
                    messages.add(UiMessage("Hello! What would you like help with on your farm today?", false))
                    persist()
                }) { Icon(Icons.Default.DeleteOutline, "Clear conversation", tint = Color(0xFFFFC83D)) }
            }

            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                item {
                    Column(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
                            .background(Color(0xD9163020))
                            .border(1.dp, NeonGreen.copy(.55f), RoundedCornerShape(18.dp))
                            .padding(14.dp)
                    ) {
                        Text("YOUR FARMING COMPANION", color = Color(0xFFFFC83D), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        Text("Hello, Farmer! 🌱", color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.ExtraBold)
                        Text("Ask about crops, animals, soil, weather, farm business and more.", color = Color.White, fontSize = 12.sp)
                    }
                }
                items(messages) { message ->
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = if (message.user) Arrangement.End else Arrangement.Start
                    ) {
                        Text(
                            message.text,
                            color = Color.White,
                            fontSize = 13.sp,
                            lineHeight = 19.sp,
                            modifier = Modifier.widthIn(max = 330.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (message.user) Color(0xE6103A21) else Color(0xE6091B12))
                                .border(1.dp, if (message.user) NeonGreen else Color(0x9951A875), RoundedCornerShape(16.dp))
                                .padding(12.dp)
                        )
                    }
                }
                if (busy) item {
                    LinearProgressIndicator(Modifier.fillMaxWidth(), color = NeonGreen)
                }
            }

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                FeatureChip("Full Guide", Icons.Default.MenuBook, Modifier.weight(1f)) { showGuide = true }
                FeatureChip("Scan Plant", Icons.Default.CameraAlt, Modifier.weight(1f)) { imagePicker.launch("image/*") }
                FeatureChip("Weather", Icons.Default.WbCloudy, Modifier.weight(1f)) {
                    send("Help me interpret weather information for farm planning. Do not invent live weather observations.")
                }
                FeatureChip("More", Icons.Default.ExpandMore, Modifier.weight(.7f)) { showMore = !showMore }
            }

            if (showMore) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    FeatureChip("Image", Icons.Default.Image, Modifier.weight(1f)) { imagePicker.launch("image/*") }
                    FeatureChip("Voice", Icons.Default.Mic, Modifier.weight(1f)) {
                        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
                        if (granted) voiceAssistant?.startListening()
                        else voicePermission.launch(Manifest.permission.RECORD_AUDIO)
                    }
                    FeatureChip("Expert", Icons.Default.Psychology, Modifier.weight(1f)) { showExpert = true }
                    FeatureChip("Smart", Icons.Default.AutoAwesome, Modifier.weight(1f)) { showRecommendations = true }
                }
            }

            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(30.dp))
                    .background(Color(0xE908170F)).border(1.5.dp, NeonGreen, RoundedCornerShape(30.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    modifier = Modifier.weight(1f),
                    enabled = !busy,
                    placeholder = { Text("Ask Agriculture AI…", color = SecondaryText, fontSize = 12.sp) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = { send() }),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        cursorColor = NeonGreen,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )
                IconButton(
                    onClick = { send() },
                    enabled = !busy && input.isNotBlank()
                ) { Icon(Icons.Default.Send, "Send", tint = NeonGreen) }
            }

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                FeatureChip("Expert Advice", Icons.Default.Psychology, Modifier.weight(1f)) { showExpert = true }
                FeatureChip("Recommendations", Icons.Default.TrendingUp, Modifier.weight(1f)) { showRecommendations = true }
                FeatureChip("Calculator", Icons.Default.Calculate, Modifier.weight(1f)) { showCalculator = true }
            }
        }
    }

    if (showGuide) FeaturePromptDialog(
        "Full Agricultural Guide",
        "Tell me which farming area you want a guide for.",
        onClose = { showGuide = false },
        onSubmit = { showGuide = false; send("Give me a detailed, practical agricultural guide. Ask which crop, livestock or farming area I want to focus on.") }
    )
    if (showExpert) FeaturePromptDialog(
        "Expert Advice",
        "Describe your farming challenge. The assistant will ask for missing details.",
        onClose = { showExpert = false },
        onSubmit = { showExpert = false; send("Act as an experienced agricultural extension specialist. Help me investigate my farming challenge, explain your reasoning and give practical next steps.") }
    )
    if (showRecommendations) FeaturePromptDialog(
        "Smart Recommendations",
        "Recommendations work best with your location, farm size, activities and goals.",
        onClose = { showRecommendations = false },
        onSubmit = { showRecommendations = false; send("Help me create practical farm recommendations. First ask for my location, farm size, current farm activities and goals.") }
    )
    if (showCalculator) FeaturePromptDialog(
        "Farm Calculator",
        "Choose what you need to calculate and provide the measurements.",
        onClose = { showCalculator = false },
        onSubmit = { showCalculator = false; send("Help me calculate a farm-related quantity. Ask for the required measurements, show the formula and explain the result.") }
    )
}

@Composable
private fun FeatureChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier,
    onClick: () -> Unit
) {
    Row(
        modifier.height(38.dp).clip(RoundedCornerShape(22.dp))
            .background(Color(0xB8091B12))
            .border(1.dp, NeonGreen.copy(.65f), RoundedCornerShape(22.dp))
            .clickable(onClick = onClick).padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(icon, null, tint = NeonGreen, modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(3.dp))
        Text(label, color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
    }
}

@Composable
private fun FeaturePromptDialog(
    title: String,
    description: String,
    onClose: () -> Unit,
    onSubmit: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onClose,
        containerColor = Color(0xFF102218),
        titleContentColor = Color.White,
        textContentColor = SecondaryText,
        title = { Text(title) },
        text = { Text(description) },
        confirmButton = {
            TextButton(onClick = onSubmit) { Text("Open experience", color = NeonGreen) }
        },
        dismissButton = {
            TextButton(onClick = onClose) { Text("Close") }
        }
    )
}
