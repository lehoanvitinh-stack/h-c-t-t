package com.example.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.ui.theme.SubjectChemistryColor
import com.example.ui.theme.SubjectEnglishColor
import com.example.ui.theme.SubjectGeographyColor
import com.example.ui.theme.SubjectHistoryColor
import com.example.ui.theme.SubjectLiteratureColor
import com.example.ui.theme.SubjectMathColor
import com.example.ui.theme.SubjectPhysicsColor

enum class SchoolLevel(
    val id: String,
    val title: String,
    val subtitle: String,
    val grades: IntRange,
) {
    CAP_1("cap_1", "Cấp 1 (Tiểu học)", "Lớp 1 – Lớp 5", 1..5),
    CAP_2("cap_2", "Cấp 2 (THCS)", "Lớp 6 – Lớp 9", 6..9),
    CAP_3("cap_3", "Cấp 3 (THPT)", "Lớp 10 – Lớp 12", 10..12);

    companion object {
        fun fromGrade(grade: Int): SchoolLevel = when (grade) {
            in 1..5 -> CAP_1
            in 6..9 -> CAP_2
            else -> CAP_3
        }
    }
}

enum class Subject(
    val id: String,
    val shortName: String,
    val fullName: String,
    val icon: ImageVector,
    val accentColor: Color,
    val tagline: String,
) {
    MATH(
        id = "math",
        shortName = "Toán",
        fullName = "Toán học",
        icon = Icons.Rounded.Calculate,
        accentColor = SubjectMathColor,
        tagline = "Số học, Đại số & Hình học",
    ),
    PHYSICS(
        id = "physics",
        shortName = "Lý",
        fullName = "Vật lý",
        icon = Icons.Rounded.Bolt,
        accentColor = SubjectPhysicsColor,
        tagline = "Cơ, Nhiệt, Điện & Quang học",
    ),
    CHEMISTRY(
        id = "chemistry",
        shortName = "Hóa",
        fullName = "Hóa học",
        icon = Icons.Rounded.Science,
        accentColor = SubjectChemistryColor,
        tagline = "Nguyên tử, Phản ứng & Hợp chất",
    ),
    ENGLISH(
        id = "english",
        shortName = "Anh",
        fullName = "Tiếng Anh",
        icon = Icons.Rounded.Translate,
        accentColor = SubjectEnglishColor,
        tagline = "Từ vựng, Ngữ pháp & Giao tiếp",
    ),
    LITERATURE(
        id = "literature",
        shortName = "Văn",
        fullName = "Ngữ văn",
        icon = Icons.AutoMirrored.Rounded.MenuBook,
        accentColor = SubjectLiteratureColor,
        tagline = "Tu từ, Tập làm văn & Tác phẩm",
    ),
    HISTORY(
        id = "history",
        shortName = "Sử",
        fullName = "Lịch sử",
        icon = Icons.Rounded.HistoryEdu,
        accentColor = SubjectHistoryColor,
        tagline = "Dựng nước, Giữ nước & Thế giới",
    ),
    GEOGRAPHY(
        id = "geography",
        shortName = "Địa",
        fullName = "Địa lý",
        icon = Icons.Rounded.Public,
        accentColor = SubjectGeographyColor,
        tagline = "Tự nhiên, Bản đồ & Kinh tế",
    );

    companion object {
        fun fromId(id: String): Subject =
            entries.firstOrNull { it.id == id } ?: MATH
    }
}

enum class ExerciseDifficulty(
    val id: String,
    val label: String,
) {
    STANDARD("standard", "Cơ bản"),
    ADVANCED("advanced", "Nâng cao");

    companion object {
        fun fromId(id: String?): ExerciseDifficulty =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: STANDARD
    }
}

enum class QuizMode(
    val id: String,
    val label: String,
    val durationMinutes: Int,
    val targetQuestionCount: Int,
) {
    DAILY_CHALLENGE("daily", "Thử thách hằng ngày", 0, 5),
    SUBJECT_PRACTICE("practice", "Luyện tập theo môn", 0, 8),
    ADVANCED_PRACTICE("advanced", "Bài tập nâng cao", 0, 8),
    EXAM_15_MIN("exam_15", "Kiểm tra 15 phút", 15, 10),
    EXAM_45_MIN("exam_45", "Kiểm tra 45 phút (1 tiết)", 45, 25);

    val isTimedExam: Boolean
        get() = durationMinutes > 0

    companion object {
        fun fromId(id: String?): QuizMode =
            entries.firstOrNull { it.id == id } ?: DAILY_CHALLENGE
    }
}

