package com.imnotndesh.truehub.ui.homepage.instancesettings.network

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Router
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.imnotndesh.truehub.data.api.TrueNASApiManager
import com.imnotndesh.truehub.data.models.System
import com.imnotndesh.truehub.ui.components.CascadeItem
import com.imnotndesh.truehub.ui.components.CollapsingScreen
import com.imnotndesh.truehub.ui.components.LoadingScreen
import com.imnotndesh.truehub.ui.components.expressive.ExpressiveInfoCard
import com.imnotndesh.truehub.ui.components.expressive.ExpressiveSection
import com.imnotndesh.truehub.ui.components.expressive.FormActionToolbar

private data class NetworkFormValues(
    val hostname: String,
    val domain: String,
    val ipv4Gateway: String,
    val ipv6Gateway: String,
    val nameserver1: String,
    val nameserver2: String,
    val nameserver3: String,
    val httpProxy: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NetworkEditScreen(
    manager: TrueNASApiManager,
    onNavigateBack: () -> Unit = {}
) {
    val vm: NetworkConfigViewModel = hiltViewModel()
    val uiState by vm.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) { vm.loadAll() }

    LaunchedEffect(uiState.saveSuccess) {
        if (uiState.saveSuccess) {
            snackbarHostState.showSnackbar("Network configuration saved")
            onNavigateBack()
        }
    }

    LaunchedEffect(uiState.error) {
        uiState.error?.let {
            snackbarHostState.showSnackbar(it)
            vm.clearError()
        }
    }

    val config = uiState.config

    var hostname by remember(config) { mutableStateOf(config?.hostname ?: "") }
    var domain by remember(config) { mutableStateOf(config?.domain ?: "") }
    var ipv4Gateway by remember(config) { mutableStateOf(config?.ipv4Gateway ?: "") }
    var ipv6Gateway by remember(config) { mutableStateOf(config?.ipv6Gateway ?: "") }
    var nameserver1 by remember(config) { mutableStateOf(config?.nameserver1 ?: "") }
    var nameserver2 by remember(config) { mutableStateOf(config?.nameserver2 ?: "") }
    var nameserver3 by remember(config) { mutableStateOf(config?.nameserver3 ?: "") }
    var httpProxy by remember(config) { mutableStateOf(config?.httpProxy ?: "") }

    var baseline by remember(config) {
        mutableStateOf(
            config?.let {
                NetworkFormValues(
                    hostname = hostname,
                    domain = domain,
                    ipv4Gateway = ipv4Gateway,
                    ipv6Gateway = ipv6Gateway,
                    nameserver1 = nameserver1,
                    nameserver2 = nameserver2,
                    nameserver3 = nameserver3,
                    httpProxy = httpProxy
                )
            }
        )
    }

    val current = NetworkFormValues(
        hostname = hostname,
        domain = domain,
        ipv4Gateway = ipv4Gateway,
        ipv6Gateway = ipv6Gateway,
        nameserver1 = nameserver1,
        nameserver2 = nameserver2,
        nameserver3 = nameserver3,
        httpProxy = httpProxy
    )
    val baselineValues = baseline
    val hasChanges = baselineValues != null && current != baselineValues

    val onSave: () -> Unit = {
        vm.updateConfig(
            System.NetworkConfigurationUpdateArgs(
                hostname = hostname.ifBlank { null },
                domain = domain.ifBlank { null },
                ipv4Gateway = ipv4Gateway.ifBlank { null },
                ipv6Gateway = ipv6Gateway.ifBlank { null },
                nameserver1 = nameserver1.ifBlank { null },
                nameserver2 = nameserver2.ifBlank { null },
                nameserver3 = nameserver3.ifBlank { null },
                httpProxy = httpProxy.ifBlank { null }
            )
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        modifier = Modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) { data -> Snackbar(snackbarData = data) } },
    ) { _ ->
        CollapsingScreen(
            title = "Edit Network",
            subtitle = "Modify network configuration",
            onBack = onNavigateBack,
            modifier = Modifier.fillMaxSize(),
            bottomBar = if (config != null) {
                {
                    FormActionToolbar(
                        onCancel = onNavigateBack,
                        onUndo = {
                            baselineValues?.let { values ->
                                hostname = values.hostname
                                domain = values.domain
                                ipv4Gateway = values.ipv4Gateway
                                ipv6Gateway = values.ipv6Gateway
                                nameserver1 = values.nameserver1
                                nameserver2 = values.nameserver2
                                nameserver3 = values.nameserver3
                                httpProxy = values.httpProxy
                            }
                        },
                        onSave = onSave,
                        undoEnabled = hasChanges,
                        saveEnabled = config != null,
                        isSaving = uiState.isSaving,
                        saveSuccess = uiState.saveSuccess
                    )
                }
            } else {
                null
            },
            content = {
                when {
                    uiState.isLoading -> {
                        Column(Modifier.fillMaxWidth().height(320.dp)) {
                            LoadingScreen("Loading network...")
                        }
                    }
                    config != null -> {
                        CascadeItem(index = 0) {
                            NetworkIdentitySection(
                                hostname = hostname, onHostnameChange = { hostname = it },
                                domain = domain, onDomainChange = { domain = it },
                            )
                        }
                        CascadeItem(index = 1) {
                            NetworkGatewaysSection(
                                ipv4Gateway = ipv4Gateway, onIpv4GatewayChange = { ipv4Gateway = it },
                                ipv6Gateway = ipv6Gateway, onIpv6GatewayChange = { ipv6Gateway = it },
                            )
                        }
                        CascadeItem(index = 2) {
                            NetworkDnsSection(
                                nameserver1 = nameserver1, onNameserver1Change = { nameserver1 = it },
                                nameserver2 = nameserver2, onNameserver2Change = { nameserver2 = it },
                                nameserver3 = nameserver3, onNameserver3Change = { nameserver3 = it },
                            )
                        }
                        CascadeItem(index = 3) {
                            NetworkHttpProxySection(
                                httpProxy = httpProxy, onHttpProxyChange = { httpProxy = it },
                            )
                        }
                    }
                }
            }
        )
    }
}

