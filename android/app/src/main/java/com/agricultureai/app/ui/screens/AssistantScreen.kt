package com.agricultureai.app.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.agricultureai.app.R
import com.agricultureai.app.data.ApiProvider
import com.agricultureai.app.data.ChatRequest
import com.agricultureai.app.ui.theme.*
import kotlinx.coroutines.launch

private val AiGold = Color(0xFFFFC83D)
private val AiInk = Color(0xFF020B07)
private val AiGlass = Color(0xE6091B12)
private val AiGlassLight = Color(0xD9163020)
private val AiCyan = Color(0xFF32E8D0)

private data class AssistantMessage(
    val text: String,
    val fromUser: Boolean
)

@Composable
fun AssistantScreen() {
    val messages = remember {
        mutableStateListOf(
            AssistantMessage(
                "Hello! I'm Agriculture AI, your intelligent agricultural companion. Ask me about crops, livestock, soil, weather, farm management or agribusiness. I'll help you work through the details.",
                false
            )
        )
    }
    var input by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var connectionStatus by remember { mutableStateOf("Agricultural intelligence ready") }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    fun sendMessage(raw: String = input) {
        val question = raw.trim()
        if (question.isEmpty() || busy) return
        messages.add(AssistantMessage(question, true))
        input = ""
        busy = true
        scope.launch {
            try {
                val response = ApiProvider.assistant.chat(ChatRequest(question))
                val answer = buildString {
                    append(response.answer.trim())
                    if (response.disclaimer.isNotBlank()) {
                        append("\n\n")
                        append(response.disclaimer.trim())
                    }
                }
                messages.add(AssistantMessage(answer, false))
                connectionStatus = if (response.mode.equals("demo", ignoreCase = true)) {
                    "Demo response • live model not confirmed"
                } else {
                    "Connected • ${response.mode}"
                }
            } catch (error: Exception) {
                messages.add(
                    AssistantMessage(
                        "I couldn't connect to the assistant service just now. Please check your internet connection and try again. If the problem continues, the AGRICULTURE AI backend may be unavailable.",
                        false
                    )
                )
                connectionStatus = "Assistant service unavailable"
            } finally {
                busy = false
            }
        }
    }

    LaunchedEffect(messages.size, busy) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.lastIndex)
    }

    Box(Modifier.fillMaxSize().background(AiInk)) {
        Image(
            painter = painterResource(R.drawable.ai_assistant_background),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            Modifier.fillMaxSize().background(
                Brush.verticalGradient(
                    0f to Color(0xB9000906),
                    0.27f to Color(0xA9000A06),
                    0.62f to Color(0xD9000A06),
                    1f to Color(0xF5000805)
                )
            )
        )

        Column(
            Modifier.fillMaxSize().padding(horizontal = 13.dp, vertical = 7.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AssistantTopBar(connectionStatus)

            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(top = 3.dp, bottom = 5.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item { AssistantWelcomeCard() }
                items(messages) { message ->
                    ChatBubble(message)
                }
                if (busy) {
                    item {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(17.dp),
                                color = NeonGreen,
                                strokeWidth = 2.dp
                            )
                            Spacer(Modifier.width(9.dp))
                            Text("Agriculture AI is thinking…", color = NeonGreen, fontSize = 12.sp)
                        }
                    }
                }
            }

            QuickPromptRow(
                onFullGuide = { sendMessage("Give me a detailed, practical farming guide for a small-scale farmer in Kenya. Ask me what crop or livestock I want to focus on if needed.") },
                onPlant = {
                    messages.add(
                        AssistantMessage(
                            "Plant diagnosis works best with a clear photo, but image upload is not connected to this chat yet. Describe the crop, visible symptoms, affected plant parts and when the problem started, and I can help narrow it down.",
                            false
                        )
                    )
                },
                onWeather = { sendMessage("Help me understand the weather factors I should consider before planning farm activities in Kenya. Ask for my county and crop if needed.") },
                onMore = { sendMessage("Show me the main ways you can help with crop production, livestock, soil health, poultry, aquaculture and farm business in Kenya.") }
            )

            MessageComposer(
                value = input,
                onValueChange = { input = it },
                enabled = !busy,
                onSend = { sendMessage() }
            )

            AssistantTools(
                onVoice = {
                    messages.add(AssistantMessage("Voice input is not enabled in this version yet. You can type your question in the message box below.", false))
                },
                onImage = {
                    messages.add(AssistantMessage("Image upload and visual diagnosis are not connected yet. For now, describe what you see on the plant or animal and I'll help you assess it.", false))
                },
                onExpert = { sendMessage("Act as an experienced agricultural extension specialist. Help me solve a farming problem step by step, explain why each recommendation matters, and ask for missing details instead of guessing.") },
                onSmart = { sendMessage("Give me practical, locally relevant recommendations to improve my farm. Start by asking about my location, farm size and what I produce.") }
            )
        }
    }
}

