package com.imnotndesh.truehub.ui.homepage.instancesettings.audit

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Dataset
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SdStorage
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.imnotndesh.truehub.data.api.TrueNASApiManager
import com.imnotndesh.truehub.ui.components.CascadeItem
import com.imnotndesh.truehub.ui.components.CollapsingScreen
import com.imnotndesh.truehub.ui.components.ErrorState
import com.imnotndesh.truehub.ui.components.LoadingScreen
import com.imnotndesh.truehub.ui.components.expressive.ExpressiveInfoCard
import com.imnotndesh.truehub.ui.components.expressive.ExpressiveSection
import com.imnotndesh.truehub.ui.components.expressive.FormActionToolbar
import com.imnotndesh.truehub.ui.components.expressive.InfoRow

@Composable
fun AuditConfigScreen(
    manager: TrueNASApiManager,
    viewModel: AuditConfigViewModel,
    onNavigateBack: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }


    var retention by remember { mutableStateOf("") }
    var reservation by remember { mutableStateOf("") }
    var quota by remember { mutableStateOf("") }
    var fillWarning by remember { mutableStateOf("") }
    var fillCritical by remember { mutableStateOf("") }

    fun restoreConfig() {
        uiState.config?.let { cfg ->
            retention = cfg.retention.toString()
            reservation = cfg.reservation.toString()
            quota = cfg.quota.toString()
            fillWarning = cfg.quotaFillWarning.toString()
            fillCritical = cfg.quotaFillCritical.toString()
        }
    }

    LaunchedEffect(uiState.config) {
        restoreConfig()
    }


    LaunchedEffect(uiState.saveResult) {
        when (val result = uiState.saveResult) {
            is AuditSaveResult.Success -> {
                snackbarHostState.showSnackbar("Audit settings saved")
            }
            is AuditSaveResult.Error -> {
                snackbarHostState.showSnackbar("Error: ${result.message}")
            }
            null -> {}
        }
    }

    val config = uiState.config
    val hasChanges = config != null && (
        retention != config.retention.toString() ||
            reservation != config.reservation.toString() ||
            quota != config.quota.toString() ||
            fillWarning != config.quotaFillWarning.toString() ||
            fillCritical != config.quotaFillCritical.toString()
        )

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
    ) { _ ->
        CollapsingScreen(
            title = "Audit Configuration",
            subtitle = "ZFS dataset, quotas & retention",
            onBack = onNavigateBack,
            error = uiState.error,
            onDismissError = { viewModel.clearError() },
            modifier = Modifier.fillMaxSize(),
            bottomBar = {
                if (config != null && !uiState.isLoading) {
                    FormActionToolbar(
                        onCancel = onNavigateBack,
                        onUndo = { restoreConfig() },
                        onSave = {
                            viewModel.saveAuditConfig(
                                retention = retention.toIntOrNull(),
                                reservation = reservation.toIntOrNull(),
                                quota = quota.toIntOrNull(),
                                quotaFillWarning = fillWarning.toIntOrNull(),
                                quotaFillCritical = fillCritical.toIntOrNull()
                            )
                        },
                        undoEnabled = hasChanges,
                        saveEnabled = true,
                        isSaving = uiState.isSaving
                    )
                }
            },
            content = {
                when {
                    uiState.isLoading && uiState.config == null -> {
                        Column(Modifier.fillMaxWidth().height(320.dp)) {
                            LoadingScreen("Loading audit configuration…")
                        }
                    }
                    uiState.error != null && uiState.config == null ->
                        ErrorState(uiState.error!!, onRetry = { viewModel.refresh() })
                    uiState.config != null -> {
                        val space = uiState.config!!.space
                        if (space != null) {
                            CascadeItem(index = 0) {
                                ExpressiveSection(title = "ZFS Dataset Space", icon = Icons.Default.SdStorage) {
                                    ExpressiveInfoCard {
                                        InfoRow("Used", formatBytes(space.used))
                                        HorizontalDivider(
                                            modifier = Modifier.padding(vertical = 12.dp),
                                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                        )
                                        InfoRow("Used by dataset", formatBytes(space.usedByDataset))
                                        HorizontalDivider(
                                            modifier = Modifier.padding(vertical = 12.dp),
                                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                        )
                                        InfoRow("Used by reservation", formatBytes(space.usedByReservation))
                                        HorizontalDivider(
                                            modifier = Modifier.padding(vertical = 12.dp),
                                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                        )
                                        InfoRow("Used by snapshots", formatBytes(space.usedBySnapshots))
                                        HorizontalDivider(
                                            modifier = Modifier.padding(vertical = 12.dp),
                                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                        )
                                        InfoRow("Available", formatBytes(space.available))
                                    }
                                }
                            }
                        }

                        CascadeItem(index = 1) {
                            ExpressiveSection(title = "Remote Logging", icon = Icons.Default.Cloud) {
                                val cfg = uiState.config!!
                                ExpressiveInfoCard {
                                    InfoRow("Remote logging enabled", if (cfg.remoteLoggingEnabled) "Yes" else "No")
                                    HorizontalDivider(
                                        modifier = Modifier.padding(vertical = 12.dp),
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                    )
                                    val svcCount = cfg.enabledServices.middleware.size + cfg.enabledServices.smb.size + cfg.enabledServices.sudo.size
                                    InfoRow("Enabled services", "$svcCount configured")
                                }
                            }
                        }

                        CascadeItem(index = 2) {
                            ExpressiveSection(title = "Settings", icon = Icons.Default.Tune) {
                                ExpressiveInfoCard {
                                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                        EditableField(
                                            value = retention,
                                            onValueChange = { retention = it },
                                            label = "Retention (days)",
                                            icon = Icons.Default.Schedule,
                                            supportingText = "1 – 30"
                                        )
                                        EditableField(
                                            value = reservation,
                                            onValueChange = { reservation = it },
                                            label = "Reservation (GiB)",
                                            icon = Icons.Default.Dataset,
                                            supportingText = "0 – 100"
                                        )
                                        EditableField(
                                            value = quota,
                                            onValueChange = { quota = it },
                                            label = "Quota (GiB)",
                                            icon = Icons.Default.SdStorage,
                                            supportingText = "0 – 100"
                                        )
                                        EditableField(
                                            value = fillWarning,
                                            onValueChange = { fillWarning = it },
                                            label = "Quota fill warning (%)",
                                            icon = Icons.Default.Warning,
                                            supportingText = "5 – 80"
                                        )
                                        EditableField(
                                            value = fillCritical,
                                            onValueChange = { fillCritical = it },
                                            label = "Quota fill critical (%)",
                                            icon = Icons.Default.Warning,
                                            supportingText = "50 – 95"
                                        )
                                    }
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
private fun EditableField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: ImageVector,
    supportingText: String
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        leadingIcon = { Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp)) },
        supportingText = { Text(supportingText) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    )
}

private fun formatBytes(bytes: Long): String {
    return when {
        bytes >= 1.shl(30) -> "%.1f GiB".format(bytes.toDouble() / (1.shl(30)))
        bytes >= 1.shl(20) -> "%.1f MiB".format(bytes.toDouble() / (1.shl(20)))
        bytes >= 1.shl(10) -> "%.1f KiB".format(bytes.toDouble() / (1.shl(10)))
        else -> "$bytes B"
    }
}
