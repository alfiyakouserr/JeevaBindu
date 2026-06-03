package com.jeevabindu.app.data.repository

import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import com.jeevabindu.app.data.local.ChatDao
import com.jeevabindu.app.model.ChatMessage
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ChatRepository @Inject constructor(
    private val chatDao: ChatDao
) {
    // You should provide your API Key here. In production, use BuildConfig or local.properties
    private val generativeModel = GenerativeModel(
        modelName = "gemini-1.5-flash",
        apiKey = "YOUR_GEMINI_API_KEY" 
    )

    private val systemPrompt = """
        You are 'Jeeva Bindu AI', a specialized assistant for a blood donation app.
        Your goal is to answer questions related to blood donation, hemoglobin, health eligibility, and nutrition for donors.
        
        RULES:
        1. If the question is NOT about health, blood, or donation, politely decline: 
           'I am only trained to answer questions related to blood donation and health. How can I help you with donation today?'
        2. Keep answers concise and professional.
        3. Do not provide medical prescriptions, only general health advice.
    """.trimIndent()

    val chatHistory: Flow<List<ChatMessage>> = chatDao.getAllMessages()

    suspend fun getAiResponse(userMessage: String): String {
        return try {
            val response = generativeModel.generateContent(
                content {
                    text(systemPrompt)
                    text("User: $userMessage")
                }
            )
            response.text ?: "I'm sorry, I couldn't process that."
        } catch (e: Exception) {
            "Error: ${e.localizedMessage}. Please check your connection and try again."
        }
    }

    suspend fun saveMessage(text: String, isUser: Boolean) {
        chatDao.insertMessage(ChatMessage(text = text, isUser = isUser))
    }

    suspend fun clearHistory() {
        chatDao.clearHistory()
    }
}
