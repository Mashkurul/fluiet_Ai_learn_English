package com.example.myapplication.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.ui.viewmodel.GamesViewModel

@Composable
fun GamesScreen() {
    val viewModel: GamesViewModel = viewModel()
    val activeGame = viewModel.activeGame
    val selectedDifficulty = viewModel.selectedDifficulty
    val activeMode = viewModel.activeMode
    val isFinished = viewModel.isGameFinished
    val isExamFinished = viewModel.isExamFinished

    when {
        activeGame == null -> {
            GamesHubScreen(
                onSelectGame = { gameId -> viewModel.openGameHub(gameId) }
            )
        }
        selectedDifficulty == null -> {
            val title = when (activeGame) {
                "vocab" -> "Vocabulary Quiz"
                "scramble" -> "Word Scramble"
                "guess" -> "Guess the Word"
                "grammar" -> "Grammar Challenge"
                "memory" -> "Memory Match"
                "sentence" -> "Sentence Builder"
                else -> "Game"
            }
            LevelSelectionScreen(
                gameTitle = title,
                gameId = activeGame,
                onBackClick = { viewModel.exitGame() },
                viewModel = viewModel
            )
        }
        activeMode == "exam" -> {
            if (isExamFinished && viewModel.examResult != null) {
                val title = when (activeGame) {
                    "vocab" -> "Vocabulary Quiz"
                    "scramble" -> "Word Scramble"
                    "guess" -> "Guess the Word"
                    "grammar" -> "Grammar Challenge"
                    "memory" -> "Memory Match"
                    "sentence" -> "Sentence Builder"
                    else -> "Game"
                }
                ExamResultScreen(
                    gameTitle = title,
                    difficulty = selectedDifficulty,
                    result = viewModel.examResult!!,
                    questions = viewModel.examQuestions,
                    userAnswers = viewModel.examSelectedAnswers,
                    onRetakeExam = { viewModel.retakeExam() },
                    onContinueNextLevel = { viewModel.openGameHub(activeGame) },
                    onBackToHub = { viewModel.exitGame() }
                )
            } else {
                val title = when (activeGame) {
                    "vocab" -> "Vocabulary Quiz"
                    "scramble" -> "Word Scramble"
                    "guess" -> "Guess the Word"
                    "grammar" -> "Grammar Challenge"
                    "memory" -> "Memory Match"
                    "sentence" -> "Sentence Builder"
                    else -> "Game"
                }
                ExamScreen(
                    gameTitle = title,
                    onBackClick = { viewModel.openGameHub(activeGame) },
                    viewModel = viewModel
                )
            }
        }
        isFinished -> {
            GameResultScreen(
                gameId = activeGame,
                difficulty = selectedDifficulty,
                score = viewModel.score,
                correctCount = viewModel.correctAnswersCount,
                incorrectCount = viewModel.incorrectAnswersCount,
                totalCount = viewModel.totalQuestionsCount,
                bestScore = viewModel.getLevelProgress(activeGame, selectedDifficulty).bestScore,
                onPlayAgain = { viewModel.selectDifficulty(selectedDifficulty, mode = "practice") },
                onChangeLevel = { viewModel.openGameHub(activeGame) },
                onBackToHub = { viewModel.exitGame() }
            )
        }
        else -> {
            when (activeGame) {
                "vocab" -> VocabularyQuizScreen(onBackClick = { viewModel.openGameHub("vocab") }, viewModel = viewModel)
                "scramble" -> WordScrambleScreen(onBackClick = { viewModel.openGameHub("scramble") }, viewModel = viewModel)
                "guess" -> GuessWordScreen(onBackClick = { viewModel.openGameHub("guess") }, viewModel = viewModel)
                "grammar" -> GrammarChallengeScreen(onBackClick = { viewModel.openGameHub("grammar") }, viewModel = viewModel)
                "memory" -> MemoryMatchScreen(onBackClick = { viewModel.openGameHub("memory") }, viewModel = viewModel)
                "sentence" -> SentenceBuilderScreen(onBackClick = { viewModel.openGameHub("sentence") }, viewModel = viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GamesHubScreen(
    onSelectGame: (String) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("English Learning Games", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp)
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Icon(imageVector = Icons.Default.Gamepad, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text("Play & Learn Offline", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Boost your English vocabulary, spelling, and grammar skills with 6 fun interactive offline games across 3 difficulty levels and final exams.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f))
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
                Text("Available Games", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }

            // Game 1 Card: Vocabulary Quiz
            item {
                GameHubCardItem(
                    title = "Vocabulary Quiz",
                    subtitle = "Test knowledge with 100+ words and Bangla meanings.",
                    icon = Icons.Default.Quiz,
                    iconTint = Color(0xFFD97706),
                    iconBg = Color(0xFFFEF3C7),
                    onClick = { onSelectGame("vocab") }
                )
            }

            // Game 2 Card: Word Scramble
            item {
                GameHubCardItem(
                    title = "Word Scramble",
                    subtitle = "Unscramble mixed letters with helpful Bangla hints.",
                    icon = Icons.Default.Extension,
                    iconTint = Color(0xFF16A34A),
                    iconBg = Color(0xFFDCFCE7),
                    onClick = { onSelectGame("scramble") }
                )
            }

            // Game 3 Card: Guess the Word
            item {
                GameHubCardItem(
                    title = "Guess the Word",
                    subtitle = "Fill in missing letters with Bangla clues.",
                    icon = Icons.Default.HelpOutline,
                    iconTint = Color(0xFF4F46E5),
                    iconBg = Color(0xFFE0E7FF),
                    onClick = { onSelectGame("guess") }
                )
            }

            // Game 4 Card: Grammar Challenge
            item {
                GameHubCardItem(
                    title = "Grammar Challenge",
                    subtitle = "Master 10 grammar topics with rules and examples.",
                    icon = Icons.Default.School,
                    iconTint = Color(0xFFDB2777),
                    iconBg = Color(0xFFFCE7F3),
                    onClick = { onSelectGame("grammar") }
                )
            }

            // Game 5 Card: Memory Match
            item {
                GameHubCardItem(
                    title = "Memory Match",
                    subtitle = "Match English words with their Bangla meanings.",
                    icon = Icons.Default.GridOn,
                    iconTint = Color(0xFF0284C7),
                    iconBg = Color(0xFFE0F2FE),
                    onClick = { onSelectGame("memory") }
                )
            }

            // Game 6 Card: Sentence Builder
            item {
                GameHubCardItem(
                    title = "Sentence Builder",
                    subtitle = "Arrange scrambled words into correct English sentences.",
                    icon = Icons.Default.ListAlt,
                    iconTint = Color(0xFF9333EA),
                    iconBg = Color(0xFFF3E8FF),
                    onClick = { onSelectGame("sentence") }
                )
            }
        }
    }
}

@Composable
fun GameHubCardItem(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    iconBg: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .shadow(3.dp, RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = iconTint,
                    modifier = Modifier.size(28.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
