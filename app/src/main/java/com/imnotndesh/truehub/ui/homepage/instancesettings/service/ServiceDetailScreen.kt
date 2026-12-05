package com.imnotndesh.truehub.ui.services.system.services

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.imnotndesh.truehub.data.api.TrueNASApiManager
import com.imnotndesh.truehub.data.models.System
import com.imnotndesh.truehub.ui.components.CascadeItem
import com.imnotndesh.truehub.ui.components.CollapsingScreen
import com.imnotndesh.truehub.ui.components.expressive.ExpressiveInfoCard
import com.imnotndesh.truehub.ui.components.expressive.ExpressiveSection
import com.imnotndesh.truehub.ui.components.expressive.FloatingActionToolbar
import com.imnotndesh.truehub.ui.components.expressive.StatusTone
import com.imnotndesh.truehub.ui.components.expressive.ToolbarAction
import com.imnotndesh.truehub.ui.components.expressive.ToolbarActionEmphasis
import com.imnotndesh.truehub.ui.components.expressive.color
import com.imnotndesh.truehub.ui.homepage.instancesettings.service.ServiceDetailViewModel

@Composable
fun ServiceDetailScreen(
    service: System.ServiceQueryResponse,
    manager: TrueNASApiManager,
    onNavigateBack: () -> Unit = {}
) {
    val viewModel: ServiceDetailViewModel = hiltViewModel<ServiceDetailViewModel, ServiceDetailViewModel.Factory>(
        key = service.id.toString(),
        creationCallback = { factory ->
            factory.create(service)
        }
    )
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.error) {
        uiState.error?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearError()
        }
    }

    val current = uiState.service
    val isRunning = current.state.equals("running", ignoreCase = true)

    Scaffold(
        snackbarHost = {
            SnackbarHost(snackbarHostState) { data ->
                Snackbar(snackbarData = data)
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { _ ->
        CollapsingScreen(
            title = current.service,
            subtitle = "Service Details",
            onBack = onNavigateBack,
            modifier = Modifier.fillMaxSize(),
            bottomBar = {
                FloatingActionToolbar(
                    listOf(
                        ToolbarAction(
                            icon = Icons.Default.PlayArrow,
                            contentDescription = "Start service",
                            onClick = { viewModel.controlService(System.ServiceControlOptions.START) },
                            enabled = !isRunning && !uiState.isControlling,
                            emphasis = ToolbarActionEmphasis.Primary
                        ),
                        ToolbarAction(
                            icon = Icons.Default.Stop,
                            contentDescription = "Stop service",
                            onClick = { viewModel.controlService(System.ServiceControlOptions.STOP) },
                            enabled = isRunning && !uiState.isControlling,
                            emphasis = ToolbarActionEmphasis.Destructive
                        ),
                        ToolbarAction(
                            icon = Icons.Default.RestartAlt,
                            contentDescription = "Restart service",
                            onClick = { viewModel.controlService(System.ServiceControlOptions.RESTART) },
                            enabled = !uiState.isControlling
                        ),
                        ToolbarAction(
                            icon = Icons.Default.Refresh,
                            contentDescription = "Reload service",
                            onClick = { viewModel.controlService(System.ServiceControlOptions.RELOAD) },
                            enabled = isRunning && !uiState.isControlling
                        )
                    )
                )
            },
            content = {
                CascadeItem(index = 0) {
                    ExpressiveSection(title = "Status", icon = Icons.Default.Info) {
                        ExpressiveInfoCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = getServiceStatusIcon(current.state),
                                    contentDescription = null,
                                    tint = getServiceStatusColor(current.state),
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    text = current.state.lowercase().replaceFirstChar { it.uppercase() },
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                CascadeItem(index = 1) {
                    ExpressiveSection(title = "Configuration", icon = Icons.Default.Settings) {
                        ExpressiveInfoCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Start on boot",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Automatically start this service when the system boots",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (uiState.isSavingStartOnBoot) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(24.dp),
                                        strokeWidth = 2.dp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                } else {
                                    Switch(
                                        checked = current.enable,
                                        onCheckedChange = { viewModel.setStartOnBoot(it) },
                                        modifier = Modifier.semantics {
                                            contentDescription = "Start on boot"
                                            stateDescription = if (current.enable) "On" else "Off"
                                        },
                                        colors = SwitchDefaults.colors(
                                            checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                                            checkedTrackColor = MaterialTheme.colorScheme.primary
                                        )
                                    )
                                }
                            }
                        }
                    }
                }

                if (uiState.isControlling) {
                    CascadeItem(index = 2) {
                        ExpressiveInfoCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "Applying...",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        )
    }
}

private fun getServiceStatusIcon(state: String): ImageVector {
    return when (state.lowercase()) {
        "running" -> Icons.Default.PlayArrow
        "stopped" -> Icons.Default.Stop
        "failed", "error" -> Icons.Default.Error
        "paused" -> Icons.Default.Pause
        else -> Icons.Default.Stop
    }
}

@Composable
private fun getServiceStatusColor(state: String): Color {
    return when (state.lowercase()) {
        "running" -> StatusTone.POSITIVE.color()
        "failed", "error" -> StatusTone.NEGATIVE.color()
        "paused" -> StatusTone.WARNING.color()
        else -> StatusTone.NEUTRAL.color()
    }
}
