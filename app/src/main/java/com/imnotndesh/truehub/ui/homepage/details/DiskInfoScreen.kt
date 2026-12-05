package com.imnotndesh.truehub.ui.homepage.details

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.imnotndesh.truehub.data.api.TrueNASApiManager
import com.imnotndesh.truehub.data.models.System
import com.imnotndesh.truehub.ui.components.CascadeItem
import com.imnotndesh.truehub.ui.components.CollapsingScreen
import com.imnotndesh.truehub.ui.components.expressive.ExpressiveDivider
import com.imnotndesh.truehub.ui.components.expressive.ExpressiveInfoCard
import com.imnotndesh.truehub.ui.components.expressive.ExpressiveSection
import com.imnotndesh.truehub.ui.components.expressive.InfoRow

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
                    CascadeItem(
                        index = 0,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp)
                    ) {
                        DiskSelectorRow(
                            disks = disks,
                            selectedIndex = selectedTab,
                            onDiskSelected = { selectedTab = it }
                        )
                    }
                }
            }

            item(key = "disk-basic") {
                DiskSection(index = 1) {
                    ExpressiveSection(title = "Basic Information", icon = Icons.Default.Info) {
                        ExpressiveInfoCard {
                            InfoRow("Name", currentDisk.name)
                            ExpressiveDivider()
                            InfoRow("Model", currentDisk.model ?: "Generic")
                            ExpressiveDivider()
                            InfoRow("Serial", currentDisk.serial)
                            ExpressiveDivider()
                            InfoRow("Size", "${currentDisk.size / (1024 * 1024 * 1024)} GB")
                        }
                    }
                }
            }

            item(key = "disk-status") {
                DiskSection(index = 2) {
                    ExpressiveSection(title = "Status & Health", icon = Icons.Default.HealthAndSafety) {
                        ExpressiveInfoCard {
                            SmartStatusRow(disk = currentDisk)
                            currentDisk.supports_smart?.let {
                                ExpressiveDivider()
                                InfoRow("Supports SMART", it.toString())
                            }
                            if (!currentDisk.smartoptions.isNullOrEmpty()) {
                                ExpressiveDivider()
                                InfoRow("SMART Options", currentDisk.smartoptions)
                            }
                        }
                    }
                }
            }

            item(key = "disk-technical") {
                DiskSection(index = 3) {
                    ExpressiveSection(title = "Technical Details", icon = Icons.Default.Settings) {
                        ExpressiveInfoCard {
                            InfoRow("Bus", currentDisk.bus)
                            ExpressiveDivider()
                            InfoRow("Type", currentDisk.type)
                            ExpressiveDivider()
                            InfoRow("Transfer Mode", currentDisk.transfermode)
                        }
                    }
                }
            }

            item(key = "disk-power") {
                DiskSection(index = 4) {
                    ExpressiveSection(title = "Power Management", icon = Icons.Default.Bolt) {
                        ExpressiveInfoCard {
                            InfoRow("Standby Mode", currentDisk.hddstandby)
                            ExpressiveDivider()
                            InfoRow("APM Level", currentDisk.advpowermgmt)
                        }
                    }
                }
            }

            currentDisk.pool?.let { pool ->
                item(key = "disk-pool") {
                    DiskSection(index = 5) {
                        ExpressiveSection(title = "Pool Association", icon = Icons.Default.Storage) {
                            ExpressiveInfoCard {
                                PoolHeader(poolName = pool)
                                currentDisk.zfs_guid?.let {
                                    ExpressiveDivider()
                                    InfoRow("ZFS GUID", it)
                                }
                            }
                        }
                    }
                }
            }

            item(key = "disk-footer") { Spacer(modifier = Modifier.height(24.dp)) }
        }
    )
}

@Composable
private fun DiskSection(
    index: Int,
    content: @Composable ColumnScope.() -> Unit
) {
    CascadeItem(
        index = index,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(vertical = 5.dp),
        content = content
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DiskSelectorRow(
    disks: List<System.DiskDetails>,
    selectedIndex: Int,
    onDiskSelected: (Int) -> Unit
) {
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(disks.size) { index ->
            val disk = disks[index]
            val isSelected = selectedIndex == index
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
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = isSelected,
                    borderColor = if (isSelected) Color.Transparent else MaterialTheme.colorScheme.outline
                ),
                shape = MaterialTheme.shapes.medium
            )
        }
    }
}

@Composable
private fun SmartStatusRow(disk: System.DiskDetails) {
    val isEnabled = disk.togglesmart ?: true
    val isUnknown = disk.togglesmart == null
    val statusColor = when {
        isUnknown -> MaterialTheme.colorScheme.onSurfaceVariant
        isEnabled -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.error
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = if (isUnknown || isEnabled) Icons.Default.Check else Icons.Default.Warning,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
            tint = statusColor
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "SMART Monitoring",
                style = MaterialTheme.typography.titleSmall,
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
            text = when {
                isUnknown -> "Unknown"
                isEnabled -> "ON"
                else -> "OFF"
            },
            style = MaterialTheme.typography.labelMedium,
            color = statusColor
        )
    }
}

@Composable
private fun PoolHeader(poolName: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = Icons.Default.Storage,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = poolName,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
