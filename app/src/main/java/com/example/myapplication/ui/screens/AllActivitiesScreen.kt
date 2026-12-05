package com.example.myapplication.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.myapplication.ui.model.LearningActivityItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AllActivitiesScreen(
    onBackClick: () -> Unit,
    onActivityClick: (String) -> Unit
) {
    val allActivities = listOf(
        LearningActivityItem("ai_conversation", "AI Conversation", "Talk with your AI English teacher", "AI Powered", "smart_toy", Color(0xFFF3E8FF), Color(0xFF7C3AED)),
        LearningActivityItem("speaking_practice", "Speaking Practice", "Improve your speaking & pronunciation", "Interactive", "mic", Color(0xFFE0E7FF), Color(0xFF4F46E5)),
        LearningActivityItem("vocabulary", "Vocabulary", "Learn 10 new English words daily", "10 words/day", "menu_book", Color(0xFFFEF3C7), Color(0xFFD97706)),
        LearningActivityItem("grammar_school", "Grammar School", "Practice rules with smart exercises", "Exercises", "school", Color(0xFFDCFCE7), Color(0xFF16A34A)),
        LearningActivityItem("english_diary", "English Diary", "Write about your day & get AI feedback", "Writing", "edit_note", Color(0xFFFFEDD5), Color(0xFFEA580C)),
        LearningActivityItem("story_mode", "Story Mode", "Learn English through engaging stories", "Immersive", "auto_stories", Color(0xFFFCE7F3), Color(0xFFDB2777)),
        LearningActivityItem("my_progress", "My Progress", "Track your learning milestones", "Analytics", "trending_up", Color(0xFFCCFBF1), Color(0xFF0D9488))
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("All Learning Activities", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(vertical = 16.dp)
        ) {
            items(allActivities) { activity ->
                 ActivityCard(
                    activity = activity,
                    onClick = { onActivityClick(activity.id) }
                )
            }
        }
    }
}
