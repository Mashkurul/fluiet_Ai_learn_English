package com.example.myapplication.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.myapplication.ui.model.UserProfile

class DashboardViewModel : ViewModel() {
    var userProfile by mutableStateOf(UserProfile())
        private set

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