@Composable
private fun AssistantTopBar(status: String) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 3.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(52.dp).clip(CircleShape)
                .background(Color(0xB50A261A))
                .border(1.5.dp, AiCyan.copy(alpha = .85f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Spa, null, tint = NeonGreen, modifier = Modifier.size(35.dp))
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("AGRICULTURE", color = PrimaryText, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.width(4.dp))
                Text("AI", color = NeonGreen, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
            }
            Text("Your Intelligent Agricultural Companion", color = SecondaryText, fontSize = 9.sp)
            Spacer(Modifier.height(3.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(6.dp).clip(CircleShape).background(if (status.startsWith("Connected")) NeonGreen else AiGold))
                Spacer(Modifier.width(5.dp))
                Text(status, color = SecondaryText, fontSize = 9.sp, maxLines = 1)
            }
        }
        Row(
            Modifier.clip(CircleShape).background(Color(0xB5102B1B))
                .border(1.dp, AiGold.copy(.55f), CircleShape).padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Star, null, tint = AiGold, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(5.dp))
            Text("Premium", color = PrimaryText, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun AssistantWelcomeCard() {
    Row(
        Modifier.fillMaxWidth().padding(top = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            Modifier.weight(1f).clip(RoundedCornerShape(19.dp))
                .background(AiGlassLight)
                .border(1.dp, NeonGreen.copy(.55f), RoundedCornerShape(19.dp))
                .padding(14.dp)
        ) {
            Text("YOUR FARMING COMPANION", color = AiGold, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            Spacer(Modifier.height(6.dp))
            Text("Hello, Farmer! 👋", color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.ExtraBold)
            Text("I'm Agriculture AI, your smart farming assistant.", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(7.dp))
            Text("Ask me about crops, animals, soil, weather and more…", color = Color(0xFFE0E9E1), fontSize = 12.sp, lineHeight = 17.sp)
        }
    }
}

@Composable
private fun ChatBubble(message: AssistantMessage) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.fromUser) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Top
    ) {
        if (!message.fromUser) {
            Box(
                Modifier.padding(top = 4.dp).size(35.dp).clip(CircleShape)
                    .background(Color(0xB50B281A)).border(1.3.dp, NeonGreen, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Spa, null, tint = NeonGreen, modifier = Modifier.size(24.dp))
            }
            Spacer(Modifier.width(7.dp))
        }
        Column(
            Modifier.widthIn(max = 330.dp).clip(
                RoundedCornerShape(
                    topStart = 17.dp,
                    topEnd = 17.dp,
                    bottomEnd = if (message.fromUser) 5.dp else 17.dp,
                    bottomStart = if (message.fromUser) 17.dp else 5.dp
                )
            ).background(if (message.fromUser) Color(0xE6103A21) else AiGlass)
                .border(1.dp, if (message.fromUser) NeonGreen.copy(.75f) else Color(0x9951A875), RoundedCornerShape(17.dp))
                .padding(horizontal = 13.dp, vertical = 11.dp)
        ) {
            Text(
                message.text,
                color = Color.White,
                fontSize = 13.sp,
                lineHeight = 19.sp
            )
            Spacer(Modifier.height(4.dp))
            Text(
                if (message.fromUser) "YOU" else "AGRICULTURE AI",
                color = if (message.fromUser) NeonGreen else SecondaryText,
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = .7.sp
            )
        }
    }
}

