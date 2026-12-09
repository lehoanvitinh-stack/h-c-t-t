package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Flip
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.SchoolLevel
import com.example.model.Subject
import com.example.model.UnifiedFlashcard
import com.example.ui.components.rememberIsTvDevice
import com.example.ui.components.tvFocusHighlight
import com.example.viewmodel.OnlineSyncState
import com.example.viewmodel.StudyFilterState

@Composable
fun FlashcardScreen(
    deck: List<UnifiedFlashcard>,
    filters: StudyFilterState,
    onlineSync: OnlineSyncState,
    defaultGrade: Int,
    onSetFilter: (SchoolLevel?, Int?, Subject?) -> Unit,
    onFlipCard: () -> Unit,
    onToggleHint: () -> Unit,
    onMoveCard: (Int, Int) -> Unit,
    onMarkReviewed: (UnifiedFlashcard, Boolean, Int) -> Unit,
    onCreateCustomCard: (Subject, Int, String, String, String) -> Unit,
    onDeleteCustomCard: (String) -> Unit,
    onSyncOnlineCards: (Int) -> Unit,
    onClearSyncError: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showCreateDialog by remember { mutableStateOf(false) }
    val isTvMode = rememberIsTvDevice()

    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        val isWide = isTvMode || maxWidth >= 820.dp
        val contentMaxWidth = if (isTvMode) 1140.dp else if (isWide) 960.dp else 700.dp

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
                        text = "Flashcard ghi nhớ",
                        style = MaterialTheme.typography.headlineSmall,
                    )
                    Text(
                        text = "Chạm vào thẻ để lật xem đáp án",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val syncGrade = filters.flashcardGradeFilter ?: defaultGrade
                    FilledTonalButton(
                        onClick = { onSyncOnlineCards(syncGrade) },
                        enabled = !onlineSync.isSyncing,
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("sync_online_flashcards_button"),
                    ) {
                        if (onlineSync.isSyncing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                            )
                        } else {
                            Icon(
                                Icons.Rounded.CloudSync,
                                contentDescription = "Gom thẻ từ mạng",
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Gom Lớp $syncGrade")
                    }
                    Button(
                        onClick = { showCreateDialog = true },
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("create_flashcard_button"),
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Tạo thẻ")
                    }
                }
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
                        TextButton(onClick = { onSyncOnlineCards(filters.flashcardGradeFilter ?: defaultGrade) }) {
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

            // Level filter row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(
                    selected = filters.flashcardLevelFilter == null,
                    onClick = { onSetFilter(null, null, filters.flashcardSubjectFilter) },
                    label = { Text("Mọi cấp") },
                )
                SchoolLevel.entries.forEach { level ->
                    val label = when (level) {
                        SchoolLevel.CAP_1 -> "Cấp 1 (1–5)"
                        SchoolLevel.CAP_2 -> "Cấp 2 (6–9)"
                        SchoolLevel.CAP_3 -> "Cấp 3 (10–12)"
                    }
                    FilterChip(
                        selected = filters.flashcardLevelFilter == level,
                        onClick = {
                            val next = if (filters.flashcardLevelFilter == level) null else level
                            onSetFilter(next, null, filters.flashcardSubjectFilter)
                        },
                        label = { Text(label) },
                    )
                }
            }

            // Individual Grade 1–12 filter row
            val visibleGrades = filters.flashcardLevelFilter?.grades ?: (1..12)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(
                    selected = filters.flashcardGradeFilter == null,
                    onClick = { onSetFilter(filters.flashcardLevelFilter, null, filters.flashcardSubjectFilter) },
                    label = { Text("Tất cả lớp") },
                )
                visibleGrades.forEach { grade ->
                    val selected = filters.flashcardGradeFilter == grade
                    FilterChip(
                        selected = selected,
                        onClick = {
                            val nextGrade = if (selected) null else grade
                            val nextLevel = if (nextGrade != null) SchoolLevel.fromGrade(nextGrade) else filters.flashcardLevelFilter
                            onSetFilter(nextLevel, nextGrade, filters.flashcardSubjectFilter)
                        },
                        label = { Text("Lớp $grade") },
                    )
                }
            }

            // Subject filter row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(
                    selected = filters.flashcardSubjectFilter == null,
                    onClick = { onSetFilter(filters.flashcardLevelFilter, filters.flashcardGradeFilter, null) },
                    label = { Text("Tất cả môn") },
                )
                Subject.entries.forEach { subject ->
                    val selected = filters.flashcardSubjectFilter == subject
                    FilterChip(
                        selected = selected,
                        onClick = {
                            val next = if (selected) null else subject
                            onSetFilter(filters.flashcardLevelFilter, filters.flashcardGradeFilter, next)
                        },
                        label = { Text(subject.shortName) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = subject.accentColor,
                            selectedLabelColor = Color.White,
                        ),
                    )
                }
            }

            if (deck.isEmpty()) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Style,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(44.dp),
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Chưa có thẻ nào trong bộ lọc này",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Bạn có thể đổi bộ lọc hoặc bấm \"Tạo thẻ\" để tự thêm flashcard mới.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            } else {
                val safeIndex = filters.flashcardIndex.coerceIn(0, deck.lastIndex)
                val card = deck[safeIndex]
                val masteredCount = deck.count { it.mastered }

                val progressSection: @Composable () -> Unit = {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "Thẻ ${safeIndex + 1} / ${deck.size}",
                                style = MaterialTheme.typography.labelLarge,
                            )
                            Text(
                                text = "Đã thuộc $masteredCount / ${deck.size}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.tertiary,
                            )
                        }
                        LinearProgressIndicator(
                            progress = { masteredCount.toFloat() / deck.size.coerceAtLeast(1) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                        )
                    }
                }

                val reviewActionsSection: @Composable () -> Unit = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            OutlinedButton(
                                onClick = { onMarkReviewed(card, false, deck.size) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp)
                                    .tvFocusHighlight(shape = RoundedCornerShape(26.dp), borderWidth = 2.dp)
                                    .testTag("flashcard_review_again_button"),
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Cần ôn lại")
                            }
                            Button(
                                onClick = { onMarkReviewed(card, true, deck.size) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.tertiary,
                                    contentColor = MaterialTheme.colorScheme.onTertiary,
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp)
                                    .tvFocusHighlight(shape = RoundedCornerShape(26.dp), borderWidth = 2.dp)
                                    .testTag("flashcard_mastered_button"),
                            ) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Đã nhớ")
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            TextButton(
                                onClick = { onMoveCard(-1, deck.size) },
                                modifier = Modifier
                                    .tvFocusHighlight(shape = RoundedCornerShape(12.dp), borderWidth = 2.dp)
                                    .testTag("flashcard_prev_button"),
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Thẻ trước")
                            }
                            TextButton(
                                onClick = onFlipCard,
                                modifier = Modifier.tvFocusHighlight(shape = RoundedCornerShape(12.dp), borderWidth = 2.dp),
                            ) {
                                Icon(Icons.Rounded.Flip, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (filters.isCardFlipped) "Xem câu hỏi" else "Lật đáp án")
                            }
                            TextButton(
                                onClick = { onMoveCard(1, deck.size) },
                                modifier = Modifier
                                    .tvFocusHighlight(shape = RoundedCornerShape(12.dp), borderWidth = 2.dp)
                                    .testTag("flashcard_next_button"),
                            ) {
                                Text("Thẻ sau")
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null)
                            }
                        }
                    }
                }

                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(modifier = Modifier.weight(1.2f)) {
                            FlipFlashcard(
                                card = card,
                                isFlipped = filters.isCardFlipped,
                                showHint = filters.showCardHint,
                                onFlip = onFlipCard,
                                onToggleHint = onToggleHint,
                                onDeleteCustom = if (card.isCustom) {
                                    { onDeleteCustomCard(card.key) }
                                } else null,
                            )
                        }
                        Column(
                            modifier = Modifier.weight(0.9f),
                            verticalArrangement = Arrangement.spacedBy(18.dp),
                        ) {
                            progressSection()
                            reviewActionsSection()
                        }
                    }
                } else {
                    progressSection()
                    FlipFlashcard(
                        card = card,
                        isFlipped = filters.isCardFlipped,
                        showHint = filters.showCardHint,
                        onFlip = onFlipCard,
                        onToggleHint = onToggleHint,
                        onDeleteCustom = if (card.isCustom) {
                            { onDeleteCustomCard(card.key) }
                        } else null,
                    )
                    reviewActionsSection()
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showCreateDialog) {
        CreateFlashcardDialog(
            initialSubject = filters.flashcardSubjectFilter ?: Subject.MATH,
            initialGrade = defaultGrade,
            onDismiss = { showCreateDialog = false },
            onSave = { subject, grade, front, back, hint ->
                onCreateCustomCard(subject, grade, front, back, hint)
                showCreateDialog = false
            },
        )
    }
}

