package com.imnotndesh.truehub.ui.homepage.instancesettings.systeminformation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.Key
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import com.imnotndesh.truehub.ui.components.CascadeItem
import com.imnotndesh.truehub.ui.components.CollapsingScreen
import com.imnotndesh.truehub.ui.components.LoadingScreen
import com.imnotndesh.truehub.ui.components.expressive.ExpressiveDivider
import com.imnotndesh.truehub.ui.components.expressive.ExpressiveInfoCard
import com.imnotndesh.truehub.ui.components.expressive.ExpressiveSection
import com.imnotndesh.truehub.ui.components.expressive.FormActionToolbar
import com.imnotndesh.truehub.ui.components.expressive.InfoRow

@Composable
fun TrueCommandScreen(
    manager: TrueNASApiManager,
    onNavigateBack: () -> Unit = {}
) {
    val vm: TrueCommandViewModel = hiltViewModel()
    val uiState by vm.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var enabled by remember { mutableStateOf(false) }
    var apiKey by remember { mutableStateOf("") }
    var enabledBaseline by remember { mutableStateOf(false) }
    var apiKeyBaseline by remember { mutableStateOf("") }

    LaunchedEffect(Unit) { vm.load() }

    LaunchedEffect(uiState.config?.enabled) {
        val current = uiState.config?.enabled ?: false
        enabled = current
        enabledBaseline = current
    }

    LaunchedEffect(uiState.actionMessage) {
        uiState.actionMessage?.let {
            snackbarHostState.showSnackbar(it)
            vm.clearActionMessage()
        }
    }

    val hasChanges = enabled != enabledBaseline || apiKey != apiKeyBaseline

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { _ ->
        CollapsingScreen(
            title = "TrueCommand",
            subtitle = "Centralized instance management",
            onBack = onNavigateBack,
            error = uiState.error,
            onDismissError = { vm.clearError() },
            onRefresh = { vm.refresh() },
            refreshing = uiState.isRefreshing,
            modifier = Modifier.fillMaxSize(),
            bottomBar = {
                if (uiState.config != null) {
                    FormActionToolbar(
                        onCancel = onNavigateBack,
                        onUndo = {
                            enabled = enabledBaseline
                            apiKey = apiKeyBaseline
                        },
                        onSave = { vm.updateConfig(enabled, apiKey.ifBlank { null }) },
                        undoEnabled = hasChanges,
                        saveEnabled = hasChanges,
                        isSaving = uiState.isActing,
                        cancelDescription = "Discard changes",
                        saveDescription = "Save configuration"
                    )
                }
            },
            content = {
                if (uiState.isLoading && uiState.config == null) {
                    Column(Modifier.fillMaxWidth().height(320.dp)) {
                        LoadingScreen("Loading TrueCommand...")
                    }
                } else {
                    val config = uiState.config
                    if (config != null) {
                        CascadeItem(index = 0) {
                            ExpressiveSection(title = "Connection", icon = Icons.Default.Dns) {
                                ExpressiveInfoCard {
                                    InfoRow("Status", config.status)
                                    ExpressiveDivider()
                                    InfoRow("Status Reason", config.statusReason ?: "—")
                                    if (config.remoteUrl != null) {
                                        ExpressiveDivider()
                                        InfoRow("Remote URL", config.remoteUrl)
                                    }
                                    if (config.remoteIpAddress != null) {
                                        ExpressiveDivider()
                                        InfoRow("Remote IP", config.remoteIpAddress)
                                    }
                                }
                            }
                        }

                        CascadeItem(index = 1) {
                            ExpressiveSection(title = "Configuration", icon = Icons.Default.Key) {
                                ExpressiveInfoCard {
                                    ToggleRow(
                                        label = "Enable TrueCommand",
                                        description = "Enable the TrueCommand integration.",
                                        checked = enabled,
                                        onCheckedChange = { enabled = it }
                                    )
                                    OutlinedTextField(
                                        value = apiKey,
                                        onValueChange = { if (it.length <= 16) apiKey = it },
                                        label = { Text("API Key (16 characters)") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(16.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        )
    }
}

@Composable
private fun ToggleRow(label: String, description: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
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
                fontWeight = FontWeight.Medium,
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
