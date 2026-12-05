package com.imnotndesh.truehub.ui.homepage.instancesettings.users

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RemoveModerator
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.imnotndesh.truehub.data.api.TrueNASApiManager
import com.imnotndesh.truehub.data.models.System
import com.imnotndesh.truehub.ui.components.CascadeItem
import com.imnotndesh.truehub.ui.components.CollapsingScreen
import com.imnotndesh.truehub.ui.components.LoadingScreen
import com.imnotndesh.truehub.ui.components.SecretRevealDialog
import com.imnotndesh.truehub.ui.components.ToastManager
import com.imnotndesh.truehub.ui.components.expressive.ExpressiveDivider
import com.imnotndesh.truehub.ui.components.expressive.ExpressiveInfoCard
import com.imnotndesh.truehub.ui.components.expressive.ExpressiveSection
import com.imnotndesh.truehub.ui.components.expressive.FloatingActionToolbar
import com.imnotndesh.truehub.ui.components.expressive.FormActionToolbar
import com.imnotndesh.truehub.ui.components.expressive.InfoRow
import com.imnotndesh.truehub.ui.components.expressive.ToolbarAction
import com.imnotndesh.truehub.ui.components.expressive.ToolbarActionEmphasis

private data class UserEditDraft(
    val username: String,
    val fullName: String,
    val email: String,
    val home: String,
    val shell: String,
    val locked: Boolean,
    val passwordDisabled: Boolean
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserDetailScreen(
    userId: Int,
    manager: TrueNASApiManager,
    onNavigateBack: () -> Unit = {}
) {
    val viewModel: UserSettingsViewModel = hiltViewModel(key = userId.toString())
    val uiState by viewModel.detailState.collectAsState()
    var isEditing by remember { mutableStateOf(false) }

    var editUsername by remember { mutableStateOf("") }
    var editFullName by remember { mutableStateOf("") }
    var editEmail by remember { mutableStateOf("") }
    var editHome by remember { mutableStateOf("") }
    var editShell by remember { mutableStateOf("") }
    var editLocked by remember { mutableStateOf(false) }
    var editPasswordDisabled by remember { mutableStateOf(false) }
    var baseline by remember { mutableStateOf<UserEditDraft?>(null) }
    var showTwoFactorSheet by remember { mutableStateOf(false) }
    var showPasswordSheet by remember { mutableStateOf(false) }
    var changePasswordValue by remember { mutableStateOf("") }
    val sheetState = rememberModalBottomSheetState()

    fun applyDraft(draft: UserEditDraft) {
        editUsername = draft.username
        editFullName = draft.fullName
        editEmail = draft.email
        editHome = draft.home
        editShell = draft.shell
        editLocked = draft.locked
        editPasswordDisabled = draft.passwordDisabled
    }

    fun enterEditMode(user: System.UserCreateUpdateResult) {
        val draft = UserEditDraft(
            username = user.username,
            fullName = user.full_name,
            email = user.email ?: "",
            home = user.home,
            shell = user.shell,
            locked = user.locked,
            passwordDisabled = user.password_disabled
        )
        baseline = draft
        applyDraft(draft)
        isEditing = true
    }

    LaunchedEffect(Unit) { viewModel.loadUserDetail(userId) }
    LaunchedEffect(uiState.deleteResult) {
        if (uiState.deleteResult == true) onNavigateBack()
    }

    val current = uiState.user
    var showDeleteDialog by remember { mutableStateOf(false) }

    val editDraft = UserEditDraft(
        username = editUsername,
        fullName = editFullName,
        email = editEmail,
        home = editHome,
        shell = editShell,
        locked = editLocked,
        passwordDisabled = editPasswordDisabled
    )
    val hasChanges = baseline != null && editDraft != baseline

    CollapsingScreen(
        title = current?.username ?: "User",
        subtitle = current?.full_name ?: "User details",
        onBack = onNavigateBack,
        error = uiState.error,
        onDismissError = { viewModel.clearDetailError() },
        bottomBar = {
            when {
                isEditing && current != null -> FormActionToolbar(
                    onCancel = { isEditing = false },
                    onUndo = { baseline?.let { applyDraft(it) } },
                    onSave = {
                        viewModel.updateUser(
                            userId,
                            System.UserUpdate(
                                username = editUsername.takeIf { it != current.username },
                                full_name = editFullName.takeIf { it != current.full_name },
                                email = editEmail.takeIf { it != (current.email ?: "") },
                                home = editHome.takeIf { it != current.home },
                                shell = editShell.takeIf { it != current.shell },
                                locked = editLocked.takeIf { it != current.locked },
                                password_disabled = editPasswordDisabled
                                    .takeIf { it != current.password_disabled }
                            )
                        )
                    },
                    undoEnabled = hasChanges,
                    saveEnabled = editUsername.isNotBlank(),
                    isSaving = uiState.isUpdating,
                    saveSuccess = uiState.updateResult == true
                )
                current != null -> {
                    val actions = buildList {
                        if (!current.builtin && !current.password_disabled) {
                            add(
                                ToolbarAction(
                                    icon = Icons.Default.Key,
                                    contentDescription = "Change password",
                                    onClick = { showPasswordSheet = true }
                                )
                            )
                        }
                        if (current.twofactor_auth_configured) {
                            add(
                                ToolbarAction(
                                    icon = Icons.Default.Refresh,
                                    contentDescription = "Manage two-factor authentication",
                                    onClick = { showTwoFactorSheet = true }
                                )
                            )
                        }
                        add(
                            ToolbarAction(
                                icon = Icons.Default.Edit,
                                contentDescription = "Edit user",
                                onClick = { enterEditMode(current) },
                                emphasis = ToolbarActionEmphasis.Primary
                            )
                        )
                        add(
                            ToolbarAction(
                                icon = Icons.Default.Delete,
                                contentDescription = "Delete user",
                                onClick = { showDeleteDialog = true },
                                enabled = !uiState.isDeleting && !current.builtin,
                                emphasis = ToolbarActionEmphasis.Destructive
                            )
                        )
                    }
                    FloatingActionToolbar(actions)
                }
                else -> Unit
            }
        },
        content = {
            when {
                uiState.isLoading -> Box(Modifier.fillMaxWidth().height(320.dp)) {
                    LoadingScreen("Loading user details")
                }
                current != null -> {
                    if (isEditing) {
                        CascadeItem(index = 0) {
                            EditUserForm(
                                username = editUsername, onUsernameChange = { editUsername = it },
                                fullName = editFullName, onFullNameChange = { editFullName = it },
                                email = editEmail, onEmailChange = { editEmail = it },
                                home = editHome, onHomeChange = { editHome = it },
                                shell = editShell, onShellChange = { editShell = it },
                                locked = editLocked, onLockedChange = { editLocked = it },
                                passwordDisabled = editPasswordDisabled,
                                onPasswordDisabledChange = { editPasswordDisabled = it }
                            )
                        }
                    } else {
                        CascadeItem(index = 0) {
                            ExpressiveSection(title = "Account Info", icon = Icons.Default.Person) {
                                ExpressiveInfoCard {
                                    InfoRow("UID", current.uid.toString())
                                    ExpressiveDivider()
                                    InfoRow("Username", current.username)
                                    ExpressiveDivider()
                                    InfoRow("Full Name", current.full_name)
                                    ExpressiveDivider()
                                    InfoRow("Email", current.email ?: "—")
                                    ExpressiveDivider()
                                    InfoRow("Home", current.home)
                                    ExpressiveDivider()
                                    InfoRow("Shell", current.shell)
                                }
                            }
                        }

                        CascadeItem(index = 1) {
                            ExpressiveSection(title = "Status & Permissions", icon = Icons.Default.Refresh) {
                                ExpressiveInfoCard {
                                    InfoRow("Built-in", if (current.builtin) "Yes" else "No")
                                    ExpressiveDivider()
                                    InfoRow("Local", if (current.local) "Yes" else "No")
                                    ExpressiveDivider()
                                    InfoRow("Locked", if (current.locked) "Yes" else "No")
                                    ExpressiveDivider()
                                    InfoRow("SMB Access", if (current.smb) "Enabled" else "Disabled")
                                    ExpressiveDivider()
                                    InfoRow("Password", if (current.password_disabled) "Disabled" else "Enabled")
                                    ExpressiveDivider()
                                    InfoRow("SSH Password", if (current.ssh_password_enabled) "Enabled" else "Disabled")
                                    ExpressiveDivider()
                                    InfoRow("2FA", if (current.twofactor_auth_configured) "Configured" else "Not configured")
                                    ExpressiveDivider()
                                    InfoRow("Change Required", if (current.password_change_required) "Yes" else "No")
                                }
                            }
                        }

                        CascadeItem(index = 2) {
                            ExpressiveSection(title = "Roles & Groups", icon = Icons.Default.Person) {
                                ExpressiveInfoCard {
                                    InfoRow("Roles", current.roles.joinToString(", ").ifEmpty { "—" })
                                    ExpressiveDivider()
                                    InfoRow(
                                        "Primary Group",
                                        current.group?.bsdgrp_group ?: "—"
                                    )
                                    ExpressiveDivider()
                                    InfoRow(
                                        "GID",
                                        current.group?.bsdgrp_gid?.toString() ?: "—"
                                    )
                                    ExpressiveDivider()
                                    InfoRow("Groups", current.groups.joinToString(", ").ifEmpty { "—" })
                                }
                            }
                        }

                        CascadeItem(index = 3) {
                            ExpressiveSection(title = "Password", icon = Icons.Default.Key) {
                                ExpressiveInfoCard {
                                    InfoRow("Age (days)", current.password_age?.toString() ?: "—")
                                    ExpressiveDivider()
                                    InfoRow("SMB Hash", if (current.smbhash != null && current.smbhash != "") "Present" else "—")
                                    ExpressiveDivider()
                                    InfoRow("SID", current.sid ?: "—")
                                }
                            }
                        }
                    }
                }
            }
        }
    )

    if (showTwoFactorSheet && current != null) {
        ModalBottomSheet(
            onDismissRequest = { showTwoFactorSheet = false },
            sheetState = sheetState
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    "Manage Two-Factor Authentication",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    "User: ${current.username}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                HorizontalDivider()

                Text(
                    "Renewing immediately invalidates the current secret. Make sure you can add the new secret to your authenticator before you continue.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Button(
                    onClick = {
                        viewModel.renew2faSecret(current.username)
                    },
                    enabled = !uiState.isRenewing2fa,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (uiState.isRenewing2fa) {
                        CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Default.Refresh, null, Modifier.size(18.dp))
                    }
                    Spacer(Modifier.width(8.dp))
                    Text("Renew 2FA Secret")
                }

                OutlinedButton(
                    onClick = {
                        viewModel.unset2faSecret(current.username)
                    },
                    enabled = !uiState.isUnsetting2fa,
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (uiState.isUnsetting2fa) {
                        CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Default.RemoveModerator, null, Modifier.size(18.dp))
                    }
                    Spacer(Modifier.width(8.dp))
                    Text("Unset 2FA Secret")
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    if (showPasswordSheet && current != null) {
        ModalBottomSheet(
            onDismissRequest = { showPasswordSheet = false },
            sheetState = rememberModalBottomSheetState()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    "Change Password",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    "Set a new password for ${current.username}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                HorizontalDivider()

                OutlinedTextField(
                    value = changePasswordValue,
                    onValueChange = { changePasswordValue = it },
                    label = { Text("New Password") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Button(
                    onClick = {
                        viewModel.changeUserPassword(current.username, changePasswordValue)
                    },
                    enabled = !uiState.isChangingPassword && changePasswordValue.isNotBlank(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (uiState.isChangingPassword) {
                        CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Default.Key, null, Modifier.size(18.dp))
                    }
                    Spacer(Modifier.width(8.dp))
                    Text("Set Password")
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    LaunchedEffect(uiState.passwordChangeResult) {
        if (uiState.passwordChangeResult == true) {
            showPasswordSheet = false
            changePasswordValue = ""
            ToastManager.showSuccess("Password updated")
            viewModel.clearPasswordChangeResult()
        }
    }
    LaunchedEffect(uiState.unset2faResult) {
        if (uiState.unset2faResult == true) {
            showTwoFactorSheet = false
            ToastManager.showSuccess("Two-factor authentication disabled")
            viewModel.clearUnset2faResult()
            viewModel.loadUserDetail(userId)
        }
    }
    LaunchedEffect(uiState.renew2faResult) {
        if (uiState.renew2faResult != null) {
            showTwoFactorSheet = false
        }
    }
    LaunchedEffect(uiState.updateResult) {
        if (uiState.updateResult == true) {
            isEditing = false
            ToastManager.showSuccess("User updated")
            viewModel.clearUpdateResult()
        }
    }

    uiState.renew2faResult?.twofactor_config?.provisioning_uri?.let { uri ->
        SecretRevealDialog(
            title = "Two-Factor Secret",
            message = "The previous secret is now invalid. Add this account to your authenticator app now — it won't be shown again.",
            secret = uri,
            onDismiss = { viewModel.clearRenew2faResult() }
        )
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete User") },
            text = {
                Text("Are you sure you want to delete \"${current?.username}\"? This action cannot be undone.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        viewModel.deleteUser(userId)
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun EditUserForm(
    username: String, onUsernameChange: (String) -> Unit,
    fullName: String, onFullNameChange: (String) -> Unit,
    email: String, onEmailChange: (String) -> Unit,
    home: String, onHomeChange: (String) -> Unit,
    shell: String, onShellChange: (String) -> Unit,
    locked: Boolean, onLockedChange: (Boolean) -> Unit,
    passwordDisabled: Boolean, onPasswordDisabledChange: (Boolean) -> Unit
) {
    ExpressiveSection(title = "Edit User", icon = Icons.Default.Edit) {
        ExpressiveInfoCard {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = username, onValueChange = onUsernameChange,
                    label = { Text("Username") },
                    modifier = Modifier.fillMaxWidth(), singleLine = true
                )
                OutlinedTextField(
                    value = fullName, onValueChange = onFullNameChange,
                    label = { Text("Full Name") },
                    modifier = Modifier.fillMaxWidth(), singleLine = true
                )
                OutlinedTextField(
                    value = email, onValueChange = onEmailChange,
                    label = { Text("Email") },
                    modifier = Modifier.fillMaxWidth(), singleLine = true
                )
                OutlinedTextField(
                    value = home, onValueChange = onHomeChange,
                    label = { Text("Home Directory") },
                    modifier = Modifier.fillMaxWidth(), singleLine = true
                )
                OutlinedTextField(
                    value = shell, onValueChange = onShellChange,
                    label = { Text("Shell") },
                    modifier = Modifier.fillMaxWidth(), singleLine = true
                )
                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .toggleable(
                            value = locked,
                            role = Role.Switch,
                            onValueChange = onLockedChange
                        ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Locked", style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f))
                    Switch(checked = locked, onCheckedChange = null)
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .toggleable(
                            value = passwordDisabled,
                            role = Role.Switch,
                            onValueChange = onPasswordDisabledChange
                        ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Password Disabled", style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f))
                    Switch(
                        checked = passwordDisabled,
                        onCheckedChange = null
                    )
                }
            }
        }
    }
}
