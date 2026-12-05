package com.example.myapplication.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.BuildConfig
import com.example.myapplication.data.model.ChatMessage
import com.example.myapplication.data.remote.AIProvider
import com.example.myapplication.data.repository.ChatRepository
import kotlinx.coroutines.launch

class ChatViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = application.getSharedPreferences("FluentUpChatPrefs", Context.MODE_PRIVATE)
    private val repository = ChatRepository()

    private val welcomeMessage = ChatMessage(
        text = "Hello! 👋 I'm your personal English teacher.\n\nLet's improve your English together!\n\nTell me, how was your day today?",
        isUser = false
    )

    var messages by mutableStateOf(listOf(welcomeMessage))
        private set

    var isLoading by mutableStateOf(false)
        private set

    var statusMessage by mutableStateOf<String?>(null)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var selectedProvider by mutableStateOf(AIProvider.GEMINI)
        private set

    var isFallbackEnabled by mutableStateOf(prefs.getBoolean("is_fallback_enabled", true))
        private set

    fun setProvider(provider: AIProvider) {
        selectedProvider = provider
    }

    fun updateFallbackEnabled(enabled: Boolean) {
        isFallbackEnabled = enabled
        prefs.edit().putBoolean("is_fallback_enabled", enabled).apply()
    }

    val isApiKeyValid: Boolean
        get() = when (selectedProvider) {
            AIProvider.GEMINI -> BuildConfig.GEMINI_API_KEY.isNotBlank() && BuildConfig.GEMINI_API_KEY != "YOUR_GEMINI_API_KEY"
            AIProvider.GROQ -> BuildConfig.GROQ_API_KEY.isNotBlank() && BuildConfig.GROQ_API_KEY != "YOUR_GROQ_API_KEY"
            AIProvider.CLOUDFLARE -> true // Cloudflare worker proxy requires no local API key
        }

    fun sendMessage(text: String) {
        if (text.isBlank() || isLoading) return
        if (!isApiKeyValid) {
            errorMessage = when (selectedProvider) {
                AIProvider.GEMINI -> "Gemini API key is missing or invalid. Please add your key to local.properties as gemini.api.key=YOUR_KEY"
                AIProvider.GROQ -> "Groq API key is missing or invalid. Please add your key to local.properties as groq.api.key=YOUR_KEY"
                AIProvider.CLOUDFLARE -> ""
            }
            return
        }

        val userMsg = ChatMessage(text = text.trim(), isUser = true)
        messages = messages + userMsg
        isLoading = true
        statusMessage = null
        errorMessage = null

        viewModelScope.launch {
            try {
                val replyText = repository.sendMessage(
                    history = messages,
                    provider = selectedProvider,
                    fallbackEnabled = isFallbackEnabled
                ) { retryMsg ->
                    statusMessage = retryMsg
                }
                val aiMsg = ChatMessage(text = replyText, isUser = false)
                messages = messages + aiMsg
            } catch (e: Exception) {
                val rawMsg = e.localizedMessage ?: "An error occurred while connecting to AI."
                errorMessage = rawMsg
            } finally {
                isLoading = false
                statusMessage = null
            }
        }
    }

    fun clearChat() {
        messages = listOf(welcomeMessage)
        statusMessage = null
        errorMessage = null
    }

    fun newChat() {
        clearChat()
    }
}
