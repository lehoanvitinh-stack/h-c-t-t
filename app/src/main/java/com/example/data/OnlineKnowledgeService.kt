package com.example.data

import android.util.Log
import com.example.data.local.CachedExerciseEntity
import com.example.data.local.CachedFlashcardEntity
import com.example.data.local.CachedTopicEntity
import com.example.data.local.ContentFingerprint
import com.example.data.local.encodeWebSources
import com.example.model.ExerciseDifficulty
import com.example.model.Subject
import com.example.model.WebSource
import com.example.ui.components.StudyTextFormatter
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GroundingMetadata
import com.google.firebase.ai.type.InvalidAPIKeyException
import com.google.firebase.ai.type.PromptBlockedException
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.Tool
import com.google.firebase.ai.type.UnknownException
import com.google.firebase.ai.type.UnsupportedUserLocationException
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import java.net.ConnectException
import java.net.UnknownHostException
import java.util.Collections
import java.util.IdentityHashMap
import java.util.UUID
import javax.net.ssl.SSLException

data class OnlineKnowledgeBundle(
    val topics: List<CachedTopicEntity>,
    val flashcards: List<CachedFlashcardEntity>,
    val exercises: List<CachedExerciseEntity>,
    val webSources: List<WebSource> = emptyList(),
    val searchQueries: List<String> = emptyList(),
)

data class AiResearchResult(
    val answerText: String,
    val bundle: OnlineKnowledgeBundle,
    val webSources: List<WebSource>,
    val searchQueries: List<String>,
)

