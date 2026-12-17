package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.Odds24Database
import com.example.data.local.SessionManager
import com.example.data.model.CommunityPostEntity
import com.example.data.model.MatchEntity
import com.example.data.model.NewsUpdateEntity
import com.example.data.model.PostCommentEntity
import com.example.data.model.PredictionEntity
import com.example.data.model.UserEntity
import com.example.data.remote.DemoFootballDataSource
import com.example.data.repository.Odds24Repository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class Odds24Tab(val label: String) {
    HOME("Home"),
    LIVE("Live"),
    FIXTURES("Fixtures"),
    PREDICTIONS("Predictions"),
    COMMUNITY("Community"),
    PROFILE("Profile")
}

enum class ScheduleFilter {
    FIXTURES,
    RESULTS
}

data class Odds24UiState(
    val selectedTab: Odds24Tab = Odds24Tab.HOME,
    val selectedLeague: String = "All",
    val scheduleFilter: ScheduleFilter = ScheduleFilter.FIXTURES,
    val searchQuery: String = "",
    val selectedMatchId: Int? = null,
    val showAdminDashboard: Boolean = false,
    val matches: List<MatchEntity> = emptyList(),
    val predictions: List<PredictionEntity> = emptyList(),
    val newsUpdates: List<NewsUpdateEntity> = emptyList(),
    val communityPosts: List<CommunityPostEntity> = emptyList(),
    val postComments: List<PostCommentEntity> = emptyList(),
    val allUsers: List<UserEntity> = emptyList(),
    val currentUser: UserEntity? = null,
    val autoLiveTicker: Boolean = true,
    val isSyncingRemote: Boolean = false,
    val isSimulatedMode: Boolean = true,
    val providerLabel: String = "",
    val bannerMessage: String? = null
) {
    val liveMatches: List<MatchEntity>
        get() = matches.filter { it.status == "LIVE" }

    val upcomingMatches: List<MatchEntity>
        get() = matches.filter { it.status == "UPCOMING" }

    val finishedMatches: List<MatchEntity>
        get() = matches.filter { it.status == "FINISHED" }

    val featuredMatches: List<MatchEntity>
        get() = matches.filter { it.isFeatured }

    val selectedMatch: MatchEntity?
        get() = selectedMatchId?.let { id -> matches.firstOrNull { it.id == id } }

    val availableLeagues: List<String>
        get() = listOf("All") + matches.map { it.league }.distinct()
}

private data class NavState(
    val selectedTab: Odds24Tab = Odds24Tab.HOME,
    val selectedLeague: String = "All",
    val scheduleFilter: ScheduleFilter = ScheduleFilter.FIXTURES,
    val searchQuery: String = "",
    val selectedMatchId: Int? = null,
    val showAdminDashboard: Boolean = false,
    val isSyncingRemote: Boolean = false,
    val bannerMessage: String? = null
)