@Composable
private fun QuickPromptRow(
    onFullGuide: () -> Unit,
    onPlant: () -> Unit,
    onWeather: () -> Unit,
    onMore: () -> Unit
) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PromptChip("Full Guide", Icons.Default.MenuBook, Modifier.weight(1f), onFullGuide)
        PromptChip("Plant Help", Icons.Default.CameraAlt, Modifier.weight(1f), onPlant)
        PromptChip("Weather", Icons.Default.WbCloudy, Modifier.weight(1f), onWeather)
        PromptChip("More", Icons.Default.ExpandMore, Modifier.weight(.72f), onMore)
    }
}

@Composable
private fun PromptChip(label: String, icon: ImageVector, modifier: Modifier, onClick: () -> Unit) {
    Row(
        modifier.height(38.dp).clip(RoundedCornerShape(22.dp))
            .background(Color(0xB8091B12)).border(1.dp, NeonGreen.copy(.65f), RoundedCornerShape(22.dp))
            .clickable(onClick = onClick).padding(horizontal = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(icon, null, tint = NeonGreen, modifier = Modifier.size(15.dp))
        Spacer(Modifier.width(4.dp))
        Text(label, color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
    }
}

@Composable
private fun MessageComposer(
    value: String,
    onValueChange: (String) -> Unit,
    enabled: Boolean,
    onSend: () -> Unit
) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(32.dp))
            .background(Color(0xE908170F))
            .border(1.5.dp, NeonGreen.copy(.9f), RoundedCornerShape(32.dp))
            .padding(horizontal = 9.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(43.dp).clip(CircleShape).background(Color(0xFF123B24))
                .border(1.dp, NeonGreen, CircleShape), contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.MicNone, "Voice input not enabled", tint = NeonGreen, modifier = Modifier.size(25.dp))
        }
        Spacer(Modifier.width(8.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.weight(1f),
            enabled = enabled,
            placeholder = { Text("Ask Agriculture AI…", color = SecondaryText, fontSize = 13.sp) },
            textStyle = LocalTextStyle.current.copy(color = Color.White, fontSize = 13.sp),
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
            keyboardActions = KeyboardActions(onSend = { onSend() }),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color.Transparent,
                unfocusedBorderColor = Color.Transparent,
                disabledBorderColor = Color.Transparent,
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                cursorColor = NeonGreen
            )
        )
        Spacer(Modifier.width(5.dp))
        IconButton(
            onClick = onSend,
            enabled = enabled && value.isNotBlank(),
            modifier = Modifier.size(43.dp).clip(CircleShape).background(NeonGreen)
        ) {
            Icon(Icons.Default.Send, "Send question", tint = AiInk, modifier = Modifier.size(23.dp))
        }
    }
}

@Composable
private fun AssistantTools(
    onVoice: () -> Unit,
    onImage: () -> Unit,
    onExpert: () -> Unit,
    onSmart: () -> Unit
) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        AssistantTool("Voice", "Assistant", Icons.Default.GraphicEq, Modifier.weight(1f), onVoice)
        AssistantTool("Image", "Analysis", Icons.Default.ImageSearch, Modifier.weight(1f), onImage)
        AssistantTool("Expert", "Advice", Icons.Default.Psychology, Modifier.weight(1f), onExpert)
        AssistantTool("Smart", "Guidance", Icons.Default.TrendingUp, Modifier.weight(1f), onSmart)
    }
}

@Composable
private fun AssistantTool(
    first: String,
    second: String,
    icon: ImageVector,
    modifier: Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier.height(76.dp).clip(RoundedCornerShape(14.dp))
            .background(Color(0xB9091D12))
            .border(1.dp, Color(0xAA279A4D), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick).padding(vertical = 7.dp, horizontal = 3.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(icon, null, tint = NeonGreen, modifier = Modifier.size(25.dp))
        Spacer(Modifier.height(3.dp))
        Text(first, color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.SemiBold)
        Text(second, color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.SemiBold)
    }
}
