package com.example.myapplication.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.myapplication.ui.model.LearningActivityItem
import com.example.myapplication.ui.model.UserProfile
import com.example.myapplication.ui.theme.*

@Composable
fun HomeScreen(
    userProfile: UserProfile,
    onActivityClick: (String) -> Unit = {},
    onViewAllClick: () -> Unit = {},
    onDailyGoalClick: () -> Unit = {},
    onWordClick: () -> Unit = {},
    onProfileClick: () -> Unit = {}
) {
    val activities = listOf(
        LearningActivityItem(
            id = "ai_conversation",
            title = "AI Conversation",
            subtitle = "Talk with your AI English teacher",
            badge = "AI Powered",
            iconName = "smart_toy",
            backgroundColor = Color(0xFFF3E8FF),
            iconTint = Color(0xFF7C3AED)
        ),
        LearningActivityItem(
            id = "speaking_practice",
            title = "Speaking Practice",
            subtitle = "Improve your speaking & pronunciation",
            badge = "Interactive",
            iconName = "mic",
            backgroundColor = Color(0xFFE0E7FF),
            iconTint = Color(0xFF4F46E5)
        ),
        LearningActivityItem(
            id = "vocabulary",
            title = "Vocabulary",
            subtitle = "Learn 10 new English words daily",
            badge = "10 words/day",
            iconName = "menu_book",
            backgroundColor = Color(0xFFFEF3C7),
            iconTint = Color(0xFFD97706)
        ),
        LearningActivityItem(
            id = "grammar_school",
            title = "Grammar School",
            subtitle = "Practice rules with smart exercises",
            badge = "Exercises",
            iconName = "school",
            backgroundColor = Color(0xFFDCFCE7),
            iconTint = Color(0xFF16A34A)
        ),
        LearningActivityItem(
            id = "english_diary",
            title = "English Diary",
            subtitle = "Write about your day & get AI feedback",
            badge = "Writing",
            iconName = "edit_note",
            backgroundColor = Color(0xFFFFEDD5),
            iconTint = Color(0xFFEA580C)
        ),
        LearningActivityItem(
            id = "story_mode",
            title = "Story Mode",
            subtitle = "Learn English through engaging stories",
            badge = "Immersive",
            iconName = "auto_stories",
            backgroundColor = Color(0xFFFCE7F3),
            iconTint = Color(0xFFDB2777)
        ),
        LearningActivityItem(
            id = "my_progress",
            title = "My Progress",
            subtitle = "Track your learning milestones",
            badge = "Analytics",
            iconName = "trending_up",
            backgroundColor = Color(0xFFCCFBF1),
            iconTint = Color(0xFF0D9488)
        )
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 100.dp)
    ) {
        // 1. Header Section
        item {
            HeaderSection(
                userProfile = userProfile,
                onProfileClick = onProfileClick
            )
        }

        // 2. Daily Learning Goal Card
        item {
            DailyGoalCard(
                currentMinutes = userProfile.currentMinutes,
                goalMinutes = userProfile.dailyGoalMinutes,
                onClick = onDailyGoalClick
            )
        }

        // 3. Word of the Day Banner
        item {
            WordOfTheDayCard(
                word = userProfile.wordOfTheDay,
                definition = userProfile.wordDefinition,
                onClick = onWordClick
            )
        }

        // 4. Learning Activities Section Header
        item {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Learning Activities",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                )
                TextButton(onClick = onViewAllClick) {
                    Text(
                        text = "View All",
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // 5. Learning Activities Cards (Show top 4 on dashboard or all)
        items(activities.take(4)) { activity ->
            ActivityCard(
                activity = activity,
                onClick = { onActivityClick(activity.id) }
            )
        }
    }
}

@Composable
fun HeaderSection(
    userProfile: UserProfile,
    onProfileClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.background
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = userProfile.greeting,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    )
                    // Streak Badge
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFFFEF3C7)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocalFireDepartment,
                                contentDescription = "Streak",
                                tint = Color(0xFFD97706),
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "${userProfile.streakDays} Days",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFB45309)
                                )
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = userProfile.subtitle,
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                )
            }

            // Profile Avatar
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .shadow(4.dp, CircleShape)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(PurplePrimary, Color(0xFF9333EA))
                        )
                    )
                    .clickable(onClick = onProfileClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Profile",
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }
}

@Composable
fun DailyGoalCard(
    currentMinutes: Int,
    goalMinutes: Int,
    onClick: () -> Unit
) {
    val progress = currentMinutes.toFloat() / goalMinutes.toFloat()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp)
            .shadow(elevation = 6.dp, shape = RoundedCornerShape(24.dp), spotColor = PurplePrimary.copy(alpha = 0.15f))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Timer,
                            contentDescription = "Goal",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Text(
                        text = "Daily Learning Goal",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    )
                }

                Text(
                    text = "$currentMinutes / $goalMinutes Min",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(5.dp)),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Tap to record +5 mins study time!",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
                
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFDCFCE7)
                ) {
                    Text(
                        text = "${(progress * 100).toInt()}% Done",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF16A34A)
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun WordOfTheDayCard(
    word: String,
    definition: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp)
            .shadow(elevation = 4.dp, shape = RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFFFEF3C7)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.EmojiEvents,
                    contentDescription = "Word",
                    tint = Color(0xFFD97706),
                    modifier = Modifier.size(24.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Word of the Day (Tap to view)",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFFD97706)
                        )
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = word,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = definition,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    maxLines = 2
                )
            }
        }
    }
}

@Composable
fun ActivityCard(
    activity: LearningActivityItem,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp)
            .shadow(elevation = 2.dp, shape = RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Icon Box
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(activity.backgroundColor),
                contentAlignment = Alignment.Center
            ) {
                val vectorIcon = when (activity.iconName) {
                    "smart_toy" -> Icons.Default.SmartToy
                    "mic" -> Icons.Default.Mic
                    "menu_book" -> Icons.Default.MenuBook
                    "school" -> Icons.Default.School
                    "edit_note" -> Icons.Default.EditNote
                    "auto_stories" -> Icons.Default.AutoStories
                    "trending_up" -> Icons.Default.TrendingUp
                    else -> Icons.Default.Star
                }
                Icon(
                    imageVector = vectorIcon,
                    contentDescription = activity.title,
                    tint = activity.iconTint,
                    modifier = Modifier.size(26.dp)
                )
            }

            // Title & Subtitle
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = activity.title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    )
                    
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = activity.backgroundColor
                    ) {
                        Text(
                            text = activity.badge,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = activity.iconTint
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = activity.subtitle,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    maxLines = 1
                )
            }
        }
    }
}
