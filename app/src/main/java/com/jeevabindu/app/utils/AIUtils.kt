package com.jeevabindu.app.utils

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import java.util.Locale

class AIUtils(private val context: Context) : TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = null
    private var isTtsReady = false

    init {
        tts = TextToSpeech(context, this)
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            isTtsReady = true
            tts?.language = Locale.getDefault()
        }
    }

    fun speak(text: String) {
        if (isTtsReady) {
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, null)
        }
    }

    fun stopSpeaking() {
        tts?.stop()
    }

    fun shutdown() {
        tts?.shutdown()
    }

    // --- Voice Commands ---

    fun startListening(onResult: (String) -> Unit) {
        val recognizer = SpeechRecognizer.createSpeechRecognizer(context)
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
        }

        recognizer.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {}
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {}
            override fun onError(error: Int) {}
            override fun onResults(results: Bundle?) {
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                if (!matches.isNullOrEmpty()) {
                    onResult(matches[0])
                }
            }
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })

        recognizer.startListening(intent)
    }

    // --- Local Rule-based Chatbot ---

    fun getChatbotResponse(query: String): String {
        val q = query.lowercase()
        return when {
            q.contains("hello") || q.contains("hi") -> "Namaste! I am Jeeva-Bindu assistant. How can I help you today?"
            q.contains("eligible") || q.contains("criteria") -> "To donate, you must be between 18-65 years old, weigh at least 45kg, and have not donated in the last 90 days."
            q.contains("how to donate") -> "You can find active emergency requests on the dashboard and click 'I AM COMING' to respond."
            q.contains("benefit") -> "Donating blood helps save lives, improves heart health, and stimulates blood cell production."
            q.contains("emergency") -> "In an emergency, click the SOS button or create an 'Emergency Blood Request' from the dashboard."
            q.contains("myth") -> "Myth: Blood donation is painful. Fact: It's just a quick prick and you save up to 3 lives!"
            else -> "I'm still learning. You can ask about donation eligibility, benefits, or how to use the app."
        }
    }

    // --- Health Checker Logic ---

    fun checkEligibility(age: Int, weight: Int, lastDonationDays: Int, hasFever: Boolean, hasBP: Boolean): Pair<Boolean, String> {
        if (age < 18 || age > 65) return false to "Age must be between 18 and 65 years."
        if (weight < 45) return false to "Weight must be at least 45 kg."
        if (lastDonationDays < 90) return false to "You must wait 90 days between donations. Days remaining: ${90 - lastDonationDays}"
        if (hasFever) return false to "You should not donate if you have a fever."
        if (hasBP) return false to "Please consult a doctor if you have blood pressure issues before donating."
        
        return true to "You are eligible to donate blood! Thank you for being a hero."
    }
}
