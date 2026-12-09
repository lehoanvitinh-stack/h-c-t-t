package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.model.CurriculumFlashcard
import com.example.model.DailyStudyLog
import com.example.model.ExamAttempt
import com.example.model.ExerciseDifficulty
import com.example.model.ExerciseQuestion
import com.example.model.FlashcardMastery
import com.example.model.KnowledgeTopic
import com.example.model.QuizMode
import com.example.model.SchoolLevel
import com.example.model.Subject
import com.example.model.UserFlashcard
import com.example.model.UserProfile
import com.example.model.WebSource
import java.util.Locale

object ContentFingerprint {
    private val leadingIndexRegex = Regex("^(?:câu|bài|chủ đề)\\s*\\d+\\s*[:.)-]?\\s*", RegexOption.IGNORE_CASE)
    private val punctuationRegex = Regex("[\\p{Punct}\\s]+")

    fun forTopic(subjectId: String, title: String): String =
        "${subjectId.lowercase(Locale.US)}:${normalize(title)}"

    fun forFlashcard(subjectId: String, front: String): String =
        "${subjectId.lowercase(Locale.US)}:${normalize(front)}"

    fun forExercise(subjectId: String, question: String): String =
        "${subjectId.lowercase(Locale.US)}:${normalize(question)}"

    fun normalize(raw: String): String {
        val stripped = leadingIndexRegex.replace(raw.trim(), "")
        return punctuationRegex.replace(stripped.lowercase(Locale.ROOT), " ").trim()
    }
}

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val displayName: String = "Học sinh",
    val gradeLevel: Int = 6,
    val dailyGoalExercises: Int = 5,
    val currentStreak: Int = 0,
    val totalXp: Int = 0,
    val lastOnlineSyncDate: String = "",
    val lastOnlineSyncGrade: Int = 0,
    val autoSyncEnabled: Boolean = true,
    val syncIntervalHours: Int = 6,
    val lastOnlineSyncTimestampMillis: Long = 0L,
    val lastSyncedSubjectIndex: Int = 0,
) {
    fun toDomain() = UserProfile(
        displayName = displayName,
        gradeLevel = gradeLevel.toLong(),
        dailyGoalExercises = dailyGoalExercises.toLong(),
        currentStreak = currentStreak.toLong(),
        totalXp = totalXp.toLong(),
        autoSyncEnabled = autoSyncEnabled,
        syncIntervalHours = syncIntervalHours,
        lastOnlineSyncTimestampMillis = lastOnlineSyncTimestampMillis,
        lastSyncedSubjectIndex = lastSyncedSubjectIndex,
    )
}

@Entity(tableName = "daily_study_logs")
data class DailyStudyLogEntity(
    @PrimaryKey val dateKey: String,
    val exercisesCompleted: Int = 0,
    val correctAnswers: Int = 0,
    val totalQuestions: Int = 0,
    val flashcardsReviewed: Int = 0,
    val studyMinutes: Int = 0,
    val mathCount: Int = 0,
    val physicsCount: Int = 0,
    val chemistryCount: Int = 0,
    val englishCount: Int = 0,
    val literatureCount: Int = 0,
    val historyCount: Int = 0,
    val geographyCount: Int = 0,
) {
    fun toDomain() = DailyStudyLog(
        dateKey = dateKey,
        exercisesCompleted = exercisesCompleted.toLong(),
        correctAnswers = correctAnswers.toLong(),
        totalQuestions = totalQuestions.toLong(),
        flashcardsReviewed = flashcardsReviewed.toLong(),
        studyMinutes = studyMinutes.toLong(),
        mathCount = mathCount.toLong(),
        physicsCount = physicsCount.toLong(),
        chemistryCount = chemistryCount.toLong(),
        englishCount = englishCount.toLong(),
        literatureCount = literatureCount.toLong(),
        historyCount = historyCount.toLong(),
        geographyCount = geographyCount.toLong(),
    )
}

@Entity(tableName = "custom_flashcards")
data class UserFlashcardEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val subjectId: String,
    val grade: Int,
    val front: String,
    val back: String,
    val hint: String,
    val mastered: Boolean = false,
    val reviewCount: Int = 0,
    val createdAtMillis: Long = System.currentTimeMillis(),
) {
    fun toDomain() = UserFlashcard(
        id = id.toString(),
        subjectId = subjectId,
        grade = grade.toLong(),
        front = front,
        back = back,
        hint = hint,
        mastered = mastered,
        reviewCount = reviewCount.toLong(),
    )
}

