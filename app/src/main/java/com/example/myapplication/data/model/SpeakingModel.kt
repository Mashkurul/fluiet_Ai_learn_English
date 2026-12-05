package com.example.myapplication.data.model

data class SpeakingFeedback(
    val recognizedAnswer: String,
    val correctedAnswer: String,
    val grammarFeedback: String,
    val bengaliExplanation: String,
    val betterExpression: String,
    val encouragement: String,
    val nextQuestion: String
)

data class SpeakingMessage(
    val text: String,
    val banglaTranslation: String,
    val isUser: Boolean,
    val feedback: SpeakingFeedback? = null
)

data class PronunciationItem(
    val targetSentence: String,
    val banglaMeaning: String
)

data class SpeakingProgress(
    val totalSessions: Int,
    val answersAttempted: Int,
    val correctedMistakes: Int,
    val practiceMinutes: Int
)
