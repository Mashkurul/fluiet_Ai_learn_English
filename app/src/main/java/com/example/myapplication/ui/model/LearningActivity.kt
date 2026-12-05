package com.example.myapplication.ui.model

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

data class LearningActivityItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val badge: String,
    val iconName: String,
    val backgroundColor: Color,
    val iconTint: Color
)

data class UserProfile(
    val name: String = "Alex Morgan",
    val greeting: String = "Good Morning!",
    val subtitle: String = "Let's improve your English today.",
    val streakDays: Int = 5,
    val dailyGoalMinutes: Int = 30,
    val currentMinutes: Int = 15,
    val wordOfTheDay: String = "Resilience",
    val wordDefinition: String = "The capacity to recover quickly from difficulties; toughness."
)
