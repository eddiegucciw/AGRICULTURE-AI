
package com.agricultureai.app.ui.screens

import android.content.Context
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.agricultureai.app.R
import com.agricultureai.app.data.ApiProvider
import com.agricultureai.app.data.ChatRequest
import com.agricultureai.app.data.ChatTurn
import com.agricultureai.app.ui.theme.*
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

private val AiGold = Color(0xFFFFC83D)
private val AiInk = Color(0xFF020B07)
private val AiGlass = Color(0xE6091B12)
private val AiGlassLight = Color(0xD9163020)
private val AiCyan = Color(0xFF32E8D0)

private const val CHAT_PREFS = "agriculture_ai_chat"
private const val CHAT_KEY = "messages"

private data class AssistantMessage(
    val text: String,
    val fromUser: Boolean
)

private enum class AssistantFeature(
    val title: String,
    val description: String,
    val icon: ImageVector
) {
    GUIDE(
        "Full Agricultural Guide",
        "Explore practical farming guidance across crops, livestock, soil, poultry, aquaculture and agribusiness.",
        Icons.Default.MenuBook
    ),
    PLANT(
        "Plant Health",
        "Start a structured crop-health assessment. You can describe the symptoms and provide observations.",
        Icons.Default.Spa
    ),
    WEATHER(
        "Weather Intelligence",
        "Explore weather information and understand how conditions affect farm operations.",
        Icons.Default.WbCloudy
    ),
    IMAGE(
        "Image Analysis",
        "Prepare a plant or farm image for analysis. Image-based diagnosis requires a supported vision model.",
        Icons.Default.ImageSearch
    ),
    VOICE(
        "Voice Assistant",
        "Use your device's speech recognition and speech output capabilities.",
        Icons.Default.Mic
    ),
    EXPERT(
        "Expert Advice",
        "Work through a farming challenge with detailed reasoning and practical next steps.",
        Icons.Default.Psychology
    ),
    RECOMMENDATIONS(
        "Smart Recommendations",
        "Build recommendations around your farm location, production and goals.",
        Icons.Default.AutoAwesome
    ),
    CALCULATOR(
        "Farm Calculator",
        "Calculate farm quantities using your own measurements and clearly explained formulas.",
        Icons.Default.Calculate
    )
}

private fun loadMessages(context: Context): List<AssistantMessage> {
    return try {
        val raw = context.getSharedPreferences(
            CHAT_PREFS,
            Context.MODE_PRIVATE
        ).getString(CHAT_KEY, null) ?: return emptyList()

        val array = JSONArray(raw)
        val result = mutableListOf<AssistantMessage>()

        for (index in 0 until array.length()) {
            val item = array.getJSONObject(index)
            val content = item.optString("text")

            if (content.isNotBlank()) {
                result.add(
                    AssistantMessage(
                        text = content,
                        fromUser = item.optBoolean("fromUser")
                    )
                )
            }
        }

        result.takeLast(100)
    } catch (_: Exception) {
        emptyList()
    }
}

private fun saveMessages(
    context: Context,
    messages: List<AssistantMessage>
) {
    try {
        val array = JSONArray()

        messages.takeLast(100).forEach { message ->
            array.put(
                JSONObject().apply {
                    put("text", message.text)
                    put("fromUser", message.fromUser)
                }
            )
        }

        context.getSharedPreferences(
            CHAT_PREFS,
            Context.MODE_PRIVATE
        ).edit()
            .putString(CHAT_KEY, array.toString())
            .apply()
    } catch (_: Exception) {
        // Conversation remains usable if local saving fails.
    }
}

