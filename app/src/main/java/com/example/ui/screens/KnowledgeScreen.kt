package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Style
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CurriculumRepository
import com.example.model.KnowledgeTopic
import com.example.model.SchoolLevel
import com.example.model.Subject
import com.example.model.UserProfile
import com.example.ui.components.NetworkStatusBadge
import com.example.ui.components.WebSourcesCard
import com.example.ui.components.rememberIsTvDevice
import com.example.ui.components.tvFocusHighlight
import com.example.viewmodel.OnlineSyncState
import com.example.viewmodel.StudyFilterState

@Composable
fun KnowledgeScreen(
    profile: UserProfile,
    filters: StudyFilterState,
    cachedTopics: List<KnowledgeTopic>,
    onlineSync: OnlineSyncState,
    curriculumRepo: CurriculumRepository,
    onSelectLevel: (SchoolLevel) -> Unit,
    onSelectGrade: (Int?) -> Unit,
    onSelectSubject: (Subject?) -> Unit,
    onSearchChange: (String) -> Unit,
    onOpenTopic: (KnowledgeTopic?) -> Unit,
    onStartDailyChallenge: (Int) -> Unit,
    onGoToFlashcards: (SchoolLevel, Int?, Subject) -> Unit,
    onStartSubjectPractice: (Subject, SchoolLevel, Int?) -> Unit,
    onSyncOnline: (Int, Subject?, String) -> Unit,
    onClearSyncError: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AnimatedContent(
        targetState = filters.openedTopic,
        label = "knowledge_detail_transition",
        modifier = modifier.fillMaxSize(),
    ) { openedTopic ->
        if (openedTopic != null) {
            TopicDetailView(
                topic = openedTopic,
                onBack = { onOpenTopic(null) },
                onPracticeFlashcards = {
                    val g = openedTopic.gradeRange.first.takeIf { it == openedTopic.gradeRange.last }
                    onGoToFlashcards(openedTopic.level, g, openedTopic.subject)
                },
                onPracticeQuiz = {
                    val g = filters.selectedGrade?.takeIf { it in openedTopic.gradeRange }
                        ?: openedTopic.gradeRange.first
                    onStartSubjectPractice(openedTopic.subject, openedTopic.level, g)
                },
            )
        } else {
            val targetSyncGrade = filters.selectedGrade
                ?: profile.gradeLevel.toInt().takeIf { it in filters.selectedLevel.grades }
                ?: filters.selectedLevel.grades.first
            val topics = curriculumRepo.getTopics(
                level = filters.selectedLevel,
                grade = filters.selectedGrade,
                subject = filters.selectedSubject,
                query = filters.searchQuery,
                cachedTopics = cachedTopics,
            )
            val onlineCount = cachedTopics.count {
                it.level == filters.selectedLevel &&
                    (filters.selectedGrade == null || filters.selectedGrade in it.gradeRange)
            }
            val isTvMode = rememberIsTvDevice()
            BoxWithConstraints(
                modifier = Modifier.fillMaxSize(),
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
                        vertical = if (isTvMode) 16.dp else 12.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    item {
                        StudentHeaderCard(
                            profile = profile,
                            onStartDailyChallenge = {
                                onStartDailyChallenge(profile.gradeLevel.toInt())
                            },
                        )
                    }

                    item {
                        OnlineKnowledgeStatusCard(
                            onlineSync = onlineSync,
                            targetGrade = targetSyncGrade,
                            onlineTopicsCount = onlineCount,
                            selectedSubject = filters.selectedSubject,
                            isTvMode = isTvMode,
                            onRefreshOnline = {
                                onSyncOnline(targetSyncGrade, filters.selectedSubject, filters.searchQuery.trim())
                            },
                            onDismissError = onClearSyncError,
                        )
                    }

                    item {
                        OutlinedTextField(
                            value = filters.searchQuery,
                            onValueChange = onSearchChange,
                            placeholder = { Text("Tìm kiếm công thức, bài học, môn học...") },
                            leadingIcon = {
                                Icon(Icons.Rounded.Search, contentDescription = "Tìm kiếm")
                            },
                            trailingIcon = {
                                if (filters.searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { onSearchChange("") }) {
                                        Icon(Icons.Rounded.Close, contentDescription = "Xóa tìm kiếm")
                                    }
                                }
                            },
                            singleLine = true,
                            shape = MaterialTheme.shapes.medium,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.surface,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("knowledge_search_input"),
                        )
                    }

                    if (filters.searchQuery.isNotBlank()) {
                        item {
                            OnlineQueryPromptCard(
                                query = filters.searchQuery.trim(),
                                targetGrade = targetSyncGrade,
                                isSyncing = onlineSync.isSyncing,
                                onFetchTopicOnline = {
                                    onSyncOnline(targetSyncGrade, filters.selectedSubject, filters.searchQuery.trim())
                                },
                            )
                        }
                    }

                    item {
                        SchoolLevelSelector(
                            selectedLevel = filters.selectedLevel,
                            onSelectLevel = onSelectLevel,
                        )
                    }

                    item {
                        GradeFilterRow(
                            selectedLevel = filters.selectedLevel,
                            selectedGrade = filters.selectedGrade,
                            onSelectGrade = onSelectGrade,
                        )
                    }

                    item {
                        SubjectFilterRow(
                            selectedSubject = filters.selectedSubject,
                            onSelectSubject = onSelectSubject,
                        )
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Chủ đề trọng tâm (${topics.size})",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                            Text(
                                text = if (filters.selectedGrade != null) {
                                    "Lớp ${filters.selectedGrade} • ${filters.selectedLevel.title}"
                                } else {
                                    filters.selectedLevel.subtitle
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }

                    if (topics.isEmpty()) {
                        item {
                            EmptyKnowledgeCard(
                                searchQuery = filters.searchQuery.trim(),
                                targetGrade = targetSyncGrade,
                                isSyncing = onlineSync.isSyncing,
                                onFetchOnline = {
                                    onSyncOnline(targetSyncGrade, filters.selectedSubject, filters.searchQuery.trim())
                                },
                                onClearFilters = {
                                    onSearchChange("")
                                    onSelectSubject(null)
                                    onSelectGrade(null)
                                }
                            )
                        }
                    } else if (isMultiColumn) {
                        val topicRows = topics.chunked(2)
                        items(
                            items = topicRows,
                            key = { row -> row.joinToString("_") { it.id } },
                        ) { rowTopics ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                rowTopics.forEach { topic ->
                                    Box(modifier = Modifier.weight(1f)) {
                                        KnowledgeTopicCard(
                                            topic = topic,
                                            onClick = { onOpenTopic(topic) },
                                        )
                                    }
                                }
                                if (rowTopics.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    } else {
                        items(topics, key = { it.id }) { topic ->
                            KnowledgeTopicCard(
                                topic = topic,
                                onClick = { onOpenTopic(topic) },
                            )
                        }
                    }

                    item { Spacer(modifier = Modifier.height(16.dp)) }
                }
            }
        }
    }
}

@Composable
private fun StudentHeaderCard(
    profile: UserProfile,
    onStartDailyChallenge: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Chào ${profile.displayName}!",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "Lớp ${profile.gradeLevel} • ${SchoolLevel.fromGrade(profile.gradeLevel.toInt()).title}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocalFireDepartment,
                            contentDescription = "Chuỗi ngày học",
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${profile.currentStreak} ngày",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = "Điểm kinh nghiệm",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${profile.totalXp} XP",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                }
            }
        }

        Card(
            shape = MaterialTheme.shapes.large,
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primary,
                                Color(0xFF4F46E5),
                            )
                        )
                    )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.White.copy(alpha = 0.2f),
                        ) {
                            Text(
                                text = "BÀI TẬP HẰNG NGÀY",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Thử thách Lớp ${profile.gradeLevel}",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "5 câu hỏi tổng hợp 7 môn học mỗi ngày.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.9f),
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = onStartDailyChallenge,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White,
                                contentColor = MaterialTheme.colorScheme.primary,
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .tvFocusHighlight(
                                    shape = RoundedCornerShape(12.dp),
                                    focusedBorderColor = Color.White,
                                )
                                .testTag("start_daily_challenge_banner_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Làm bài ngay", fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Image(
                        painter = painterResource(id = R.drawable.img_study_hero_1796819373455),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(92.dp)
                            .clip(RoundedCornerShape(18.dp)),
                    )
                }
            }
        }
    }
}

