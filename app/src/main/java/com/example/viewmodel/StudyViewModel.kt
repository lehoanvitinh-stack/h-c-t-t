package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CurriculumRepository
import com.example.data.NetworkConnectivityObserver
import com.example.data.OnlineKnowledgeService
import com.example.data.StudyProgressRepository
import com.example.model.AiResearchNote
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
import com.example.model.UnifiedFlashcard
import com.example.model.UserFlashcard
import com.example.model.UserProfile
import com.example.model.WebSource
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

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
        val examAttempts: List<ExamAttempt> = emptyList(),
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
    val isOnline: Boolean = true,
    val connectionLabel: String = "Wi-Fi",
    val autoSyncEnabled: Boolean = true,
    val syncIntervalHours: Int = 6,
    val lastSyncedDate: String = "",
    val lastSyncedGrade: Int = 0,
    val lastSyncedTimestampMillis: Long = 0L,
    val errorMessage: String? = null,
    val statusMessage: String? = null,
    val latestSources: List<WebSource> = emptyList(),
    val latestSearchQueries: List<String> = emptyList(),
) {
    fun formattedLastSyncTime(): String {
        if (lastSyncedTimestampMillis <= 0L) return lastSyncedDate
        return SimpleDateFormat("HH:mm • dd/MM", Locale.getDefault())
            .format(Date(lastSyncedTimestampMillis))
    }
}

data class AiResearchState(
    val isSearching: Boolean = false,
    val statusMessage: String? = null,
    val errorMessage: String? = null,
    val history: List<AiResearchNote> = emptyList(),
    val lastGeneratedQuestions: List<ExerciseQuestion> = emptyList(),
    val lastGeneratedGrade: Int = 6,
    val lastGeneratedSubject: Subject? = null,
)

enum class MainTab(val title: String) {
    KNOWLEDGE("Kiến thức"),
    FLASHCARDS("Flashcard"),
    DAILY_EXERCISE("Bài tập"),
    AI_TUTOR("Trợ lý AI"),
    PROGRESS("Tiến độ"),
}

data class DailyQuizSession(
    val title: String,
    val subject: Subject?,
    val grade: Int = 6,
    val mode: QuizMode = QuizMode.DAILY_CHALLENGE,
    val questions: List<ExerciseQuestion>,
    val currentIndex: Int = 0,
    val selectedOption: Int? = null,
    val answers: Map<Int, Int> = emptyMap(),
    val correctCount: Int = 0,
    val remainingSeconds: Int = 0,
    val totalDurationSeconds: Int = 0,
    val finished: Boolean = false,
)

data class StudyFilterState(
    val selectedTab: MainTab = MainTab.KNOWLEDGE,
    val selectedLevel: SchoolLevel = SchoolLevel.CAP_2,
    val selectedGrade: Int? = null,
    val selectedSubject: Subject? = null,
    val searchQuery: String = "",
    val openedTopic: KnowledgeTopic? = null,
    val flashcardLevelFilter: SchoolLevel? = null,
    val flashcardGradeFilter: Int? = null,
    val flashcardSubjectFilter: Subject? = null,
    val flashcardIndex: Int = 0,
    val isCardFlipped: Boolean = false,
    val showCardHint: Boolean = false,
    val exerciseGrade: Int = 6,
    val quizSession: DailyQuizSession? = null,
    val feedbackBanner: String? = null,
)

