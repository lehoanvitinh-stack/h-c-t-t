package com.example

import com.example.data.CurriculumRepository
import com.example.data.local.ContentFingerprint
import com.example.model.ExerciseDifficulty
import com.example.model.ExerciseQuestion
import com.example.model.KnowledgeTopic
import com.example.model.QuizMode
import com.example.model.SchoolLevel
import com.example.model.Subject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CurriculumDeduplicationAndExamTest {

    private val repo = CurriculumRepository()

    @Test
    fun `ContentFingerprint normalizes punctuation, case and whitespace consistently`() {
        val fp1 = ContentFingerprint.forExercise("math", "Giải phương trình: 2x + 4 = 10?")
        val fp2 = ContentFingerprint.forExercise("math", "  giải   PHƯƠNG TRÌNH   2x + 4 = 10 ! ")
        val fpOtherSubject = ContentFingerprint.forExercise("physics", "Giải phương trình: 2x + 4 = 10?")

        assertEquals(fp1, fp2)
        assertNotEquals(fp1, fpOtherSubject)
    }

    @Test
    fun `getTimedExamQuestions builds 10 unique questions for 15-min and 25 unique for 45-min exam`() {
        val sampleExisting = repo.allExercises.first { it.grade == 8 }
        val injectedDuplicate = sampleExisting.copy(
            id = "online_dup_1",
            question = "   ${sampleExisting.question.uppercase()}  ",
        )

        val exam15 = repo.getTimedExamQuestions(
            mode = QuizMode.EXAM_15_MIN,
            grade = 8,
            subject = null,
            cachedExercises = listOf(injectedDuplicate),
            sessionSeed = 42L,
        )
        val exam45 = repo.getTimedExamQuestions(
            mode = QuizMode.EXAM_45_MIN,
            grade = 9,
            subject = null,
            cachedExercises = listOf(injectedDuplicate),
            sessionSeed = 99L,
        )

        assertEquals(10, exam15.size)
        assertEquals(
            10,
            exam15.map { ContentFingerprint.forExercise(it.subject.id, it.question) }.toSet().size,
        )

        assertEquals(25, exam45.size)
        assertEquals(
            25,
            exam45.map { ContentFingerprint.forExercise(it.subject.id, it.question) }.toSet().size,
        )
    }

    @Test
    fun `getAdvancedPracticeQuestions prioritizes advanced questions without duplicates`() {
        val advQuestion = ExerciseQuestion(
            id = "online_adv_math_9",
            subject = Subject.MATH,
            level = SchoolLevel.CAP_2,
            grade = 9,
            question = "Tìm giá trị lớn nhất của biểu thức A = x - x^2 với mọi x thực.",
            options = listOf("1/4", "1/2", "1", "0"),
            correctIndex = 0,
            explanation = "A = -(x - 1/2)^2 + 1/4 <= 1/4.",
            difficulty = ExerciseDifficulty.ADVANCED,
            sourceLabel = "HSG Toán 9",
        )
        val advDup = advQuestion.copy(id = "online_adv_math_9_dup", question = advQuestion.question + " ")

        val list = repo.getAdvancedPracticeQuestions(
            grade = 9,
            subject = Subject.MATH,
            count = 8,
            cachedExercises = listOf(advQuestion, advDup),
        )

        assertTrue(list.isNotEmpty())
        assertEquals(ExerciseDifficulty.ADVANCED, list.first().difficulty)
        val fingerprints = list.map { ContentFingerprint.forExercise(it.subject.id, it.question) }
        assertEquals(fingerprints.size, fingerprints.toSet().size)
    }

    @Test
    fun `getTopics deduplicates cached topics sharing title and subject with bundled curriculum`() {
        val existingTopic = repo.allTopics.first()
        val duplicateOnlineTopic = KnowledgeTopic(
            id = "online_dup_topic",
            subject = existingTopic.subject,
            level = existingTopic.level,
            gradeLabel = existingTopic.gradeLabel,
            gradeRange = existingTopic.gradeRange,
            title = "  ${existingTopic.title.lowercase()} ",
            summary = "Bản trùng lặp",
            keyPoints = listOf("Ý 1"),
            example = "VD",
            tip = "Mẹo",
            isAdvanced = false,
            sourceLabel = "Test",
        )

        val merged = repo.getTopics(
            level = existingTopic.level,
            grade = null,
            subject = existingTopic.subject,
            cachedTopics = listOf(duplicateOnlineTopic),
        )

        val countMatchingTitle = merged.count {
            ContentFingerprint.forTopic(it.subject.id, it.title) ==
                ContentFingerprint.forTopic(existingTopic.subject.id, existingTopic.title)
        }
        assertEquals(1, countMatchingTitle)
    }
}
