@file:OptIn(androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)

package com.imnotndesh.truehub.ui.homepage

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.FolderShared
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.SystemUpdateAlt
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ProgressIndicatorDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.imnotndesh.truehub.data.api.TrueNASApiManager
import com.imnotndesh.truehub.data.models.Shares
import com.imnotndesh.truehub.data.models.System
import com.imnotndesh.truehub.ui.alerts.AlertsBellButton
import com.imnotndesh.truehub.ui.components.CascadeItem
import com.imnotndesh.truehub.ui.components.CollapsingScreen
import com.imnotndesh.truehub.ui.components.ExpressiveIconButton
import com.imnotndesh.truehub.ui.components.expressive.ExpressiveShapeBox
import com.imnotndesh.truehub.ui.components.expressive.ExpressiveStatusText
import com.imnotndesh.truehub.ui.components.expressive.StatusTone
import com.imnotndesh.truehub.ui.components.expressive.color
import com.imnotndesh.truehub.ui.components.floatingNavBottomClearance
import com.imnotndesh.truehub.ui.homepage.details.MetricType
import com.imnotndesh.truehub.ui.homepage.details.ShareType
import com.imnotndesh.truehub.ui.services.apps.details.appdetails.AppDataHolder

@Composable
fun HomeScreen(
    manager: TrueNASApiManager,
    onNavigateToSettings: () -> Unit = {},
    onPoolClick: (System.Pool) -> Unit,
    onDisksClick: () -> Unit,
    onUpdateClick: () -> Unit,
    onInstanceConfigClick: () -> Unit,
    onSystemInfoClick: () -> Unit = {},
    onNavigateToPerformance: (MetricType) -> Unit,
    onNavigateToShareInfo: (ShareType) -> Unit = {},
    onCreateShare: () -> Unit = {},
) {
    val viewModel: HomeViewModel = hiltViewModel()

    val uiState by viewModel.uiState.collectAsState()
    val isConnected by viewModel.isConnected.collectAsState()
    var showShutdownDialog by remember { mutableStateOf(false) }
    val isRefreshing = (uiState as? HomeUiState.Success)?.isRefreshing ?: false

    CollapsingScreen(
        title = "Dashboard",
        subtitle = "Welcome back",
        onBack = {},
        showBack = false,
        headerTrailing = {
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AlertsBellButton(manager)
                ExpressiveIconButton(
                    onClick = onNavigateToSettings,
                    icon = Icons.Default.Settings,
                    contentDescription = "Settings"
                )
                ExpressiveIconButton(
                    onClick = { showShutdownDialog = true },
                    icon = Icons.Default.PowerSettingsNew,
                    contentDescription = "Power",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        },
        onRefresh = { viewModel.refresh() },
        refreshing = isRefreshing,
        content = {
            when (val state = uiState) {
                is HomeUiState.Loading -> {
                    HomeSkeleton()
                }
                is HomeUiState.Error -> ErrorScreen(
                    error = state.message,
                    canRetry = state.canRetry,
                    onRetry = { viewModel.retryLoad() },
                    onDismiss = { viewModel.clearError() }
                )
                is HomeUiState.Success -> HomeContent(
                    state = state,
                    isConnectedStatus = isConnected,
                    onPoolClick = onPoolClick,
                    onNavigateToShareInfo = onNavigateToShareInfo,
                    onCreateShare = onCreateShare,
                    onNavigateToPerformance = { metricType ->
                        onNavigateToPerformance(metricType)
                    },
                    onUpdateClick = {
                        onUpdateClick()
                    },
                    onInstanceConfigClick = { onInstanceConfigClick() },
                    onSystemInfoClick = { onSystemInfoClick() }
                )
            }
        }
    )
    if (showShutdownDialog) {
        ShutdownDialog(
            onShutdown = { reason ->
                viewModel.shutdownSystem(reason)
                showShutdownDialog = false
            },
            onRestart = { reason ->
                viewModel.rebootSystem(reason)
                showShutdownDialog = false
            },
            onDismiss = { showShutdownDialog = false }
        )
    }
}

@Composable
private fun ErrorScreen(
    error: String,
    canRetry: Boolean,
    onRetry: () -> Unit,
    onDismiss: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
            shape = RoundedCornerShape(28.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.Error,
                    contentDescription = null,
                    modifier = Modifier.size(48.dp),
                    tint = MaterialTheme.colorScheme.onErrorContainer
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Connection Failed",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = error,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    textAlign = TextAlign.Center
                )
                if (canRetry) {
                    Spacer(modifier = Modifier.height(24.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        TextButton(onClick = onDismiss) { Text("Dismiss") }
                        Button(
                            onClick = onRetry,
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Refresh, null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Retry")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeContent(
    isConnectedStatus: Boolean,
    state: HomeUiState.Success,
    onPoolClick: (System.Pool) -> Unit,
    onInstanceConfigClick: () -> Unit = {},
    onSystemInfoClick: () -> Unit = {},
    onNavigateToShareInfo: (ShareType) -> Unit,
    onCreateShare: () -> Unit,
    onNavigateToPerformance: (MetricType) -> Unit,
    onUpdateClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = floatingNavBottomClearance()),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        CascadeItem(index = 0) {
        SystemOverview(
            isConnectedStatus = isConnectedStatus,
            systemInfo = state.systemInfo,
            systemVersionShort = state.systemVersionShort,
            systemUpdateVersions = state.systemUpdateVersions,
            onUpdateClick = onUpdateClick,
            onPerformanceClick = {
                AppDataHolder.cpuData = state.cpuData
                AppDataHolder.memoryData = state.memoryData
                AppDataHolder.temperatureData = state.temperatureData
                AppDataHolder.initialMetricType = MetricType.ALL
                onNavigateToPerformance(MetricType.ALL)
            },
            onInstanceConfigClick = onInstanceConfigClick,
            onSystemInfoClick = onSystemInfoClick
        )
        }

        CascadeItem(index = 1) {
        StorageSection(pools = state.poolDetails, onPoolClick = onPoolClick)
        }

        CascadeItem(index = 2) {
        SmbSharesSection(
            smbShares = state.smbShares,
            onCreateShare = onCreateShare,
            onShareClick = { share -> onNavigateToShareInfo(ShareType.Smb(share)) }
        )
        }

        CascadeItem(index = 3) {
        NfsSharesSection(
            nfsShares = state.nfsShares,
            onCreateShare = onCreateShare,
            onShareClick = { share -> onNavigateToShareInfo(ShareType.Nfs(share)) }
        )
        }
    }
}

@Composable
private fun SystemOverview(
    isConnectedStatus: Boolean,
    systemInfo: System.SystemInfo,
    systemVersionShort: String? = null,
    systemUpdateVersions: List<System.UpdateAvailableVersionsResponse> = emptyList(),
    onUpdateClick: () -> Unit = {},
    onPerformanceClick: () -> Unit = {},
    onInstanceConfigClick: () -> Unit = {},
    onSystemInfoClick: () -> Unit = {}
) {
    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ExpressiveShapeBox(
                shape = MaterialShapes.Cookie4Sided,
                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.size(64.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Dns,
                    contentDescription = null,
                    modifier = Modifier.size(28.dp),
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    systemInfo.hostname,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = buildString {
                        append(systemVersionShort ?: systemInfo.version)
                        append("  \u00b7  Up ")
                        append(systemInfo.uptime.toShortUptime())
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(6.dp))
                ExpressiveStatusText(
                    label = if (isConnectedStatus) "Connected" else "Disconnected",
                    tone = if (isConnectedStatus) StatusTone.POSITIVE else StatusTone.NEGATIVE
                )
            }
        }

        val actions = listOf(
            DashboardAction(
                icon = Icons.Filled.SystemUpdateAlt,
                label = if (systemUpdateVersions.isNotEmpty()) {
                    "Update (${systemUpdateVersions.size})"
                } else {
                    "Updates"
                },
                onClick = onUpdateClick
            ),
            DashboardAction(Icons.Filled.Memory, "Performance", onPerformanceClick),
            DashboardAction(Icons.Filled.Tune, "Instance", onInstanceConfigClick),
            DashboardAction(Icons.Filled.Info, "System", onSystemInfoClick)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            actions.forEach { action ->
                DashboardActionSegment(
                    action = action,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

private data class DashboardAction(
    val icon: ImageVector,
    val label: String,
    val onClick: () -> Unit
)

@Composable
private fun DashboardActionSegment(
    action: DashboardAction,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.92f else 1f,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec<Float>(),
        label = "dashboardActionScale"
    )

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = action.onClick
            )
            .padding(vertical = 10.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = action.icon,
            contentDescription = null,
            modifier = Modifier
                .size(20.dp)
                .scale(scale),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = action.label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

fun String.toShortUptime(): String {
    val lastColonIndex = this.lastIndexOf(':')
    if (lastColonIndex == -1) return this
    val commaIndex = this.indexOf(',')
    return if (commaIndex != -1) {
        val timePartStart = commaIndex + 2
        val dayPart = this.substring(0, timePartStart)
        val shortTimePart = this.substring(timePartStart, lastColonIndex)
        "$dayPart$shortTimePart"
    } else {
        this.substring(0, lastColonIndex)
    }
}

@Composable
private fun DashboardSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    count: Int? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            modifier = Modifier
                .weight(1f)
                .semantics { heading() },
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (count != null) {
            Text(
                text = "$count",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        trailing?.invoke()
    }
}

@Composable
private fun StorageSection(pools: List<System.Pool>, onPoolClick: (System.Pool) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        DashboardSectionHeader(title = "Storage")
        if (pools.isEmpty()) {
            EmptyStorageState()
        } else {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    1.dp,
                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    pools.forEachIndexed { index, pool ->
                        if (index > 0) {
                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                            )
                        }
                        PoolRow(pool = pool, onClick = { onPoolClick(pool) })
                    }
                }
            }
        }
    }
}

@Composable
private fun PoolRow(pool: System.Pool, onClick: () -> Unit) {
    val statusColor = when {
        !pool.healthy -> MaterialTheme.colorScheme.error
        pool.warning -> StatusTone.WARNING.color()
        else -> StatusTone.POSITIVE.color()
    }
    val statusText = when {
        !pool.healthy -> "Error"
        pool.warning -> "Warning"
        else -> "Healthy"
    }

    val size = pool.size
    val allocated = pool.allocated

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                pool.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(statusText, style = MaterialTheme.typography.labelMedium, color = statusColor)
        }

        if (size != null && allocated != null && size > 0) {
            val usedPercentage = (allocated.toFloat() / size.toFloat()).coerceIn(0f, 1f)
            val progressColor = if (usedPercentage > 0.9f) {
                MaterialTheme.colorScheme.error
            } else {
                MaterialTheme.colorScheme.primary
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                LinearProgressIndicator(
                    progress = { usedPercentage },
                    modifier = Modifier
                        .weight(1f)
                        .height(16.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    color = progressColor,
                    trackColor = MaterialTheme.colorScheme.primaryContainer,
                    strokeCap = ProgressIndicatorDefaults.LinearStrokeCap
                )
                Text(
                    text = "${(usedPercentage * 100).toInt()}%",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            Text(
                "Storage details missing",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if ((pool.warning == true) && !pool.status_detail.isNullOrEmpty()) {
            Text(
                pool.status_detail,
                style = MaterialTheme.typography.bodySmall,
                color = StatusTone.WARNING.color()
            )
        }
    }
}

@Composable
private fun EmptyStorageState() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            Icons.Default.Storage,
            null,
            modifier = Modifier.size(40.dp),
            tint = MaterialTheme.colorScheme.outline
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            "No Storage Pools",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            "No storage pools are currently configured.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun SmbSharesSection(
    smbShares: List<Shares.SmbShare>,
    onCreateShare: () -> Unit,
    onShareClick: (Shares.SmbShare) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        DashboardSectionHeader(
            title = "SMB shares",
            count = smbShares.size,
            trailing = {
                ExpressiveIconButton(
                    onClick = onCreateShare,
                    icon = Icons.Default.Add,
                    contentDescription = "Create share"
                )
            }
        )
        if (smbShares.isEmpty()) {
            EmptyShareState("No SMB shares")
        } else {
            ShareListCard {
                smbShares.take(5).forEachIndexed { index, share ->
                    if (index > 0) ShareDivider()
                    SmbShareItem(share = share, onShareClick = onShareClick)
                }
            }
            if (smbShares.size > 5) {
                Text(
                    "+ ${smbShares.size - 5} more...",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ShareListCard(content: @Composable () -> Unit) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 4.dp)) {
            content()
        }
    }
}

@Composable
private fun ShareDivider() {
    HorizontalDivider(
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
    )
}

@Composable
private fun NfsSharesSection(
    nfsShares: List<Shares.NfsShare>,
    onCreateShare: () -> Unit,
    onShareClick: (Shares.NfsShare) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        DashboardSectionHeader(
            title = "NFS shares",
            count = nfsShares.size,
            trailing = {
                ExpressiveIconButton(
                    onClick = onCreateShare,
                    icon = Icons.Default.Add,
                    contentDescription = "Create share"
                )
            }
        )
        if (nfsShares.isEmpty()) {
            EmptyShareState("No NFS shares")
        } else {
            ShareListCard {
                nfsShares.take(5).forEachIndexed { index, share ->
                    if (index > 0) ShareDivider()
                    NfsShareItem(share = share, onShareClick = onShareClick)
                }
            }
            if (nfsShares.size > 5) {
                Text(
                    "+ ${nfsShares.size - 5} more...",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun EmptyShareState(text: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            Icons.Default.FolderShared,
            null,
            modifier = Modifier.size(32.dp),
            tint = MaterialTheme.colorScheme.outline
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SmbShareItem(share: Shares.SmbShare, onShareClick: (Shares.SmbShare) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .clickable { onShareClick(share) }
            .padding(vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                share.name.orEmpty().ifBlank { share.path },
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                share.path,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            if (share.enabled) "Active" else "Off",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun NfsShareItem(share: Shares.NfsShare, onShareClick: (Shares.NfsShare) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .clickable { onShareClick(share) }
            .padding(vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                share.path.substringAfterLast('/').ifEmpty { share.path },
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                share.path,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            if (share.enabled) "Active" else "Off",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun ShutdownDialog(onShutdown: (String) -> Unit, onRestart: (String) -> Unit, onDismiss: () -> Unit) {
    var shutdownReason by remember { mutableStateOf("User requested shutdown") }
    var selectedAction by remember { mutableStateOf(PowerAction.RESTART) }

    val configuration = androidx.compose.ui.platform.LocalConfiguration.current
    val screenHeightDp = configuration.screenHeightDp
    val screenWidthDp = configuration.screenWidthDp
    val isCompactHeight = screenHeightDp < 600
    val isCompactWidth = screenWidthDp < 360

    val outerHorizontalPadding = if (isCompactWidth) 12.dp else 20.dp
    val contentPadding = if (isCompactHeight) 18.dp else 24.dp
    val maxDialogHeightFraction = if (isCompactHeight) 0.92f else 0.85f

    val containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
    val actionAccent = if (selectedAction == PowerAction.RESTART) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.error
    }
    val animatedAccent by animateColorAsState(
        targetValue = actionAccent,
        animationSpec = tween(250),
        label = "powerActionAccent"
    )

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = outerHorizontalPadding)
                .heightIn(max = (screenHeightDp * maxDialogHeightFraction).dp)
                .border(
                    width = 1.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.02f)
                        )
                    ),
                    shape = RoundedCornerShape(28.dp)
                ),
            shape = RoundedCornerShape(28.dp),
            color = containerColor,
            tonalElevation = 6.dp,
            shadowElevation = 12.dp
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(contentPadding)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(if (isCompactHeight) 52.dp else 60.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        animatedAccent.copy(alpha = 0.22f),
                                        animatedAccent.copy(alpha = 0.10f)
                                    )
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.PowerSettingsNew, null,
                            modifier = Modifier.size(if (isCompactHeight) 26.dp else 30.dp),
                            tint = animatedAccent
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    Text(
                        "Power Control",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Choose how you'd like to power this system",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(if (isCompactHeight) 16.dp else 24.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    PowerActionSegment(
                        modifier = Modifier.weight(1f),
                        label = "Restart",
                        icon = Icons.Default.RestartAlt,
                        selected = selectedAction == PowerAction.RESTART,
                        accent = MaterialTheme.colorScheme.primary,
                        onClick = { selectedAction = PowerAction.RESTART }
                    )
                    PowerActionSegment(
                        modifier = Modifier.weight(1f),
                        label = "Shutdown",
                        icon = Icons.Default.PowerSettingsNew,
                        selected = selectedAction == PowerAction.SHUTDOWN,
                        accent = MaterialTheme.colorScheme.error,
                        onClick = { selectedAction = PowerAction.SHUTDOWN }
                    )
                }

                Spacer(modifier = Modifier.height(if (isCompactHeight) 14.dp else 20.dp))

                if (selectedAction == PowerAction.SHUTDOWN) {
                    OutlinedTextField(
                        value = shutdownReason,
                        onValueChange = { shutdownReason = it },
                        label = { Text("Shutdown reason") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        maxLines = 2,
                        singleLine = false,
                        colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = animatedAccent,
                            focusedLabelColor = animatedAccent,
                            cursorColor = animatedAccent
                        )
                    )
                    Spacer(modifier = Modifier.height(if (isCompactHeight) 14.dp else 20.dp))
                } else {
                    Surface(
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.Info, null,
                                modifier = Modifier.size(18.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                "Services will briefly go offline while the system restarts.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(if (isCompactHeight) 14.dp else 20.dp))
                }

                Button(
                    onClick = {
                        if (selectedAction == PowerAction.RESTART) onRestart("")
                        else onShutdown(shutdownReason)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(if (isCompactHeight) 48.dp else 54.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = animatedAccent,
                        contentColor = MaterialTheme.colorScheme.surface
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(
                        if (selectedAction == PowerAction.RESTART) Icons.Default.RestartAlt else Icons.Default.PowerSettingsNew,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        if (selectedAction == PowerAction.RESTART) "Restart System" else "Shutdown System"
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(if (isCompactHeight) 40.dp else 44.dp)
                ) {
                    Text(
                        "Cancel",
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

private enum class PowerAction { RESTART, SHUTDOWN }

@Composable
private fun PowerActionSegment(
    modifier: Modifier = Modifier,
    label: String,
    icon: ImageVector,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit
) {
    val backgroundColor by animateColorAsState(
        targetValue = if (selected) accent.copy(alpha = 0.16f) else Color.Transparent,
        animationSpec = tween(200),
        label = "segmentBg"
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = tween(200),
        label = "segmentContent"
    )

    Surface(
        onClick = onClick,
        color = backgroundColor,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(vertical = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                icon, null,
                modifier = Modifier.size(18.dp),
                tint = contentColor
            )
            Spacer(Modifier.width(6.dp))
            Text(
                label,
                style = MaterialTheme.typography.labelLarge,
                color = contentColor,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            )
        }
    }
}

@Composable
private fun PillChip(
    onClick: () -> Unit,
    icon: ImageVector,
    label: String
) {
    Surface(
        onClick = onClick,
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