@Composable
private fun SchoolLevelSelector(
    selectedLevel: SchoolLevel,
    onSelectLevel: (SchoolLevel) -> Unit,
) {
    val levels = SchoolLevel.entries
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
    ) {
        TabRow(
            selectedTabIndex = levels.indexOf(selectedLevel),
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary,
        ) {
            levels.forEach { level ->
                val shortLabel = when (level) {
                    SchoolLevel.CAP_1 -> "Cấp 1 (1–5)"
                    SchoolLevel.CAP_2 -> "Cấp 2 (6–9)"
                    SchoolLevel.CAP_3 -> "Cấp 3 (10–12)"
                }
                Tab(
                    selected = level == selectedLevel,
                    onClick = { onSelectLevel(level) },
                    text = {
                        Text(
                            text = shortLabel,
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                        )
                    },
                    modifier = Modifier.testTag("level_tab_${level.id}"),
                )
            }
        }
    }
}

@Composable
private fun GradeFilterRow(
    selectedLevel: SchoolLevel,
    selectedGrade: Int?,
    onSelectGrade: (Int?) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        FilterChip(
            selected = selectedGrade == null,
            onClick = { onSelectGrade(null) },
            label = { Text("Tất cả ${selectedLevel.subtitle}") },
            modifier = Modifier
                .tvFocusHighlight(shape = RoundedCornerShape(10.dp), borderWidth = 2.dp)
                .testTag("grade_chip_all"),
        )
        selectedLevel.grades.forEach { grade ->
            val isSelected = selectedGrade == grade
            FilterChip(
                selected = isSelected,
                onClick = { onSelectGrade(if (isSelected) null else grade) },
                label = { Text("Lớp $grade") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                ),
                modifier = Modifier
                    .tvFocusHighlight(shape = RoundedCornerShape(10.dp), borderWidth = 2.dp)
                    .testTag("grade_chip_$grade"),
            )
        }
    }
}

