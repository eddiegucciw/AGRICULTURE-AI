package com.agricultureai.app.ui.screens
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.agricultureai.app.data.*
import com.agricultureai.app.ui.ScreenHeader
import com.agricultureai.app.ui.theme.*
import kotlinx.coroutines.launch

private data class ChatMessage(val text: String, val user: Boolean)

@Composable
fun AssistantScreen() {
    val messages = remember { mutableStateListOf(
        ChatMessage("Hello! I'm Agriculture AI. Ask me about crops, livestock, soil, weather or agribusiness.", false)
    ) }
    var input by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("Assistant service") }
    val scope = rememberCoroutineScope()

    fun send() {
        val question = input.trim()
        if (question.isEmpty() || busy) return
        input = ""
        messages.add(ChatMessage(question, true))
        busy = true
        scope.launch {
            try {
                val response = ApiProvider.assistant.chat(ChatRequest(question))
                messages.add(ChatMessage(response.answer + "\n\n" + response.disclaimer, false))
                status = if (response.mode == "demo") "Demo mode • configure a model provider for live AI" else "Connected • ${response.mode}"
            } catch (e: Exception) {
                messages.add(ChatMessage("I couldn't reach the assistant service. Check that the backend is running and API_BASE_URL is correct.", false))
                status = "Backend connection unavailable"
            } finally { busy = false }
        }
    }

    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        ScreenHeader("AI Assistant", "Your intelligent agricultural companion")
        Text(status, color = SecondaryText, fontSize = 11.sp)
        LazyColumn(Modifier.weight(1f).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            items(messages) { msg ->
                Row(Modifier.fillMaxWidth(),
                    horizontalArrangement = if (msg.user) Arrangement.End else Arrangement.Start) {
                    Surface(shape = RoundedCornerShape(16.dp),
                        color = if (msg.user) ElevatedGreen else SurfaceGreen,
                        border = androidx.compose.foundation.BorderStroke(1.dp, GreenBorder)) {
                        Text(msg.text, Modifier.widthIn(max = 310.dp).padding(13.dp),
                            color = PrimaryText, fontSize = 14.sp, lineHeight = 20.sp)
                    }
                }
            }
            if (busy) item { Text("Agriculture AI is thinking…", color = NeonGreen) }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(value = input, onValueChange = { input = it },
                modifier = Modifier.weight(1f), enabled = !busy,
                placeholder = { Text("Ask about agriculture…") },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { send() }))
            IconButton(onClick = { send() }, enabled = input.isNotBlank() && !busy) {
                Icon(Icons.Default.Send, "Send message", tint = NeonGreen)
            }
        }
    }
}
