package com.example.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.example.ui.components.AppBottomBar
import com.example.ui.components.AppTopBar
import com.example.ui.components.LevelSelectorDialog
import com.example.ui.components.SessionSummaryDialog
import com.example.ui.screens.ConversationScreen
import com.example.ui.screens.DailyLessonScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.QuizGamesScreen
import com.example.ui.screens.ScenariosScreen

import com.example.ui.components.NotificationSettingsDialog
import com.example.ui.screens.AuthScreen

@Composable
fun MainScreen(viewModel: TutorViewModel) {
    val currentTab by viewModel.currentTab.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()
    val showLevelSelector by viewModel.showLevelSelector.collectAsState()
    val showSessionSummary by viewModel.showSessionSummary.collectAsState()
    val sessionSummaryData by viewModel.sessionSummaryData.collectAsState()
    val showNotificationSettings by viewModel.showNotificationSettings.collectAsState()

    // Render Auth Screen if user is not logged in
    if (userProfile?.isLoggedIn == false) {
        AuthScreen(viewModel = viewModel)
        return
    }

    Scaffold(
        topBar = {
            AppTopBar(
                userProfile = userProfile,
                onLevelClick = { viewModel.toggleLevelSelector(true) },
                onResetChat = { viewModel.triggerSessionSummary() },
                onOpenNotifications = { viewModel.toggleNotificationSettings(true) },
                onLogout = { viewModel.logout() }
            )
        },
        bottomBar = {
            AppBottomBar(
                currentTab = currentTab,
                onTabSelected = { viewModel.setTab(it) }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentTab) {
                ScreenTab.PRACTICE -> ConversationScreen(viewModel = viewModel)
                ScreenTab.SCENARIOS -> ScenariosScreen(viewModel = viewModel)
                ScreenTab.DAILY_LESSON -> DailyLessonScreen(viewModel = viewModel)
                ScreenTab.QUIZZES -> QuizGamesScreen(viewModel = viewModel)
                ScreenTab.PROGRESS -> ProgressScreen(viewModel = viewModel)
            }
        }
    }

    if (showNotificationSettings) {
        NotificationSettingsDialog(
            userProfile = userProfile,
            onSave = { enabled, time, streakAlerts ->
                viewModel.saveNotificationSettings(enabled, time, streakAlerts)
            },
            onDismiss = {
                viewModel.toggleNotificationSettings(false)
            }
        )
    }

    if (showLevelSelector) {
        LevelSelectorDialog(
            currentLevel = userProfile?.level ?: "Beginner",
            onLevelSelect = { level ->
                viewModel.setLevel(level)
            },
            onDismiss = {
                viewModel.toggleLevelSelector(false)
            }
        )
    }

    if (showSessionSummary) {
        SessionSummaryDialog(
            summaryData = sessionSummaryData,
            onStartNewSession = {
                viewModel.startNewSessionFromSummary()
            },
            onDismiss = {
                viewModel.dismissSessionSummary()
            }
        )
    }
}
