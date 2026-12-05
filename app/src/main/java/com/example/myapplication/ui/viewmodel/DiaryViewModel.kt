package com.example.myapplication.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.BuildConfig
import com.example.myapplication.data.model.DiaryEntry
import com.example.myapplication.data.remote.GeminiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

class DiaryViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = application.getSharedPreferences("FluentUpDiaryPrefs", Context.MODE_PRIVATE)
    private val geminiService = GeminiService(BuildConfig.GEMINI_API_KEY)

    var entries by mutableStateOf<List<DiaryEntry>>(emptyList())
        private set

    var diaryText by mutableStateOf("")

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var successMessage by mutableStateOf<String?>(null)
        private set

    // Editing state
    var editingEntryId by mutableStateOf<String?>(null)
        private set
    var editingText by mutableStateOf("")

    init {
        loadEntries()
    }

    private fun loadEntries() {
        val jsonStr = prefs.getString("diary_entries_list", "[]") ?: "[]"
        val list = mutableListOf<DiaryEntry>()
        try {
            val jsonArray = JSONArray(jsonStr)
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                val entry = DiaryEntry(
                    id = obj.optString("id", UUID.randomUUID().toString()),
                    originalText = obj.optString("originalText", ""),
                    correctedText = obj.optString("correctedText", ""),
                    banglaExplanation = obj.optString("banglaExplanation", ""),
                    createdAt = obj.optLong("createdAt", System.currentTimeMillis()),
                    updatedAt = obj.optLong("updatedAt", System.currentTimeMillis())
                )
                list.add(entry)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        entries = list.sortedByDescending { it.createdAt }
    }

    private fun saveEntriesToPrefs(list: List<DiaryEntry>) {
        val jsonArray = JSONArray()
        list.forEach { entry ->
            val obj = JSONObject().apply {
                put("id", entry.id)
                put("originalText", entry.originalText)
                put("correctedText", entry.correctedText)
                put("banglaExplanation", entry.banglaExplanation)
                put("createdAt", entry.createdAt)
                put("updatedAt", entry.updatedAt)
            }
            jsonArray.put(obj)
        }
        prefs.edit().putString("diary_entries_list", jsonArray.toString()).apply()
    }

    private fun parseAiResponse(raw: String): Pair<String, String> {
        var corrected = raw
        var explanation = "আপনার লেখাটি সুন্দর ও সঠিক আছে!"
        try {
            val corrIndex = raw.indexOf("CORRECTED_VERSION:")
            val explIndex = raw.indexOf("BANGLA_EXPLANATION:")

            if (corrIndex != -1 && explIndex != -1) {
                corrected = raw.substring(corrIndex + 18, explIndex).trim()
                explanation = raw.substring(explIndex + 19).trim()
            } else if (corrIndex != -1) {
                corrected = raw.substring(corrIndex + 18).trim()
            }
        } catch (e: Exception) {
            corrected = raw
        }
        return Pair(corrected.ifBlank { raw }, explanation.ifBlank { "আপনার লেখাটি সুন্দর হয়েছে।" })
    }

    fun submitDiaryEntry(text: String, onSuccess: () -> Unit = {}) {
        if (text.isBlank() || isLoading) return
        isLoading = true
        errorMessage = null
        successMessage = null

        viewModelScope.launch {
            try {
                val aiResponse = withContext(Dispatchers.IO) {
                    geminiService.generateDiaryFeedback(text)
                }
                val (corrected, explanation) = parseAiResponse(aiResponse)

                val newEntry = DiaryEntry(
                    id = UUID.randomUUID().toString(),
                    originalText = text.trim(),
                    correctedText = corrected,
                    banglaExplanation = explanation,
                    createdAt = System.currentTimeMillis(),
                    updatedAt = System.currentTimeMillis()
                )

                val updatedList = listOf(newEntry) + entries
                entries = updatedList
                saveEntriesToPrefs(updatedList)

                diaryText = ""
                successMessage = "✨ Diary entry analyzed and saved successfully!"
                onSuccess()
            } catch (e: Exception) {
                errorMessage = e.localizedMessage ?: "Failed to get AI feedback. Please check your network and try again."
            } finally {
                isLoading = false
            }
        }
    }

    fun startEditing(entry: DiaryEntry) {
        editingEntryId = entry.id
        editingText = entry.originalText
    }

    fun cancelEditing() {
        editingEntryId = null
        editingText = ""
    }

    fun saveEditedEntry(entry: DiaryEntry, newText: String) {
        if (newText.isBlank() || isLoading) return
        isLoading = true
        errorMessage = null

        viewModelScope.launch {
            try {
                val aiResponse = withContext(Dispatchers.IO) {
                    geminiService.generateDiaryFeedback(newText)
                }
                val (corrected, explanation) = parseAiResponse(aiResponse)

                val updatedEntry = entry.copy(
                    originalText = newText.trim(),
                    correctedText = corrected,
                    banglaExplanation = explanation,
                    updatedAt = System.currentTimeMillis()
                )

                val updatedList = entries.map { if (it.id == entry.id) updatedEntry else it }
                entries = updatedList
                saveEntriesToPrefs(updatedList)

                editingEntryId = null
                editingText = ""
                successMessage = "✨ Entry updated successfully!"
            } catch (e: Exception) {
                errorMessage = e.localizedMessage ?: "Failed to update entry."
            } finally {
                isLoading = false
            }
        }
    }

    fun deleteEntry(entry: DiaryEntry) {
        val updatedList = entries.filter { it.id != entry.id }
        entries = updatedList
        saveEntriesToPrefs(updatedList)
        successMessage = "🗑️ Entry deleted."
    }

    fun clearMessages() {
        errorMessage = null
        successMessage = null
    }
}
