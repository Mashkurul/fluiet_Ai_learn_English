package com.example.myapplication.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import com.example.myapplication.data.local.ExamData
import com.example.myapplication.data.local.GrammarData
import com.example.myapplication.data.local.GuessWordData
import com.example.myapplication.data.local.MemoryMatchData
import com.example.myapplication.data.local.ScrambleData
import com.example.myapplication.data.local.SentenceBuilderData
import com.example.myapplication.data.local.VocabularyData
import com.example.myapplication.data.model.ExamQuestion
import com.example.myapplication.data.model.ExamResult
import com.example.myapplication.data.model.GameDifficulty
import com.example.myapplication.data.model.GrammarQuestion
import com.example.myapplication.data.model.GuessWordQuestion
import com.example.myapplication.data.model.LevelProgress
import com.example.myapplication.data.model.MemoryCard
import com.example.myapplication.data.model.ScrambleWord
import com.example.myapplication.data.model.SentenceItem
import com.example.myapplication.data.model.VocabQuestion
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class GamesViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = application.getSharedPreferences("FluentUpGamesPrefs", Context.MODE_PRIVATE)

    // Active Screen State: null = Hub, "vocab", "scramble", "guess", "grammar", "memory", "sentence"
    var activeGame by mutableStateOf<String?>(null)
        private set

    // Selected Difficulty Screen State: null = Level Select, GameDifficulty = Playing or Examining
    var selectedDifficulty by mutableStateOf<GameDifficulty?>(null)
        private set

    // Mode: "practice" or "exam"
    var activeMode by mutableStateOf("practice")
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

    // --- Examination State ---
    var examQuestions by mutableStateOf<List<ExamQuestion>>(emptyList())
        private set
    var currentExamIndex by mutableStateOf(0)
        private set
    val examSelectedAnswers = mutableStateMapOf<Int, String>()
    var examTimeRemainingSeconds by mutableStateOf(300) // 5 minutes
        private set
    var isExamActive by mutableStateOf(false)
        private set
    var isExamFinished by mutableStateOf(false)
        private set
    var examResult by mutableStateOf<ExamResult?>(null)
        private set
    private var examTimerJob: Job? = null
    private var examStartTimeMillis = 0L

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

    // --- Memory Match State ---
    var memoryCards by mutableStateOf<List<MemoryCard>>(emptyList())
        private set
    var memoryMoves by mutableStateOf(0)
        private set
    var memoryMatches by mutableStateOf(0)
        private set
    var memoryTotalPairs by mutableStateOf(0)
        private set
    var memorySecondsElapsed by mutableStateOf(0)
        private set
    var isMemoryFinished by mutableStateOf(false)
        private set
    private var firstSelectedMemoryIndex: Int? = null
    private var isResolvingMemoryMatch = false
    private var memoryTimerJob: Job? = null

    // --- Sentence Builder State ---
    var sentenceItems by mutableStateOf<List<SentenceItem>>(emptyList())
        private set
    var currentSentenceIndex by mutableStateOf(0)
        private set
    var availableSentenceWords by mutableStateOf<List<String>>(emptyList())
        private set
    var selectedSentenceWords by mutableStateOf<List<String>>(emptyList())
        private set
    var isSentenceChecked by mutableStateOf(false)
        private set
    var isSentenceCorrect by mutableStateOf(false)
        private set
    var showSentenceHint by mutableStateOf(false)
        private set

    fun openGameHub(gameId: String) {
        activeGame = gameId
        selectedDifficulty = null
        activeMode = "practice"
        isGameFinished = false
        isExamActive = false
        isExamFinished = false
        memoryTimerJob?.cancel()
        examTimerJob?.cancel()
    }

    fun exitGame() {
        activeGame = null
        selectedDifficulty = null
        activeMode = "practice"
        memoryTimerJob?.cancel()
        examTimerJob?.cancel()
    }

    fun selectDifficulty(difficulty: GameDifficulty, mode: String = "practice") {
        selectedDifficulty = difficulty
        activeMode = mode
        if (mode == "exam") {
            startExamSession(activeGame!!, difficulty)
        } else {
            startActiveGameSession(activeGame!!, difficulty)
        }
    }

    private fun startActiveGameSession(gameId: String, difficulty: GameDifficulty) {
        score = 0
        correctAnswersCount = 0
        incorrectAnswersCount = 0
        isGameFinished = false
        memoryTimerJob?.cancel()
        examTimerJob?.cancel()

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
            "memory" -> {
                startMemoryMatch()
            }
            "sentence" -> {
                sentenceItems = when (difficulty) {
                    GameDifficulty.BEGINNER -> SentenceBuilderData.beginner.shuffled()
                    GameDifficulty.MEDIUM -> SentenceBuilderData.medium.shuffled()
                    GameDifficulty.HARD -> SentenceBuilderData.hard.shuffled()
                }
                totalQuestionsCount = sentenceItems.size
                currentSentenceIndex = 0
                setupSentenceItem()
            }
        }
    }

    // --- Examination Session Logic ---
    private fun startExamSession(gameId: String, difficulty: GameDifficulty) {
        examQuestions = ExamData.getExamQuestions(gameId, difficulty)
        currentExamIndex = 0
        examSelectedAnswers.clear()
        examTimeRemainingSeconds = 300 // 5 minutes
        isExamActive = true
        isExamFinished = false
        examResult = null
        examStartTimeMillis = System.currentTimeMillis()
        examTimerJob?.cancel()

        examTimerJob = CoroutineScope(Dispatchers.Main).launch {
            while (isExamActive && examTimeRemainingSeconds > 0) {
                delay(1000L)
                examTimeRemainingSeconds--
                if (examTimeRemainingSeconds <= 0) {
                    submitExam()
                }
            }
        }
    }

    fun answerExamQuestion(index: Int, answer: String) {
        examSelectedAnswers[index] = answer
    }

    fun nextExamQuestion() {
        if (currentExamIndex < examQuestions.size - 1) {
            currentExamIndex++
        }
    }

    fun previousExamQuestion() {
        if (currentExamIndex > 0) {
            currentExamIndex--
        }
    }

    fun submitExam() {
        if (!isExamActive) return
        isExamActive = false
        examTimerJob?.cancel()

        val total = examQuestions.size
        var correct = 0
        examQuestions.forEachIndexed { index, q ->
            val userAns = examSelectedAnswers[index]?.trim() ?: ""
            if (userAns.equals(q.correctAnswer.trim(), ignoreCase = true)) {
                correct++
            }
        }
        val incorrect = total - correct
        val accuracy = if (total > 0) (correct * 100) / total else 0
        val passed = accuracy >= 80
        val timeTaken = ((System.currentTimeMillis() - examStartTimeMillis) / 1000).toInt()
        val earnedScore = correct * 10

        examResult = ExamResult(
            score = earnedScore,
            correctCount = correct,
            incorrectCount = incorrect,
            totalCount = total,
            accuracy = accuracy,
            timeTakenSeconds = timeTaken,
            passed = passed
        )
        isExamFinished = true

        // Save exam progress & unlock rule
        val gameId = activeGame!!
        val diffName = selectedDifficulty!!.name.lowercase()
        val examPassedKey = "${gameId}_${diffName}_exam_passed"
        val examBestKey = "${gameId}_${diffName}_exam_best"

        val currentBest = prefs.getInt(examBestKey, 0)
        val newBest = if (earnedScore > currentBest) earnedScore else currentBest

        val editor = prefs.edit().putInt(examBestKey, newBest)
        if (passed) {
            editor.putBoolean(examPassedKey, true)
        }
        editor.apply()
    }

    fun retakeExam() {
        startExamSession(activeGame!!, selectedDifficulty!!)
    }

    // --- Progress & Unlocking Logic (Exam-based) ---
    fun getLevelProgress(gameId: String, difficulty: GameDifficulty): LevelProgress {
        val examBestKey = "${gameId}_${difficulty.name.lowercase()}_exam_best"
        val examPassedKey = "${gameId}_${difficulty.name.lowercase()}_exam_passed"
        val practiceBestKey = "${gameId}_${difficulty.name.lowercase()}_best"

        val best = prefs.getInt(examBestKey, prefs.getInt(practiceBestKey, 0))
        val passed = prefs.getBoolean(examPassedKey, false)

        val unlocked = when (difficulty) {
            GameDifficulty.BEGINNER -> true
            GameDifficulty.MEDIUM -> {
                // Unlocked only if Beginner Exam is passed
                prefs.getBoolean("${gameId}_beginner_exam_passed", false)
            }
            GameDifficulty.HARD -> {
                // Unlocked only if Medium Exam is passed
                prefs.getBoolean("${gameId}_medium_exam_passed", false)
            }
        }

        return LevelProgress(bestScore = best, accuracy = if (passed) 100 else 0, isCompleted = passed, isUnlocked = unlocked)
    }

    private fun saveGameResults(gameId: String, difficulty: GameDifficulty, finalScore: Int, correct: Int, total: Int) {
        val accuracy = if (total > 0) (correct * 100) / total else 0
        val bestKey = "${gameId}_${difficulty.name.lowercase()}_best"
        val accKey = "${gameId}_${difficulty.name.lowercase()}_acc"

        val currentBest = prefs.getInt(bestKey, 0)
        val newBest = if (finalScore > currentBest) finalScore else currentBest

        val currentAcc = prefs.getInt(accKey, 0)
        val newAcc = if (accuracy > currentAcc) accuracy else currentAcc

        prefs.edit()
            .putInt(bestKey, newBest)
            .putInt(accKey, newAcc)
            .apply()
    }

    // --- Memory Match Logic ---
    fun startMemoryMatch() {
        memoryTimerJob?.cancel()
        memoryMoves = 0
        memoryMatches = 0
        memorySecondsElapsed = 0
        isMemoryFinished = false
        firstSelectedMemoryIndex = null
        isResolvingMemoryMatch = false

        val pairsPool = when (selectedDifficulty) {
            GameDifficulty.BEGINNER -> MemoryMatchData.beginnerPairs.shuffled().take(4)
            GameDifficulty.MEDIUM -> MemoryMatchData.mediumPairs.shuffled().take(6)
            GameDifficulty.HARD -> MemoryMatchData.hardPairs.shuffled().take(8)
            else -> MemoryMatchData.beginnerPairs.shuffled().take(4)
        }

        memoryTotalPairs = pairsPool.size
        totalQuestionsCount = memoryTotalPairs

        val list = mutableListOf<MemoryCard>()
        var idCounter = 0
        pairsPool.forEachIndexed { pairIndex, pair ->
            list.add(MemoryCard(id = idCounter++, pairId = pairIndex, text = pair.english, isEnglish = true))
            list.add(MemoryCard(id = idCounter++, pairId = pairIndex, text = pair.bangla, isEnglish = false))
        }
        memoryCards = list.shuffled()

        memoryTimerJob = CoroutineScope(Dispatchers.Main).launch {
            while (!isMemoryFinished) {
                delay(1000L)
                memorySecondsElapsed++
            }
        }
    }

    fun flipMemoryCard(index: Int) {
        if (isResolvingMemoryMatch || memoryCards[index].isFaceUp || memoryCards[index].isMatched) return

        val newCards = memoryCards.toMutableList()
        newCards[index] = newCards[index].copy(isFaceUp = true)
        memoryCards = newCards

        val firstIdx = firstSelectedMemoryIndex
        if (firstIdx == null) {
            firstSelectedMemoryIndex = index
        } else {
            memoryMoves++
            isResolvingMemoryMatch = true
            val card1 = memoryCards[firstIdx]
            val card2 = memoryCards[index]

            if (card1.pairId == card2.pairId && card1.id != card2.id) {
                val matchedCards = memoryCards.toMutableList()
                matchedCards[firstIdx] = matchedCards[firstIdx].copy(isMatched = true)
                matchedCards[index] = matchedCards[index].copy(isMatched = true)
                memoryCards = matchedCards
                memoryMatches++
                score += 15
                correctAnswersCount++
                firstSelectedMemoryIndex = null
                isResolvingMemoryMatch = false

                if (memoryMatches == memoryTotalPairs) {
                    isMemoryFinished = true
                    memoryTimerJob?.cancel()
                    saveGameResults("memory", selectedDifficulty!!, score, memoryMatches, memoryTotalPairs)
                }
            } else {
                CoroutineScope(Dispatchers.Main).launch {
                    delay(800L)
                    val resetCards = memoryCards.toMutableList()
                    resetCards[firstIdx] = resetCards[firstIdx].copy(isFaceUp = false)
                    resetCards[index] = resetCards[index].copy(isFaceUp = false)
                    memoryCards = resetCards
                    firstSelectedMemoryIndex = null
                    isResolvingMemoryMatch = false
                }
                incorrectAnswersCount++
            }
        }
    }

    // --- Sentence Builder Logic ---
    private fun setupSentenceItem() {
        if (currentSentenceIndex < sentenceItems.size) {
            val item = sentenceItems[currentSentenceIndex]
            val shuffled = item.correctWords.shuffled()
            availableSentenceWords = shuffled
            selectedSentenceWords = emptyList()
            isSentenceChecked = false
            isSentenceCorrect = false
            showSentenceHint = false
        }
    }

    fun addWordToSentence(word: String) {
        if (isSentenceChecked) return
        availableSentenceWords = availableSentenceWords - word
        selectedSentenceWords = selectedSentenceWords + word
    }

    fun removeWordFromSentence(word: String) {
        if (isSentenceChecked) return
        selectedSentenceWords = selectedSentenceWords - word
        availableSentenceWords = availableSentenceWords + word
    }

    fun toggleSentenceHint() {
        showSentenceHint = !showSentenceHint
    }

    fun checkSentenceAnswer() {
        if (selectedSentenceWords.isEmpty() || isSentenceChecked) return
        isSentenceChecked = true
        val currentItem = sentenceItems[currentSentenceIndex]
        isSentenceCorrect = (selectedSentenceWords == currentItem.correctWords)
        if (isSentenceCorrect) {
            score += 10
            correctAnswersCount++
        } else {
            incorrectAnswersCount++
        }
    }

    fun nextSentence() {
        if (currentSentenceIndex < sentenceItems.size - 1) {
            currentSentenceIndex++
            setupSentenceItem()
        } else {
            isGameFinished = true
            saveGameResults("sentence", selectedDifficulty!!, score, correctAnswersCount, totalQuestionsCount)
        }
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
