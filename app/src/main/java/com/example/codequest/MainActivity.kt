package com.example.codequest

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.codequest.data.local.database.AppDatabase
import com.example.codequest.data.local.seed.InitialDataSeeder
import com.example.codequest.data.repository.CodeQuestRepositoryImpl
import com.example.codequest.domain.usecase.*
import com.example.codequest.ui.navigation.AppNavigation
import com.example.codequest.ui.theme.CodeQuestTheme
import com.example.codequest.ui.viewmodel.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val db = AppDatabase.getInstance(applicationContext)
        val dao = db.codeQuestDao()
        val repository = CodeQuestRepositoryImpl(dao = dao, compilerApi = null)

        val getTracksUseCase = GetTracksUseCase(repository)
        val getTopicLessonsUseCase = GetTopicLessonsUseCase(repository)
        val getGameChallengeUseCase = GetGameChallengeUseCase(repository)
        val evaluateSubmissionUseCase = EvaluateSubmissionUseCase(repository)
        val executeCodePlaygroundUseCase = ExecuteCodePlaygroundUseCase(repository)
        val adminContentUseCase = AdminContentUseCase(repository)

        setContent {
            CodeQuestTheme(dynamicColor = false) {
                LaunchedEffect(Unit) {
                    InitialDataSeeder.seedIfEmpty(dao)
                }

                val homeViewModel = remember { HomeViewModel(getTracksUseCase, repository) }
                val tracksViewModel = remember { TracksViewModel(getTracksUseCase, getTopicLessonsUseCase) }
                val lessonViewModel = remember { LessonViewModel(getTopicLessonsUseCase) }
                val gameViewModel = remember { GameViewModel(getGameChallengeUseCase, evaluateSubmissionUseCase) }
                val playgroundViewModel = remember { PlaygroundViewModel(executeCodePlaygroundUseCase) }
                val gamificationViewModel = remember { GamificationViewModel(repository) }
                val analyticsViewModel = remember { AnalyticsViewModel(repository) }
                val adminViewModel = remember { AdminContentViewModel(adminContentUseCase) }

                AppNavigation(
                    homeViewModel = homeViewModel,
                    tracksViewModel = tracksViewModel,
                    lessonViewModel = lessonViewModel,
                    gameViewModel = gameViewModel,
                    playgroundViewModel = playgroundViewModel,
                    gamificationViewModel = gamificationViewModel,
                    analyticsViewModel = analyticsViewModel,
                    adminViewModel = adminViewModel
                )
            }
        }
    }
}