data class WebSource(
    val title: String,
    val url: String,
)

data class KnowledgeTopic(
    val id: String,
    val subject: Subject,
    val level: SchoolLevel,
    val gradeLabel: String,
    val gradeRange: IntRange,
    val title: String,
    val summary: String,
    val keyPoints: List<String>,
    val example: String,
    val tip: String,
    val sources: List<WebSource> = emptyList(),
    val isAdvanced: Boolean = false,
    val sourceLabel: String = "",
)

data class CurriculumFlashcard(
    val id: String,
    val subject: Subject,
    val level: SchoolLevel,
    val grade: Int,
    val front: String,
    val back: String,
    val hint: String,
)

data class ExerciseQuestion(
    val id: String,
    val subject: Subject,
    val level: SchoolLevel,
    val grade: Int,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val sources: List<WebSource> = emptyList(),
    val difficulty: ExerciseDifficulty = ExerciseDifficulty.STANDARD,
    val sourceLabel: String = "",
)

data class ExamAttempt(
    val id: Long = 0L,
    val examMode: QuizMode,
    val subjectId: String?,
    val grade: Int,
    val correctCount: Int,
    val totalCount: Int,
    val scoreTen: Double,
    val durationSeconds: Int,
    val completedAtMillis: Long,
)

data class AiResearchNote(
    val id: String,
    val query: String,
    val grade: Int,
    val subject: Subject?,
    val answerText: String,
    val sources: List<WebSource> = emptyList(),
    val searchQueries: List<String> = emptyList(),
    val topicsCreated: Int = 0,
    val exercisesCreated: Int = 0,
    val createdAtMillis: Long = System.currentTimeMillis(),
)

data class UnifiedFlashcard(
    val key: String,
    val subject: Subject,
    val grade: Int,
    val front: String,
    val back: String,
    val hint: String,
    val isCustom: Boolean,
    val mastered: Boolean,
    val reviewCount: Int,
)

data class UserProfile(
    val displayName: String = "Học sinh",
    val gradeLevel: Long = 6L,
    val dailyGoalExercises: Long = 5L,
    val currentStreak: Long = 0L,
    val totalXp: Long = 0L,
    val autoSyncEnabled: Boolean = true,
    val syncIntervalHours: Int = 6,
    val lastOnlineSyncTimestampMillis: Long = 0L,
    val lastSyncedSubjectIndex: Int = 0,
)

data class DailyStudyLog(
    val dateKey: String = "",
    val exercisesCompleted: Long = 0L,
    val correctAnswers: Long = 0L,
    val totalQuestions: Long = 0L,
    val flashcardsReviewed: Long = 0L,
    val studyMinutes: Long = 0L,
    val mathCount: Long = 0L,
    val physicsCount: Long = 0L,
    val chemistryCount: Long = 0L,
    val englishCount: Long = 0L,
    val literatureCount: Long = 0L,
    val historyCount: Long = 0L,
    val geographyCount: Long = 0L,
) {
    fun countFor(subject: Subject): Long = when (subject) {
        Subject.MATH -> mathCount
        Subject.PHYSICS -> physicsCount
        Subject.CHEMISTRY -> chemistryCount
        Subject.ENGLISH -> englishCount
        Subject.LITERATURE -> literatureCount
        Subject.HISTORY -> historyCount
        Subject.GEOGRAPHY -> geographyCount
    }
}

data class UserFlashcard(
    val id: String = "",
    val subjectId: String = Subject.MATH.id,
    val grade: Long = 6L,
    val front: String = "",
    val back: String = "",
    val hint: String = "",
    val mastered: Boolean = false,
    val reviewCount: Long = 0L,
)

data class FlashcardMastery(
    val cardKey: String = "",
    val subjectId: String = Subject.MATH.id,
    val grade: Long = 6L,
    val mastered: Boolean = false,
    val reviewCount: Long = 0L,
)
