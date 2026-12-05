package com.imnotndesh.truehub.ui.homepage.instancesettings.service

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.imnotndesh.truehub.data.api.TrueNASApiManager
import com.imnotndesh.truehub.data.models.System
import com.imnotndesh.truehub.ui.adaptive.ListDetailLayout
import com.imnotndesh.truehub.ui.adaptive.LocalTrueHubWindow
import com.imnotndesh.truehub.ui.components.CollapsingScreen
import com.imnotndesh.truehub.ui.components.ErrorState
import com.imnotndesh.truehub.ui.components.LoadingScreen
import com.imnotndesh.truehub.ui.components.expressive.ExpressiveSection
import com.imnotndesh.truehub.ui.components.expressive.StatusTone
import com.imnotndesh.truehub.ui.components.expressive.color
import com.imnotndesh.truehub.ui.services.system.services.ServiceDetailScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ServicesScreen(
    manager: TrueNASApiManager,
    onNavigateBack: () -> Unit = {},
    onNavigateToServiceDetail: (System.ServiceQueryResponse) -> Unit
) {
    val viewModel: ServicesScreenViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()

    val window = LocalTrueHubWindow.current
    var selectedService by remember { mutableStateOf<System.ServiceQueryResponse?>(null) }
    val showDetail = window.isAtLeastExpanded && selectedService != null

    Column(modifier = Modifier.fillMaxSize()) {
        ListDetailLayout(
            showDetail = showDetail,
            modifier = Modifier.weight(1f),
            list = {
                CollapsingScreen(
                    title = "Services",
                    subtitle = "${uiState.services.size} Services",
                    onBack = onNavigateBack,
                    error = uiState.error,
                    onDismissError = { viewModel.clearError() },
                    onRefresh = { viewModel.refresh() },
                    refreshing = uiState.isRefreshing,
                    lazyContent = {
                        item {
                            Box(Modifier.padding(horizontal = 20.dp)) {
                                ExpressiveSection(title = "Services", icon = Icons.Default.Dns) {}
                            }
                        }
                        when {
                            uiState.services.isEmpty() && uiState.isLoading && !uiState.isRefreshing ->
                                item {
                                    Box(Modifier.fillParentMaxHeight(0.6f)) {
                                        LoadingScreen("Loading Services")
                                    }
                                }
                            uiState.services.isEmpty() && !uiState.isLoading && uiState.error != null ->
                                item {
                                    Box(Modifier.fillParentMaxHeight(0.6f)) {
                                        ErrorState(uiState.error ?: "Couldn't load services", onRetry = { viewModel.refresh() })
                                    }
                                }
                            else -> items(uiState.services, key = { it.id }) { service ->
                                Box(Modifier.padding(horizontal = 20.dp, vertical = 6.dp)) {
                                    ServiceCard(
                                        service = service,
                                        isBusy = uiState.pendingServiceIds.contains(service.id),
                                        onToggleRunning = { running ->
                                            viewModel.setServiceRunning(service, running)
                                        },
                                        onClick = { onNavigateToServiceDetail(service) }
                                    )
                                }
                            }
                        }
                    }
                )
            },
            detail = {
                selectedService?.let { service ->
                    ServiceDetailScreen(
                        service = service,
                        manager = manager,
                        onNavigateBack = { selectedService = null }
                    )
                }
            }
        )
    }
}

@Composable
private fun ServiceCard(
    service: System.ServiceQueryResponse,
    isBusy: Boolean,
    onToggleRunning: (Boolean) -> Unit,
    onClick: () -> Unit
) {
    val isRunning = service.state.equals("running", ignoreCase = true)
    val statusColor = getServiceStatusColor(service.state)
    val isFailed = service.state.lowercase() in setOf("failed", "error")

    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = getServiceStatusIcon(service.state),
                contentDescription = null,
                tint = if (isFailed) MaterialTheme.colorScheme.error else statusColor,
                modifier = Modifier.size(24.dp)
            )

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = service.service,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (isBusy) "Updating..." else service.state.lowercase()
                        .replaceFirstChar { it.uppercase() } + if (service.enable) " · Starts on boot" else "",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            if (isBusy) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.primary
                )
            } else {
                Switch(
                    checked = isRunning,
                    onCheckedChange = onToggleRunning,
                    modifier = Modifier.semantics {
                        contentDescription = service.service
                        stateDescription = if (isRunning) "Running" else "Stopped"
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