@Composable
fun AssistantScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    val messages = remember {
        mutableStateListOf<AssistantMessage>().apply {
            addAll(loadMessages(context))

            if (isEmpty()) {
                add(
                    AssistantMessage(
                        "Hello! I'm Agriculture AI, your agricultural intelligence companion. Tell me what you're growing, where your farm is located and what you want to achieve. We can work through the details together.",
                        false
                    )
                )
            }
        }
    }

    var input by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var status by remember {
        mutableStateOf("Agricultural intelligence ready")
    }
    var showClearDialog by remember { mutableStateOf(false) }
    var selectedFeature by remember {
        mutableStateOf<AssistantFeature?>(null)
    }
    var showMore by remember { mutableStateOf(false) }

    fun persist() {
        saveMessages(context, messages.toList())
    }

    fun sendMessage(raw: String = input) {
        val question = raw.trim()

        if (question.length < 2 || busy) return

        val history = messages
            .takeLast(12)
            .map { message ->
                ChatTurn(
                    role = if (message.fromUser) "user" else "assistant",
                    content = message.text.take(4000)
                )
            }

        messages.add(AssistantMessage(question, true))
        input = ""
        persist()

        busy = true
        status = "Connecting to agricultural intelligence"

        scope.launch {
            try {
                val response = ApiProvider.assistant.chat(
                    ChatRequest(
                        message = question,
                        history = history
                    )
                )

                val answer = buildString {
                    append(response.answer.trim())

                    if (response.disclaimer.isNotBlank()) {
                        append("\n\n")
                        append(response.disclaimer.trim())
                    }
                }

                messages.add(
                    AssistantMessage(answer, false)
                )

                status = if (response.mode == "live-model") {
                    "Connected • Live agricultural AI"
                } else {
                    "Service status • ${response.mode}"
                }

                persist()
            } catch (_: Exception) {
                messages.add(
                    AssistantMessage(
                        "I couldn't reach the assistant service just now. Please check your internet connection and try again. If the problem continues, the AGRICULTURE AI backend may be unavailable.",
                        false
                    )
                )

                status = "Assistant service unavailable"
                persist()
            } finally {
                busy = false
            }
        }
    }

    LaunchedEffect(messages.size, busy) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(AiInk)
    ) {
        Image(
            painter = painterResource(R.drawable.ai_assistant_background),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color(0xB9000906),
                        0.27f to Color(0xA9000A06),
                        0.62f to Color(0xD9000A06),
                        1f to Color(0xF5000805)
                    )
                )
        )

        Column(
            Modifier
                .fillMaxSize()
                .padding(horizontal = 13.dp, vertical = 7.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AssistantTopBar(
                status = status,
                onClear = { showClearDialog = true }
            )

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(
                    top = 3.dp,
                    bottom = 5.dp
                ),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    AssistantWelcomeCard()
                }

                items(messages) { message ->
                    ChatBubble(message)
                }

                if (busy) {
                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(17.dp),
                                color = NeonGreen,
                                strokeWidth = 2.dp
                            )

                            Spacer(Modifier.width(9.dp))

                            Text(
                                "Agriculture AI is thinking…",
                                color = NeonGreen,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }

            QuickActionRow(
                onFullGuide = {
                    selectedFeature = AssistantFeature.GUIDE
                },
                onPlant = {
                    selectedFeature = AssistantFeature.PLANT
                },
                onWeather = {
                    selectedFeature = AssistantFeature.WEATHER
                },
                onMore = {
                    showMore = !showMore
                }
            )

            if (showMore) {
                MoreToolsPanel(
                    onFeatureSelected = {
                        selectedFeature = it
                        showMore = false
                    }
                )
            }

            MessageComposer(
                value = input,
                onValueChange = { input = it },
                enabled = !busy,
                onSend = { sendMessage() }
            )

            AssistantTools(
                onExpert = {
                    selectedFeature = AssistantFeature.EXPERT
                },
                onSmart = {
                    selectedFeature = AssistantFeature.RECOMMENDATIONS
                },
                onCalculator = {
                    selectedFeature = AssistantFeature.CALCULATOR
                }
            )
        }
    }

    selectedFeature?.let { feature ->
        FeatureDialog(
            feature = feature,
            onDismiss = { selectedFeature = null },
            onContinue = { question ->
                selectedFeature = null
                sendMessage(question)
            }
        )
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = {
                showClearDialog = false
            },
            title = {
                Text("Clear this conversation")
            },
            text = {
                Text(
                    "This removes the locally saved messages from this device."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        messages.clear()

                        messages.add(
                            AssistantMessage(
                                "Hello! I'm Agriculture AI. What would you like help with on your farm today?",
                                false
                            )
                        )

                        persist()
                        showClearDialog = false
                    }
                ) {
                    Text(
                        "Clear conversation",
                        color = NeonGreen
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showClearDialog = false
                    }
                ) {
                    Text("Cancel")
                }
            },
            containerColor = Color(0xFF102218),
            titleContentColor = Color.White,
            textContentColor = SecondaryText
        )
    }
}

