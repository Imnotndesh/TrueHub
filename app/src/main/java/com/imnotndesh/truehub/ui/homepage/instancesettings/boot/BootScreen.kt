package com.imnotndesh.truehub.ui.homepage.instancesettings.boot

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SdStorage
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.imnotndesh.truehub.data.api.TrueNASApiManager
import com.imnotndesh.truehub.data.models.System
import com.imnotndesh.truehub.ui.components.CascadeItem
import com.imnotndesh.truehub.ui.components.CollapsingScreen
import com.imnotndesh.truehub.ui.components.LoadingScreen
import com.imnotndesh.truehub.ui.components.expressive.ExpressiveDivider
import com.imnotndesh.truehub.ui.components.expressive.ExpressiveInfoCard
import com.imnotndesh.truehub.ui.components.expressive.ExpressiveSection
import com.imnotndesh.truehub.ui.components.expressive.FloatingActionToolbar
import com.imnotndesh.truehub.ui.components.expressive.ToolbarAction
import com.imnotndesh.truehub.ui.components.expressive.ToolbarActionEmphasis

@Composable
fun BootScreen(
    manager: TrueNASApiManager,
    onNavigateBack: () -> Unit = {},
    onNavigateToBootPool: () -> Unit = {},
    onNavigateToBootEnvironments: () -> Unit = {}
) {
    val vm: BootViewModel = hiltViewModel()
    val uiState by vm.uiState.collectAsState()

    LaunchedEffect(Unit) { vm.loadAll() }

    CollapsingScreen(
        title = "Boot",
        subtitle = "Boot pool and environments",
        onBack = onNavigateBack,
        error = uiState.error,
        onDismissError = { vm.clearError() },
        onRefresh = { vm.refresh() },
        refreshing = uiState.isRefreshing,
        bottomBar = {
            FloatingActionToolbar(
                listOf(
                    ToolbarAction(
                        icon = Icons.Default.Refresh,
                        contentDescription = "Refresh",
                        onClick = { vm.refresh() },
                        enabled = !uiState.isActing
                    ),
                    ToolbarAction(
                        icon = Icons.Default.CheckCircle,
                        contentDescription = "Scrub Pool",
                        onClick = { vm.scrubBootPool() },
                        enabled = !uiState.isActing,
                        emphasis = ToolbarActionEmphasis.Primary
                    )
                )
            )
        },
        content = {
            if (uiState.isLoading && uiState.bootState == null) {
                Box(Modifier.fillMaxWidth().height(320.dp)) {
                    LoadingScreen("Loading boot info...")
                }
            } else {
                uiState.actionMessage?.let { msg ->
                    CascadeItem(index = 0) {
                        ActionBanner(text = msg, onDismiss = { vm.clearActionMessage() }, isError = false)
                    }
                }

                CascadeItem(index = 1) {
                    ExpressiveSection(title = "Boot Pool", icon = Icons.Default.SdStorage) {
                        uiState.bootState?.let { state ->
                            PoolHealthCard(state = state)
                            Spacer(Modifier.height(8.dp))
                        }
                        if (uiState.disks.isNotEmpty()) {
                            ClickableEntryCard(
                                icon = Icons.Default.Storage,
                                title = "Disks",
                                subtitle = "${uiState.disks.size} attached · tap to manage",
                                onClick = onNavigateToBootPool
                            )
                        } else {
                            ClickableEntryCard(
                                icon = Icons.Default.Storage,
                                title = "Boot Pool Disks",
                                subtitle = "Manage, attach, replace or detach disks",
                                onClick = onNavigateToBootPool
                            )
                        }
                    }
                }

                CascadeItem(index = 2) {
                    ExpressiveSection(title = "Boot Environments", icon = Icons.Default.PowerSettingsNew) {
                        ClickableEntryCard(
                            icon = Icons.Default.PowerSettingsNew,
                            title = "Environments",
                            subtitle = if (uiState.environments.isNotEmpty())
                                "${uiState.environments.size} available · tap to manage"
                            else "Manage, clone, activate or destroy",
                            onClick = onNavigateToBootEnvironments
                        )
                        if (uiState.environments.isNotEmpty()) {
                            Spacer(Modifier.height(8.dp))
                            ExpressiveInfoCard {
                                uiState.environments.take(3).forEachIndexed { index, env ->
                                    if (index > 0) ExpressiveDivider()
                                    BootEnvironmentRow(env = env)
                                }
                            }
                        }
                    }
                }
            }
        }
    )
}

@Composable
internal fun PoolHealthCard(state: System.BootGetState) {
    val healthColor = when {
        state.healthy -> MaterialTheme.colorScheme.primary
        state.warning -> MaterialTheme.colorScheme.tertiary
        else -> MaterialTheme.colorScheme.error
    }
    ExpressiveInfoCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = if (state.healthy) Icons.Default.CheckCircle else Icons.Default.Warning,
                contentDescription = null,
                tint = healthColor,
                modifier = Modifier.size(26.dp)
            )
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = state.status,
                    style = MaterialTheme.typography.titleMedium,
                    color = healthColor
                )
                state.statusDetail?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        ExpressiveDivider()
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            InfoCell(label = "Size", value = formatBytes(state.size))
            InfoCell(label = "Allocated", value = formatBytes(state.allocated))
            InfoCell(label = "Free", value = formatBytes(state.free))
        }
    }
}

@Composable
private fun RowScope.InfoCell(label: String, value: String) {
    Column(
        modifier = Modifier.weight(1f),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
internal fun ClickableEntryCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    trailing: (@Composable () -> Unit)? = null
) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp)
            )
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (trailing != null) {
                trailing()
            } else {
                Icon(
                    Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun BootEnvironmentRow(env: System.BootEnvironmentQueryResultItem) {
    val isActive = env.active == true
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = env.id ?: "Unknown",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            env.used?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (isActive) {
            Text(
                text = "Active",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
internal fun ActionBanner(text: String, onDismiss: () -> Unit, isError: Boolean) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isError)
                MaterialTheme.colorScheme.errorContainer
            else MaterialTheme.colorScheme.surface
        ),
        border = if (isError) null
        else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.Info,
                contentDescription = null,
                tint = if (isError) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium,
                color = if (isError) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                Icon(
                    Icons.Filled.Close,
                    contentDescription = "dismiss",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
