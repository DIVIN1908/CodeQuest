package com.example.codequest.data.repository

import com.example.codequest.data.local.dao.CodeQuestDao
import com.example.codequest.data.local.entity.*
import com.example.codequest.data.remote.api.CompilerApi
import com.example.codequest.domain.model.*
import com.example.codequest.domain.repository.CodeQuestRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class CodeQuestRepositoryImpl(
    private val dao: CodeQuestDao,
    private val compilerApi: CompilerApi? = null
) : CodeQuestRepository {

    private val json = Json { ignoreUnknownKeys = true }

    override fun getUserProfile(): Flow<UserProfile?> {
        return dao.getUserProfileFlow().map { entity ->
            entity?.toDomain() ?: UserProfile()
        }
    }

    override suspend fun updateUserProfile(userProfile: UserProfile) {
        dao.insertOrUpdateUser(userProfile.toEntity())
    }

    override suspend fun addXpAndCoins(xp: Int, coins: Int) {
        val current = dao.getUserProfile() ?: UserEntity()
        val newXp = current.totalXp + xp
        val newCoins = current.coins + coins
        val newLevel = (newXp / 100) + 1
        dao.insertOrUpdateUser(
            current.copy(
                totalXp = newXp,
                coins = newCoins,
                level = newLevel
            )
        )
    }

    override fun getTopicsForTrack(trackId: String): Flow<List<Topic>> {
        return dao.getTopicsForTrackFlow(trackId).map { list ->
            list.map { it.toDomain() }
        }
    }

    override fun getLessonsForTopic(topicId: String): Flow<List<Lesson>> {
        return dao.getLessonsForTopicFlow(topicId).map { list ->
            list.map { it.toDomain() }
        }
    }

    override suspend fun getLessonById(lessonId: String): Lesson? {
        return dao.getLessonById(lessonId)?.toDomain()
    }

    override suspend fun completeLesson(lessonId: String, topicId: String) {
        dao.updateLessonCompletion(lessonId, true)
        // If all lessons in topic are done, mark topic complete
        addXpAndCoins(20, 10)
    }

    override suspend fun getQuestionsForMode(modeType: GameModeType, trackId: String?): List<ChallengeQuestion> {
        val entities = if (trackId != null) {
            dao.getQuestionsByTrackAndMode(trackId, modeType.id)
        } else {
            dao.getQuestionsByMode(modeType.id)
        }
        return entities.map { it.toDomain() }
    }

    override suspend fun getQuestionById(questionId: String): ChallengeQuestion? {
        return dao.getQuestionById(questionId)?.toDomain()
    }

    override suspend fun recordQuestionResult(
        questionId: String,
        isCorrect: Boolean,
        responseTimeMs: Long,
        xpEarned: Int
    ) {
        dao.insertUserProgress(
            UserProgressEntity(
                id = "prog_${System.currentTimeMillis()}",
                questionId = questionId,
                isCorrect = isCorrect,
                responseTimeMs = responseTimeMs
            )
        )
        if (isCorrect && xpEarned > 0) {
            addXpAndCoins(xpEarned, xpEarned / 2)
        }
    }

    override fun getAchievements(): Flow<List<Achievement>> {
        return dao.getAchievementsFlow().map { list ->
            list.map { it.toDomain() }
        }
    }

    override suspend fun getLeaderboard(): List<LeaderboardEntry> {
        val currentUser = dao.getUserProfile() ?: UserEntity()
        return listOf(
            LeaderboardEntry(1, "ByteKnight", 1450, 15),
            LeaderboardEntry(2, "CodeWizard", 1120, 12),
            LeaderboardEntry(3, currentUser.displayName, currentUser.totalXp, currentUser.level, true),
            LeaderboardEntry(4, "DevNinja", 210, 2),
            LeaderboardEntry(5, "AlgoRhythm", 180, 2)
        ).sortedByDescending { it.xp }.mapIndexed { idx, entry -> entry.copy(rank = idx + 1) }
    }

    override suspend fun getUserAnalytics(): UserAnalytics {
        val progressList = dao.getAllUserProgress()
        val total = progressList.size
        val correct = progressList.count { it.isCorrect }
        val accuracy = if (total > 0) (correct.toFloat() / total) * 100f else 85f
        val avgTime = if (total > 0) progressList.map { it.responseTimeMs }.average().toFloat() / 1000f else 4.2f

        return UserAnalytics(
            totalAnswered = total,
            correctAnswers = correct,
            accuracyPercentage = accuracy,
            avgResponseTimeSeconds = avgTime,
            strongConcepts = listOf("Syntax & Output", "Loops & Variables"),
            weakConcepts = listOf("Pointers & Memory", "Recursion", "Complex SQL Joins")
        )
    }

    override suspend fun executeCodePlayground(
        language: String,
        sourceCode: String,
        stdin: String
    ): CodeExecutionResult {
        if (compilerApi == null) {
            return CodeExecutionResult(
                stdout = "Sandboxed Compiler API is unconfigured.\nSet up server endpoint in AppConfig or API settings to run live code remotely.",
                stderr = "",
                exitCode = 0,
                executionTimeMs = 0,
                isSuccess = false,
                isSandboxConfigured = false
            )
        }
        return try {
            val response = compilerApi.executeCode(CodeSubmissionRequest(language, sourceCode, stdin))
            if (response.isSuccessful && response.body() != null) {
                response.body()!!
            } else {
                CodeExecutionResult(
                    stdout = "",
                    stderr = "Sandbox Server Error: ${response.code()} ${response.message()}",
                    exitCode = 1,
                    executionTimeMs = 0,
                    isSuccess = false,
                    isSandboxConfigured = true
                )
            }
        } catch (e: Exception) {
            CodeExecutionResult(
                stdout = "",
                stderr = "Network error connecting to compiler sandbox: ${e.localizedMessage}",
                exitCode = 1,
                executionTimeMs = 0,
                isSuccess = false,
                isSandboxConfigured = true
            )
        }
    }

    override suspend fun addOrUpdateTopic(topic: Topic) {
        dao.insertTopics(listOf(topic.toEntity()))
    }

    override suspend fun addOrUpdateLesson(lesson: Lesson) {
        dao.insertLessons(listOf(lesson.toEntity()))
    }

    override suspend fun addOrUpdateQuestion(question: ChallengeQuestion) {
        dao.insertQuestions(listOf(question.toEntity(json)))
    }

    // Mappers
    private fun UserEntity.toDomain() = UserProfile(
        uid = uid,
        displayName = displayName,
        avatarUrl = avatarUrl,
        totalXp = totalXp,
        coins = coins,
        level = level,
        dailyStreak = dailyStreak,
        lastActiveDate = lastActiveDate,
        activeTrackId = activeTrackId
    )

    private fun UserProfile.toEntity() = UserEntity(
        uid = uid,
        displayName = displayName,
        avatarUrl = avatarUrl,
        totalXp = totalXp,
        coins = coins,
        level = level,
        dailyStreak = dailyStreak,
        lastActiveDate = lastActiveDate,
        activeTrackId = activeTrackId
    )

    private fun TopicEntity.toDomain() = Topic(
        id = id,
        trackId = trackId,
        title = title,
        description = description,
        orderIndex = orderIndex,
        difficulty = parseDifficulty(difficulty),
        isCompleted = isCompleted
    )

    private fun Topic.toEntity() = TopicEntity(
        id = id,
        trackId = trackId,
        title = title,
        description = description,
        orderIndex = orderIndex,
        difficulty = difficulty.name,
        isCompleted = isCompleted
    )

    private fun LessonEntity.toDomain() = Lesson(
        id = id,
        topicId = topicId,
        title = title,
        explanation = explanation,
        codeExample = codeExample,
        realWorldExample = realWorldExample,
        summary = summary,
        orderIndex = orderIndex,
        isCompleted = isCompleted
    )

    private fun Lesson.toEntity() = LessonEntity(
        id = id,
        topicId = topicId,
        title = title,
        explanation = explanation,
        codeExample = codeExample,
        realWorldExample = realWorldExample,
        summary = summary,
        orderIndex = orderIndex,
        isCompleted = isCompleted
    )

    private fun QuestionEntity.toDomain(): ChallengeQuestion {
        val optionsList = try { json.decodeFromString<List<String>>(optionsJson) } catch (_: Exception) { emptyList() }
        val scrambled = try { json.decodeFromString<List<String>>(scrambledLinesJson) } catch (_: Exception) { emptyList() }
        val lineOrder = try { json.decodeFromString<List<Int>>(correctLineOrderJson) } catch (_: Exception) { emptyList() }
        val blanks = try { json.decodeFromString<List<String>>(missingCodeBlanksJson) } catch (_: Exception) { emptyList() }

        return ChallengeQuestion(
            id = id,
            topicId = topicId,
            trackId = trackId,
            modeType = parseGameMode(modeType),
            difficulty = parseDifficulty(difficulty),
            title = title,
            codeSnippet = codeSnippet,
            options = optionsList,
            correctAnswerIndex = correctAnswerIndex,
            correctCodeSolution = correctCodeSolution,
            scrambledLines = scrambled,
            correctLineOrder = lineOrder,
            missingCodeBlanks = blanks,
            bugLineNumber = bugLineNumber,
            hint = hint,
            explanation = explanation
        )
    }

    private fun ChallengeQuestion.toEntity(json: Json): QuestionEntity {
        return QuestionEntity(
            id = id,
            topicId = topicId,
            trackId = trackId,
            modeType = modeType.id,
            difficulty = difficulty.name,
            title = title,
            codeSnippet = codeSnippet,
            optionsJson = json.encodeToString(options),
            correctAnswerIndex = correctAnswerIndex,
            correctCodeSolution = correctCodeSolution,
            scrambledLinesJson = json.encodeToString(scrambledLines),
            correctLineOrderJson = json.encodeToString(correctLineOrder),
            missingCodeBlanksJson = json.encodeToString(missingCodeBlanks),
            bugLineNumber = bugLineNumber,
            hint = hint,
            explanation = explanation
        )
    }

    private fun AchievementEntity.toDomain() = Achievement(
        id = id,
        title = title,
        description = description,
        iconSymbol = iconSymbol,
        requiredXpOrAction = requiredXpOrAction,
        isUnlocked = isUnlocked,
        unlockedAt = unlockedAt
    )

    private fun parseDifficulty(value: String): DifficultyLevel {
        return try { DifficultyLevel.valueOf(value) } catch (_: Exception) { DifficultyLevel.BEGINNER }
    }

    private fun parseGameMode(value: String): GameModeType {
        return GameModeType.entries.firstOrNull { it.id == value } ?: GameModeType.PREDICT_OUTPUT
    }
}