private data class GroundedSearchResult(
    val text: String,
    val sources: List<WebSource>,
    val searchQueries: List<String>,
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
                        "grade" to Schema.integer(description = "Exact grade from 1 to 12"),
                        "title" to Schema.string(description = "Concise lesson title in Vietnamese"),
                        "summary" to Schema.string(description = "Clear 1-2 sentence overview in Vietnamese"),
                        "keyPoints" to Schema.array(
                            items = Schema.string(),
                            description = "4 to 5 core formulas, grammar rules, or historical/geographic facts",
                        ),
                        "example" to Schema.string(description = "Concrete worked example in Vietnamese"),
                        "tip" to Schema.string(description = "Short memory tip for students"),
                        "isAdvanced" to Schema.boolean(description = "True if advanced/enrichment topic"),
                        "sourceName" to Schema.string(description = "Short source attribution such as VietJack, OLM, Tuyensinh247, SGK GDPT 2018"),
                    ),
                    optionalProperties = listOf("isAdvanced", "sourceName"),
                ),
                description = "List of curated curriculum topics",
            ),
            "flashcards" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "subjectId" to Schema.enumeration(
                            values = Subject.entries.map { it.id },
                        ),
                        "grade" to Schema.integer(description = "Exact grade from 1 to 12"),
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
                        "grade" to Schema.integer(description = "Exact grade from 1 to 12"),
                        "question" to Schema.string(description = "Unique multiple-choice question gathered from educational sources"),
                        "options" to Schema.array(
                            items = Schema.string(),
                            description = "Exactly 4 answer choices",
                        ),
                        "correctIndex" to Schema.integer(description = "0-based index of the correct answer (0..3)"),
                        "explanation" to Schema.string(description = "Clear step-by-step explanation in Vietnamese"),
                        "difficulty" to Schema.enumeration(
                            values = listOf("standard", "advanced"),
                            description = "standard for core practice, advanced for high-application / HSG / challenge problems",
                        ),
                        "sourceName" to Schema.string(description = "Short source attribution such as VietJack, Loigiaihay, VnDoc, Tuyensinh247, OLM"),
                    ),
                    optionalProperties = listOf("difficulty", "sourceName"),
                ),
                description = "List of multiple-choice practice questions",
            ),
        )
    )

    private fun searchConfig(level: ThinkingLevel) = generationConfig {
        maxOutputTokens = 8192
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private fun bundleConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = studyBundleSchema
        maxOutputTokens = 8192
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val searchPrimaryModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = searchConfig(ThinkingLevel.LOW),
            tools = listOf(Tool.googleSearch()),
        )
    }

    private val searchFallbackModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = searchConfig(ThinkingLevel.MINIMAL),
            tools = listOf(Tool.googleSearch()),
        )
    }

    private val structuredPrimaryModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = bundleConfig(ThinkingLevel.LOW),
        )
    }

    private val structuredFallbackModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = bundleConfig(ThinkingLevel.MINIMAL),
        )
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        primaryTimeoutMs: Long,
        fallbackTimeoutMs: Long,
        block: suspend (GenerativeModel) -> T,
    ): T {
        try {
            return withTimeout(primaryTimeoutMs) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${primaryTimeoutMs}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error (${describeThrowableChain(e)}); falling back", e)
        }
        return withTimeout(fallbackTimeoutMs) { block(fallback) }
    }

    private suspend fun collectModelOutput(
        model: GenerativeModel,
        prompt: String,
    ): Pair<String, GroundingMetadata?> {
        val buffer = StringBuilder()
        var latestMetadata: GroundingMetadata? = null
        try {
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                }
                val meta = chunk.candidates.firstOrNull()?.groundingMetadata
                if (meta != null) {
                    latestMetadata = meta
                }
            }
            if (buffer.isNotBlank()) {
                return buffer.toString() to latestMetadata
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (isNonTransientAiFailure(e) || isNetworkOrAuthBlocker(e)) {
                throw e
            }
            if (e !is UnknownException && !isTransientAiFailure(e)) {
                throw e
            }
            Log.w(
                TAG,
                "Streaming failed (${describeThrowableChain(e)}); retrying unary generateContent",
                e,
            )
        }

        val response = model.generateContent(prompt)
        val unaryText = response.text.orEmpty()
        val unaryMeta = response.candidates.firstOrNull()?.groundingMetadata ?: latestMetadata
        return unaryText to unaryMeta
    }

    private suspend fun runWebGroundedSearch(prompt: String): GroundedSearchResult {
        return runWithFallback(
            primary = searchPrimaryModel,
            fallback = searchFallbackModel,
            primaryTimeoutMs = SEARCH_PRIMARY_TIMEOUT_MS,
            fallbackTimeoutMs = SEARCH_FALLBACK_TIMEOUT_MS,
        ) { model ->
            val (text, latestMetadata) = collectModelOutput(model, prompt)
            val sources = latestMetadata?.groundingChunks.orEmpty()
                .mapNotNull { chunk ->
                    val web = chunk.web
                    val uri = web?.uri?.trim().orEmpty()
                    val title = web?.title?.trim().orEmpty()
                    if (uri.startsWith("http")) {
                        WebSource(title = title.ifBlank { uri }, url = uri)
                    } else {
                        null
                    }
                }
                .distinctBy { it.url }
                .take(8)
            val queries = latestMetadata?.webSearchQueries.orEmpty()
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .distinct()

            GroundedSearchResult(
                text = text,
                sources = sources,
                searchQueries = queries,
            )
        }
    }

    private suspend fun tryWebGroundedSearch(prompt: String): GroundedSearchResult? {
        return try {
            runWebGroundedSearch(prompt)
        } catch (e: CancellationException) {
            if (e is TimeoutCancellationException) {
                currentCoroutineContext().ensureActive()
                Log.w(TAG, "Grounded search timed out; falling back to direct structured generation", e)
                null
            } else {
                throw e
            }
        } catch (e: Exception) {
            if (isNetworkOrAuthBlocker(e)) {
                throw e
            }
            Log.w(
                TAG,
                "Grounded search unavailable (${describeThrowableChain(e)}); falling back to direct structured generation",
                e,
            )
            null
        }
    }

    suspend fun fetchFreshCurriculumUpdate(
        grade: Int,
        subject: Subject?,
        customQuery: String = "",
        dateKey: String,
        difficulty: ExerciseDifficulty = ExerciseDifficulty.STANDARD,
        sourceClusterIndex: Int = (System.currentTimeMillis() / 1000L).toInt(),
        existingQuestionSnippets: List<String> = emptyList(),
        existingTopicTitles: List<String> = emptyList(),
        onStageProgress: (String) -> Unit = {},
    ): OnlineKnowledgeBundle {
        val safeGrade = grade.coerceIn(1, 12)
        val cluster = SOURCE_CLUSTERS[sourceClusterIndex.mod(SOURCE_CLUSTERS.size)]
        val subjectScope = if (subject != null) {
            "môn ${subject.fullName} (subjectId = '${subject.id}')"
        } else {
            "các môn trọng tâm Toán (math), Vật lý/Khoa học (physics), Hóa học (chemistry), Tiếng Anh (english), Ngữ văn/Tiếng Việt (literature), Lịch sử (history), Địa lý (geography) phù hợp với chương trình Lớp $safeGrade"
        }
        val levelDirective = if (difficulty == ExerciseDifficulty.ADVANCED) {
            "Ưu tiên chuyên đề NÂNG CAO, vận dụng cao, câu hỏi phân hóa và mẹo giải nhanh cho học sinh khá giỏi."
        } else {
            "Kết hợp kiến thức cốt lõi GDPT 2018 và bài tập nâng cao chọn lọc để rèn tư duy."
        }
        val queryInstruction = if (customQuery.isNotBlank()) {
            "Tìm kiếm và tổng hợp sâu về chủ đề: \"$customQuery\" thuộc Lớp $safeGrade từ cụm nguồn: $cluster."
        } else {
            "Tìm kiếm chuyên đề mới và bộ câu hỏi trắc nghiệm mới từ cụm nguồn đa dạng: $cluster cho Lớp $safeGrade."
        }
        val exclusionBlock = buildExclusionInstruction(
            existingQuestions = existingQuestionSnippets,
            existingTopics = existingTopicTitles,
        )

        onStageProgress("Đang tìm kiếm đa nguồn ($cluster) cho Lớp $safeGrade...")
        val searchPrompt = """
            Hãy tìm kiếm trên Google các tài liệu lý thuyết cập nhật chuẩn SGK GDPT 2018 và bài tập trắc nghiệm có lời giải từ nhiều nguồn giáo dục khác nhau ($cluster) cho học sinh Lớp $safeGrade, $subjectScope (ngày $dateKey).
            $queryInstruction
            $levelDirective
            $exclusionBlock
            Hãy tổng hợp chi tiết:
            1) 3 chuyên đề lý thuyết/công thức/quy tắc chuẩn hoặc kiến thức mở rộng mới cho Lớp $safeGrade (kèm ý chính, ví dụ mẫu, mẹo nhớ và tên nguồn).
            2) 4 cặp hỏi-đáp nhanh để ôn tập.
            3) 6 câu hỏi trắc nghiệm mới hoàn toàn (mỗi câu 4 phương án A/B/C/D, đáp án đúng, giải thích từng bước rõ ràng, mức độ standard hoặc advanced, và tên nguồn tham khảo).
        """.trimIndent()

        val grounded = tryWebGroundedSearch(searchPrompt)

        onStageProgress("Đang tổng hợp & lọc trùng bài học Lớp $safeGrade...")
        val structurePrompt = if (grounded != null && grounded.text.isNotBlank()) {
            """
                Dựa trên nội dung tài liệu và bài tập vừa tìm được từ các nguồn giáo dục trên mạng dưới đây, hãy chuyển hóa thành JSON đúng cấu trúc cho học sinh Lớp $safeGrade ($subjectScope):
                - Toàn bộ topics, flashcards và exercises phải gán grade = $safeGrade (trong khoảng 1..12) và subjectId đúng quy định (math, physics, chemistry, english, literature, history, geography).
                - Tạo 3 chuyên đề (topics) chính xác, súc tích, mỗi chuyên đề có 4-5 ý chính (keyPoints), 1 ví dụ minh họa, 1 mẹo nhớ nhanh, isAdvanced (${difficulty == ExerciseDifficulty.ADVANCED}) và sourceName rõ ràng.
                - Tạo 4 flashcard bám sát các chuyên đề đó.
                - Tạo 6 câu hỏi trắc nghiệm (exercises) MỚI HOÀN TOÀN (không trùng danh sách đã có), mỗi câu có ĐÚNG 4 phương án trong options, correctIndex từ 0 đến 3, explanation chi tiết từng bước, difficulty ('standard' hoặc 'advanced'), và sourceName.
                $exclusionBlock

                TƯ LIỆU TÌM ĐƯỢC TRÊN MẠNG:
                ${grounded.text.take(12_000)}
            """.trimIndent()
        } else {
            """
                Hãy biên soạn học liệu cập nhật chuẩn chương trình GDPT 2018 cho học sinh Lớp $safeGrade ($subjectScope, ngày $dateKey) dưới dạng JSON:
                $queryInstruction
                $levelDirective
                $exclusionBlock
                - Toàn bộ topics, flashcards và exercises phải gán grade = $safeGrade (1..12) và subjectId đúng quy định.
                - Tạo 3 chuyên đề (topics) với 4-5 ý chính (keyPoints), 1 ví dụ minh họa, 1 mẹo nhớ nhanh, isAdvanced và sourceName.
                - Tạo 4 flashcard bám sát các chuyên đề đó.
                - Tạo 6 câu hỏi trắc nghiệm (exercises) có ĐÚNG 4 phương án, correctIndex từ 0 đến 3, explanation chi tiết từng bước, difficulty ('standard' hoặc 'advanced') và sourceName.
            """.trimIndent()
        }

        val (jsonText, _) = runWithFallback(
            primary = structuredPrimaryModel,
            fallback = structuredFallbackModel,
            primaryTimeoutMs = STRUCTURE_PRIMARY_TIMEOUT_MS,
            fallbackTimeoutMs = STRUCTURE_FALLBACK_TIMEOUT_MS,
        ) { model ->
            collectModelOutput(model, structurePrompt)
        }

        if (jsonText.isBlank()) {
            throw IllegalStateException("Máy chủ không trả về dữ liệu học liệu.")
        }

        return parseBundleJson(
            jsonString = jsonText,
            fallbackGrade = safeGrade,
            dateKey = dateKey,
            defaultDifficulty = difficulty,
            defaultSourceLabel = cluster.substringBefore(","),
            webSources = grounded?.sources.orEmpty(),
            searchQueries = grounded?.searchQueries.orEmpty(),
        )
    }

    suspend fun fetchFreshExercisesOnly(
        grade: Int,
        subject: Subject?,
        dateKey: String,
        count: Int = 6,
        difficulty: ExerciseDifficulty = ExerciseDifficulty.STANDARD,
        sourceClusterIndex: Int = (System.currentTimeMillis() / 1000L).toInt(),
        existingQuestionSnippets: List<String> = emptyList(),
        onStageProgress: (String) -> Unit = {},
    ): OnlineKnowledgeBundle {
        val safeGrade = grade.coerceIn(1, 12)
        val safeCount = count.coerceIn(4, 14)
        val cluster = SOURCE_CLUSTERS[sourceClusterIndex.mod(SOURCE_CLUSTERS.size)]
        val subjectScope = if (subject != null) {
            "môn ${subject.fullName} (subjectId = '${subject.id}')"
        } else {
            "tổng hợp các môn học Lớp $safeGrade (math, physics, chemistry, english, literature, history, geography)"
        }
        val difficultyInstruction = if (difficulty == ExerciseDifficulty.ADVANCED) {
            "Yêu cầu BÀI TẬP NÂNG CAO / VẬN DỤNG CAO / HSG (tất cả đều gán difficulty = 'advanced'), đòi hỏi suy luận nhiều bước, tránh câu hỏi nhận biết quá dễ."
        } else {
            "Kết hợp câu hỏi cơ bản (standard) và câu hỏi phân hóa vận dụng (advanced) theo chuẩn đề kiểm tra 15 phút / 45 phút."
        }
        val exclusionBlock = buildExclusionInstruction(existingQuestions = existingQuestionSnippets)

        onStageProgress("Đang tìm & gom $safeCount câu hỏi Lớp $safeGrade từ ($cluster)...")
        val searchPrompt = """
            Hãy tìm kiếm trên Google bộ $safeCount câu hỏi bài tập trắc nghiệm MỚI, đa dạng, không trùng lặp, chuẩn chương trình Lớp $safeGrade, $subjectScope (ngày $dateKey) từ các nguồn học tập trực tuyến ($cluster).
            $difficultyInstruction
            $exclusionBlock
            Với mỗi câu hỏi, ghi rõ đề bài, 4 đáp án A/B/C/D, đáp án đúng, mức độ (standard/advanced), nguồn và lời giải chi tiết từng bước.
        """.trimIndent()

        val grounded = tryWebGroundedSearch(searchPrompt)

        onStageProgress("Đang hoàn thiện & lọc trùng bộ đề Lớp $safeGrade...")
        val structurePrompt = if (grounded != null && grounded.text.isNotBlank()) {
            """
                Chuyển bộ câu hỏi vừa tìm được dưới đây thành JSON cho học sinh Lớp $safeGrade ($subjectScope).
                Để mảng topics = [] và flashcards = [].
                Trong mảng exercises, tạo đủ $safeCount câu hỏi trắc nghiệm MỚI HOÀN TOÀN với grade = $safeGrade, đúng 4 lựa chọn (options), correctIndex từ 0 đến 3, explanation chi tiết từng bước, difficulty ('standard' hoặc 'advanced'), và sourceName.
                $difficultyInstruction
                $exclusionBlock

                BỘ CÂU HỎI TỪ CÁC NGUỒN MẠNG:
                ${grounded.text.take(12_000)}
            """.trimIndent()
        } else {
            """
                Tạo bộ $safeCount câu hỏi bài tập trắc nghiệm mới chuẩn chương trình GDPT 2018 cho học sinh Lớp $safeGrade ($subjectScope, ngày $dateKey) dưới dạng JSON.
                Để mảng topics = [] và flashcards = [].
                Trong mảng exercises, tạo đủ $safeCount câu hỏi trắc nghiệm với grade = $safeGrade, đúng 4 lựa chọn (options), correctIndex từ 0 đến 3, explanation chi tiết từng bước, difficulty ('standard' hoặc 'advanced') và sourceName.
                $difficultyInstruction
                $exclusionBlock
            """.trimIndent()
        }

        val (jsonText, _) = runWithFallback(
            primary = structuredPrimaryModel,
            fallback = structuredFallbackModel,
            primaryTimeoutMs = STRUCTURE_PRIMARY_TIMEOUT_MS,
            fallbackTimeoutMs = STRUCTURE_FALLBACK_TIMEOUT_MS,
        ) { model ->
            collectModelOutput(model, structurePrompt)
        }

        if (jsonText.isBlank()) {
            throw IllegalStateException("Không nhận được bộ câu hỏi mới từ máy chủ.")
        }

        return parseBundleJson(
            jsonString = jsonText,
            fallbackGrade = safeGrade,
            dateKey = dateKey,
            defaultDifficulty = difficulty,
            defaultSourceLabel = cluster.substringBefore(","),
            webSources = grounded?.sources.orEmpty(),
            searchQueries = grounded?.searchQueries.orEmpty(),
        )
    }

    suspend fun runAiWebResearchAndGenerate(
        query: String,
        grade: Int,
        subject: Subject?,
        includeAdvancedExercises: Boolean = true,
        dateKey: String,
        existingQuestionSnippets: List<String> = emptyList(),
        existingTopicTitles: List<String> = emptyList(),
        onStageProgress: (String) -> Unit = {},
    ): AiResearchResult {
        val safeGrade = grade.coerceIn(1, 12)
        val cluster = SOURCE_CLUSTERS[(System.currentTimeMillis() / 1000L).toInt().mod(SOURCE_CLUSTERS.size)]
        val subjectScope = if (subject != null) {
            "môn ${subject.fullName} (subjectId = '${subject.id}')"
        } else {
            "liên môn Toán, Lý, Hóa, Tiếng Anh, Văn, Sử, Địa phù hợp Lớp $safeGrade"
        }
        val exclusionBlock = buildExclusionInstruction(
            existingQuestions = existingQuestionSnippets,
            existingTopics = existingTopicTitles,
        )
        val cleanQuery = query.trim().ifBlank {
            "Kiến thức mới trọng tâm và bài tập nâng cao Lớp $safeGrade"
        }

        onStageProgress("AI đang tự tìm kiếm trên mạng về \"$cleanQuery\"...")
        val researchPrompt = """
            Bạn là trợ lý giáo dục AI tự động tìm kiếm tài liệu trên Internet cho học sinh Việt Nam Lớp $safeGrade ($subjectScope, ngày $dateKey).
            Hãy tìm kiếm trên Google từ nhiều nguồn giáo dục uy tín ($cluster, SGK GDPT 2018, đề thi HSG & tài liệu cập nhật mới) về yêu cầu sau:
            "$cleanQuery"

            QUY TẮC TRÌNH BÀY (RẤT QUAN TRỌNG):
            - Viết tiếng Việt chuẩn dấu Unicode UTF-8.
            - KHÔNG dùng cú pháp LaTeX ($...$, \frac, \sqrt, \Rightarrow, \le, \ge) hay khối mã code. Hãy viết ký hiệu toán/hóa trực tiếp bằng ký tự phổ thông đẹp mắt (ví dụ: x², √x, Δ = b² − 4ac, ≤, ≥, ≠, ±, ×, ÷, →, ⇒, H₂O, CO₂).

            Hãy trình bày rõ ràng, dễ đọc cho học sinh:
            1. Tóm tắt kiến thức mới / phương pháp giải trọng tâm và lưu ý dễ sai.
            2. Một ví dụ nâng cao có hướng dẫn giải từng bước.
            3. Tổng hợp 2 chuyên đề ngắn và 6 câu hỏi trắc nghiệm nâng cao MỚI (kèm 4 đáp án A/B/C/D, đáp án đúng và lời giải chi tiết).
            $exclusionBlock
        """.trimIndent()

        val grounded = tryWebGroundedSearch(researchPrompt)
        val rawAnswerText = if (grounded != null && grounded.text.isNotBlank()) {
            grounded.text.trim()
        } else {
            onStageProgress("AI đang biên soạn phân tích chi tiết...")
            val fallbackAnswerPrompt = """
                Hãy giải đáp chi tiết và cập nhật kiến thức mới cho học sinh Lớp $safeGrade ($subjectScope) về yêu cầu:
                "$cleanQuery"
                Viết bằng tiếng Việt chuẩn Unicode, dùng ký hiệu toán học phổ thông (x², √x, ≤, ≥, ≠, ⇒, H₂O), KHÔNG dùng LaTeX ($...$, \frac, \sqrt).
                Gồm: (1) Trọng tâm lý thuyết & công thức mới, (2) Phương pháp giải nhanh & bẫy thường gặp, (3) Ví dụ nâng cao giải chi tiết từng bước.
            """.trimIndent()
            val (directAnswer, _) = runWithFallback(
                primary = Firebase.ai.generativeModel(
                    modelName = "gemini-4-hydrogen",
                    generationConfig = searchConfig(ThinkingLevel.LOW),
                ),
                fallback = Firebase.ai.generativeModel(
                    modelName = "gemini-3.5-flash-lite",
                    generationConfig = searchConfig(ThinkingLevel.MINIMAL),
                ),
                primaryTimeoutMs = STRUCTURE_PRIMARY_TIMEOUT_MS,
                fallbackTimeoutMs = STRUCTURE_FALLBACK_TIMEOUT_MS,
            ) { model ->
                collectModelOutput(model, fallbackAnswerPrompt)
            }
            directAnswer.trim()
        }
        val aiAnswerText = StudyTextFormatter.cleanStudyMarkup(rawAnswerText)

        onStageProgress("AI đang chuyển hóa thành kiến thức & bài tập nâng cao không trùng...")
        val diffLabel = if (includeAdvancedExercises) ExerciseDifficulty.ADVANCED else ExerciseDifficulty.STANDARD
        val structurePrompt = """
            Dựa trên nội dung nghiên cứu sau đây cho Lớp $safeGrade ($subjectScope), hãy tạo JSON chuẩn hóa:
            - Tạo 2 chuyên đề kiến thức mới (topics) với isAdvanced = $includeAdvancedExercises, 4-5 keyPoints, example, tip và sourceName.
            - Tạo 4 flashcard ghi nhớ nhanh.
            - Tạo 6 câu hỏi trắc nghiệm (exercises) MỚI HOÀN TOÀN với difficulty = '${diffLabel.id}', đúng 4 options, correctIndex 0..3, explanation chi tiết từng bước, và sourceName.
            $exclusionBlock

            NỘI DUNG NGHIÊN CỨU:
            ${aiAnswerText.take(12_000)}
        """.trimIndent()

        val (jsonText, _) = runWithFallback(
            primary = structuredPrimaryModel,
            fallback = structuredFallbackModel,
            primaryTimeoutMs = STRUCTURE_PRIMARY_TIMEOUT_MS,
            fallbackTimeoutMs = STRUCTURE_FALLBACK_TIMEOUT_MS,
        ) { model ->
            collectModelOutput(model, structurePrompt)
        }

        val bundle = if (jsonText.isNotBlank()) {
            parseBundleJson(
                jsonString = jsonText,
                fallbackGrade = safeGrade,
                dateKey = dateKey,
                defaultDifficulty = diffLabel,
                defaultSourceLabel = "AI Tìm kiếm",
                webSources = grounded?.sources.orEmpty(),
                searchQueries = grounded?.searchQueries.orEmpty(),
            )
        } else {
            OnlineKnowledgeBundle(
                topics = emptyList(),
                flashcards = emptyList(),
                exercises = emptyList(),
                webSources = grounded?.sources.orEmpty(),
                searchQueries = grounded?.searchQueries.orEmpty(),
            )
        }

        return AiResearchResult(
            answerText = aiAnswerText.ifBlank {
                "Đã tổng hợp xong ${bundle.topics.size} chuyên đề và ${bundle.exercises.size} bài tập nâng cao cho Lớp $safeGrade."
            },
            bundle = bundle,
            webSources = grounded?.sources.orEmpty(),
            searchQueries = grounded?.searchQueries.orEmpty(),
        )
    }

    private fun buildExclusionInstruction(
        existingQuestions: List<String> = emptyList(),
        existingTopics: List<String> = emptyList(),
    ): String {
        val qBlock = existingQuestions.filter { it.isNotBlank() }.take(15)
        val tBlock = existingTopics.filter { it.isNotBlank() }.take(10)
        if (qBlock.isEmpty() && tBlock.isEmpty()) return ""
        return buildString {
            appendLine("QUAN TRỌNG — KHÔNG TRÙNG LẶP:")
            if (tBlock.isNotEmpty()) {
                appendLine("- Không tạo lại các chủ đề đã có: ${tBlock.joinToString(" | ") { it.take(60) }}")
            }
            if (qBlock.isNotEmpty()) {
                appendLine("- Tuyệt đối tạo câu hỏi MỚI, không trùng nội dung với các câu sau: ${qBlock.joinToString(" | ") { it.take(80) }}")
            }
        }.trim()
    }

    private fun parseBundleJson(
        jsonString: String,
        fallbackGrade: Int,
        dateKey: String,
        defaultDifficulty: ExerciseDifficulty,
        defaultSourceLabel: String,
        webSources: List<WebSource>,
        searchQueries: List<String>,
    ): OnlineKnowledgeBundle {
        val root = JSONObject(jsonString)
        val now = System.currentTimeMillis()
        val batchSuffix = UUID.randomUUID().toString().take(8)
        val encodedSources = encodeWebSources(webSources)

        val topicsArr = root.optJSONArray("topics")
        val topics = buildList {
            if (topicsArr != null) {
                for (i in 0 until topicsArr.length()) {
                    val obj = topicsArr.optJSONObject(i) ?: continue
                    val subjectId = Subject.fromId(obj.optString("subjectId", Subject.MATH.id)).id
                    val grade = obj.optInt("grade", fallbackGrade).coerceIn(1, 12)
                    val title = StudyTextFormatter.cleanPlainStudyText(obj.optString("title"))
                    val summary = StudyTextFormatter.cleanPlainStudyText(obj.optString("summary"))
                    if (title.isEmpty() || summary.isEmpty()) continue
                    val isAdvanced = obj.optBoolean("isAdvanced", defaultDifficulty == ExerciseDifficulty.ADVANCED)
                    val sourceName = StudyTextFormatter.cleanPlainStudyText(obj.optString("sourceName"))
                        .ifBlank { defaultSourceLabel }
                    val pointsArr = obj.optJSONArray("keyPoints")
                    val points = buildList {
                        if (pointsArr != null) {
                            for (j in 0 until pointsArr.length()) {
                                val p = StudyTextFormatter.cleanPlainStudyText(pointsArr.optString(j))
                                if (p.isNotEmpty()) add(p)
                            }
                        }
                    }
                    add(
                        CachedTopicEntity(
                            id = "online_topic_${dateKey}_${batchSuffix}_$i",
                            subjectId = subjectId,
                            grade = grade,
                            gradeLabel = if (isAdvanced) "Lớp $grade • Nâng cao" else "Lớp $grade • $sourceName",
                            title = title,
                            summary = summary,
                            keyPointsJoined = points.joinToString("\n"),
                            example = StudyTextFormatter.cleanPlainStudyText(obj.optString("example")),
                            tip = StudyTextFormatter.cleanPlainStudyText(obj.optString("tip")),
                            sourcesJoined = encodedSources,
                            fetchedDateKey = dateKey,
                            createdAtMillis = now - i,
                            isAdvanced = isAdvanced,
                            sourceLabel = sourceName,
                            fingerprint = ContentFingerprint.forTopic(subjectId, title),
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
                    val subjectId = Subject.fromId(obj.optString("subjectId", Subject.MATH.id)).id
                    val grade = obj.optInt("grade", fallbackGrade).coerceIn(1, 12)
                    val front = StudyTextFormatter.cleanPlainStudyText(obj.optString("front"))
                    val back = StudyTextFormatter.cleanPlainStudyText(obj.optString("back"))
                    if (front.isEmpty() || back.isEmpty()) continue
                    add(
                        CachedFlashcardEntity(
                            id = "online_fc_${dateKey}_${batchSuffix}_$i",
                            subjectId = subjectId,
                            grade = grade,
                            front = front,
                            back = back,
                            hint = StudyTextFormatter.cleanPlainStudyText(obj.optString("hint")),
                            fetchedDateKey = dateKey,
                            createdAtMillis = now - i,
                            fingerprint = ContentFingerprint.forFlashcard(subjectId, front),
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
                    val subjectId = Subject.fromId(obj.optString("subjectId", Subject.MATH.id)).id
                    val grade = obj.optInt("grade", fallbackGrade).coerceIn(1, 12)
                    val question = StudyTextFormatter.cleanPlainStudyText(obj.optString("question"))
                    val optsArr = obj.optJSONArray("options") ?: continue
                    val options = buildList {
                        for (j in 0 until optsArr.length()) {
                            val opt = StudyTextFormatter.cleanPlainStudyText(optsArr.optString(j))
                            if (opt.isNotEmpty()) add(opt)
                        }
                    }
                    if (question.isEmpty() || options.size < 2) continue
                    val correctIdx = obj.optInt("correctIndex", 0).coerceIn(0, options.lastIndex)
                    val parsedDifficulty = ExerciseDifficulty.fromId(
                        obj.optString("difficulty", defaultDifficulty.id).ifBlank { defaultDifficulty.id }
                    )
                    val sourceName = StudyTextFormatter.cleanPlainStudyText(obj.optString("sourceName"))
                        .ifBlank { defaultSourceLabel }
                    add(
                        CachedExerciseEntity(
                            id = "online_ex_${dateKey}_${batchSuffix}_$i",
                            subjectId = subjectId,
                            grade = grade,
                            question = question,
                            optionsJoined = options.joinToString("\u001F"),
                            correctIndex = correctIdx,
                            explanation = StudyTextFormatter.cleanPlainStudyText(obj.optString("explanation")),
                            sourcesJoined = encodedSources,
                            fetchedDateKey = dateKey,
                            createdAtMillis = now - i,
                            difficulty = parsedDifficulty.id,
                            sourceLabel = sourceName,
                            fingerprint = ContentFingerprint.forExercise(subjectId, question),
                        )
                    )
                }
            }
        }

        return OnlineKnowledgeBundle(
            topics = topics,
            flashcards = flashcards,
            exercises = exercises,
            webSources = webSources,
            searchQueries = searchQueries,
        )
    }

    internal companion object {
        const val TAG = "OnlineKnowledgeSvc"
        const val SEARCH_PRIMARY_TIMEOUT_MS = 15_000L
        const val SEARCH_FALLBACK_TIMEOUT_MS = 18_000L
        const val STRUCTURE_PRIMARY_TIMEOUT_MS = 20_000L
        const val STRUCTURE_FALLBACK_TIMEOUT_MS = 25_000L
        val SOURCE_CLUSTERS = listOf(
            "VietJack, Loigiaihay, SGK Kết nối tri thức",
            "VnDoc, OLM.vn, SGK Chân trời sáng tạo",
            "Tuyensinh247, Hocmai, SGK Cánh diều",
            "Đề thi HSG các tỉnh, Khan Academy Tiếng Việt, Kho đề kiểm tra 15 phút & 45 phút trực tuyến",
        )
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

        internal fun describeThrowableChain(e: Throwable): String {
            val visited = Collections.newSetFromMap(IdentityHashMap<Throwable, Boolean>())
            val parts = mutableListOf<String>()
            var cur: Throwable? = e
            while (cur != null && visited.add(cur)) {
                val name = cur::class.java.simpleName.ifBlank { "Exception" }
                val msg = cur.message?.trim().orEmpty()
                parts.add(if (msg.isNotEmpty()) "$name: $msg" else name)
                cur = cur.cause
            }
            return parts.joinToString(" <- ")
        }

        internal fun isNonTransientAiFailure(e: Throwable): Boolean {
            val visited = Collections.newSetFromMap(IdentityHashMap<Throwable, Boolean>())
            var cur: Throwable? = e
            while (cur != null && visited.add(cur)) {
                if (cur is InvalidAPIKeyException ||
                    cur is UnsupportedUserLocationException ||
                    cur is PromptBlockedException
                ) {
                    return true
                }
                val msg = cur.message.orEmpty().lowercase()
                if ("app check" in msg ||
                    NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg) ||
                    "invalid argument" in msg ||
                    "permission denied" in msg
                ) {
                    return true
                }
                cur = cur.cause
            }
            return false
        }

        internal fun isNetworkOrAuthBlocker(e: Throwable): Boolean {
            val visited = Collections.newSetFromMap(IdentityHashMap<Throwable, Boolean>())
            var cur: Throwable? = e
            while (cur != null && visited.add(cur)) {
                if (cur is UnknownHostException ||
                    cur is ConnectException ||
                    cur is SSLException ||
                    cur is InvalidAPIKeyException
                ) {
                    return true
                }
                val name = cur::class.java.simpleName.lowercase()
                val msg = cur.message.orEmpty().lowercase()
                if ("unresolvedaddress" in name ||
                    "app check" in msg ||
                    NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg) && ("401" in msg || "403" in msg) ||
                    "unable to resolve host" in msg ||
                    "failed to connect" in msg ||
                    "network is unreachable" in msg
                ) {
                    return true
                }
                cur = cur.cause
            }
            return false
        }

        internal fun isTransientAiFailure(e: Exception): Boolean {
            if (isNonTransientAiFailure(e)) {
                return false
            }
            if (e is RequestTimeoutException || e is QuotaExceededException) {
                return true
            }
            if (e is ServerException) {
                val message = e.message.orEmpty().lowercase()
                return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                    TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
            }
            // Firebase AI SDK maps socket timeouts, EOF, SSE framing/serialization glitches, and I/O drops
            // to UnknownException. Allow failover unless the underlying cause is non-transient (400/401/403).
            if (e is UnknownException) {
                return true
            }
            return false
        }
    }
}