class Odds24ViewModel @JvmOverloads constructor(
    application: Application
) : AndroidViewModel(application) {

    private val repository = Odds24Repository(
        database = Odds24Database.getInstance(application),
        dataSource = DemoFootballDataSource(),
        sessionManager = SessionManager(application)
    )

    private val navState = MutableStateFlow(NavState())

    private val dataStreams = combine(
        repository.matches,
        repository.predictions,
        repository.newsUpdates,
        repository.communityPosts,
        repository.postComments
    ) { matches, predictions, news, posts, comments ->
        DataBundle(matches, predictions, news, posts, comments)
    }

    private val userStreams = combine(
        repository.allUsers,
        repository.currentUser,
        repository.autoLiveTicker
    ) { users, currentUser, autoTicker ->
        UserBundle(users, currentUser, autoTicker)
    }

    val uiState: StateFlow<Odds24UiState> = combine(
        navState,
        dataStreams,
        userStreams
    ) { nav, data, user ->
        Odds24UiState(
            selectedTab = nav.selectedTab,
            selectedLeague = nav.selectedLeague,
            scheduleFilter = nav.scheduleFilter,
            searchQuery = nav.searchQuery,
            selectedMatchId = nav.selectedMatchId,
            showAdminDashboard = nav.showAdminDashboard,
            matches = data.matches,
            predictions = data.predictions,
            newsUpdates = data.news,
            communityPosts = data.posts,
            postComments = data.comments,
            allUsers = user.users,
            currentUser = user.currentUser,
            autoLiveTicker = user.autoLiveTicker,
            isSyncingRemote = nav.isSyncingRemote,
            isSimulatedMode = repository.isSimulatedMode,
            providerLabel = repository.providerLabel,
            bannerMessage = nav.bannerMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = Odds24UiState(
            isSimulatedMode = repository.isSimulatedMode,
            providerLabel = repository.providerLabel
        )
    )

    init {
        viewModelScope.launch {
            repository.ensureSeededIfEmpty()
            syncRealSchedule(showSuccessBanner = false)
        }
        viewModelScope.launch {
            while (true) {
                delay(18_000L)
                if (uiState.value.autoLiveTicker) {
                    repository.refreshSimulatedLiveClock()
                }
            }
        }
    }

    fun syncRealSchedule(showSuccessBanner: Boolean = true) {
        if (navState.value.isSyncingRemote) return
        viewModelScope.launch {
            navState.value = navState.value.copy(isSyncingRemote = true)
            repository.syncRealFixturesAndResults()
                .onSuccess { count ->
                    navState.value = navState.value.copy(
                        isSyncingRemote = false,
                        bannerMessage = if (showSuccessBanner && count > 0) {
                            "Synced $count real fixtures & results from TheSportsDB"
                        } else {
                            navState.value.bannerMessage
                        }
                    )
                }
                .onFailure { err ->
                    navState.value = navState.value.copy(
                        isSyncingRemote = false,
                        bannerMessage = if (showSuccessBanner) {
                            "Unable to reach TheSportsDB: ${err.localizedMessage ?: "Check connection"}"
                        } else {
                            navState.value.bannerMessage
                        }
                    )
                }
        }
    }

    fun selectTab(tab: Odds24Tab) {
        navState.value = navState.value.copy(
            selectedTab = tab,
            selectedMatchId = null,
            showAdminDashboard = false
        )
    }

    fun openResultsView() {
        navState.value = navState.value.copy(
            selectedTab = Odds24Tab.FIXTURES,
            scheduleFilter = ScheduleFilter.RESULTS,
            selectedMatchId = null,
            showAdminDashboard = false
        )
    }

    fun selectLeague(league: String) {
        navState.value = navState.value.copy(selectedLeague = league)
    }

    fun setScheduleFilter(filter: ScheduleFilter) {
        navState.value = navState.value.copy(scheduleFilter = filter)
    }

    fun setSearchQuery(query: String) {
        navState.value = navState.value.copy(searchQuery = query)
    }

    fun openMatchDetail(matchId: Int) {
        navState.value = navState.value.copy(selectedMatchId = matchId)
    }

    fun closeMatchDetail() {
        navState.value = navState.value.copy(selectedMatchId = null)
    }

    fun setAdminDashboardOpen(open: Boolean) {
        navState.value = navState.value.copy(showAdminDashboard = open)
    }

    fun dismissBanner() {
        navState.value = navState.value.copy(bannerMessage = null)
    }

    fun showMessage(msg: String) {
        navState.value = navState.value.copy(bannerMessage = msg)
    }

    fun refreshLiveMatchesNow() {
        viewModelScope.launch {
            repository.refreshSimulatedLiveClock()
            showMessage("Simulated live match clock refreshed")
        }
    }

    fun toggleAutoLiveTicker(enabled: Boolean) {
        viewModelScope.launch {
            repository.setAutoLiveTicker(enabled)
        }
    }

    // --- Accounts ---

    fun login(emailOrUsername: String, password: String, onError: (String) -> Unit) {
        viewModelScope.launch {
            repository.login(emailOrUsername, password)
                .onSuccess { user ->
                    showMessage("Welcome back, ${user.displayName}!")
                }
                .onFailure { err ->
                    onError(err.message ?: "Login failed.")
                }
        }
    }

    fun register(
        displayName: String,
        username: String,
        email: String,
        password: String,
        favoriteTeam: String,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            repository.register(displayName, username, email, password, favoriteTeam)
                .onSuccess { user ->
                    showMessage("Account created for ${user.displayName}!")
                }
                .onFailure { err ->
                    onError(err.message ?: "Registration failed.")
                }
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
            navState.value = navState.value.copy(showAdminDashboard = false)
            showMessage("Signed out safely.")
        }
    }

    fun updateProfile(displayName: String, favoriteTeam: String, bio: String) {
        val user = uiState.value.currentUser ?: return
        viewModelScope.launch {
            repository.updateProfile(user, displayName, favoriteTeam, bio)
            showMessage("Profile updated.")
        }
    }

    // --- Community ---

    fun publishPost(content: String, leagueTag: String, onSuccess: () -> Unit) {
        val user = uiState.value.currentUser
        if (user == null) {
            showMessage("Sign in on Profile tab to publish a post.")
            return
        }
        viewModelScope.launch {
            repository.createPost(user, content, leagueTag)
                .onSuccess {
                    onSuccess()
                    showMessage("Post published to Club Hub!")
                }
                .onFailure { err ->
                    showMessage(err.message ?: "Could not publish post.")
                }
        }
    }

    fun toggleLike(post: CommunityPostEntity) {
        val user = uiState.value.currentUser
        if (user == null) {
            showMessage("Sign in on Profile tab to like posts.")
            return
        }
        viewModelScope.launch {
            repository.toggleLike(post, user.id)
        }
    }

    fun addComment(post: CommunityPostEntity, text: String, onSuccess: () -> Unit) {
        val user = uiState.value.currentUser
        if (user == null) {
            showMessage("Sign in on Profile tab to reply.")
            return
        }
        viewModelScope.launch {
            repository.addComment(post, user, text)
                .onSuccess { onSuccess() }
                .onFailure { err -> showMessage(err.message ?: "Could not add comment.") }
        }
    }

    fun deletePost(postId: Int) {
        viewModelScope.launch {
            repository.deletePost(postId)
            showMessage("Post removed.")
        }
    }

    // --- Admin Actions ---

    fun toggleUserSuspended(user: UserEntity) {
        if (user.id == uiState.value.currentUser?.id) {
            showMessage("You cannot suspend your own active admin account.")
            return
        }
        viewModelScope.launch {
            repository.toggleUserSuspended(user)
            showMessage("${user.displayName} status updated.")
        }
    }

    fun toggleUserRole(user: UserEntity) {
        if (user.id == uiState.value.currentUser?.id) {
            showMessage("You cannot demote your own active admin session.")
            return
        }
        viewModelScope.launch {
            repository.toggleUserRole(user)
            showMessage("${user.displayName} role updated.")
        }
    }

    fun saveMatch(match: MatchEntity) {
        viewModelScope.launch {
            repository.upsertMatch(match)
            showMessage("Match saved to feed.")
        }
    }

    fun deleteMatch(matchId: Int) {
        viewModelScope.launch {
            repository.deleteMatch(matchId)
            showMessage("Match deleted.")
        }
    }

    fun savePrediction(prediction: PredictionEntity) {
        viewModelScope.launch {
            repository.upsertPrediction(prediction)
            showMessage("Prediction published.")
        }
    }

    fun deletePrediction(predictionId: Int) {
        viewModelScope.launch {
            repository.deletePrediction(predictionId)
            showMessage("Prediction deleted.")
        }
    }

    fun resetSimulatedFeed() {
        viewModelScope.launch {
            repository.resetSimulatedFeed()
            showMessage("Demo football feed restored to defaults.")
        }
    }

    private data class DataBundle(
        val matches: List<MatchEntity>,
        val predictions: List<PredictionEntity>,
        val news: List<NewsUpdateEntity>,
        val posts: List<CommunityPostEntity>,
        val comments: List<PostCommentEntity>
    )

    private data class UserBundle(
        val users: List<UserEntity>,
        val currentUser: UserEntity?,
        val autoLiveTicker: Boolean
    )
}
