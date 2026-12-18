package com.example.codequest.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserEntity(
    @PrimaryKey val uid: String = "local_user",
    val displayName: String = "Code Adventurer",
    val avatarUrl: String = "",
    val totalXp: Int = 240,
    val coins: Int = 150,
    val level: Int = 3,
    val dailyStreak: Int = 4,
    val lastActiveDate: String = "",
    val activeTrackId: String = "python"
)

@Entity(tableName = "topics")
data class TopicEntity(
    @PrimaryKey val id: String,
    val trackId: String,
    val title: String,
    val description: String,
    val orderIndex: Int,
    val difficulty: String,
    val isCompleted: Boolean = false
)

@Entity(tableName = "lessons")
data class LessonEntity(
    @PrimaryKey val id: String,
    val topicId: String,
    val title: String,
    val explanation: String,
    val codeExample: String,
    val realWorldExample: String,
    val summary: String,
    val orderIndex: Int,
    val isCompleted: Boolean = false
)

@Entity(tableName = "questions")
data class QuestionEntity(
    @PrimaryKey val id: String,
    val topicId: String,
    val trackId: String,
    val modeType: String,
    val difficulty: String,
    val title: String,
    val codeSnippet: String,
    val optionsJson: String = "[]",
    val correctAnswerIndex: Int = -1,
    val correctCodeSolution: String = "",
    val scrambledLinesJson: String = "[]",
    val correctLineOrderJson: String = "[]",
    val missingCodeBlanksJson: String = "[]",
    val bugLineNumber: Int = -1,
    val hint: String = "",
    val explanation: String = ""
)

@Entity(tableName = "achievements")
data class AchievementEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val iconSymbol: String,
    val requiredXpOrAction: Int,
    val isUnlocked: Boolean = false,
    val unlockedAt: String? = null
)

@Entity(tableName = "user_progress")
data class UserProgressEntity(
    @PrimaryKey val id: String,
    val userId: String = "local_user",
    val questionId: String,
    val isCorrect: Boolean,
    val responseTimeMs: Long,
    val timeStamp: Long = System.currentTimeMillis()
)
