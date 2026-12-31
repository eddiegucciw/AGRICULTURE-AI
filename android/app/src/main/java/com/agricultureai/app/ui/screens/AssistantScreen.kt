package com.agricultureai.app.ui.screens

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.agricultureai.app.R
import com.agricultureai.app.data.*
import com.agricultureai.app.ui.theme.*
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream

private data class AssistantMessage(val text: String, val fromUser: Boolean)

@Composable
fun AssistantScreen(
    onOpenWeather: () -> Unit,
    onOpenVoice: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val repository = remember { ChatRepository(context) }
    val listState = rememberLazyListState()
    val messages = remember {
        mutableStateListOf<AssistantMessage>().apply {
            repository.load().forEach { add(AssistantMessage(it.content, it.isUser)) }
            if (isEmpty()) add(AssistantMessage(
                "Hello! I'm Agriculture AI. Tell me about your farm, crop or livestock challenge and we'll work through it together.",
                false
            ))
        }
    }
    var input by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("Agricultural intelligence ready") }
    var attachedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var attachedName by remember { mutableStateOf<String?>(null) }
    var scanActive by remember { mutableStateOf(false) }
    var showMore by remember { mutableStateOf(false) }
    var showGuide by remember { mutableStateOf(false) }
    var showExpert by remember { mutableStateOf(false) }
    var showRecommendations by remember { mutableStateOf(false) }
    var showCalculator by remember { mutableStateOf(false) }

    fun persist() {
        repository.save(messages.map { SavedChatMessage(it.text, it.fromUser) })
    }

    fun send(raw: String = input) {
        val question = raw.trim()
        if (question.length < 2 || busy) return
        val history = messages.takeLast(12).map {
            ChatTurn(if (it.fromUser) "user" else "assistant", it.text.take(4000))
        }
        messages.add(AssistantMessage(question, true))
        input = ""
        persist()
        busy = true
        status = "Thinking through your question…"
        scope.launch {
            try {
                val result = ApiProvider.assistant.chat(ChatRequest(message = question, history = history))
                val answer = result.answer +
                    if (result.disclaimer.isNotBlank()) "\n\n${result.disclaimer}" else ""
                messages.add(AssistantMessage(answer, false))
                status = if (result.mode == "live-model") "Connected • Live agricultural AI" else result.mode
            } catch (_: Exception) {
                messages.add(AssistantMessage(
                    "I couldn't reach the assistant service just now. Please check your connection and try again. If the problem continues, the service may be unavailable.",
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
                scanActive = true
                status = "Scanning the image…"
                try {
                    val mime = context.contentResolver.getType(uri) ?: "image/jpeg"
                    require(mime in listOf("image/jpeg", "image/png", "image/webp")) {
                        "Choose a JPEG, PNG or WebP image."
                    }
                    val bytes = context.contentResolver.openInputStream(uri)?.use { stream ->
                        val output = ByteArrayOutputStream()
                        stream.copyTo(output)
                        output.toByteArray()
                    } ?: error("The selected image could not be opened.")
                    require(bytes.size <= 8 * 1024 * 1024) { "Please choose an image smaller than 8 MB." }

                    val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                        ?: error("This image format couldn't be previewed.")
                    attachedBitmap = bitmap
                    attachedName = "Image attached for analysis"
                    messages.add(AssistantMessage("Please assess this agricultural image. Identify visible observations, possible explanations and sensible next steps. Do not claim a confirmed diagnosis.", true))
                    persist()

                    val response = ApiProvider.assistant.analyseImage(
                        ImageAnalysisRequest(
                            image_base64 = Base64.encodeToString(bytes, Base64.NO_WRAP),
                            mime_type = mime,
                            question = "Analyse this agricultural image. Describe visible observations, possible explanations, what additional information is needed, and safe practical next steps. Do not claim a confirmed diagnosis."
                        )
                    )
                    messages.add(AssistantMessage(
                        response.answer + if (response.disclaimer.isNotBlank()) "\n\n${response.disclaimer}" else "",
                        false
                    ))
                    status = "Image assessment complete"
                } catch (e: Exception) {
                    messages.add(AssistantMessage(
                        "I couldn't complete the image assessment: ${e.message ?: "the analysis service is unavailable"}. You can still describe what you see and ask for help.",
                        false
                    ))
                    status = "Image analysis unavailable"
                } finally {
                    scanActive = false
                    busy = false
                    persist()
                }
            }
        }
    }

    LaunchedEffect(messages.size, busy) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.lastIndex)
    }

    Box(Modifier.fillMaxSize().background(Color(0xFF020A06))) {
        Image(
            painter = androidx.compose.ui.res.painterResource(R.drawable.ai_assistant_background),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(Modifier.fillMaxSize().background(
            Brush.verticalGradient(listOf(Color(0xB9000905), Color(0xD9000B07), Color(0xF2000805)))
        ))
        Column(
            Modifier.fillMaxSize().padding(horizontal = 11.dp, vertical = 7.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(45.dp).clip(CircleShape).background(Color(0xB50A261A))
                        .border(1.dp, NeonGreen, CircleShape),
                    contentAlignment = Alignment.Center
                ) { Icon(Icons.Default.Spa, null, tint = NeonGreen, modifier = Modifier.size(29.dp)) }
                Spacer(Modifier.width(9.dp))
                Column(Modifier.weight(1f)) {
                    Text("AGRICULTURE AI", color = PrimaryText, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                    Text("Your Intelligent Agricultural Companion", color = SecondaryText, fontSize = 9.sp)
                    Text(status, color = NeonGreen, fontSize = 9.sp, maxLines = 1)
                }
                IconButton(onClick = onOpenVoice) { Icon(Icons.Default.Mic, "Open Voice Assistant", tint = NeonGreen) }
                IconButton(onClick = {
                    messages.clear()
                    messages.add(AssistantMessage("Hello! What would you like help with on your farm today?", false))
                    attachedBitmap = null
                    attachedName = null
                    repository.clear()
                    persist()
                }) { Icon(Icons.Default.DeleteOutline, "Clear conversation", tint = Gold) }
            }

            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                item {
                    Column(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(17.dp))
                            .background(Color(0xD9163020))
                            .border(1.dp, NeonGreen.copy(.5f), RoundedCornerShape(17.dp)).padding(13.dp)
                    ) {
                        Text("YOUR FARMING COMPANION", color = Gold, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        Text("Hello, Farmer! 🌱", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                        Text("Ask about crops, animals, soil, weather and farm business.", color = Color.White, fontSize = 11.sp)
                    }
                }
                items(messages) { message ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = if (message.fromUser) Arrangement.End else Arrangement.Start) {
                        Text(
                            message.text,
                            color = Color.White,
                            fontSize = 12.sp,
                            lineHeight = 18.sp,
                            modifier = Modifier.widthIn(max = 335.dp)
                                .clip(RoundedCornerShape(15.dp))
                                .background(if (message.fromUser) Color(0xE6103A21) else Color(0xE6091B12))
                                .border(1.dp, if (message.fromUser) NeonGreen else Color(0x9951A875), RoundedCornerShape(15.dp))
                                .padding(11.dp)
                        )
                    }
                }
                if (attachedBitmap != null) {
                    item {
                        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.End) {
                            Text(attachedName ?: "Attached image", color = NeonGreen, fontSize = 10.sp)
                            Box(
                                Modifier.widthIn(max = 280.dp).heightIn(max = 230.dp)
                                    .clip(RoundedCornerShape(15.dp))
                                    .border(1.dp, NeonGreen, RoundedCornerShape(15.dp))
                            ) {
                                Image(
                                    bitmap = attachedBitmap!!.asImageBitmap(),
                                    contentDescription = "Selected agricultural image",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxWidth().heightIn(max = 230.dp)
                                )
                                if (scanActive) ScanOverlay()
                            }
                        }
                    }
                }
                if (busy) item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(Modifier.size(17.dp), color = NeonGreen, strokeWidth = 2.dp)
                        Spacer(Modifier.width(8.dp))
                        Text(if (scanActive) "Examining the selected image…" else "Preparing your response…", color = NeonGreen, fontSize = 10.sp)
                    }
                }
            }

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                AssistantChip("Full Guide", Icons.Default.MenuBook, Modifier.weight(1f)) { showGuide = true }
                AssistantChip("Scan Plant", Icons.Default.CameraAlt, Modifier.weight(1f)) { imagePicker.launch("image/*") }
                AssistantChip("Weather", Icons.Default.WbCloudy, Modifier.weight(1f), onOpenWeather)
                AssistantChip("More", Icons.Default.ExpandMore, Modifier.weight(.65f)) { showMore = !showMore }
            }
            if (showMore) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    AssistantChip("Attach", Icons.Default.AttachFile, Modifier.weight(1f)) { imagePicker.launch("image/*") }
                    AssistantChip("Voice", Icons.Default.Mic, Modifier.weight(1f), onOpenVoice)
                    AssistantChip("Expert", Icons.Default.Psychology, Modifier.weight(1f)) { showExpert = true }
                    AssistantChip("Smart", Icons.Default.AutoAwesome, Modifier.weight(1f)) { showRecommendations = true }
                }
            }

            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(27.dp))
                    .background(Color(0xF008170F)).border(1.4.dp, NeonGreen, RoundedCornerShape(27.dp))
                    .padding(horizontal = 6.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { imagePicker.launch("image/*") }, enabled = !busy) {
                    Icon(Icons.Default.AttachFile, "Attach image", tint = NeonGreen)
                }
                androidx.compose.foundation.text.BasicTextField(
                    value = input,
                    onValueChange = { input = it },
                    modifier = Modifier.weight(1f).padding(vertical = 12.dp),
                    enabled = !busy,
                    singleLine = true,
                    textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 12.sp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = { send() }),
                    decorationBox = { inner ->
                        Box {
                            if (input.isBlank()) Text("Ask Agriculture AI…", color = SecondaryText, fontSize = 12.sp)
                            inner()
                        }
                    }
                )
                IconButton(onClick = { send() }, enabled = !busy && input.isNotBlank()) {
                    Icon(Icons.Default.Send, "Send", tint = NeonGreen)
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                AssistantChip("Expert Advice", Icons.Default.Psychology, Modifier.weight(1f)) { showExpert = true }
                AssistantChip("Recommendations", Icons.Default.TrendingUp, Modifier.weight(1f)) { showRecommendations = true }
                AssistantChip("Calculator", Icons.Default.Calculate, Modifier.weight(1f)) { showCalculator = true }
            }
        }
    }

    if (showGuide) PromptDialog("Full Agricultural Guide", "Choose a crop, livestock or farming area to receive a structured guide.", { showGuide = false }) {
        showGuide = false; send("Create a detailed practical agricultural guide. Ask which crop, livestock or farming area I want to focus on.")
    }
    if (showExpert) PromptDialog("Expert Advice", "Describe your farming challenge and the assistant will investigate the details with you.", { showExpert = false }) {
        showExpert = false; send("Help me investigate my farming challenge like an experienced agricultural extension specialist. Explain uncertainties and practical next steps.")
    }
    if (showRecommendations) PromptDialog("Smart Recommendations", "Recommendations are better when farm location, scale, activities and goals are known.", { showRecommendations = false }) {
        showRecommendations = false; send("Help me develop practical farm recommendations. First ask about my location, farm size, current activities and goals.")
    }
    if (showCalculator) PromptDialog("Farm Calculator", "Choose a farm calculation and provide the measurements. The assistant will show its formula.", { showCalculator = false }) {
        showCalculator = false; send("Help me calculate a farm-related quantity. Ask for required measurements, show the formula and explain the result.")
    }
}

