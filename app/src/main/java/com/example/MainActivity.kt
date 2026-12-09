package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.outlined.AutoGraph
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.CurriculumRepository
import com.example.data.OnlineKnowledgeService
import com.example.data.StudyProgressRepository
import com.example.data.local.StudyDatabase
import com.example.ui.screens.DailyExerciseScreen
import com.example.ui.screens.FlashcardScreen
import com.example.ui.screens.KnowledgeScreen
import com.example.ui.screens.WeeklyStatsScreen
import com.example.ui.theme.HocTotTheme
import com.example.viewmodel.MainTab
import com.example.viewmodel.StudyUiState
import com.example.viewmodel.StudyViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        setContent {
            HocTotTheme {
                MainStudyShell()
            }
        }
    }
}

@Composable
private fun MainStudyShell() {
    val studyViewModel: StudyViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val db = StudyDatabase.getInstance(app)
                StudyViewModel(
                    progressRepo = StudyProgressRepository(db.studyDao()),
                    curriculumRepo = CurriculumRepository(),
                    onlineService = OnlineKnowledgeService(),
                )
            }
        },
    )

    val uiState by studyViewModel.uiState.collectAsStateWithLifecycle()
    val filters by studyViewModel.filters.collectAsStateWithLifecycle()
    val onlineSync by studyViewModel.onlineSync.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(filters.feedbackBanner) {
        val msg = filters.feedbackBanner
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            studyViewModel.clearBanner()
        }
    }

    val tabs = MainTab.entries

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideScreen = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!isWideScreen) {
                    NavigationBar {
                        tabs.forEach { tab ->
                            val selected = filters.selectedTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { studyViewModel.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = tabIcon(tab, selected),
                                        contentDescription = tab.title,
                                    )
                                },
                                label = { Text(tab.title) },
                                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}"),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (isWideScreen) {
                    NavigationRail(modifier = Modifier.fillMaxHeight()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        tabs.forEach { tab ->
                            val selected = filters.selectedTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { studyViewModel.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = tabIcon(tab, selected),
                                        contentDescription = tab.title,
                                    )
                                },
                                label = { Text(tab.title) },
                                modifier = Modifier.testTag("nav_rail_${tab.name.lowercase()}"),
                            )
                        }
                    }
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    when (val state = uiState) {
                        is StudyUiState.Loading -> {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                            ) {
                                CircularProgressIndicator()
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "Đang chuẩn bị bài học...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }

                        is StudyUiState.Ready -> {
                            when (filters.selectedTab) {
                                MainTab.KNOWLEDGE -> KnowledgeScreen(
                                    profile = state.profile,
                                    filters = filters,
                                    cachedTopics = state.cachedTopics,
                                    onlineSync = onlineSync,
                                    curriculumRepo = studyViewModel.curriculumRepo,
                                    onSelectLevel = studyViewModel::selectLevel,
                                    onSelectSubject = studyViewModel::selectSubject,
                                    onSearchChange = studyViewModel::updateSearchQuery,
                                    onOpenTopic = studyViewModel::openTopic,
                                    onStartDailyChallenge = studyViewModel::startDailyChallenge,
                                    onGoToFlashcards = { level, subject ->
                                        studyViewModel.setFlashcardFilter(level, subject)
                                        studyViewModel.selectTab(MainTab.FLASHCARDS)
                                    },
                                    onStartSubjectPractice = studyViewModel::startSubjectPractice,
                                    onSyncOnline = { subject, query ->
                                        studyViewModel.syncOnlineContent(
                                            grade = state.profile.gradeLevel.toInt(),
                                            subject = subject,
                                            customQuery = query,
                                        )
                                    },
                                    onClearSyncError = studyViewModel::clearOnlineError,
                                )

                                MainTab.FLASHCARDS -> {
                                    val deck = studyViewModel.buildUnifiedFlashcards(state)
                                    FlashcardScreen(
                                        deck = deck,
                                        filters = filters,
                                        onlineSync = onlineSync,
                                        defaultGrade = state.profile.gradeLevel.toInt(),
                                        onSetFilter = studyViewModel::setFlashcardFilter,
                                        onFlipCard = studyViewModel::toggleCardFlip,
                                        onToggleHint = studyViewModel::toggleCardHint,
                                        onMoveCard = studyViewModel::moveFlashcard,
                                        onMarkReviewed = studyViewModel::markFlashcardReviewed,
                                        onCreateCustomCard = studyViewModel::createCustomFlashcard,
                                        onDeleteCustomCard = studyViewModel::deleteCustomFlashcard,
                                        onSyncOnlineCards = {
                                            studyViewModel.syncOnlineContent(
                                                grade = state.profile.gradeLevel.toInt(),
                                                subject = filters.flashcardSubjectFilter,
                                            )
                                        },
                                        onClearSyncError = studyViewModel::clearOnlineError,
                                    )
                                }

                                MainTab.DAILY_EXERCISE -> DailyExerciseScreen(
                                    profile = state.profile,
                                    dailyLogs = state.dailyLogs,
                                    quizSession = filters.quizSession,
                                    onlineSync = onlineSync,
                                    selectedLevel = filters.selectedLevel,
                                    onStartDailyChallenge = studyViewModel::startDailyChallenge,
                                    onStartSubjectPractice = studyViewModel::startSubjectPractice,
                                    onGenerateOnlineQuiz = studyViewModel::generateAndStartOnlineQuiz,
                                    onClearSyncError = studyViewModel::clearOnlineError,
                                    onSelectOption = studyViewModel::selectQuizOption,
                                    onAdvanceQuiz = studyViewModel::advanceQuiz,
                                    onCloseQuiz = studyViewModel::closeQuiz,
                                )

                                MainTab.PROGRESS -> WeeklyStatsScreen(
                                    profile = state.profile,
                                    dailyLogs = state.dailyLogs,
                                    onUpdateProfileSettings = studyViewModel::updateProfileSettings,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun tabIcon(tab: MainTab, selected: Boolean) = when (tab) {
    MainTab.KNOWLEDGE -> if (selected) Icons.AutoMirrored.Rounded.MenuBook else Icons.AutoMirrored.Outlined.MenuBook
    MainTab.FLASHCARDS -> if (selected) Icons.Rounded.Style else Icons.Outlined.Style
    MainTab.DAILY_EXERCISE -> if (selected) Icons.Rounded.Quiz else Icons.Outlined.Quiz
    MainTab.PROGRESS -> if (selected) Icons.Rounded.AutoGraph else Icons.Outlined.AutoGraph
}
