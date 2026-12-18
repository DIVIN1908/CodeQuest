package com.example.codequest.data.local.dao

import androidx.room.*
import com.example.codequest.data.local.entity.*
import kotlinx.coroutines.flow.Flow

@Dao
interface CodeQuestDao {

    @Query("SELECT * FROM user_profile WHERE uid = :uid LIMIT 1")
    fun getUserProfileFlow(uid: String = "local_user"): Flow<UserEntity?>

    @Query("SELECT * FROM user_profile WHERE uid = :uid LIMIT 1")
    suspend fun getUserProfile(uid: String = "local_user"): UserEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateUser(user: UserEntity)

    @Query("SELECT * FROM topics WHERE trackId = :trackId ORDER BY orderIndex ASC")
    fun getTopicsForTrackFlow(trackId: String): Flow<List<TopicEntity>>

    @Query("SELECT * FROM topics WHERE trackId = :trackId ORDER BY orderIndex ASC")
    suspend fun getTopicsForTrack(trackId: String): List<TopicEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTopics(topics: List<TopicEntity>)

    @Query("UPDATE topics SET isCompleted = :completed WHERE id = :topicId")
    suspend fun updateTopicCompletion(topicId: String, completed: Boolean)

    @Query("SELECT * FROM lessons WHERE topicId = :topicId ORDER BY orderIndex ASC")
    fun getLessonsForTopicFlow(topicId: String): Flow<List<LessonEntity>>

    @Query("SELECT * FROM lessons WHERE id = :lessonId LIMIT 1")
    suspend fun getLessonById(lessonId: String): LessonEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLessons(lessons: List<LessonEntity>)

    @Query("UPDATE lessons SET isCompleted = :completed WHERE id = :lessonId")
    suspend fun updateLessonCompletion(lessonId: String, completed: Boolean)

    @Query("SELECT * FROM questions WHERE modeType = :modeType")
    suspend fun getQuestionsByMode(modeType: String): List<QuestionEntity>

    @Query("SELECT * FROM questions WHERE trackId = :trackId AND modeType = :modeType")
    suspend fun getQuestionsByTrackAndMode(trackId: String, modeType: String): List<QuestionEntity>

    @Query("SELECT * FROM questions WHERE id = :questionId LIMIT 1")
    suspend fun getQuestionById(questionId: String): QuestionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestions(questions: List<QuestionEntity>)

    @Query("SELECT * FROM achievements ORDER BY requiredXpOrAction ASC")
    fun getAchievementsFlow(): Flow<List<AchievementEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAchievements(achievements: List<AchievementEntity>)

    @Query("UPDATE achievements SET isUnlocked = 1, unlockedAt = :unlockedAt WHERE id = :id")
    suspend fun unlockAchievement(id: String, unlockedAt: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserProgress(progress: UserProgressEntity)

    @Query("SELECT * FROM user_progress")
    suspend fun getAllUserProgress(): List<UserProgressEntity>
}
