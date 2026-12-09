package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.CurriculumRepository
import com.example.model.DailyStudyLog
import com.example.model.SchoolLevel
import com.example.model.Subject
import com.example.model.UserProfile
import com.example.viewmodel.DailyQuizSession
import com.example.viewmodel.OnlineSyncState

@Composable
fun DailyExerciseScreen(
    profile: UserProfile,
    dailyLogs: List<DailyStudyLog>,
    quizSession: DailyQuizSession?,
    onlineSync: OnlineSyncState,
    selectedLevel: SchoolLevel,
    onStartDailyChallenge: (Int) -> Unit,
    onStartSubjectPractice: (Subject, SchoolLevel) -> Unit,
    onGenerateOnlineQuiz: (Int, Subject?) -> Unit,
    onClearSyncError: () -> Unit,
    onSelectOption: (Int) -> Unit,
    onAdvanceQuiz: () -> Unit,
    onCloseQuiz: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (quizSession != null) {
        ActiveQuizView(
            session = quizSession,
            onSelectOption = onSelectOption,
            onAdvanceQuiz = onAdvanceQuiz,
            onCloseQuiz = onCloseQuiz,
            onRetryDaily = { onStartDailyChallenge(profile.gradeLevel.toInt()) },
            modifier = modifier,
        )
        return
    }

    val todayKey = CurriculumRepository.todayDateKey()
    val todayLog = dailyLogs.firstOrNull { it.dateKey == todayKey }
    val todayExercises = (todayLog?.exercisesCompleted ?: 0L).toInt()
    val dailyGoal = profile.dailyGoalExercises.toInt().coerceAtLeast(1)

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Text(
                    text = "Bài tập hằng ngày",
                    style = MaterialTheme.typography.headlineSmall,
                )
                Text(
                    text = "Luyện tập đều đặn giúp ghi nhớ sâu và tăng chuỗi ngày học.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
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
                                text = "THỬ THÁCH HÔM NAY",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.9f),
                            )
                            Text(
                                text = "Đề tổng hợp 5 câu • Lớp ${profile.gradeLevel}",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                            )
                            Text(
                                text = "Bộ câu hỏi thay đổi mỗi ngày, kết hợp Toán, Lý, Hóa, Anh, Văn, Sử, Địa.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.92f),
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Button(
                                    onClick = { onStartDailyChallenge(profile.gradeLevel.toInt()) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color.White,
                                        contentColor = MaterialTheme.colorScheme.secondary,
                                    ),
                                    modifier = Modifier.testTag("start_daily_quiz_button"),
                                ) {
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Làm ngay", fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(
                                    onClick = { onGenerateOnlineQuiz(profile.gradeLevel.toInt(), null) },
                                    enabled = !onlineSync.isGeneratingExercises,
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.75f)),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        contentColor = Color.White,
                                    ),
                                    modifier = Modifier.testTag("generate_online_quiz_button"),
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
                                    Text("Đề mới online")
                                }
                            }
                        }
                    }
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
                                onClick = { onGenerateOnlineQuiz(profile.gradeLevel.toInt(), null) },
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
                        text = selectedLevel.title,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }

            items(Subject.entries, key = { it.id }) { subject ->
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onStartSubjectPractice(subject, selectedLevel) }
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
                            onClick = {
                                onGenerateOnlineQuiz(profile.gradeLevel.toInt(), subject)
                            },
                            enabled = !onlineSync.isGeneratingExercises,
                            modifier = Modifier.testTag("online_subject_quiz_${subject.id}"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = "Tạo đề mới online môn ${subject.fullName}",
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

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun ActiveQuizView(
    session: DailyQuizSession,
    onSelectOption: (Int) -> Unit,
    onAdvanceQuiz: () -> Unit,
    onCloseQuiz: () -> Unit,
    onRetryDaily: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onCloseQuiz)

    if (session.finished) {
        val total = session.questions.size.coerceAtLeast(1)
        val percent = (session.correctCount * 100) / total
        val xpEarned = session.correctCount * 10 + 15

        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(88.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.tertiaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(48.dp),
                    )
                }

                Text(
                    text = if (percent >= 80) "Xuất sắc!" else if (percent >= 50) "Làm tốt lắm!" else "Cố gắng lên nhé!",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "Bạn trả lời đúng ${session.correctCount} / $total câu ($percent%) và nhận được +$xpEarned XP.",
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    OutlinedButton(
                        onClick = onRetryDaily,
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
            }
        }
        return
    }

    val question = session.questions.getOrNull(session.currentIndex)
    if (question == null) {
        onCloseQuiz()
        return
    }

    val hasAnswered = session.selectedOption != null

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = onCloseQuiz,
                    modifier = Modifier.testTag("quiz_back_button"),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Thoát bài tập")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = session.title,
                        style = MaterialTheme.typography.titleSmall,
                    )
                    Text(
                        text = "Câu ${session.currentIndex + 1} / ${session.questions.size}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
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

            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = question.question,
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(20.dp),
                )
            }

            question.options.forEachIndexed { idx, optionText ->
                val isSelected = session.selectedOption == idx
                val isCorrectOption = idx == question.correctIndex

                val containerColor = when {
                    !hasAnswered -> MaterialTheme.colorScheme.surface
                    isCorrectOption -> MaterialTheme.colorScheme.tertiaryContainer
                    isSelected -> MaterialTheme.colorScheme.errorContainer
                    else -> MaterialTheme.colorScheme.surface
                }
                val borderColor = when {
                    !hasAnswered -> MaterialTheme.colorScheme.outline
                    isCorrectOption -> MaterialTheme.colorScheme.tertiary
                    isSelected -> MaterialTheme.colorScheme.error
                    else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                }

                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = containerColor,
                    border = BorderStroke(if (isSelected || (hasAnswered && isCorrectOption)) 2.dp else 1.dp, borderColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = !hasAnswered) { onSelectOption(idx) }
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
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = letter,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = optionText,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.weight(1f),
                        )
                        if (hasAnswered && isCorrectOption) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Đáp án đúng",
                                tint = MaterialTheme.colorScheme.tertiary,
                            )
                        } else if (hasAnswered && isSelected) {
                            Icon(
                                imageVector = Icons.Rounded.Cancel,
                                contentDescription = "Đáp án sai",
                                tint = MaterialTheme.colorScheme.error,
                            )
                        }
                    }
                }
            }

            AnimatedVisibility(visible = hasAnswered) {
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
                            Text(
                                text = question.explanation,
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                    }

                    Button(
                        onClick = onAdvanceQuiz,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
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

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}
