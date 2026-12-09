package com.example.data

import com.example.data.local.CachedExerciseEntity
import com.example.data.local.CachedFlashcardEntity
import com.example.data.local.CachedTopicEntity
import com.example.data.local.DailyStudyLogEntity
import com.example.data.local.FlashcardMasteryEntity
import com.example.data.local.StudyDao
import com.example.data.local.UserFlashcardEntity
import com.example.data.local.UserProfileEntity
import com.example.model.CurriculumFlashcard
import com.example.model.DailyStudyLog
import com.example.model.ExerciseQuestion
import com.example.model.FlashcardMastery
import com.example.model.KnowledgeTopic
import com.example.model.Subject
import com.example.model.UserFlashcard
import com.example.model.UserProfile
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class StudyProgressRepository(private val dao: StudyDao) {

    fun observeUserProfile(): Flow<UserProfile?> =
        dao.observeProfile().map { it?.toDomain() }

    fun observeDailyLogs(): Flow<List<DailyStudyLog>> =
        dao.observeDailyLogs().map { list -> list.map { it.toDomain() } }

    fun observeCustomFlashcards(): Flow<List<UserFlashcard>> =
        dao.observeCustomFlashcards().map { list -> list.map { it.toDomain() } }

    fun observeCardProgress(): Flow<List<FlashcardMastery>> =
        dao.observeCardProgress().map { list -> list.map { it.toDomain() } }

    fun observeCachedTopics(): Flow<List<KnowledgeTopic>> =
        dao.observeCachedTopics().map { list -> list.map { it.toDomain() } }

    fun observeCachedFlashcards(): Flow<List<CurriculumFlashcard>> =
        dao.observeCachedFlashcards().map { list -> list.map { it.toDomain() } }

    fun observeCachedExercises(): Flow<List<ExerciseQuestion>> =
        dao.observeCachedExercises().map { list -> list.map { it.toDomain() } }

    suspend fun getProfileEntityOnce(): UserProfileEntity? = dao.getProfileOnce()

    suspend fun ensureUserProfile(): Result<Unit> = try {
        if (dao.getProfileOnce() == null) {
            dao.upsertProfile(UserProfileEntity())
        }
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun updateProfileSettings(
        displayName: String,
        gradeLevel: Int,
        dailyGoalExercises: Int,
    ): Result<Unit> = try {
        val current = dao.getProfileOnce() ?: UserProfileEntity()
        val safeName = displayName.trim().ifBlank { "Học sinh" }.take(60)
        dao.upsertProfile(
            current.copy(
                displayName = safeName,
                gradeLevel = gradeLevel.coerceIn(1, 12),
                dailyGoalExercises = dailyGoalExercises.coerceIn(1, 30),
            )
        )
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun recordExerciseSession(
        dateKey: String,
        subject: Subject?,
        correctCount: Int,
        totalCount: Int,
        minutesSpent: Int,
    ): Result<Unit> = try {
        val existing = dao.getDailyLog(dateKey)
        val wasActiveToday = existing != null &&
            (existing.exercisesCompleted > 0 || existing.flashcardsReviewed > 0)

        val safeCorrect = correctCount.coerceIn(0, 100)
        val safeTotal = totalCount.coerceIn(0, 100)
        val safeMinutes = minutesSpent.coerceIn(1, 120)

        val base = existing ?: DailyStudyLogEntity(dateKey = dateKey)
        val updated = incrementSubjectCount(
            base.copy(
                exercisesCompleted = base.exercisesCompleted + 1,
                correctAnswers = base.correctAnswers + safeCorrect,
                totalQuestions = base.totalQuestions + safeTotal,
                studyMinutes = (base.studyMinutes + safeMinutes).coerceAtMost(1440),
            ),
            subject = subject,
        )
        dao.upsertDailyLog(updated)
        updateProfileStatsAfterActivity(
            xpDelta = safeCorrect * 10 + 15,
            wasActiveToday = wasActiveToday,
        )
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun recordFlashcardReview(
        dateKey: String,
        cardKey: String,
        subject: Subject,
        grade: Int,
        mastered: Boolean,
        isCustom: Boolean,
    ): Result<Unit> = try {
        if (isCustom) {
            val idLong = cardKey.toLongOrNull()
            if (idLong != null) {
                val existingCard = dao.getCustomFlashcard(idLong)
                if (existingCard != null) {
                    dao.upsertCustomFlashcard(
                        existingCard.copy(
                            mastered = mastered,
                            reviewCount = existingCard.reviewCount + 1,
                        )
                    )
                }
            }
        } else {
            val existingProgress = dao.getCardProgress(cardKey)
            dao.upsertCardProgress(
                FlashcardMasteryEntity(
                    cardKey = cardKey,
                    subjectId = subject.id,
                    grade = grade.coerceIn(1, 12),
                    mastered = mastered,
                    reviewCount = (existingProgress?.reviewCount ?: 0) + 1,
                )
            )
        }

        val existingLog = dao.getDailyLog(dateKey)
        val wasActiveToday = existingLog != null &&
            (existingLog.exercisesCompleted > 0 || existingLog.flashcardsReviewed > 0)

        val base = existingLog ?: DailyStudyLogEntity(dateKey = dateKey)
        val updated = incrementSubjectCount(
            base.copy(
                flashcardsReviewed = base.flashcardsReviewed + 1,
                studyMinutes = (base.studyMinutes + 1).coerceAtMost(1440),
            ),
            subject = subject,
        )
        dao.upsertDailyLog(updated)
        updateProfileStatsAfterActivity(
            xpDelta = if (mastered) 8 else 4,
            wasActiveToday = wasActiveToday,
        )
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun addCustomFlashcard(
        subject: Subject,
        grade: Int,
        front: String,
        back: String,
        hint: String,
    ): Result<Unit> = try {
        val safeFront = front.trim().take(200)
        val safeBack = back.trim().take(400)
        val safeHint = hint.trim().take(120)
        require(safeFront.isNotEmpty() && safeBack.isNotEmpty()) {
            "Mặt trước và mặt sau không được để trống."
        }
        dao.upsertCustomFlashcard(
            UserFlashcardEntity(
                subjectId = subject.id,
                grade = grade.coerceIn(1, 12),
                front = safeFront,
                back = safeBack,
                hint = safeHint,
            )
        )
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun deleteCustomFlashcard(cardKey: String): Result<Unit> = try {
        val idLong = cardKey.toLongOrNull() ?: throw IllegalArgumentException("Mã thẻ không hợp lệ.")
        dao.deleteCustomFlashcard(idLong)
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun saveOnlineBundle(bundle: OnlineKnowledgeBundle) {
        if (bundle.topics.isNotEmpty()) {
            dao.upsertCachedTopics(bundle.topics)
        }
        if (bundle.flashcards.isNotEmpty()) {
            dao.upsertCachedFlashcards(bundle.flashcards)
        }
        if (bundle.exercises.isNotEmpty()) {
            dao.upsertCachedExercises(bundle.exercises)
        }
    }

    suspend fun markOnlineSynced(dateKey: String, grade: Int) {
        val current = dao.getProfileOnce() ?: UserProfileEntity()
        dao.upsertProfile(
            current.copy(
                lastOnlineSyncDate = dateKey,
                lastOnlineSyncGrade = grade.coerceIn(1, 12),
            )
        )
    }

    private suspend fun updateProfileStatsAfterActivity(
        xpDelta: Int,
        wasActiveToday: Boolean,
    ) {
        val current = dao.getProfileOnce() ?: UserProfileEntity()
        val newStreak = if (!wasActiveToday) {
            val yesterdayLog = dao.getDailyLog(CurriculumRepository.yesterdayDateKey())
            val activeYesterday = yesterdayLog != null &&
                (yesterdayLog.exercisesCompleted > 0 || yesterdayLog.flashcardsReviewed > 0)
            if (activeYesterday && current.currentStreak > 0) {
                current.currentStreak + 1
            } else {
                1
            }
        } else {
            current.currentStreak.coerceAtLeast(1)
        }
        dao.upsertProfile(
            current.copy(
                totalXp = current.totalXp + xpDelta,
                currentStreak = newStreak,
            )
        )
    }

    private fun incrementSubjectCount(
        log: DailyStudyLogEntity,
        subject: Subject?,
    ): DailyStudyLogEntity = when (subject) {
        Subject.MATH -> log.copy(mathCount = log.mathCount + 1)
        Subject.PHYSICS -> log.copy(physicsCount = log.physicsCount + 1)
        Subject.CHEMISTRY -> log.copy(chemistryCount = log.chemistryCount + 1)
        Subject.ENGLISH -> log.copy(englishCount = log.englishCount + 1)
        Subject.LITERATURE -> log.copy(literatureCount = log.literatureCount + 1)
        Subject.HISTORY -> log.copy(historyCount = log.historyCount + 1)
        Subject.GEOGRAPHY -> log.copy(geographyCount = log.geographyCount + 1)
        null -> log
    }
}