@Composable
private fun SubjectFilterRow(
    selectedSubject: Subject?,
    onSelectSubject: (Subject?) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        FilterChip(
            selected = selectedSubject == null,
            onClick = { onSelectSubject(null) },
            label = { Text("Tất cả 7 môn") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.School,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
            },
            modifier = Modifier
                .tvFocusHighlight(shape = RoundedCornerShape(10.dp), borderWidth = 2.dp)
                .testTag("subject_chip_all"),
        )
        Subject.entries.forEach { subject ->
            val isSelected = selectedSubject == subject
            FilterChip(
                selected = isSelected,
                onClick = { onSelectSubject(if (isSelected) null else subject) },
                label = { Text(subject.shortName) },
                leadingIcon = {
                    Icon(
                        imageVector = subject.icon,
                        contentDescription = null,
                        tint = if (isSelected) MaterialTheme.colorScheme.onPrimary else subject.accentColor,
                        modifier = Modifier.size(18.dp),
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = subject.accentColor,
                    selectedLabelColor = Color.White,
                ),
                modifier = Modifier
                    .tvFocusHighlight(
                        shape = RoundedCornerShape(10.dp),
                        focusedBorderColor = subject.accentColor,
                        borderWidth = 2.dp,
                    )
                    .testTag("subject_chip_${subject.id}"),
            )
        }
    }
}

