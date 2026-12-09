package com.example.data

import com.example.data.local.ContentFingerprint
import com.example.model.CurriculumFlashcard
import com.example.model.ExerciseDifficulty
import com.example.model.ExerciseQuestion
import com.example.model.KnowledgeTopic
import com.example.model.QuizMode
import com.example.model.SchoolLevel
import com.example.model.Subject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.random.Random

class CurriculumRepository {

    val allTopics: List<KnowledgeTopic> =
        Grade1To12SupplementaryData.topics +
            StemCurriculumData.topics +
            HumanitiesCurriculumData.topics

    val allFlashcards: List<CurriculumFlashcard> =
        Grade1To12SupplementaryData.flashcards +
            StemCurriculumData.flashcards +
            HumanitiesCurriculumData.flashcards

    val allExercises: List<ExerciseQuestion> =
        Grade1To12SupplementaryData.exercises +
            StemCurriculumData.exercises +
            HumanitiesCurriculumData.exercises

    val bundledTopicFingerprints: Set<String> by lazy {
        allTopics.mapTo(HashSet()) { ContentFingerprint.forTopic(it.subject.id, it.title) }
    }

    val bundledExerciseFingerprints: Set<String> by lazy {
        allExercises.mapTo(HashSet()) { ContentFingerprint.forExercise(it.subject.id, it.question) }
    }

    fun getTopics(
        level: SchoolLevel? = null,
        grade: Int? = null,
        subject: Subject? = null,
        query: String = "",
        cachedTopics: List<KnowledgeTopic> = emptyList(),
    ): List<KnowledgeTopic> {
        val combined = (cachedTopics + allTopics).distinctBy {
            ContentFingerprint.forTopic(it.subject.id, it.title)
        }
        val trimmed = query.trim().lowercase(Locale.getDefault())
        return combined.filter { topic ->
            val matchLevel = level == null || topic.level == level
            val matchGrade = grade == null || grade in topic.gradeRange
            val matchSubject = subject == null || topic.subject == subject
            val matchQuery = trimmed.isEmpty() ||
                topic.title.lowercase(Locale.getDefault()).contains(trimmed) ||
                topic.summary.lowercase(Locale.getDefault()).contains(trimmed) ||
                topic.subject.fullName.lowercase(Locale.getDefault()).contains(trimmed) ||
                topic.gradeLabel.lowercase(Locale.getDefault()).contains(trimmed) ||
                topic.keyPoints.any { it.lowercase(Locale.getDefault()).contains(trimmed) }
            matchLevel && matchGrade && matchSubject && matchQuery
        }.sortedByDescending { topic ->
            val onlineBonus = if (topic.id.startsWith("online_")) 100 else 0
            val advancedBonus = if (topic.isAdvanced) 30 else 0
            val exactGradeBonus = if (grade != null && topic.gradeRange.first == grade && topic.gradeRange.last == grade) 50 else 0
            onlineBonus + advancedBonus + exactGradeBonus
        }
    }

    fun getFlashcards(
        level: SchoolLevel? = null,
        grade: Int? = null,
        subject: Subject? = null,
        cachedFlashcards: List<CurriculumFlashcard> = emptyList(),
    ): List<CurriculumFlashcard> {
        val combined = (cachedFlashcards + allFlashcards).distinctBy {
            ContentFingerprint.forFlashcard(it.subject.id, it.front)
        }
        return combined.filter { card ->
            (level == null || card.level == level) &&
                (grade == null || card.grade == grade) &&
                (subject == null || card.subject == subject)
        }
    }

    fun getDailyChallengeQuestions(
        grade: Int,
        dateKey: String = todayDateKey(),
        count: Int = 5,
        cachedExercises: List<ExerciseQuestion> = emptyList(),
        sessionSeed: Long = System.currentTimeMillis() / 60_000L,
    ): List<ExerciseQuestion> {
        val level = SchoolLevel.fromGrade(grade)
        val combined = deduplicateExercises(cachedExercises + allExercises)
        val seed = dateKey.hashCode() * 31L + grade + sessionSeed
        val exactGradeOnline = cachedExercises.filter { it.grade == grade }.shuffled(Random(seed))
        val exactGradeBundled = allExercises.filter { it.grade == grade }.shuffled(Random(seed + 3))
        val levelPool = combined.filter { it.level == level && it.grade != grade }.shuffled(Random(seed + 7))
        val otherPool = combined.filter { it.level != level }.shuffled(Random(seed + 17))
        return deduplicateExercises(exactGradeOnline + exactGradeBundled + levelPool + otherPool)
            .take(count)
    }

