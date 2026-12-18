package com.example.codequest.domain.model

import kotlinx.serialization.Serializable

enum class LanguageTrack(
    val id: String,
    val displayName: String,
    val iconTag: String,
    val colorHex: Long,
    val description: String
) {
    PYTHON("python", "Python", "Py", 0xFF3776AB, "Dynamic, readable, ideal for beginners and AI."),
    KOTLIN("kotlin", "Kotlin", "Kt", 0xFF7F52FF, "Modern Android & multiplatform language."),
    JAVA("java", "Java", "Ja", 0xFFED8B00, "Enterprise staple, robust OOP foundations."),
    C("c", "C", "C", 0xFFA8B9CC, "Low-level power, memory & hardware mastery."),
    CPP("cpp", "C++", "C+", 0xFF00599C, "High-performance systems & game engine dev."),
    GO("go", "Go", "Go", 0xFF00ADD8, "Fast, concurrent, cloud-native backend engine."),
    JAVASCRIPT("js", "JavaScript", "JS", 0xFFF7DF1E, "The language of web & frontend applications."),
    SQL("sql", "SQL", "SQL", 0xFF4479A1, "Relational database queries & data manipulation.")
}

enum class GameModeType(
    val id: String,
    val title: String,
    val description: String,
    val baseRewardXp: Int,
    val iconSymbol: String
) {
    PREDICT_OUTPUT("predict_output", "Predict Output", "Analyze code snippets & guess output.", 30, "👁"),
    DEBUGGING("debugging", "Debug Challenge", "Identify syntax, logic & runtime errors.", 40, "🐛"),
    CODE_PUZZLE("code_puzzle", "Code Puzzle", "Reorder scrambled code lines into valid logic.", 35, "🧩"),
    FILL_MISSING("fill_missing", "Fill Missing Code", "Complete code blanks with correct syntax.", 30, "✏"),
    FIND_BUG("find_bug", "Find The Bug", "Spot broken conditions or buggy variable usage.", 35, "🔍"),
    CONCEPT_BATTLE("concept_battle", "Concept Battle", "Speed-based timed concept quiz against clock.", 50, "⚡"),
    DAILY_MISSION("daily_mission", "Daily Mission", "Daily set of challenges for streak rewards.", 60, "🎯")
}

enum class DifficultyLevel(val label: String, val multiplier: Float) {
    BEGINNER("Beginner", 1.0f),
    INTERMEDIATE("Intermediate", 1.5f),
    ADVANCED("Advanced", 2.0f)
}

data class Topic(
    val id: String,
    val trackId: String,
    val title: String,
    val description: String,
    val orderIndex: Int,
    val difficulty: DifficultyLevel,
    val isCompleted: Boolean = false
)

data class Lesson(
    val id: String,
    val topicId: String,
    val title: String,
    val explanation: String,
    val codeExample: String,
    val realWorldExample: String,
    val summary: String,
    val orderIndex: Int,
    val isCompleted: Boolean = false
)

data class ChallengeQuestion(
    val id: String,
    val topicId: String,
    val trackId: String,
    val modeType: GameModeType,
    val difficulty: DifficultyLevel,
    val title: String,
    val codeSnippet: String,
    val options: List<String> = emptyList(),
    val correctAnswerIndex: Int = -1,
    val correctCodeSolution: String = "",
    val scrambledLines: List<String> = emptyList(),
    val correctLineOrder: List<Int> = emptyList(),
    val missingCodeBlanks: List<String> = emptyList(),
    val bugLineNumber: Int = -1,
    val hint: String,
    val explanation: String
)

data class UserProfile(
    val uid: String = "user_default",
    val displayName: String = "Code Adventurer",
    val avatarUrl: String = "",
    val totalXp: Int = 240,
    val coins: Int = 150,
    val level: Int = 3,
    val dailyStreak: Int = 4,
    val lastActiveDate: String = "",
    val activeTrackId: String = "python"
)

data class Achievement(
    val id: String,
    val title: String,
    val description: String,
    val iconSymbol: String,
    val requiredXpOrAction: Int,
    val isUnlocked: Boolean,
    val unlockedAt: String? = null
)

data class LeaderboardEntry(
    val rank: Int,
    val username: String,
    val xp: Int,
    val level: Int,
    val isCurrentUser: Boolean = false
)

data class UserAnalytics(
    val totalAnswered: Int,
    val correctAnswers: Int,
    val accuracyPercentage: Float,
    val avgResponseTimeSeconds: Float,
    val strongConcepts: List<String>,
    val weakConcepts: List<String>
)

@Serializable
data class CodeSubmissionRequest(
    val language: String,
    val sourceCode: String,
    val stdin: String = ""
)

@Serializable
data class CodeExecutionResult(
    val stdout: String,
    val stderr: String,
    val exitCode: Int,
    val executionTimeMs: Long,
    val isSuccess: Boolean,
    val isSandboxConfigured: Boolean
)
