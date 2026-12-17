package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ai.configureAppCheck
import com.example.ui.components.FloatingBottomNavBar
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.CommunityScreen
import com.example.ui.screens.FixturesAndResultsScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.LiveScoresScreen
import com.example.ui.screens.MatchDetailScreen
import com.example.ui.screens.PredictionsScreen
import com.example.ui.screens.ProfileAndAuthScreen
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.Odds24Theme
import com.example.ui.viewmodel.Odds24AiViewModel
import com.example.ui.viewmodel.Odds24Tab
import com.example.ui.viewmodel.Odds24ViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Configure Firebase App Check before any UI, ViewModels, or Firebase operations.
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        setContent {
            Odds24Theme {
                Odds24AppShell()
            }
        }
    }
}

@Composable
fun Odds24AppShell(
    viewModel: Odds24ViewModel = viewModel(),
    aiViewModel: Odds24AiViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val aiMatchInsightId by aiViewModel.matchInsightMatchId.collectAsStateWithLifecycle()
    val aiMatchInsightState by aiViewModel.matchInsightState.collectAsStateWithLifecycle()
    val aiChatMessages by aiViewModel.chatMessages.collectAsStateWithLifecycle()
    val aiChatState by aiViewModel.chatState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.bannerMessage) {
        val msg = state.bannerMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.dismissBanner()
        }
    }

    LaunchedEffect(state.selectedMatchId) {
        state.selectedMatchId?.let { aiViewModel.resetMatchInsightIfNeeded(it) }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = ObsidianBg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.padding(bottom = 92.dp)
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(MidnightSurface.copy(alpha = 0.45f), ObsidianBg)
                    )
                )
                .padding(innerPadding)
                .statusBarsPadding()
        ) {
            val selectedMatch = state.selectedMatch

            when {
                selectedMatch != null -> {
                    val activeInsight = if (aiMatchInsightId == selectedMatch.id) {
                        aiMatchInsightState
                    } else {
                        com.example.ui.viewmodel.AiUiState.Idle
                    }
                    MatchDetailScreen(
                        match = selectedMatch,
                        aiInsightState = activeInsight,
                        onGenerateAiInsight = { aiViewModel.analyzeMatch(selectedMatch) },
                        onBack = { viewModel.closeMatchDetail() }
                    )
                }

                state.showAdminDashboard && state.currentUser?.isAdmin() == true -> {
                    AdminDashboardScreen(
                        state = state,
                        onBack = { viewModel.setAdminDashboardOpen(false) },
                        onToggleUserSuspended = { viewModel.toggleUserSuspended(it) },
                        onToggleUserRole = { viewModel.toggleUserRole(it) },
                        onSaveMatch = { viewModel.saveMatch(it) },
                        onDeleteMatch = { viewModel.deleteMatch(it) },
                        onSavePrediction = { viewModel.savePrediction(it) },
                        onDeletePrediction = { viewModel.deletePrediction(it) },
                        onDeletePost = { viewModel.deletePost(it) },
                        onResetDemoFeed = { viewModel.resetSimulatedFeed() }
                    )
                }

                else -> {
                    AnimatedContent(
                        targetState = state.selectedTab,
                        transitionSpec = {
                            fadeIn(animationSpec = tween(220)) togetherWith
                                fadeOut(animationSpec = tween(180))
                        },
                        label = "tab_transition"
                    ) { tab ->
                        when (tab) {
                            Odds24Tab.HOME -> HomeDashboardScreen(
                                state = state,
                                onNavigateTab = { viewModel.selectTab(it) },
                                onOpenResults = { viewModel.openResultsView() },
                                onMatchClick = { viewModel.openMatchDetail(it) }
                            )

                            Odds24Tab.LIVE -> LiveScoresScreen(
                                state = state,
                                onSelectLeague = { viewModel.selectLeague(it) },
                                onSearchChange = { viewModel.setSearchQuery(it) },
                                onRefreshClock = { viewModel.refreshLiveMatchesNow() },
                                onToggleAutoTicker = { viewModel.toggleAutoLiveTicker(it) },
                                onMatchClick = { viewModel.openMatchDetail(it) }
                            )

                            Odds24Tab.FIXTURES -> FixturesAndResultsScreen(
                                state = state,
                                onSelectScheduleFilter = { viewModel.setScheduleFilter(it) },
                                onSelectLeague = { viewModel.selectLeague(it) },
                                onSearchChange = { viewModel.setSearchQuery(it) },
                                onSyncRemote = { viewModel.syncRealSchedule(showSuccessBanner = true) },
                                onMatchClick = { viewModel.openMatchDetail(it) }
                            )

                            Odds24Tab.PREDICTIONS -> PredictionsScreen(
                                state = state,
                                chatMessages = aiChatMessages,
                                chatState = aiChatState,
                                onSendAiPrompt = { prompt ->
                                    aiViewModel.sendAnalystPrompt(prompt, state.matches)
                                },
                                onClearAiChat = { aiViewModel.clearAnalystChat() },
                                onMatchClick = { viewModel.openMatchDetail(it) }
                            )

                            Odds24Tab.COMMUNITY -> CommunityScreen(
                                state = state,
                                onPublishPost = { content, tag, onSuccess ->
                                    viewModel.publishPost(content, tag, onSuccess)
                                },
                                onToggleLike = { viewModel.toggleLike(it) },
                                onAddComment = { post, text, clear ->
                                    viewModel.addComment(post, text, clear)
                                },
                                onDeletePost = { viewModel.deletePost(it) },
                                onNavigateToProfile = { viewModel.selectTab(Odds24Tab.PROFILE) }
                            )

                            Odds24Tab.PROFILE -> ProfileAndAuthScreen(
                                state = state,
                                onLogin = { email, pass, onErr ->
                                    viewModel.login(email, pass, onErr)
                                },
                                onRegister = { name, user, email, pass, team, onErr ->
                                    viewModel.register(name, user, email, pass, team, onErr)
                                },
                                onLogout = { viewModel.logout() },
                                onUpdateProfile = { name, team, bio ->
                                    viewModel.updateProfile(name, team, bio)
                                },
                                onOpenAdminDashboard = { viewModel.setAdminDashboardOpen(true) }
                            )
                        }
                    }
                }
            }

            // Floating Bottom Navigation Bar
            if (selectedMatch == null && !state.showAdminDashboard) {
                FloatingBottomNavBar(
                    selectedTab = state.selectedTab,
                    liveCount = state.liveMatches.size,
                    onSelectTab = { viewModel.selectTab(it) },
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            }
        }
    }
}
