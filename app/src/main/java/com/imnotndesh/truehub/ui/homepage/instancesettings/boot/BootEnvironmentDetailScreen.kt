package com.imnotndesh.truehub.ui.homepage.instancesettings.boot

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.imnotndesh.truehub.data.api.TrueNASApiManager
import com.imnotndesh.truehub.ui.components.CascadeItem
import com.imnotndesh.truehub.ui.components.CollapsingScreen
import com.imnotndesh.truehub.ui.components.LoadingScreen
import com.imnotndesh.truehub.ui.components.expressive.ExpressiveDivider
import com.imnotndesh.truehub.ui.components.expressive.ExpressiveInfoCard
import com.imnotndesh.truehub.ui.components.expressive.ExpressiveSection
import com.imnotndesh.truehub.ui.components.expressive.FormActionToolbar
import com.imnotndesh.truehub.ui.components.expressive.InfoRow

@Composable
fun BootEnvironmentDetailScreen(
    manager: TrueNASApiManager,
    environmentId: String,
    onNavigateBack: () -> Unit = {}
) {
    val vm: BootEnvironmentsViewModel = hiltViewModel()
    val uiState by vm.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var showCloneDialog by remember { mutableStateOf(false) }
    var showDestroyDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { vm.loadEnvironments() }

    LaunchedEffect(uiState.actionMessage) {
        uiState.actionMessage?.let {
            snackbarHostState.showSnackbar(it)
            vm.clearActionMessage()
        }
    }

    val environment = uiState.environments.firstOrNull { it.id == environmentId }

    var baselineKeep by remember { mutableStateOf<Boolean?>(null) }
    var pendingKeep by remember { mutableStateOf<Boolean?>(null) }

    LaunchedEffect(environment?.keep) {
        val keep = environment?.keep
        if (keep != null) {
            baselineKeep = keep
            pendingKeep = keep
        }
    }

    val currentKeep = pendingKeep ?: environment?.keep ?: false
    val hasChanges = baselineKeep != null && pendingKeep != null && pendingKeep != baselineKeep

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { _ ->
        CollapsingScreen(
            title = "Boot Environment",
            subtitle = environmentId,
            onBack = onNavigateBack,
            error = uiState.error,
            onDismissError = { vm.clearError() },
            onRefresh = { vm.refresh() },
            refreshing = uiState.isRefreshing,
            modifier = Modifier.fillMaxSize(),
            bottomBar = {
                if (environment != null) {
                    FormActionToolbar(
                        onCancel = onNavigateBack,
                        onUndo = { baselineKeep?.let { pendingKeep = it } },
                        onSave = { pendingKeep?.let { vm.keep(environmentId, it) } },
                        undoEnabled = hasChanges,
                        saveEnabled = hasChanges,
                        isSaving = uiState.isActing
                    )
                }
            },
            content = {
                when {
                    uiState.isLoading && environment == null -> {
                        Column(Modifier.fillMaxWidth().height(320.dp)) {
                            LoadingScreen("Loading environment...")
                        }
                    }
                    environment != null -> {
                        CascadeItem(index = 0) {
                            ExpressiveSection(title = "Details", icon = Icons.Default.Storage) {
                                ExpressiveInfoCard {
                                    InfoRow("ID", environment.id ?: "—")
                                    ExpressiveDivider()
                                    InfoRow("Dataset", environment.dataset ?: "—")
                                    ExpressiveDivider()
                                    InfoRow("Created", environment.created ?: "—")
                                    ExpressiveDivider()
                                    InfoRow("Used", environment.used ?: "—")
                                    ExpressiveDivider()
                                    InfoRow("Used Bytes", formatBytes(environment.usedBytes))
                                    ExpressiveDivider()
                                    InfoRow("Activated for next boot", booleanLabel(environment.activated))
                                }
                            }
                        }

                        CascadeItem(index = 1) {
                            ExpressiveSection(title = "State", icon = Icons.Default.PowerSettingsNew) {
                                ExpressiveInfoCard {
                                    InfoRow("Active", booleanLabel(environment.active))
                                    ExpressiveDivider()
                                    InfoRow("Can Activate", booleanLabel(environment.canActivate))
                                    ExpressiveDivider()
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .toggleable(
                                                value = currentKeep,
                                                enabled = !uiState.isActing,
                                                role = Role.Switch,
                                                onValueChange = { value -> pendingKeep = value }
                                            ),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            "Keep (protect from deletion)",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Switch(
                                            checked = currentKeep,
                                            enabled = !uiState.isActing,
                                            onCheckedChange = null
                                        )
                                    }
                                }
                            }
                        }

                        CascadeItem(index = 2) {
                            ExpressiveSection(title = "Actions", icon = Icons.Default.Refresh) {
                                ExpressiveInfoCard {
                                    OutlinedButton(
                                        modifier = Modifier.fillMaxWidth().height(48.dp),
                                        shape = RoundedCornerShape(14.dp),
                                        enabled = !uiState.isActing && environment.active != true && environment.canActivate == true,
                                        onClick = { vm.activate(environmentId) }
                                    ) {
                                        Icon(Icons.Default.CheckCircle, null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Activate")
                                    }
                                    Spacer(Modifier.height(10.dp))
                                    OutlinedButton(
                                        modifier = Modifier.fillMaxWidth().height(48.dp),
                                        shape = RoundedCornerShape(14.dp),
                                        enabled = !uiState.isActing,
                                        onClick = { showCloneDialog = true }
                                    ) {
                                        Icon(Icons.Default.Add, null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Clone")
                                    }
                                    Spacer(Modifier.height(10.dp))
                                    OutlinedButton(
                                        modifier = Modifier.fillMaxWidth().height(48.dp),
                                        shape = RoundedCornerShape(14.dp),
                                        enabled = !uiState.isActing && environment.active != true,
                                        onClick = { showDestroyDialog = true }
                                    ) {
                                        Icon(
                                            Icons.Default.Delete,
                                            null,
                                            modifier = Modifier.size(18.dp),
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text("Destroy", color = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                    else -> {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Text(
                                if (uiState.error != null) "Couldn't load this boot environment. ${uiState.error}"
                                else "Environment \"$environmentId\" not found.",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            OutlinedButton(onClick = { vm.refresh() }) {
                                Text("Retry")
                            }
                        }
                    }
                }
            }
        )
    }

    if (showCloneDialog) {
        CloneDetailDialog(
            sourceId = environmentId,
            onDismiss = { showCloneDialog = false },
            onConfirm = { target ->
                vm.clone(environmentId, target)
                showCloneDialog = false
            }
        )
    }

    if (showDestroyDialog) {
        AlertDialog(
            onDismissRequest = { showDestroyDialog = false },
            title = { Text("Destroy environment?") },
            text = { Text("Permanently destroy boot environment \"$environmentId\"? This cannot be undone.") },
            confirmButton = {
                TextButton(onClick = {
                    vm.destroy(environmentId)
                    showDestroyDialog = false
                }) { Text("Destroy") }
            },
            dismissButton = {
                TextButton(onClick = { showDestroyDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun CloneDetailDialog(
    sourceId: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var target by remember(sourceId) { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Clone Environment") },
        text = {
            Column {
                Text(
                    "Source: $sourceId. Choose a name for the new boot environment.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = target,
                    onValueChange = { target = it },
                    label = { Text("New environment name") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(enabled = target.isNotBlank(), onClick = { onConfirm(target.trim()) }) {
                Text("Clone")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

private fun booleanLabel(value: Boolean?): String =
    when (value) {
        true -> "Yes"
        false -> "No"
        null -> "—"
    }
