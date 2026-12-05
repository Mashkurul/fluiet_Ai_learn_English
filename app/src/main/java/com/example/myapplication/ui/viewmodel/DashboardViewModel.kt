package com.example.myapplication.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import com.example.myapplication.ui.model.UserProfile
import java.text.SimpleDateFormat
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

    init {
        checkAndResetDailyPlan()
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
        dailyTasks = dailyTasks.map { task ->
            if (task.id == taskId) task.copy(isCompleted = true) else task
        }
        addStudyMinutes(4)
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
    }

    fun incrementStreak() {
        userProfile = userProfile.copy(streakDays = userProfile.streakDays + 1)
    }

    fun updateWordOfTheDay(newWord: String, newDefinition: String) {
        userProfile = userProfile.copy(
            wordOfTheDay = newWord,
            wordDefinition = newDefinition
        )
    }
}
