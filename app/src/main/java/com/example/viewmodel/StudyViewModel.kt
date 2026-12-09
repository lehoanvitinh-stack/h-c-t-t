package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CurriculumRepository
import com.example.data.OnlineKnowledgeService
import com.example.data.StudyProgressRepository
import com.example.model.CurriculumFlashcard
import com.example.model.DailyStudyLog
import com.example.model.ExerciseQuestion
import com.example.model.FlashcardMastery
import com.example.model.KnowledgeTopic
import com.example.model.SchoolLevel
import com.example.model.Subject
import com.example.model.UnifiedFlashcard
import com.example.model.UserFlashcard
import com.example.model.UserProfile
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface StudyUiState {
    data object Loading : StudyUiState
    data class Ready(
        val profile: UserProfile,
        val dailyLogs: List<DailyStudyLog>,
        val customFlashcards: List<UserFlashcard>,
        val cardProgress: List<FlashcardMastery>,
        val cachedTopics: List<KnowledgeTopic> = emptyList(),
        val cachedFlashcards: List<CurriculumFlashcard> = emptyList(),
        val cachedExercises: List<ExerciseQuestion> = emptyList(),
    ) : StudyUiState
}

private data class CachedCurriculumBundle(
    val topics: List<KnowledgeTopic>,
    val flashcards: List<CurriculumFlashcard>,
    val exercises: List<ExerciseQuestion>,
)

data class OnlineSyncState(
    val isSyncing: Boolean = false,
    val isGeneratingExercises: Boolean = false,
    val lastSyncedDate: String = "",
    val lastSyncedGrade: Int = 0,
    val errorMessage: String? = null,
    val statusMessage: String? = null,
)

enum class MainTab(val title: String) {
    KNOWLEDGE("Kiến thức"),
    FLASHCARDS("Flashcard"),
    DAILY_EXERCISE("Bài tập"),
    PROGRESS("Tiến độ"),
}

data class DailyQuizSession(
    val title: String,
    val subject: Subject?,
    val questions: List<ExerciseQuestion>,
    val currentIndex: Int = 0,
    val selectedOption: Int? = null,
    val correctCount: Int = 0,
    val finished: Boolean = false,
)

data class StudyFilterState(
    val selectedTab: MainTab = MainTab.KNOWLEDGE,
    val selectedLevel: SchoolLevel = SchoolLevel.CAP_2,
    val selectedSubject: Subject? = null,
    val searchQuery: String = "",
    val openedTopic: KnowledgeTopic? = null,
    val flashcardLevelFilter: SchoolLevel? = null,
    val flashcardSubjectFilter: Subject? = null,
    val flashcardIndex: Int = 0,
    val isCardFlipped: Boolean = false,
    val showCardHint: Boolean = false,
    val quizSession: DailyQuizSession? = null,
    val feedbackBanner: String? = null,
)

