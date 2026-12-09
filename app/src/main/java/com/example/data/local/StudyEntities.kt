package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.model.CurriculumFlashcard
import com.example.model.DailyStudyLog
import com.example.model.ExerciseQuestion
import com.example.model.FlashcardMastery
import com.example.model.KnowledgeTopic
import com.example.model.SchoolLevel
import com.example.model.Subject
import com.example.model.UserFlashcard
import com.example.model.UserProfile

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
) {
    fun toDomain() = UserProfile(
        displayName = displayName,
        gradeLevel = gradeLevel.toLong(),
        dailyGoalExercises = dailyGoalExercises.toLong(),
        currentStreak = currentStreak.toLong(),
        totalXp = totalXp.toLong(),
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
    val fetchedDateKey: String,
    val createdAtMillis: Long = System.currentTimeMillis(),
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
    val fetchedDateKey: String,
    val createdAtMillis: Long = System.currentTimeMillis(),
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
    )
}