@Composable
private fun FlipFlashcard(
    card: UnifiedFlashcard,
    isFlipped: Boolean,
    showHint: Boolean,
    onFlip: () -> Unit,
    onToggleHint: () -> Unit,
    onDeleteCustom: (() -> Unit)?,
) {
    val rotation by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "flashcard_flip_rotation",
    )

    Card(
        shape = MaterialTheme.shapes.large,
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (rotation <= 90f) {
                MaterialTheme.colorScheme.surface
            } else {
                MaterialTheme.colorScheme.primaryContainer
            },
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(280.dp)
            .tvFocusHighlight(
                shape = MaterialTheme.shapes.large,
                focusedBorderColor = card.subject.accentColor,
            )
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 12f * density
            }
            .clickable(onClick = onFlip)
            .testTag("flashcard_interactive_card"),
    ) {
        if (rotation <= 90f) {
            // Front side
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = card.subject.accentColor.copy(alpha = 0.14f),
                        ) {
                            Text(
                                text = "${card.subject.fullName} • Lớp ${card.grade}",
                                style = MaterialTheme.typography.labelSmall,
                                color = card.subject.accentColor,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                        if (card.isCustom) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer,
                            ) {
                                Text(
                                    text = "Tự tạo",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                )
                            }
                        } else if (card.key.startsWith("online_fc_")) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.tertiaryContainer,
                            ) {
                                Text(
                                    text = "Online",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                )
                            }
                        }
                    }

                    if (onDeleteCustom != null) {
                        IconButton(onClick = onDeleteCustom) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "Xóa thẻ tự tạo",
                                tint = MaterialTheme.colorScheme.error,
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = card.front,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    if (showHint && card.hint.isNotBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                        ) {
                            Text(
                                text = "Gợi ý: ${card.hint}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (card.hint.isNotBlank()) {
                        TextButton(onClick = onToggleHint) {
                            Icon(Icons.Rounded.Lightbulb, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (showHint) "Ẩn gợi ý" else "Xem gợi ý")
                        }
                    } else {
                        Spacer(modifier = Modifier.width(1.dp))
                    }
                    Text(
                        text = "Chạm để lật",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        } else {
            // Back side (flipped horizontally so text reads normally)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { rotationY = 180f }
                    .padding(20.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "ĐÁP ÁN / GHI NHỚ",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = card.back,
                    style = MaterialTheme.typography.titleLarge,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Text(
                    text = if (card.mastered) "Trạng thái: Đã thuộc (ôn ${card.reviewCount} lần)" else "Chạm để quay lại mặt trước",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                )
            }
        }
    }
}

