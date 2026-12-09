package com.example.data

import com.example.model.CurriculumFlashcard
import com.example.model.ExerciseQuestion
import com.example.model.KnowledgeTopic
import com.example.model.SchoolLevel
import com.example.model.Subject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.random.Random

class CurriculumRepository {

    val allTopics: List<KnowledgeTopic> =
        StemCurriculumData.topics + HumanitiesCurriculumData.topics

    val allFlashcards: List<CurriculumFlashcard> =
        StemCurriculumData.flashcards + HumanitiesCurriculumData.flashcards

    val allExercises: List<ExerciseQuestion> =
        StemCurriculumData.exercises + HumanitiesCurriculumData.exercises

    fun getTopics(
        level: SchoolLevel? = null,
        subject: Subject? = null,
        query: String = "",
        cachedTopics: List<KnowledgeTopic> = emptyList(),
    ): List<KnowledgeTopic> {
        val combined = (cachedTopics + allTopics).distinctBy {
            "${it.subject.id}_${it.title.trim().lowercase(Locale.getDefault())}"
        }
        val trimmed = query.trim().lowercase(Locale.getDefault())
        return combined.filter { topic ->
            val matchLevel = level == null || topic.level == level
            val matchSubject = subject == null || topic.subject == subject
            val matchQuery = trimmed.isEmpty() ||
                topic.title.lowercase(Locale.getDefault()).contains(trimmed) ||
                topic.summary.lowercase(Locale.getDefault()).contains(trimmed) ||
                topic.subject.fullName.lowercase(Locale.getDefault()).contains(trimmed) ||
                topic.keyPoints.any { it.lowercase(Locale.getDefault()).contains(trimmed) }
            matchLevel && matchSubject && matchQuery
        }
    }

    fun getFlashcards(
        level: SchoolLevel? = null,
        subject: Subject? = null,
        cachedFlashcards: List<CurriculumFlashcard> = emptyList(),
    ): List<CurriculumFlashcard> {
        val combined = (cachedFlashcards + allFlashcards).distinctBy {
            "${it.subject.id}_${it.front.trim().lowercase(Locale.getDefault())}"
        }
        return combined.filter { card ->
            (level == null || card.level == level) &&
                (subject == null || card.subject == subject)
        }
    }

    fun getDailyChallengeQuestions(
        grade: Int,
        dateKey: String = todayDateKey(),
        count: Int = 5,
        cachedExercises: List<ExerciseQuestion> = emptyList(),
    ): List<ExerciseQuestion> {
        val level = SchoolLevel.fromGrade(grade)
        val combined = (cachedExercises + allExercises).distinctBy {
            it.question.trim().lowercase(Locale.getDefault())
        }
        val freshOnlineForLevel = cachedExercises.filter { it.level == level }
        val bundledForLevel = allExercises.filter { it.level == level }
        val otherPool = combined.filter { it.level != level }
        val seed = (dateKey.hashCode() * 31 + grade).toLong()
        val prioritized = (freshOnlineForLevel.take(3) + bundledForLevel.shuffled(Random(seed)))
            .distinctBy { it.question.trim().lowercase(Locale.getDefault()) }
        val seededOther = otherPool.shuffled(Random(seed + 17))
        return (prioritized + seededOther).take(count)
    }

    fun getSubjectPracticeQuestions(
        subject: Subject,
        level: SchoolLevel? = null,
        cachedExercises: List<ExerciseQuestion> = emptyList(),
    ): List<ExerciseQuestion> {
        val combined = (cachedExercises + allExercises).distinctBy {
            it.question.trim().lowercase(Locale.getDefault())
        }
        val exact = combined.filter {
            it.subject == subject && (level == null || it.level == level)
        }
        if (exact.isNotEmpty()) return exact
        return combined.filter { it.subject == subject }
    }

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
