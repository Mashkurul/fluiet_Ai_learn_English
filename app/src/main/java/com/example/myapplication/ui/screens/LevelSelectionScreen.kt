package com.example.myapplication.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import com.example.myapplication.data.model.GameDifficulty
import com.example.myapplication.ui.viewmodel.GamesViewModel

@Composable
fun LevelSelectionScreen(
    gameTitle: String,
    gameId: String,
    onBackClick: () -> Unit,
    viewModel: GamesViewModel
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Custom Header Row with Back Button and Title
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            IconButton(onClick = onBackClick) {
                Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Text(
                text = gameTitle,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "Select Difficulty Level",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
            )
            Text(
                text = "Master each level to unlock the next challenge.",
                style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
            )
        }

        val difficulties = listOf(GameDifficulty.BEGINNER, GameDifficulty.MEDIUM, GameDifficulty.HARD)

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(difficulties.size) { index ->
                val diff = difficulties[index]
                val progress = viewModel.getLevelProgress(gameId, diff)

                LevelCard(
                    difficulty = diff,
                    progress = progress,
                    onClick = {
                        if (progress.isUnlocked) {
                            viewModel.selectDifficulty(diff)
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun LevelCard(
    difficulty: GameDifficulty,
    progress: com.example.myapplication.data.model.LevelProgress,
    onClick: () -> Unit
) {
    val cardColor = if (progress.isUnlocked) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
    val accentColor = when (difficulty) {
        GameDifficulty.BEGINNER -> Color(0xFF16A34A)
        GameDifficulty.MEDIUM -> Color(0xFFD97706)
        GameDifficulty.HARD -> Color(0xFFDC2626)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(if (progress.isUnlocked) 3.dp else 0.dp, RoundedCornerShape(20.dp))
            .clickable(enabled = progress.isUnlocked, onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = cardColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = accentColor.copy(alpha = 0.15f)
                    ) {
                        Icon(
                            imageVector = when (difficulty) {
                                GameDifficulty.BEGINNER -> Icons.Default.Star
                                GameDifficulty.MEDIUM -> Icons.Default.FlashOn
                                GameDifficulty.HARD -> Icons.Default.Whatshot
                            },
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier
                                .padding(8.dp)
                                .size(24.dp)
                        )
                    }
                    Column {
                        Text(
                            text = difficulty.title,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = difficulty.description,
                            style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                        )
                    }
                }

                if (!progress.isUnlocked) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFFE5E7EB)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Lock, contentDescription = "Locked", tint = Color(0xFF4B5563), modifier = Modifier.size(14.dp))
                            Text("Locked", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = Color(0xFF4B5563)))
                        }
                    }
                } else if (progress.isCompleted) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFFDCFCE7)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(imageVector = Icons.Default.CheckCircle, contentDescription = "Completed", tint = Color(0xFF16A34A), modifier = Modifier.size(14.dp))
                            Text("Completed", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = Color(0xFF16A34A)))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Stats row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Best Score: ${progress.bestScore}",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                )
                Text(
                    text = "Accuracy: ${progress.accuracy}%",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = if (progress.accuracy >= 70) Color(0xFF16A34A) else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { progress.accuracy / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = accentColor,
            )

            if (!progress.isUnlocked) {
                Spacer(modifier = Modifier.height(6.dp))
                val requirementText = when (difficulty) {
                    GameDifficulty.MEDIUM -> "Requirement: Complete Beginner with ≥ 70% accuracy."
                    GameDifficulty.HARD -> "Requirement: Complete Medium with ≥ 80% accuracy."
                    else -> ""
                }
                Text(
                    text = requirementText,
                    style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFFDC2626), fontWeight = FontWeight.Medium)
                )
            }
        }
    }
}
