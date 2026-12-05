package com.imnotndesh.truehub.ui.homepage.details
import com.imnotndesh.truehub.ui.components.expressive.ExpressiveBadge
import com.imnotndesh.truehub.ui.components.expressive.DetailHeroCard

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.imnotndesh.truehub.R.drawable.ic_drive
import com.imnotndesh.truehub.data.api.TrueNASApiManager
import com.imnotndesh.truehub.data.models.System
import com.imnotndesh.truehub.ui.components.CascadeItem
import com.imnotndesh.truehub.ui.components.CollapsingScreen

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun DiskInfoScreen(
    disks: List<System.DiskDetails>,
    manager: TrueNASApiManager,
    onNavigateBack: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val currentDisk = disks[selectedTab]

    CollapsingScreen(
        title = "Disks",
        subtitle = currentDisk.model ?: currentDisk.name,
        onBack = onNavigateBack,
        lazyContent = {
            if (disks.size > 1) {
                item(key = "disk-selector") {
                    CascadeItem(index = 0) {
                    DiskSelectorRow(
                        disks = disks,
                        selectedIndex = selectedTab,
                        onDiskSelected = { selectedTab = it },
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                    }
                }
            }

            item(key = "disk-hero") {
                CascadeItem(index = 1) {
                Box(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    DiskHeroCard(disk = currentDisk)
                }
                }
            }

            item(key = "disk-health") {
                CascadeItem(index = 2) {
                Box(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    DiskHealthBanner(disk = currentDisk)
                }
                }
            }

            item(key = "disk-basic") {
                CascadeItem(index = 3) {
                Box(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    DiskInfoSection(title = "Basic Information", icon = Icons.Default.Info) {
                        ExpressiveInfoGrid(
                            items = listOf(
                                "Name" to currentDisk.name,
                                "Model" to (currentDisk.model ?: "Generic"),
                                "Serial" to currentDisk.serial,
                                "Bus" to currentDisk.bus,
                                "Size" to "${currentDisk.size / (1024 * 1024 * 1024)} GB",
                                "Type" to currentDisk.type
                            )
                        )
                    }
                }
                }
            }

            item(key = "disk-status") {
                CascadeItem(index = 4) {
                Box(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    DiskInfoSection(title = "Status & Health", icon = Icons.Default.HealthAndSafety) {
                        SmartStatusCard(disk = currentDisk)
                        currentDisk.supports_smart?.let {
                            Spacer(modifier = Modifier.height(8.dp))
                            DiskInfoRow("Supports SMART", it.toString())
                        }
                        if (!currentDisk.smartoptions.isNullOrEmpty()) {
                            DiskInfoRow("SMART Options", currentDisk.smartoptions)
                        }
                    }
                }
                }
            }

            item(key = "disk-power") {
                CascadeItem(index = 5) {
                Box(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    DiskInfoSection(title = "Power Management", icon = Icons.Default.Bolt) {
                        PowerManagementCard(disk = currentDisk)
                    }
                }
                }
            }

            currentDisk.pool?.let { pool ->
                item(key = "disk-pool") {
                    CascadeItem(index = 6) {
                    Box(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                        DiskInfoSection(title = "Pool Association", icon = Icons.Default.Storage) {
                            DiskPoolCard(poolName = pool, zfsGuid = currentDisk.zfs_guid)
                        }
                    }
                    }
                }
            }

            item(key = "disk-technical") {
                CascadeItem(index = 7) {
                Box(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    DiskInfoSection(title = "Technical Details", icon = Icons.Default.Settings) {
                        DiskTechnicalCard(disk = currentDisk)
                    }
                }
                }
            }

            item(key = "disk-footer") { Spacer(modifier = Modifier.height(24.dp)) }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DiskSelectorRow(
    disks: List<System.DiskDetails>,
    selectedIndex: Int,
    onDiskSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    androidx.compose.foundation.lazy.LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(disks.size) { index ->
            val disk = disks[index]
            val isSelected = selectedIndex == index
            val animColor by animateColorAsState(
                targetValue = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                label = "chipColor"
            )
            FilterChip(
                selected = isSelected,
                onClick = { onDiskSelected(index) },
                label = {
                    Text(
                        text = disk.name,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                leadingIcon = if (isSelected) {
                    {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            modifier = Modifier.size(FilterChipDefaults.IconSize)
                        )
                    }
                } else null,
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = animColor,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                    selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = isSelected,
                    borderColor = if (isSelected) Color.Transparent else MaterialTheme.colorScheme.outline
                ),
                shape = RoundedCornerShape(12.dp)
            )
        }
    }
}

@Composable
private fun DiskHeroCard(disk: System.DiskDetails) {
    DetailHeroCard(
        title = disk.model ?: "Generic Drive",
        leading = {
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.size(52.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        painter = painterResource(id = ic_drive),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        badge = {
            ExpressiveBadge(
                label = listOf(disk.type, "${disk.size / (1024 * 1024 * 1024)} GB", disk.bus).joinToString(" · ")
            )
        }
    )
}

@Composable
private fun DiskHealthBanner(disk: System.DiskDetails) {
    val smartEnabled = disk.togglesmart != false
    val contentColor by animateColorAsState(
        targetValue = if (smartEnabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.error,
        animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
        label = "bannerContent"
    )

    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = if (smartEnabled) Icons.Default.Check else Icons.Default.Warning,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "SMART Monitoring",
                    style = MaterialTheme.typography.titleSmall,
                    color = contentColor
                )
            }
            Text(
                text = if (smartEnabled) "Enabled" else "Disabled",
                style = MaterialTheme.typography.labelMedium,
                color = contentColor
            )
        }
    }
}

@Composable
private fun SmartStatusCard(disk: System.DiskDetails) {
    val isEnabled = disk.togglesmart ?: true
    val isUnknown = disk.togglesmart == null

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Default.HealthAndSafety,
                contentDescription = null,
                modifier = Modifier.size(24.dp),
                tint = if (!isUnknown && !isEnabled) MaterialTheme.colorScheme.error
                else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "SMART Monitoring",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = when {
                        isUnknown -> "Status unavailable"
                        isEnabled -> "Active and monitoring"
                        else -> "Disabled — consider enabling"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = if (isUnknown) "Unknown" else if (isEnabled) "ON" else "OFF",
                style = MaterialTheme.typography.labelMedium,
                color = if (!isUnknown && !isEnabled) MaterialTheme.colorScheme.error
                else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun PowerManagementCard(disk: System.DiskDetails) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        PowerManagementRow(
                icon = Icons.Default.Bolt,
                label = "Transfer Mode",
                value = disk.transfermode
            )
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 8.dp),
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
            )
            PowerManagementRow(
                icon = Icons.Default.Settings,
                label = "Standby Mode",
                value = disk.hddstandby
            )
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 8.dp),
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
            )
            PowerManagementRow(
                icon = Icons.Default.Memory,
                label = "APM Level",
                value = disk.advpowermgmt
            )
    }
}

@Composable
private fun PowerManagementRow(
    icon: ImageVector,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.End
        )
    }
}

@Composable
private fun ExpressiveInfoGrid(items: List<Pair<String, String>>) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
    ) {
        items.forEachIndexed { index, (label, value) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.End,
                    modifier = Modifier.weight(1f)
                )
            }
            if (index < items.lastIndex) {
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 4.dp),
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                )
            }
        }
    }
}

@Composable
private fun DiskInfoSection(
    title: String,
    icon: ImageVector,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = title,
                modifier = Modifier.semantics { heading() },
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Column(content = content)
    }
}

@Composable
private fun DiskInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun DiskPoolCard(poolName: String, zfsGuid: String?) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = Icons.Default.Storage,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(24.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = poolName,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            zfsGuid?.let {
                Text(
                    text = "ZFS GUID: $it",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun DiskTechnicalCard(disk: System.DiskDetails) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            TechnicalDetailRow("Bus Interface", disk.bus)
            TechnicalDetailRow("Disk Type", disk.type)
            TechnicalDetailRow("Transfer Mode", disk.transfermode)
        }
    }
}

@Composable
private fun TechnicalDetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}