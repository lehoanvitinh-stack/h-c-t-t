package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.CurriculumRepository
import com.example.model.DailyStudyLog
import com.example.model.ExamAttempt
import com.example.model.Subject
import com.example.model.UserProfile
import com.example.ui.components.NetworkStatusBadge
import com.example.ui.components.rememberIsTvDevice
import com.example.ui.components.tvFocusHighlight
import com.example.viewmodel.OnlineSyncState
import java.util.Locale
import kotlin.math.roundToInt

private enum class WeeklyMetric(val label: String) {
    MINUTES("Phút học"),
    EXERCISES("Bài tập"),
    FLASHCARDS("Flashcard"),
}

@Composable
fun WeeklyStatsScreen(
    profile: UserProfile,
    dailyLogs: List<DailyStudyLog>,
    examAttempts: List<ExamAttempt>,
    onlineSync: OnlineSyncState,
    onUpdateProfileSettings: (String, Int, Int) -> Unit,
    onUpdateAutoSync: (Boolean, Int) -> Unit,
    onSyncNow: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedMetric by remember { mutableStateOf(WeeklyMetric.MINUTES) }
    var showSettingsDialog by remember { mutableStateOf(false) }

    val last7Days = remember { CurriculumRepository.last7DaysKeys() }
    val logMap = remember(dailyLogs) { dailyLogs.associateBy { it.dateKey } }

    val weekLogs = last7Days.map { (key, label) ->
        Triple(key, label, logMap[key])
    }

    val totalMinutesWeek = weekLogs.sumOf { (it.third?.studyMinutes ?: 0L).toInt() }
    val totalExercisesWeek = weekLogs.sumOf { (it.third?.exercisesCompleted ?: 0L).toInt() }
    val totalCorrectWeek = weekLogs.sumOf { (it.third?.correctAnswers ?: 0L).toInt() }
    val totalQuestionsWeek = weekLogs.sumOf { (it.third?.totalQuestions ?: 0L).toInt() }
    val totalCardsWeek = weekLogs.sumOf { (it.third?.flashcardsReviewed ?: 0L).toInt() }
    val accuracyPercent = if (totalQuestionsWeek > 0) {
        (totalCorrectWeek * 100) / totalQuestionsWeek
    } else 0

    val subjectTotals = Subject.entries.map { subject ->
        val count = weekLogs.sumOf { (_, _, log) -> (log?.countFor(subject) ?: 0L).toInt() }
        subject to count
    }
    val maxSubjectCount = (subjectTotals.maxOfOrNull { it.second } ?: 1).coerceAtLeast(1)

    val isTvMode = rememberIsTvDevice()
    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        val isWide = isTvMode || maxWidth >= 820.dp
        val contentMaxWidth = if (isTvMode) 1180.dp else if (isWide) 980.dp else 720.dp

        Column(
            modifier = Modifier
                .widthIn(max = contentMaxWidth)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = if (isTvMode) 24.dp else 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Thống kê tiến độ tuần",
                        style = MaterialTheme.typography.headlineSmall,
                    )
                    Text(
                        text = "Tổng hợp 7 ngày gần nhất của ${profile.displayName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                OutlinedButton(
                    onClick = { showSettingsDialog = true },
                    modifier = Modifier.testTag("open_grade_settings_button"),
                ) {
                    Icon(Icons.Rounded.Settings, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Lớp ${profile.gradeLevel}")
                }
            }

            // Hero stat row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                SummaryStatCard(
                    icon = Icons.Rounded.LocalFireDepartment,
                    value = "${profile.currentStreak}",
                    label = "Chuỗi ngày",
                    accent = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.weight(1f),
                )
                SummaryStatCard(
                    icon = Icons.Rounded.AutoAwesome,
                    value = "${profile.totalXp}",
                    label = "Tổng XP",
                    accent = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f),
                )
                SummaryStatCard(
                    icon = Icons.Rounded.CheckCircle,
                    value = if (totalQuestionsWeek > 0) "$accuracyPercent%" else "--",
                    label = "Độ chính xác",
                    accent = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.weight(1f),
                )
            }

            val chartCard: @Composable (Modifier) -> Unit = { cardMod ->
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = cardMod,
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.BarChart,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Hoạt động 7 ngày qua",
                                    style = MaterialTheme.typography.titleMedium,
                                )
                            }
                            val totalSelected = when (selectedMetric) {
                                WeeklyMetric.MINUTES -> "$totalMinutesWeek phút"
                                WeeklyMetric.EXERCISES -> "$totalExercisesWeek bài"
                                WeeklyMetric.FLASHCARDS -> "$totalCardsWeek thẻ"
                            }
                            Text(
                                text = totalSelected,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            WeeklyMetric.entries.forEach { metric ->
                                FilterChip(
                                    selected = selectedMetric == metric,
                                    onClick = { selectedMetric = metric },
                                    label = { Text(metric.label) },
                                    modifier = Modifier
                                        .tvFocusHighlight(shape = RoundedCornerShape(10.dp), borderWidth = 2.dp)
                                        .testTag("metric_chip_${metric.name.lowercase()}"),
                                )
                            }
                        }

                        val values = weekLogs.map { (_, _, log) ->
                            when (selectedMetric) {
                                WeeklyMetric.MINUTES -> (log?.studyMinutes ?: 0L).toInt()
                                WeeklyMetric.EXERCISES -> (log?.exercisesCompleted ?: 0L).toInt()
                                WeeklyMetric.FLASHCARDS -> (log?.flashcardsReviewed ?: 0L).toInt()
                            }
                        }

                        if (values.all { it == 0 }) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(140.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "Tuần này chưa có hoạt động nào.\nHãy làm 1 bài tập hoặc ôn Flashcard để bắt đầu vẽ biểu đồ nhé!",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(16.dp),
                                )
                            }
                        } else {
                            WeeklyBarChart(
                                labels = weekLogs.map { it.second },
                                values = values,
                                barColor = MaterialTheme.colorScheme.primary,
                                barSecondaryColor = MaterialTheme.colorScheme.tertiary,
                                gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                            )
                        }
                    }
                }
            }

            val subjectBreakdownCard: @Composable (Modifier) -> Unit = { cardMod ->
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = cardMod,
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = "Mức độ ôn luyện theo 7 môn",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        subjectTotals.forEach { (subject, count) ->
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = subject.icon,
                                            contentDescription = null,
                                            tint = subject.accentColor,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = subject.fullName,
                                            style = MaterialTheme.typography.bodyMedium,
                                        )
                                    }
                                    Text(
                                        text = "$count lượt",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { (count.toFloat() / maxSubjectCount).coerceIn(0f, 1f) },
                                    color = subject.accentColor,
                                    trackColor = subject.accentColor.copy(alpha = 0.14f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(7.dp)
                                        .clip(RoundedCornerShape(4.dp)),
                                )
                            }
                        }
                    }
                }
            }

            if (isWide) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    chartCard(Modifier.weight(1f))
                    subjectBreakdownCard(Modifier.weight(1f))
                }
            } else {
                chartCard(Modifier.fillMaxWidth())
                subjectBreakdownCard(Modifier.fillMaxWidth())
            }

            if (examAttempts.isNotEmpty()) {
                val avgScore = examAttempts.map { it.scoreTen }.average()
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Kết quả kiểm tra 15p & 45p",
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Text(
                                text = String.format(Locale.US, "TB: %.1f/10", avgScore),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        examAttempts.take(4).forEach { attempt ->
                            val subjLabel = attempt.subjectId?.let { Subject.fromId(it).shortName } ?: "Tổng hợp"
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = "${attempt.examMode.label} • $subjLabel L${attempt.grade}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = String.format(
                                        Locale.US,
                                        "%.1f đ (%d/%d)",
                                        attempt.scoreTen,
                                        attempt.correctCount,
                                        attempt.totalCount,
                                    ),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }
            }

            // Continuous Internet Auto-Sync Card
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CloudSync,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "Cập nhật Internet liên tục",
                                    style = MaterialTheme.typography.titleMedium,
                                )
                                Text(
                                    text = if (onlineSync.formattedLastSyncTime().isNotBlank()) {
                                        "Lần cuối: ${onlineSync.formattedLastSyncTime()}"
                                    } else {
                                        "Tự động tải kiến thức & bài tập mới khi có mạng"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        Switch(
                            checked = onlineSync.autoSyncEnabled,
                            onCheckedChange = { enabled ->
                                onUpdateAutoSync(enabled, onlineSync.syncIntervalHours)
                            },
                            modifier = Modifier.testTag("auto_sync_switch"),
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        NetworkStatusBadge(
                            isOnline = onlineSync.isOnline,
                            connectionLabel = onlineSync.connectionLabel,
                            isSyncing = onlineSync.isSyncing,
                            isTvMode = isTvMode,
                        )
                        OutlinedButton(
                            onClick = onSyncNow,
                            enabled = !onlineSync.isSyncing,
                            modifier = Modifier
                                .tvFocusHighlight(shape = RoundedCornerShape(12.dp), borderWidth = 2.dp)
                                .testTag("stats_sync_now_button"),
                        ) {
                            Text(if (onlineSync.isSyncing) "Đang đồng bộ..." else "Cập nhật ngay")
                        }
                    }

                    if (onlineSync.autoSyncEnabled) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Chu kỳ:",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            listOf(1, 3, 6, 12).forEach { hours ->
                                FilterChip(
                                    selected = onlineSync.syncIntervalHours == hours,
                                    onClick = { onUpdateAutoSync(true, hours) },
                                    label = { Text("Mỗi ${hours}h") },
                                    modifier = Modifier
                                        .tvFocusHighlight(shape = RoundedCornerShape(10.dp), borderWidth = 2.dp)
                                        .testTag("sync_interval_${hours}h"),
                                )
                            }
                        }
                    }
                }
            }

            // Local study profile settings card
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${profile.displayName} • Lớp ${profile.gradeLevel}",
                            style = MaterialTheme.typography.titleSmall,
                        )
                        Text(
                            text = "Mục tiêu: ${profile.dailyGoalExercises} bài tập/ngày (Lưu trên máy)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    OutlinedButton(
                        onClick = { showSettingsDialog = true },
                        modifier = Modifier.testTag("edit_profile_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Chỉnh sửa")
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showSettingsDialog) {
        GradeGoalDialog(
            currentName = profile.displayName,
            currentGrade = profile.gradeLevel.toInt(),
            currentGoal = profile.dailyGoalExercises.toInt(),
            onDismiss = { showSettingsDialog = false },
            onSave = { name, grade, goal ->
                onUpdateProfileSettings(name, grade, goal)
                showSettingsDialog = false
            },
        )
    }
}

