package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.CommunityPostEntity
import com.example.data.model.PostCommentEntity
import com.example.data.model.UserEntity
import com.example.data.model.UserRole
import com.example.ui.theme.AmberGold
import com.example.ui.theme.BubbleBorder
import com.example.ui.theme.BubbleSurfaceHigh
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElevatedBubble
import com.example.ui.theme.LivePulseCoral
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.PitchEmerald
import com.example.ui.theme.PitchEmeraldContainer
import com.example.ui.viewmodel.Odds24UiState

@Composable
fun CommunityScreen(
    state: Odds24UiState,
    onPublishPost: (content: String, leagueTag: String, onSuccess: () -> Unit) -> Unit,
    onToggleLike: (CommunityPostEntity) -> Unit,
    onAddComment: (CommunityPostEntity, String, () -> Unit) -> Unit,
    onDeletePost: (Int) -> Unit,
    onNavigateToProfile: () -> Unit,
    modifier: Modifier = Modifier
) {
    var postDraft by remember { mutableStateOf("") }
    var selectedTag by remember { mutableStateOf("Premier League") }
    val tagOptions = listOf("Premier League", "Champions League", "Predictions", "La Liga", "Bundesliga", "General")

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
                            imageVector = Icons.Filled.Forum,
                            contentDescription = null,
                            tint = PitchEmerald
                        )
                        Column {
                            Text(
                                text = "ODDS 24 Club Hub",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${state.communityPosts.size} community matchday posts",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Composer Bubble
            item {
                if (state.currentUser == null) {
                    Surface(
                        shape = RoundedCornerShape(26.dp),
                        color = ElevatedBubble,
                        border = BorderStroke(1.dp, BubbleBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Join the Matchday Conversation",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Sign in or register to publish posts, like takes, and reply.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Button(
                                onClick = onNavigateToProfile,
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(containerColor = PitchEmerald),
                                modifier = Modifier.testTag("community_sign_in_cta")
                            ) {
                                Text("Sign In", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(26.dp),
                        color = ElevatedBubble,
                        border = BorderStroke(1.dp, PitchEmerald.copy(alpha = 0.35f))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Share your matchday take, ${state.currentUser.displayName}",
                                style = MaterialTheme.typography.titleSmall,
                                color = PitchEmerald
                            )
                            OutlinedTextField(
                                value = postDraft,
                                onValueChange = { postDraft = it },
                                placeholder = { Text("What's your prediction or live reaction?") },
                                minLines = 2,
                                maxLines = 4,
                                shape = RoundedCornerShape(18.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = PitchEmerald,
                                    unfocusedBorderColor = BubbleBorder,
                                    focusedContainerColor = MidnightSurface,
                                    unfocusedContainerColor = MidnightSurface
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("community_post_input")
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                tagOptions.forEach { tag ->
                                    val selected = selectedTag == tag
                                    Surface(
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(50))
                                            .clickable { selectedTag = tag },
                                        shape = RoundedCornerShape(50),
                                        color = if (selected) PitchEmeraldContainer else MidnightSurface,
                                        border = BorderStroke(
                                            1.dp,
                                            if (selected) PitchEmerald else BubbleBorder
                                        )
                                    ) {
                                        Text(
                                            text = tag,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (selected) PitchEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                        )
                                    }
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                Button(
                                    onClick = {
                                        onPublishPost(postDraft, selectedTag) {
                                            postDraft = ""
                                        }
                                    },
                                    enabled = postDraft.isNotBlank(),
                                    shape = RoundedCornerShape(50),
                                    colors = ButtonDefaults.buttonColors(containerColor = PitchEmerald),
                                    modifier = Modifier.testTag("publish_post_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Send,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.size(6.dp))
                                    Text("Publish Post", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            items(state.communityPosts, key = { it.id }) { post ->
                val commentsForPost = state.postComments.filter { it.postId == post.id }
                CommunityPostBubbleCard(
                    post = post,
                    comments = commentsForPost,
                    currentUser = state.currentUser,
                    onToggleLike = { onToggleLike(post) },
                    onAddComment = { text, clear -> onAddComment(post, text, clear) },
                    onDeletePost = { onDeletePost(post.id) }
                )
            }
        }
    }
}

@Composable
private fun CommunityPostBubbleCard(
    post: CommunityPostEntity,
    comments: List<PostCommentEntity>,
    currentUser: UserEntity?,
    onToggleLike: () -> Unit,
    onAddComment: (String, () -> Unit) -> Unit,
    onDeletePost: () -> Unit
) {
    var expandedComments by remember { mutableStateOf(false) }
    var commentDraft by remember { mutableStateOf("") }
    val isLiked = post.isLikedBy(currentUser?.id)
    val canDelete = currentUser != null && (currentUser.id == post.authorId || currentUser.isAdmin())

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        color = ElevatedBubble,
        border = BorderStroke(1.dp, BubbleBorder)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(BubbleSurfaceHigh),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (post.authorRole == UserRole.ADMIN.name) {
                                Icons.Filled.AdminPanelSettings
                            } else {
                                Icons.Filled.Person
                            },
                            contentDescription = null,
                            tint = if (post.authorRole == UserRole.ADMIN.name) AmberGold else PitchEmerald,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = post.authorName,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (post.authorRole == UserRole.ADMIN.name) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = AmberGold.copy(alpha = 0.2f)
                                ) {
                                    Text(
                                        text = "ADMIN",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AmberGold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = "${post.authorHandle} • ${post.createdAgoLabel}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MidnightSurface
                    ) {
                        Text(
                            text = post.leagueTag,
                            style = MaterialTheme.typography.labelSmall,
                            color = ElectricCyan,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    if (canDelete) {
                        IconButton(onClick = onDeletePost) {
                            Icon(
                                imageVector = Icons.Filled.DeleteOutline,
                                contentDescription = "Delete post",
                                tint = LivePulseCoral
                            )
                        }
                    }
                }
            }

            Text(
                text = post.content,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("like_post_${post.id}")
                        .clip(RoundedCornerShape(50))
                        .clickable(onClick = onToggleLike),
                    shape = RoundedCornerShape(50),
                    color = if (isLiked) LivePulseCoral.copy(alpha = 0.16f) else MidnightSurface,
                    border = BorderStroke(
                        1.dp,
                        if (isLiked) LivePulseCoral.copy(alpha = 0.5f) else BubbleBorder
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (isLiked) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = "Like post",
                            tint = if (isLiked) LivePulseCoral else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(17.dp)
                        )
                        Text(
                            text = "${post.likesCount()}",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isLiked) LivePulseCoral else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Surface(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("comment_post_${post.id}")
                        .clip(RoundedCornerShape(50))
                        .clickable { expandedComments = !expandedComments },
                    shape = RoundedCornerShape(50),
                    color = MidnightSurface,
                    border = BorderStroke(1.dp, BubbleBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ChatBubbleOutline,
                            contentDescription = "Toggle comments",
                            tint = ElectricCyan,
                            modifier = Modifier.size(17.dp)
                        )
                        Text(
                            text = "${comments.size} Replies",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            AnimatedVisibility(visible = expandedComments) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    comments.forEach { comment ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MidnightSurface
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = comment.authorName,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = PitchEmerald
                                )
                                Text(
                                    text = comment.content,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = commentDraft,
                            onValueChange = { commentDraft = it },
                            placeholder = { Text("Write a reply...") },
                            singleLine = true,
                            shape = RoundedCornerShape(50),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PitchEmerald,
                                unfocusedBorderColor = BubbleBorder,
                                focusedContainerColor = MidnightSurface,
                                unfocusedContainerColor = MidnightSurface
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = {
                                onAddComment(commentDraft) {
                                    commentDraft = ""
                                }
                            },
                            enabled = commentDraft.isNotBlank()
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = "Send reply",
                                tint = PitchEmerald
                            )
                        }
                    }
                }
            }
        }
    }
}
