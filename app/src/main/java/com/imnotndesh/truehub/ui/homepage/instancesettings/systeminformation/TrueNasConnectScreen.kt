package com.imnotndesh.truehub.ui.homepage.instancesettings.systeminformation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Link
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import com.imnotndesh.truehub.ui.components.expressive.FormActionToolbar
import com.imnotndesh.truehub.ui.components.expressive.InfoRow

@Composable
fun TrueNasConnectScreen(
    manager: TrueNASApiManager,
    onNavigateBack: () -> Unit = {}
) {
    val vm: TrueNasConnectViewModel = hiltViewModel()
    val uiState by vm.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var enabled by remember { mutableStateOf(false) }
    var enabledBaseline by remember { mutableStateOf(false) }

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

    val hasChanges = enabled != enabledBaseline

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { _ ->
        CollapsingScreen(
            title = "TrueNAS Connect",
            subtitle = "Cloud connection and registration",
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
                        onUndo = { enabled = enabledBaseline },
                        onSave = {
                            vm.updateConfig(System.TNConnectUpdateArgs(enabled = enabled))
                        },
                        undoEnabled = hasChanges,
                        saveEnabled = hasChanges,
                        isSaving = uiState.isActing,
                        cancelDescription = "Discard changes",
                        saveDescription = "Save connection changes"
                    )
                }
            },
            content = {
                if (uiState.isLoading && uiState.config == null) {
                    Column(Modifier.fillMaxWidth().height(320.dp)) {
                        LoadingScreen("Loading TrueNAS Connect...")
                    }
                } else {
                    TrueNasConnectContent(
                        uiState = uiState,
                        enabled = enabled,
                        onToggleEnabled = { enabled = it },
                        onGenerateClaimToken = { vm.generateClaimToken() },
                        onLoadRegistrationUri = { vm.loadRegistrationUri() }
                    )
                }
            }
        )
    }
}

@Composable
private fun TrueNasConnectContent(
    uiState: TrueNasConnectUiState,
    enabled: Boolean,
    onToggleEnabled: (Boolean) -> Unit,
    onGenerateClaimToken: () -> Unit,
    onLoadRegistrationUri: () -> Unit,
) {
    val config = uiState.config
    if (config != null) {
        CascadeItem(index = 0) {
            ExpressiveSection(title = "Status", icon = Icons.Default.Link) {
                ExpressiveInfoCard {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .toggleable(
                                value = enabled,
                                role = Role.Switch,
                                onValueChange = onToggleEnabled
                            ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                if (config.enabled) "Enabled" else "Disabled",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                config.status,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Switch(checked = enabled, onCheckedChange = null)
                    }
                }
            }
        }

        CascadeItem(index = 1) {
            ExpressiveSection(title = "Connection", icon = Icons.Default.Link) {
                ExpressiveInfoCard {
                    InfoRow("Status", config.status)
                    ExpressiveDivider()
                    InfoRow("Account Base URL", config.accountServiceBaseUrl!!)
                    ExpressiveDivider()
                    InfoRow("TNC Base URL", config.tncBaseUrl!!)
                    ExpressiveDivider()
                    InfoRow("Heartbeat URL", config.heartbeatUrl!!)
                }
            }
        }

        if (config.interfaces.isNotEmpty()) {
            CascadeItem(index = 2) {
                ExpressiveSection(title = "Interfaces", icon = Icons.Default.Dns) {
                    ExpressiveInfoCard {
                        InfoRow("Use All Interfaces", if (config.useAllInterfaces!!) "Yes" else "No")
                        ExpressiveDivider()
                        InfoRow("Interfaces", config.interfaces.joinToString(", "))
                        if (config.interfacesIps.isNotEmpty()) {
                            ExpressiveDivider()
                            InfoRow("Interface IPs", config.interfacesIps.joinToString(", "))
                        }
                    }
                }
            }
        }

        CascadeItem(index = 3) {
            ExpressiveSection(title = "Registration", icon = Icons.Default.Key) {
                ExpressiveInfoCard {
                    Text(
                        "Generate a claim token, then fetch the registration URI to claim this system.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = onGenerateClaimToken,
                            enabled = !uiState.isActing,
                            modifier = Modifier.weight(1f).height(52.dp),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Icon(Icons.Default.Key, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Generate Claim", fontWeight = FontWeight.SemiBold)
                        }
                        OutlinedButton(
                            onClick = onLoadRegistrationUri,
                            enabled = !uiState.isActing,
                            modifier = Modifier.weight(1f).height(52.dp),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Icon(Icons.Default.Link, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Registration", fontWeight = FontWeight.SemiBold)
                        }
                    }
                    uiState.claimToken?.let {
                        Spacer(Modifier.height(16.dp))
                        InfoRow("Claim Token", it)
                    }
                    uiState.registrationUri?.let {
                        Spacer(Modifier.height(8.dp))
                        InfoRow("Registration URI", it)
                    }
                }
            }
        }
    }
}
