package com.imnotndesh.truehub.ui.homepage.instancesettings.boot

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.imnotndesh.truehub.data.api.TrueNASApiManager
import com.imnotndesh.truehub.ui.components.CascadeItem
import com.imnotndesh.truehub.ui.components.CollapsingScreen
import com.imnotndesh.truehub.ui.components.LoadingScreen
import com.imnotndesh.truehub.ui.homepage.instancesettings.general.ExpressiveSection

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BootPoolScreen(
    manager: TrueNASApiManager,
    onNavigateBack: () -> Unit = {}
) {
    val vm: BootViewModel = hiltViewModel()
    val uiState by vm.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var showAttachDialog by remember { mutableStateOf(false) }
    var showReplaceDialog by remember { mutableStateOf(false) }
    var showScrubIntervalDialog by remember { mutableStateOf(false) }
    var detachTarget by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) { vm.loadAll() }

    LaunchedEffect(uiState.actionMessage) {
        uiState.actionMessage?.let {
            snackbarHostState.showSnackbar(it)
            vm.clearActionMessage()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { _ ->
        CollapsingScreen(
            title = "Boot Pool",
            subtitle = "State and disks",
            onBack = onNavigateBack,
            error = uiState.error,
            onDismissError = { vm.clearError() },
            onRefresh = { vm.refresh() },
            refreshing = uiState.isRefreshing,
            modifier = Modifier.fillMaxSize(),
            content = {
                if (uiState.isLoading && uiState.bootState == null) {
                    Column(Modifier.fillMaxWidth().height(320.dp)) {
                        LoadingScreen("Loading boot pool...")
                    }
                } else {
                    CascadeItem(index = 0) {
                    ExpressiveSection(title = "Pool Details", icon = Icons.Default.Storage) {
                        val state = uiState.bootState
                        if (state != null) {
                            InfoRow("Pool Name", state.name)
                            HorizontalDivider(Modifier.padding(vertical = 12.dp))
                            InfoRow("Status", state.status)
                            HorizontalDivider(Modifier.padding(vertical = 12.dp))
                            InfoRow("Path", state.path)
                            HorizontalDivider(Modifier.padding(vertical = 12.dp))
                            InfoRow("Health", if (state.healthy) "Healthy" else "Degraded")
                            if (state.size != null) {
                                HorizontalDivider(Modifier.padding(vertical = 12.dp))
                                InfoRow("Size", formatBytes(state.size))
                            }
                            if (state.allocated != null) {
                                HorizontalDivider(Modifier.padding(vertical = 12.dp))
                                InfoRow("Allocated", formatBytes(state.allocated))
                            }
                            if (state.free != null) {
                                HorizontalDivider(Modifier.padding(vertical = 12.dp))
                                InfoRow("Free", formatBytes(state.free))
                            }
                            HorizontalDivider(Modifier.padding(vertical = 12.dp))
                            InfoRow("Is Upgraded", if (state.isUpgraded) "Yes" else "No")
                            if (!state.fragmentation.isNullOrBlank()) {
                                HorizontalDivider(Modifier.padding(vertical = 12.dp))
                                InfoRow("Fragmentation", state.fragmentation)
                            }
                        } else {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    "Boot pool state unavailable.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                OutlinedButton(onClick = { vm.loadAll(forceRefresh = true) }) { Text("Retry") }
                            }
                        }
                    }
                    }

                    CascadeItem(index = 1) {
                    ExpressiveSection(title = "Attached Disks", icon = Icons.Default.Storage) {
                        if (uiState.disks.isEmpty()) {
                            Text(
                                "No disks reported for the boot pool.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(vertical = 12.dp)
                            )
                        } else {
                            uiState.disks.forEach { disk ->
                                DiskRow(disk = disk, onDetach = { detachTarget = disk })
                            }
                        }
                    }
                    }

                    CascadeItem(index = 2) {
                    ExpressiveSection(title = "Actions", icon = Icons.Default.Refresh) {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            ActionButton(
                                modifier = Modifier.weight(1f),
                                label = "Attach",
                                icon = Icons.Default.Add,
                                enabled = !uiState.isActing,
                                onClick = { showAttachDialog = true }
                            )
                            ActionButton(
                                modifier = Modifier.weight(1f),
                                label = "Replace",
                                icon = Icons.Default.SwapVert,
                                enabled = !uiState.isActing && uiState.disks.isNotEmpty(),
                                onClick = { showReplaceDialog = true }
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            ActionButton(
                                modifier = Modifier.weight(1f),
                                label = "Scrub",
                                icon = Icons.Default.Upload,
                                enabled = !uiState.isActing,
                                loading = uiState.isActing,
                                onClick = { vm.scrubBootPool() }
                            )
                            ActionButton(
                                modifier = Modifier.weight(1f),
                                label = "Refresh",
                                icon = Icons.Default.Refresh,
                                enabled = !uiState.isActing,
                                onClick = { vm.refresh() }
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        ActionButton(
                            modifier = Modifier.fillMaxWidth(),
                            label = "Set Scrub Interval",
                            icon = Icons.Default.Refresh,
                            enabled = !uiState.isActing,
                            onClick = { showScrubIntervalDialog = true }
                        )
                    }
                    }
                }
            }
        )
    }

    if (showAttachDialog) {
        AttachDiskDialog(
            onDismiss = { showAttachDialog = false },
            onConfirm = { dev, expand ->
                vm.attachDisk(dev, expand)
                showAttachDialog = false
            }
        )
    }

    if (showReplaceDialog) {
        ReplaceDiskDialog(
            labels = uiState.disks,
            onDismiss = { showReplaceDialog = false },
            onConfirm = { label, dev ->
                vm.replaceDisk(label, dev)
                showReplaceDialog = false
            }
        )
    }

    if (showScrubIntervalDialog) {
        SetScrubIntervalDialog(
            onDismiss = { showScrubIntervalDialog = false },
            onConfirm = { interval ->
                vm.setScrubInterval(interval)
                showScrubIntervalDialog = false
            }
        )
    }

    detachTarget?.let { disk ->
        AlertDialog(
            onDismissRequest = { detachTarget = null },
            title = { Text("Detach disk?") },
            text = { Text("Detach \"$disk\" from the boot pool?") },
            confirmButton = {
                TextButton(onClick = {
                    vm.detachDisk(disk)
                    detachTarget = null
                }) { Text("Detach") }
            },
            dismissButton = {
                TextButton(onClick = { detachTarget = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun DiskRow(disk: String, onDetach: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            Icons.Default.Storage,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(28.dp)
        )
        Spacer(Modifier.width(16.dp))
        Text(
            text = disk,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        OutlinedButton(onClick = onDetach, shape = RoundedCornerShape(12.dp)) {
            Text("Detach", style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.4f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(0.6f)
        )
    }
}

@Composable
private fun ActionButton(
    modifier: Modifier = Modifier,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    enabled: Boolean,
    loading: Boolean = false,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled && !loading,
        modifier = modifier.height(52.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        if (loading) {
            androidx.compose.material3.CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
        } else {
            Icon(icon, null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(label)
        }
    }
}

@Composable
private fun AttachDiskDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, Boolean) -> Unit
) {
    var dev by remember { mutableStateOf("") }
    var expand by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Attach Disk") },
        text = {
            Column {
                Text(
                    "Attach a disk to the boot pool to turn a stripe into a mirror.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = dev,
                    onValueChange = { dev = it },
                    label = { Text("Device name / path") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.toggleable(
                        value = expand,
                        role = Role.Switch,
                        onValueChange = { expand = it }
                    ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Expand pool after attach",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(checked = expand, onCheckedChange = null)
                }
            }
        },
        confirmButton = {
            TextButton(enabled = dev.isNotBlank(), onClick = { onConfirm(dev.trim(), expand) }) {
                Text("Attach")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun ReplaceDiskDialog(
    labels: List<String>,
    onDismiss: () -> Unit,
    onConfirm: (String, String) -> Unit
) {
    var label by remember(labels) { mutableStateOf(labels.firstOrNull() ?: "") }
    var dev by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Replace Disk") },
        text = {
            Column {
                Text(
                    "Replace a disk in the boot pool with a new device.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it },
                    label = { Text("Label to replace") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = dev,
                    onValueChange = { dev = it },
                    label = { Text("Replacement device") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = label.isNotBlank() && dev.isNotBlank(),
                onClick = { onConfirm(label.trim(), dev.trim()) }
            ) { Text("Replace") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun SetScrubIntervalDialog(
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    var interval by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Set Scrub Interval") },
        text = {
            Column {
                Text(
                    "Set the automatic scrub interval in days (must be a positive integer).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = interval,
                    onValueChange = { interval = it.filter(Char::isDigit) },
                    label = { Text("Interval (days)") },
                    singleLine = true,
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                        keyboardType = androidx.compose.ui.text.input.KeyboardType.Number
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = interval.toIntOrNull()?.let { it > 0 } == true,
                onClick = { interval.toIntOrNull()?.let { onConfirm(it) } }
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
