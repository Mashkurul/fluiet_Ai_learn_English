package com.example.myapplication.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.BuildConfig
import com.example.myapplication.data.local.GrammarLessonsData
import com.example.myapplication.data.model.GrammarLesson
import com.example.myapplication.data.model.GrammarLessonProgress
import com.example.myapplication.data.remote.GeminiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class GrammarViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = application.getSharedPreferences("FluentUpGrammarPrefs", Context.MODE_PRIVATE)
    private val geminiService = GeminiService(BuildConfig.GEMINI_API_KEY)

    val beginnerLessons: List<GrammarLesson> = GrammarLessonsData.beginnerLessons
    val intermediateLessons: List<GrammarLesson> = emptyList() // Future expansion
    val advancedLessons: List<GrammarLesson> = emptyList()     // Future expansion

    var selectedLesson by mutableStateOf<GrammarLesson?>(null)
        private set

    // Navigation sub-state: "list", "detail", "practice", "results"
    var currentScreen by mutableStateOf("list")
        private set

    // Practice Quiz State
    var currentQuestionIndex by mutableStateOf(0)
        private set
    var selectedPracticeOption by mutableStateOf<String?>(null)
        private set
    var isPracticeAnswered by mutableStateOf(false)
        private set
    var practiceScore by mutableStateOf(0)
        private set
    var practiceCorrectCount by mutableStateOf(0)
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

    fun selectLesson(lesson: GrammarLesson) {
        selectedLesson = lesson
        currentScreen = "detail"
    }

    fun backToList() {
        selectedLesson = null
        currentScreen = "list"
    }

    fun startPractice(lesson: GrammarLesson) {
        selectedLesson = lesson
        currentQuestionIndex = 0
        selectedPracticeOption = null
        isPracticeAnswered = false
        practiceScore = 0
        practiceCorrectCount = 0
        currentScreen = "practice"
    }

    fun selectPracticeOption(option: String) {
        if (isPracticeAnswered || selectedLesson == null) return
        selectedPracticeOption = option
        isPracticeAnswered = true
        val currentQ = selectedLesson!!.questions[currentQuestionIndex]
        if (option == currentQ.correctAnswer) {
            practiceScore += 10
            practiceCorrectCount++
        }
    }

    fun nextPracticeQuestion() {
        val lesson = selectedLesson ?: return
        if (currentQuestionIndex < lesson.questions.size - 1) {
            currentQuestionIndex++
            selectedPracticeOption = null
            isPracticeAnswered = false
        } else {
            currentScreen = "results"
            saveLessonProgress(lesson.id, practiceScore, practiceCorrectCount == lesson.questions.size)
        }
    }

    fun getLessonProgress(lessonId: String): GrammarLessonProgress {
        val isComp = prefs.getBoolean("grammar_${lessonId}_completed", false)
        val best = prefs.getInt("grammar_${lessonId}_best", 0)
        return GrammarLessonProgress(isCompleted = isComp, bestScore = best)
    }

    private fun saveLessonProgress(lessonId: String, score: Int, isCompleted: Boolean) {
        val currentBest = prefs.getInt("grammar_${lessonId}_best", 0)
        val best = if (score > currentBest) score else currentBest
        val comp = isCompleted || prefs.getBoolean("grammar_${lessonId}_completed", false)

        prefs.edit()
            .putBoolean("grammar_${lessonId}_completed", comp)
            .putInt("grammar_${lessonId}_best", best)
            .apply()
    }

    // --- AI Grammar Teacher ---
    fun openAiTeacher() {
        isAiModalOpen = true
        aiAnswerText = ""
        aiQuestionText = ""
    }

    fun closeAiTeacher() {
        isAiModalOpen = false
    }

    fun updateAiQuestion(text: String) {
        aiQuestionText = text
    }

    fun askAiTeacher(question: String) {
        if (question.isBlank() || isAiLoading) return
        isAiLoading = true
        aiAnswerText = ""

        val lessonContext = selectedLesson?.let { "Current Grammar Lesson: ${it.title} - ${it.englishExplanation}" } ?: "General English Grammar"

        viewModelScope.launch {
            try {
                val prompt = """
                    You are FluentUp AI, a friendly and expert English grammar teacher.
                    Context: $lessonContext
                    User Question: $question
                    
                    Provide a clear, helpful, and concise explanation in simple English followed by a friendly explanation in simple Bangla.
                """.trimIndent()

                val response = withContext(Dispatchers.IO) {
                    geminiService.generateDiaryFeedback(prompt)
                }
                aiAnswerText = response
            } catch (e: Exception) {
                aiAnswerText = "Sorry, I couldn't reach the AI teacher right now. Please check your network connection."
            } finally {
                isAiLoading = false
            }
        }
    }
}
