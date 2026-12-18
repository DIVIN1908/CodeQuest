package com.example.codequest.ui.navigation

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Tracks : Screen("tracks")
    object TrackDetail : Screen("track_detail/{trackId}") {
        fun createRoute(trackId: String) = "track_detail/$trackId"
    }
    object LessonDetail : Screen("lesson_detail/{lessonId}") {
        fun createRoute(lessonId: String) = "lesson_detail/$lessonId"
    }
    object GameMode : Screen("game_mode/{modeType}?trackId={trackId}") {
        fun createRoute(modeType: String, trackId: String? = null): String {
            return if (trackId != null) "game_mode/$modeType?trackId=$trackId" else "game_mode/$modeType"
        }
    }
    object Playground : Screen("playground")
    object Profile : Screen("profile")
    object Leaderboard : Screen("leaderboard")
    object Achievements : Screen("achievements")
    object PersonalizedRevision : Screen("personalized_revision")
    object AdminDashboard : Screen("admin_dashboard")
}
