package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.model.UserEntity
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
fun ProfileAndAuthScreen(
    state: Odds24UiState,
    onLogin: (String, String, (String) -> Unit) -> Unit,
    onRegister: (String, String, String, String, String, (String) -> Unit) -> Unit,
    onLogout: () -> Unit,
    onUpdateProfile: (String, String, String) -> Unit,
    onOpenAdminDashboard: () -> Unit,
    modifier: Modifier = Modifier
) {
    val currentUser = state.currentUser

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (currentUser == null) {
                item {
                    AuthHubContent(
                        onLogin = onLogin,
                        onRegister = onRegister
                    )
                }
            } else {
                item {
                    UserProfileContent(
                        user = currentUser,
                        myPostsCount = state.communityPosts.count { it.authorId == currentUser.id },
                        onLogout = onLogout,
                        onUpdateProfile = onUpdateProfile,
                        onOpenAdminDashboard = onOpenAdminDashboard
                    )
                }
            }
        }
    }
}

@Composable
private fun AuthHubContent(
    onLogin: (String, String, (String) -> Unit) -> Unit,
    onRegister: (String, String, String, String, String, (String) -> Unit) -> Unit
) {
    var isRegisterMode by remember { mutableStateOf(false) }
    var emailOrUsername by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var displayName by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var favoriteTeam by remember { mutableStateOf("Arsenal") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(
            text = "ODDS 24 Account",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface
        )

        // Login / Register Switcher
        Surface(
            shape = RoundedCornerShape(50),
            color = MidnightSurface,
            border = BorderStroke(1.dp, BubbleBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf(false to "Sign In", true to "Create Account").forEach { (reg, title) ->
                    val selected = isRegisterMode == reg
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag(if (reg) "auth_mode_register" else "auth_mode_login")
                            .clip(RoundedCornerShape(50))
                            .clickable {
                                isRegisterMode = reg
                                errorMsg = null
                            },
                        shape = RoundedCornerShape(50),
                        color = if (selected) PitchEmerald else MidnightSurface
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 10.dp),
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
            }
        }

        Surface(
            shape = RoundedCornerShape(28.dp),
            color = ElevatedBubble,
            border = BorderStroke(1.dp, BubbleBorder)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (isRegisterMode) {
                    OutlinedTextField(
                        value = displayName,
                        onValueChange = { displayName = it },
                        label = { Text("Full Name") },
                        singleLine = true,
                        shape = RoundedCornerShape(18.dp),
                        colors = authFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = username,
                        onValueChange = { username = it },
                        label = { Text("Username (e.g. striker24)") },
                        singleLine = true,
                        shape = RoundedCornerShape(18.dp),
                        colors = authFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = favoriteTeam,
                        onValueChange = { favoriteTeam = it },
                        label = { Text("Favorite Club") },
                        singleLine = true,
                        shape = RoundedCornerShape(18.dp),
                        colors = authFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                OutlinedTextField(
                    value = emailOrUsername,
                    onValueChange = { emailOrUsername = it },
                    label = { Text(if (isRegisterMode) "Email Address" else "Email or Username") },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    colors = authFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("auth_email_input")
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    shape = RoundedCornerShape(18.dp),
                    colors = authFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("auth_password_input")
                )

                if (errorMsg != null) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = LivePulseCoral.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = errorMsg!!,
                            style = MaterialTheme.typography.bodyMedium,
                            color = LivePulseCoral,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                Button(
                    onClick = {
                        errorMsg = null
                        if (isRegisterMode) {
                            onRegister(displayName, username, emailOrUsername, password, favoriteTeam) { err ->
                                errorMsg = err
                            }
                        } else {
                            onLogin(emailOrUsername, password) { err ->
                                errorMsg = err
                            }
                        }
                    },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = PitchEmerald),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("auth_submit_button")
                ) {
                    Text(
                        text = if (isRegisterMode) "Create Account" else "Sign In",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Quick Demo Accounts Card
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MidnightSurface,
            border = BorderStroke(1.dp, BubbleBorder)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Quick Demo Accounts (Tap to Fill & Sign In)",
                    style = MaterialTheme.typography.titleSmall,
                    color = ElectricCyan
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            isRegisterMode = false
                            emailOrUsername = "admin@odds24.app"
                            password = "admin123"
                            onLogin("admin@odds24.app", "admin123") { errorMsg = it }
                        },
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("demo_admin_login")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AdminPanelSettings,
                            contentDescription = null,
                            tint = AmberGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text("Admin Demo", color = AmberGold)
                    }
                    OutlinedButton(
                        onClick = {
                            isRegisterMode = false
                            emailOrUsername = "elena@odds24.app"
                            password = "demo123"
                            onLogin("elena@odds24.app", "demo123") { errorMsg = it }
                        },
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, PitchEmerald.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("demo_user_login")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Person,
                            contentDescription = null,
                            tint = PitchEmerald,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text("Member Demo", color = PitchEmerald)
                    }
                }
            }
        }
    }
}