@Composable
private fun CreateFlashcardDialog(
    initialSubject: Subject,
    initialGrade: Int,
    onDismiss: () -> Unit,
    onSave: (Subject, Int, String, String, String) -> Unit,
) {
    var selectedSubject by remember { mutableStateOf(initialSubject) }
    var selectedGrade by remember { mutableIntStateOf(initialGrade.coerceIn(1, 12)) }
    var front by remember { mutableStateOf("") }
    var back by remember { mutableStateOf("") }
    var hint by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Tạo Flashcard mới") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text("Chọn môn học:", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Subject.entries.forEach { subject ->
                        FilterChip(
                            selected = selectedSubject == subject,
                            onClick = { selectedSubject = subject },
                            label = { Text(subject.shortName) },
                        )
                    }
                }

                Text("Chọn lớp (1–12):", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    (1..12).forEach { grade ->
                        FilterChip(
                            selected = selectedGrade == grade,
                            onClick = { selectedGrade = grade },
                            label = { Text("Lớp $grade") },
                        )
                    }
                }

                OutlinedTextField(
                    value = front,
                    onValueChange = { if (it.length <= 200) front = it },
                    label = { Text("Mặt trước (Câu hỏi / Khái niệm)") },
                    maxLines = 3,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dialog_flashcard_front_input"),
                )
                OutlinedTextField(
                    value = back,
                    onValueChange = { if (it.length <= 400) back = it },
                    label = { Text("Mặt sau (Đáp án / Công thức)") },
                    maxLines = 4,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dialog_flashcard_back_input"),
                )
                OutlinedTextField(
                    value = hint,
                    onValueChange = { if (it.length <= 120) hint = it },
                    label = { Text("Gợi ý (không bắt buộc)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(selectedSubject, selectedGrade, front, back, hint) },
                enabled = front.isNotBlank() && back.isNotBlank(),
                modifier = Modifier.testTag("dialog_flashcard_save_button"),
            ) {
                Text("Lưu thẻ")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Hủy")
            }
        },
    )
}
