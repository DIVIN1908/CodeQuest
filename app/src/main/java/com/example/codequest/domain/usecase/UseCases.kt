package com.example.codequest.domain.usecase

import com.example.codequest.domain.model.*
import com.example.codequest.domain.repository.CodeQuestRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

class GetTracksUseCase(private val repository: CodeQuestRepository) {
    operator fun invoke(): Flow<List<Pair<LanguageTrack, Int>>> {
        val trackFlows = LanguageTrack.entries.map { track ->
            repository.getTopicsForTrack(track.id).map { topics ->
                val completed = topics.count { it.isCompleted }
                val percent = if (topics.isNotEmpty()) (completed * 100) / topics.size else 0
                track to percent
            }
        }
        return combine(trackFlows) { array -> array.toList() }
    }
}

class GetTopicLessonsUseCase(private val repository: CodeQuestRepository) {
    fun getTopics(trackId: String): Flow<List<Topic>> = repository.getTopicsForTrack(trackId)
    fun getLessons(topicId: String): Flow<List<Lesson>> = repository.getLessonsForTopic(topicId)
    suspend fun getLesson(lessonId: String): Lesson? = repository.getLessonById(lessonId)
    suspend fun completeLesson(lessonId: String, topicId: String) = repository.completeLesson(lessonId, topicId)
}

class GetGameChallengeUseCase(private val repository: CodeQuestRepository) {
    suspend operator fun invoke(modeType: GameModeType, trackId: String? = null): List<ChallengeQuestion> {
        return repository.getQuestionsForMode(modeType, trackId)
    }
}

class EvaluateSubmissionUseCase(private val repository: CodeQuestRepository) {
    suspend fun recordResult(
        question: ChallengeQuestion,
        isCorrect: Boolean,
        responseTimeMs: Long
    ): Int {
        val xpReward = if (isCorrect) {
            (question.modeType.baseRewardXp * question.difficulty.multiplier).toInt()
        } else {
            0
        }
        repository.recordQuestionResult(question.id, isCorrect, responseTimeMs, xpReward)
        return xpReward
    }
}

class ExecuteCodePlaygroundUseCase(private val repository: CodeQuestRepository) {
    suspend operator fun invoke(
        language: String,
        sourceCode: String,
        stdin: String = ""
    ): CodeExecutionResult {
        return repository.executeCodePlayground(language, sourceCode, stdin)
    }
}

class AdminContentUseCase(private val repository: CodeQuestRepository) {
    suspend fun saveTopic(topic: Topic) = repository.addOrUpdateTopic(topic)
    suspend fun saveLesson(lesson: Lesson) = repository.addOrUpdateLesson(lesson)
    suspend fun saveQuestion(question: ChallengeQuestion) = repository.addOrUpdateQuestion(question)
}
