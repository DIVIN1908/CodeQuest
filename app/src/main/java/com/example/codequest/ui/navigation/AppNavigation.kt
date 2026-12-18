package com.example.codequest.ui.navigation

import androidx.compose.animation.*
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.*
import com.example.codequest.domain.model.GameModeType
import com.example.codequest.domain.model.LanguageTrack
import com.example.codequest.ui.components.DarkCanvas
import com.example.codequest.ui.components.PrimaryPurple
import com.example.codequest.ui.components.SurfaceCard
import com.example.codequest.ui.components.TopHeaderBar
import com.example.codequest.ui.screens.*
import com.example.codequest.ui.viewmodel.*

private enum class BottomTab(val route: String, val label: String, val icon: String) {
    HOME(Screen.Home.route, "Home", "🏠"),
    TRACKS(Screen.Tracks.route, "Tracks", "🗺️"),
    PLAYGROUND(Screen.Playground.route, "Playground", "💻"),
    PROFILE(Screen.Profile.route, "Profile", "👤")
}

@Composable
fun AppNavigation(
    homeViewModel: HomeViewModel,
    tracksViewModel: TracksViewModel,
    lessonViewModel: LessonViewModel,
    gameViewModel: GameViewModel,
    playgroundViewModel: PlaygroundViewModel,
    gamificationViewModel: GamificationViewModel,
    analyticsViewModel: AnalyticsViewModel,
    adminViewModel: AdminContentViewModel
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val userProfile by homeViewModel.userProfile.collectAsState()
    val tracksProgress by homeViewModel.tracksProgress.collectAsState()

    val showBottomBar = currentRoute in BottomTab.entries.map { it.route }

    Scaffold(
        containerColor = DarkCanvas,
        topBar = {
            if (showBottomBar) {
                TopHeaderBar(
                    user = userProfile,
                    onProfileClick = { navController.navigate(Screen.Profile.route) },
                    onAdminClick = { navController.navigate(Screen.AdminDashboard.route) }
                )
            }
        },
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = SurfaceCard,
                    tonalElevation = 8.dp
                ) {
                    BottomTab.entries.forEach { tab ->
                        val isSelected = currentRoute == tab.route
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Text(tab.icon, fontSize = 20.sp) },
                            label = { Text(tab.label, fontSize = 12.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = PrimaryPurple,
                                selectedTextColor = PrimaryPurple,
                                indicatorColor = PrimaryPurple.copy(alpha = 0.2f)
                            )
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(padding)
        ) {
            composable(Screen.Home.route) {
                HomeScreen(
                    user = userProfile,
                    tracks = tracksProgress,
                    onNavigateTrack = { trackId ->
                        tracksViewModel.selectTrack(LanguageTrack.entries.first { it.id == trackId })
                        navController.navigate(Screen.Tracks.route)
                    },
                    onNavigateGameMode = { mode ->
                        gameViewModel.loadGameMode(mode)
                        navController.navigate(Screen.GameMode.createRoute(mode.id))
                    },
                    onNavigatePlayground = { navController.navigate(Screen.Playground.route) },
                    onNavigateRevision = { navController.navigate(Screen.PersonalizedRevision.route) },
                    onNavigateLeaderboard = { navController.navigate(Screen.Leaderboard.route) },
                    onNavigateAchievements = { navController.navigate(Screen.Achievements.route) }
                )
            }

            composable(Screen.Tracks.route) {
                val selectedTrack by tracksViewModel.selectedTrack.collectAsState()
                val topics by tracksViewModel.topicsForSelectedTrack.collectAsState()

                TracksScreen(
                    tracks = tracksProgress,
                    selectedTrack = selectedTrack,
                    topics = topics,
                    onSelectTrack = { tracksViewModel.selectTrack(it) },
                    onLessonClick = { topicId ->
                        val lessonId = "py_l1" // Load lesson
                        lessonViewModel.loadLesson(lessonId)
                        navController.navigate(Screen.LessonDetail.createRoute(lessonId))
                    }
                )
            }

            composable(Screen.LessonDetail.route) { backStack ->
                val lessonId = backStack.arguments?.getString("lessonId") ?: ""
                LaunchedEffect(lessonId) { lessonViewModel.loadLesson(lessonId) }
                val lesson by lessonViewModel.currentLesson.collectAsState()

                LessonDetailScreen(
                    lesson = lesson,
                    onBack = { navController.popBackStack() },
                    onComplete = {
                        lessonViewModel.completeLesson()
                        navController.popBackStack()
                    }
                )
            }

            composable(Screen.GameMode.route) { backStack ->
                val modeId = backStack.arguments?.getString("modeType") ?: GameModeType.PREDICT_OUTPUT.id
                val mode = GameModeType.entries.firstOrNull { it.id == modeId } ?: GameModeType.PREDICT_OUTPUT

                val questions by gameViewModel.questions.collectAsState()
                val currentIndex by gameViewModel.currentIndex.collectAsState()
                val selectedOption by gameViewModel.selectedOption.collectAsState()
                val puzzleOrder by gameViewModel.puzzleUserOrder.collectAsState()
                val fillBlankInput by gameViewModel.fillBlankInput.collectAsState()
                val isSubmitted by gameViewModel.isSubmitted.collectAsState()
                val isCorrect by gameViewModel.isCorrect.collectAsState()
                val earnedXp by gameViewModel.earnedXp.collectAsState()
                val showHint by gameViewModel.showHint.collectAsState()
                val timeLeft by gameViewModel.timeLeftSeconds.collectAsState()

                val question = gameViewModel.currentQuestion()

                GameScreen(
                    modeType = mode,
                    question = question,
                    currentIndex = currentIndex,
                    totalQuestions = questions.size,
                    selectedOption = selectedOption,
                    puzzleUserOrder = puzzleOrder,
                    fillBlankInput = fillBlankInput,
                    isSubmitted = isSubmitted,
                    isCorrect = isCorrect,
                    earnedXp = earnedXp,
                    showHint = showHint,
                    timeLeftSeconds = timeLeft,
                    onBack = { navController.popBackStack() },
                    onSelectOption = { gameViewModel.selectOption(it) },
                    onUpdateFillBlank = { gameViewModel.updateFillBlank(it) },
                    onSetPuzzleOrder = { gameViewModel.setPuzzleOrder(it) },
                    onToggleHint = { gameViewModel.toggleHint() },
                    onSubmit = { gameViewModel.submitAnswer() },
                    onNext = {
                        if (currentIndex < questions.size - 1) {
                            gameViewModel.nextQuestion()
                        } else {
                            navController.popBackStack()
                        }
                    }
                )
            }

            composable(Screen.Playground.route) {
                val lang by playgroundViewModel.selectedLanguage.collectAsState()
                val code by playgroundViewModel.sourceCode.collectAsState()
                val stdin by playgroundViewModel.stdinInput.collectAsState()
                val result by playgroundViewModel.executionResult.collectAsState()
                val isExecuting by playgroundViewModel.isExecuting.collectAsState()

                PlaygroundScreen(
                    selectedLanguage = lang,
                    sourceCode = code,
                    stdinInput = stdin,
                    executionResult = result,
                    isExecuting = isExecuting,
                    onSelectLanguage = { playgroundViewModel.selectLanguage(it) },
                    onUpdateCode = { playgroundViewModel.updateCode(it) },
                    onUpdateStdin = { playgroundViewModel.updateStdin(it) },
                    onRunCode = { playgroundViewModel.runCode() }
                )
            }

            composable(Screen.Profile.route) {
                val profile by gamificationViewModel.userProfile.collectAsState()
                val achievements by gamificationViewModel.achievements.collectAsState()

                ProfileScreen(
                    user = profile,
                    achievements = achievements,
                    onLeaderboardClick = { navController.navigate(Screen.Leaderboard.route) }
                )
            }

            composable(Screen.Leaderboard.route) {
                val leaderboard by gamificationViewModel.leaderboard.collectAsState()
                LeaderboardScreen(
                    leaderboard = leaderboard,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.Achievements.route) {
                val profile by gamificationViewModel.userProfile.collectAsState()
                val achievements by gamificationViewModel.achievements.collectAsState()

                ProfileScreen(
                    user = profile,
                    achievements = achievements,
                    onLeaderboardClick = { navController.navigate(Screen.Leaderboard.route) }
                )
            }

            composable(Screen.PersonalizedRevision.route) {
                val analytics by analyticsViewModel.analytics.collectAsState()
                PersonalizedRevisionScreen(
                    analytics = analytics,
                    onBack = { navController.popBackStack() },
                    onStartRevision = {
                        gameViewModel.loadGameMode(GameModeType.PREDICT_OUTPUT)
                        navController.navigate(Screen.GameMode.createRoute(GameModeType.PREDICT_OUTPUT.id))
                    }
                )
            }

            composable(Screen.AdminDashboard.route) {
                val statusMessage by adminViewModel.statusMessage.collectAsState()
                AdminDashboardScreen(
                    statusMessage = statusMessage,
                    onBack = { navController.popBackStack() },
                    onCreateTopic = { trackId, title, desc, order ->
                        adminViewModel.createTopic(trackId, title, desc, order)
                    },
                    onCreateQuestion = { trackId, topicId, mode, title, snippet, options, correctIdx, hint, exp ->
                        adminViewModel.createQuestion(trackId, topicId, mode, title, snippet, options, correctIdx, hint, exp)
                    }
                )
            }
        }
    }
}