@Composable
private fun FeatureDialog(
    feature: AssistantFeature,
    onDismiss: () -> Unit,
    onContinue: (String) -> Unit
) {
    var details by remember {
        mutableStateOf("")
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF102218),
        titleContentColor = Color.White,
        textContentColor = SecondaryText,
        icon = {
            Icon(
                feature.icon,
                contentDescription = null,
                tint = NeonGreen
            )
        },
        title = {
            Text(
                feature.title,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(feature.description)

                when (feature) {
                    AssistantFeature.IMAGE -> {
                        Text(
                            "Image selection and model-based image analysis will be enabled through the dedicated image-upload integration."
                        )
                    }

                    AssistantFeature.VOICE -> {
                        Text(
                            "Voice recording and speech playback require the Android speech-recognition and text-to-speech integration."
                        )
                    }

                    AssistantFeature.WEATHER -> {
                        Text(
                            "Weather information is supplied by the weather service when a location is available."
                        )
                    }

                    else -> {
                        OutlinedTextField(
                            value = details,
                            onValueChange = { details = it },
                            label = {
                                Text("Add details (optional)")
                            },
                            placeholder = {
                                Text("Describe your farm or question")
                            },
                            minLines = 2,
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = NeonGreen,
                                unfocusedBorderColor = GreenBorder,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedLabelColor = NeonGreen,
                                unfocusedLabelColor = SecondaryText
                            )
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val prompt = when (feature) {
                        AssistantFeature.GUIDE ->
                            "Give me a practical agricultural guide. Help me choose an appropriate farming area and explain the key decisions."

                        AssistantFeature.PLANT ->
                            "Help me assess a plant-health problem. Ask about the crop, its age, symptoms, location and growing conditions. Explain possible causes without claiming an uncertain diagnosis is confirmed."

                        AssistantFeature.WEATHER ->
                            "Explain how current and upcoming weather conditions should influence farm planning. Do not invent weather information."

                        AssistantFeature.IMAGE ->
                            "I want to assess a plant or farm image. Explain what observations and image details are needed for a careful assessment."

                        AssistantFeature.VOICE ->
                            "Start a conversational agricultural consultation. Keep your responses clear and easy to follow when read aloud."

                        AssistantFeature.EXPERT ->
                            "Act as an experienced agricultural extension specialist. Help me investigate this farming challenge, explain your reasoning and give practical next steps. ${details.trim()}"

                        AssistantFeature.RECOMMENDATIONS ->
                            "Help me build practical recommendations for my farm. Ask for my location, farm size, production activities and goals before making personalised recommendations. ${details.trim()}"

                        AssistantFeature.CALCULATOR ->
                            "Help me calculate a farm-related quantity. Ask what I need to calculate, collect the necessary measurements, show the formula and explain the result. ${details.trim()}"
                    }

                    onContinue(prompt)
                }
            ) {
                Text(
                    "Continue",
                    color = NeonGreen
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

@Composable
private fun MoreToolsPanel(
    onFeatureSelected: (AssistantFeature) -> Unit
) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(AiGlassLight)
            .border(
                1.dp,
                NeonGreen.copy(.6f),
                RoundedCornerShape(16.dp)
            )
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Text(
            "AGRICULTURAL TOOLS",
            color = AiGold,
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp,
            letterSpacing = 1.sp
        )

        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            ToolTile(
                "Image Analysis",
                Icons.Default.ImageSearch,
                Modifier.weight(1f)
            ) {
                onFeatureSelected(AssistantFeature.IMAGE)
            }

            ToolTile(
                "Voice Assistant",
                Icons.Default.Mic,
                Modifier.weight(1f)
            ) {
                onFeatureSelected(AssistantFeature.VOICE)
            }

            ToolTile(
                "Calculators",
                Icons.Default.Calculate,
                Modifier.weight(1f)
            ) {
                onFeatureSelected(AssistantFeature.CALCULATOR)
            }
        }
    }
}

@Composable
private fun ToolTile(
    label: String,
    icon: ImageVector,
    modifier: Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xB9091D12))
            .clickable(onClick = onClick)
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            icon,
            contentDescription = label,
            tint = NeonGreen,
            modifier = Modifier.size(24.dp)
        )

        Spacer(Modifier.height(5.dp))

        Text(
            label,
            color = Color.White,
            fontSize = 9.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun AssistantTopBar(
    status: String,
    onClear: () -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 3.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(Color(0xB50A261A))
                .border(
                    1.5.dp,
                    AiCyan.copy(alpha = .85f),
                    CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.Spa,
                null,
                tint = NeonGreen,
                modifier = Modifier.size(35.dp)
            )
        }

        Spacer(Modifier.width(10.dp))

        Column(Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "AGRICULTURE",
                    color = PrimaryText,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.ExtraBold
                )

                Spacer(Modifier.width(4.dp))

                Text(
                    "AI",
                    color = NeonGreen,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            Text(
                "Your Intelligent Agricultural Companion",
                color = SecondaryText,
                fontSize = 9.sp
            )

            Spacer(Modifier.height(3.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(
                            if (status.startsWith("Connected")) {
                                NeonGreen
                            } else {
                                AiGold
                            }
                        )
                )

                Spacer(Modifier.width(5.dp))

                Text(
                    status,
                    color = SecondaryText,
                    fontSize = 9.sp,
                    maxLines = 1
                )
            }
        }

        IconButton(onClick = onClear) {
            Icon(
                Icons.Default.DeleteOutline,
                contentDescription = "Clear conversation",
                tint = AiGold
            )
        }
    }
}

