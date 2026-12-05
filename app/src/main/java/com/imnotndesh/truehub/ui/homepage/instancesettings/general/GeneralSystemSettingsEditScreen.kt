package com.imnotndesh.truehub.ui.homepage.instancesettings.general

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SettingsEthernet
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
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

private data class GeneralFormValues(
    val uiPort: String,
    val uiHttpsPort: String,
    val uiHttpsRedirect: Boolean,
    val uiConsoleMsg: Boolean,
    val uiXFrameOptions: String,
    val timezone: String,
    val kbdMap: String,
    val uiAddress: String,
    val uiV6Address: String,
    val uiAllowlist: String,
    val httpsProtocols: String,
    val dsAuth: Boolean
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GeneralSystemSettingsEditScreen(
    manager: TrueNASApiManager,
    onNavigateBack: () -> Unit = {},
    onCheckinNavigateBack: () -> Unit = {}
) {
    val vm: GeneralSystemSettingsViewModel = hiltViewModel()
    val uiState by vm.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) { vm.loadAll() }

    LaunchedEffect(uiState.saveSuccess) {
        if (uiState.saveSuccess) {
            snackbarHostState.showSnackbar("Settings saved successfully")
            if (uiState.checkinWaiting != null) {
                vm.doCheckin()
            }
            onCheckinNavigateBack()
        }
    }

    LaunchedEffect(uiState.error) {
        uiState.error?.let { snackbarHostState.showSnackbar(it); vm.clearError() }
    }

    val config = uiState.config

    var uiPort by remember(config) { mutableStateOf(config?.uiPort?.toString() ?: "80") }
    var uiHttpsPort by remember(config) { mutableStateOf(config?.uiHttpsPort?.toString() ?: "443") }
    var uiHttpsRedirect by remember(config) { mutableStateOf(config?.uiHttpsRedirect ?: false) }
    var uiConsoleMsg by remember(config) { mutableStateOf(config?.uiConsoleMsg ?: false) }
    var uiXFrameOptions by remember(config) { mutableStateOf(config?.uiXFrameOptions ?: "SAMEORIGIN") }

    var selectedTimezone by remember(config) { mutableStateOf(config?.timezone ?: "") }
    var selectedKbdMap by remember(config) { mutableStateOf(config?.kbdMap ?: "") }

    var uiAddressText by remember(config) {
        mutableStateOf(config?.uiAddress?.joinToString(", ") ?: "0.0.0.0")
    }
    var uiV6AddressText by remember(config) {
        mutableStateOf(config?.uiV6Address?.joinToString(", ") ?: "::")
    }
    var uiAllowlistText by remember(config) {
        mutableStateOf(config?.uiAllowlist?.joinToString(", ") ?: "")
    }
    var selectedHttpsProtocols by remember(config) {
        mutableStateOf(config?.uiHttpsProtocols?.joinToString(", ") ?: "")
    }
    var dsAuth by remember(config) { mutableStateOf(config?.dsAuth ?: false) }

    var baseline by remember(config) {
        mutableStateOf(
            config?.let {
                GeneralFormValues(
                    uiPort = uiPort,
                    uiHttpsPort = uiHttpsPort,
                    uiHttpsRedirect = uiHttpsRedirect,
                    uiConsoleMsg = uiConsoleMsg,
                    uiXFrameOptions = uiXFrameOptions,
                    timezone = selectedTimezone,
                    kbdMap = selectedKbdMap,
                    uiAddress = uiAddressText,
                    uiV6Address = uiV6AddressText,
                    uiAllowlist = uiAllowlistText,
                    httpsProtocols = selectedHttpsProtocols,
                    dsAuth = dsAuth
                )
            }
        )
    }

    val current = GeneralFormValues(
        uiPort = uiPort,
        uiHttpsPort = uiHttpsPort,
        uiHttpsRedirect = uiHttpsRedirect,
        uiConsoleMsg = uiConsoleMsg,
        uiXFrameOptions = uiXFrameOptions,
        timezone = selectedTimezone,
        kbdMap = selectedKbdMap,
        uiAddress = uiAddressText,
        uiV6Address = uiV6AddressText,
        uiAllowlist = uiAllowlistText,
        httpsProtocols = selectedHttpsProtocols,
        dsAuth = dsAuth
    )
    val baselineValues = baseline
    val hasChanges = baselineValues != null && current != baselineValues

    val onSave: () -> Unit = {
        val settings = buildSettings(
            uiPort = uiPort,
            uiHttpsPort = uiHttpsPort,
            uiHttpsRedirect = uiHttpsRedirect,
            uiConsoleMsg = uiConsoleMsg,
            uiXFrameOptions = uiXFrameOptions,
            uiAddress = uiAddressText,
            uiV6Address = uiV6AddressText,
            uiAllowlist = uiAllowlistText,
            timezone = selectedTimezone,
            kbdMap = selectedKbdMap,
            httpsProtocols = selectedHttpsProtocols,
            dsAuth = dsAuth
        )
        vm.updateSettings(settings)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        modifier = Modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) { data -> Snackbar(snackbarData = data) } },
    ) { _ ->
        CollapsingScreen(
            title = "Edit General Settings",
            subtitle = "Modify system general configuration",
            onBack = onNavigateBack,
            modifier = Modifier.fillMaxSize(),
            bottomBar = if (config != null) {
                {
                    FormActionToolbar(
                        onCancel = onNavigateBack,
                        onUndo = {
                            baselineValues?.let { values ->
                                uiPort = values.uiPort
                                uiHttpsPort = values.uiHttpsPort
                                uiHttpsRedirect = values.uiHttpsRedirect
                                uiConsoleMsg = values.uiConsoleMsg
                                uiXFrameOptions = values.uiXFrameOptions
                                selectedTimezone = values.timezone
                                selectedKbdMap = values.kbdMap
                                uiAddressText = values.uiAddress
                                uiV6AddressText = values.uiV6Address
                                uiAllowlistText = values.uiAllowlist
                                selectedHttpsProtocols = values.httpsProtocols
                                dsAuth = values.dsAuth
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
                            LoadingScreen("Loading settings...")
                        }
                    }
                    config != null -> {
                        if (uiState.checkinWaiting != null) {
                            CascadeItem(index = 0) {
                                ExpressiveSection(title = "Rollback Pending", icon = Icons.Default.Timer) {
                                    ExpressiveInfoCard {
                                        RollbackInfoBanner(seconds = uiState.checkinWaiting!!, onCheckIn = { vm.doCheckin() })
                                    }
                                }
                            }
                        }

                        CascadeItem(index = 1) {
                            ExpressiveSection(title = "Web Interface", icon = Icons.Default.Visibility) {
                                ExpressiveInfoCard {
                                    OutlinedTextField(
                                        value = uiPort,
                                        onValueChange = { uiPort = it },
                                        label = { Text("HTTP Port") },
                                        modifier = Modifier.fillMaxWidth(),
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    Spacer(Modifier.height(12.dp))
                                    OutlinedTextField(
                                        value = uiHttpsPort,
                                        onValueChange = { uiHttpsPort = it },
                                        label = { Text("HTTPS Port") },
                                        modifier = Modifier.fillMaxWidth(),
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    Spacer(Modifier.height(12.dp))
                                    ToggleRow(
                                        label = "HTTPS Redirect",
                                        description = "Redirect HTTP traffic to HTTPS",
                                        checked = uiHttpsRedirect,
                                        onCheckedChange = { uiHttpsRedirect = it }
                                    )
                                    Spacer(Modifier.height(12.dp))
                                    OutlinedTextField(
                                        value = selectedHttpsProtocols,
                                        onValueChange = { selectedHttpsProtocols = it },
                                        label = { Text("HTTPS Protocols") },
                                        modifier = Modifier.fillMaxWidth(),
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        supportingText = { Text("e.g. TLSv1.2, TLSv1.3") }
                                    )
                                    Spacer(Modifier.height(12.dp))
                                    ToggleRow(
                                        label = "Console Messages",
                                        description = "Show console messages on the UI",
                                        checked = uiConsoleMsg,
                                        onCheckedChange = { uiConsoleMsg = it }
                                    )
                                    Spacer(Modifier.height(12.dp))
                                    OutlinedTextField(
                                        value = uiXFrameOptions,
                                        onValueChange = { uiXFrameOptions = it },
                                        label = { Text("X-Frame-Options") },
                                        modifier = Modifier.fillMaxWidth(),
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        supportingText = { Text("SAMEORIGIN, DENY, or ALLOWALL") }
                                    )
                                }
                            }
                        }

                        CascadeItem(index = 2) {
                            ExpressiveSection(title = "Network Addresses", icon = Icons.Default.SettingsEthernet) {
                                ExpressiveInfoCard {
                                    OutlinedTextField(
                                        value = uiAddressText,
                                        onValueChange = { uiAddressText = it },
                                        label = { Text("IPv4 Addresses") },
                                        modifier = Modifier.fillMaxWidth(),
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        supportingText = { Text("Comma separated. Leave empty for all (0.0.0.0)") }
                                    )
                                    Spacer(Modifier.height(12.dp))
                                    OutlinedTextField(
                                        value = uiV6AddressText,
                                        onValueChange = { uiV6AddressText = it },
                                        label = { Text("IPv6 Addresses") },
                                        modifier = Modifier.fillMaxWidth(),
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        supportingText = { Text("Comma separated. Leave empty for all (::)") }
                                    )
                                    Spacer(Modifier.height(12.dp))
                                    OutlinedTextField(
                                        value = uiAllowlistText,
                                        onValueChange = { uiAllowlistText = it },
                                        label = { Text("Allow List") },
                                        modifier = Modifier.fillMaxWidth(),
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        supportingText = { Text("IPs allowed to access the web interface") }
                                    )
                                }
                            }
                        }

                        CascadeItem(index = 3) {
                            ExpressiveSection(title = "Localization", icon = Icons.Default.Language) {
                                ExpressiveInfoCard {
                                    SearchableDropdown(
                                        label = "Timezone",
                                        selectedKey = selectedTimezone,
                                        choices = uiState.timezoneChoices,
                                        isLoading = uiState.timezoneChoices.isEmpty() && uiState.isLoading,
                                        onSelected = { selectedTimezone = it }
                                    )
                                    Spacer(Modifier.height(12.dp))
                                    SearchableDropdown(
                                        label = "Keyboard Map",
                                        selectedKey = selectedKbdMap,
                                        choices = uiState.kbdmapChoices,
                                        isLoading = uiState.kbdmapChoices.isEmpty() && uiState.isLoading,
                                        onSelected = { selectedKbdMap = it }
                                    )
                                }
                            }
                        }

                        CascadeItem(index = 4) {
                            ExpressiveSection(title = "Other", icon = Icons.Default.Security) {
                                ExpressiveInfoCard {
                                    ToggleRow(
                                        label = "DS Auth",
                                        description = "Directory services authentication",
                                        checked = dsAuth,
                                        onCheckedChange = { dsAuth = it }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        )
    }
}

@Composable
private fun RollbackInfoBanner(seconds: Int, onCheckIn: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                "UI changes require a restart",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                "Automatic rollback in ${seconds}s if unreachable.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        OutlinedButton(onClick = onCheckIn, shape = RoundedCornerShape(12.dp)) {
            Icon(Icons.Default.CheckCircle, null, Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Check in", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SearchableDropdown(
    label: String,
    selectedKey: String,
    choices: Map<String, String>,
    isLoading: Boolean,
    onSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }

    val displayValue = choices[selectedKey] ?: selectedKey

    val filtered = remember(choices, query) {
        if (query.isBlank()) choices.entries.toList()
        else choices.entries.filter {
            it.key.contains(query, ignoreCase = true) || it.value.contains(query, ignoreCase = true)
        }
    }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it && !isLoading }
    ) {
        OutlinedTextField(
            value = if (expanded) query else displayValue,
            onValueChange = { query = it; if (!expanded) expanded = true },
            readOnly = !expanded,
            label = { Text(label) },
            placeholder = { Text("Search $label…") },
            leadingIcon = if (expanded) {
                { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp)) }
            } else null,
            trailingIcon = {
                if (isLoading) {
                    androidx.compose.material3.CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                } else {
                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(),
            singleLine = true,
            shape = RoundedCornerShape(12.dp)
        )
        ExposedDropdownMenu(
            expanded = expanded && !isLoading,
            onDismissRequest = { expanded = false; query = "" }
        ) {
            if (filtered.isEmpty()) {
                DropdownMenuItem(text = { Text("No matches") }, onClick = {}, enabled = false)
            }
            filtered.take(200).forEach { (key, name) ->
                DropdownMenuItem(
                    text = { Text("$key ($name)") },
                    onClick = {
                        onSelected(key)
                        query = ""
                        expanded = false
                    }
                )
            }
        }
    }
}

private fun buildSettings(
    uiPort: String,
    uiHttpsPort: String,
    uiHttpsRedirect: Boolean,
    uiConsoleMsg: Boolean,
    uiXFrameOptions: String,
    uiAddress: String,
    uiV6Address: String,
    uiAllowlist: String,
    timezone: String,
    kbdMap: String,
    httpsProtocols: String,
    dsAuth: Boolean
): System.SystemGeneralUpdateArgs {
    return System.SystemGeneralUpdateArgs(
        uiPort = uiPort.toIntOrNull(),
        uiHttpsPort = uiHttpsPort.toIntOrNull(),
        uiHttpsRedirect = uiHttpsRedirect,
        uiConsoleMsg = uiConsoleMsg,
        uiXFrameOptions = uiXFrameOptions.ifBlank { null },
        uiAddress = uiAddress.split(",").map { it.trim() }.filter { it.isNotBlank() }.ifEmpty { null },
        uiV6Address = uiV6Address.split(",").map { it.trim() }.filter { it.isNotBlank() }.ifEmpty { null },
        uiAllowlist = uiAllowlist.split(",").map { it.trim() }.filter { it.isNotBlank() }.ifEmpty { null },
        timezone = timezone.ifBlank { null },
        kbdMap = kbdMap.ifBlank { null },
        uiHttpsProtocols = httpsProtocols.split(",").map { it.trim() }.filter { it.isNotBlank() }.ifEmpty { null },
        dsAuth = dsAuth
    )
}

@Composable
private fun ToggleRow(
    label: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(
                value = checked,
                role = Role.Switch,
                onValueChange = onCheckedChange
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                label,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = null,
            colors = SwitchDefaults.colors(
                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                checkedTrackColor = MaterialTheme.colorScheme.primary
            )
        )
    }
}
