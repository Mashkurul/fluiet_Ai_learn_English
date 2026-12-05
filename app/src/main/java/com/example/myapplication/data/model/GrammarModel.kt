package com.example.myapplication.data.model

data class GrammarPracticeQuestion(
    val question: String,
    val options: List<String>,
    val correctAnswer: String,
    val explanationBn: String
)

data class GrammarLesson(
    val id: String,
    val title: String,
    val category: String, // Beginner, Intermediate, Advanced
    val level: String,
    val description: String,
    val englishExplanation: String,
    val banglaExplanation: String,
    val rules: List<String>,
    val correctExamples: List<String>,
    val incorrectExamples: List<String>,
    val mistakeExplanation: String,
    val conversationExamples: List<String>,
    val questions: List<GrammarPracticeQuestion>
)

data class GrammarLessonProgress(
    val isCompleted: Boolean,
    val bestScore: Int
)
