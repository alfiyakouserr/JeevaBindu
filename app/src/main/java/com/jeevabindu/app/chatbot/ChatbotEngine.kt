package com.jeevabindu.app.chatbot

import android.content.Context
import org.json.JSONObject
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ChatbotEngine @Inject constructor(
    @dagger.hilt.android.qualifiers.ApplicationContext private val context: Context
) {
    private val knowledgeBase: JSONObject by lazy {
        try {
            val json = context.assets.open("chatbot_knowledge.json")
                .bufferedReader().use { it.readText() }
            JSONObject(json)
        } catch (_: Exception) {
            JSONObject()
        }
    }

    fun getResponse(query: String, language: String): String {
        val q = query.lowercase(Locale.getDefault()).trim()
        val lang = language.ifEmpty { "en" }
        val responses = knowledgeBase.optJSONObject(lang) ?: knowledgeBase.optJSONObject("en")
        responses?.keys()?.forEach { key ->
            if (q.contains(key.lowercase())) {
                return responses.getString(key)
            }
        }
        return fallback(lang, q)
    }

    private fun fallback(lang: String, q: String): String = when {
        q.contains("hello") || q.contains("hi") || q.contains("namaste") ->
            when (lang) {
                "kn" -> "ನಮಸ್ಕಾರ! ನಾನು ಜೀವ ಬಿಂದು ಸಹಾಯಕ. ನಿಮಗೆ ಹೇಗೆ ಸಹಾಯ ಮಾಡಲಿ?"
                "hi" -> "नमस्ते! मैं जीवा बिंदु सहायक हूँ। मैं आपकी कैसे मदद कर सकता हूँ?"
                else -> "Hello! I am JeevaBindu assistant. Ask about eligibility, donation camps, or emergencies."
            }
        q.contains("eligible") || q.contains("criteria") ->
            when (lang) {
                "kn" -> "ದಾನ ಮಾಡಲು 18-65 ವಯಸ್ಸು, ಕನಿಷ್ಠ 45 ಕೆಜಿ ತೂಕ ಮತ್ತು ಕೊನೆಯ ದಾನದಿಂದ 90 ದಿನಗಳು ಬೇಕು."
                "hi" -> "दान के लिए 18-65 आयु, कम से कम 45 किग्रा वजन और पिछले दान के 90 दिन बाद ही योग्य हैं।"
                else -> "To donate: age 18-65, weight 45kg+, wait 90 days between donations."
            }
        q.contains("emergency") || q.contains("sos") ->
            when (lang) {
                "kn" -> "ತುರ್ತು ಪರಿಸ್ಥಿತಿಯಲ್ಲಿ ಡ್ಯಾಶ್‌ಬೋರ್ಡ್‌ನ SOS ಬಟನ್ ಒತ್ತಿ."
                "hi" -> "आपातकाल में डैशबोर्ड पर SOS बटन दबाएं।"
                else -> "In emergency, tap the red SOS button on the dashboard."
            }
        else ->
            when (lang) {
                "kn" -> "ದಾನ ಪಾತ್ರ, ರಕ್ತ ಗುಂಪು, ಅಥವಾ ಆರೋಗ್ಯ ಪರೀಕ್ಷೆ ಬಗ್ಗೆ ಕೇಳಿ."
                "hi" -> "दान, रक्त समूह, या स्वास्थ्य जांच के बारे में पूछें।"
                else -> "Ask about donation steps, blood groups, health check, or camps."
            }
    }
}