@Composable
private fun KnowledgeTopicCard(
    topic: KnowledgeTopic,
    onClick: () -> Unit,
) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .tvFocusHighlight(
                shape = MaterialTheme.shapes.medium,
                focusedBorderColor = topic.subject.accentColor,
            )
            .clickable(onClick = onClick)
            .testTag("topic_card_${topic.id}"),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(topic.subject.accentColor.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = topic.subject.icon,
                    contentDescription = topic.subject.fullName,
                    tint = topic.subject.accentColor,
                    modifier = Modifier.size(26.dp),
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = topic.subject.accentColor.copy(alpha = 0.12f),
                    ) {
                        Text(
                            text = topic.subject.fullName,
                            style = MaterialTheme.typography.labelSmall,
                            color = topic.subject.accentColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                    ) {
                        Text(
                            text = topic.gradeLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                    if (topic.isAdvanced) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                        ) {
                            Text(
                                text = "Nâng cao",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            )
                        }
                    }
                    if (topic.id.startsWith("online_") || topic.sourceLabel.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                        ) {
                            Text(
                                text = topic.sourceLabel.ifBlank { "Online" },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = topic.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = topic.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun OnlineKnowledgeStatusCard(
    onlineSync: OnlineSyncState,
    targetGrade: Int,
    onlineTopicsCount: Int,
    selectedSubject: Subject?,
    isTvMode: Boolean,
    onRefreshOnline: () -> Unit,
    onDismissError: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Card(
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface,
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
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
                    val syncModeText = if (onlineSync.autoSyncEnabled) {
                        "Tự động cập nhật • ${onlineSync.syncIntervalHours}h"
                    } else {
                        "Cập nhật thủ công"
                    }
                    Text(
                        text = syncModeText,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (onlineSync.isSyncing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.5.dp,
                            )
                        } else {
                            Icon(
                                imageVector = if (onlineSync.lastSyncedDate.isNotBlank()) {
                                    Icons.Rounded.CloudDone
                                } else {
                                    Icons.Rounded.CloudSync
                                },
                                contentDescription = "Trạng thái tìm kiếm nguồn mạng",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (onlineSync.isSyncing) {
                                "Đang gom học liệu từ mạng..."
                            } else {
                                "Gom kiến thức & bài tập liên tục"
                            },
                            style = MaterialTheme.typography.titleSmall,
                        )
                        val timeText = onlineSync.formattedLastSyncTime()
                        val subtitleText = when {
                            onlineSync.isSyncing && !onlineSync.statusMessage.isNullOrBlank() ->
                                onlineSync.statusMessage
                            !onlineSync.isOnline ->
                                "Đang ngoại tuyến • Đang dùng $onlineTopicsCount bài đã lưu cho Lớp $targetGrade"
                            !onlineSync.statusMessage.isNullOrBlank() ->
                                onlineSync.statusMessage
                            timeText.isNotBlank() ->
                                "Cập nhật $timeText • $onlineTopicsCount bài online (Lớp $targetGrade)"
                            else ->
                                "Kết nối Internet tự động cập nhật cho Lớp $targetGrade"
                        }
                        Text(
                            text = subtitleText,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    FilledTonalButton(
                        onClick = onRefreshOnline,
                        enabled = !onlineSync.isSyncing,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier
                            .tvFocusHighlight(shape = RoundedCornerShape(12.dp), borderWidth = 2.dp)
                            .testTag("sync_online_knowledge_button"),
                    ) {
                        Text(
                            text = if (selectedSubject != null) {
                                "Gom ${selectedSubject.shortName} L$targetGrade"
                            } else {
                                "Gom Lớp $targetGrade"
                            },
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }
        }

        if (onlineSync.latestSources.isNotEmpty()) {
            WebSourcesCard(
                title = "Nguồn giáo dục vừa tổng hợp trên mạng (${onlineSync.latestSources.size})",
                sources = onlineSync.latestSources,
            )
        }

        if (onlineSync.errorMessage != null) {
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
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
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
                    TextButton(onClick = onRefreshOnline) {
                        Text("Thử lại")
                    }
                    IconButton(onClick = onDismissError) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Đóng thông báo lỗi",
                            tint = MaterialTheme.colorScheme.onErrorContainer,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OnlineQueryPromptCard(
    query: String,
    targetGrade: Int,
    isSyncing: Boolean,
    onFetchTopicOnline: () -> Unit,
) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Tìm \"$query\" (Lớp $targetGrade) trên mạng?",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Text(
                    text = "Gom lý thuyết, flashcard và bài tập trắc nghiệm từ nhiều nguồn web.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = onFetchTopicOnline,
                enabled = !isSyncing,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                modifier = Modifier.testTag("fetch_query_online_button"),
            ) {
                if (isSyncing) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                } else {
                    Text("Tìm & gom")
                }
            }
        }
    }
}

@Composable
private fun EmptyKnowledgeCard(
    searchQuery: String,
    targetGrade: Int,
    isSyncing: Boolean,
    onFetchOnline: () -> Unit,
    onClearFilters: () -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(40.dp),
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Không tìm thấy bài học phù hợp",
                style = MaterialTheme.typography.titleMedium,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (searchQuery.isNotEmpty()) {
                    "Bạn có thể tìm \"$searchQuery\" (Lớp $targetGrade) từ các nguồn trên mạng hoặc xóa bộ lọc."
                } else {
                    "Thử tìm & gom học liệu Lớp $targetGrade từ mạng hoặc chọn tất cả các lớp nhé."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = onClearFilters) {
                    Text("Xem tất cả")
                }
                Button(
                    onClick = onFetchOnline,
                    enabled = !isSyncing,
                ) {
                    Text(if (searchQuery.isNotEmpty()) "Tìm trên mạng" else "Gom Lớp $targetGrade")
                }
            }
        }
    }
}

@Composable
private fun TopicDetailView(
    topic: KnowledgeTopic,
    onBack: () -> Unit,
    onPracticeFlashcards: () -> Unit,
    onPracticeQuiz: () -> Unit,
) {
    BackHandler(onBack = onBack)

    val isTvMode = rememberIsTvDevice()
    BoxWithConstraints(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        val contentMaxWidth = if (isTvMode || maxWidth >= 820.dp) 960.dp else 720.dp
        Column(
            modifier = Modifier
                .widthIn(max = contentMaxWidth)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = if (isTvMode) 24.dp else 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("topic_detail_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Quay lại",
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Column {
                    Text(
                        text = "${topic.subject.fullName} • ${topic.gradeLabel}",
                        style = MaterialTheme.typography.labelLarge,
                        color = topic.subject.accentColor,
                    )
                    Text(
                        text = buildString {
                            append(topic.level.title)
                            if (topic.isAdvanced) append(" • Nâng cao")
                            if (topic.sourceLabel.isNotBlank()) append(" • Nguồn: ${topic.sourceLabel}")
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Text(
                text = topic.title,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
            )

            Text(
                text = topic.summary,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "Kiến thức & Công thức cốt lõi",
                        style = MaterialTheme.typography.titleMedium,
                        color = topic.subject.accentColor,
                    )
                    topic.keyPoints.forEach { point ->
                        Row(verticalAlignment = Alignment.Top) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = topic.subject.accentColor,
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = point,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }

            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                ),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Ví dụ minh họa",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = topic.example,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }

            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                ),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lightbulb,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Mẹo ghi nhớ nhanh",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = topic.tip,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                    }
                }
            }

            if (topic.sources.isNotEmpty()) {
                WebSourcesCard(
                    title = "Nguồn tham khảo đã tổng hợp (${topic.sources.size})",
                    sources = topic.sources,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedButton(
                    onClick = onPracticeFlashcards,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("topic_flashcard_button"),
                ) {
                    Icon(Icons.Rounded.Style, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Ôn Flashcard")
                }
                Button(
                    onClick = onPracticeQuiz,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("topic_quiz_button"),
                ) {
                    Icon(Icons.Rounded.Quiz, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Làm bài tập")
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}