    fun getSubjectPracticeQuestions(
        subject: Subject,
        level: SchoolLevel? = null,
        grade: Int? = null,
        cachedExercises: List<ExerciseQuestion> = emptyList(),
        difficultyFilter: ExerciseDifficulty? = null,
    ): List<ExerciseQuestion> {
        val combined = deduplicateExercises(cachedExercises + allExercises)
        val subjectOnly = combined.filter {
            it.subject == subject && (difficultyFilter == null || it.difficulty == difficultyFilter)
        }.ifEmpty {
            combined.filter { it.subject == subject }
        }
        if (grade != null) {
            val exactGrade = subjectOnly.filter { it.grade == grade }
            val sameLevel = subjectOnly.filter { it.level == SchoolLevel.fromGrade(grade) && it.grade != grade }
            if (exactGrade.isNotEmpty() || sameLevel.isNotEmpty()) {
                return deduplicateExercises(exactGrade + sameLevel).take(8)
            }
        }
        val exactLevel = subjectOnly.filter { level == null || it.level == level }
        return if (exactLevel.isNotEmpty()) exactLevel.take(8) else subjectOnly.take(8)
    }

    fun getAdvancedPracticeQuestions(
        grade: Int,
        subject: Subject? = null,
        count: Int = 8,
        cachedExercises: List<ExerciseQuestion> = emptyList(),
    ): List<ExerciseQuestion> {
        val level = SchoolLevel.fromGrade(grade)
        val combined = deduplicateExercises(cachedExercises + allExercises)
        val subjectFiltered = if (subject != null) {
            combined.filter { it.subject == subject }
        } else {
            combined
        }
        val exactAdvanced = subjectFiltered.filter {
            it.difficulty == ExerciseDifficulty.ADVANCED && it.grade == grade
        }
        val levelAdvanced = subjectFiltered.filter {
            it.difficulty == ExerciseDifficulty.ADVANCED && it.level == level && it.grade != grade
        }
        val exactGradeOther = subjectFiltered.filter {
            it.difficulty != ExerciseDifficulty.ADVANCED && it.grade == grade
        }
        val levelOther = subjectFiltered.filter {
            it.level == level && it.grade != grade
        }
        val anyRemaining = subjectFiltered.ifEmpty { combined }
        return deduplicateExercises(exactAdvanced + levelAdvanced + exactGradeOther + levelOther + anyRemaining)
            .take(count)
    }

    fun getTimedExamQuestions(
        mode: QuizMode,
        grade: Int,
        subject: Subject? = null,
        cachedExercises: List<ExerciseQuestion> = emptyList(),
        sessionSeed: Long = System.currentTimeMillis(),
    ): List<ExerciseQuestion> {
        val targetCount = mode.targetQuestionCount.coerceAtLeast(5)
        val level = SchoolLevel.fromGrade(grade)
        val combined = deduplicateExercises(cachedExercises + allExercises)
        val rng = Random(sessionSeed + grade * 37L)

        val primaryPool = if (subject != null) {
            combined.filter { it.subject == subject }
        } else {
            combined
        }

        val exactGrade = primaryPool.filter { it.grade == grade }.shuffled(rng)
        val sameLevel = primaryPool.filter { it.level == level && it.grade != grade }.shuffled(rng)
        val sameSubjectOtherLevel = primaryPool.filter { it.level != level }.shuffled(rng)
        val crossSubjectSameGrade = combined.filter { it.grade == grade && (subject == null || it.subject != subject) }.shuffled(rng)
        val crossSubjectSameLevel = combined.filter { it.level == level && it.grade != grade }.shuffled(rng)
        val fallbackRemaining = combined.shuffled(rng)

        val ordered = deduplicateExercises(
            exactGrade +
                sameLevel +
                sameSubjectOtherLevel +
                crossSubjectSameGrade +
                crossSubjectSameLevel +
                fallbackRemaining
        )
        // Blend standard first and advanced near the end (standard exam pacing)
        val selected = ordered.take(targetCount)
        val standardPart = selected.filter { it.difficulty == ExerciseDifficulty.STANDARD }
        val advancedPart = selected.filter { it.difficulty == ExerciseDifficulty.ADVANCED }
        return standardPart + advancedPart
    }

    private fun deduplicateExercises(list: List<ExerciseQuestion>): List<ExerciseQuestion> =
        list.distinctBy { ContentFingerprint.forExercise(it.subject.id, it.question) }

    companion object {
        private fun dateFormat() = SimpleDateFormat("yyyy-MM-dd", Locale.US)

        fun todayDateKey(): String = dateFormat().format(Calendar.getInstance().time)

        fun yesterdayDateKey(): String {
            val cal = Calendar.getInstance()
            cal.add(Calendar.DAY_OF_YEAR, -1)
            return dateFormat().format(cal.time)
        }

        fun last7DaysKeys(): List<Pair<String, String>> {
            val fmt = dateFormat()
            return (6 downTo 0).map { offset ->
                val cal = Calendar.getInstance()
                cal.add(Calendar.DAY_OF_YEAR, -offset)
                val key = fmt.format(cal.time)
                val dayLabel = when (cal.get(Calendar.DAY_OF_WEEK)) {
                    Calendar.MONDAY -> "T2"
                    Calendar.TUESDAY -> "T3"
                    Calendar.WEDNESDAY -> "T4"
                    Calendar.THURSDAY -> "T5"
                    Calendar.FRIDAY -> "T6"
                    Calendar.SATURDAY -> "T7"
                    else -> "CN"
                }
                key to dayLabel
            }
        }
    }
}
