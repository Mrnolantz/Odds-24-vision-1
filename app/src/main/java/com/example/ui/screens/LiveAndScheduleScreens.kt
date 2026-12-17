package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.LeagueFilterBubbleRow
import com.example.ui.components.MatchBubbleCard
import com.example.ui.components.RealApiBadge
import com.example.ui.components.SimulatedDataBadge
import com.example.ui.theme.BubbleBorder
import com.example.ui.theme.BubbleSurfaceHigh
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElevatedBubble
import com.example.ui.theme.LivePulseCoral
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.PitchEmerald
import com.example.ui.viewmodel.Odds24UiState
import com.example.ui.viewmodel.ScheduleFilter

@Composable
fun LiveScoresScreen(
    state: Odds24UiState,
    onSelectLeague: (String) -> Unit,
    onSearchChange: (String) -> Unit,
    onRefreshClock: () -> Unit,
    onToggleAutoTicker: (Boolean) -> Unit,
    onMatchClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val filteredLive = state.liveMatches.filter { match ->
        val leagueOk = state.selectedLeague == "All" || match.league == state.selectedLeague
        val query = state.searchQuery.trim()
        val searchOk = query.isEmpty() ||
            match.homeTeam.contains(query, ignoreCase = true) ||
            match.awayTeam.contains(query, ignoreCase = true) ||
            match.league.contains(query, ignoreCase = true)
        leagueOk && searchOk
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Bolt,
                                    contentDescription = null,
                                    tint = LivePulseCoral
                                )
                                Text(
                                    text = "Live Match Center",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            SimulatedDataBadge()
                        }

                        Surface(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("refresh_live_button")
                                .clip(RoundedCornerShape(50))
                                .clickable(onClick = onRefreshClock),
                            shape = RoundedCornerShape(50),
                            color = ElevatedBubble,
                            border = BorderStroke(1.dp, PitchEmerald.copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Refresh,
                                    contentDescription = "Tick live match clock",
                                    tint = PitchEmerald,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Tick +1'",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = PitchEmerald
                                )
                            }
                        }
                    }

                    // Auto-ticker & API-ready notice bar
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MidnightSurface,
                        border = BorderStroke(1.dp, BubbleBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Auto-Simulate Live Clock",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Simulated feed • Ready for Football API swap",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = state.autoLiveTicker,
                                onCheckedChange = onToggleAutoTicker,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                                    checkedTrackColor = PitchEmerald
                                )
                            )
                        }
                    }

                    MatchSearchBar(
                        query = state.searchQuery,
                        onQueryChange = onSearchChange
                    )

                    LeagueFilterBubbleRow(
                        leagues = state.availableLeagues,
                        selectedLeague = state.selectedLeague,
                        onSelectLeague = onSelectLeague
                    )
                }
            }

            if (filteredLive.isEmpty()) {
                item {
                    EmptyMatchStateBubble(
                        title = "No Live Matches Found",
                        subtitle = "Try switching the league filter or clearing your search query."
                    )
                }
            } else {
                items(filteredLive, key = { it.id }) { match ->
                    MatchBubbleCard(
                        match = match,
                        onClick = { onMatchClick(match.id) }
                    )
                }
            }
        }
    }
}