class StudyViewModel(
    private val progressRepo: StudyProgressRepository,
    val curriculumRepo: CurriculumRepository,
    private val onlineService: OnlineKnowledgeService,
    private val networkObserver: NetworkConnectivityObserver? = null,
    private val onScheduleBackgroundSync: ((Boolean, Int) -> Unit)? = null,
) : ViewModel() {

    private val _filters = MutableStateFlow(StudyFilterState())
    val filters: StateFlow<StudyFilterState> = _filters.asStateFlow()

    private val _onlineSync = MutableStateFlow(OnlineSyncState())
    val onlineSync: StateFlow<OnlineSyncState> = _onlineSync.asStateFlow()

    private val _aiResearch = MutableStateFlow(AiResearchState())
    val aiResearch: StateFlow<AiResearchState> = _aiResearch.asStateFlow()

    private var hasCompletedInitialLoad = false
    private var nextSubjectRotationIndex = 0
    private var nextSourceClusterIndex = 0
    private var lastAutoSyncAttemptMillis = 0L
    private var examTimerJob: Job? = null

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

    private val userProgressBundleFlow = combine(
        progressRepo.observeUserProfile(),
        progressRepo.observeDailyLogs(),
        progressRepo.observeCustomFlashcards(),
        progressRepo.observeCardProgress(),
    ) { profile, logs, customCards, cardProgress ->
        StudyUiState.Ready(
            profile = profile ?: UserProfile(),
            dailyLogs = logs,
            customFlashcards = customCards,
            cardProgress = cardProgress,
        )
    }

    val uiState: StateFlow<StudyUiState> = combine(
        userProgressBundleFlow,
        cachedCurriculumFlow,
        progressRepo.observeExamAttempts(),
    ) { baseReady, cached, examAttempts ->
        baseReady.copy(
            cachedTopics = cached.topics,
            cachedFlashcards = cached.flashcards,
            cachedExercises = cached.exercises,
            examAttempts = examAttempts,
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
            val grade = (profileEntity?.gradeLevel ?: 6).coerceIn(1, 12)
            val today = CurriculumRepository.todayDateKey()
            val syncedDate = profileEntity?.lastOnlineSyncDate.orEmpty()
            val syncedGrade = profileEntity?.lastOnlineSyncGrade ?: 0
            val syncedTs = profileEntity?.lastOnlineSyncTimestampMillis ?: 0L
            val autoSync = profileEntity?.autoSyncEnabled ?: true
            val intervalHours = (profileEntity?.syncIntervalHours ?: 6).coerceIn(1, 24)
            nextSubjectRotationIndex = (profileEntity?.lastSyncedSubjectIndex ?: 0).mod(Subject.entries.size)
            nextSourceClusterIndex = profileEntity?.lastSyncedSubjectIndex ?: 0

            _filters.update {
                it.copy(
                    selectedLevel = SchoolLevel.fromGrade(grade),
                    selectedGrade = grade,
                    exerciseGrade = grade,
                )
            }
            val initialNet = networkObserver?.refreshNow()
            _onlineSync.update {
                it.copy(
                    isOnline = initialNet?.isConnected ?: true,
                    connectionLabel = initialNet?.connectionType?.label ?: "Trực tuyến",
                    autoSyncEnabled = autoSync,
                    syncIntervalHours = intervalHours,
                    lastSyncedDate = syncedDate,
                    lastSyncedGrade = syncedGrade,
                    lastSyncedTimestampMillis = syncedTs,
                )
            }
            onScheduleBackgroundSync?.invoke(autoSync, intervalHours)
            hasCompletedInitialLoad = true

            val isOnlineNow = initialNet?.isConnected ?: true
            val isStale = syncedDate != today || syncedGrade != grade ||
                (syncedTs > 0L && System.currentTimeMillis() - syncedTs >= intervalHours * 3_600_000L)

            if (autoSync && isOnlineNow && isStale) {
                syncOnlineContent(
                    grade = grade,
                    subject = null,
                    customQuery = "",
                    difficulty = ExerciseDifficulty.STANDARD,
                    autoTriggered = true,
                )
            }
        }

        if (networkObserver != null) {
            viewModelScope.launch {
                networkObserver.status.collect { netStatus ->
                    _onlineSync.update {
                        it.copy(
                            isOnline = netStatus.isConnected,
                            connectionLabel = netStatus.connectionType.label,
                        )
                    }
                    if (hasCompletedInitialLoad && netStatus.isConnected) {
                        val syncState = _onlineSync.value
                        val targetGrade = (_filters.value.selectedGrade ?: _filters.value.exerciseGrade).coerceIn(1, 12)
                        val today = CurriculumRepository.todayDateKey()
                        val elapsed = System.currentTimeMillis() - syncState.lastSyncedTimestampMillis
                        val needsRefresh = syncState.lastSyncedDate != today ||
                            syncState.lastSyncedGrade != targetGrade ||
                            elapsed >= syncState.syncIntervalHours * 3_600_000L
                        val autoCooldownPassed = System.currentTimeMillis() - lastAutoSyncAttemptMillis >= AUTO_SYNC_RETRY_COOLDOWN_MS
                        if (syncState.autoSyncEnabled && needsRefresh && !syncState.isSyncing && autoCooldownPassed) {
                            val diff = if (nextSubjectRotationIndex % 2 == 1) {
                                ExerciseDifficulty.ADVANCED
                            } else {
                                ExerciseDifficulty.STANDARD
                            }
                            syncOnlineContent(
                                grade = targetGrade,
                                subject = Subject.entries[nextSubjectRotationIndex],
                                customQuery = "",
                                difficulty = diff,
                                autoTriggered = true,
                            )
                        }
                    }
                }
            }
        }

        // Foreground continuous refresh loop when app stays open (rotating subject, source cluster & difficulty)
        viewModelScope.launch {
            while (isActive) {
                delay(60_000L)
                val syncState = _onlineSync.value
                val liveOnline = networkObserver?.refreshNow()?.isConnected ?: syncState.isOnline
                if (hasCompletedInitialLoad && syncState.autoSyncEnabled && liveOnline && !syncState.isSyncing) {
                    val elapsed = System.currentTimeMillis() - syncState.lastSyncedTimestampMillis
                    val intervalMs = syncState.syncIntervalHours.coerceIn(1, 24) * 3_600_000L
                    if (syncState.lastSyncedTimestampMillis == 0L || elapsed >= intervalMs) {
                        val targetGrade = (_filters.value.selectedGrade ?: _filters.value.exerciseGrade).coerceIn(1, 12)
                        val rotatingSubject = Subject.entries[nextSubjectRotationIndex]
                        val diff = if (nextSubjectRotationIndex % 2 == 1) {
                            ExerciseDifficulty.ADVANCED
                        } else {
                            ExerciseDifficulty.STANDARD
                        }
                        syncOnlineContent(
                            grade = targetGrade,
                            subject = rotatingSubject,
                            customQuery = "",
                            difficulty = diff,
                            autoTriggered = true,
                        )
                    }
                }
            }
        }
    }

    override fun onCleared() {
        examTimerJob?.cancel()
        networkObserver?.unregister()
        super.onCleared()
    }

    fun selectTab(tab: MainTab) {
        _filters.update { it.copy(selectedTab = tab, openedTopic = null) }
    }

    fun selectLevel(level: SchoolLevel) {
        _filters.update { state ->
            val keepGrade = state.selectedGrade?.takeIf { it in level.grades }
            state.copy(selectedLevel = level, selectedGrade = keepGrade)
        }
    }

    fun selectGrade(grade: Int?) {
        _filters.update { state ->
            val updatedLevel = if (grade != null) SchoolLevel.fromGrade(grade) else state.selectedLevel
            state.copy(selectedLevel = updatedLevel, selectedGrade = grade)
        }
    }

    fun selectExerciseGrade(grade: Int) {
        _filters.update { it.copy(exerciseGrade = grade.coerceIn(1, 12)) }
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

    fun setFlashcardFilter(level: SchoolLevel?, grade: Int?, subject: Subject?) {
        _filters.update {
            val resolvedLevel = if (grade != null) SchoolLevel.fromGrade(grade) else level
            it.copy(
                flashcardLevelFilter = resolvedLevel,
                flashcardGradeFilter = grade?.takeIf { g -> resolvedLevel == null || g in resolvedLevel.grades },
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
            grade = state.flashcardGradeFilter,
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
            val cardGrade = card.grade.toInt()
            val levelMatch = state.flashcardLevelFilter == null ||
                SchoolLevel.fromGrade(cardGrade) == state.flashcardLevelFilter
            val gradeMatch = state.flashcardGradeFilter == null || cardGrade == state.flashcardGradeFilter
            val subjectMatch = state.flashcardSubjectFilter == null ||
                card.subjectId == state.flashcardSubjectFilter.id
            levelMatch && gradeMatch && subjectMatch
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
        examTimerJob?.cancel()
        val safeGrade = grade.coerceIn(1, 12)
        val cachedExercises = (uiState.value as? StudyUiState.Ready)?.cachedExercises.orEmpty()
        val questions = curriculumRepo.getDailyChallengeQuestions(
            grade = safeGrade,
            count = 5,
            cachedExercises = cachedExercises,
        )
        _filters.update {
            it.copy(
                selectedTab = MainTab.DAILY_EXERCISE,
                exerciseGrade = safeGrade,
                quizSession = DailyQuizSession(
                    title = "Thử thách hằng ngày • Lớp $safeGrade",
                    subject = null,
                    grade = safeGrade,
                    mode = QuizMode.DAILY_CHALLENGE,
                    questions = questions,
                ),
            )
        }
    }

    fun startSubjectPractice(subject: Subject, level: SchoolLevel?, grade: Int? = null) {
        examTimerJob?.cancel()
        val safeGrade = (grade ?: _filters.value.exerciseGrade).coerceIn(1, 12)
        val cachedExercises = (uiState.value as? StudyUiState.Ready)?.cachedExercises.orEmpty()
        val questions = curriculumRepo.getSubjectPracticeQuestions(
            subject = subject,
            level = level,
            grade = grade,
            cachedExercises = cachedExercises,
        )
        val gradeText = if (grade != null) " • Lớp $grade" else ""
        _filters.update {
            it.copy(
                selectedTab = MainTab.DAILY_EXERCISE,
                quizSession = DailyQuizSession(
                    title = "Luyện tập ${subject.fullName}$gradeText",
                    subject = subject,
                    grade = safeGrade,
                    mode = QuizMode.SUBJECT_PRACTICE,
                    questions = questions,
                ),
            )
        }
    }

    fun startAdvancedPractice(grade: Int, subject: Subject? = null) {
        examTimerJob?.cancel()
        val safeGrade = grade.coerceIn(1, 12)
        val cachedExercises = (uiState.value as? StudyUiState.Ready)?.cachedExercises.orEmpty()
        val questions = curriculumRepo.getAdvancedPracticeQuestions(
            grade = safeGrade,
            subject = subject,
            count = 8,
            cachedExercises = cachedExercises,
        )
        val title = if (subject != null) {
            "Bài tập Nâng cao • ${subject.fullName} (Lớp $safeGrade)"
        } else {
            "Bài tập Nâng cao tổng hợp • Lớp $safeGrade"
        }
        _filters.update {
            it.copy(
                selectedTab = MainTab.DAILY_EXERCISE,
                exerciseGrade = safeGrade,
                quizSession = DailyQuizSession(
                    title = title,
                    subject = subject,
                    grade = safeGrade,
                    mode = QuizMode.ADVANCED_PRACTICE,
                    questions = questions,
                ),
            )
        }
    }

    fun startTimedExam(mode: QuizMode, grade: Int, subject: Subject? = null) {
        val safeMode = if (mode.isTimedExam) mode else QuizMode.EXAM_15_MIN
        val safeGrade = grade.coerceIn(1, 12)
        val cachedExercises = (uiState.value as? StudyUiState.Ready)?.cachedExercises.orEmpty()
        val questions = curriculumRepo.getTimedExamQuestions(
            mode = safeMode,
            grade = safeGrade,
            subject = subject,
            cachedExercises = cachedExercises,
        )
        launchTimedExamSession(
            mode = safeMode,
            grade = safeGrade,
            subject = subject,
            questions = questions,
        )
    }

    private fun launchTimedExamSession(
        mode: QuizMode,
        grade: Int,
        subject: Subject?,
        questions: List<ExerciseQuestion>,
    ) {
        examTimerJob?.cancel()
        val totalSeconds = mode.durationMinutes * 60
        val subjectLabel = subject?.fullName ?: "Tổng hợp 7 môn"
        val title = "${mode.label} • $subjectLabel (Lớp $grade)"
        _filters.update {
            it.copy(
                selectedTab = MainTab.DAILY_EXERCISE,
                exerciseGrade = grade,
                quizSession = DailyQuizSession(
                    title = title,
                    subject = subject,
                    grade = grade,
                    mode = mode,
                    questions = questions,
                    remainingSeconds = totalSeconds,
                    totalDurationSeconds = totalSeconds,
                ),
            )
        }
        examTimerJob = viewModelScope.launch {
            while (isActive) {
                delay(1000L)
                val session = _filters.value.quizSession ?: break
                if (session.finished || !session.mode.isTimedExam) break
                val nextRemaining = (session.remainingSeconds - 1).coerceAtLeast(0)
                if (nextRemaining == 0) {
                    _filters.update { state ->
                        val cur = state.quizSession ?: return@update state
                        state.copy(quizSession = cur.copy(remainingSeconds = 0))
                    }
                    submitTimedExam()
                    break
                } else {
                    _filters.update { state ->
                        val cur = state.quizSession ?: return@update state
                        state.copy(quizSession = cur.copy(remainingSeconds = nextRemaining))
                    }
                }
            }
        }
    }

    fun startQuizFromQuestions(
        title: String,
        subject: Subject?,
        grade: Int,
        mode: QuizMode,
        questions: List<ExerciseQuestion>,
    ) {
        if (questions.isEmpty()) return
        examTimerJob?.cancel()
        val safeGrade = grade.coerceIn(1, 12)
        if (mode.isTimedExam) {
            launchTimedExamSession(mode, safeGrade, subject, questions)
        } else {
            _filters.update {
                it.copy(
                    selectedTab = MainTab.DAILY_EXERCISE,
                    exerciseGrade = safeGrade,
                    quizSession = DailyQuizSession(
                        title = title,
                        subject = subject,
                        grade = safeGrade,
                        mode = mode,
                        questions = questions,
                    ),
                )
            }
        }
    }

    fun updateAutoSyncSettings(enabled: Boolean, intervalHours: Int) {
        val safeHours = intervalHours.coerceIn(1, 24)
        viewModelScope.launch {
            val res = progressRepo.updateAutoSyncSettings(enabled, safeHours)
            if (res.isSuccess) {
                _onlineSync.update {
                    it.copy(
                        autoSyncEnabled = enabled,
                        syncIntervalHours = safeHours,
                    )
                }
                onScheduleBackgroundSync?.invoke(enabled, safeHours)
                _filters.update {
                    it.copy(
                        feedbackBanner = if (enabled) {
                            "Đã bật tự động cập nhật mỗi $safeHours giờ khi có Internet."
                        } else {
                            "Đã tắt tự động cập nhật nền."
                        }
                    )
                }
            }
        }
    }

    fun syncOnlineContent(
        grade: Int,
        subject: Subject?,
        customQuery: String = "",
        difficulty: ExerciseDifficulty = ExerciseDifficulty.STANDARD,
        autoTriggered: Boolean = false,
    ) {
        if (_onlineSync.value.isSyncing) return
        val liveNet = networkObserver?.refreshNow()
        if (autoTriggered && liveNet != null && !liveNet.isConnected) {
            _onlineSync.update {
                it.copy(
                    isOnline = false,
                    connectionLabel = liveNet.connectionType.label,
                )
            }
            return
        }

        if (autoTriggered) {
            lastAutoSyncAttemptMillis = System.currentTimeMillis()
        }
        val today = CurriculumRepository.todayDateKey()
        val safeGrade = grade.coerceIn(1, 12)
        val clusterIndex = nextSourceClusterIndex++
        viewModelScope.launch {
            _onlineSync.update {
                it.copy(
                    isSyncing = true,
                    errorMessage = null,
                    statusMessage = if (customQuery.isNotBlank()) {
                        "Đang tìm kiếm đa nguồn về \"$customQuery\" (Lớp $safeGrade)..."
                    } else {
                        "Đang tìm & gom học liệu mới không trùng cho Lớp $safeGrade..."
                    },
                )
            }
            try {
                val recentQuestions = progressRepo.getRecentQuestionsForGrade(safeGrade)
                val recentTopics = progressRepo.getRecentTopicTitlesForGrade(safeGrade)
                val bundle = onlineService.fetchFreshCurriculumUpdate(
                    grade = safeGrade,
                    subject = subject,
                    customQuery = customQuery,
                    dateKey = today,
                    difficulty = difficulty,
                    sourceClusterIndex = clusterIndex,
                    existingQuestionSnippets = recentQuestions,
                    existingTopicTitles = recentTopics,
                    onStageProgress = { msg ->
                        _onlineSync.update { it.copy(statusMessage = msg) }
                    },
                )
                if (bundle.topics.isEmpty() && bundle.flashcards.isEmpty() && bundle.exercises.isEmpty()) {
                    throw IllegalStateException("Không nhận được học liệu hợp lệ từ nguồn mạng.")
                }
                val savedStats = progressRepo.saveOnlineBundle(
                    bundle = bundle,
                    bundledTopicFingerprints = curriculumRepo.bundledTopicFingerprints,
                    bundledExerciseFingerprints = curriculumRepo.bundledExerciseFingerprints,
                )
                val now = System.currentTimeMillis()
                nextSubjectRotationIndex = (nextSubjectRotationIndex + 1) % Subject.entries.size
                progressRepo.markOnlineSynced(
                    dateKey = today,
                    grade = safeGrade,
                    timestampMillis = now,
                    nextSubjectIndex = nextSubjectRotationIndex,
                )
                val sourceCount = bundle.webSources.size
                val sourceSuffix = if (sourceCount > 0) " từ $sourceCount nguồn web" else ""
                val dedupSuffix = if (savedStats.skippedDuplicates > 0) {
                    " (đã lọc ${savedStats.skippedDuplicates} mục trùng)"
                } else {
                    ""
                }
                val summaryMsg =
                    "Đã thêm ${savedStats.addedTopics} chuyên đề, ${savedStats.addedFlashcards} thẻ, ${savedStats.addedExercises} bài tập mới Lớp $safeGrade$sourceSuffix$dedupSuffix!"
                val refreshedNet = networkObserver?.refreshNow()
                _onlineSync.update { state ->
                    state.copy(
                        isSyncing = false,
                        isOnline = true,
                        connectionLabel = if (refreshedNet?.isConnected == true) refreshedNet.connectionType.label else "Trực tuyến",
                        lastSyncedDate = today,
                        lastSyncedGrade = safeGrade,
                        lastSyncedTimestampMillis = now,
                        errorMessage = null,
                        statusMessage = summaryMsg,
                        latestSources = if (bundle.webSources.isNotEmpty()) bundle.webSources else state.latestSources,
                        latestSearchQueries = if (bundle.searchQueries.isNotEmpty()) bundle.searchQueries else state.latestSearchQueries,
                    )
                }
                if (!autoTriggered) {
                    _filters.update { it.copy(feedbackBanner = summaryMsg) }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Online curriculum sync timed out", e)
                val msg = "Kết nối mạng chậm hoặc máy chủ phản hồi quá lâu. Vui lòng thử lại."
                _onlineSync.update {
                    it.copy(isSyncing = false, errorMessage = msg, statusMessage = null)
                }
                if (!autoTriggered) {
                    _filters.update { it.copy(feedbackBanner = msg) }
                }
            } catch (e: Exception) {
                Log.e(
                    TAG,
                    "Online curriculum sync failed (${OnlineKnowledgeService.describeThrowableChain(e)})",
                    e,
                )
                val msg = formatNetworkError(e)
                val refreshedNet = networkObserver?.refreshNow()
                _onlineSync.update {
                    it.copy(
                        isSyncing = false,
                        isOnline = refreshedNet?.isConnected ?: it.isOnline,
                        connectionLabel = refreshedNet?.connectionType?.label ?: it.connectionLabel,
                        errorMessage = msg,
                        statusMessage = null,
                    )
                }
                if (!autoTriggered) {
                    _filters.update { it.copy(feedbackBanner = msg) }
                }
            }
        }
    }

    fun generateAndStartOnlineQuiz(
        grade: Int,
        subject: Subject?,
        difficulty: ExerciseDifficulty = ExerciseDifficulty.STANDARD,
    ) {
        if (_onlineSync.value.isGeneratingExercises) return
        val today = CurriculumRepository.todayDateKey()
        val safeGrade = grade.coerceIn(1, 12)
        val clusterIndex = nextSourceClusterIndex++
        viewModelScope.launch {
            val levelText = if (difficulty == ExerciseDifficulty.ADVANCED) "nâng cao " else ""
            _onlineSync.update {
                it.copy(
                    isGeneratingExercises = true,
                    errorMessage = null,
                    statusMessage = "Đang tìm & gom bài tập ${levelText}Lớp $safeGrade không trùng từ nhiều nguồn...",
                )
            }
            try {
                val existingSnippets = progressRepo.getRecentQuestionsForGrade(safeGrade)
                val bundle = onlineService.fetchFreshExercisesOnly(
                    grade = safeGrade,
                    subject = subject,
                    dateKey = today,
                    count = if (difficulty == ExerciseDifficulty.ADVANCED) 8 else 6,
                    difficulty = difficulty,
                    sourceClusterIndex = clusterIndex,
                    existingQuestionSnippets = existingSnippets,
                    onStageProgress = { msg ->
                        _onlineSync.update { it.copy(statusMessage = msg) }
                    },
                )
                val domainQuestions = bundle.exercises.map { it.toDomain() }
                if (domainQuestions.isEmpty()) {
                    throw IllegalStateException("Không gom được câu hỏi mới từ các nguồn trên mạng.")
                }
                val savedStats = progressRepo.saveOnlineBundle(
                    bundle = bundle,
                    bundledTopicFingerprints = curriculumRepo.bundledTopicFingerprints,
                    bundledExerciseFingerprints = curriculumRepo.bundledExerciseFingerprints,
                )
                val now = System.currentTimeMillis()
                progressRepo.markOnlineSynced(
                    dateKey = today,
                    grade = safeGrade,
                    timestampMillis = now,
                )
                val sourceSuffix = if (bundle.webSources.isNotEmpty()) " (${bundle.webSources.size} nguồn web)" else ""
                val refreshedNet = networkObserver?.refreshNow()
                _onlineSync.update { state ->
                    state.copy(
                        isGeneratingExercises = false,
                        isOnline = true,
                        connectionLabel = if (refreshedNet?.isConnected == true) refreshedNet.connectionType.label else "Trực tuyến",
                        lastSyncedDate = today,
                        lastSyncedGrade = safeGrade,
                        lastSyncedTimestampMillis = now,
                        errorMessage = null,
                        statusMessage = "Đã gom ${savedStats.addedExercises} câu mới (lọc ${savedStats.skippedDuplicates} trùng) Lớp $safeGrade$sourceSuffix!",
                        latestSources = if (bundle.webSources.isNotEmpty()) bundle.webSources else state.latestSources,
                        latestSearchQueries = if (bundle.searchQueries.isNotEmpty()) bundle.searchQueries else state.latestSearchQueries,
                    )
                }
                val mode = if (difficulty == ExerciseDifficulty.ADVANCED) {
                    QuizMode.ADVANCED_PRACTICE
                } else {
                    QuizMode.DAILY_CHALLENGE
                }
                val title = when {
                    difficulty == ExerciseDifficulty.ADVANCED && subject != null ->
                        "Bài tập Nâng cao • ${subject.fullName} (Lớp $safeGrade)"
                    difficulty == ExerciseDifficulty.ADVANCED ->
                        "Bài tập Nâng cao từ mạng • Lớp $safeGrade"
                    subject != null ->
                        "Bài tập nguồn mạng • ${subject.fullName} (Lớp $safeGrade)"
                    else ->
                        "Bộ đề tổng hợp từ mạng • Lớp $safeGrade"
                }
                examTimerJob?.cancel()
                _filters.update {
                    it.copy(
                        selectedTab = MainTab.DAILY_EXERCISE,
                        exerciseGrade = safeGrade,
                        quizSession = DailyQuizSession(
                            title = title,
                            subject = subject,
                            grade = safeGrade,
                            mode = mode,
                            questions = domainQuestions,
                        ),
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Online quiz generation timed out", e)
                val msg = "Không kịp tải bài tập trên mạng. Vui lòng thử lại."
                _onlineSync.update {
                    it.copy(isGeneratingExercises = false, errorMessage = msg, statusMessage = null)
                }
                _filters.update { it.copy(feedbackBanner = msg) }
            } catch (e: Exception) {
                Log.e(
                    TAG,
                    "Online quiz generation failed (${OnlineKnowledgeService.describeThrowableChain(e)})",
                    e,
                )
                val msg = formatNetworkError(e)
                val refreshedNet = networkObserver?.refreshNow()
                _onlineSync.update {
                    it.copy(
                        isGeneratingExercises = false,
                        isOnline = refreshedNet?.isConnected ?: it.isOnline,
                        connectionLabel = refreshedNet?.connectionType?.label ?: it.connectionLabel,
                        errorMessage = msg,
                        statusMessage = null,
                    )
                }
                _filters.update { it.copy(feedbackBanner = msg) }
            }
        }
    }

    fun generateAndStartOnlineExam(
        mode: QuizMode,
        grade: Int,
        subject: Subject?,
    ) {
        if (_onlineSync.value.isGeneratingExercises) return
        val safeMode = if (mode.isTimedExam) mode else QuizMode.EXAM_15_MIN
        val today = CurriculumRepository.todayDateKey()
        val safeGrade = grade.coerceIn(1, 12)
        val clusterIndex = nextSourceClusterIndex++
        viewModelScope.launch {
            _onlineSync.update {
                it.copy(
                    isGeneratingExercises = true,
                    errorMessage = null,
                    statusMessage = "Đang tìm & gom đề ${safeMode.label} Lớp $safeGrade từ nhiều nguồn...",
                )
            }
            try {
                val existingSnippets = progressRepo.getRecentQuestionsForGrade(safeGrade)
                val fetchCount = if (safeMode == QuizMode.EXAM_45_MIN) 14 else 10
                val bundle = onlineService.fetchFreshExercisesOnly(
                    grade = safeGrade,
                    subject = subject,
                    dateKey = today,
                    count = fetchCount,
                    difficulty = ExerciseDifficulty.STANDARD,
                    sourceClusterIndex = clusterIndex,
                    existingQuestionSnippets = existingSnippets,
                    onStageProgress = { msg ->
                        _onlineSync.update { it.copy(statusMessage = msg) }
                    },
                )
                val freshQuestions = bundle.exercises.map { it.toDomain() }
                val savedStats = progressRepo.saveOnlineBundle(
                    bundle = bundle,
                    bundledTopicFingerprints = curriculumRepo.bundledTopicFingerprints,
                    bundledExerciseFingerprints = curriculumRepo.bundledExerciseFingerprints,
                )
                val cachedNow = (uiState.value as? StudyUiState.Ready)?.cachedExercises.orEmpty()
                val examQuestions = curriculumRepo.getTimedExamQuestions(
                    mode = safeMode,
                    grade = safeGrade,
                    subject = subject,
                    cachedExercises = freshQuestions + cachedNow,
                )
                if (examQuestions.isEmpty()) {
                    throw IllegalStateException("Chưa đủ câu hỏi để khởi tạo đề thi.")
                }
                val now = System.currentTimeMillis()
                progressRepo.markOnlineSynced(
                    dateKey = today,
                    grade = safeGrade,
                    timestampMillis = now,
                )
                val refreshedNet = networkObserver?.refreshNow()
                _onlineSync.update { state ->
                    state.copy(
                        isGeneratingExercises = false,
                        isOnline = true,
                        connectionLabel = if (refreshedNet?.isConnected == true) refreshedNet.connectionType.label else "Trực tuyến",
                        lastSyncedDate = today,
                        lastSyncedGrade = safeGrade,
                        lastSyncedTimestampMillis = now,
                        errorMessage = null,
                        statusMessage = "Đã tạo đề ${safeMode.label} với ${savedStats.addedExercises} câu mới tinh!",
                        latestSources = if (bundle.webSources.isNotEmpty()) bundle.webSources else state.latestSources,
                        latestSearchQueries = if (bundle.searchQueries.isNotEmpty()) bundle.searchQueries else state.latestSearchQueries,
                    )
                }
                launchTimedExamSession(
                    mode = safeMode,
                    grade = safeGrade,
                    subject = subject,
                    questions = examQuestions,
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Online exam generation timed out", e)
                val msg = "Không kịp tải đề kiểm tra trên mạng. Vui lòng thử lại."
                _onlineSync.update {
                    it.copy(isGeneratingExercises = false, errorMessage = msg, statusMessage = null)
                }
                _filters.update { it.copy(feedbackBanner = msg) }
            } catch (e: Exception) {
                Log.e(
                    TAG,
                    "Online exam generation failed (${OnlineKnowledgeService.describeThrowableChain(e)})",
                    e,
                )
                val msg = formatNetworkError(e)
                val refreshedNet = networkObserver?.refreshNow()
                _onlineSync.update {
                    it.copy(
                        isGeneratingExercises = false,
                        isOnline = refreshedNet?.isConnected ?: it.isOnline,
                        connectionLabel = refreshedNet?.connectionType?.label ?: it.connectionLabel,
                        errorMessage = msg,
                        statusMessage = null,
                    )
                }
                _filters.update { it.copy(feedbackBanner = msg) }
            }
        }
    }

    fun runAiWebResearch(
        query: String,
        grade: Int,
        subject: Subject?,
        includeAdvanced: Boolean,
    ) {
        if (_aiResearch.value.isSearching) return
        val today = CurriculumRepository.todayDateKey()
        val safeGrade = grade.coerceIn(1, 12)
        val trimmedQuery = query.trim().ifBlank {
            val subjectText = subject?.fullName ?: "các môn trọng tâm"
            "Tìm kiến thức mới và bài tập nâng cao $subjectText Lớp $safeGrade"
        }
        viewModelScope.launch {
            _aiResearch.update {
                it.copy(
                    isSearching = true,
                    errorMessage = null,
                    statusMessage = "AI đang tự tìm kiếm trên mạng về \"$trimmedQuery\"...",
                )
            }
            try {
                val existingQuestions = progressRepo.getRecentQuestionsForGrade(safeGrade)
                val existingTopics = progressRepo.getRecentTopicTitlesForGrade(safeGrade)
                val result = onlineService.runAiWebResearchAndGenerate(
                    query = trimmedQuery,
                    grade = safeGrade,
                    subject = subject,
                    includeAdvancedExercises = includeAdvanced,
                    dateKey = today,
                    existingQuestionSnippets = existingQuestions,
                    existingTopicTitles = existingTopics,
                    onStageProgress = { msg ->
                        _aiResearch.update { it.copy(statusMessage = msg) }
                    },
                )
                val savedStats = progressRepo.saveOnlineBundle(
                    bundle = result.bundle,
                    bundledTopicFingerprints = curriculumRepo.bundledTopicFingerprints,
                    bundledExerciseFingerprints = curriculumRepo.bundledExerciseFingerprints,
                )
                val note = AiResearchNote(
                    id = "ai_${UUID.randomUUID().toString().take(8)}",
                    query = trimmedQuery,
                    grade = safeGrade,
                    subject = subject,
                    answerText = result.answerText,
                    sources = result.webSources,
                    searchQueries = result.searchQueries,
                    topicsCreated = savedStats.addedTopics,
                    exercisesCreated = savedStats.addedExercises,
                    createdAtMillis = System.currentTimeMillis(),
                )
                val generatedQuestions = result.bundle.exercises.map { it.toDomain() }
                val summaryBanner =
                    "AI đã tổng hợp ${savedStats.addedTopics} chuyên đề & ${savedStats.addedExercises} bài tập mới Lớp $safeGrade!"
                val refreshedNet = networkObserver?.refreshNow()
                _aiResearch.update { cur ->
                    cur.copy(
                        isSearching = false,
                        statusMessage = summaryBanner,
                        errorMessage = null,
                        history = (listOf(note) + cur.history).take(15),
                        lastGeneratedQuestions = generatedQuestions,
                        lastGeneratedGrade = safeGrade,
                        lastGeneratedSubject = subject,
                    )
                }
                _onlineSync.update { sync ->
                    sync.copy(
                        isOnline = true,
                        connectionLabel = if (refreshedNet?.isConnected == true) refreshedNet.connectionType.label else sync.connectionLabel,
                        latestSources = if (result.webSources.isNotEmpty()) result.webSources else sync.latestSources,
                        latestSearchQueries = if (result.searchQueries.isNotEmpty()) result.searchQueries else sync.latestSearchQueries,
                    )
                }
                _filters.update { it.copy(feedbackBanner = summaryBanner) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI web research timed out", e)
                val msg = "AI tìm kiếm quá thời gian phản hồi. Vui lòng thử lại."
                _aiResearch.update {
                    it.copy(isSearching = false, errorMessage = msg, statusMessage = null)
                }
            } catch (e: Exception) {
                Log.e(
                    TAG,
                    "AI web research failed (${OnlineKnowledgeService.describeThrowableChain(e)})",
                    e,
                )
                val msg = formatNetworkError(e)
                _aiResearch.update {
                    it.copy(isSearching = false, errorMessage = msg, statusMessage = null)
                }
            }
        }
    }

    fun clearAiResearchError() {
        _aiResearch.update { it.copy(errorMessage = null) }
    }

    fun clearOnlineError() {
        _onlineSync.update { it.copy(errorMessage = null) }
    }

    fun selectQuizOption(optionIndex: Int) {
        _filters.update { state ->
            val session = state.quizSession ?: return@update state
            if (session.finished) return@update state
            val currentQ = session.questions.getOrNull(session.currentIndex) ?: return@update state
            if (session.mode.isTimedExam) {
                val updatedAnswers = session.answers + (session.currentIndex to optionIndex)
                state.copy(
                    quizSession = session.copy(
                        selectedOption = optionIndex,
                        answers = updatedAnswers,
                    )
                )
            } else {
                if (session.selectedOption != null) return@update state
                val isCorrect = optionIndex == currentQ.correctIndex
                val updatedAnswers = session.answers + (session.currentIndex to optionIndex)
                state.copy(
                    quizSession = session.copy(
                        selectedOption = optionIndex,
                        answers = updatedAnswers,
                        correctCount = session.correctCount + if (isCorrect) 1 else 0,
                    )
                )
            }
        }
    }

    fun jumpToQuestion(index: Int) {
        _filters.update { state ->
            val session = state.quizSession ?: return@update state
            if (session.questions.isEmpty()) return@update state
            val safeIndex = index.coerceIn(0, session.questions.lastIndex)
            state.copy(
                quizSession = session.copy(
                    currentIndex = safeIndex,
                    selectedOption = session.answers[safeIndex],
                )
            )
        }
    }

    fun advanceQuiz() {
        val session = _filters.value.quizSession ?: return
        val nextIndex = session.currentIndex + 1
        if (nextIndex < session.questions.size) {
            _filters.update { state ->
                val cur = state.quizSession ?: return@update state
                state.copy(
                    quizSession = cur.copy(
                        currentIndex = nextIndex,
                        selectedOption = cur.answers[nextIndex],
                    )
                )
            }
        } else if (session.mode.isTimedExam) {
            submitTimedExam()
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

    fun submitTimedExam() {
        examTimerJob?.cancel()
        val session = _filters.value.quizSession ?: return
        if (session.finished) return
        val correct = session.questions.indices.count { idx ->
            session.answers[idx] == session.questions[idx].correctIndex
        }
        val finishedSession = session.copy(
            correctCount = correct,
            finished = true,
        )
        _filters.update { it.copy(quizSession = finishedSession) }

        val elapsedSeconds = (session.totalDurationSeconds - session.remainingSeconds)
            .coerceAtLeast(10)
        viewModelScope.launch {
            val res = progressRepo.recordExamAttempt(
                dateKey = CurriculumRepository.todayDateKey(),
                examMode = session.mode,
                subject = session.subject,
                grade = session.grade,
                correctCount = correct,
                totalCount = session.questions.size,
                durationSeconds = elapsedSeconds,
            )
            if (res.isFailure) {
                _filters.update {
                    it.copy(feedbackBanner = "Không thể lưu kết quả bài kiểm tra.")
                }
            }
        }
    }

    fun closeQuiz() {
        examTimerJob?.cancel()
        _filters.update { it.copy(quizSession = null) }
    }

    fun updateProfileSettings(displayName: String, grade: Int, goal: Int) {
        val safeGrade = grade.coerceIn(1, 12)
        viewModelScope.launch {
            val prevGrade = _onlineSync.value.lastSyncedGrade
            val res = progressRepo.updateProfileSettings(displayName, safeGrade, goal)
            _filters.update {
                it.copy(
                    selectedLevel = SchoolLevel.fromGrade(safeGrade),
                    selectedGrade = safeGrade,
                    exerciseGrade = safeGrade,
                    feedbackBanner = if (res.isSuccess) {
                        "Đã cập nhật hồ sơ Lớp $safeGrade và mục tiêu hằng ngày."
                    } else {
                        "Không thể cập nhật cài đặt."
                    },
                )
            }
            if (res.isSuccess && prevGrade != safeGrade) {
                syncOnlineContent(
                    grade = safeGrade,
                    subject = null,
                    customQuery = "",
                    difficulty = ExerciseDifficulty.STANDARD,
                    autoTriggered = true,
                )
            }
        }
    }

    fun clearBanner() {
        _filters.update { it.copy(feedbackBanner = null) }
    }

    internal companion object {
        const val TAG = "StudyViewModel"
        const val AUTO_SYNC_RETRY_COOLDOWN_MS = 45_000L

        internal fun formatNetworkError(e: Throwable): String {
            val chain = OnlineKnowledgeService.describeThrowableChain(e)
            val lower = chain.lowercase()
            return when {
                "unknownhost" in lower ||
                    "unable to resolve host" in lower ||
                    "unresolvedaddress" in lower ||
                    "connectexception" in lower ||
                    "failed to connect" in lower ||
                    "network is unreachable" in lower ->
                    "Không thể kết nối mạng hoặc DNS chưa sẵn sàng. Kiểm tra Wi-Fi/LAN và thử lại."
                "ssl" in lower || "certpath" in lower || "trust anchor" in lower ->
                    "Kết nối bảo mật HTTPS/SSL bị gián đoạn. Kiểm tra ngày giờ thiết bị hoặc mạng và thử lại."
                "app check" in lower || "403" in lower || "401" in lower ->
                    "Xác thực kết nối máy chủ chưa hoàn tất (403). Vui lòng mở lại ứng dụng hoặc thử lại sau giây lát."
                "timeout" in lower || "timed out" in lower || "deadline exceeded" in lower ->
                    "Kết nối mạng bị quá thời gian phản hồi. Vui lòng thử lại."
                "eof" in lower ||
                    "closed" in lower ||
                    "stream" in lower ||
                    "serialization" in lower ||
                    "something unexpected happened" in lower ||
                    "unknownexception" in lower ->
                    "Đường truyền tải dữ liệu trực tuyến tạm thời bị gián đoạn. Vui lòng nhấn Cập nhật lại."
                chain.isNotBlank() -> chain.take(180)
                else -> "Không thể kết nối mạng lúc này. Vui lòng kiểm tra Wi-Fi/LAN hoặc 4G và thử lại."
            }
        }
    }
}