@Composable
private fun SummaryStatCard(
    icon: ImageVector,
    value: String,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = accent,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun WeeklyBarChart(
    labels: List<String>,
    values: List<Int>,
    barColor: Color,
    barSecondaryColor: Color,
    gridColor: Color,
) {
    val maxValue = (values.maxOrNull() ?: 1).coerceAtLeast(1)

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            values.forEach { v ->
                Text(
                    text = if (v > 0) "$v" else "",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp),
        ) {
            val midY = size.height * 0.5f
            drawLine(
                color = gridColor,
                start = Offset(0f, midY),
                end = Offset(size.width, midY),
                strokeWidth = 2f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)),
            )
            drawLine(
                color = gridColor,
                start = Offset(0f, size.height),
                end = Offset(size.width, size.height),
                strokeWidth = 2f,
            )

            val slotWidth = size.width / values.size.coerceAtLeast(1)
            val barWidth = (slotWidth * 0.48f).coerceAtMost(44f)

            values.forEachIndexed { idx, value ->
                val ratio = value.toFloat() / maxValue
                val barHeight = (size.height - 8f) * ratio
                val x = idx * slotWidth + (slotWidth - barWidth) / 2f
                val y = size.height - barHeight
                val isToday = idx == values.lastIndex

                if (value > 0) {
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            colors = if (isToday) {
                                listOf(barSecondaryColor, barColor)
                            } else {
                                listOf(barColor, barColor.copy(alpha = 0.7f))
                            }
                        ),
                        topLeft = Offset(x, y),
                        size = Size(barWidth, barHeight),
                        cornerRadius = CornerRadius(14f, 14f),
                    )
                } else {
                    drawRoundRect(
                        color = gridColor.copy(alpha = 0.45f),
                        topLeft = Offset(x, size.height - 8f),
                        size = Size(barWidth, 8f),
                        cornerRadius = CornerRadius(6f, 6f),
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            labels.forEachIndexed { idx, day ->
                val isToday = idx == labels.lastIndex
                Text(
                    text = if (isToday) "$day*" else day,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium,
                    color = if (isToday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun GradeGoalDialog(
    currentName: String,
    currentGrade: Int,
    currentGoal: Int,
    onDismiss: () -> Unit,
    onSave: (String, Int, Int) -> Unit,
) {
    var name by remember { mutableStateOf(currentName) }
    var grade by remember { mutableIntStateOf(currentGrade.coerceIn(1, 12)) }
    var goal by remember { mutableIntStateOf(currentGoal.coerceIn(1, 20)) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Cài đặt học tập") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.length <= 40) name = it },
                    label = { Text("Tên của bạn") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Text("Chọn lớp học (Lớp 1–12):", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    (1..12).forEach { g ->
                        FilterChip(
                            selected = grade == g,
                            onClick = { grade = g },
                            label = { Text("Lớp $g") },
                        )
                    }
                }
                Text("Mục tiêu bài tập mỗi ngày: $goal bài", style = MaterialTheme.typography.labelLarge)
                Slider(
                    value = goal.toFloat(),
                    onValueChange = { goal = it.roundToInt().coerceIn(1, 20) },
                    valueRange = 1f..20f,
                    steps = 18,
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name, grade, goal) },
                modifier = Modifier.testTag("save_grade_goal_button"),
            ) {
                Text("Lưu cài đặt")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Hủy")
            }
        },
    )
}
