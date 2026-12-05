package com.example.myapplication.ui.viewmodel

import android.app.Application
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.local.SpeakingData
import com.example.myapplication.data.model.ChatMessage
import com.example.myapplication.data.model.PronunciationItem
import com.example.myapplication.data.model.SpeakingFeedback
import com.example.myapplication.data.model.SpeakingMessage
import com.example.myapplication.data.remote.AIProvider
import com.example.myapplication.data.repository.ChatRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.util.Locale

class SpeakingViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = application.getSharedPreferences("FluentUpSpeakingPrefs", Context.MODE_PRIVATE)
    private val repository = ChatRepository()

    // Navigation screen: "hub", "conversation", "pronunciation"
    var currentScreen by mutableStateOf("hub")
        private set

    // Conversation state
    var selectedTopic by mutableStateOf("")
        private set
    var conversationMessages by mutableStateOf<List<SpeakingMessage>>(emptyList())
        private set
    var isListening by mutableStateOf(false)
        private set
    var isLoadingAi by mutableStateOf(false)
        private set
    var spokenInputText by mutableStateOf("")

    // Pronunciation state
    var pronunciationIndex by mutableStateOf(0)
        private set
    var currentPronunciationItem by mutableStateOf<PronunciationItem?>(null)
        private set
    var pronunciationSpokenText by mutableStateOf("")
        private set
    var matchScore by mutableStateOf(0)
        private set
    var pronunciationFeedback by mutableStateOf("")
        private set

    // Progress stats
    var totalSessions by mutableStateOf(prefs.getInt("total_sessions", 0))
        private set
    var answersAttempted by mutableStateOf(prefs.getInt("answers_attempted", 0))
        private set
    var correctedMistakesCount by mutableStateOf(prefs.getInt("corrected_mistakes", 0))
        private set
    var practiceMinutes by mutableStateOf(prefs.getInt("practice_minutes", 0))
        private set

    private var tts: TextToSpeech? = null
    private var speechRecognizer: SpeechRecognizer? = null
    private var isTtsInitialized = false

    init {
        initTts(application)
    }

    private fun initTts(context: Context) {
        tts = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale.ENGLISH
                isTtsInitialized = true
            }
        }
    }

    fun speakText(text: String, language: Locale = Locale.ENGLISH) {
        if (!isTtsInitialized) return
        tts?.language = language
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, null)
    }

    fun startListening(context: Context, onResult: (String) -> Unit) {
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            spokenInputText = "Speech recognition not available on this device."
            return
        }

        try {
            speechRecognizer?.destroy()
            speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context).apply {
                setRecognitionListener(object : RecognitionListener {
                    override fun onReadyForSpeech(params: Bundle?) {
                        isListening = true
                        spokenInputText = "Listening..."
                    }
                    override fun onBeginningOfSpeech() {}
                    override fun onRmsChanged(rmsdB: Float) {}
                    override fun onBufferReceived(buffer: ByteArray?) {}
                    override fun onEndOfSpeech() {
                        isListening = false
                    }
                    override fun onError(error: Int) {
                        isListening = false
                        spokenInputText = ""
                    }
                    override fun onResults(results: Bundle?) {
                        isListening = false
                        val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        val text = matches?.firstOrNull() ?: ""
                        spokenInputText = text
                        if (text.isNotBlank()) {
                            onResult(text)
                        }
                    }
                    override fun onPartialResults(partialResults: Bundle?) {
                        val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        val text = matches?.firstOrNull() ?: ""
                        if (text.isNotBlank()) {
                            spokenInputText = text
                        }
                    }
                    override fun onEvent(eventType: Int, params: Bundle?) {}
                })
            }

            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-US")
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            }
            speechRecognizer?.startListening(intent)
        } catch (e: Exception) {
            isListening = false
            spokenInputText = "Error starting microphone."
        }
    }

    fun stopListening() {
        try {
            speechRecognizer?.stopListening()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        isListening = false
    }

    // --- Mode Management ---
    fun startConversation(topic: String) {
        selectedTopic = topic
        currentScreen = "conversation"
        totalSessions++
        prefs.edit().putInt("total_sessions", totalSessions).apply()

        val openingGreeting = "Hello! Let's practice speaking about: $topic. How can we start today?"
        val openingGreetingBn = "হ্যালো! চলুন এই বিষয়ে কথা বলা যাক: $topic। আজ আমরা কীভাবে শুরু করতে পারি?"

        conversationMessages = listOf(
            SpeakingMessage(text = openingGreeting, banglaTranslation = openingGreetingBn, isUser = false)
        )
        speakText(openingGreeting)
    }

    fun startPronunciation() {
        currentScreen = "pronunciation"
        totalSessions++
        prefs.edit().putInt("total_sessions", totalSessions).apply()
        pronunciationIndex = 0
        loadPronunciationItem()
    }

    private fun loadPronunciationItem() {
        val list = SpeakingData.pronunciationSentences
        if (pronunciationIndex < list.size) {
            currentPronunciationItem = list[pronunciationIndex]
            pronunciationSpokenText = ""
            matchScore = 0
            pronunciationFeedback = ""
        }
    }

    fun nextPronunciation() {
        pronunciationIndex = (pronunciationIndex + 1) % SpeakingData.pronunciationSentences.size
        loadPronunciationItem()
    }

    fun evaluatePronunciation(spoken: String, target: String) {
        pronunciationSpokenText = spoken
        answersAttempted++
        prefs.edit().putInt("answers_attempted", answersAttempted).apply()

        val targetWords = target.lowercase().replace(Regex("[^a-z0-9 ]"), "").split(" ").filter { it.isNotBlank() }
        val spokenWords = spoken.lowercase().replace(Regex("[^a-z0-9 ]"), "").split(" ").filter { it.isNotBlank() }

        if (targetWords.isEmpty()) {
            matchScore = 0
            pronunciationFeedback = "No speech detected. Please try again."
            return
        }

        val matchingCount = targetWords.count { spokenWords.contains(it) }
        matchScore = ((matchingCount.toFloat() / targetWords.size.toFloat()) * 100).toInt().coerceIn(0, 100)

        pronunciationFeedback = when {
            matchScore >= 90 -> "Excellent pronunciation match! Your speech was very clear."
            matchScore >= 70 -> "Good job! Most words were recognized correctly. Keep practicing for perfection."
            matchScore >= 40 -> "Fair attempt. Try listening to the audio again and articulate each word carefully."
            else -> "Low transcript match score. Speak a bit louder and clearer into the microphone."
        }
    }

    fun backToHub() {
        currentScreen = "hub"
        stopListening()
    }

    // --- AI Conversation Submission ---
    fun submitStudentSpeech(spokenText: String) {
        if (spokenText.isBlank() || isLoadingAi) return
        val userMsg = SpeakingMessage(text = spokenText, banglaTranslation = "আপনার উত্তর: $spokenText", isUser = true)
        conversationMessages = conversationMessages + userMsg
        isLoadingAi = true

        answersAttempted++
        prefs.edit().putInt("answers_attempted", answersAttempted).apply()

        viewModelScope.launch {
            try {
                val history = conversationMessages.map { ChatMessage(text = it.text, isUser = it.isUser) }
                val masterInstruction = """
                    You are FluentUp AI Speaking Teacher. Your student is a beginner English learner whose native language is Bengali. Teaching language: English + Bengali.
                    Topic: $selectedTopic.
                    
                    Respond strictly in JSON format matching this schema:
                    {
                      "recognizedAnswer": "$spokenText",
                      "correctedAnswer": "corrected English sentence if grammar needs fixing, otherwise repeat student text",
                      "grammarFeedback": "short explanation of any mistake or confirmation if correct",
                      "bengaliExplanation": "explanation in simple Bangla",
                      "betterExpression": "a more natural English alternative expression",
                      "encouragement": "supportive and encouraging remark",
                      "nextQuestion": "next conversational question to keep practice going"
                    }
                """.trimIndent()

                val fullHistory = history + ChatMessage(text = masterInstruction, isUser = true)
                val rawReply = withContext(Dispatchers.IO) {
                    repository.sendMessage(fullHistory, AIProvider.GEMINI, true) { _ -> }
                }

                val feedback = parseFeedbackJson(rawReply, spokenText)
                if (feedback.correctedAnswer != spokenText) {
                    correctedMistakesCount++
                    prefs.edit().putInt("corrected_mistakes", correctedMistakesCount).apply()
                }

                val aiMessageText = "${feedback.encouragement}\n\n${feedback.nextQuestion}"
                val aiMessageBn = "${feedback.bengaliExplanation}\n\nপ্রশ্ন: ${feedback.nextQuestion}"

                val aiMsg = SpeakingMessage(
                    text = aiMessageText,
                    banglaTranslation = aiMessageBn,
                    isUser = false,
                    feedback = feedback
                )

                conversationMessages = conversationMessages + aiMsg
                speakText(aiMessageText)
            } catch (e: Exception) {
                val fallbackText = "Good effort! Let's continue. What else can you share about $selectedTopic?"
                val fallbackMsg = SpeakingMessage(
                    text = fallbackText,
                    banglaTranslation = "ভালো চেষ্টা! চলুন চালিয়ে যাই।",
                    isUser = false,
                    feedback = SpeakingFeedback(
                        recognizedAnswer = spokenText,
                        correctedAnswer = spokenText,
                        grammarFeedback = "No major errors detected.",
                        bengaliExplanation = "আপনার উত্তরটি রেকর্ড করা হয়েছে।",
                        betterExpression = spokenText,
                        encouragement = "Good effort!",
                        nextQuestion = fallbackText
                    )
                )
                conversationMessages = conversationMessages + fallbackMsg
                speakText(fallbackText)
            } finally {
                isLoadingAi = false
                practiceMinutes += 1
                prefs.edit().putInt("practice_minutes", practiceMinutes).apply()
            }
        }
    }

    private fun parseFeedbackJson(raw: String, fallbackText: String): SpeakingFeedback {
        return try {
            val jsonClean = raw.substringAfter("{").substringBeforeLast("}")
            val jsonObj = JSONObject("{$jsonClean}")
            SpeakingFeedback(
                recognizedAnswer = jsonObj.optString("recognizedAnswer", fallbackText),
                correctedAnswer = jsonObj.optString("correctedAnswer", fallbackText),
                grammarFeedback = jsonObj.optString("grammarFeedback", "Looks good!"),
                bengaliExplanation = jsonObj.optString("bengaliExplanation", "সঠিক উত্তর।"),
                betterExpression = jsonObj.optString("betterExpression", fallbackText),
                encouragement = jsonObj.optString("encouragement", "Great job!"),
                nextQuestion = jsonObj.optString("nextQuestion", "Can you tell me more?")
            )
        } catch (e: Exception) {
            SpeakingFeedback(
                recognizedAnswer = fallbackText,
                correctedAnswer = fallbackText,
                grammarFeedback = "Good sentence.",
                bengaliExplanation = "আপনার উত্তরটি গ্রহণ করা হয়েছে।",
                betterExpression = fallbackText,
                encouragement = "Keep going!",
                nextQuestion = "What else would you like to discuss?"
            )
        }
    }
}
