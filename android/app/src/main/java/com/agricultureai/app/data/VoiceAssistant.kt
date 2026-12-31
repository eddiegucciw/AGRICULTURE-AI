package com.agricultureai.app.data

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import java.util.Locale

class VoiceAssistant(
    context: Context,
    private val onResult: (String) -> Unit,
    private val onState: (String) -> Unit
) : RecognitionListener, TextToSpeech.OnInitListener {

    private val appContext = context.applicationContext
    private var recognizer: SpeechRecognizer? = null
    private var tts: TextToSpeech? = TextToSpeech(appContext, this)
    private var ttsReady = false

    fun startListening() {
        if (!SpeechRecognizer.isRecognitionAvailable(appContext)) {
            onState("Speech recognition isn't available on this device.")
            return
        }
        stopAndDestroyRecognizer()
        recognizer = SpeechRecognizer.createSpeechRecognizer(appContext).also { speech ->
            speech.setRecognitionListener(this)
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-KE")
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
                putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak to Agriculture AI")
            }
            onState("Listening…")
            speech.startListening(intent)
        }
    }

    fun stopListening() {
        recognizer?.stopListening()
    }

    fun speak(text: String) {
        if (ttsReady && text.isNotBlank()) {
            tts?.speak(text.take(3500), TextToSpeech.QUEUE_FLUSH, null, "agriculture-ai-response")
        }
    }

    fun release() {
        stopAndDestroyRecognizer()
        tts?.stop()
        tts?.shutdown()
        tts = null
    }

    private fun stopAndDestroyRecognizer() {
        recognizer?.cancel()
        recognizer?.destroy()
        recognizer = null
    }

    override fun onInit(status: Int) {
        ttsReady = status == TextToSpeech.SUCCESS
        if (ttsReady) {
            val result = tts?.setLanguage(Locale("en", "KE"))
            if (result == TextToSpeech.LANG_MISSING_DATA ||
                result == TextToSpeech.LANG_NOT_SUPPORTED) {
                tts?.language = Locale.ENGLISH
            }
        }
    }

    override fun onReadyForSpeech(params: Bundle?) { onState("Listening…") }
    override fun onBeginningOfSpeech() { onState("I'm listening…") }
    override fun onRmsChanged(rmsdB: Float) {}
    override fun onBufferReceived(buffer: ByteArray?) {}
    override fun onEndOfSpeech() { onState("Understanding your request…") }
    override fun onError(error: Int) {
        onState(when (error) {
            SpeechRecognizer.ERROR_NO_MATCH -> "I didn't catch that. Please try again."
            SpeechRecognizer.ERROR_NETWORK -> "Speech service needs a connection."
            SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Microphone permission is required."
            SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "I didn't hear anything. Try again."
            else -> "Voice input stopped. Tap the microphone to retry."
        })
    }
    override fun onResults(results: Bundle?) {
        val text = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
            ?.firstOrNull().orEmpty()
        if (text.isNotBlank()) onResult(text)
        onState(if (text.isBlank()) "Ready when you are" else "Request captured")
    }
    override fun onPartialResults(partialResults: Bundle?) {}
    override fun onEvent(eventType: Int, params: Bundle?) {}
}
