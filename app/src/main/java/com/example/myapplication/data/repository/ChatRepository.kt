package com.example.myapplication.data.repository

import com.example.myapplication.BuildConfig
import com.example.myapplication.data.model.ChatMessage
import com.example.myapplication.data.remote.AIProvider
import com.example.myapplication.data.remote.CloudflareService
import com.example.myapplication.data.remote.GeminiService
import com.example.myapplication.data.remote.GroqService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.CancellationException

class ChatRepository(
    private val geminiService: GeminiService = GeminiService(BuildConfig.GEMINI_API_KEY),
    private val groqService: GroqService = GroqService(BuildConfig.GROQ_API_KEY),
    private val cloudflareService: CloudflareService = CloudflareService()
) {
    suspend fun sendMessage(
        history: List<ChatMessage>,
        provider: AIProvider = AIProvider.GEMINI,
        fallbackEnabled: Boolean = true,
        onRetry: (String) -> Unit = {}
    ): String = withContext(Dispatchers.IO) {
        val sequence = when (provider) {
            AIProvider.GEMINI -> listOf(AIProvider.GEMINI, AIProvider.GROQ, AIProvider.CLOUDFLARE)
            AIProvider.GROQ -> listOf(AIProvider.GROQ, AIProvider.CLOUDFLARE, AIProvider.GEMINI)
            AIProvider.CLOUDFLARE -> listOf(AIProvider.CLOUDFLARE, AIProvider.GEMINI, AIProvider.GROQ)
        }

        val providersToTry = if (fallbackEnabled) sequence else listOf(provider)
        var lastException: Exception? = null

        for ((index, currentProvider) in providersToTry.withIndex()) {
            try {
                if (index > 0) {
                    val prevName = providerName(providersToTry[index - 1])
                    val currName = providerName(currentProvider)
                    onRetry("$prevName is busy. Trying $currName...")
                }

                return@withContext when (currentProvider) {
                    AIProvider.GEMINI -> geminiService.generateResponse(history, onRetry)
                    AIProvider.GROQ -> groqService.generateResponse(history, onRetry)
                    AIProvider.CLOUDFLARE -> cloudflareService.generateResponse(history, onRetry)
                }
            } catch (e: Exception) {
                if (e is CancellationException) {
                    throw e
                }
                lastException = e as? Exception ?: Exception(e.message)

                val msg = e.localizedMessage?.lowercase() ?: ""
                val isPermanent = msg.contains("400") || 
                                  msg.contains("bad request") || 
                                  msg.contains("invalid api key") || 
                                  msg.contains("unauthorized") || 
                                  e is IllegalArgumentException

                if (isPermanent || !fallbackEnabled || index == providersToTry.size - 1) {
                    if (index == providersToTry.size - 1 && fallbackEnabled && !isPermanent) {
                        throw Exception("All AI providers are currently unavailable. Please try again later.")
                    }
                    throw lastException!!
                }
            }
        }

        throw lastException ?: Exception("All AI providers are currently unavailable. Please try again later.")
    }

    private fun providerName(provider: AIProvider): String = when (provider) {
        AIProvider.GEMINI -> "Gemini"
        AIProvider.GROQ -> "Groq"
        AIProvider.CLOUDFLARE -> "Cloudflare"
    }
}
