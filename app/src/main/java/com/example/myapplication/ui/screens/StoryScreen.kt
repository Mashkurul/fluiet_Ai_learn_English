package com.example.myapplication.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.data.model.StoryItem
import com.example.myapplication.data.model.StoryVocabulary
import com.example.myapplication.ui.viewmodel.StoryViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StoryScreen(
    onBackClick: () -> Unit,
    viewModel: StoryViewModel = viewModel()
) {
    val currentScreen = viewModel.currentScreen
    val selectedStory = viewModel.selectedStory
    val isAiOpen = viewModel.isAiModalOpen
    val selectedVocab = viewModel.selectedVocabWord

    if (isAiOpen) {
        StoryAiTeacherDialog(viewModel = viewModel)
    }

    if (selectedVocab != null) {
        VocabularyDetailModal(
            vocab = selectedVocab,
            onDismiss = { viewModel.dismissVocabDetail() }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = when (currentScreen) {
                            "reader" -> selectedStory?.title ?: "Story"
                            "quiz" -> "Comprehension Quiz"
                            "results" -> "Quiz Results"
                            else -> "Story Mode"
                        },
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            when (currentScreen) {
                                "reader", "quiz", "results" -> viewModel.backToHub()
                                else -> onBackClick()
                            }
                        }
                    ) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (currentScreen == "reader") {
                        IconButton(onClick = { viewModel.openAiTeacher() }) {
                            Icon(imageVector = Icons.Default.SmartToy, contentDescription = "Ask AI Teacher (Groq)", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (currentScreen) {
                "reader" -> {
                    if (selectedStory != null) {
                        StoryReaderContent(story = selectedStory, viewModel = viewModel)
                    }
                }
                "quiz" -> {
                    if (selectedStory != null) {
                        StoryQuizContent(viewModel = viewModel)
                    }
                }
                "results" -> {
                    if (selectedStory != null) {
                        StoryResultsContent(viewModel = viewModel)
                    }
                }
                else -> {
                    StoryHubContent(viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
fun StoryHubContent(viewModel: StoryViewModel) {
    val stories = viewModel.beginnerStories

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(vertical = 16.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Icon(imageVector = Icons.Default.AutoStories, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text("Learn Through Stories", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Immerse yourself in 10 interactive Beginner stories with parallel Bangla translation, vocabulary lists, and quizzes.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f))
                }
            }
        }

        item {
            Text("Beginner Stories (10)", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }

        items(items = stories) { story ->
            val progress = viewModel.getStoryProgress(story.id)

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(2.dp, RoundedCornerShape(16.dp))
                    .clickable { viewModel.openStory(story) },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(text = story.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
                            Text(text = story.readTime, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                    Text(text = story.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFFDCFCE7)) {
                                Text(
                                    text = story.level,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = Color(0xFF16A34A))
                                )
                            }
                            if (progress.isCompleted) {
                                Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFFE0E7FF)) {
                                    Text(
                                        text = "Quiz: ${progress.quizScore}%",
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = Color(0xFF4F46E5))
                                    )
                                }
                            }
                        }

                        TextButton(onClick = { viewModel.openStory(story) }) {
                            Text(if (progress.isCompleted) "Read Again" else if (progress.isStarted) "Continue" else "Start Reading", fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(imageVector = Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StoryReaderContent(story: StoryItem, viewModel: StoryViewModel) {
    val readingMode = viewModel.readingMode
    val textSize = viewModel.textSizeSp

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Toolbar controls: Mode & Text Size
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surfaceVariant,
            tonalElevation = 2.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Language Mode
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    FilterChip(
                        selected = readingMode == "dual",
                        onClick = { viewModel.changeReadingMode("dual") },
                        label = { Text("Dual") }
                    )
                    FilterChip(
                        selected = readingMode == "english",
                        onClick = { viewModel.changeReadingMode("english") },
                        label = { Text("English") }
                    )
                    FilterChip(
                        selected = readingMode == "bangla",
                        onClick = { viewModel.changeReadingMode("bangla") },
                        label = { Text("Bangla") }
                    )
                }

                // Text Size
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(onClick = { viewModel.changeTextSize(textSize - 2) }, modifier = Modifier.size(32.dp)) {
                        Text("A-", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                    Text("$textSize", style = MaterialTheme.typography.labelMedium)
                    IconButton(onClick = { viewModel.changeTextSize(textSize + 2) }, modifier = Modifier.size(32.dp)) {
                        Text("A+", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(vertical = 16.dp)
        ) {
            item {
                Text(
                    text = story.title,
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                )
            }

            items(story.englishParagraphs.indices.toList()) { index ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (readingMode == "dual" || readingMode == "english") {
                            Text(
                                text = story.englishParagraphs[index],
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontSize = textSize.sp,
                                    lineHeight = (textSize + 8).sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            )
                        }
                        if (readingMode == "dual") {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        }
                        if (readingMode == "dual" || readingMode == "bangla") {
                            Text(
                                text = story.banglaParagraphs[index],
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontSize = (textSize - 2).sp,
                                    lineHeight = (textSize + 6).sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }
                }
            }

            // Vocabulary List Section
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Text("Story Vocabulary", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
            }

            items(story.vocabulary) { vocab ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.showVocabDetail(vocab) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = vocab.word, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary))
                            Text(text = vocab.meaningBn, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Icon(imageVector = Icons.Default.Info, contentDescription = "Details", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                    }
                }
            }

            // Take Quiz Button
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = { viewModel.startQuiz(story) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(imageVector = Icons.Default.Quiz, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Take Comprehension Quiz (5 Qs)", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }
        }
    }
}

@Composable
fun VocabularyDetailModal(vocab: StoryVocabulary, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(vocab.word, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text = "Meaning: ${vocab.meaningBn}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(text = "Definition: ${vocab.definition}", style = MaterialTheme.typography.bodyMedium)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = "Example: \"${vocab.example}\"", style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
            }
        },
        confirmButton = {
            Button(onClick = onDismiss, shape = RoundedCornerShape(10.dp)) {
                Text("Got it")
            }
        }
    )
}

@Composable
fun StoryQuizContent(viewModel: StoryViewModel) {
    val story = viewModel.selectedStory ?: return
    val currentIndex = viewModel.currentQuizIndex
    val q = story.quizQuestions[currentIndex]
    val selectedOption = viewModel.selectedQuizOption
    val isAnswered = viewModel.isQuizAnswered

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(vertical = 16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Question ${currentIndex + 1} of ${story.quizQuestions.size}",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                )
                LinearProgressIndicator(
                    progress = { (currentIndex + 1).toFloat() / story.quizQuestions.size.toFloat() },
                    modifier = Modifier.width(120.dp).height(8.dp).clip(RoundedCornerShape(4.dp)),
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(4.dp, RoundedCornerShape(20.dp)),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = q.question,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        items(q.options.size) { index ->
            val option = q.options[index]
            val isSelected = selectedOption == option
            val isCorrect = option == q.correctAnswer

            val cardColor = when {
                isAnswered && isCorrect -> Color(0xFFDCFCE7)
                isAnswered && isSelected && !isCorrect -> Color(0xFFFEE2E2)
                isSelected -> MaterialTheme.colorScheme.primaryContainer
                else -> MaterialTheme.colorScheme.surface
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(2.dp, RoundedCornerShape(16.dp))
                    .clickable(enabled = !isAnswered) {
                        viewModel.selectQuizOption(option)
                    },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = cardColor)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = option,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                    )
                    if (isAnswered && isCorrect) {
                        Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF16A34A))
                    } else if (isAnswered && isSelected && !isCorrect) {
                        Icon(imageVector = Icons.Default.Cancel, contentDescription = null, tint = Color(0xFFDC2626))
                    }
                }
            }
        }

        if (isAnswered) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Explanation (বাংলা):",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = q.explanationBn,
                            style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                        )
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = { viewModel.nextQuizQuestion() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        text = if (currentIndex < story.quizQuestions.size - 1) "Next Question" else "View Results",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(imageVector = Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                }
            }
        }
    }
}

