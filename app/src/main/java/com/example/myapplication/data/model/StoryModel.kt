package com.example.myapplication.data.model

data class StoryVocabulary(
    val word: String,
    val meaningBn: String,
    val definition: String,
    val example: String
)

data class StoryQuizQuestion(
    val question: String,
    val options: List<String>,
    val correctAnswer: String,
    val explanationBn: String
)

data class StoryItem(
    val id: String,
    val title: String,
    val description: String,
    val level: String,
    val readTime: String,
    val englishParagraphs: List<String>,
    val banglaParagraphs: List<String>,
    val vocabulary: List<StoryVocabulary>,
    val quizQuestions: List<StoryQuizQuestion>
)

data class StoryProgress(
    val isCompleted: Boolean,
    val quizScore: Int,
    val isStarted: Boolean
)
