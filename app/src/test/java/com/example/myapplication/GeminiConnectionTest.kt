package com.example.myapplication

import com.example.myapplication.data.model.ChatMessage
import com.example.myapplication.data.remote.GeminiService
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GeminiConnectionTest {

    @Test
    fun testModelDiscoveryAndChat() {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isBlank() || apiKey == "YOUR_GEMINI_API_KEY") {
            println("Skipping GeminiConnectionTest: API key not configured in local.properties.")
            return
        }

        val service = GeminiService(apiKey)
        runBlocking {
            val discovered = service.discoverModels()
            println("Discovered CHAT_MODEL: ${discovered.chatModel}")
            println("Discovered TTS_MODEL: ${discovered.ttsModel}")

            assertFalse("Chat model should not be null or blank", discovered.chatModel.isBlank())
            assertFalse("Chat model must not be a TTS model", discovered.discoveredTtsCheck())

            val history = listOf(
                ChatMessage(text = "Hello, I want to learn English.", isUser = true)
            )
            val response = service.generateResponse(history)
            println("Gemini API Real Response: $response")
            assertTrue("Response should not be blank", response.isNotBlank())
        }
    }

    private fun GeminiService.DiscoveredModels.discoveredTtsCheck(): Boolean {
        return chatModel.contains("tts", ignoreCase = true)
    }
}
