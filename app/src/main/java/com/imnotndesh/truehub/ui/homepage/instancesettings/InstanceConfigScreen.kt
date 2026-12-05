package com.imnotndesh.truehub.ui.homepage.instancesettings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.DeveloperBoard
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.imnotndesh.truehub.data.api.TrueNASApiManager
import com.imnotndesh.truehub.ui.components.CascadeItem
import com.imnotndesh.truehub.ui.components.CollapsingScreen
import com.imnotndesh.truehub.ui.components.expressive.ExpressiveInfoCard
import com.imnotndesh.truehub.ui.components.expressive.ExpressiveSection

@Composable
fun InstanceConfigScreen(
    manager: TrueNASApiManager?,
    onNavigateBack: () -> Unit = {},
    onNavigateToGeneralSettings: () -> Unit = {},
    onNavigateToAdvancedSettings: () -> Unit = {},
    onNavigateToUsers: () -> Unit = {},
    onNavigateToBoot: () -> Unit = {},
    onNavigateToServices: () -> Unit = {},
    onNavigateToAlertSettings: () -> Unit = {},
    onNavigateToApiKeys: () -> Unit = {},
    onNavigateToGeneralSystemSettings: () -> Unit = {},
    onNavigateToAuditConfig: () -> Unit = {},
    onNavigateToAuditLogs: () -> Unit = {},
    onNavigateToNetwork: () -> Unit = {},
    onNavigateToSystemInformation: () -> Unit = {},
    onNavigateToCloudSync: () -> Unit = {},
    onNavigateToTrueNasConnect: () -> Unit = {},
    onNavigateToTrueCommand: () -> Unit = {},
    onNavigateToAppImageManagement: () -> Unit = {},
    onNavigateToGlobalVirtSettings: () -> Unit = {},

) {
    CollapsingScreen(
        title = "Configuration",
        subtitle = "Current TrueNAS instance Settings",
        onBack = onNavigateBack,
        floatingNavBar = true,
        content = {
            CascadeItem(index = 0) {
                InstanceConfigSection(
                    title = "Core configuration",
                    icon = Icons.Default.Tune,
                    items = listOf(
                        InstanceConfigItem(
                            icon = Icons.Default.Tune,
                            name = "General settings",
                            description = "Hostname, timezone, and base options",
                            onClick = onNavigateToGeneralSystemSettings
                        ),
                        InstanceConfigItem(
                            icon = Icons.Default.Bolt,
                            name = "Advanced settings",
                            description = "Sysctl, tunables, and developer options",
                            onClick = onNavigateToAdvancedSettings
                        ),
                        InstanceConfigItem(
                            icon = Icons.Default.Wifi,
                            name = "Network",
                            description = "Interfaces, routes, DNS, and configuration",
                            onClick = onNavigateToNetwork
                        ),
                        InstanceConfigItem(
                            icon = Icons.Default.PowerSettingsNew,
                            name = "Boot",
                            description = "Boot environments and boot pool",
                            onClick = onNavigateToBoot
                        ),
                        InstanceConfigItem(
                            icon = Icons.Default.Dns,
                            name = "Services",
                            description = "Manage and configure running services",
                            onClick = onNavigateToServices
                        ),
                        InstanceConfigItem(
                            icon = Icons.Default.People,
                            name = "Users",
                            description = "Manage local user accounts",
                            onClick = onNavigateToUsers
                        ),
                        InstanceConfigItem(
                            icon = Icons.Default.Key,
                            name = "API Keys",
                            description = "Manage API key access",
                            onClick = onNavigateToApiKeys
                        ),
                    )
                )
            }

            CascadeItem(index = 1) {
                InstanceConfigSection(
                    title = "App Management",
                    icon = Icons.Default.Apps,
                    items = listOf(
                        InstanceConfigItem(
                            icon = Icons.Default.Image,
                            name = "App Image Management",
                            description = "View, pull, and delete Docker images",
                            onClick = onNavigateToAppImageManagement
                        )
                    )
                )
            }

            CascadeItem(index = 2) {
                InstanceConfigSection(
                    title = "Virtualization",
                    icon = Icons.Default.DeveloperBoard,
                    items = listOf(
                        InstanceConfigItem(
                            icon = Icons.Default.DeveloperBoard,
                            name = "Global Virt settings",
                            description = "Default pool, storage pools and network bridge",
                            onClick = onNavigateToGlobalVirtSettings
                        )
                    )
                )
            }

            CascadeItem(index = 3) {
                InstanceConfigSection(
                    title = "Monitoring & compliance",
                    icon = Icons.Default.NotificationsActive,
                    items = listOf(
                        InstanceConfigItem(
                            icon = Icons.Default.NotificationsActive,
                            name = "Alert settings",
                            description = "Notification levels and delivery",
                            onClick = onNavigateToAlertSettings
                        ),
                        InstanceConfigItem(
                            icon = Icons.Default.FactCheck,
                            name = "Audit config",
                            description = "Audit logging and retention settings",
                            onClick = onNavigateToAuditConfig
                        ),
                        InstanceConfigItem(
                            icon = Icons.Default.FactCheck,
                            name = "Audit logs",
                            description = "View and export audit entries",
                            onClick = onNavigateToAuditLogs
                        )
                    )
                )
            }

            CascadeItem(index = 4) {
                InstanceConfigSection(
                    title = "System information",
                    icon = Icons.Default.Info,
                    items = listOf(
                        InstanceConfigItem(
                            icon = Icons.Default.Cloud,
                            name = "TrueNAS Connect",
                            description = "Configure the TrueNAS cloud connection",
                            onClick = onNavigateToTrueNasConnect
                        ),
                        InstanceConfigItem(
                            icon = Icons.Default.Insights,
                            name = "TrueCommand",
                            description = "Centralized instance management",
                            onClick = onNavigateToTrueCommand
                        ),
                        InstanceConfigItem(
                            icon = Icons.Default.Info,
                            name = "System information",
                            description = "Version, identifiers, state and features",
                            onClick = onNavigateToSystemInformation
                        ),
                        InstanceConfigItem(
                            icon = Icons.Default.Cloud,
                            name = "Cloud Sync",
                            description = "Backup and sync tasks to cloud providers",
                            onClick = onNavigateToCloudSync
                        )
                    )
                )
            }
        }
    )
}

@Composable
private fun InstanceConfigSection(
    title: String,
    icon: ImageVector,
    items: List<InstanceConfigItem>
) {
    ExpressiveSection(title = title, icon = icon) {
        ExpressiveInfoCard {
            items.forEachIndexed { index, item ->
                InstanceConfigRow(item)
                if (index < items.lastIndex) {
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 12.dp),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                    )
                }
            }
        }
    }
}

@Composable
private fun InstanceConfigRow(item: InstanceConfigItem) {
    val showSwitch = item.onToggle != null && item.isChecked != null

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = !item.isLoading && !showSwitch) { item.onClick() }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (item.isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                strokeWidth = 2.dp,
                color = MaterialTheme.colorScheme.primary
            )
        } else {
            Icon(
                imageVector = item.icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp)
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.name,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = if (item.isLoading) "Processing..." else item.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (!item.isLoading) {
            if (showSwitch) {
                Switch(
                    checked = item.isChecked == true,
                    onCheckedChange = item.onToggle,
                    modifier = Modifier.clickable(enabled = false) { }
                )
            } else {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

data class InstanceConfigItem(
    val icon: ImageVector,
    val name: String,
    val description: String,
    val onClick: () -> Unit,
    val isLoading: Boolean = false,
    val onToggle: ((Boolean) -> Unit)? = null,
    val isChecked: Boolean? = null
)