@Composable
private fun UserProfileContent(
    user: UserEntity,
    myPostsCount: Int,
    onLogout: () -> Unit,
    onUpdateProfile: (String, String, String) -> Unit,
    onOpenAdminDashboard: () -> Unit
) {
    var showEditDialog by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = ElevatedBubble,
            border = BorderStroke(1.dp, BubbleBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(62.dp)
                                .clip(CircleShape)
                                .background(if (user.isAdmin()) AmberGold.copy(alpha = 0.2f) else PitchEmeraldContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (user.isAdmin()) Icons.Filled.Shield else Icons.Filled.Person,
                                contentDescription = null,
                                tint = if (user.isAdmin()) AmberGold else PitchEmerald,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                        Column {
                            Text(
                                text = user.displayName,
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "@${user.username} • ${user.email}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (user.isAdmin()) AmberGold.copy(alpha = 0.2f) else PitchEmeraldContainer
                    ) {
                        Text(
                            text = user.role,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (user.isAdmin()) AmberGold else PitchEmerald,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }

                Text(
                    text = user.bio,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(18.dp),
                        color = MidnightSurface
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.SportsSoccer,
                                contentDescription = null,
                                tint = PitchEmerald,
                                modifier = Modifier.size(18.dp)
                            )
                            Column {
                                Text("Favorite Club", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(user.favoriteTeam, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(18.dp),
                        color = MidnightSurface
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("Club Posts", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("$myPostsCount • Joined ${user.joinedDate}", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }

                OutlinedButton(
                    onClick = { showEditDialog = true },
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, BubbleBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.size(8.dp))
                    Text("Edit Profile")
                }
            }
        }

        if (user.isAdmin()) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("open_admin_dashboard")
                    .clip(RoundedCornerShape(26.dp))
                    .clickable(onClick = onOpenAdminDashboard),
                shape = RoundedCornerShape(26.dp),
                color = BubbleSurfaceHigh,
                border = BorderStroke(1.5.dp, AmberGold.copy(alpha = 0.65f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AdminPanelSettings,
                            contentDescription = null,
                            tint = AmberGold,
                            modifier = Modifier.size(28.dp)
                        )
                        Column {
                            Text(
                                text = "Admin Dashboard",
                                style = MaterialTheme.typography.titleLarge,
                                color = AmberGold
                            )
                            Text(
                                text = "Manage users, matches, predictions & community posts",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Text(
                        text = "Open →",
                        style = MaterialTheme.typography.titleSmall,
                        color = AmberGold
                    )
                }
            }
        }

        Button(
            onClick = onLogout,
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(
                containerColor = LivePulseCoral.copy(alpha = 0.2f),
                contentColor = LivePulseCoral
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("logout_button")
        ) {
            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.size(8.dp))
            Text("Logout", fontWeight = FontWeight.Bold)
        }
    }

    if (showEditDialog) {
        var nameInput by remember { mutableStateOf(user.displayName) }
        var teamInput by remember { mutableStateOf(user.favoriteTeam) }
        var bioInput by remember { mutableStateOf(user.bio) }

        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            containerColor = ElevatedBubble,
            title = { Text("Edit Profile") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text("Display Name") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = teamInput,
                        onValueChange = { teamInput = it },
                        label = { Text("Favorite Club") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = bioInput,
                        onValueChange = { bioInput = it },
                        label = { Text("Bio") },
                        maxLines = 3
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateProfile(nameInput, teamInput, bioInput)
                        showEditDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PitchEmerald)
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun authFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = PitchEmerald,
    unfocusedBorderColor = BubbleBorder,
    focusedContainerColor = MidnightSurface,
    unfocusedContainerColor = MidnightSurface
)
