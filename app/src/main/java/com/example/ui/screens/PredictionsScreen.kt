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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material.icons.Icons
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ClearAll
import androidx.compose.material.icons.filled.TipsAndUpdates
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.PredictionEntity
import com.example.ui.components.OddsPill
import com.example.ui.components.SimulatedDataBadge
import com.example.ui.theme.AmberGold
import com.example.ui.theme.BubbleBorder
import com.example.ui.theme.BubbleSurfaceHigh
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElevatedBubble
import com.example.ui.theme.LivePulseCoral
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PitchEmerald
import com.example.ui.theme.PitchEmeraldContainer
import com.example.ui.viewmodel.AiChatMessage
import com.example.ui.viewmodel.AiUiState
import com.example.ui.viewmodel.Odds24UiState

@Composable
fun PredictionsScreen(
    state: Odds24UiState,
    chatMessages: List<AiChatMessage>,
    chatState: AiUiState,
    onSendAiPrompt: (String) -> Unit,
    onClearAiChat: () -> Unit,
    onMatchClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var statusFilter by remember { mutableStateOf("ALL") }

    val filtered = state.predictions.filter { pred ->
        statusFilter == "ALL" || pred.statusLabel.equals(statusFilter, ignoreCase = true)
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
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    border = BorderStroke(1.dp, BubbleBorder),
                    color = MidnightSurface
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(164.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_tactical_pitch),
                            contentDescription = "Tactical pitch model",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            ObsidianBg.copy(alpha = 0.55f),
                                            MidnightSurface.copy(alpha = 0.94f)
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.SpaceBetween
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
                                        imageVector = Icons.Filled.TipsAndUpdates,
                                        contentDescription = null,
                                        tint = AmberGold
                                    )
                                    Text(
                                        text = "Match Predictions",
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                SimulatedDataBadge(compact = true)
                            }
                            Text(
                                text = "Tactical reads, expected goal momentum, simulated market odds & live AI Analyst.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // ODDS 24 AI Analyst Chat Bubble
            item {
                AiAnalystBubbleCard(
                    chatMessages = chatMessages,
                    chatState = chatState,
                    onSendPrompt = onSendAiPrompt,
                    onClearChat = onClearAiChat
                )
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("ALL" to "All Picks", "ACTIVE" to "Active", "WON" to "Won").forEach { (key, label) ->
                        val selected = statusFilter == key
                        Surface(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("prediction_filter_$key")
                                .clip(RoundedCornerShape(50))
                                .clickable { statusFilter = key },
                            shape = RoundedCornerShape(50),
                            color = if (selected) PitchEmerald else ElevatedBubble,
                            border = BorderStroke(1.dp, if (selected) PitchEmerald else BubbleBorder)
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.titleSmall,
                                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
            }

            items(filtered, key = { it.id }) { prediction ->
                PredictionBubbleCard(
                    prediction = prediction,
                    onOpenMatch = {
                        if (prediction.matchId > 0) onMatchClick(prediction.matchId)
                    }
                )
            }
        }
    }
}

@Composable
private fun PredictionBubbleCard(
    prediction: PredictionEntity,
    onOpenMatch: () -> Unit
) {
    val isWon = prediction.statusLabel.equals("WON", ignoreCase = true)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        color = ElevatedBubble,
        border = BorderStroke(
            1.dp,
            if (isWon) PitchEmerald.copy(alpha = 0.55f) else BubbleBorder
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${prediction.league} • ${prediction.kickoffLabel}",
                    style = MaterialTheme.typography.labelMedium,
                    color = ElectricCyan,
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (isWon) PitchEmeraldContainer else BubbleSurfaceHigh
                ) {
                    Text(
                        text = prediction.statusLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isWon) PitchEmerald else AmberGold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Text(
                text = "${prediction.homeTeam} vs ${prediction.awayTeam}",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = PitchEmeraldContainer.copy(alpha = 0.7f),
                border = BorderStroke(1.dp, PitchEmerald.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Analytics,
                            contentDescription = null,
                            tint = PitchEmerald,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = prediction.pickedOutcome,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = PitchEmerald
                        )
                    }
                    Text(
                        text = "${prediction.confidencePercent}% Conf.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            LinearProgressIndicator(
                progress = { (prediction.confidencePercent.coerceIn(0, 100)) / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(50)),
                color = PitchEmerald,
                trackColor = MidnightSurface
            )

            // 1 X 2 Simulated Odds row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OddsPill(
                    label = "HOME (1)",
                    value = prediction.oddsHome,
                    highlighted = true,
                    modifier = Modifier.weight(1f)
                )
                OddsPill(
                    label = "DRAW (X)",
                    value = prediction.oddsDraw,
                    modifier = Modifier.weight(1f)
                )
                OddsPill(
                    label = "AWAY (2)",
                    value = prediction.oddsAway,
                    modifier = Modifier.weight(1f)
                )
            }

            Text(
                text = prediction.analysisSummary,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            val factors = prediction.parsedFactors()
            if (factors.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    factors.forEach { factor ->
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = PitchEmerald,
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(14.dp)
                            )
                            Text(
                                text = factor,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            if (prediction.matchId > 0) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Surface(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .clickable(onClick = onOpenMatch),
                        shape = RoundedCornerShape(50),
                        color = BubbleSurfaceHigh
                    ) {
                        Text(
                            text = "Open Match Center →",
                            style = MaterialTheme.typography.labelMedium,
                            color = PitchEmerald,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AiAnalystBubbleCard(
    chatMessages: List<AiChatMessage>,
    chatState: AiUiState,
    onSendPrompt: (String) -> Unit,
    onClearChat: () -> Unit
) {
    var promptDraft by remember { mutableStateOf("") }
    val quickPrompts = listOf(
        "Summarize today's live matches",
        "Who has the edge in Liverpool vs Chelsea?",
        "Key tactical trend in Leverkusen vs Dortmund"
    )
    val isBusy = chatState is AiUiState.Loading || chatState is AiUiState.Streaming

    Surface(
        shape = RoundedCornerShape(26.dp),
        color = ElevatedBubble,
        border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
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
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = ElectricCyan,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "ODDS 24 AI Analyst",
                        style = MaterialTheme.typography.titleMedium,
                        color = ElectricCyan
                    )
                }
                if (chatMessages.isNotEmpty()) {
                    IconButton(onClick = onClearChat) {
                        Icon(
                            imageVector = Icons.Filled.ClearAll,
                            contentDescription = "Clear AI conversation",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                quickPrompts.forEach { chip ->
                    Surface(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .clickable(enabled = !isBusy) { onSendPrompt(chip) },
                        shape = RoundedCornerShape(50),
                        color = MidnightSurface,
                        border = BorderStroke(1.dp, BubbleBorder)
                    ) {
                        Text(
                            text = chip,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            chatMessages.forEach { msg ->
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = if (msg.isUser) PitchEmeraldContainer.copy(alpha = 0.7f) else MidnightSurface,
                    border = BorderStroke(
                        1.dp,
                        if (msg.isUser) PitchEmerald.copy(alpha = 0.4f) else BubbleBorder
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = if (msg.isUser) "You" else "AI Analyst",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (msg.isUser) PitchEmerald else ElectricCyan
                        )
                        Text(
                            text = msg.text,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            when (chatState) {
                is AiUiState.Loading -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = ElectricCyan
                        )
                        Text(
                            text = "Thinking...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ElectricCyan
                        )
                    }
                }
                is AiUiState.Streaming -> {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MidnightSurface,
                        border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.4f))
                    ) {
                        Text(
                            text = chatState.text,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp)
                        )
                    }
                }
                is AiUiState.Error -> {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = LivePulseCoral.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = chatState.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = LivePulseCoral,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
                else -> Unit
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = promptDraft,
                    onValueChange = { promptDraft = it },
                    placeholder = { Text("Ask AI about matches, form, or tactics...") },
                    singleLine = true,
                    shape = RoundedCornerShape(50),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ElectricCyan,
                        unfocusedBorderColor = BubbleBorder,
                        focusedContainerColor = MidnightSurface,
                        unfocusedContainerColor = MidnightSurface
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("ai_analyst_input")
                )
                IconButton(
                    onClick = {
                        val toSend = promptDraft
                        promptDraft = ""
                        onSendPrompt(toSend)
                    },
                    enabled = promptDraft.isNotBlank() && !isBusy,
                    modifier = Modifier.testTag("ai_analyst_send")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Ask AI Analyst",
                        tint = if (promptDraft.isNotBlank() && !isBusy) ElectricCyan else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