@Composable
private fun ScanOverlay() {
    val transition = rememberInfiniteTransition(label = "scan")
    val progress by transition.animateFloat(
        0f, 1f,
        infiniteRepeatable(tween(1500, easing = LinearEasing), RepeatMode.Reverse),
        label = "scanLine"
    )
    Box(Modifier.fillMaxSize().background(Color(0x1800FF66))) {
        Box(
            Modifier.fillMaxWidth().height(3.dp).align(Alignment.TopCenter)
                .offset(y = (progress * 205).dp)
                .background(Brush.horizontalGradient(listOf(Color.Transparent, NeonGreen, Gold, NeonGreen, Color.Transparent)))
        )
        Text(
            "SCANNING IMAGE",
            color = Color.White,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.TopCenter).padding(7.dp)
                .background(Color(0xC9001208), RoundedCornerShape(6.dp)).padding(horizontal = 7.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun AssistantChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier,
    onClick: () -> Unit
) {
    Row(
        modifier.height(36.dp).clip(RoundedCornerShape(22.dp))
            .background(Color(0xD0091B12)).border(1.dp, NeonGreen.copy(.55f), RoundedCornerShape(22.dp))
            .clickable(onClick = onClick).padding(horizontal = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(icon, null, tint = NeonGreen, modifier = Modifier.size(13.dp))
        Spacer(Modifier.width(3.dp))
        Text(label, color = Color.White, fontSize = 8.sp, maxLines = 1, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun PromptDialog(title: String, body: String, close: () -> Unit, action: () -> Unit) {
    AlertDialog(
        onDismissRequest = close,
        containerColor = Color(0xFF102218),
        title = { Text(title, color = Color.White) },
        text = { Text(body, color = SecondaryText) },
        confirmButton = { TextButton(onClick = action) { Text("Continue", color = NeonGreen) } },
        dismissButton = { TextButton(onClick = close) { Text("Close", color = SecondaryText) } }
    )
}
