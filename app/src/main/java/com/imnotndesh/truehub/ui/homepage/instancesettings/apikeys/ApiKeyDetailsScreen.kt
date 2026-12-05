package com.imnotndesh.truehub.ui.homepage.instancesettings.apikeys

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.imnotndesh.truehub.data.api.TrueNASApiManager
import com.imnotndesh.truehub.data.models.System.formatDate
import com.imnotndesh.truehub.ui.components.CascadeItem
import com.imnotndesh.truehub.ui.components.CollapsingScreen
import com.imnotndesh.truehub.ui.components.LoadingScreen
import com.imnotndesh.truehub.ui.components.ToastManager
import com.imnotndesh.truehub.ui.components.expressive.ExpressiveInfoCard
import com.imnotndesh.truehub.ui.components.expressive.ExpressiveSection
import com.imnotndesh.truehub.ui.components.expressive.FloatingActionToolbar
import com.imnotndesh.truehub.ui.components.expressive.InfoRow
import com.imnotndesh.truehub.ui.components.expressive.ToolbarAction
import com.imnotndesh.truehub.ui.components.expressive.ToolbarActionEmphasis

@Composable
fun ApiKeyDetailScreen(
    keyId: Int,
    manager: TrueNASApiManager,
    onNavigateBack: () -> Unit = {}
) {
    val vm: ApiKeyViewModel = hiltViewModel(key = keyId.toString())
    val uiState by vm.detailState.collectAsState()
    val clipboard = LocalClipboardManager.current
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showResetDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { vm.loadDetail(keyId) }
    LaunchedEffect(uiState.deleteResult) {
        if (uiState.deleteResult == true) {
            ToastManager.showSuccess("API key deleted")
            onNavigateBack()
        }
    }

    val current = uiState.key

    CollapsingScreen(
        title = current?.name ?: "API Key",
        subtitle = current?.username ?: "Key details",
        onBack = onNavigateBack,
        error = uiState.error,
        onDismissError = { vm.clearDetailError() },
        bottomBar = {
            if (current != null) {
                FloatingActionToolbar(
                    actions = listOf(
                        ToolbarAction(
                            icon = Icons.Default.Refresh,
                            contentDescription = "Reset API key",
                            onClick = { showResetDialog = true },
                            enabled = !uiState.isResetting && !current.revoked,
                            emphasis = ToolbarActionEmphasis.Primary
                        ),
                        ToolbarAction(
                            icon = Icons.Default.Delete,
                            contentDescription = "Delete API key",
                            onClick = { showDeleteDialog = true },
                            enabled = !uiState.isDeleting,
                            emphasis = ToolbarActionEmphasis.Destructive
                        )
                    )
                )
            }
        },
        content = {
            when {
                uiState.isLoading -> Box(Modifier.fillMaxWidth().height(320.dp)) {
                    LoadingScreen("Loading key details")
                }
                current != null -> {
                    CascadeItem(index = 0) {
                        ExpressiveSection(title = "Key Info", icon = Icons.Default.VpnKey) {
                            ExpressiveInfoCard {
                                InfoRow("Name", current.name)
                                HorizontalDivider(
                                    modifier = Modifier.padding(vertical = 12.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                )
                                InfoRow("Username", current.username ?: "—")
                                HorizontalDivider(
                                    modifier = Modifier.padding(vertical = 12.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                )
                                InfoRow("Key Hash", current.keyhash.take(16) + "...")
                                HorizontalDivider(
                                    modifier = Modifier.padding(vertical = 12.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                )
                                InfoRow("Created", current.created_at.formatDate())
                                HorizontalDivider(
                                    modifier = Modifier.padding(vertical = 12.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                )
                                InfoRow("Expires", current.expires_at?.formatDate() ?: "Never")
                            }
                        }
                    }

                    CascadeItem(index = 1) {
                        ExpressiveSection(title = "Status", icon = Icons.Default.Security) {
                            ExpressiveInfoCard {
                                InfoRow("Local", if (current.local) "Yes" else "No")
                                HorizontalDivider(
                                    modifier = Modifier.padding(vertical = 12.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                )
                                InfoRow("Revoked", if (current.revoked) "Yes" else "No")
                                current.revoked_reason?.let { reason ->
                                    HorizontalDivider(
                                        modifier = Modifier.padding(vertical = 12.dp),
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                    )
                                    InfoRow("Reason", reason)
                                }
                            }
                        }
                    }
                }
            }
        }
    )

    if (showDeleteDialog) AlertDialog(
        onDismissRequest = { showDeleteDialog = false },
        title = { Text("Delete API Key") },
        text = { Text("Are you sure you want to delete \"${current?.name}\"? This cannot be undone.") },
        confirmButton = { TextButton(onClick = { showDeleteDialog = false; vm.deleteKey(keyId) },
            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)) { Text("Delete") } },
        dismissButton = { TextButton(onClick = { showDeleteDialog = false }) { Text("Cancel") } }
    )

    if (showResetDialog) AlertDialog(
        onDismissRequest = { showResetDialog = false },
        title = { Text("Reset API Key") },
        text = { Text("Reset \"${current?.name}\"? The old key will stop working immediately.") },
        confirmButton = { TextButton(onClick = { showResetDialog = false; vm.resetKey(keyId) }) { Text("Reset") } },
        dismissButton = { TextButton(onClick = { showResetDialog = false }) { Text("Cancel") } }
    )

    uiState.resetResult?.let { result ->
        CreditCardKeyDialog(
            title = "API Key Reset",
            keyName = result.name,
            keyValue = result.key,
            onDismiss = {
                vm.clearResetResult()
                vm.loadDetail(keyId)
            }
        )
    }
}