@Entity(tableName = "card_progress")
data class FlashcardMasteryEntity(
    @PrimaryKey val cardKey: String,
    val subjectId: String,
    val grade: Int,
    val mastered: Boolean = false,
    val reviewCount: Int = 0,
) {
    fun toDomain() = FlashcardMastery(
        cardKey = cardKey,
        subjectId = subjectId,
        grade = grade.toLong(),
        mastered = mastered,
        reviewCount = reviewCount.toLong(),
    )
}

@Entity(tableName = "cached_topics")
data class CachedTopicEntity(
    @PrimaryKey val id: String,
    val subjectId: String,
    val grade: Int,
    val gradeLabel: String,
    val title: String,
    val summary: String,
    val keyPointsJoined: String,
    val example: String,
    val tip: String,
    val sourcesJoined: String = "",
    val fetchedDateKey: String,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val isAdvanced: Boolean = false,
    val sourceLabel: String = "",
    val fingerprint: String = ContentFingerprint.forTopic(subjectId, title),
) {
    fun toDomain(): KnowledgeTopic {
        val level = SchoolLevel.fromGrade(grade)
        return KnowledgeTopic(
            id = id,
            subject = Subject.fromId(subjectId),
            level = level,
            gradeLabel = gradeLabel.ifBlank { "Lớp $grade" },
            gradeRange = grade..grade,
            title = title,
            summary = summary,
            keyPoints = keyPointsJoined.split("\n").filter { it.isNotBlank() },
            example = example,
            tip = tip,
            sources = decodeWebSources(sourcesJoined),
            isAdvanced = isAdvanced,
            sourceLabel = sourceLabel,
        )
    }
}

@Entity(tableName = "cached_flashcards")
data class CachedFlashcardEntity(
    @PrimaryKey val id: String,
    val subjectId: String,
    val grade: Int,
    val front: String,
    val back: String,
    val hint: String,
    val fetchedDateKey: String,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val fingerprint: String = ContentFingerprint.forFlashcard(subjectId, front),
) {
    fun toDomain(): CurriculumFlashcard = CurriculumFlashcard(
        id = id,
        subject = Subject.fromId(subjectId),
        level = SchoolLevel.fromGrade(grade),
        grade = grade,
        front = front,
        back = back,
        hint = hint,
    )
}

@Entity(tableName = "cached_exercises")
data class CachedExerciseEntity(
    @PrimaryKey val id: String,
    val subjectId: String,
    val grade: Int,
    val question: String,
    val optionsJoined: String,
    val correctIndex: Int,
    val explanation: String,
    val sourcesJoined: String = "",
    val fetchedDateKey: String,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val difficulty: String = ExerciseDifficulty.STANDARD.id,
    val sourceLabel: String = "",
    val fingerprint: String = ContentFingerprint.forExercise(subjectId, question),
) {
    fun toDomain(): ExerciseQuestion = ExerciseQuestion(
        id = id,
        subject = Subject.fromId(subjectId),
        level = SchoolLevel.fromGrade(grade),
        grade = grade,
        question = question,
        options = optionsJoined.split("\u001F").filter { it.isNotEmpty() },
        correctIndex = correctIndex,
        explanation = explanation,
        sources = decodeWebSources(sourcesJoined),
        difficulty = ExerciseDifficulty.fromId(difficulty),
        sourceLabel = sourceLabel,
    )
}

@Entity(tableName = "exam_attempts")
data class ExamAttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val examType: String,
    val subjectId: String?,
    val grade: Int,
    val correctCount: Int,
    val totalCount: Int,
    val scoreTen: Double,
    val durationSeconds: Int,
    val completedAtMillis: Long = System.currentTimeMillis(),
) {
    fun toDomain(): ExamAttempt = ExamAttempt(
        id = id,
        examMode = QuizMode.fromId(examType),
        subjectId = subjectId,
        grade = grade,
        correctCount = correctCount,
        totalCount = totalCount,
        scoreTen = scoreTen,
        durationSeconds = durationSeconds,
        completedAtMillis = completedAtMillis,
    )
}

fun encodeWebSources(sources: List<WebSource>): String =
    sources.joinToString("\u001D") { "${it.title.replace("\u001E", " ")}\u001E${it.url}" }

fun decodeWebSources(joined: String): List<WebSource> =
    joined.split("\u001D")
        .mapNotNull { item ->
            val parts = item.split("\u001E")
            if (parts.size >= 2 && parts[1].startsWith("http")) {
                WebSource(title = parts[0].ifBlank { parts[1] }, url = parts[1])
            } else {
                null
            }
        }
