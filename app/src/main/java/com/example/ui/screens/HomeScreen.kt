package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TipsAndUpdates
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.MatchEntity
import com.example.data.model.NewsUpdateEntity
import com.example.ui.components.LivePulsePill
import com.example.ui.components.MatchBubbleCard
import com.example.ui.components.SimulatedDataBadge
import com.example.ui.components.TeamCrestBubble
import com.example.ui.theme.AmberGold
import com.example.ui.theme.BubbleBorder
import com.example.ui.theme.BubbleSurfaceHigh
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElevatedBubble
import com.example.ui.theme.LivePulseCoral
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PitchEmerald
import com.example.ui.theme.ScoreMonoStyle
import com.example.ui.viewmodel.Odds24Tab
import com.example.ui.viewmodel.Odds24UiState

@Composable
fun HomeDashboardScreen(
    state: Odds24UiState,
    onNavigateTab: (Odds24Tab) -> Unit,
    onOpenResults: () -> Unit,
    onMatchClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // 1. Stadium Hero Header
            item {
                HeroBroadcastBanner(
                    providerLabel = state.providerLabel,
                    liveCount = state.liveMatches.size
                )
            }

            // 2. Quick Stat Bubbles
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickStatBubble(
                        label = "Live",
                        count = state.liveMatches.size.toString(),
                        accent = LivePulseCoral,
                        icon = Icons.Filled.Bolt,
                        onClick = { onNavigateTab(Odds24Tab.LIVE) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_stat_live")
                    )
                    QuickStatBubble(
                        label = "Fixtures",
                        count = state.upcomingMatches.size.toString(),
                        accent = ElectricCyan,
                        icon = Icons.Filled.CalendarMonth,
                        onClick = { onNavigateTab(Odds24Tab.FIXTURES) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_stat_fixtures")
                    )
                    QuickStatBubble(
                        label = "Results",
                        count = state.finishedMatches.size.toString(),
                        accent = PitchEmerald,
                        icon = Icons.Filled.EmojiEvents,
                        onClick = onOpenResults,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_stat_results")
                    )
                    QuickStatBubble(
                        label = "Tips",
                        count = state.predictions.size.toString(),
                        accent = AmberGold,
                        icon = Icons.Filled.TipsAndUpdates,
                        onClick = { onNavigateTab(Odds24Tab.PREDICTIONS) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_stat_tips")
                    )
                }
            }

            // 3. Featured Matches Carousel
            item {
                SectionHeaderRow(
                    title = "Featured Matches",
                    actionLabel = "See All",
                    onActionClick = { onNavigateTab(Odds24Tab.FIXTURES) },
                    icon = Icons.Filled.Star
                )
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(state.featuredMatches, key = { it.id }) { match ->
                        FeaturedMatchBubble(
                            match = match,
                            onClick = { onMatchClick(match.id) }
                        )
                    }
                }
            }

            // 4. Live Match Highlights
            item {
                SectionHeaderRow(
                    title = "Live Match Highlights",
                    actionLabel = "Live Center",
                    onActionClick = { onNavigateTab(Odds24Tab.LIVE) },
                    icon = Icons.Filled.Bolt
                )
            }

            items(state.liveMatches.take(2), key = { "live_${it.id}" }) { match ->
                MatchBubbleCard(
                    match = match,
                    onClick = { onMatchClick(match.id) }
                )
            }

            // 5. Latest Football Updates
            item {
                SectionHeaderRow(
                    title = "Latest Football Updates",
                    actionLabel = "Club Hub",
                    onActionClick = { onNavigateTab(Odds24Tab.COMMUNITY) },
                    icon = Icons.Filled.Newspaper
                )
            }

            items(state.newsUpdates, key = { "news_${it.id}" }) { article ->
                NewsUpdateBubbleCard(article = article)
            }
        }
    }
}

@Composable
private fun HeroBroadcastBanner(
    providerLabel: String,
    liveCount: Int
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(30.dp),
        border = BorderStroke(1.dp, BubbleBorder),
        color = MidnightSurface
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_stadium_hero),
                contentDescription = "ODDS 24 night football stadium",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                ObsidianBg.copy(alpha = 0.45f),
                                ObsidianBg.copy(alpha = 0.85f),
                                MidnightSurface
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SimulatedDataBadge()
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = ObsidianBg.copy(alpha = 0.78f),
                        border = BorderStroke(1.dp, PitchEmerald.copy(alpha = 0.5f))
                    ) {
                        Text(
                            text = "$liveCount MATCHES LIVE",
                            style = MaterialTheme.typography.labelSmall,
                            color = PitchEmerald,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "ODDS 24",
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Football Never Stops.",
                        style = MaterialTheme.typography.titleMedium,
                        color = PitchEmerald
                    )
                    Text(
                        text = providerLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickStatBubble(
    label: String,
    count: String,
    accent: Color,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        color = ElevatedBubble,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = accent,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = count,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun SectionHeaderRow(
    title: String,
    actionLabel: String,
    onActionClick: () -> Unit,
    icon: ImageVector
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = PitchEmerald,
                modifier = Modifier.size(19.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Surface(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(50))
                .clickable(onClick = onActionClick),
            shape = RoundedCornerShape(50),
            color = BubbleSurfaceHigh
        ) {
            Text(
                text = actionLabel,
                style = MaterialTheme.typography.labelMedium,
                color = PitchEmerald,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
            )
        }
    }
}

@Composable
private fun FeaturedMatchBubble(
    match: MatchEntity,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .width(268.dp)
            .clip(RoundedCornerShape(26.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(26.dp),
        color = ElevatedBubble,
        border = BorderStroke(1.dp, BubbleBorder)
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        colors = listOf(BubbleSurfaceHigh, MidnightSurface)
                    )
                )
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = match.league,
                    style = MaterialTheme.typography.labelMedium,
                    color = ElectricCyan,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (match.status == "LIVE") {
                    LivePulsePill(minuteDisplay = match.minuteDisplay)
                } else {
                    SimulatedDataBadge(compact = true)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                ) {
                    TeamCrestBubble(shortName = match.homeShort, accentHex = match.homeColorHex, size = 40.dp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = match.homeTeam,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = if (match.status == "UPCOMING") match.kickoffTime else "${match.homeScore}-${match.awayScore}",
                    style = ScoreMonoStyle,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                ) {
                    TeamCrestBubble(shortName = match.awayShort, accentHex = match.awayColorHex, size = 40.dp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = match.awayTeam,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Text(
                text = "${match.venue} • Tap for breakdown",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun NewsUpdateBubbleCard(article: NewsUpdateEntity) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = ElevatedBubble,
        border = BorderStroke(1.dp, BubbleBorder)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = PitchEmerald.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = article.category,
                            style = MaterialTheme.typography.labelSmall,
                            color = PitchEmerald,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = BubbleSurfaceHigh
                    ) {
                        Text(
                            text = article.leagueTag,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
                Text(
                    text = article.publishedAgo,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = article.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = article.summary,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