@Composable
fun StoryResultsContent(viewModel: StoryViewModel) {
    val story = viewModel.selectedStory ?: return
    val score = viewModel.quizScore
    val correct = viewModel.quizCorrectCount
    val total = story.quizQuestions.size
    val accuracy = (correct * 100) / total

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = if (accuracy >= 60) Color(0xFFDCFCE7) else MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.size(90.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = if (accuracy >= 60) Icons.Default.EmojiEvents else Icons.Default.ThumbUp,
                    contentDescription = null,
                    tint = if (accuracy >= 60) Color(0xFF16A34A) else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(48.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = if (accuracy >= 60) "Story Completed!" else "Keep Practicing!",
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Score: $score pts | Correct: $correct / $total",
            style = MaterialTheme.typography.titleMedium.copy(color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
        )
        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = { viewModel.startQuiz(story) },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            Icon(imageVector = Icons.Default.Refresh, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Retake Quiz", fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedButton(
            onClick = { viewModel.backToHub() },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text("Back to Stories", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun StoryAiTeacherDialog(viewModel: StoryViewModel) {
    var questionInput by remember { mutableStateOf("") }
    val chatMessages = viewModel.storyChatMessages
    val isLoading = viewModel.isAiLoading

    AlertDialog(
        onDismissRequest = { viewModel.closeAiTeacher() },
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(imageVector = Icons.Default.SmartToy, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("AI Story Teacher (Groq)", fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(350.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Ask questions about vocabulary, translations, or plot.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                
                // Chat history list
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                        .padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(chatMessages) { msg ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = if (msg.isUser) Arrangement.End else Arrangement.Start
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (msg.isUser) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                                shadowElevation = 1.dp,
                                modifier = Modifier.widthIn(max = 240.dp)
                            ) {
                                Text(
                                    text = msg.text,
                                    modifier = Modifier.padding(10.dp),
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = if (msg.isUser) Color.White else MaterialTheme.colorScheme.onSurface
                                    )
                                )
                            }
                        }
                    }

                    if (isLoading) {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Start
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surface
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
                                        Text("Groq is typing...", style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = questionInput,
                    onValueChange = { questionInput = it },
                    placeholder = { Text("Ask a follow-up question...") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    maxLines = 2
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val q = questionInput
                    questionInput = ""
                    viewModel.askAiTeacher(q)
                },
                enabled = questionInput.isNotBlank() && !isLoading,
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Send")
            }
        },
        dismissButton = {
            TextButton(onClick = { viewModel.closeAiTeacher() }) {
                Text("Close")
            }
        }
    )
}