@Composable
private fun NetworkIdentitySection(
    hostname: String,
    onHostnameChange: (String) -> Unit,
    domain: String,
    onDomainChange: (String) -> Unit,
) {
    ExpressiveSection("Identity", Icons.Default.Public) {
        ExpressiveInfoCard {
            OutlinedTextField(
                value = hostname,
                onValueChange = onHostnameChange,
                label = { Text("Hostname") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = domain,
                onValueChange = onDomainChange,
                label = { Text("Domain") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )
        }
    }
}

@Composable
private fun NetworkGatewaysSection(
    ipv4Gateway: String,
    onIpv4GatewayChange: (String) -> Unit,
    ipv6Gateway: String,
    onIpv6GatewayChange: (String) -> Unit,
) {
    ExpressiveSection("Gateways", Icons.Default.Router) {
        ExpressiveInfoCard {
            OutlinedTextField(
                value = ipv4Gateway,
                onValueChange = onIpv4GatewayChange,
                label = { Text("IPv4 Gateway") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = ipv6Gateway,
                onValueChange = onIpv6GatewayChange,
                label = { Text("IPv6 Gateway") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )
        }
    }
}

@Composable
private fun NetworkDnsSection(
    nameserver1: String,
    onNameserver1Change: (String) -> Unit,
    nameserver2: String,
    onNameserver2Change: (String) -> Unit,
    nameserver3: String,
    onNameserver3Change: (String) -> Unit,
) {
    ExpressiveSection("DNS Servers", Icons.Default.Language) {
        ExpressiveInfoCard {
            OutlinedTextField(
                value = nameserver1,
                onValueChange = onNameserver1Change,
                label = { Text("Nameserver 1") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = nameserver2,
                onValueChange = onNameserver2Change,
                label = { Text("Nameserver 2") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = nameserver3,
                onValueChange = onNameserver3Change,
                label = { Text("Nameserver 3") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )
        }
    }
}

@Composable
private fun NetworkHttpProxySection(
    httpProxy: String,
    onHttpProxyChange: (String) -> Unit,
) {
    ExpressiveSection("HTTP Proxy", Icons.Default.Visibility) {
        ExpressiveInfoCard {
            OutlinedTextField(
                value = httpProxy,
                onValueChange = onHttpProxyChange,
                label = { Text("HTTP Proxy URL") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                supportingText = { Text("Leave blank if not used") }
            )
        }
    }
}
