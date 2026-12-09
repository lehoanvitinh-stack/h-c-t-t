package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface StudyDao {

    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun observeProfile(): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profile WHERE id = 1")
    suspend fun getProfileOnce(): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: UserProfileEntity)

    @Query("SELECT * FROM daily_study_logs ORDER BY dateKey DESC")
    fun observeDailyLogs(): Flow<List<DailyStudyLogEntity>>

    @Query("SELECT * FROM daily_study_logs WHERE dateKey = :dateKey")
    suspend fun getDailyLog(dateKey: String): DailyStudyLogEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyLog(log: DailyStudyLogEntity)

    @Query("SELECT * FROM custom_flashcards ORDER BY createdAtMillis DESC")
    fun observeCustomFlashcards(): Flow<List<UserFlashcardEntity>>

    @Query("SELECT * FROM custom_flashcards WHERE id = :id")
    suspend fun getCustomFlashcard(id: Long): UserFlashcardEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCustomFlashcard(card: UserFlashcardEntity)

    @Query("DELETE FROM custom_flashcards WHERE id = :id")
    suspend fun deleteCustomFlashcard(id: Long)

    @Query("SELECT * FROM card_progress")
    fun observeCardProgress(): Flow<List<FlashcardMasteryEntity>>

    @Query("SELECT * FROM card_progress WHERE cardKey = :cardKey")
    suspend fun getCardProgress(cardKey: String): FlashcardMasteryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCardProgress(progress: FlashcardMasteryEntity)

    // --- Online-synced curriculum cache ---

    @Query("SELECT * FROM cached_topics ORDER BY createdAtMillis DESC")
    fun observeCachedTopics(): Flow<List<CachedTopicEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCachedTopics(topics: List<CachedTopicEntity>)

    @Query("SELECT * FROM cached_flashcards ORDER BY createdAtMillis DESC")
    fun observeCachedFlashcards(): Flow<List<CachedFlashcardEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCachedFlashcards(cards: List<CachedFlashcardEntity>)

    @Query("SELECT * FROM cached_exercises ORDER BY createdAtMillis DESC")
    fun observeCachedExercises(): Flow<List<CachedExerciseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCachedExercises(exercises: List<CachedExerciseEntity>)

    @Query("SELECT fingerprint FROM cached_topics WHERE fingerprint != ''")
    suspend fun getCachedTopicFingerprints(): List<String>

    @Query("SELECT * FROM cached_topics")
    suspend fun getAllCachedTopicsOnce(): List<CachedTopicEntity>

    @Query("SELECT fingerprint FROM cached_flashcards WHERE fingerprint != ''")
    suspend fun getCachedFlashcardFingerprints(): List<String>

    @Query("SELECT * FROM cached_flashcards")
    suspend fun getAllCachedFlashcardsOnce(): List<CachedFlashcardEntity>

    @Query("SELECT fingerprint FROM cached_exercises WHERE fingerprint != ''")
    suspend fun getCachedExerciseFingerprints(): List<String>

    @Query("SELECT * FROM cached_exercises")
    suspend fun getAllCachedExercisesOnce(): List<CachedExerciseEntity>

    @Query("SELECT question FROM cached_exercises WHERE grade = :grade ORDER BY createdAtMillis DESC LIMIT 20")
    suspend fun getRecentQuestionsForGrade(grade: Int): List<String>

    @Query("SELECT title FROM cached_topics WHERE grade = :grade ORDER BY createdAtMillis DESC LIMIT 15")
    suspend fun getRecentTopicTitlesForGrade(grade: Int): List<String>

    @Query("SELECT * FROM exam_attempts ORDER BY completedAtMillis DESC")
    fun observeExamAttempts(): Flow<List<ExamAttemptEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExamAttempt(attempt: ExamAttemptEntity)
}