@Composable
private fun AssistantWelcomeCard() {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(top = 3.dp)
            .clip(RoundedCornerShape(19.dp))
            .background(AiGlassLight)
            .border(
                1.dp,
                NeonGreen.copy(.55f),
                RoundedCornerShape(19.dp)
            )
            .padding(14.dp)
    ) {
        Text(
            "YOUR FARMING COMPANION",
            color = AiGold,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )

        Spacer(Modifier.height(6.dp))

        Text(
            "Hello, Farmer! 🌱",
            color = Color.White,
            fontSize = 21.sp,
            fontWeight = FontWeight.ExtraBold
        )

        Text(
            "I'm Agriculture AI, your smart farming assistant.",
            color = Color.White,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(Modifier.height(7.dp))

        Text(
            "Ask about crops, animals, soil, weather, farm business and more. I can help you understand the problem and work towards a practical solution.",
            color = Color(0xFFE0E9E1),
            fontSize = 12.sp,
            lineHeight = 17.sp
        )
    }
}

@Composable
private fun ChatBubble(message: AssistantMessage) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.fromUser) {
            Arrangement.End
        } else {
            Arrangement.Start
        },
        verticalAlignment = Alignment.Top
    ) {
        if (!message.fromUser) {
            Box(
                Modifier
                    .padding(top = 4.dp)
                    .size(35.dp)
                    .clip(CircleShape)
                    .background(Color(0xB50B281A))
                    .border(1.3.dp, NeonGreen, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Spa,
                    null,
                    tint = NeonGreen,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(Modifier.width(7.dp))
        }

        Column(
            Modifier
                .widthIn(max = 330.dp)
                .clip(
                    RoundedCornerShape(
                        topStart = 17.dp,
                        topEnd = 17.dp,
                        bottomEnd = if (message.fromUser) 5.dp else 17.dp,
                        bottomStart = if (message.fromUser) 17.dp else 5.dp
                    )
                )
                .background(
                    if (message.fromUser) {
                        Color(0xE6103A21)
                    } else {
                        AiGlass
                    }
                )
                .border(
                    1.dp,
                    if (message.fromUser) {
                        NeonGreen.copy(.75f)
                    } else {
                        Color(0x9951A875)
                    },
                    RoundedCornerShape(17.dp)
                )
                .padding(
                    horizontal = 13.dp,
                    vertical = 11.dp
                )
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
private fun QuickActionRow(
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
        PromptChip(
            "Full Guide",
            Icons.Default.MenuBook,
            Modifier.weight(1f),
            onFullGuide
        )

        PromptChip(
            "Plant Help",
            Icons.Default.Spa,
            Modifier.weight(1f),
            onPlant
        )

        PromptChip(
            "Weather",
            Icons.Default.WbCloudy,
            Modifier.weight(1f),
            onWeather
        )

        PromptChip(
            "More",
            Icons.Default.ExpandMore,
            Modifier.weight(.72f),
            onMore
        )
    }
}

@Composable
private fun PromptChip(
    label: String,
    icon: ImageVector,
    modifier: Modifier,
    onClick: () -> Unit
) {
    Row(
        modifier
            .height(38.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(Color(0xB8091B12))
            .border(
                1.dp,
                NeonGreen.copy(.65f),
                RoundedCornerShape(22.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            icon,
            null,
            tint = NeonGreen,
            modifier = Modifier.size(15.dp)
        )

        Spacer(Modifier.width(4.dp))

        Text(
            label,
            color = Color.White,
            fontSize = 9.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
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
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(32.dp))
            .background(Color(0xE908170F))
            .border(
                1.5.dp,
                NeonGreen.copy(.9f),
                RoundedCornerShape(32.dp)
            )
            .padding(
                horizontal = 9.dp,
                vertical = 6.dp
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            Icons.Default.Chat,
            contentDescription = "Message",
            tint = NeonGreen,
            modifier = Modifier
                .padding(horizontal = 8.dp)
                .size(23.dp)
        )

        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.weight(1f),
            enabled = enabled,
            placeholder = {
                Text(
                    "Ask Agriculture AI…",
                    color = SecondaryText,
                    fontSize = 13.sp
                )
            },
            textStyle = LocalTextStyle.current.copy(
                color = Color.White,
                fontSize = 13.sp
            ),
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                imeAction = ImeAction.Send
            ),
            keyboardActions = KeyboardActions(
                onSend = { onSend() }
            ),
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
            modifier = Modifier
                .size(43.dp)
                .clip(CircleShape)
                .background(NeonGreen)
        ) {
            Icon(
                Icons.Default.Send,
                "Send question",
                tint = AiInk,
                modifier = Modifier.size(23.dp)
            )
        }
    }
}

@Composable
private fun AssistantTools(
    onExpert: () -> Unit,
    onSmart: () -> Unit,
    onCalculator: () -> Unit
) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        AssistantTool(
            "Expert",
            "Advice",
            Icons.Default.Psychology,
            Modifier.weight(1f),
            onExpert
        )

        AssistantTool(
            "Smart",
            "Guidance",
            Icons.Default.TrendingUp,
            Modifier.weight(1f),
            onSmart
        )

        AssistantTool(
            "Farm",
            "Calculator",
            Icons.Default.Calculate,
            Modifier.weight(1f),
            onCalculator
        )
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
        modifier
            .height(76.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xB9091D12))
            .border(
                1.dp,
                Color(0xAA279A4D),
                RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onClick)
            .padding(
                vertical = 7.dp,
                horizontal = 3.dp
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            icon,
            null,
            tint = NeonGreen,
            modifier = Modifier.size(25.dp)
        )

        Spacer(Modifier.height(3.dp))

        Text(
            first,
            color = Color.White,
            fontSize = 9.sp,
            fontWeight = FontWeight.SemiBold
        )

        Text(
            second,
            color = Color.White,
            fontSize = 9.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}
