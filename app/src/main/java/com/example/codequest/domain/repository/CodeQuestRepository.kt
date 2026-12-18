package com.example.codequest.domain.repository

import com.example.codequest.domain.model.*
import kotlinx.coroutines.flow.Flow

interface CodeQuestRepository {
    fun getUserProfile(): Flow<UserProfile?>
    suspend fun updateUserProfile(userProfile: UserProfile)
    suspend fun addXpAndCoins(xp: Int, coins: Int)

    fun getTopicsForTrack(trackId: String): Flow<List<Topic>>
    fun getLessonsForTopic(topicId: String): Flow<List<Lesson>>
    suspend fun getLessonById(lessonId: String): Lesson?
    suspend fun completeLesson(lessonId: String, topicId: String)

    suspend fun getQuestionsForMode(modeType: GameModeType, trackId: String? = null): List<ChallengeQuestion>
    suspend fun getQuestionById(questionId: String): ChallengeQuestion?
    suspend fun recordQuestionResult(questionId: String, isCorrect: Boolean, responseTimeMs: Long, xpEarned: Int)

    fun getAchievements(): Flow<List<Achievement>>
    suspend fun getLeaderboard(): List<LeaderboardEntry>
    suspend fun getUserAnalytics(): UserAnalytics

    suspend fun executeCodePlayground(language: String, sourceCode: String, stdin: String): CodeExecutionResult

    // Admin CMS capabilities
    suspend fun addOrUpdateTopic(topic: Topic)
    suspend fun addOrUpdateLesson(lesson: Lesson)
    suspend fun addOrUpdateQuestion(question: ChallengeQuestion)
}
