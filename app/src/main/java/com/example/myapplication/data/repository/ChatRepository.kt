package com.example.myapplication.data.repository

import com.example.myapplication.BuildConfig
import com.example.myapplication.data.model.ChatMessage
import com.example.myapplication.data.remote.AIProvider
import com.example.myapplication.data.remote.CloudflareService
import com.example.myapplication.data.remote.GeminiService
import com.example.myapplication.data.remote.GroqService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ChatRepository(
    private val geminiService: GeminiService = GeminiService(BuildConfig.GEMINI_API_KEY),
    private val groqService: GroqService = GroqService(BuildConfig.GROQ_API_KEY),
    private val cloudflareService: CloudflareService = CloudflareService()
) {
    suspend fun sendMessage(
        history: List<ChatMessage>,
        provider: AIProvider = AIProvider.GEMINI,
        onRetry: (String) -> Unit = {}
    ): String = withContext(Dispatchers.IO) {
        when (provider) {
            AIProvider.GEMINI -> geminiService.generateResponse(history, onRetry)
            AIProvider.GROQ -> groqService.generateResponse(history, onRetry)
            AIProvider.CLOUDFLARE -> cloudflareService.generateResponse(history, onRetry)
        }
    }
}
