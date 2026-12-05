package com.example.myapplication.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import com.example.myapplication.ui.model.UserProfile
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class DailyPlanTask(
    val id: String,
    val title: String,
    val subtitle: String,
    val route: String,
    val isCompleted: Boolean
)

class DashboardViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = application.getSharedPreferences("FluentUpDailyPlanPrefs", Context.MODE_PRIVATE)

    var userProfile by mutableStateOf(UserProfile())
        private set

    var dailyTasks by mutableStateOf(
        listOf(
            DailyPlanTask("vocab_practice", "Vocabulary Practice", "Learn 5 new English words", "vocabulary", false),
            DailyPlanTask("grammar_practice", "Grammar Practice", "Complete grammar lesson", "grammar", false),
            DailyPlanTask("speaking_practice", "Speaking Practice", "Complete speaking exercise", "speaking", false),
            DailyPlanTask("game_practice", "Game Practice", "Play an offline English game", "games", false),
            DailyPlanTask("daily_review", "Daily Review", "Review previously learned words", "vocabulary", false)
        )
    )
        private set

    // --- Streak State ---
    var currentStreak by mutableStateOf(0)
        private set
    var longestStreak by mutableStateOf(0)
        private set
    var weeklyStreakStatus by mutableStateOf(listOf(false, false, false, false, false, false, false)) // Mon-Sun
        private set
    var nextMilestone by mutableStateOf(3)
        private set
    var milestoneMessage by mutableStateOf<String?>(null)
        private set

    init {
        checkAndResetDailyPlan()
        calculateStreaks()
    }

    private fun checkAndResetDailyPlan() {
        val today = SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(Date())
        val lastDate = prefs.getString("last_plan_date", "")

        if (lastDate != today) {
            prefs.edit().putString("last_plan_date", today).apply()
            dailyTasks.forEach { task ->
                prefs.edit().putBoolean("task_${task.id}", false).apply()
            }
        }

        dailyTasks = dailyTasks.map { task ->
            task.copy(isCompleted = prefs.getBoolean("task_${task.id}", false))
        }
    }

    fun markTaskCompleted(taskId: String) {
        prefs.edit().putBoolean("task_$taskId", true).apply()
        
        val today = SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(Date())
        prefs.edit().putBoolean("task_${today}_$taskId", true).apply()

        dailyTasks = dailyTasks.map { task ->
            if (task.id == taskId) task.copy(isCompleted = true) else task
        }
        
        val currentMins = prefs.getInt("study_mins_$today", 0)
        prefs.edit().putInt("study_mins_$today", currentMins + 5).apply()

        addStudyMinutes(5)
        calculateStreaks()
    }

    private fun calculateStreaks() {
        val dateFormat = SimpleDateFormat("yyyyMMdd", Locale.getDefault())
        val checkCal = Calendar.getInstance()
        checkCal.firstDayOfWeek = Calendar.MONDAY

        // Check active days
        fun isDateActive(date: Date): Boolean {
            val dateStr = dateFormat.format(date)
            val studyMins = prefs.getInt("study_mins_$dateStr", 0)
            val tasksCompleted = listOf("vocab_practice", "grammar_practice", "speaking_practice", "game_practice", "daily_review").any {
                prefs.getBoolean("task_${dateStr}_$it", false) || (dateStr == SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(Date()) && prefs.getBoolean("task_$it", false))
            }
            return studyMins > 0 || tasksCompleted
        }

        val todayDate = Date()
        val todayStr = dateFormat.format(todayDate)
        if (prefs.getInt("study_mins_$todayStr", 0) > 0 || dailyTasks.any { it.isCompleted }) {
            prefs.edit().putBoolean("active_day_$todayStr", true).apply()
        }

        // Calculate Current Streak from today going backward
        var streak = 0
        val evalCal = Calendar.getInstance()
        
        if (isDateActive(evalCal.time)) {
            streak++
            evalCal.add(Calendar.DATE, -1)
            while (isDateActive(evalCal.time)) {
                streak++
                evalCal.add(Calendar.DATE, -1)
            }
        } else {
            evalCal.add(Calendar.DATE, -1)
            if (isDateActive(evalCal.time)) {
                streak++
                evalCal.add(Calendar.DATE, -1)
                while (isDateActive(evalCal.time)) {
                    streak++
                    evalCal.add(Calendar.DATE, -1)
                }
            } else {
                streak = 0
            }
        }

        currentStreak = streak

        val savedLongest = prefs.getInt("longest_streak", 0)
        if (streak > savedLongest) {
            longestStreak = streak
            prefs.edit().putInt("longest_streak", longestStreak).apply()
        } else {
            longestStreak = savedLongest.coerceAtLeast(streak)
        }

        userProfile = userProfile.copy(streakDays = currentStreak)

        // Weekly Activity Calendar (Mon - Sun)
        val weeklyStatus = mutableListOf<Boolean>()
        val startCal = Calendar.getInstance()
        startCal.firstDayOfWeek = Calendar.MONDAY
        startCal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)

        for (dayIndex in 0..6) {
            weeklyStatus.add(isDateActive(startCal.time))
            startCal.add(Calendar.DATE, 1)
        }
        weeklyStreakStatus = weeklyStatus

        // Milestones: 3, 7, 14, 30, 50, 100
        val milestones = listOf(3, 7, 14, 30, 50, 100)
        val next = milestones.firstOrNull { it > currentStreak } ?: 100
        nextMilestone = next

        milestones.forEach { m ->
            if (currentStreak >= m && !prefs.getBoolean("milestone_awarded_$m", false)) {
                prefs.edit().putBoolean("milestone_awarded_$m", true).apply()
                milestoneMessage = "🎉 Incredible! You've reached a $m-day learning streak milestone!"
            }
        }
    }

    fun clearMilestoneMessage() {
        milestoneMessage = null
    }

    val completedTasksCount: Int
        get() = dailyTasks.count { it.isCompleted }

    val totalTasksCount: Int
        get() = dailyTasks.size

    val progressPercentage: Int
        get() = if (totalTasksCount > 0) (completedTasksCount * 100) / totalTasksCount else 0

    val nextIncompleteTask: DailyPlanTask?
        get() = dailyTasks.firstOrNull { !it.isCompleted }

    fun addStudyMinutes(minutes: Int) {
        val newMinutes = (userProfile.currentMinutes + minutes).coerceAtMost(userProfile.dailyGoalMinutes)
        userProfile = userProfile.copy(currentMinutes = newMinutes)
        
        val today = SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(Date())
        val currentMins = prefs.getInt("study_mins_$today", 0)
        prefs.edit().putInt("study_mins_$today", currentMins + minutes).apply()
        calculateStreaks()
    }

    fun incrementStreak() {
        calculateStreaks()
    }

    fun updateWordOfTheDay(newWord: String, newDefinition: String) {
        userProfile = userProfile.copy(
            wordOfTheDay = newWord,
            wordDefinition = newDefinition
        )
    }
}
