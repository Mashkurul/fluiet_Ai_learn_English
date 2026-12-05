package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*
import com.example.myapplication.ui.screens.*
import com.example.myapplication.ui.theme.MyApplicationTheme
import com.example.myapplication.ui.viewmodel.DashboardViewModel
import kotlinx.coroutines.launch

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Home : Screen("home", "Home", Icons.Default.Home)
    object AIChat : Screen("ai_chat", "AI Chat", Icons.Default.Chat)
    object Speaking : Screen("speaking", "Speaking", Icons.Default.Mic)
    object Games : Screen("games", "Games", Icons.Default.Gamepad)
    object Profile : Screen("profile", "Profile", Icons.Default.Person)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                FluentUpApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FluentUpApp() {
    val navController = rememberNavController()
    val dashboardViewModel: DashboardViewModel = viewModel()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val bottomNavItems = listOf(
        Screen.Home,
        Screen.AIChat,
        Screen.Speaking,
        Screen.Games,
        Screen.Profile
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Show bottom bar only on top-level navigation screens, hiding it when AI Chat is active
    val showBottomBar = currentRoute in bottomNavItems.map { it.route } && currentRoute != Screen.AIChat.route

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            if (showBottomBar) {
                TopAppBar(
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoStories,
                                    contentDescription = "Logo",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier
                                        .padding(6.dp)
                                        .size(20.dp)
                                )
                            }
                            Text(
                                text = "FluentUp AI",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            )
                        }
                    },
                    actions = {
                        IconButton(onClick = {
                            scope.launch {
                                snackbarHostState.showSnackbar("Notifications & daily reminders active.")
                            }
                        }) {
                            Icon(
                                imageVector = Icons.Default.Notifications,
                                contentDescription = "Notifications",
                                tint = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )
            }
        },
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 8.dp
                ) {
                    bottomNavItems.forEach { screen ->
                        val selected = currentRoute == screen.route
                        NavigationBarItem(
                            icon = {
                                Icon(
                                    imageVector = screen.icon,
                                    contentDescription = screen.title
                                )
                            },
                            label = {
                                Text(
                                    text = screen.title,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            selected = selected,
                            onClick = {
                                if (currentRoute != screen.route) {
                                    navController.navigate(screen.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        )
                    }
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Home.route) {
                val milestoneMsg = dashboardViewModel.milestoneMessage
                LaunchedEffect(milestoneMsg) {
                    milestoneMsg?.let { msg ->
                        snackbarHostState.showSnackbar(msg)
                        dashboardViewModel.clearMilestoneMessage()
                    }
                }

                HomeScreen(
                    userProfile = dashboardViewModel.userProfile,
                    dailyTasks = dashboardViewModel.dailyTasks,
                    completedCount = dashboardViewModel.completedTasksCount,
                    totalCount = dashboardViewModel.totalTasksCount,
                    progressPercentage = dashboardViewModel.progressPercentage,
                    currentStreak = dashboardViewModel.currentStreak,
                    longestStreak = dashboardViewModel.longestStreak,
                    weeklyStreakStatus = dashboardViewModel.weeklyStreakStatus,
                    nextMilestone = dashboardViewModel.nextMilestone,
                    onTaskClick = { taskId ->
                        dashboardViewModel.markTaskCompleted(taskId)
                        when (taskId) {
                            "vocab_practice", "daily_review" -> navController.navigate("vocabulary")
                            "grammar_practice" -> navController.navigate("grammar")
                            "speaking_practice" -> navController.navigate(Screen.Speaking.route)
                            "game_practice" -> navController.navigate(Screen.Games.route)
                            else -> {}
                        }
                    },
                    onContinueClick = {
                        val next = dashboardViewModel.nextIncompleteTask
                        if (next != null) {
                            dashboardViewModel.markTaskCompleted(next.id)
                            when (next.route) {
                                "vocabulary" -> navController.navigate("vocabulary")
                                "grammar" -> navController.navigate("grammar")
                                "speaking" -> navController.navigate(Screen.Speaking.route)
                                "games" -> navController.navigate(Screen.Games.route)
                                else -> navController.navigate(next.route)
                            }
                        }
                    },
                    onStreakClick = {
                        scope.launch {
                            snackbarHostState.showSnackbar("🔥 Current Streak: ${dashboardViewModel.currentStreak} Days! Longest: ${dashboardViewModel.longestStreak} Days.")
                        }
                    },
                    onActivityClick = { activityId ->
                        when (activityId) {
                            "ai_conversation" -> navController.navigate(Screen.AIChat.route)
                            "speaking_practice" -> navController.navigate(Screen.Speaking.route)
                            "vocabulary" -> navController.navigate("vocabulary")
                            "grammar_school" -> navController.navigate("grammar")
                            "english_diary" -> navController.navigate("diary")
                            "story_mode" -> navController.navigate("story")
                            "my_progress" -> navController.navigate("progress")
                            else -> scope.launch { snackbarHostState.showSnackbar("Opening $activityId...") }
                        }
                    },
                    onViewAllClick = {
                        navController.navigate("all_activities")
                    },
                    onDailyGoalClick = {
                        dashboardViewModel.addStudyMinutes(5)
                        scope.launch {
                            snackbarHostState.showSnackbar("🎉 +5 minutes added to your daily goal!")
                        }
                    },
                    onWordClick = {
                        scope.launch {
                            snackbarHostState.showSnackbar("Word of the Day: ${dashboardViewModel.userProfile.wordOfTheDay} - ${dashboardViewModel.userProfile.wordDefinition}")
                        }
                    },
                    onProfileClick = {
                        navController.navigate(Screen.Profile.route)
                    }
                )
            }
            composable(Screen.AIChat.route) {
                AIChatScreen()
            }
            composable(Screen.Speaking.route) {
                SpeakingScreen()
            }
            composable(Screen.Games.route) {
                GamesScreen()
            }
            composable(Screen.Profile.route) {
                ProfileScreen()
            }
            composable("vocabulary") {
                VocabularyScreen(onBackClick = { navController.popBackStack() })
            }
            composable("grammar") {
                GrammarScreen(onBackClick = { navController.popBackStack() })
            }
            composable("diary") {
                DiaryScreen(onBackClick = { navController.popBackStack() })
            }
            composable("story") {
                StoryScreen(onBackClick = { navController.popBackStack() })
            }
            composable("progress") {
                ProgressScreen(onBackClick = { navController.popBackStack() })
            }
            composable("all_activities") {
                AllActivitiesScreen(
                    onBackClick = { navController.popBackStack() },
                    onActivityClick = { activityId ->
                        when (activityId) {
                            "ai_conversation" -> navController.navigate(Screen.AIChat.route)
                            "speaking_practice" -> navController.navigate(Screen.Speaking.route)
                            "vocabulary" -> navController.navigate("vocabulary")
                            "grammar_school" -> navController.navigate("grammar")
                            "english_diary" -> navController.navigate("diary")
                            "story_mode" -> navController.navigate("story")
                            "my_progress" -> navController.navigate("progress")
                        }
                    }
                )
            }
        }
    }
}
