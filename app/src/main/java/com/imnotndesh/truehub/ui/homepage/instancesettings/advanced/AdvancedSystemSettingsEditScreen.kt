package com.imnotndesh.truehub.ui.homepage.instancesettings.advanced

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Report
import androidx.compose.material.icons.filled.SdStorage
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.runtime.mutableStateListOf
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

private data class AdvancedFormValues(
    val consolemenu: Boolean,
    val consolemsg: Boolean,
    val serialconsole: Boolean,
    val serialPort: String,
    val serialSpeed: String,
    val debugkernel: Boolean,
    val kdumpEnabled: Boolean,
    val autotune: Boolean,
    val advancedmode: Boolean,
    val kernelExtraOptions: String,
    val traceback: Boolean,
    val uploadcrash: Boolean,
    val anonstats: Boolean,
    val fqdnSyslog: Boolean,
    val syslogAudit: Boolean,
    val syslogLevel: String,
    val powerdaemon: Boolean,
    val bootScrub: String,
    val overprovision: String,
    val motd: String,
    val loginBanner: String,
    val syslogServers: List<System.SyslogServer>
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdvancedSystemSettingsEditScreen(
    manager: TrueNASApiManager,
    onNavigateBack: () -> Unit = {}
) {
    val vm: AdvancedSystemSettingsViewModel = hiltViewModel()
    val uiState by vm.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) { vm.loadAll() }

    LaunchedEffect(uiState.saveSuccess) {
        if (uiState.saveSuccess) {
            snackbarHostState.showSnackbar("Settings saved successfully")
            onNavigateBack()
        }
    }

    LaunchedEffect(uiState.error) {
        uiState.error?.let { snackbarHostState.showSnackbar(it); vm.clearError() }
    }

    val config = uiState.config

    var consolemenu by remember(config) { mutableStateOf(config?.consolemenu ?: false) }
    var consolemsg by remember(config) { mutableStateOf(config?.consolemsg ?: false) }
    var serialconsole by remember(config) { mutableStateOf(config?.serialconsole ?: false) }
    var selectedSerialPort by remember(config) { mutableStateOf(config?.serialport ?: "") }
    var selectedSerialSpeed by remember(config) { mutableStateOf(config?.serialspeed ?: "") }

    var debugkernel by remember(config) { mutableStateOf(config?.debugkernel ?: false) }
    var kdumpEnabled by remember(config) { mutableStateOf(config?.kdump_enabled ?: false) }
    var autotune by remember(config) { mutableStateOf(config?.autotune ?: false) }
    var advancedmode by remember(config) { mutableStateOf(config?.advancedmode ?: false) }
    var kernelExtraOptions by remember(config) { mutableStateOf(config?.kernel_extra_options ?: "") }

    var traceback by remember(config) { mutableStateOf(config?.traceback ?: false) }
    var uploadcrash by remember(config) { mutableStateOf(config?.uploadcrash ?: false) }
    var anonstats by remember(config) { mutableStateOf(config?.anonstats ?: false) }
    var fqdnSyslog by remember(config) { mutableStateOf(config?.fqdn_syslog ?: false) }
    var syslogAudit by remember(config) { mutableStateOf(config?.syslog_audit ?: false) }
    var selectedSyslogLevel by remember(config) { mutableStateOf(config?.sysloglevel ?: "") }

    var powerdaemon by remember(config) { mutableStateOf(config?.powerdaemon ?: false) }
    var bootScrub by remember(config) { mutableStateOf(config?.boot_scrub?.toString() ?: "7") }
    var overprovision by remember(config) { mutableStateOf(config?.overprovision?.toString() ?: "") }

    var motd by remember(config) { mutableStateOf(config?.motd ?: "") }
    var loginBanner by remember(config) { mutableStateOf(config?.login_banner ?: "") }

    val syslogServers = remember(config) {
        mutableStateListOf<System.SyslogServer>().apply {
            config?.syslogservers?.forEach { add(it) }
            if (isEmpty()) add(System.SyslogServer(host = "", transport = "UDP"))
        }
    }

    var baseline by remember(config) {
        mutableStateOf(
            config?.let {
                AdvancedFormValues(
                    consolemenu = consolemenu,
                    consolemsg = consolemsg,
                    serialconsole = serialconsole,
                    serialPort = selectedSerialPort,
                    serialSpeed = selectedSerialSpeed,
                    debugkernel = debugkernel,
                    kdumpEnabled = kdumpEnabled,
                    autotune = autotune,
                    advancedmode = advancedmode,
                    kernelExtraOptions = kernelExtraOptions,
                    traceback = traceback,
                    uploadcrash = uploadcrash,
                    anonstats = anonstats,
                    fqdnSyslog = fqdnSyslog,
                    syslogAudit = syslogAudit,
                    syslogLevel = selectedSyslogLevel,
                    powerdaemon = powerdaemon,
                    bootScrub = bootScrub,
                    overprovision = overprovision,
                    motd = motd,
                    loginBanner = loginBanner,
                    syslogServers = syslogServers.toList()
                )
            }
        )
    }

    val current = AdvancedFormValues(
        consolemenu = consolemenu,
        consolemsg = consolemsg,
        serialconsole = serialconsole,
        serialPort = selectedSerialPort,
        serialSpeed = selectedSerialSpeed,
        debugkernel = debugkernel,
        kdumpEnabled = kdumpEnabled,
        autotune = autotune,
        advancedmode = advancedmode,
        kernelExtraOptions = kernelExtraOptions,
        traceback = traceback,
        uploadcrash = uploadcrash,
        anonstats = anonstats,
        fqdnSyslog = fqdnSyslog,
        syslogAudit = syslogAudit,
        syslogLevel = selectedSyslogLevel,
        powerdaemon = powerdaemon,
        bootScrub = bootScrub,
        overprovision = overprovision,
        motd = motd,
        loginBanner = loginBanner,
        syslogServers = syslogServers.toList()
    )
    val baselineValues = baseline
    val hasChanges = baselineValues != null && current != baselineValues

    val serialSpeedOptions = mapOf(
        "9600" to "9600", "19200" to "19200", "38400" to "38400",
        "57600" to "57600", "115200" to "115200", "230400" to "230400"
    )
    val syslogLevelOptions = mapOf(
        "FATAL" to "FATAL", "ERROR" to "ERROR", "WARNING" to "WARNING",
        "INFO" to "INFO", "DEBUG" to "DEBUG", "NOTICE" to "NOTICE", "TRACE" to "TRACE"
    )

    val onSave: () -> Unit = {
        val update = System.SystemAdvancedUpdateArgs(
            advancedmode = advancedmode,
            autotune = autotune,
            kdump_enabled = kdumpEnabled,
            boot_scrub = bootScrub.toIntOrNull(),
            consolemenu = consolemenu,
            consolemsg = consolemsg,
            debugkernel = debugkernel,
            fqdn_syslog = fqdnSyslog,
            motd = motd.ifBlank { null },
            login_banner = loginBanner.ifBlank { null },
            powerdaemon = powerdaemon,
            serialconsole = serialconsole,
            serialport = selectedSerialPort.ifBlank { null },
            serialspeed = selectedSerialSpeed.ifBlank { null },
            overprovision = overprovision.toIntOrNull(),
            traceback = traceback,
            uploadcrash = uploadcrash,
            anonstats = anonstats,
            sysloglevel = selectedSyslogLevel.ifBlank { null },
            syslogservers = syslogServers.filter { it.host.isNotBlank() }.ifEmpty { null },
            syslog_audit = syslogAudit,
            kernel_extra_options = kernelExtraOptions.ifBlank { null }
        )
        vm.updateSettings(update)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        modifier = Modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) { data -> Snackbar(snackbarData = data) } },
    ) { _ ->
        CollapsingScreen(
            title = "Edit Advanced Settings",
            subtitle = "Modify system advanced configuration",
            onBack = onNavigateBack,
            modifier = Modifier.fillMaxSize(),
            bottomBar = if (config != null) {
                {
                    FormActionToolbar(
                        onCancel = onNavigateBack,
                        onUndo = {
                            baselineValues?.let { values ->
                                consolemenu = values.consolemenu
                                consolemsg = values.consolemsg
                                serialconsole = values.serialconsole
                                selectedSerialPort = values.serialPort
                                selectedSerialSpeed = values.serialSpeed
                                debugkernel = values.debugkernel
                                kdumpEnabled = values.kdumpEnabled
                                autotune = values.autotune
                                advancedmode = values.advancedmode
                                kernelExtraOptions = values.kernelExtraOptions
                                traceback = values.traceback
                                uploadcrash = values.uploadcrash
                                anonstats = values.anonstats
                                fqdnSyslog = values.fqdnSyslog
                                syslogAudit = values.syslogAudit
                                selectedSyslogLevel = values.syslogLevel
                                powerdaemon = values.powerdaemon
                                bootScrub = values.bootScrub
                                overprovision = values.overprovision
                                motd = values.motd
                                loginBanner = values.loginBanner
                                syslogServers.clear()
                                syslogServers.addAll(values.syslogServers)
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
                            LoadingScreen("Loading advanced settings...")
                        }
                    }
                    config != null -> {
                        CascadeItem(index = 0) {
                            ExpressiveSection(title = "Console & Serial", icon = Icons.Default.Menu) {
                                ExpressiveInfoCard {
                                    ToggleRow("Console Menu", "Show console menu on boot", consolemenu) { consolemenu = it }
                                    Spacer(Modifier.height(12.dp))
                                    ToggleRow("Console Messages", "Show console messages on display", consolemsg) { consolemsg = it }
                                    Spacer(Modifier.height(12.dp))
                                    ToggleRow("Serial Console", "Enable serial console access", serialconsole) { serialconsole = it }
                                    Spacer(Modifier.height(12.dp))
                                    SearchableDropdown(
                                        label = "Serial Port",
                                        selectedKey = selectedSerialPort,
                                        choices = uiState.serialPortChoices,
                                        isLoading = uiState.serialPortChoices.isEmpty() && uiState.isLoading,
                                        onSelected = { selectedSerialPort = it }
                                    )
                                    Spacer(Modifier.height(12.dp))
                                    SearchableDropdown(
                                        label = "Serial Speed",
                                        selectedKey = selectedSerialSpeed,
                                        choices = serialSpeedOptions,
                                        isLoading = false,
                                        onSelected = { selectedSerialSpeed = it }
                                    )
                                }
                            }
                        }

                        CascadeItem(index = 1) {
                            ExpressiveSection(title = "Kernel & Debug", icon = Icons.Default.BugReport) {
                                ExpressiveInfoCard {
                                    ToggleRow("Debug Kernel", "Enable debug kernel settings", debugkernel) { debugkernel = it }
                                    Spacer(Modifier.height(12.dp))
                                    ToggleRow("Kdump", "Enable kernel crash dumps", kdumpEnabled) { kdumpEnabled = it }
                                    Spacer(Modifier.height(12.dp))
                                    ToggleRow("Autotune", "Automatically tune system settings", autotune) { autotune = it }
                                    Spacer(Modifier.height(12.dp))
                                    ToggleRow("Advanced Mode", "Show advanced options in UI", advancedmode) { advancedmode = it }
                                    Spacer(Modifier.height(12.dp))
                                    OutlinedTextField(
                                        value = kernelExtraOptions,
                                        onValueChange = { kernelExtraOptions = it },
                                        label = { Text("Extra Kernel Options") },
                                        modifier = Modifier.fillMaxWidth(),
                                        singleLine = false,
                                        minLines = 2,
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                }
                            }
                        }

                        CascadeItem(index = 2) {
                            ExpressiveSection(title = "Syslog", icon = Icons.Default.Dns) {
                                ExpressiveInfoCard {
                                    ToggleRow("FQDN in Syslog", "Include fully-qualified domain name", fqdnSyslog) { fqdnSyslog = it }
                                    Spacer(Modifier.height(12.dp))
                                    ToggleRow("Syslog Audit", "Enable audit logging to syslog", syslogAudit) { syslogAudit = it }
                                    Spacer(Modifier.height(12.dp))
                                    SearchableDropdown(
                                        label = "Syslog Level",
                                        selectedKey = selectedSyslogLevel,
                                        choices = syslogLevelOptions,
                                        isLoading = false,
                                        onSelected = { selectedSyslogLevel = it }
                                    )
                                    Spacer(Modifier.height(16.dp))
                                    Text(
                                        "Syslog Servers",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    syslogServers.forEachIndexed { index, server ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            OutlinedTextField(
                                                value = server.host,
                                                onValueChange = { newHost -> syslogServers[index] = server.copy(host = newHost) },
                                                label = { Text("Host:Port") },
                                                modifier = Modifier.weight(1f),
                                                singleLine = true,
                                                shape = RoundedCornerShape(12.dp),
                                                placeholder = { Text("syslog.example.com:514") }
                                            )
                                            IconButton(
                                                onClick = { syslogServers.removeAt(index) },
                                                enabled = syslogServers.size > 1
                                            ) {
                                                Icon(Icons.Default.Close, "Remove", tint = MaterialTheme.colorScheme.error)
                                            }
                                        }
                                    }
                                    OutlinedButton(
                                        onClick = { syslogServers.add(System.SyslogServer(host = "", transport = "UDP")) },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Icon(Icons.Default.Add, null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(8.dp))
                                        Text("Add Server")
                                    }
                                }
                            }
                        }

                        CascadeItem(index = 3) {
                            ExpressiveSection(title = "Messaging", icon = Icons.Default.Mail) {
                                ExpressiveInfoCard {
                                    OutlinedTextField(
                                        value = loginBanner,
                                        onValueChange = { loginBanner = it },
                                        label = { Text("Login Banner") },
                                        modifier = Modifier.fillMaxWidth(),
                                        singleLine = false,
                                        minLines = 2,
                                        shape = RoundedCornerShape(12.dp),
                                        supportingText = { Text("Shown before login") }
                                    )
                                    Spacer(Modifier.height(12.dp))
                                    OutlinedTextField(
                                        value = motd,
                                        onValueChange = { motd = it },
                                        label = { Text("Message of the Day") },
                                        modifier = Modifier.fillMaxWidth(),
                                        singleLine = false,
                                        minLines = 2,
                                        shape = RoundedCornerShape(12.dp),
                                        supportingText = { Text("Shown after login") }
                                    )
                                }
                            }
                        }

                        CascadeItem(index = 4) {
                            ExpressiveSection(title = "Crash Reporting", icon = Icons.Default.Report) {
                                ExpressiveInfoCard {
                                    ToggleRow("Traceback", "Show traceback on errors", traceback) { traceback = it }
                                    Spacer(Modifier.height(12.dp))
                                    ToggleRow("Upload Crashes", "Automatically upload crash reports", uploadcrash) { uploadcrash = it }
                                    Spacer(Modifier.height(12.dp))
                                    ToggleRow("Anonymous Stats", "Collect anonymous usage statistics", anonstats) { anonstats = it }
                                }
                            }
                        }

                        CascadeItem(index = 5) {
                            ExpressiveSection(title = "Power", icon = Icons.Default.PowerSettingsNew) {
                                ExpressiveInfoCard {
                                    ToggleRow("Power Daemon", "Enable power management daemon", powerdaemon) { powerdaemon = it }
                                    Spacer(Modifier.height(12.dp))
                                    OutlinedTextField(
                                        value = bootScrub,
                                        onValueChange = { bootScrub = it },
                                        label = { Text("Boot Scrub Interval (days)") },
                                        modifier = Modifier.fillMaxWidth(),
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                }
                            }
                        }

                        CascadeItem(index = 6) {
                            ExpressiveSection(title = "Storage", icon = Icons.Default.SdStorage) {
                                ExpressiveInfoCard {
                                    OutlinedTextField(
                                        value = overprovision,
                                        onValueChange = { overprovision = it },
                                        label = { Text("Overprovision (GB)") },
                                        modifier = Modifier.fillMaxWidth(),
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        shape = RoundedCornerShape(12.dp),
                                        supportingText = { Text("Leave empty for default") }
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
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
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
                    text = { Text(if (key == name) key else "$key ($name)") },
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
        androidx.compose.material3.Switch(
            checked = checked,
            onCheckedChange = null,
            colors = androidx.compose.material3.SwitchDefaults.colors(
                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                checkedTrackColor = MaterialTheme.colorScheme.primary
            )
        )
    }
}
