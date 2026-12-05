package com.example.myapplication.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import com.example.myapplication.data.local.GrammarData
import com.example.myapplication.data.local.GuessWordData
import com.example.myapplication.data.local.ScrambleData
import com.example.myapplication.data.local.VocabularyData
import com.example.myapplication.data.model.GameDifficulty
import com.example.myapplication.data.model.GrammarQuestion
import com.example.myapplication.data.model.GuessWordQuestion
import com.example.myapplication.data.model.LevelProgress
import com.example.myapplication.data.model.ScrambleWord
import com.example.myapplication.data.model.VocabQuestion

class GamesViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = application.getSharedPreferences("FluentUpGamesPrefs", Context.MODE_PRIVATE)

    // Active Screen State: null = Hub, "vocab", "scramble", "guess", "grammar"
    var activeGame by mutableStateOf<String?>(null)
        private set

    // Selected Difficulty Screen State: null = Level Select, GameDifficulty = Playing
    var selectedDifficulty by mutableStateOf<GameDifficulty?>(null)
        private set

    // --- Active Game Session State ---
    var score by mutableStateOf(0)
        private set
    var correctAnswersCount by mutableStateOf(0)
        private set
    var incorrectAnswersCount by mutableStateOf(0)
        private set
    var totalQuestionsCount by mutableStateOf(0)
        private set
    var isGameFinished by mutableStateOf(false)
        private set

    // --- Vocab Quiz State ---
    var vocabQuestions by mutableStateOf<List<VocabQuestion>>(emptyList())
        private set
    var currentVocabIndex by mutableStateOf(0)
        private set
    var selectedVocabOption by mutableStateOf<String?>(null)
        private set
    var isVocabAnswered by mutableStateOf(false)
        private set

    // --- Word Scramble State ---
    var scrambleWords by mutableStateOf<List<ScrambleWord>>(emptyList())
        private set
    var currentScrambleIndex by mutableStateOf(0)
        private set
    var currentScrambledLetters by mutableStateOf("")
        private set
    var scrambleUserInput by mutableStateOf("")
        private set
    var isScrambleChecked by mutableStateOf(false)
        private set
    var isScrambleCorrect by mutableStateOf(false)
        private set
    var showScrambleHint by mutableStateOf(false)
        private set

    // --- Guess the Word State ---
    var guessQuestions by mutableStateOf<List<GuessWordQuestion>>(emptyList())
        private set
    var currentGuessIndex by mutableStateOf(0)
        private set
    var guessInput by mutableStateOf("")
        private set
    var isGuessChecked by mutableStateOf(false)
        private set
    var isGuessCorrect by mutableStateOf(false)
        private set
    var showGuessHint by mutableStateOf(false)
        private set

    // --- Grammar Challenge State ---
    var grammarQuestions by mutableStateOf<List<GrammarQuestion>>(emptyList())
        private set
    var currentGrammarIndex by mutableStateOf(0)
        private set
    var selectedGrammarOption by mutableStateOf<String?>(null)
        private set
    var isGrammarAnswered by mutableStateOf(false)
        private set

    fun openGameHub(gameId: String) {
        activeGame = gameId
        selectedDifficulty = null
        isGameFinished = false
    }

    fun exitGame() {
        activeGame = null
        selectedDifficulty = null
    }

    fun selectDifficulty(difficulty: GameDifficulty) {
        selectedDifficulty = difficulty
        startActiveGameSession(activeGame!!, difficulty)
    }

    private fun startActiveGameSession(gameId: String, difficulty: GameDifficulty) {
        score = 0
        correctAnswersCount = 0
        incorrectAnswersCount = 0
        isGameFinished = false

        when (gameId) {
            "vocab" -> {
                vocabQuestions = when (difficulty) {
                    GameDifficulty.BEGINNER -> VocabularyData.beginner.shuffled()
                    GameDifficulty.MEDIUM -> VocabularyData.medium.shuffled()
                    GameDifficulty.HARD -> VocabularyData.hard.shuffled()
                }
                totalQuestionsCount = vocabQuestions.size
                currentVocabIndex = 0
                selectedVocabOption = null
                isVocabAnswered = false
            }
            "scramble" -> {
                scrambleWords = when (difficulty) {
                    GameDifficulty.BEGINNER -> ScrambleData.beginner.shuffled()
                    GameDifficulty.MEDIUM -> ScrambleData.medium.shuffled()
                    GameDifficulty.HARD -> ScrambleData.hard.shuffled()
                }
                totalQuestionsCount = scrambleWords.size
                currentScrambleIndex = 0
                setupScrambleWord()
            }
            "guess" -> {
                guessQuestions = when (difficulty) {
                    GameDifficulty.BEGINNER -> GuessWordData.beginner.shuffled()
                    GameDifficulty.MEDIUM -> GuessWordData.medium.shuffled()
                    GameDifficulty.HARD -> GuessWordData.hard.shuffled()
                }
                totalQuestionsCount = guessQuestions.size
                currentGuessIndex = 0
                guessInput = ""
                isGuessChecked = false
                isGuessCorrect = false
                showGuessHint = false
            }
            "grammar" -> {
                grammarQuestions = when (difficulty) {
                    GameDifficulty.BEGINNER -> GrammarData.beginner.shuffled()
                    GameDifficulty.MEDIUM -> GrammarData.medium.shuffled()
                    GameDifficulty.HARD -> GrammarData.hard.shuffled()
                }
                totalQuestionsCount = grammarQuestions.size
                currentGrammarIndex = 0
                selectedGrammarOption = null
                isGrammarAnswered = false
            }
        }
    }

    // --- Progress & Unlocking Logic ---
    fun getLevelProgress(gameId: String, difficulty: GameDifficulty): LevelProgress {
        val bestKey = "${gameId}_${difficulty.name.lowercase()}_best"
        val accKey = "${gameId}_${difficulty.name.lowercase()}_acc"
        val compKey = "${gameId}_${difficulty.name.lowercase()}_comp"

        val best = prefs.getInt(bestKey, 0)
        val acc = prefs.getInt(accKey, 0)
        val comp = prefs.getBoolean(compKey, false)

        val unlocked = when (difficulty) {
            GameDifficulty.BEGINNER -> true
            GameDifficulty.MEDIUM -> {
                val begComp = prefs.getBoolean("${gameId}_beginner_comp", false)
                val begAcc = prefs.getInt("${gameId}_beginner_acc", 0)
                begComp && begAcc >= 70
            }
            GameDifficulty.HARD -> {
                val medComp = prefs.getBoolean("${gameId}_medium_comp", false)
                val medAcc = prefs.getInt("${gameId}_medium_acc", 0)
                medComp && medAcc >= 80
            }
        }

        return LevelProgress(bestScore = best, accuracy = acc, isCompleted = comp, isUnlocked = unlocked)
    }

    private fun saveGameResults(gameId: String, difficulty: GameDifficulty, finalScore: Int, correct: Int, total: Int) {
        val accuracy = if (total > 0) (correct * 100) / total else 0
        val bestKey = "${gameId}_${difficulty.name.lowercase()}_best"
        val accKey = "${gameId}_${difficulty.name.lowercase()}_acc"
        val compKey = "${gameId}_${difficulty.name.lowercase()}_comp"

        val currentBest = prefs.getInt(bestKey, 0)
        val newBest = if (finalScore > currentBest) finalScore else currentBest

        val currentAcc = prefs.getInt(accKey, 0)
        val newAcc = if (accuracy > currentAcc) accuracy else currentAcc

        val isCompleted = accuracy >= 70 || prefs.getBoolean(compKey, false)

        prefs.edit()
            .putInt(bestKey, newBest)
            .putInt(accKey, newAcc)
            .putBoolean(compKey, isCompleted)
            .apply()
    }

    // --- Vocab Quiz Actions ---
    fun selectVocabOption(option: String) {
        if (isVocabAnswered) return
        selectedVocabOption = option
        isVocabAnswered = true
        val currentQ = vocabQuestions[currentVocabIndex]
        if (option == currentQ.banglaMeaning) {
            score += 10
            correctAnswersCount++
        } else {
            incorrectAnswersCount++
        }
    }

    fun nextVocabQuestion() {
        if (currentVocabIndex < vocabQuestions.size - 1) {
            currentVocabIndex++
            selectedVocabOption = null
            isVocabAnswered = false
        } else {
            isGameFinished = true
            saveGameResults(activeGame!!, selectedDifficulty!!, score, correctAnswersCount, totalQuestionsCount)
        }
    }

    // --- Word Scramble Actions ---
    private fun setupScrambleWord() {
        if (currentScrambleIndex < scrambleWords.size) {
            val wordObj = scrambleWords[currentScrambleIndex]
            currentScrambledLetters = scrambleString(wordObj.word)
            scrambleUserInput = ""
            isScrambleChecked = false
            isScrambleCorrect = false
            showScrambleHint = false
        }
    }

    private fun scrambleString(input: String): String {
        var scrambled = input.toList().shuffled().joinToString("")
        if (scrambled == input && input.length > 1) {
            scrambled = input.reversed()
        }
        return scrambled
    }

    fun updateScrambleInput(input: String) {
        if (!isScrambleChecked) {
            scrambleUserInput = input.uppercase()
        }
    }

    fun checkScrambleAnswer() {
        if (scrambleUserInput.isBlank() || isScrambleChecked) return
        isScrambleChecked = true
        val currentWord = scrambleWords[currentScrambleIndex].word.uppercase()
        isScrambleCorrect = (scrambleUserInput.trim() == currentWord)
        if (isScrambleCorrect) {
            score += 10
            correctAnswersCount++
        } else {
            incorrectAnswersCount++
        }
    }

    fun toggleScrambleHint() {
        showScrambleHint = !showScrambleHint
    }

    fun nextScrambleWord() {
        if (currentScrambleIndex < scrambleWords.size - 1) {
            currentScrambleIndex++
            setupScrambleWord()
        } else {
            isGameFinished = true
            saveGameResults(activeGame!!, selectedDifficulty!!, score, correctAnswersCount, totalQuestionsCount)
        }
    }

    // --- Guess the Word Actions ---
    fun updateGuessInput(input: String) {
        if (!isGuessChecked) {
            guessInput = input.uppercase()
        }
    }

    fun checkGuessAnswer() {
        if (guessInput.isBlank() || isGuessChecked) return
        isGuessChecked = true
        val currentQ = guessQuestions[currentGuessIndex]
        isGuessCorrect = (guessInput.trim() == currentQ.word.uppercase())
        if (isGuessCorrect) {
            score += 10
            correctAnswersCount++
        } else {
            incorrectAnswersCount++
        }
    }

    fun toggleGuessHint() {
        showGuessHint = !showGuessHint
    }

    fun nextGuessWord() {
        if (currentGuessIndex < guessQuestions.size - 1) {
            currentGuessIndex++
            guessInput = ""
            isGuessChecked = false
            isGuessCorrect = false
            showGuessHint = false
        } else {
            isGameFinished = true
            saveGameResults(activeGame!!, selectedDifficulty!!, score, correctAnswersCount, totalQuestionsCount)
        }
    }

    fun getMaskedWord(): String {
        if (guessQuestions.isEmpty()) return ""
        val word = guessQuestions[currentGuessIndex].word
        val builder = StringBuilder()
        for (i in word.indices) {
            if (i == 0 || i == word.length - 1) {
                builder.append(word[i])
            } else {
                builder.append("_")
            }
            if (i < word.length - 1) builder.append(" ")
        }
        return builder.toString()
    }

    // --- Grammar Challenge Actions ---
    fun selectGrammarOption(option: String) {
        if (isGrammarAnswered) return
        selectedGrammarOption = option
        isGrammarAnswered = true
        val currentQ = grammarQuestions[currentGrammarIndex]
        if (option == currentQ.correctAnswer) {
            score += 10
            correctAnswersCount++
        } else {
            incorrectAnswersCount++
        }
    }

    fun nextGrammarQuestion() {
        if (currentGrammarIndex < grammarQuestions.size - 1) {
            currentGrammarIndex++
            selectedGrammarOption = null
            isGrammarAnswered = false
        } else {
            isGameFinished = true
            saveGameResults(activeGame!!, selectedDifficulty!!, score, correctAnswersCount, totalQuestionsCount)
        }
    }
}
