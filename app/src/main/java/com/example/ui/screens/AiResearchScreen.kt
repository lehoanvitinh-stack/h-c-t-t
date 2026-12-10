package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.TravelExplore
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.AiResearchNote
import com.example.model.ExerciseQuestion
import com.example.model.Subject
import com.example.ui.components.FormattedStudyText
import com.example.ui.components.NetworkStatusBadge
import com.example.ui.components.WebSourcesCard
import com.example.ui.components.rememberIsTvDevice
import com.example.ui.components.tvFocusHighlight
import com.example.viewmodel.AiResearchState
import com.example.viewmodel.OnlineSyncState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val QUICK_RESEARCH_PROMPTS = listOf(
    "Tìm bài tập nâng cao & đề HSG hay",
    "Cập nhật kiến thức mới GDPT 2018",
    "Mẹo giải nhanh trắc nghiệm & bẫy dễ sai",
    "Tổng hợp chuyên đề trọng tâm từ nhiều nguồn",
)

@Composable
fun AiResearchScreen(
    defaultGrade: Int,
    aiResearch: AiResearchState,
    onlineSync: OnlineSyncState,
    onRunResearch: (query: String, grade: Int, subject: Subject?, includeAdvanced: Boolean) -> Unit,
    onClearError: () -> Unit,
    onPracticeGenerated: (List<ExerciseQuestion>, Int, Subject?) -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedGrade by rememberSaveable { mutableIntStateOf(defaultGrade.coerceIn(1, 12)) }
    var selectedSubjectId by rememberSaveable { mutableStateOf<String?>(null) }
    var includeAdvanced by rememberSaveable { mutableStateOf(true) }
    var queryText by rememberSaveable { mutableStateOf("") }

    val selectedSubject = selectedSubjectId?.let { Subject.fromId(it) }
    val isTvMode = rememberIsTvDevice()

    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        val isWide = isTvMode || maxWidth >= 820.dp
        val contentMaxWidth = if (isTvMode) 1180.dp else if (isWide) 980.dp else 720.dp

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
                            text = "Trợ lý AI tìm kiếm & tạo đề",
                            style = MaterialTheme.typography.headlineSmall,
                        )
                        Text(
                            text = "AI tự tìm trên Internet, cập nhật kiến thức mới & sinh bài nâng cao không trùng.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    NetworkStatusBadge(
                        isOnline = onlineSync.isOnline,
                        connectionLabel = onlineSync.connectionLabel,
                        isSyncing = aiResearch.isSearching,
                        isTvMode = isTvMode,
                    )
                }
            }

            // Research Configuration Card
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = "Chọn lớp & môn cần AI nghiên cứu",
                            style = MaterialTheme.typography.titleSmall,
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            (1..12).forEach { grade ->
                                FilterChip(
                                    selected = selectedGrade == grade,
                                    onClick = { selectedGrade = grade },
                                    label = { Text("Lớp $grade") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                    ),
                                    modifier = Modifier
                                        .tvFocusHighlight(shape = RoundedCornerShape(10.dp), borderWidth = 2.dp)
                                        .testTag("ai_grade_chip_$grade"),
                                )
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            FilterChip(
                                selected = selectedSubject == null,
                                onClick = { selectedSubjectId = null },
                                label = { Text("Tổng hợp 7 môn") },
                                modifier = Modifier.testTag("ai_subject_all"),
                            )
                            Subject.entries.forEach { subj ->
                                FilterChip(
                                    selected = selectedSubject == subj,
                                    onClick = {
                                        selectedSubjectId = if (selectedSubject == subj) null else subj.id
                                    },
                                    label = { Text(subj.shortName) },
                                    modifier = Modifier.testTag("ai_subject_${subj.id}"),
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Ưu tiên tạo bài tập Nâng cao & Vận dụng cao",
                                    style = MaterialTheme.typography.labelLarge,
                                )
                                Text(
                                    text = "Tự động lọc bỏ các câu hỏi đã có trong máy",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Switch(
                                checked = includeAdvanced,
                                onCheckedChange = { includeAdvanced = it },
                                modifier = Modifier.testTag("ai_advanced_switch"),
                            )
                        }

                        OutlinedTextField(
                            value = queryText,
                            onValueChange = { queryText = it },
                            label = { Text("Nhập chuyên đề, dạng toán hoặc kiến thức cần tìm") },
                            placeholder = {
                                Text("VD: Phương trình bậc 2 chứa tham số m, Câu bị động nâng cao...")
                            },
                            leadingIcon = {
                                Icon(Icons.Rounded.TravelExplore, contentDescription = null)
                            },
                            trailingIcon = {
                                if (queryText.isNotEmpty()) {
                                    IconButton(onClick = { queryText = "" }) {
                                        Icon(Icons.Rounded.Close, contentDescription = "Xóa nội dung")
                                    }
                                }
                            },
                            maxLines = 3,
                            shape = MaterialTheme.shapes.medium,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.surface,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ai_research_input"),
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            QUICK_RESEARCH_PROMPTS.forEachIndexed { idx, prompt ->
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                                    onClick = {
                                        queryText = prompt
                                        onRunResearch(prompt, selectedGrade, selectedSubject, includeAdvanced)
                                    },
                                    modifier = Modifier
                                        .tvFocusHighlight(shape = RoundedCornerShape(10.dp), borderWidth = 2.dp)
                                        .testTag("ai_quick_prompt_$idx"),
                                ) {
                                    Text(
                                        text = prompt,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                    )
                                }
                            }
                        }

                        Button(
                            onClick = {
                                onRunResearch(queryText, selectedGrade, selectedSubject, includeAdvanced)
                            },
                            enabled = !aiResearch.isSearching,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .tvFocusHighlight(shape = RoundedCornerShape(26.dp), borderWidth = 2.dp)
                                .testTag("ai_research_submit_button"),
                        ) {
                            if (aiResearch.isSearching) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = aiResearch.statusMessage ?: "AI đang tìm kiếm...",
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            } else {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "AI tìm kiếm & tạo kiến thức mới (Lớp $selectedGrade)",
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }
            }

            if (aiResearch.errorMessage != null) {
                item {
                    Card(
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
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
                                text = aiResearch.errorMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.weight(1f),
                            )
                            TextButton(
                                onClick = {
                                    onRunResearch(queryText, selectedGrade, selectedSubject, includeAdvanced)
                                },
                            ) {
                                Text("Thử lại")
                            }
                            IconButton(onClick = onClearError) {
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

            if (aiResearch.lastGeneratedQuestions.isNotEmpty()) {
                item {
                    Card(
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f),
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Bộ bài tập AI vừa tạo (${aiResearch.lastGeneratedQuestions.size} câu)",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = "Đã lưu vào kho bài tập không trùng của máy.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = {
                                    onPracticeGenerated(
                                        aiResearch.lastGeneratedQuestions,
                                        aiResearch.lastGeneratedGrade,
                                        aiResearch.lastGeneratedSubject,
                                    )
                                },
                                modifier = Modifier.testTag("ai_practice_generated_button"),
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Làm ngay")
                            }
                        }
                    }
                }
            }

            if (aiResearch.history.isEmpty() && !aiResearch.isSearching) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(30.dp),
                                )
                            }
                            Text(
                                text = "Sẵn sàng tra cứu đa nguồn cho bạn",
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Text(
                                text = "Chọn một gợi ý nhanh hoặc nhập chủ đề bất kỳ để AI tìm kiếm trên mạng, tóm tắt kiến thức mới và sinh bộ bài tập nâng cao.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            } else {
                items(aiResearch.history, key = { it.id }) { note ->
                    AiResearchNoteCard(note = note)
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun AiResearchNoteCard(note: AiResearchNote) {
    val fmt = remember { SimpleDateFormat("HH:mm • dd/MM", Locale.getDefault()) }
    val subjectLabel = note.subject?.fullName ?: "Tổng hợp 7 môn"
    Card(
        shape = MaterialTheme.shapes.large,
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
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                    ) {
                        Text(
                            text = "Lớp ${note.grade} • $subjectLabel",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                    ) {
                        Text(
                            text = "+${note.topicsCreated} chuyên đề, +${note.exercisesCreated} câu mới",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                }
                Text(
                    text = fmt.format(Date(note.createdAtMillis)),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            FormattedStudyText(
                text = note.query,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
            )

            FormattedStudyText(
                text = note.answerText,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )

            if (note.searchQueries.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    note.searchQueries.forEach { sq ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                        ) {
                            Text(
                                text = "Google: $sq",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    }
                }
            }

            if (note.sources.isNotEmpty()) {
                WebSourcesCard(
                    title = "Nguồn mạng AI đã tham khảo (${note.sources.size})",
                    sources = note.sources,
                )
            }
        }
    }
}
