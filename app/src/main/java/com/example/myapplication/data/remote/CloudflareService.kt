package com.example.myapplication.data.remote

import com.example.myapplication.data.model.ChatMessage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class CloudflareService {
    companion object {
        private const val WORKER_URL = "https://fluentup-ai-proxy.almashkurul23.workers.dev/"
    }

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(120, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .callTimeout(150, TimeUnit.SECONDS)
        .build()

    private val tag = "CloudflareService"

    private fun safeLogD(message: String) {
        println("[$tag] $message")
    }

    private fun safeLogE(message: String, throwable: Throwable? = null) {
        println("[$tag ERROR] $message: ${throwable?.message}")
    }

    suspend fun generateResponse(
        history: List<ChatMessage>,
        onRetry: (String) -> Unit = {}
    ): String = withContext(Dispatchers.IO) {
        val latestUserMessage = history.lastOrNull { it.isUser }?.text ?: "Hello, teach me English."

        safeLogD("Sending POST request to Cloudflare Worker URL: $WORKER_URL")

        val root = JSONObject().apply {
            put("message", latestUserMessage)
        }

        val requestBody = root.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
        val request = Request.Builder()
            .url(WORKER_URL)
            .addHeader("Content-Type", "application/json")
            .post(requestBody)
            .build()

        try {
            client.newCall(request).execute().use { response ->
                val responseBody = response.body?.string() ?: "Empty response body"
                val statusCode = response.code

                safeLogD("Cloudflare HTTP Status Code: $statusCode")

                if (statusCode == 200) {
                    val json = JSONObject(responseBody)
                    val success = json.optBoolean("success", false)
                    val reply = json.optString("reply", "")

                    if (success && reply.isNotBlank()) {
                        return@withContext reply.trim()
                    } else {
                        safeLogE("Cloudflare invalid JSON or unsuccessful response: $responseBody")
                        throw Exception("Cloudflare Worker Error: Response indicated failure or empty reply.")
                    }
                } else {
                    safeLogE("Cloudflare HTTP error $statusCode: $responseBody")
                    throw Exception("Cloudflare HTTP Error ($statusCode): $responseBody")
                }
            }
        } catch (e: Exception) {
            safeLogE("Cloudflare connection exception", e)
            if (e is IllegalArgumentException || e is IllegalStateException) {
                throw e
            }
            throw Exception("Cloudflare Connection Error: ${e.message ?: "Network request failed"}")
        }
    }
}
