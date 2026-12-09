package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CurriculumRepository
import com.example.model.DailyStudyLog
import com.example.model.ExamAttempt
import com.example.model.ExerciseDifficulty
import com.example.model.QuizMode
import com.example.model.SchoolLevel
import com.example.model.Subject
import com.example.model.UserProfile
import com.example.ui.components.NetworkStatusBadge
import com.example.ui.components.WebSourcesCard
import com.example.ui.components.rememberIsTvDevice
import com.example.ui.components.tvFocusHighlight
import com.example.viewmodel.DailyQuizSession
import com.example.viewmodel.OnlineSyncState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DailyExerciseScreen(
    profile: UserProfile,
    dailyLogs: List<DailyStudyLog>,
    examAttempts: List<ExamAttempt>,
    quizSession: DailyQuizSession?,
    onlineSync: OnlineSyncState,
    selectedExerciseGrade: Int,
    onSelectExerciseGrade: (Int) -> Unit,
    onStartDailyChallenge: (Int) -> Unit,
    onStartSubjectPractice: (Subject, SchoolLevel, Int?) -> Unit,
    onStartAdvancedPractice: (Int, Subject?) -> Unit,
    onStartTimedExam: (QuizMode, Int, Subject?) -> Unit,
    onGenerateOnlineQuiz: (Int, Subject?, ExerciseDifficulty) -> Unit,
    onGenerateOnlineExam: (QuizMode, Int, Subject?) -> Unit,
    onClearSyncError: () -> Unit,
    onSelectOption: (Int) -> Unit,
    onJumpToQuestion: (Int) -> Unit,
    onAdvanceQuiz: () -> Unit,
    onSubmitTimedExam: () -> Unit,
    onCloseQuiz: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (quizSession != null) {
        ActiveQuizView(
            session = quizSession,
            onSelectOption = onSelectOption,
            onJumpToQuestion = onJumpToQuestion,
            onAdvanceQuiz = onAdvanceQuiz,
            onSubmitTimedExam = onSubmitTimedExam,
            onCloseQuiz = onCloseQuiz,
            onRetrySession = {
                when (quizSession.mode) {
                    QuizMode.EXAM_15_MIN, QuizMode.EXAM_45_MIN ->
                        onStartTimedExam(quizSession.mode, selectedExerciseGrade, quizSession.subject)
                    QuizMode.ADVANCED_PRACTICE ->
                        onStartAdvancedPractice(selectedExerciseGrade, quizSession.subject)
                    QuizMode.SUBJECT_PRACTICE -> {
                        val sub = quizSession.subject ?: Subject.MATH
                        onStartSubjectPractice(sub, SchoolLevel.fromGrade(selectedExerciseGrade), selectedExerciseGrade)
                    }
                    QuizMode.DAILY_CHALLENGE -> onStartDailyChallenge(selectedExerciseGrade)
                }
            },
            modifier = modifier,
        )
        return
    }

    var examSubjectFilter by remember { mutableStateOf<Subject?>(null) }
    val exerciseLevel = SchoolLevel.fromGrade(selectedExerciseGrade)

    val todayKey = CurriculumRepository.todayDateKey()
    val todayLog = dailyLogs.firstOrNull { it.dateKey == todayKey }
    val todayExercises = (todayLog?.exercisesCompleted ?: 0L).toInt()
    val dailyGoal = profile.dailyGoalExercises.toInt().coerceAtLeast(1)

    val isTvMode = rememberIsTvDevice()
    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        val isMultiColumn = isTvMode || maxWidth >= 820.dp
        val contentMaxWidth = if (isTvMode) 1180.dp else if (isMultiColumn) 980.dp else 720.dp

        LazyColumn(
            modifier = Modifier
                .widthIn(max = contentMaxWidth)
                .fillMaxSize(),
            contentPadding = PaddingValues(
                horizontal = if (isTvMode) 24.dp else 16.dp,
                vertical = 12.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Bài tập & Kiểm tra",
                            style = MaterialTheme.typography.headlineSmall,
                        )
                        Text(
                            text = "Luyện đề đa nguồn không trùng, bài nâng cao & kiểm tra 15p / 45p.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    NetworkStatusBadge(
                        isOnline = onlineSync.isOnline,
                        connectionLabel = onlineSync.connectionLabel,
                        isSyncing = onlineSync.isGeneratingExercises || onlineSync.isSyncing,
                        isTvMode = isTvMode,
                    )
                }
            }

            item {
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Today,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Mục tiêu hôm nay",
                                    style = MaterialTheme.typography.titleMedium,
                                )
                            }
                            Text(
                                text = "$todayExercises / $dailyGoal bài",
                                style = MaterialTheme.typography.titleSmall,
                                color = if (todayExercises >= dailyGoal) {
                                    MaterialTheme.colorScheme.tertiary
                                } else {
                                    MaterialTheme.colorScheme.primary
                                },
                            )
                        }
                        LinearProgressIndicator(
                            progress = { (todayExercises.toFloat() / dailyGoal).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(5.dp)),
                        )
                        Text(
                            text = if (todayExercises >= dailyGoal) {
                                "Tuyệt vời! Bạn đã hoàn thành mục tiêu bài tập hôm nay."
                            } else {
                                "Còn ${dailyGoal - todayExercises} bài nữa để hoàn thành mục tiêu ngày!"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            // Grade picker 1..12
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Chọn lớp ôn tập & thi thử (Lớp 1–12)",
                        style = MaterialTheme.typography.titleSmall,
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        (1..12).forEach { grade ->
                            val isSelected = selectedExerciseGrade == grade
                            FilterChip(
                                selected = isSelected,
                                onClick = { onSelectExerciseGrade(grade) },
                                label = { Text("Lớp $grade") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                ),
                                modifier = Modifier
                                    .tvFocusHighlight(shape = RoundedCornerShape(10.dp), borderWidth = 2.dp)
                                    .testTag("exercise_grade_chip_$grade"),
                            )
                        }
                    }
                }
            }

            // Daily & Multi-Source Challenge Banner
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        MaterialTheme.colorScheme.secondary,
                                        Color(0xFFF59E0B),
                                    )
                                )
                            )
                            .padding(18.dp),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "THỬ THÁCH & NGUỒN ĐỀ TRỰC TUYẾN",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.9f),
                            )
                            Text(
                                text = "Bộ đề tổng hợp • Lớp $selectedExerciseGrade",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                            )
                            Text(
                                text = if (onlineSync.isGeneratingExercises && !onlineSync.statusMessage.isNullOrBlank()) {
                                    onlineSync.statusMessage
                                } else {
                                    "Tìm & gom bài tập mới không trùng từ nhiều nguồn giáo dục cho Lớp $selectedExerciseGrade."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.92f),
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Button(
                                    onClick = { onStartDailyChallenge(selectedExerciseGrade) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color.White,
                                        contentColor = MaterialTheme.colorScheme.secondary,
                                    ),
                                    modifier = Modifier
                                        .tvFocusHighlight(
                                            shape = RoundedCornerShape(24.dp),
                                            focusedBorderColor = Color.White,
                                        )
                                        .testTag("start_daily_quiz_button"),
                                ) {
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Làm ngay", fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(
                                    onClick = {
                                        onGenerateOnlineQuiz(selectedExerciseGrade, null, ExerciseDifficulty.STANDARD)
                                    },
                                    enabled = !onlineSync.isGeneratingExercises,
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.75f)),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                    modifier = Modifier
                                        .tvFocusHighlight(
                                            shape = RoundedCornerShape(24.dp),
                                            focusedBorderColor = Color.White,
                                        )
                                        .testTag("generate_online_quiz_button"),
                                ) {
                                    if (onlineSync.isGeneratingExercises) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(16.dp),
                                            strokeWidth = 2.dp,
                                            color = Color.White,
                                        )
                                    } else {
                                        Icon(
                                            Icons.Rounded.AutoAwesome,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Gom đề trên mạng")
                                }
                            }
                        }
                    }
                }
            }

            // Timed Exams Section: 15 min & 45 min
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Kiểm tra 15 phút & 45 phút (Chấm điểm 10)",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = "Lớp $selectedExerciseGrade",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }

                    // Subject filter for exams
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        FilterChip(
                            selected = examSubjectFilter == null,
                            onClick = { examSubjectFilter = null },
                            label = { Text("Tổng hợp 7 môn") },
                            modifier = Modifier.testTag("exam_subject_all"),
                        )
                        Subject.entries.forEach { subj ->
                            FilterChip(
                                selected = examSubjectFilter == subj,
                                onClick = { examSubjectFilter = if (examSubjectFilter == subj) null else subj },
                                label = { Text(subj.shortName) },
                                modifier = Modifier.testTag("exam_subject_${subj.id}"),
                            )
                        }
                    }

                    if (isMultiColumn) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            TimedExamCard(
                                mode = QuizMode.EXAM_15_MIN,
                                grade = selectedExerciseGrade,
                                subject = examSubjectFilter,
                                isGenerating = onlineSync.isGeneratingExercises,
                                accent = Color(0xFF0EA5E9),
                                onStartOffline = {
                                    onStartTimedExam(QuizMode.EXAM_15_MIN, selectedExerciseGrade, examSubjectFilter)
                                },
                                onGenerateOnline = {
                                    onGenerateOnlineExam(QuizMode.EXAM_15_MIN, selectedExerciseGrade, examSubjectFilter)
                                },
                                modifier = Modifier.weight(1f),
                            )
                            TimedExamCard(
                                mode = QuizMode.EXAM_45_MIN,
                                grade = selectedExerciseGrade,
                                subject = examSubjectFilter,
                                isGenerating = onlineSync.isGeneratingExercises,
                                accent = Color(0xFF7C3AED),
                                onStartOffline = {
                                    onStartTimedExam(QuizMode.EXAM_45_MIN, selectedExerciseGrade, examSubjectFilter)
                                },
                                onGenerateOnline = {
                                    onGenerateOnlineExam(QuizMode.EXAM_45_MIN, selectedExerciseGrade, examSubjectFilter)
                                },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            TimedExamCard(
                                mode = QuizMode.EXAM_15_MIN,
                                grade = selectedExerciseGrade,
                                subject = examSubjectFilter,
                                isGenerating = onlineSync.isGeneratingExercises,
                                accent = Color(0xFF0EA5E9),
                                onStartOffline = {
                                    onStartTimedExam(QuizMode.EXAM_15_MIN, selectedExerciseGrade, examSubjectFilter)
                                },
                                onGenerateOnline = {
                                    onGenerateOnlineExam(QuizMode.EXAM_15_MIN, selectedExerciseGrade, examSubjectFilter)
                                },
                                modifier = Modifier.fillMaxWidth(),
                            )
                            TimedExamCard(
                                mode = QuizMode.EXAM_45_MIN,
                                grade = selectedExerciseGrade,
                                subject = examSubjectFilter,
                                isGenerating = onlineSync.isGeneratingExercises,
                                accent = Color(0xFF7C3AED),
                                onStartOffline = {
                                    onStartTimedExam(QuizMode.EXAM_45_MIN, selectedExerciseGrade, examSubjectFilter)
                                },
                                onGenerateOnline = {
                                    onGenerateOnlineExam(QuizMode.EXAM_45_MIN, selectedExerciseGrade, examSubjectFilter)
                                },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            }

            // Advanced / HSG Exercises Card
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                    ),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Bài tập Nâng cao • Vận dụng cao (Lớp $selectedExerciseGrade)",
                                    style = MaterialTheme.typography.titleMedium,
                                )
                                Text(
                                    text = "Câu hỏi phân hóa & ôn thi Học sinh giỏi được AI tổng hợp thêm từ mạng.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = { onStartAdvancedPractice(selectedExerciseGrade, examSubjectFilter) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("start_advanced_quiz_button"),
                            ) {
                                Text("Luyện nâng cao")
                            }
                            FilledTonalButton(
                                onClick = {
                                    onGenerateOnlineQuiz(
                                        selectedExerciseGrade,
                                        examSubjectFilter,
                                        ExerciseDifficulty.ADVANCED,
                                    )
                                },
                                enabled = !onlineSync.isGeneratingExercises,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("generate_advanced_quiz_button"),
                            ) {
                                Text("AI tìm bài nâng cao")
                            }
                        }
                    }
                }
            }

            if (onlineSync.latestSources.isNotEmpty()) {
                item {
                    WebSourcesCard(
                        title = "Nguồn đề & bài tập đã gom (${onlineSync.latestSources.size})",
                        sources = onlineSync.latestSources,
                    )
                }
            }

            if (onlineSync.errorMessage != null) {
                item {
                    Card(
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer,
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ErrorOutline,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                            )
                            Text(
                                text = onlineSync.errorMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.weight(1f),
                            )
                            TextButton(
                                onClick = {
                                    onGenerateOnlineQuiz(selectedExerciseGrade, null, ExerciseDifficulty.STANDARD)
                                },
                            ) {
                                Text("Thử lại")
                            }
                            IconButton(onClick = onClearSyncError) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Đóng lỗi",
                                    tint = MaterialTheme.colorScheme.onErrorContainer,
                                )
                            }
                        }
                    }
                }
            }

            if (examAttempts.isNotEmpty()) {
                item {
                    RecentExamHistoryCard(attempts = examAttempts.take(5))
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Luyện tập theo từng môn",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = "Lớp $selectedExerciseGrade • ${exerciseLevel.title}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }

            if (isMultiColumn) {
                items(
                    items = Subject.entries.chunked(2),
                    key = { pair -> pair.joinToString("_") { it.id } },
                ) { rowSubjects ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        rowSubjects.forEach { subject ->
                            Box(modifier = Modifier.weight(1f)) {
                                SubjectPracticeCard(
                                    subject = subject,
                                    selectedExerciseGrade = selectedExerciseGrade,
                                    isGeneratingExercises = onlineSync.isGeneratingExercises,
                                    onStartPractice = {
                                        onStartSubjectPractice(subject, exerciseLevel, selectedExerciseGrade)
                                    },
                                    onGenerateOnline = {
                                        onGenerateOnlineQuiz(selectedExerciseGrade, subject, ExerciseDifficulty.STANDARD)
                                    },
                                )
                            }
                        }
                        if (rowSubjects.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            } else {
                items(Subject.entries, key = { it.id }) { subject ->
                    SubjectPracticeCard(
                        subject = subject,
                        selectedExerciseGrade = selectedExerciseGrade,
                        isGeneratingExercises = onlineSync.isGeneratingExercises,
                        onStartPractice = {
                            onStartSubjectPractice(subject, exerciseLevel, selectedExerciseGrade)
                        },
                        onGenerateOnline = {
                            onGenerateOnlineQuiz(selectedExerciseGrade, subject, ExerciseDifficulty.STANDARD)
                        },
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun TimedExamCard(
    mode: QuizMode,
    grade: Int,
    subject: Subject?,
    isGenerating: Boolean,
    accent: Color,
    onStartOffline: () -> Unit,
    onGenerateOnline: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val subjectLabel = subject?.shortName ?: "Tổng hợp"
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(accent.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (mode == QuizMode.EXAM_15_MIN) Icons.Rounded.Timer else Icons.Rounded.Assignment,
                        contentDescription = mode.label,
                        tint = accent,
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = mode.label,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "${mode.targetQuestionCount} câu • ${mode.durationMinutes} phút • $subjectLabel Lớp $grade",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onStartOffline,
                    colors = ButtonDefaults.buttonColors(containerColor = accent),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .tvFocusHighlight(shape = RoundedCornerShape(12.dp), focusedBorderColor = accent)
                        .testTag("start_${mode.id}_button"),
                ) {
                    Icon(Icons.Rounded.Schedule, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Thi ngay")
                }
                OutlinedButton(
                    onClick = onGenerateOnline,
                    enabled = !isGenerating,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .tvFocusHighlight(shape = RoundedCornerShape(12.dp), focusedBorderColor = accent)
                        .testTag("online_${mode.id}_button"),
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Đề mạng mới")
                }
            }
        }
    }
}

@Composable
private fun RecentExamHistoryCard(attempts: List<ExamAttempt>) {
    val dateFmt = remember { SimpleDateFormat("dd/MM HH:mm", Locale.getDefault()) }
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.History,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = "Bảng điểm kiểm tra gần đây",
                    style = MaterialTheme.typography.titleSmall,
                )
            }
            attempts.forEach { attempt ->
                val subjName = attempt.subjectId?.let { Subject.fromId(it).shortName } ?: "Tổng hợp"
                val scoreColor = when {
                    attempt.scoreTen >= 8.0 -> MaterialTheme.colorScheme.tertiary
                    attempt.scoreTen >= 5.0 -> MaterialTheme.colorScheme.primary
                    else -> MaterialTheme.colorScheme.error
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${attempt.examMode.label} • $subjName L${attempt.grade}",
                            style = MaterialTheme.typography.labelLarge,
                        )
                        Text(
                            text = "${attempt.correctCount}/${attempt.totalCount} đúng • ${formatMmSs(attempt.durationSeconds)} • ${dateFmt.format(Date(attempt.completedAtMillis))}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = scoreColor.copy(alpha = 0.14f),
                    ) {
                        Text(
                            text = String.format(Locale.US, "%.1f đ", attempt.scoreTen),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = scoreColor,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SubjectPracticeCard(
    subject: Subject,
    selectedExerciseGrade: Int,
    isGeneratingExercises: Boolean,
    onStartPractice: () -> Unit,
    onGenerateOnline: () -> Unit,
) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .tvFocusHighlight(
                shape = MaterialTheme.shapes.medium,
                focusedBorderColor = subject.accentColor,
            )
            .clickable(onClick = onStartPractice)
            .testTag("practice_subject_${subject.id}"),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(subject.accentColor.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = subject.icon,
                    contentDescription = subject.fullName,
                    tint = subject.accentColor,
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = subject.fullName,
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = subject.tagline,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(
                onClick = onGenerateOnline,
                enabled = !isGeneratingExercises,
                modifier = Modifier
                    .tvFocusHighlight(shape = CircleShape, borderWidth = 2.dp)
                    .testTag("online_subject_quiz_${subject.id}"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = "Tìm đề trên mạng môn ${subject.fullName} Lớp $selectedExerciseGrade",
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
            Icon(
                imageVector = Icons.Rounded.Quiz,
                contentDescription = "Làm bài",
                tint = subject.accentColor,
            )
        }
    }
}
