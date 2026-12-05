package com.imnotndesh.truehub.ui.homepage.instancesettings.apikeys
import com.imnotndesh.truehub.ui.components.expressive.ExpressiveStatusText
import com.imnotndesh.truehub.ui.components.expressive.DetailHeroIcon
import com.imnotndesh.truehub.ui.components.expressive.DetailHeroCard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.imnotndesh.truehub.ui.components.expressive.StatusTone
import com.imnotndesh.truehub.data.api.TrueNASApiManager
import com.imnotndesh.truehub.data.models.System.formatDate
import com.imnotndesh.truehub.ui.components.CascadeItem
import com.imnotndesh.truehub.ui.components.CollapsingScreen
import com.imnotndesh.truehub.ui.components.LoadingScreen
import com.imnotndesh.truehub.ui.components.ToastManager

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
        content = {
            when {
                uiState.isLoading -> Box(Modifier.fillMaxWidth().height(320.dp)) {
                    LoadingScreen("Loading key details")
                }
                current != null -> {
                    CascadeItem(index = 0) {
                    DetailHeroCard(
                        title = current.name,
                        leading = {
                            DetailHeroIcon(icon = Icons.Default.Key)
                        },
                        badge = {
                            ExpressiveStatusText(
                                label = if (current.revoked) "Revoked" else "Active",
                                tone = if (current.revoked) StatusTone.NEGATIVE else StatusTone.POSITIVE
                            )
                        }
                    )
                    }

                    CascadeItem(index = 1) {
                    DetailSection(title = "Key Info", icon = Icons.Default.VpnKey) {
                        DetailRow("Name", current.name)
                        DetailRow("Username", current.username ?: "—")
                        DetailRow("Key Hash", current.keyhash.take(16) + "...")
                        DetailRow("Created", current.created_at.formatDate())
                        DetailRow("Expires", current.expires_at?.formatDate() ?: "Never")
                    }
                    }
                    CascadeItem(index = 2) {
                    DetailSection(title = "Status", icon = Icons.Default.Security) {
                        DetailRow("Local", if (current.local) "Yes" else "No")
                        DetailRow("Revoked", if (current.revoked) "Yes" else "No")
                        if (current.revoked_reason != null) DetailRow("Reason", current.revoked_reason)
                    }
                    }

                    CascadeItem(index = 3) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedButton(onClick = { showResetDialog = true },
                            enabled = !uiState.isResetting && !current.revoked,
                            modifier = Modifier.weight(1f)) {
                            if (uiState.isResetting) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                            else Icon(Icons.Default.Refresh, null, Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp)); Text("Reset")
                        }
                        OutlinedButton(onClick = { showDeleteDialog = true },
                            enabled = !uiState.isDeleting,
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                            modifier = Modifier.weight(1f)) {
                            if (uiState.isDeleting) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                            else Icon(Icons.Default.Delete, null, Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp)); Text("Delete")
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

@Composable
private fun DetailSection(title: String, icon: ImageVector, content: @Composable () -> Unit) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
            Text(title, modifier = Modifier.semantics { heading() }, style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        content()
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
    }
}
