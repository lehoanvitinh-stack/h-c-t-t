package com.example.data

import android.util.Log
import com.example.data.local.CachedExerciseEntity
import com.example.data.local.CachedFlashcardEntity
import com.example.data.local.CachedTopicEntity
import com.example.model.Subject
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import java.util.UUID

data class OnlineKnowledgeBundle(
    val topics: List<CachedTopicEntity>,
    val flashcards: List<CachedFlashcardEntity>,
    val exercises: List<CachedExerciseEntity>,
)

class OnlineKnowledgeService {

    private val studyBundleSchema = Schema.obj(
        properties = mapOf(
            "topics" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "subjectId" to Schema.enumeration(
                            values = Subject.entries.map { it.id },
                            description = "Subject ID among math, physics, chemistry, english, literature, history, geography",
                        ),
                        "grade" to Schema.integer(description = "Grade from 1 to 12"),
                        "title" to Schema.string(description = "Concise lesson title in Vietnamese"),
                        "summary" to Schema.string(description = "Clear 1-2 sentence overview in Vietnamese"),
                        "keyPoints" to Schema.array(
                            items = Schema.string(),
                            description = "4 to 5 core formulas, grammar rules, or historical/geographic facts",
                        ),
                        "example" to Schema.string(description = "Concrete worked example in Vietnamese"),
                        "tip" to Schema.string(description = "Short memory tip for students"),
                    )
                ),
                description = "List of curated curriculum topics",
            ),
            "flashcards" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "subjectId" to Schema.enumeration(
                            values = Subject.entries.map { it.id },
                        ),
                        "grade" to Schema.integer(description = "Grade from 1 to 12"),
                        "front" to Schema.string(description = "Short question or concept on front"),
                        "back" to Schema.string(description = "Concise answer or formula on back"),
                        "hint" to Schema.string(description = "Short hint"),
                    )
                ),
                description = "List of flashcards matching the topics",
            ),
            "exercises" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "subjectId" to Schema.enumeration(
                            values = Subject.entries.map { it.id },
                        ),
                        "grade" to Schema.integer(description = "Grade from 1 to 12"),
                        "question" to Schema.string(description = "Multiple-choice question in Vietnamese"),
                        "options" to Schema.array(
                            items = Schema.string(),
                            description = "Exactly 4 answer choices",
                        ),
                        "correctIndex" to Schema.integer(description = "0-based index of the correct answer (0..3)"),
                        "explanation" to Schema.string(description = "Clear step-by-step explanation in Vietnamese"),
                    )
                ),
                description = "List of multiple-choice practice questions",
            ),
        )
    )

    private fun bundleConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = studyBundleSchema
        maxOutputTokens = 8192
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = bundleConfig(ThinkingLevel.LOW),
        )
    }

    private val fallbackModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = bundleConfig(ThinkingLevel.MINIMAL),
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T,
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun fetchFreshCurriculumUpdate(
        grade: Int,
        subject: Subject?,
        customQuery: String = "",
        dateKey: String,
    ): OnlineKnowledgeBundle {
        val safeGrade = grade.coerceIn(1, 12)
        val subjectScope = if (subject != null) {
            "môn ${subject.fullName} (subjectId = '${subject.id}')"
        } else {
            "đa dạng các môn Toán (math), Vật lý (physics), Hóa học (chemistry), Tiếng Anh (english), Ngữ văn (literature), Lịch sử (history), Địa lý (geography)"
        }
        val queryInstruction = if (customQuery.isNotBlank()) {
            "Tập trung sâu vào chủ đề học sinh đang tìm: \"$customQuery\"."
        } else {
            "Cập nhật các chuyên đề trọng tâm mới và hay gặp trong chương trình Lớp $safeGrade."
        }

        val prompt = """
            Bạn là hệ thống biên soạn học liệu giáo dục phổ thông Việt Nam chuẩn xác, thân thiện với học sinh.
            Hãy tạo gói kiến thức và bài tập cập nhật ngày $dateKey cho học sinh Lớp $safeGrade, $subjectScope.
            $queryInstruction
            Yêu cầu:
            - Tạo 3 chuyên đề kiến thức (topics) súc tích, chính xác, mỗi chuyên đề có 4-5 ý chính (keyPoints), 1 ví dụ minh họa rõ ràng và 1 mẹo nhớ nhanh.
            - Tạo 4 flashcard ghi nhớ ngắn gọn bám sát các chuyên đề trên.
            - Tạo 5 câu hỏi bài tập trắc nghiệm (exercises), mỗi câu có đúng 4 lựa chọn (options), chỉ số đáp án đúng (correctIndex từ 0 đến 3) và giải thích chi tiết dễ hiểu.
            - Ngôn ngữ: tiếng Việt tự nhiên, chuẩn kiến thức sách giáo khoa (với môn Tiếng Anh thì câu hỏi/ví dụ song ngữ dễ hiểu).
        """.trimIndent()

        val jsonText = runWithFallback { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                }
            }
            buffer.toString()
        }

        if (jsonText.isBlank()) {
            throw IllegalStateException("Máy chủ không trả về dữ liệu học liệu.")
        }

        return parseBundleJson(jsonText, safeGrade, dateKey)
    }

    suspend fun fetchFreshExercisesOnly(
        grade: Int,
        subject: Subject?,
        dateKey: String,
        count: Int = 5,
    ): OnlineKnowledgeBundle {
        val safeGrade = grade.coerceIn(1, 12)
        val subjectScope = if (subject != null) {
            "môn ${subject.fullName} (subjectId = '${subject.id}')"
        } else {
            "tổng hợp 7 môn (math, physics, chemistry, english, literature, history, geography)"
        }

        val prompt = """
            Bạn là hệ thống ra đề luyện tập hằng ngày cho học sinh Việt Nam.
            Hãy tạo $count câu hỏi trắc nghiệm mới mẻ, chính xác cho học sinh Lớp $safeGrade, $subjectScope (ngày $dateKey).
            Để mảng topics = [] và flashcards = [].
            Mỗi câu hỏi trong exercises có đúng 4 đáp án (options), correctIndex từ 0 đến 3 và explanation giải thích chi tiết từng bước.
        """.trimIndent()

        val jsonText = runWithFallback { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                }
            }
            buffer.toString()
        }

        if (jsonText.isBlank()) {
            throw IllegalStateException("Không nhận được bộ câu hỏi mới từ máy chủ.")
        }

        return parseBundleJson(jsonText, safeGrade, dateKey)
    }

    private fun parseBundleJson(
        jsonString: String,
        fallbackGrade: Int,
        dateKey: String,
    ): OnlineKnowledgeBundle {
        val root = JSONObject(jsonString)
        val now = System.currentTimeMillis()
        val batchSuffix = UUID.randomUUID().toString().take(8)

        val topicsArr = root.optJSONArray("topics")
        val topics = buildList {
            if (topicsArr != null) {
                for (i in 0 until topicsArr.length()) {
                    val obj = topicsArr.optJSONObject(i) ?: continue
                    val subjectId = obj.optString("subjectId", Subject.MATH.id)
                    val grade = obj.optInt("grade", fallbackGrade).coerceIn(1, 12)
                    val title = obj.optString("title").trim()
                    val summary = obj.optString("summary").trim()
                    if (title.isEmpty() || summary.isEmpty()) continue
                    val pointsArr = obj.optJSONArray("keyPoints")
                    val points = buildList {
                        if (pointsArr != null) {
                            for (j in 0 until pointsArr.length()) {
                                val p = pointsArr.optString(j).trim()
                                if (p.isNotEmpty()) add(p)
                            }
                        }
                    }
                    add(
                        CachedTopicEntity(
                            id = "online_topic_${dateKey}_${batchSuffix}_$i",
                            subjectId = Subject.fromId(subjectId).id,
                            grade = grade,
                            gradeLabel = "Lớp $grade • Mới",
                            title = title,
                            summary = summary,
                            keyPointsJoined = points.joinToString("\n"),
                            example = obj.optString("example").trim(),
                            tip = obj.optString("tip").trim(),
                            fetchedDateKey = dateKey,
                            createdAtMillis = now - i,
                        )
                    )
                }
            }
        }

        val cardsArr = root.optJSONArray("flashcards")
        val flashcards = buildList {
            if (cardsArr != null) {
                for (i in 0 until cardsArr.length()) {
                    val obj = cardsArr.optJSONObject(i) ?: continue
                    val subjectId = obj.optString("subjectId", Subject.MATH.id)
                    val grade = obj.optInt("grade", fallbackGrade).coerceIn(1, 12)
                    val front = obj.optString("front").trim()
                    val back = obj.optString("back").trim()
                    if (front.isEmpty() || back.isEmpty()) continue
                    add(
                        CachedFlashcardEntity(
                            id = "online_fc_${dateKey}_${batchSuffix}_$i",
                            subjectId = Subject.fromId(subjectId).id,
                            grade = grade,
                            front = front,
                            back = back,
                            hint = obj.optString("hint").trim(),
                            fetchedDateKey = dateKey,
                            createdAtMillis = now - i,
                        )
                    )
                }
            }
        }

        val exArr = root.optJSONArray("exercises")
        val exercises = buildList {
            if (exArr != null) {
                for (i in 0 until exArr.length()) {
                    val obj = exArr.optJSONObject(i) ?: continue
                    val subjectId = obj.optString("subjectId", Subject.MATH.id)
                    val grade = obj.optInt("grade", fallbackGrade).coerceIn(1, 12)
                    val question = obj.optString("question").trim()
                    val optsArr = obj.optJSONArray("options") ?: continue
                    val options = buildList {
                        for (j in 0 until optsArr.length()) {
                            val opt = optsArr.optString(j).trim()
                            if (opt.isNotEmpty()) add(opt)
                        }
                    }
                    if (question.isEmpty() || options.size < 2) continue
                    val correctIdx = obj.optInt("correctIndex", 0).coerceIn(0, options.lastIndex)
                    add(
                        CachedExerciseEntity(
                            id = "online_ex_${dateKey}_${batchSuffix}_$i",
                            subjectId = Subject.fromId(subjectId).id,
                            grade = grade,
                            question = question,
                            optionsJoined = options.joinToString("\u001F"),
                            correctIndex = correctIdx,
                            explanation = obj.optString("explanation").trim(),
                            fetchedDateKey = dateKey,
                            createdAtMillis = now - i,
                        )
                    )
                }
            }
        }

        return OnlineKnowledgeBundle(
            topics = topics,
            flashcards = flashcards,
            exercises = exercises,
        )
    }

    private companion object {
        const val TAG = "OnlineKnowledgeSvc"
        const val PRIMARY_TIMEOUT_MS = 25_000L
        const val FALLBACK_TIMEOUT_MS = 35_000L
        val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
        val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
        val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
            "unavailable",
            "overloaded",
            "high demand",
            "resource exhausted",
            "resource_exhausted",
            "quota",
            "rate limit",
            "too many requests",
            "deadline exceeded",
        )
    }
}
