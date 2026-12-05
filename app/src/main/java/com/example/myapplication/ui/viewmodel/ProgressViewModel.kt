package com.example.myapplication.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class DailyHistoryItem(
    val dateStr: String,
    val dayName: String,
    val studyMinutes: Int,
    val activitiesCompleted: Int,
    val examPerformanceAvg: Int
)

class ProgressViewModel(application: Application) : AndroidViewModel(application) {
    private val gamesPrefs = application.getSharedPreferences("FluentUpGamesPrefs", Context.MODE_PRIVATE)
    private val planPrefs = application.getSharedPreferences("FluentUpDailyPlanPrefs", Context.MODE_PRIVATE)

    var totalStudyMinutesToday by mutableStateOf(0)
        private set
    var activitiesCompletedToday by mutableStateOf(0)
        private set
    var totalVocabLearned by mutableStateOf(0)
        private set
    var grammarLessonsCompleted by mutableStateOf(0)
        private set
    var speakingSessionsCompleted by mutableStateOf(0)
        private set
    var totalGamesPlayed by mutableStateOf(0)
        private set
    var averageExamScore by mutableStateOf(0)
        private set
    var weeklyStudyMinutes by mutableStateOf(listOf(0, 0, 0, 0, 0, 0, 0)) // Mon - Sun
        private set
    var totalWeeklyStudyTime by mutableStateOf(0)
        private set
    var learningHistory by mutableStateOf<List<DailyHistoryItem>>(emptyList())
        private set
    var hasAnyActivityData by mutableStateOf(false)
        private set

    init {
        loadProgressData()
    }

    fun loadProgressData() {
        val today = SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(Date())
        totalStudyMinutesToday = planPrefs.getInt("study_mins_$today", 0)

        var completedToday = 0
        val tasks = listOf("vocab_practice", "grammar_practice", "speaking_practice", "game_practice", "daily_review")
        tasks.forEach { taskId ->
            if (planPrefs.getBoolean("task_$taskId", false)) completedToday++
        }
        activitiesCompletedToday = completedToday

        val gameIds = listOf("vocab", "scramble", "guess", "grammar", "memory", "sentence")
        val diffs = listOf("beginner", "medium", "hard")

        var vocabWords = 0
        var grammarLessons = planPrefs.getInt("grammar_completed_count", 0)
        val speakingCount = planPrefs.getInt("speaking_sessions_count", 0)
        var gamesPlayedCount = 0
        val examScores = mutableListOf<Int>()

        gameIds.forEach { gameId ->
            diffs.forEach { diff ->
                val bestKey = "${gameId}_${diff}_best"
                val examBestKey = "${gameId}_${diff}_exam_best"
                val examPassedKey = "${gameId}_${diff}_exam_passed"

                val best = gamesPrefs.getInt(bestKey, 0)
                if (best > 0) {
                    gamesPlayedCount++
                    if (gameId == "vocab") vocabWords += 10
                    if (gameId == "grammar") grammarLessons++
                }

                val examBest = gamesPrefs.getInt(examBestKey, 0)
                if (gamesPrefs.getBoolean(examPassedKey, false)) {
                    examScores.add(examBest)
                }
            }
        }

        if (planPrefs.getBoolean("task_vocab_practice", false)) vocabWords += 5
        if (planPrefs.getBoolean("task_grammar_practice", false)) grammarLessons++

        totalVocabLearned = vocabWords
        grammarLessonsCompleted = grammarLessons
        speakingSessionsCompleted = speakingCount
        totalGamesPlayed = gamesPlayedCount
        averageExamScore = if (examScores.isNotEmpty()) examScores.average().toInt() else 0

        hasAnyActivityData = (totalStudyMinutesToday > 0 || activitiesCompletedToday > 0 || totalVocabLearned > 0 || grammarLessonsCompleted > 0 || speakingSessionsCompleted > 0 || totalGamesPlayed > 0 || examScores.isNotEmpty())

        val cal = Calendar.getInstance()
        val weeklyMins = mutableListOf<Int>()
        val historyList = mutableListOf<DailyHistoryItem>()
        val dateFormat = SimpleDateFormat("yyyyMMdd", Locale.getDefault())
        val displayFormat = SimpleDateFormat("MMM dd", Locale.getDefault())
        val dayNameFormat = SimpleDateFormat("EEE", Locale.getDefault())

        cal.firstDayOfWeek = Calendar.MONDAY
        cal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)

        for (i in 0..6) {
            val dateStr = dateFormat.format(cal.time)
            val dayName = dayNameFormat.format(cal.time)
            val mins = planPrefs.getInt("study_mins_$dateStr", 0)
            weeklyMins.add(mins)

            val dayCompleted = if (dateStr == today) completedToday else if (mins > 0) 1 else 0
            if (mins > 0 || dayCompleted > 0) {
                historyList.add(
                    DailyHistoryItem(
                        dateStr = displayFormat.format(cal.time),
                        dayName = dayName,
                        studyMinutes = mins,
                        activitiesCompleted = dayCompleted,
                        examPerformanceAvg = if (examScores.isNotEmpty()) examScores.first() else 0
                    )
                )
            }
            cal.add(Calendar.DATE, 1)
        }

        weeklyStudyMinutes = weeklyMins
        totalWeeklyStudyTime = weeklyMins.sum()
        learningHistory = historyList.reversed()
    }
}
