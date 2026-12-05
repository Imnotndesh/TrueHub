package com.imnotndesh.truehub.ui.homepage.instancesettings.apikeys

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.imnotndesh.truehub.data.api.TrueNASApiManager
import com.imnotndesh.truehub.data.models.System
import com.imnotndesh.truehub.ui.adaptive.LocalTrueHubWindow
import com.imnotndesh.truehub.ui.adaptive.TrueHubWindow
import com.imnotndesh.truehub.ui.adaptive.fakeTrueHubWindow
import com.imnotndesh.truehub.ui.adaptive.ProvideTrueHubWindowForPreview
import com.imnotndesh.truehub.ui.adaptive.WidthClass
import com.imnotndesh.truehub.ui.components.CascadeItem
import com.imnotndesh.truehub.ui.components.CollapsingScreen
import com.imnotndesh.truehub.ui.components.expressive.ExpressiveInfoCard
import com.imnotndesh.truehub.ui.components.expressive.ExpressiveSection
import com.imnotndesh.truehub.ui.components.expressive.FormActionToolbar
import androidx.compose.ui.tooling.preview.Preview

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ApiKeyCreateScreen(
    manager: TrueNASApiManager,
    onNavigateBack: () -> Unit = {}
) {
    val vm: ApiKeyViewModel = hiltViewModel()
    val uiState by vm.createState.collectAsState()
    val clipboard = LocalClipboardManager.current
    val window = LocalTrueHubWindow.current

    var name by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var expiresAt by remember { mutableStateOf("") }

    LaunchedEffect(uiState.createResult) {
        if (uiState.createResult != null) {
            uiState.createResult?.key?.let {
                clipboard.setText(AnnotatedString(it))
            }
        }
    }

    val onCancel: () -> Unit = onNavigateBack
    val onCreate: () -> Unit = {
        vm.createKey(System.ApiKeyCreate(
            name = name.ifBlank { "nobody" },
            username = username,
            expires_at = expiresAt.ifBlank { null }
        ))
    }
    val hasChanges = name.isNotEmpty() || username.isNotEmpty() || expiresAt.isNotEmpty()

    CollapsingScreen(
        title = "Create API Key",
        subtitle = "Generate a new API access key",
        onBack = onNavigateBack,
        error = uiState.error,
        onDismissError = { vm.clearCreateError() },
        bottomBar = {
            if (uiState.createResult == null) {
                FormActionToolbar(
                    onCancel = onCancel,
                    onUndo = {
                        name = ""
                        username = ""
                        expiresAt = ""
                    },
                    onSave = onCreate,
                    undoEnabled = hasChanges,
                    saveEnabled = !uiState.isCreating && username.isNotBlank(),
                    isSaving = uiState.isCreating,
                    saveDescription = "Create key"
                )
            }
        },
        content = {
            ApiKeyCreateContent(
                window = window,
                name = name,
                onNameChange = { name = it },
                username = username,
                onUsernameChange = { username = it },
                expiresAt = expiresAt,
                onExpiresAtChange = { expiresAt = it },
                createResult = uiState.createResult,
                onCreate = onCreate,
                onDismissReveal = { vm.clearCreateResult(); onNavigateBack() }
            )
        }
    )
}

@Composable
private fun ApiKeyCreateContent(
    window: TrueHubWindow,
    name: String,
    onNameChange: (String) -> Unit,
    username: String,
    onUsernameChange: (String) -> Unit,
    expiresAt: String,
    onExpiresAtChange: (String) -> Unit,
    createResult: System.ApiKeyEntryWithKey?,
    onCreate: () -> Unit,
    onDismissReveal: () -> Unit,
) {
    if (createResult != null) {
        CreditCardKeyDialog(
            keyName = createResult.name,
            keyValue = createResult.key,
            onDismiss = onDismissReveal
        )
    } else {
        val canCreate = username.isNotBlank()
        val fullWidth = window.isCompactWidth

        Column(
            modifier = Modifier
                .onPreviewKeyEvent { event ->
                    if (event.type == KeyEventType.KeyDown && event.isCtrlPressed && event.key == Key.Enter && canCreate) {
                        onCreate()
                        true
                    } else {
                        false
                    }
                },
            verticalArrangement = Arrangement.spacedBy(if (fullWidth) 16.dp else 12.dp)
        ) {
            CascadeItem(index = 0) {
                ExpressiveSection(title = "Key Details", icon = Icons.Default.VpnKey) {
                    ExpressiveInfoCard {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedTextField(
                                value = name,
                                onValueChange = onNameChange,
                                label = { Text("Key Name") },
                                placeholder = { Text("e.g. My App Key") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = username,
                                onValueChange = onUsernameChange,
                                label = { Text("Username *") },
                                placeholder = { Text("e.g. admin") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = expiresAt,
                                onValueChange = onExpiresAtChange,
                                label = { Text("Expires At (optional)") },
                                placeholder = { Text("YYYY-MM-DD or leave empty") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(name = "Create API Key — compact", widthDp = 400, heightDp = 800)
@Composable
private fun ApiKeyCreateFormCompactPreview() {
    PreviewShell(WidthClass.Compact)
}

@Preview(name = "Create API Key — medium", widthDp = 800, heightDp = 1000)
@Composable
private fun ApiKeyCreateFormMediumPreview() {
    PreviewShell(WidthClass.Medium)
}

@Preview(name = "Create API Key — expanded", widthDp = 1200, heightDp = 900)
@Composable
private fun ApiKeyCreateFormExpandedPreview() {
    PreviewShell(WidthClass.Expanded)
}

@Preview(name = "API Key created — reveal", widthDp = 400, heightDp = 800)
@Composable
private fun ApiKeyRevealPreview() {
    ProvideTrueHubWindowForPreview(WidthClass.Compact) {
        CreditCardKeyDialog(
            keyName = "My App Key",
            keyValue = "1-abcdef0123456789abcdef0123456789abcdef0123456789abcdef0123456789",
            onDismiss = {}
        )
    }
}

@Composable
private fun PreviewShell(width: WidthClass) {
    val window = fakeTrueHubWindow(width)
    ProvideTrueHubWindowForPreview {
        var name by remember { mutableStateOf("") }
        var username by remember { mutableStateOf("") }
        var expiresAt by remember { mutableStateOf("") }
        CollapsingScreen(
            title = "Create API Key",
            subtitle = "Generate a new API access key",
            onBack = {},
            content = {
                ApiKeyCreateContent(
                    window = window, name = name, onNameChange = { name = it },
                    username = username, onUsernameChange = { username = it },
                    expiresAt = expiresAt, onExpiresAtChange = { expiresAt = it },
                    createResult = null, onCreate = {}, onDismissReveal = {}
                )
            }
        )
    }
}
