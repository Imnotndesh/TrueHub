package com.imnotndesh.truehub.ui.homepage.instancesettings.users

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.imnotndesh.truehub.data.api.TrueNASApiManager
import com.imnotndesh.truehub.ui.adaptive.AdaptiveFormScreen
import com.imnotndesh.truehub.ui.adaptive.LocalTrueHubWindow
import com.imnotndesh.truehub.ui.adaptive.ProvideTrueHubWindowForPreview
import com.imnotndesh.truehub.ui.adaptive.WidthClass
import com.imnotndesh.truehub.ui.components.CascadeItem
import com.imnotndesh.truehub.ui.components.CollapsingScreen
import com.imnotndesh.truehub.ui.components.expressive.ExpressiveInfoCard
import com.imnotndesh.truehub.ui.components.expressive.ExpressiveSection
import com.imnotndesh.truehub.ui.components.expressive.FormActionToolbar
import com.imnotndesh.truehub.ui.theme.TrueHubAppTheme

private data class LocalAdminDraft(
    val username: String,
    val password: String,
    val confirmPassword: String
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun LocalAdminSetupScreen(
    manager: TrueNASApiManager,
    onNavigateBack: () -> Unit = {}
) {
    val viewModel: UserSettingsViewModel = hiltViewModel()
    val uiState by viewModel.createState.collectAsState()

    var username by remember { mutableStateOf("truenas_admin") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    val passwordsMatch = password == confirmPassword && password.isNotBlank()

    var baseline by remember { mutableStateOf<LocalAdminDraft?>(null) }
    LaunchedEffect(Unit) {
        baseline = LocalAdminDraft(username, password, confirmPassword)
    }

    val draft = LocalAdminDraft(username, password, confirmPassword)
    val hasChanges = baseline != null && draft != baseline

    LaunchedEffect(uiState.setupAdminResult) {
        if (uiState.setupAdminResult == true) onNavigateBack()
    }

    val onSetup: () -> Unit = {
        viewModel.setupLocalAdministrator(username, password)
    }

    CollapsingScreen(
        title = "Setup Local Administrator",
        subtitle = "Configure initial admin account",
        onBack = onNavigateBack,
        error = uiState.error,
        onDismissError = { viewModel.clearSetupAdminResult() },
        bottomBar = {
            FormActionToolbar(
                onCancel = onNavigateBack,
                onUndo = {
                    baseline?.let { base ->
                        username = base.username
                        password = base.password
                        confirmPassword = base.confirmPassword
                    }
                },
                onSave = onSetup,
                undoEnabled = hasChanges,
                saveEnabled = passwordsMatch,
                isSaving = uiState.isCreating,
                saveSuccess = uiState.setupAdminResult == true
            )
        },
        content = {
            CascadeItem(index = 0) {
                ExpressiveSection(title = "About", icon = Icons.Default.Info) {
                    LocalAdminInfoCard()
                }
            }
            CascadeItem(index = 1) {
                LocalAdminFormCard(
                    username = username,
                    onUsernameChange = { username = it },
                    password = password,
                    onPasswordChange = { password = it },
                    confirmPassword = confirmPassword,
                    onConfirmPasswordChange = { confirmPassword = it },
                )
            }
        }
    )
}

@Composable
private fun LocalAdminInfoCard() {
    ExpressiveInfoCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                Icons.Default.Info, null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    "About Local Administrator Setup",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    "Use this to set up or reset the local administrator account. " +
                            "This is typically done on first login when no admin password is set. " +
                            "Choose 'root' or 'truenas_admin' as the username.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun LocalAdminFormCard(
    username: String,
    onUsernameChange: (String) -> Unit,
    password: String,
    onPasswordChange: (String) -> Unit,
    confirmPassword: String,
    onConfirmPasswordChange: (String) -> Unit,
) {
    ExpressiveSection(title = "Administrator Account", icon = Icons.Default.AdminPanelSettings) {
        ExpressiveInfoCard {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = username,
                    onValueChange = onUsernameChange,
                    label = { Text("Username") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = onPasswordChange,
                    label = { Text("Password") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = onConfirmPasswordChange,
                    label = { Text("Confirm Password") },
                    isError = confirmPassword.isNotEmpty() && password != confirmPassword,
                    supportingText = {
                        if (confirmPassword.isNotEmpty() && password != confirmPassword) {
                            Text("Passwords do not match")
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
        }
    }
}

@Preview(name = "Local admin setup — empty (Compact)", widthDp = 412, heightDp = 900)
@Composable
private fun LocalAdminSetupEmptyCompactPreview() {
    TrueHubAppTheme {
        ProvideTrueHubWindowForPreview(width = WidthClass.Compact) {
            LocalAdminSetupPreviewContent(mismatch = false)
        }
    }
}

@Preview(name = "Local admin setup — mismatch (Compact)", widthDp = 412, heightDp = 900)
@Composable
private fun LocalAdminSetupMismatchCompactPreview() {
    TrueHubAppTheme {
        ProvideTrueHubWindowForPreview(width = WidthClass.Compact) {
            LocalAdminSetupPreviewContent(mismatch = true)
        }
    }
}

@Preview(name = "Local admin setup — empty (Expanded)", widthDp = 1280, heightDp = 900)
@Composable
private fun LocalAdminSetupEmptyExpandedPreview() {
    TrueHubAppTheme {
        ProvideTrueHubWindowForPreview(width = WidthClass.Expanded) {
            LocalAdminSetupPreviewContent(mismatch = false)
        }
    }
}

@Composable
private fun LocalAdminSetupPreviewContent(mismatch: Boolean) {
    var username by remember { mutableStateOf("truenas_admin") }
    var password by remember { mutableStateOf(if (mismatch) "secret123" else "") }
    var confirmPassword by remember { mutableStateOf(if (mismatch) "secret124" else "") }
    val window = LocalTrueHubWindow.current

    if (window.isCompactWidth) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            LocalAdminInfoCard()
            LocalAdminFormCard(
                username = username,
                onUsernameChange = { username = it },
                password = password,
                onPasswordChange = { password = it },
                confirmPassword = confirmPassword,
                onConfirmPasswordChange = { confirmPassword = it },
            )
        }
    } else {
        AdaptiveFormScreen(header = {}) {
            LocalAdminInfoCard()
            LocalAdminFormCard(
                username = username,
                onUsernameChange = { username = it },
                password = password,
                onPasswordChange = { password = it },
                confirmPassword = confirmPassword,
                onConfirmPasswordChange = { confirmPassword = it },
            )
        }
    }
}
