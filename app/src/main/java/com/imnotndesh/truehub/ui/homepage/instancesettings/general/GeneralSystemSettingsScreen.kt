package com.imnotndesh.truehub.ui.homepage.instancesettings.general

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SettingsEthernet
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.imnotndesh.truehub.data.api.TrueNASApiManager
import com.imnotndesh.truehub.ui.components.CascadeItem
import com.imnotndesh.truehub.ui.components.CollapsingScreen
import com.imnotndesh.truehub.ui.components.ErrorState
import com.imnotndesh.truehub.ui.components.ExpressiveFAB
import com.imnotndesh.truehub.ui.components.LoadingScreen

@Composable
fun GeneralSystemSettingsScreen(
    manager: TrueNASApiManager,
    onNavigateBack: () -> Unit = {},
    onNavigateToEdit: () -> Unit = {}
) {
    val vm: GeneralSystemSettingsViewModel = hiltViewModel()
    val uiState by vm.uiState.collectAsState()

    LaunchedEffect(Unit) { vm.loadAll() }

    Box(modifier = Modifier.fillMaxSize()) {
        CollapsingScreen(
            title = "General Settings",
            subtitle = "System general configuration",
            onBack = onNavigateBack,
            error = uiState.error,
            onDismissError = { vm.clearError() },
            onRefresh = { vm.refresh() },
            refreshing = uiState.isRefreshing,
            modifier = Modifier.fillMaxSize(),
            content = {
                when {
                    uiState.isLoading -> {
                        Column(Modifier.fillMaxWidth().height(320.dp)) {
                            LoadingScreen("Loading system settings...")
                        }
                    }
                    uiState.error != null && uiState.config == null ->
                        ErrorState(uiState.error!!, onRetry = { vm.refresh() })
                    uiState.config != null -> {
                        val config = uiState.config!!

                        uiState.checkinWaiting?.let { seconds ->
                            CascadeItem(index = 0) {
                            ExpressiveSection(title = "Rollback Pending", icon = Icons.Default.Timer) {
                                RollbackWaitingContent(seconds = seconds, onCheckIn = { vm.doCheckin() })
                            }
                            }
                        }

                        CascadeItem(index = 1) {
                        ExpressiveSection(title = "Web Interface", icon = Icons.Default.Visibility) {
                            InfoRow(label = "HTTP Port", value = config.uiPort.toString())
                            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                            InfoRow(label = "HTTPS Port", value = config.uiHttpsPort.toString())
                            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                            InfoRow(label = "HTTPS Redirect", value = if (config.uiHttpsRedirect == true) "Enabled" else "Disabled")
                            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                            InfoRow(label = "HTTPS Protocols", value = config.uiHttpsProtocols?.joinToString(", ").orEmpty().ifEmpty { "Default" })
                            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                            InfoRow(label = "Console Messages", value = if (config.uiConsoleMsg == true) "Enabled" else "Disabled")
                            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                            InfoRow(label = "X-Frame-Options", value = config.uiXFrameOptions ?: "SAMEORIGIN")
                        }
                        }

                        CascadeItem(index = 2) {
                        ExpressiveSection(title = "Network Addresses", icon = Icons.Default.SettingsEthernet) {
                            InfoRow(label = "IPv4 Addresses", value = config.uiAddress?.joinToString(", ").orEmpty().ifEmpty { "All (0.0.0.0)" })
                            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                            InfoRow(label = "IPv6 Addresses", value = config.uiV6Address?.joinToString(", ").orEmpty().ifEmpty { "All (::)" })
                            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                            InfoRow(label = "Allow List", value = config.uiAllowlist?.joinToString(", ").orEmpty().ifEmpty { "None" })
                        }
                        }

                        uiState.localUrl?.let { url ->
                            CascadeItem(index = 3) {
                            ExpressiveSection(title = "Local URL", icon = Icons.Default.Link) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Public,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = url,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            }
                        }

                        CascadeItem(index = 4) {
                        ExpressiveSection(title = "Localization", icon = Icons.Default.Language) {
                            InfoRow(label = "Timezone", value = config.timezone.orEmpty().ifEmpty { "Not Configured" })
                            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                            InfoRow(label = "Keyboard Map", value = config.kbdMap.orEmpty().ifEmpty { "Not Configured" })
                        }
                        }

                        CascadeItem(index = 5) {
                        ExpressiveSection(title = "Other", icon = Icons.Default.Security) {
                            InfoRow(label = "Wizard Shown", value = if (config.wizardShown == true) "Yes" else "No")
                            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                            InfoRow(label = "DS Auth", value = if (config.dsAuth == true) "Enabled" else "Disabled")
                            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                            InfoRow(label = "Usage Collection", value = if (config.usageCollectionIsSet == true) "Configured" else "Not configured")
                        }
                        }
                    }
                }
            }
        )
        ExpressiveFAB(
            onClick = onNavigateToEdit,
            visible = true,
            initiallyExpanded = true,
            expandedDurationMillis = 2500,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(16.dp)
        )
    }
}

@Composable
private fun RollbackWaitingContent(seconds: Int, onCheckIn: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Automatic rollback in ${seconds}s. Check in to confirm these changes.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error,
            textAlign = TextAlign.Center
        )
        Button(
            onClick = onCheckIn,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.error,
                contentColor = MaterialTheme.colorScheme.onError
            ),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        ) {
            Icon(Icons.Default.CheckCircle, null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Check In")
        }
    }
}

@Composable
internal fun ExpressiveSection(
    title: String,
    icon: ImageVector,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth().padding(top = 12.dp)) {
        Text(
            text = title,
            modifier = Modifier.padding(bottom = 4.dp),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Column(content = content)
    }
}

@Composable
internal fun ExpressiveInfoCard(content: @Composable ColumnScope.() -> Unit) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            content()
        }
    }
}

@Composable
internal fun InfoRow(label: String, value: String) {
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
            textAlign = TextAlign.End,
            modifier = Modifier.weight(0.6f)
        )
    }
}
