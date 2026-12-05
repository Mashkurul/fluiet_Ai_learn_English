package com.example.myapplication.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.myapplication.data.model.ExamResult
import com.example.myapplication.data.model.GameDifficulty

@Composable
fun ExamResultScreen(
    gameTitle: String,
    difficulty: GameDifficulty,
    result: ExamResult,
    questions: List<com.example.myapplication.data.model.ExamQuestion>,
    userAnswers: Map<Int, String>,
    onRetakeExam: () -> Unit,
    onContinueNextLevel: () -> Unit,
    onBackToHub: () -> Unit
) {
    val passed = result.passed
    val minutes = result.timeTakenSeconds / 60
    val seconds = result.timeTakenSeconds % 60
    val timeFormatted = String.format("%02d:%02d", minutes, seconds)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "$gameTitle Exam Results",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (passed) Color(0xFFDCFCE7) else Color(0xFFFEE2E2)
            ) {
                Text(
                    text = if (passed) "PASSED 🎉" else "FAILED ❌",
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = if (passed) Color(0xFF16A34A) else Color(0xFFDC2626)
                    )
                )
            }
        }

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            // Summary Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = if (passed) "Congratulations! You passed the ${difficulty.title} exam." else "You did not reach the 80% passing score. Keep practicing and try again!",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = if (passed) Color(0xFF16A34A) else Color(0xFFDC2626)
                            ),
                            textAlign = TextAlign.Center
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        StatRow(label = "Score", value = "${result.score} pts")
                        StatRow(label = "Correct Answers", value = "${result.correctCount} / ${result.totalCount}", valueColor = Color(0xFF16A34A))
                        StatRow(label = "Incorrect Answers", value = "${result.incorrectCount} / ${result.totalCount}", valueColor = Color(0xFFDC2626))
                        StatRow(label = "Accuracy", value = "${result.accuracy}%", valueColor = if (passed) Color(0xFF16A34A) else Color(0xFFD97706))
                        StatRow(label = "Time Taken", value = timeFormatted)
                    }
                }
            }

            item {
                Text(
                    text = "Review Answers & Explanations",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }

            // Questions review list
            items(questions.size) { index ->
                val q = questions[index]
                val userAns = userAnswers[index] ?: "No Answer"
                val isCorrect = userAns.trim().equals(q.correctAnswer.trim(), ignoreCase = true)

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(2.dp, RoundedCornerShape(16.dp)),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isCorrect) Color(0xFFF0FDF4) else Color(0xFFFEF2F2)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Q${index + 1}: ${q.questionOrWord}",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                            Icon(
                                imageVector = if (isCorrect) Icons.Default.CheckCircle else Icons.Default.Cancel,
                                contentDescription = null,
                                tint = if (isCorrect) Color(0xFF16A34A) else Color(0xFFDC2626),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Text(
                            text = "Your Answer: $userAns",
                            style = MaterialTheme.typography.bodySmall.copy(color = if (isCorrect) Color(0xFF16A34A) else Color(0xFFDC2626), fontWeight = FontWeight.Medium)
                        )
                        if (!isCorrect) {
                            Text(
                                text = "Correct Answer: ${q.correctAnswer}",
                                style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF16A34A), fontWeight = FontWeight.Bold)
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "💡 ${q.explanationEn}",
                            style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurface)
                        )
                        Text(
                            text = "🇧🇩 ${q.explanationBn}",
                            style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                        )
                    }
                }
            }
        }

        // Action Buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = onRetakeExam,
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(imageVector = Icons.Default.Refresh, contentDescription = null)
                Spacer(modifier = Modifier.width(4.dp))
                Text("Retake Exam", fontWeight = FontWeight.Bold)
            }

            if (passed && difficulty != GameDifficulty.HARD) {
                Button(
                    onClick = onContinueNextLevel,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A))
                ) {
                    Text("Next Level", fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(imageVector = Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                }
            } else {
                Button(
                    onClick = onBackToHub,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Games Hub", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
