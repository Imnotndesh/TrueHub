package com.imnotndesh.truehub.ui.homepage.instancesettings.users

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.imnotndesh.truehub.data.api.TrueNASApiManager
import com.imnotndesh.truehub.data.models.System
import com.imnotndesh.truehub.ui.components.CascadeItem
import com.imnotndesh.truehub.ui.components.CollapsingScreen
import com.imnotndesh.truehub.ui.components.LoadingScreen
import com.imnotndesh.truehub.ui.components.ToastManager
import com.imnotndesh.truehub.ui.components.expressive.ExpressiveInfoCard
import com.imnotndesh.truehub.ui.components.expressive.ExpressiveSection
import com.imnotndesh.truehub.ui.components.expressive.FormActionToolbar

private data class UserCreateDraft(
    val username: String,
    val fullName: String,
    val email: String,
    val home: String,
    val shell: String,
    val password: String,
    val locked: Boolean,
    val smb: Boolean,
    val passwordDisabled: Boolean,
    val groupCreate: Boolean,
    val homeCreate: Boolean
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun UserCreateScreen(
    manager: TrueNASApiManager,
    onNavigateBack: () -> Unit = {}
) {
    val viewModel: UserSettingsViewModel = hiltViewModel()
    val uiState by viewModel.createState.collectAsState()

    var username by remember { mutableStateOf("") }
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var home by remember { mutableStateOf("/var/empty") }
    var shell by remember { mutableStateOf("/usr/bin/zsh") }
    var password by remember { mutableStateOf("") }
    var locked by remember { mutableStateOf(false) }
    var smb by remember { mutableStateOf(true) }
    var passwordDisabled by remember { mutableStateOf(false) }
    var groupCreate by remember { mutableStateOf(true) }
    var homeCreate by remember { mutableStateOf(false) }

    val isFormValid = username.isNotBlank() && fullName.isNotBlank()

    val draft = UserCreateDraft(
        username = username,
        fullName = fullName,
        email = email,
        home = home,
        shell = shell,
        password = password,
        locked = locked,
        smb = smb,
        passwordDisabled = passwordDisabled,
        groupCreate = groupCreate,
        homeCreate = homeCreate
    )
    var baseline by remember { mutableStateOf<UserCreateDraft?>(null) }
    val hasChanges = baseline != null && draft != baseline

    LaunchedEffect(Unit) { viewModel.loadCreateFormData() }
    LaunchedEffect(uiState.isLoading) {
        if (!uiState.isLoading && baseline == null) {
            baseline = draft
        }
    }
    LaunchedEffect(uiState.createResult) {
        if (uiState.createResult != null) {
            ToastManager.showSuccess("User created")
            onNavigateBack()
        }
    }

    CollapsingScreen(
        title = "Create User",
        subtitle = "Add a new local user account",
        onBack = onNavigateBack,
        error = uiState.error,
        onDismissError = { viewModel.clearCreateError() },
        bottomBar = {
            FormActionToolbar(
                onCancel = onNavigateBack,
                onUndo = {
                    baseline?.let { base ->
                        username = base.username
                        fullName = base.fullName
                        email = base.email
                        home = base.home
                        shell = base.shell
                        password = base.password
                        locked = base.locked
                        smb = base.smb
                        passwordDisabled = base.passwordDisabled
                        groupCreate = base.groupCreate
                        homeCreate = base.homeCreate
                    }
                },
                onSave = {
                    viewModel.createUser(
                        System.UserCreate(
                            username = username, full_name = fullName,
                            email = email.takeIf { it.isNotBlank() },
                            home = home, shell = shell,
                            password = password.takeIf { it.isNotBlank() },
                            locked = locked, smb = smb,
                            password_disabled = passwordDisabled,
                            group_create = groupCreate, home_create = homeCreate
                        )
                    )
                },
                undoEnabled = hasChanges,
                saveEnabled = isFormValid,
                isSaving = uiState.isCreating,
                saveSuccess = uiState.createResult != null
            )
        },
        content = {
            if (uiState.isLoading) {
                Box(Modifier.fillMaxWidth().height(320.dp)) {
                    LoadingScreen("Loading defaults...")
                }
            } else {
                CascadeItem(index = 0) {
                    ExpressiveSection(title = "Account Details", icon = Icons.Default.Person) {
                        ExpressiveInfoCard {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                OutlinedTextField(
                                    value = username, onValueChange = { username = it },
                                    label = { Text("Username *") },
                                    placeholder = { Text("e.g. jdoe") },
                                    supportingText = {
                                        if (username.isNotBlank() && !username.matches(Regex("^[a-zA-Z0-9._-]+$"))) {
                                            Text("Only alphanumeric, hyphens, underscores, and periods",
                                                color = MaterialTheme.colorScheme.error)
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth(), singleLine = true
                                )
                                OutlinedTextField(
                                    value = fullName, onValueChange = { fullName = it },
                                    label = { Text("Full Name *") },
                                    placeholder = { Text("e.g. John Doe") },
                                    modifier = Modifier.fillMaxWidth(), singleLine = true
                                )
                                OutlinedTextField(
                                    value = email, onValueChange = { email = it },
                                    label = { Text("Email") },
                                    placeholder = { Text("user@example.com") },
                                    modifier = Modifier.fillMaxWidth(), singleLine = true
                                )
                                OutlinedTextField(
                                    value = password, onValueChange = { password = it },
                                    label = { Text("Password") },
                                    placeholder = { Text("Leave blank to set later") },
                                    modifier = Modifier.fillMaxWidth(), singleLine = true
                                )
                            }
                        }
                    }
                }

                CascadeItem(index = 1) {
                    ExpressiveSection(title = "Home & Shell", icon = Icons.Default.Folder) {
                        ExpressiveInfoCard {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                OutlinedTextField(
                                    value = home, onValueChange = { home = it },
                                    label = { Text("Home Directory") },
                                    modifier = Modifier.fillMaxWidth(), singleLine = true
                                )
                                OutlinedTextField(
                                    value = shell, onValueChange = { shell = it },
                                    label = { Text("Shell") },
                                    modifier = Modifier.fillMaxWidth(), singleLine = true
                                )
                                if (uiState.nextUid != null) {
                                    Text(
                                        "Next available UID: ${uiState.nextUid}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                }

                CascadeItem(index = 2) {
                    ExpressiveSection(title = "Options", icon = Icons.Default.Lock) {
                        ExpressiveInfoCard {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                ToggleRow(label = "SMB Access", description = "Allow SMB share access",
                                    checked = smb, onCheckedChange = { smb = it })
                                ToggleRow(label = "Locked", description = "Prevent account authentication",
                                    checked = locked, onCheckedChange = { locked = it })
                                ToggleRow(label = "Password Disabled", description = "Disable password login",
                                    checked = passwordDisabled, onCheckedChange = { passwordDisabled = it })
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                                ToggleRow(label = "Create Group", description = "Auto-create primary group",
                                    checked = groupCreate, onCheckedChange = { groupCreate = it })
                                ToggleRow(label = "Create Home", description = "Auto-create home directory",
                                    checked = homeCreate, onCheckedChange = { homeCreate = it })
                            }
                        }
                    }
                }
            }
        }
    )
}

@Composable
private fun ToggleRow(
    label: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(
                value = checked,
                role = Role.Switch,
                onValueChange = onCheckedChange
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(checked = checked, onCheckedChange = null)
    }
}