@Composable
fun FixturesAndResultsScreen(
    state: Odds24UiState,
    onSelectScheduleFilter: (ScheduleFilter) -> Unit,
    onSelectLeague: (String) -> Unit,
    onSearchChange: (String) -> Unit,
    onSyncRemote: () -> Unit,
    onMatchClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val sourceList = if (state.scheduleFilter == ScheduleFilter.FIXTURES) {
        state.upcomingMatches
    } else {
        state.finishedMatches
    }

    val hasRealMatches = sourceList.any { !it.isSimulatedData }

    val filtered = sourceList.filter { match ->
        val leagueOk = state.selectedLeague == "All" || match.league == state.selectedLeague
        val query = state.searchQuery.trim()
        val searchOk = query.isEmpty() ||
            match.homeTeam.contains(query, ignoreCase = true) ||
            match.awayTeam.contains(query, ignoreCase = true) ||
            match.league.contains(query, ignoreCase = true)
        leagueOk && searchOk
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = if (state.scheduleFilter == ScheduleFilter.FIXTURES) {
                                        Icons.Filled.CalendarMonth
                                    } else {
                                        Icons.Filled.EmojiEvents
                                    },
                                    contentDescription = null,
                                    tint = PitchEmerald
                                )
                                Text(
                                    text = if (state.scheduleFilter == ScheduleFilter.FIXTURES) {
                                        "Upcoming Fixtures"
                                    } else {
                                        "Match Results"
                                    },
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            if (hasRealMatches) {
                                RealApiBadge(compact = true)
                            } else {
                                SimulatedDataBadge(compact = true)
                            }
                        }

                        Surface(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("sync_real_api_button")
                                .clip(RoundedCornerShape(50))
                                .clickable(enabled = !state.isSyncingRemote, onClick = onSyncRemote),
                            shape = RoundedCornerShape(50),
                            color = ElevatedBubble,
                            border = BorderStroke(1.dp, PitchEmerald.copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (state.isSyncingRemote) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp,
                                        color = PitchEmerald
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Filled.Refresh,
                                        contentDescription = "Sync real fixtures and results",
                                        tint = PitchEmerald,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                                Text(
                                    text = if (state.isSyncingRemote) "Syncing..." else "Sync Live",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = PitchEmerald
                                )
                            }
                        }
                    }

                    // Segmented Bubble Switcher: Fixtures vs Results
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MidnightSurface,
                        border = BorderStroke(1.dp, BubbleBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            ScheduleSegmentPill(
                                title = "Fixtures (${state.upcomingMatches.size})",
                                selected = state.scheduleFilter == ScheduleFilter.FIXTURES,
                                onClick = { onSelectScheduleFilter(ScheduleFilter.FIXTURES) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("segment_fixtures")
                            )
                            ScheduleSegmentPill(
                                title = "Results (${state.finishedMatches.size})",
                                selected = state.scheduleFilter == ScheduleFilter.RESULTS,
                                onClick = { onSelectScheduleFilter(ScheduleFilter.RESULTS) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("segment_results")
                            )
                        }
                    }

                    MatchSearchBar(
                        query = state.searchQuery,
                        onQueryChange = onSearchChange
                    )

                    LeagueFilterBubbleRow(
                        leagues = state.availableLeagues,
                        selectedLeague = state.selectedLeague,
                        onSelectLeague = onSelectLeague
                    )
                }
            }

            if (filtered.isEmpty()) {
                item {
                    EmptyMatchStateBubble(
                        title = "No Matches Match Your Filter",
                        subtitle = "Adjust the selected league or search terms to view matches."
                    )
                }
            } else {
                items(filtered, key = { it.id }) { match ->
                    MatchBubbleCard(
                        match = match,
                        onClick = { onMatchClick(match.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ScheduleSegmentPill(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(50),
        color = if (selected) PitchEmerald else MidnightSurface
    ) {
        Box(
            modifier = Modifier.padding(vertical = 11.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun MatchSearchBar(
    query: String,
    onQueryChange: (String) -> Unit
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = {
            Text("Search team or league...", color = MaterialTheme.colorScheme.onSurfaceVariant)
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Filled.Search,
                contentDescription = "Search matches",
                tint = ElectricCyan
            )
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Clear search",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(24.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = PitchEmerald,
            unfocusedBorderColor = BubbleBorder,
            focusedContainerColor = ElevatedBubble,
            unfocusedContainerColor = ElevatedBubble
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("match_search_input")
    )
}

@Composable
fun EmptyMatchStateBubble(
    title: String,
    subtitle: String
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        color = ElevatedBubble,
        border = BorderStroke(1.dp, BubbleBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.SportsSoccer,
                contentDescription = null,
                tint = BubbleSurfaceHigh,
                modifier = Modifier.size(44.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
