package com.example.myapplication.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.BuildConfig
import com.example.myapplication.data.local.StoryLibraryData
import com.example.myapplication.data.model.StoryItem
import com.example.myapplication.data.model.StoryProgress
import com.example.myapplication.data.model.StoryVocabulary
import com.example.myapplication.data.remote.GeminiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class StoryViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = application.getSharedPreferences("FluentUpStoryPrefs", Context.MODE_PRIVATE)
    private val geminiService = GeminiService(BuildConfig.GEMINI_API_KEY)

    val beginnerStories: List<StoryItem> = StoryLibraryData.beginnerStories

    // Navigation sub-state: "hub", "reader", "quiz", "results"
    var currentScreen by mutableStateOf("hub")
        private set

    var selectedStory by mutableStateOf<StoryItem?>(null)
        private set

    // Reading options: "dual", "english", "bangla"
    var readingMode by mutableStateOf("dual")
        private set

    // Text size multiplier: 14, 16, 20
    var textSizeSp by mutableStateOf(16)
        private set

    // Selected vocab word for definition popup
    var selectedVocabWord by mutableStateOf<StoryVocabulary?>(null)
        private set

    // Quiz State
    var currentQuizIndex by mutableStateOf(0)
        private set
    var selectedQuizOption by mutableStateOf<String?>(null)
        private set
    var isQuizAnswered by mutableStateOf(false)
        private set
    var quizScore by mutableStateOf(0)
        private set
    var quizCorrectCount by mutableStateOf(0)
        private set

    // AI Teacher State
    var isAiModalOpen by mutableStateOf(false)
        private set
    var aiQuestionText by mutableStateOf("")
        private set
    var aiAnswerText by mutableStateOf("")
        private set
    var isAiLoading by mutableStateOf(false)
        private set

    fun openStory(story: StoryItem) {
        selectedStory = story
        currentScreen = "reader"
        selectedVocabWord = null
        prefs.edit().putBoolean("story_${story.id}_started", true).apply()
    }

    fun backToHub() {
        selectedStory = null
        currentScreen = "hub"
    }

    fun changeReadingMode(mode: String) {
        readingMode = mode
    }

    fun changeTextSize(size: Int) {
        textSizeSp = size.coerceIn(14, 24)
    }

    fun showVocabDetail(vocab: StoryVocabulary) {
        selectedVocabWord = vocab
    }

    fun dismissVocabDetail() {
        selectedVocabWord = null
    }

    fun startQuiz(story: StoryItem) {
        selectedStory = story
        currentQuizIndex = 0
        selectedQuizOption = null
        isQuizAnswered = false
        quizScore = 0
        quizCorrectCount = 0
        currentScreen = "quiz"
    }

    fun selectQuizOption(option: String) {
        if (isQuizAnswered || selectedStory == null) return
        selectedQuizOption = option
        isQuizAnswered = true
        val q = selectedStory!!.quizQuestions[currentQuizIndex]
        if (option == q.correctAnswer) {
            quizScore += 20
            quizCorrectCount++
        }
    }

    fun nextQuizQuestion() {
        val story = selectedStory ?: return
        if (currentQuizIndex < story.quizQuestions.size - 1) {
            currentQuizIndex++
            selectedQuizOption = null
            isQuizAnswered = false
        } else {
            currentScreen = "results"
            saveStoryProgress(story.id, quizScore, quizCorrectCount == story.quizQuestions.size)
        }
    }

    fun getStoryProgress(storyId: String): StoryProgress {
        val started = prefs.getBoolean("story_${storyId}_started", false)
        val completed = prefs.getBoolean("story_${storyId}_completed", false)
        val score = prefs.getInt("story_${storyId}_score", 0)
        return StoryProgress(isCompleted = completed, quizScore = score, isStarted = started)
    }

    private fun saveStoryProgress(storyId: String, score: Int, isCompleted: Boolean) {
        val currentBest = prefs.getInt("story_${storyId}_score", 0)
        val bestScore = if (score > currentBest) score else currentBest
        val completed = isCompleted || prefs.getBoolean("story_${storyId}_completed", false)

        prefs.edit()
            .putBoolean("story_${storyId}_completed", completed)
            .putInt("story_${storyId}_score", bestScore)
            .apply()
    }

    // --- AI Story Teacher ---
    fun openAiTeacher() {
        isAiModalOpen = true
        aiAnswerText = ""
        aiQuestionText = ""
    }

    fun closeAiTeacher() {
        isAiModalOpen = false
    }

    fun askAiTeacher(question: String) {
        if (question.isBlank() || isAiLoading) return
        isAiLoading = true
        aiAnswerText = ""

        val storyContext = selectedStory?.let {
            "Current Story: '${it.title}'\nContent excerpt: ${it.englishParagraphs.joinToString(" ")}"
        } ?: "General English Story Context"

        viewModelScope.launch {
            try {
                val prompt = """
                    You are FluentUp AI, a friendly English teacher reading a story with a beginner student.
                    Context: $storyContext
                    Student Question: $question
                    
                    Provide a clear, helpful, and friendly explanation in simple English followed by a Bangla translation/explanation.
                """.trimIndent()

                val response = withContext(Dispatchers.IO) {
                    geminiService.generateDiaryFeedback(prompt)
                }
                aiAnswerText = response
            } catch (e: Exception) {
                aiAnswerText = "Sorry, I couldn't reach the AI story teacher right now. Please check your network connection."
            } finally {
                isAiLoading = false
            }
        }
    }
}
