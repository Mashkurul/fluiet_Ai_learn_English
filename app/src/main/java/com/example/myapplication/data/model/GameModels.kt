package com.example.myapplication.data.model

enum class GameDifficulty(val title: String, val description: String) {
    BEGINNER("Beginner", "Basic words, simple grammar & everyday sentences."),
    MEDIUM("Medium", "Intermediate vocabulary, challenging grammar & expressions."),
    HARD("Hard", "Advanced vocabulary, complex structures & expert practice.")
}

data class VocabQuestion(
    val word: String,
    val banglaMeaning: String,
    val options: List<String>,
    val example: String,
    val exampleBangla: String
)

data class ScrambleWord(
    val word: String,
    val hint: String
)

data class GuessWordQuestion(
    val word: String,
    val hint: String
)

data class GrammarQuestion(
    val topic: String,
    val question: String,
    val options: List<String>,
    val correctAnswer: String,
    val explanationEn: String,
    val explanationBn: String
)

data class MemoryPair(
    val english: String,
    val bangla: String
)

data class MemoryCard(
    val id: Int,
    val pairId: Int,
    val text: String,
    val isEnglish: Boolean,
    val isFaceUp: Boolean = false,
    val isMatched: Boolean = false
)

data class SentenceItem(
    val banglaHint: String,
    val correctWords: List<String>
)

data class ExamQuestion(
    val questionOrWord: String,
    val options: List<String>,
    val correctAnswer: String,
    val explanationEn: String,
    val explanationBn: String
)

data class ExamResult(
    val score: Int,
    val correctCount: Int,
    val incorrectCount: Int,
    val totalCount: Int,
    val accuracy: Int,
    val timeTakenSeconds: Int,
    val passed: Boolean
)

data class LevelProgress(
    val bestScore: Int,
    val accuracy: Int,
    val isCompleted: Boolean,
    val isUnlocked: Boolean
)
