package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.ExerciseDifficulty
import com.example.ui.components.FormattedStudyText
import com.example.ui.components.WebSourcesCard
import com.example.ui.components.rememberIsTvDevice
import com.example.ui.components.tvFocusHighlight
import com.example.viewmodel.DailyQuizSession
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun ActiveQuizView(
    session: DailyQuizSession,
    onSelectOption: (Int) -> Unit,
    onJumpToQuestion: (Int) -> Unit,
    onAdvanceQuiz: () -> Unit,
    onSubmitTimedExam: () -> Unit,
    onCloseQuiz: () -> Unit,
    onRetrySession: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onCloseQuiz)
    val isTimedExam = session.mode.isTimedExam

    if (session.finished) {
        QuizResultView(
            session = session,
            onRetrySession = onRetrySession,
            onCloseQuiz = onCloseQuiz,
            modifier = modifier,
        )
        return
    }

    val question = session.questions.getOrNull(session.currentIndex)
    if (question == null) {
        onCloseQuiz()
        return
    }

    val selectedIdx = if (isTimedExam) {
        session.answers[session.currentIndex]
    } else {
        session.selectedOption
    }
    val hasRevealedPracticeAnswer = !isTimedExam && selectedIdx != null
    val isTvMode = rememberIsTvDevice()
    var showSubmitConfirm by remember { mutableStateOf(false) }

    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        val isWideQuiz = isTvMode || maxWidth >= 820.dp
        val quizMaxWidth = if (isTvMode) 1100.dp else if (isWideQuiz) 920.dp else 680.dp

        Column(
            modifier = Modifier
                .widthIn(max = quizMaxWidth)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = if (isTvMode) 24.dp else 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Top Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = onCloseQuiz,
                    modifier = Modifier
                        .tvFocusHighlight(shape = CircleShape, borderWidth = 2.dp)
                        .testTag("quiz_back_button"),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Thoát bài tập")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = session.title,
                        style = MaterialTheme.typography.titleSmall,
                    )
                    val answeredCount = session.answers.size
                    Text(
                        text = if (isTimedExam) {
                            "Câu ${session.currentIndex + 1} / ${session.questions.size} • Đã chọn $answeredCount/${session.questions.size}"
                        } else {
                            "Câu ${session.currentIndex + 1} / ${session.questions.size}"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                if (isTimedExam) {
                    val isUrgent = session.remainingSeconds < 120
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isUrgent) {
                            MaterialTheme.colorScheme.errorContainer
                        } else {
                            MaterialTheme.colorScheme.primaryContainer
                        },
                        modifier = Modifier.testTag("exam_timer_badge"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Timer,
                                contentDescription = "Thời gian còn lại",
                                tint = if (isUrgent) {
                                    MaterialTheme.colorScheme.error
                                } else {
                                    MaterialTheme.colorScheme.primary
                                },
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = formatMmSs(session.remainingSeconds),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (isUrgent) {
                                    MaterialTheme.colorScheme.onErrorContainer
                                } else {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                },
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = question.subject.accentColor.copy(alpha = 0.14f),
                ) {
                    Text(
                        text = "${question.subject.shortName} • Lớp ${question.grade}",
                        style = MaterialTheme.typography.labelSmall,
                        color = question.subject.accentColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }

            LinearProgressIndicator(
                progress = { (session.currentIndex + 1).toFloat() / session.questions.size.coerceAtLeast(1) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
            )

            // Timed Exam Navigator
            if (isTimedExam) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    session.questions.indices.forEach { idx ->
                        val isCurrent = idx == session.currentIndex
                        val isAnswered = session.answers.containsKey(idx)
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = when {
                                isCurrent -> MaterialTheme.colorScheme.primary
                                isAnswered -> MaterialTheme.colorScheme.tertiaryContainer
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            },
                            border = if (isCurrent) {
                                BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
                            } else null,
                            modifier = Modifier
                                .size(38.dp)
                                .tvFocusHighlight(shape = RoundedCornerShape(10.dp), borderWidth = 2.dp)
                                .clickable { onJumpToQuestion(idx) }
                                .testTag("exam_nav_q_$idx"),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "${idx + 1}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = when {
                                        isCurrent -> MaterialTheme.colorScheme.onPrimary
                                        isAnswered -> MaterialTheme.colorScheme.onTertiaryContainer
                                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                )
                            }
                        }
                    }
                }
            }

            // Question Card with difficulty & source tags
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (question.difficulty == ExerciseDifficulty.ADVANCED) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer,
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(14.dp),
                                    )
                                    Text(
                                        text = "Nâng cao",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    )
                                }
                            }
                        }
                        if (question.sourceLabel.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                            ) {
                                Text(
                                    text = "Nguồn: ${question.sourceLabel}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                )
                            }
                        }
                    }

                    FormattedStudyText(
                        text = question.question,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }

            // Answer Choices
            if (isWideQuiz) {
                val indexedOptions = question.options.mapIndexed { idx, text -> idx to text }
                indexedOptions.chunked(2).forEach { rowPairs ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        rowPairs.forEach { (idx, optionText) ->
                            QuizOptionTile(
                                idx = idx,
                                optionText = optionText,
                                isSelected = selectedIdx == idx,
                                isCorrectOption = idx == question.correctIndex,
                                revealCorrectness = hasRevealedPracticeAnswer,
                                clickable = isTimedExam || !hasRevealedPracticeAnswer,
                                onSelect = { onSelectOption(idx) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        if (rowPairs.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            } else {
                question.options.forEachIndexed { idx, optionText ->
                    QuizOptionTile(
                        idx = idx,
                        optionText = optionText,
                        isSelected = selectedIdx == idx,
                        isCorrectOption = idx == question.correctIndex,
                        revealCorrectness = hasRevealedPracticeAnswer,
                        clickable = isTimedExam || !hasRevealedPracticeAnswer,
                        onSelect = { onSelectOption(idx) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            if (isTimedExam) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(
                        onClick = { onJumpToQuestion((session.currentIndex - 1).coerceAtLeast(0)) },
                        enabled = session.currentIndex > 0,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                    ) {
                        Text("Câu trước")
                    }
                    if (session.currentIndex + 1 < session.questions.size) {
                        Button(
                            onClick = onAdvanceQuiz,
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("quiz_next_button"),
                        ) {
                            Text("Câu tiếp")
                        }
                    } else {
                        Button(
                            onClick = {
                                if (session.answers.size < session.questions.size) {
                                    showSubmitConfirm = true
                                } else {
                                    onSubmitTimedExam()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.tertiary,
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("exam_submit_button"),
                        ) {
                            Icon(Icons.Rounded.DoneAll, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Nộp bài")
                        }
                    }
                }

                if (session.currentIndex + 1 < session.questions.size) {
                    OutlinedButton(
                        onClick = {
                            if (session.answers.size < session.questions.size) {
                                showSubmitConfirm = true
                            } else {
                                onSubmitTimedExam()
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("exam_submit_early_button"),
                    ) {
                        Icon(Icons.Rounded.DoneAll, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Nộp bài ngay (${session.answers.size}/${session.questions.size} câu)")
                    }
                }
            } else {
                AnimatedVisibility(visible = hasRevealedPracticeAnswer) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Card(
                            shape = MaterialTheme.shapes.medium,
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                            ),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "Giải thích chi tiết",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                FormattedStudyText(
                                    text = question.explanation,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }

                        if (question.sources.isNotEmpty()) {
                            WebSourcesCard(
                                title = "Nguồn tham khảo của câu hỏi",
                                sources = question.sources,
                            )
                        }

                        Button(
                            onClick = onAdvanceQuiz,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .tvFocusHighlight(shape = RoundedCornerShape(26.dp), borderWidth = 2.dp)
                                .testTag("quiz_next_button"),
                        ) {
                            Text(
                                text = if (session.currentIndex + 1 < session.questions.size) {
                                    "Câu tiếp theo"
                                } else {
                                    "Xem kết quả"
                                },
                                style = MaterialTheme.typography.titleMedium,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }

    if (showSubmitConfirm) {
        val unanswered = session.questions.size - session.answers.size
        AlertDialog(
            onDismissRequest = { showSubmitConfirm = false },
            title = { Text("Xác nhận nộp bài") },
            text = {
                Text(
                    "Bạn còn $unanswered/${session.questions.size} câu chưa chọn đáp án. Bạn muốn nộp bài ngay chứ?"
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showSubmitConfirm = false
                        onSubmitTimedExam()
                    },
                    modifier = Modifier.testTag("confirm_submit_exam_button"),
                ) {
                    Text("Nộp bài")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSubmitConfirm = false }) {
                    Text("Làm tiếp")
                }
            },
        )
    }
}

@Composable
private fun QuizResultView(
    session: DailyQuizSession,
    onRetrySession: () -> Unit,
    onCloseQuiz: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val total = session.questions.size.coerceAtLeast(1)
    val percent = (session.correctCount * 100) / total
    val scoreTen = ((session.correctCount.toDouble() / total.toDouble()) * 10.0 * 10.0).roundToInt() / 10.0
    val xpEarned = session.correctCount * 10 + 15
    val isTimedExam = session.mode.isTimedExam
    val elapsedSec = if (isTimedExam) {
        (session.totalDurationSeconds - session.remainingSeconds).coerceAtLeast(1)
    } else 0

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(84.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.tertiaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.EmojiEvents,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.size(46.dp),
                )
            }

            if (isTimedExam) {
                Text(
                    text = String.format(Locale.US, "%.1f / 10 điểm", scoreTen),
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold,
                    color = if (scoreTen >= 8.0) MaterialTheme.colorScheme.tertiary
                    else if (scoreTen >= 5.0) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.error,
                )
                Text(
                    text = session.mode.label,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                Text(
                    text = if (percent >= 80) "Xuất sắc!" else if (percent >= 50) "Làm tốt lắm!" else "Cố gắng lên nhé!",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = buildString {
                    append("Đúng ${session.correctCount} / $total câu ($percent%) • +$xpEarned XP")
                    if (isTimedExam) {
                        append(" • Thời gian làm bài ${formatMmSs(elapsedSec)}")
                    }
                },
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedButton(
                    onClick = onRetrySession,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                ) {
                    Text("Làm đề khác")
                }
                Button(
                    onClick = onCloseQuiz,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("quiz_finish_done_button"),
                ) {
                    Text("Hoàn thành")
                }
            }

            // Detailed Question & Answer Review (especially valuable after timed 15m/45m exams)
            if (isTimedExam) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Xem lại đáp án & lời giải (${session.questions.size} câu)",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.fillMaxWidth(),
                )
                session.questions.forEachIndexed { idx, q ->
                    val chosen = session.answers[idx]
                    val isRight = chosen == q.correctIndex
                    val correctOptionText = q.options.getOrNull(q.correctIndex).orEmpty()
                    val chosenText = if (chosen != null) q.options.getOrNull(chosen) else "Chưa trả lời"
                    Card(
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(
                            containerColor = if (isRight) {
                                MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.35f)
                            } else {
                                MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f)
                            }
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "Câu ${idx + 1} • ${q.subject.shortName}",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = if (isRight) "Đúng" else "Sai",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isRight) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error,
                                )
                            }
                            Text(
                                text = q.question,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                            )
                            Text(
                                text = "Bạn chọn: ${chosenText ?: "Chưa chọn"} | Đáp án đúng: $correctOptionText",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            if (q.explanation.isNotBlank()) {
                                Text(
                                    text = "Giải thích: ${q.explanation}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuizOptionTile(
    idx: Int,
    optionText: String,
    isSelected: Boolean,
    isCorrectOption: Boolean,
    revealCorrectness: Boolean,
    clickable: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val containerColor = when {
        !revealCorrectness && isSelected -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
        !revealCorrectness -> MaterialTheme.colorScheme.surface
        isCorrectOption -> MaterialTheme.colorScheme.tertiaryContainer
        isSelected -> MaterialTheme.colorScheme.errorContainer
        else -> MaterialTheme.colorScheme.surface
    }
    val borderColor = when {
        !revealCorrectness && isSelected -> MaterialTheme.colorScheme.primary
        !revealCorrectness -> MaterialTheme.colorScheme.outline
        isCorrectOption -> MaterialTheme.colorScheme.tertiary
        isSelected -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
    }

    Surface(
        shape = MaterialTheme.shapes.medium,
        color = containerColor,
        border = BorderStroke(if (isSelected || (revealCorrectness && isCorrectOption)) 2.dp else 1.dp, borderColor),
        modifier = modifier
            .tvFocusHighlight(shape = MaterialTheme.shapes.medium)
            .clickable(enabled = clickable, onClick = onSelect)
            .testTag("quiz_option_$idx"),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val letter = ('A' + idx).toString()
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(
                        if (!revealCorrectness && isSelected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.primaryContainer
                        }
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = letter,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (!revealCorrectness && isSelected) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        MaterialTheme.colorScheme.primary
                    },
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = optionText,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f),
            )
            if (revealCorrectness && isCorrectOption) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Đáp án đúng",
                    tint = MaterialTheme.colorScheme.tertiary,
                )
            } else if (revealCorrectness && isSelected) {
                Icon(
                    imageVector = Icons.Rounded.Cancel,
                    contentDescription = "Đáp án sai",
                    tint = MaterialTheme.colorScheme.error,
                )
            }
        }
    }
}

internal fun formatMmSs(totalSeconds: Int): String {
    val safe = totalSeconds.coerceAtLeast(0)
    val min = safe / 60
    val sec = safe % 60
    return String.format(Locale.US, "%02d:%02d", min, sec)
}