class StudyViewModel(
    private val progressRepo: StudyProgressRepository,
    val curriculumRepo: CurriculumRepository,
    private val onlineService: OnlineKnowledgeService,
) : ViewModel() {

    private val _filters = MutableStateFlow(StudyFilterState())
    val filters: StateFlow<StudyFilterState> = _filters.asStateFlow()

    private val _onlineSync = MutableStateFlow(OnlineSyncState())
    val onlineSync: StateFlow<OnlineSyncState> = _onlineSync.asStateFlow()

    private val cachedCurriculumFlow = combine(
        progressRepo.observeCachedTopics(),
        progressRepo.observeCachedFlashcards(),
        progressRepo.observeCachedExercises(),
    ) { topics, flashcards, exercises ->
        CachedCurriculumBundle(
            topics = topics,
            flashcards = flashcards,
            exercises = exercises,
        )
    }

    val uiState: StateFlow<StudyUiState> = combine(
        progressRepo.observeUserProfile(),
        progressRepo.observeDailyLogs(),
        progressRepo.observeCustomFlashcards(),
        progressRepo.observeCardProgress(),
        cachedCurriculumFlow,
    ) { profile, logs, customCards, cardProgress, cached ->
        StudyUiState.Ready(
            profile = profile ?: UserProfile(),
            dailyLogs = logs,
            customFlashcards = customCards,
            cardProgress = cardProgress,
            cachedTopics = cached.topics,
            cachedFlashcards = cached.flashcards,
            cachedExercises = cached.exercises,
        ) as StudyUiState
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = StudyUiState.Loading,
    )

    init {
        viewModelScope.launch {
            progressRepo.ensureUserProfile()
            val profileEntity = progressRepo.getProfileEntityOnce()
            val grade = profileEntity?.gradeLevel ?: 6
            val today = CurriculumRepository.todayDateKey()
            val syncedDate = profileEntity?.lastOnlineSyncDate.orEmpty()
            val syncedGrade = profileEntity?.lastOnlineSyncGrade ?: 0

            _filters.update {
                it.copy(selectedLevel = SchoolLevel.fromGrade(grade))
            }
            _onlineSync.update {
                it.copy(
                    lastSyncedDate = syncedDate,
                    lastSyncedGrade = syncedGrade,
                )
            }

            if (syncedDate != today || syncedGrade != grade) {
                syncOnlineContent(
                    grade = grade,
                    subject = null,
                    customQuery = "",
                    autoTriggered = true,
                )
            }
        }
    }

    fun selectTab(tab: MainTab) {
        _filters.update { it.copy(selectedTab = tab, openedTopic = null) }
    }

    fun selectLevel(level: SchoolLevel) {
        _filters.update { it.copy(selectedLevel = level) }
    }

    fun selectSubject(subject: Subject?) {
        _filters.update { it.copy(selectedSubject = subject) }
    }

    fun updateSearchQuery(query: String) {
        _filters.update { it.copy(searchQuery = query) }
    }

    fun openTopic(topic: KnowledgeTopic?) {
        _filters.update { it.copy(openedTopic = topic) }
    }

    fun setFlashcardFilter(level: SchoolLevel?, subject: Subject?) {
        _filters.update {
            it.copy(
                flashcardLevelFilter = level,
                flashcardSubjectFilter = subject,
                flashcardIndex = 0,
                isCardFlipped = false,
                showCardHint = false,
            )
        }
    }

    fun toggleCardFlip() {
        _filters.update { it.copy(isCardFlipped = !it.isCardFlipped) }
    }

    fun toggleCardHint() {
        _filters.update { it.copy(showCardHint = !it.showCardHint) }
    }

    fun moveFlashcard(delta: Int, deckSize: Int) {
        if (deckSize <= 0) return
        _filters.update { state ->
            val nextIdx = ((state.flashcardIndex + delta) % deckSize + deckSize) % deckSize
            state.copy(
                flashcardIndex = nextIdx,
                isCardFlipped = false,
                showCardHint = false,
            )
        }
    }

    fun buildUnifiedFlashcards(ready: StudyUiState.Ready): List<UnifiedFlashcard> {
        val state = _filters.value
        val masteryMap = ready.cardProgress.associateBy { it.cardKey }
        val curriculumCards = curriculumRepo.getFlashcards(
            level = state.flashcardLevelFilter,
            subject = state.flashcardSubjectFilter,
            cachedFlashcards = ready.cachedFlashcards,
        ).map { card ->
            val progress = masteryMap[card.id]
            UnifiedFlashcard(
                key = card.id,
                subject = card.subject,
                grade = card.grade,
                front = card.front,
                back = card.back,
                hint = card.hint,
                isCustom = false,
                mastered = progress?.mastered ?: false,
                reviewCount = (progress?.reviewCount ?: 0L).toInt(),
            )
        }

        val custom = ready.customFlashcards.filter { card ->
            val levelMatch = state.flashcardLevelFilter == null ||
                SchoolLevel.fromGrade(card.grade.toInt()) == state.flashcardLevelFilter
            val subjectMatch = state.flashcardSubjectFilter == null ||
                card.subjectId == state.flashcardSubjectFilter.id
            levelMatch && subjectMatch
        }.map { card ->
            UnifiedFlashcard(
                key = card.id,
                subject = Subject.fromId(card.subjectId),
                grade = card.grade.toInt(),
                front = card.front,
                back = card.back,
                hint = card.hint,
                isCustom = true,
                mastered = card.mastered,
                reviewCount = card.reviewCount.toInt(),
            )
        }
        return custom + curriculumCards
    }

    fun markFlashcardReviewed(card: UnifiedFlashcard, mastered: Boolean, deckSize: Int) {
        viewModelScope.launch {
            val result = progressRepo.recordFlashcardReview(
                dateKey = CurriculumRepository.todayDateKey(),
                cardKey = card.key,
                subject = card.subject,
                grade = card.grade,
                mastered = mastered,
                isCustom = card.isCustom,
            )
            if (result.isFailure) {
                _filters.update {
                    it.copy(feedbackBanner = "Không thể lưu tiến độ flashcard.")
                }
            } else {
                moveFlashcard(delta = 1, deckSize = deckSize)
            }
        }
    }

    fun createCustomFlashcard(
        subject: Subject,
        grade: Int,
        front: String,
        back: String,
        hint: String,
    ) {
        viewModelScope.launch {
            val result = progressRepo.addCustomFlashcard(
                subject = subject,
                grade = grade,
                front = front,
                back = back,
                hint = hint,
            )
            _filters.update {
                it.copy(
                    flashcardIndex = 0,
                    isCardFlipped = false,
                    feedbackBanner = if (result.isSuccess) {
                        "Đã thêm thẻ ghi nhớ mới!"
                    } else {
                        "Không thể lưu thẻ mới. Vui lòng kiểm tra nội dung."
                    },
                )
            }
        }
    }

    fun deleteCustomFlashcard(cardId: String) {
        viewModelScope.launch {
            val result = progressRepo.deleteCustomFlashcard(cardId)
            _filters.update {
                it.copy(
                    flashcardIndex = 0,
                    isCardFlipped = false,
                    feedbackBanner = if (result.isSuccess) "Đã xóa thẻ ghi nhớ." else "Không thể xóa thẻ.",
                )
            }
        }
    }

    fun startDailyChallenge(grade: Int) {
        val cachedExercises = (uiState.value as? StudyUiState.Ready)?.cachedExercises.orEmpty()
        val questions = curriculumRepo.getDailyChallengeQuestions(
            grade = grade,
            count = 5,
            cachedExercises = cachedExercises,
        )
        _filters.update {
            it.copy(
                selectedTab = MainTab.DAILY_EXERCISE,
                quizSession = DailyQuizSession(
                    title = "Thử thách hằng ngày • Lớp $grade",
                    subject = null,
                    questions = questions,
                ),
            )
        }
    }

    fun startSubjectPractice(subject: Subject, level: SchoolLevel?) {
        val cachedExercises = (uiState.value as? StudyUiState.Ready)?.cachedExercises.orEmpty()
        val questions = curriculumRepo.getSubjectPracticeQuestions(
            subject = subject,
            level = level,
            cachedExercises = cachedExercises,
        )
        _filters.update {
            it.copy(
                selectedTab = MainTab.DAILY_EXERCISE,
                quizSession = DailyQuizSession(
                    title = "Luyện tập ${subject.fullName}",
                    subject = subject,
                    questions = questions,
                ),
            )
        }
    }

    fun syncOnlineContent(
        grade: Int,
        subject: Subject?,
        customQuery: String = "",
        autoTriggered: Boolean = false,
    ) {
        if (_onlineSync.value.isSyncing) return
        val today = CurriculumRepository.todayDateKey()
        val safeGrade = grade.coerceIn(1, 12)
        viewModelScope.launch {
            _onlineSync.update {
                it.copy(
                    isSyncing = true,
                    errorMessage = null,
                    statusMessage = if (customQuery.isNotBlank()) {
                        "Đang tổng hợp kiến thức \"$customQuery\" online..."
                    } else {
                        "Đang cập nhật kiến thức & bài tập online..."
                    },
                )
            }
            try {
                val bundle = onlineService.fetchFreshCurriculumUpdate(
                    grade = safeGrade,
                    subject = subject,
                    customQuery = customQuery,
                    dateKey = today,
                )
                if (bundle.topics.isEmpty() && bundle.flashcards.isEmpty() && bundle.exercises.isEmpty()) {
                    throw IllegalStateException("Không nhận được học liệu hợp lệ từ máy chủ.")
                }
                progressRepo.saveOnlineBundle(bundle)
                progressRepo.markOnlineSynced(today, safeGrade)
                val summaryMsg = "Đã cập nhật ${bundle.topics.size} chuyên đề, ${bundle.flashcards.size} thẻ, ${bundle.exercises.size} bài tập mới!"
                _onlineSync.update {
                    it.copy(
                        isSyncing = false,
                        lastSyncedDate = today,
                        lastSyncedGrade = safeGrade,
                        errorMessage = null,
                        statusMessage = summaryMsg,
                    )
                }
                if (!autoTriggered) {
                    _filters.update { it.copy(feedbackBanner = summaryMsg) }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Online curriculum sync timed out", e)
                val msg = "Kết nối máy chủ bị quá thời gian. Vui lòng thử lại."
                _onlineSync.update {
                    it.copy(isSyncing = false, errorMessage = msg, statusMessage = null)
                }
                if (!autoTriggered) {
                    _filters.update { it.copy(feedbackBanner = msg) }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Online curriculum sync failed", e)
                val msg = e.localizedMessage?.takeIf { it.isNotBlank() }
                    ?: "Không thể cập nhật kiến thức online. Kiểm tra kết nối mạng và thử lại."
                _onlineSync.update {
                    it.copy(isSyncing = false, errorMessage = msg, statusMessage = null)
                }
                if (!autoTriggered) {
                    _filters.update { it.copy(feedbackBanner = msg) }
                }
            }
        }
    }

    fun generateAndStartOnlineQuiz(grade: Int, subject: Subject?) {
        if (_onlineSync.value.isGeneratingExercises) return
        val today = CurriculumRepository.todayDateKey()
        val safeGrade = grade.coerceIn(1, 12)
        viewModelScope.launch {
            _onlineSync.update {
                it.copy(
                    isGeneratingExercises = true,
                    errorMessage = null,
                    statusMessage = "Đang tải bộ câu hỏi mới online...",
                )
            }
            try {
                val bundle = onlineService.fetchFreshExercisesOnly(
                    grade = safeGrade,
                    subject = subject,
                    dateKey = today,
                    count = 5,
                )
                val domainQuestions = bundle.exercises.map { it.toDomain() }
                if (domainQuestions.isEmpty()) {
                    throw IllegalStateException("Không tạo được câu hỏi mới từ máy chủ.")
                }
                progressRepo.saveOnlineBundle(bundle)
                _onlineSync.update {
                    it.copy(
                        isGeneratingExercises = false,
                        errorMessage = null,
                        statusMessage = "Đã tạo bộ ${domainQuestions.size} câu hỏi mới online!",
                    )
                }
                val title = if (subject != null) {
                    "Bài tập mới • ${subject.fullName} (Lớp $safeGrade)"
                } else {
                    "Bộ đề tổng hợp mới • Lớp $safeGrade"
                }
                _filters.update {
                    it.copy(
                        selectedTab = MainTab.DAILY_EXERCISE,
                        quizSession = DailyQuizSession(
                            title = title,
                            subject = subject,
                            questions = domainQuestions,
                        ),
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Online quiz generation timed out", e)
                val msg = "Không kịp tải bộ câu hỏi mới. Vui lòng thử lại."
                _onlineSync.update {
                    it.copy(isGeneratingExercises = false, errorMessage = msg, statusMessage = null)
                }
                _filters.update { it.copy(feedbackBanner = msg) }
            } catch (e: Exception) {
                Log.e(TAG, "Online quiz generation failed", e)
                val msg = e.localizedMessage?.takeIf { it.isNotBlank() }
                    ?: "Không thể tạo bài tập online lúc này. Vui lòng kiểm tra mạng."
                _onlineSync.update {
                    it.copy(isGeneratingExercises = false, errorMessage = msg, statusMessage = null)
                }
                _filters.update { it.copy(feedbackBanner = msg) }
            }
        }
    }

    fun clearOnlineError() {
        _onlineSync.update { it.copy(errorMessage = null) }
    }

    fun selectQuizOption(optionIndex: Int) {
        _filters.update { state ->
            val session = state.quizSession ?: return@update state
            if (session.selectedOption != null || session.finished) return@update state
            val currentQ = session.questions.getOrNull(session.currentIndex) ?: return@update state
            val isCorrect = optionIndex == currentQ.correctIndex
            state.copy(
                quizSession = session.copy(
                    selectedOption = optionIndex,
                    correctCount = session.correctCount + if (isCorrect) 1 else 0,
                )
            )
        }
    }

    fun advanceQuiz() {
        val session = _filters.value.quizSession ?: return
        val nextIndex = session.currentIndex + 1
        if (nextIndex < session.questions.size) {
            _filters.update {
                it.copy(
                    quizSession = session.copy(
                        currentIndex = nextIndex,
                        selectedOption = null,
                    )
                )
            }
        } else {
            val finishedSession = session.copy(finished = true)
            _filters.update { it.copy(quizSession = finishedSession) }
            val inferredSubject = finishedSession.subject
                ?: finishedSession.questions.firstOrNull()?.subject
            viewModelScope.launch {
                val res = progressRepo.recordExerciseSession(
                    dateKey = CurriculumRepository.todayDateKey(),
                    subject = inferredSubject,
                    correctCount = finishedSession.correctCount,
                    totalCount = finishedSession.questions.size,
                    minutesSpent = (finishedSession.questions.size * 2).coerceAtLeast(3),
                )
                if (res.isFailure) {
                    _filters.update {
                        it.copy(feedbackBanner = "Không thể lưu điểm bài tập.")
                    }
                }
            }
        }
    }

    fun closeQuiz() {
        _filters.update { it.copy(quizSession = null) }
    }

    fun updateProfileSettings(displayName: String, grade: Int, goal: Int) {
        viewModelScope.launch {
            val prevGrade = _onlineSync.value.lastSyncedGrade
            val res = progressRepo.updateProfileSettings(displayName, grade, goal)
            _filters.update {
                it.copy(
                    selectedLevel = SchoolLevel.fromGrade(grade),
                    feedbackBanner = if (res.isSuccess) {
                        "Đã cập nhật hồ sơ và mục tiêu hằng ngày."
                    } else {
                        "Không thể cập nhật cài đặt."
                    },
                )
            }
            if (res.isSuccess && prevGrade != grade) {
                syncOnlineContent(
                    grade = grade,
                    subject = null,
                    customQuery = "",
                    autoTriggered = true,
                )
            }
        }
    }

    fun clearBanner() {
        _filters.update { it.copy(feedbackBanner = null) }
    }

    private companion object {
        const val TAG = "StudyViewModel"
    }
}
