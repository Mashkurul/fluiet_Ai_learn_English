package com.example.myapplication.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.myapplication.data.model.GameDifficulty

@Composable
fun GameResultScreen(
    gameId: String,
    difficulty: GameDifficulty,
    score: Int,
    correctCount: Int,
    incorrectCount: Int,
    totalCount: Int,
    bestScore: Int,
    onPlayAgain: () -> Unit,
    onChangeLevel: () -> Unit,
    onBackToHub: () -> Unit
) {
    val accuracy = if (totalCount > 0) (correctCount * 100) / totalCount else 0
    val threshold = when (difficulty) {
        GameDifficulty.BEGINNER -> 70
        GameDifficulty.MEDIUM -> 80
        GameDifficulty.HARD -> 80
    }
    val passed = accuracy >= threshold

    val nextDifficultyName = when (difficulty) {
        GameDifficulty.BEGINNER -> "Medium"
        GameDifficulty.MEDIUM -> "Hard"
        GameDifficulty.HARD -> "Max Level"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = if (passed) Color(0xFFDCFCE7) else MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.size(90.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = if (passed) Icons.Default.EmojiEvents else Icons.Default.ThumbUp,
                    contentDescription = null,
                    tint = if (passed) Color(0xFF16A34A) else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(48.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = if (passed) "Level Completed!" else "Great Effort!",
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "${difficulty.title} Difficulty",
            style = MaterialTheme.typography.titleMedium.copy(color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Stats Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatRow(label = "Total Questions", value = "$totalCount")
                StatRow(label = "Correct Answers", value = "$correctCount", valueColor = Color(0xFF16A34A))
                StatRow(label = "Incorrect Answers", value = "$incorrectCount", valueColor = Color(0xFFDC2626))
                Divider(color = MaterialTheme.colorScheme.outlineVariant)
                StatRow(label = "Accuracy", value = "$accuracy%", valueColor = if (passed) Color(0xFF16A34A) else Color(0xFFD97706))
                StatRow(label = "Earned Points", value = "+$score pts", valueColor = MaterialTheme.colorScheme.primary)
                StatRow(label = "Best Score", value = "$bestScore pts")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Unlock message
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = if (passed && difficulty != GameDifficulty.HARD) Color(0xFFDCFCE7) else MaterialTheme.colorScheme.surfaceVariant
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = when {
                        passed && difficulty != GameDifficulty.HARD -> "🎉 Congratulations! $nextDifficultyName level is now UNLOCKED!"
                        passed && difficulty == GameDifficulty.HARD -> "🏆 Incredible! You have mastered all levels of this game!"
                        else -> "💡 You need $threshold% accuracy to unlock $nextDifficultyName. Try again!"
                    },
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = if (passed) Color(0xFF16A34A) else MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = onPlayAgain,
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            Icon(imageVector = Icons.Default.Refresh, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Play Again", fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedButton(
            onClick = onChangeLevel,
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text("Change Level", fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(10.dp))

        TextButton(onClick = onBackToHub) {
            Text("Back to Games Hub", fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun StatRow(label: String, value: String, valueColor: Color = MaterialTheme.colorScheme.onSurface) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
        Text(text = value, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = valueColor))
    }
}
