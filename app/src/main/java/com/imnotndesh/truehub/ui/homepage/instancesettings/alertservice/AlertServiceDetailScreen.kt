package com.imnotndesh.truehub.ui.homepage.instancesettings.alertservice
import com.imnotndesh.truehub.ui.components.expressive.ExpressiveInfoCard
import com.imnotndesh.truehub.ui.components.expressive.ExpressiveSection
import com.imnotndesh.truehub.ui.components.expressive.InfoRow

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.imnotndesh.truehub.data.api.TrueNASApiManager
import com.imnotndesh.truehub.data.models.Alerts
import com.imnotndesh.truehub.ui.components.CascadeItem
import com.imnotndesh.truehub.ui.components.CollapsingScreen
import com.imnotndesh.truehub.ui.components.ErrorState
import com.imnotndesh.truehub.ui.components.LoadingScreen
import com.imnotndesh.truehub.ui.components.expressive.FloatingActionToolbar
import com.imnotndesh.truehub.ui.components.expressive.FormActionToolbar
import com.imnotndesh.truehub.ui.components.expressive.ToolbarAction
import com.imnotndesh.truehub.ui.components.expressive.ToolbarActionEmphasis
import com.imnotndesh.truehub.ui.homepage.instancesettings.alertsservice.AlertServiceDetailViewModel

private data class ServiceEditValues(
    val name: String,
    val level: Alerts.AlertLevels,
    val enabled: Boolean,
    val attrs: Alerts.AlertServiceAttributes
)

@Composable
fun AlertServiceDetailScreen(
    serviceId: Int,
    manager: TrueNASApiManager,
    onNavigateBack: () -> Unit = {}
) {
    val viewModel: AlertServiceDetailViewModel = hiltViewModel(key = serviceId.toString())
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var isEditing by remember { mutableStateOf(false) }

    var editName by remember { mutableStateOf("") }
    var editLevel by remember { mutableStateOf(Alerts.AlertLevels.WARNING) }
    var editEnabled by remember { mutableStateOf(true) }
    var editAttrs by remember { mutableStateOf(Alerts.AlertServiceAttributes()) }
    var baseline by remember { mutableStateOf<ServiceEditValues?>(null) }

    fun enterEditMode(service: Alerts.AlertServiceEntry) {
        editName = service.name
        editLevel = service.level
        editEnabled = service.enabled
        editAttrs = service.attributes
        baseline = ServiceEditValues(service.name, service.level, service.enabled, service.attributes)
        isEditing = true
    }

    LaunchedEffect(uiState.error) {
        uiState.error?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearError()
        }
    }
    LaunchedEffect(uiState.deleteResult) {
        if (uiState.deleteResult == true) onNavigateBack()
    }
    LaunchedEffect(uiState.testResult) {
        uiState.testResult?.let { success ->
            snackbarHostState.showSnackbar(if (success) "Test alert sent successfully!" else "Test alert failed.")
            viewModel.clearTestResult()
        }
    }
    LaunchedEffect(uiState.updateResult) {
        if (uiState.updateResult == true) {
            isEditing = false
            snackbarHostState.showSnackbar("Service updated")
        }
    }

    val current = uiState.service
    var showDeleteDialog by remember { mutableStateOf(false) }

    val editValues = ServiceEditValues(editName, editLevel, editEnabled, editAttrs)
    val hasChanges = baseline != null && editValues != baseline

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        CollapsingScreen(
            title = current?.name ?: "Alert Service",
            subtitle = current?.type__title ?: "Service details",
            onBack = onNavigateBack,
            modifier = Modifier.padding(innerPadding),
            error = uiState.error,
            onDismissError = { viewModel.clearError() },
            bottomBar = {
                when {
                    isEditing -> FormActionToolbar(
                        onCancel = { isEditing = false },
                        onUndo = {
                            baseline?.let {
                                editName = it.name
                                editLevel = it.level
                                editEnabled = it.enabled
                                editAttrs = it.attrs
                            }
                        },
                        onSave = {
                            viewModel.updateService(
                                Alerts.AlertServiceUpdate(
                                    name = editName,
                                    attributes = editAttrs,
                                    level = editLevel,
                                    enabled = editEnabled
                                )
                            )
                        },
                        undoEnabled = hasChanges,
                        saveEnabled = editName.isNotBlank(),
                        isSaving = uiState.isUpdating
                    )
                    current != null -> FloatingActionToolbar(
                        actions = listOf(
                            ToolbarAction(
                                icon = Icons.Default.Edit,
                                contentDescription = "Edit service",
                                onClick = { enterEditMode(current) },
                                emphasis = ToolbarActionEmphasis.Primary
                            ),
                            ToolbarAction(
                                icon = Icons.Default.Send,
                                contentDescription = "Send test alert",
                                onClick = {
                                    viewModel.testService(
                                        Alerts.AlertServiceCreate(
                                            current.name,
                                            current.attributes,
                                            current.level,
                                            current.enabled
                                        )
                                    )
                                },
                                enabled = !uiState.isTesting
                            ),
                            ToolbarAction(
                                icon = Icons.Default.Delete,
                                contentDescription = "Delete service",
                                onClick = { showDeleteDialog = true },
                                enabled = !uiState.isDeleting,
                                emphasis = ToolbarActionEmphasis.Destructive
                            )
                        )
                    )
                }
            },
            content = {
                when {
                    uiState.error != null && current == null && !uiState.isLoading ->
                        Box(Modifier.fillMaxWidth().height(320.dp)) {
                            ErrorState(uiState.error!!, onRetry = { viewModel.loadService() })
                        }
                    uiState.isLoading -> Box(Modifier.fillMaxWidth().height(320.dp)) {
                        LoadingScreen("Loading service details")
                    }
                    current != null -> {
                        if (isEditing) {
                            CascadeItem(index = 0) {
                                ExpressiveSection(title = "Edit Service", icon = Icons.Default.Edit) {
                                    ExpressiveInfoCard {
                                        EditServiceForm(
                                            name = editName, onNameChange = { editName = it },
                                            level = editLevel, onLevelChange = { editLevel = it },
                                            enabled = editEnabled, onEnabledChange = { editEnabled = it },
                                            attrs = editAttrs, onAttrsChange = { editAttrs = it }
                                        )
                                    }
                                }
                            }
                        } else {
                            CascadeItem(index = 0) {
                                ExpressiveSection(title = "Configuration", icon = Icons.Default.Tune) {
                                    ExpressiveInfoCard {
                                        InfoRow(label = "Type", value = current.type__title)
                                        HorizontalDivider(
                                            modifier = Modifier.padding(vertical = 12.dp),
                                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                        )
                                        InfoRow(label = "Minimum Level", value = current.level.name)
                                        HorizontalDivider(
                                            modifier = Modifier.padding(vertical = 12.dp),
                                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                        )
                                        InfoRow(label = "Enabled", value = if (current.enabled) "Yes" else "No")
                                    }
                                }
                            }

                            CascadeItem(index = 1) {
                                ExpressiveSection(title = "Attributes", icon = Icons.Default.NotificationsActive) {
                                    ExpressiveInfoCard {
                                        val rows = alertServiceAttributeRows(current.attributes)
                                        if (rows.isEmpty()) {
                                            Text(
                                                text = "No attributes configured",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        } else {
                                            rows.forEachIndexed { index, (label, value) ->
                                                InfoRow(label = label, value = value)
                                                if (index < rows.lastIndex) {
                                                    HorizontalDivider(
                                                        modifier = Modifier.padding(vertical = 12.dp),
                                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        )
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Alert Service") },
            text = { Text("Are you sure you want to delete \"${current?.name}\"? This action cannot be undone.") },
            confirmButton = {
                TextButton(
                    onClick = { showDeleteDialog = false; viewModel.deleteService() },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { showDeleteDialog = false }) { Text("Cancel") } }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditServiceForm(
    name: String, onNameChange: (String) -> Unit,
    level: Alerts.AlertLevels, onLevelChange: (Alerts.AlertLevels) -> Unit,
    enabled: Boolean, onEnabledChange: (Boolean) -> Unit,
    attrs: Alerts.AlertServiceAttributes, onAttrsChange: (Alerts.AlertServiceAttributes) -> Unit
) {
    var levelExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedTextField(
            value = name, onValueChange = onNameChange,
            label = { Text("Service Name") }, modifier = Modifier.fillMaxWidth(), singleLine = true
        )

        ExposedDropdownMenuBox(expanded = levelExpanded, onExpandedChange = { levelExpanded = it }) {
            OutlinedTextField(
                value = level.name, onValueChange = {}, readOnly = true,
                label = { Text("Minimum Level") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = levelExpanded) },
                modifier = Modifier.menuAnchor().fillMaxWidth()
            )
            ExposedDropdownMenu(expanded = levelExpanded, onDismissRequest = { levelExpanded = false }) {
                Alerts.AlertLevels.entries.forEach { lvl ->
                    DropdownMenuItem(text = { Text(lvl.name) }, onClick = { onLevelChange(lvl); levelExpanded = false })
                }
            }
        }

        when (attrs.type) {
            "Slack" -> OutlinedTextField(value = attrs.url ?: "", onValueChange = { onAttrsChange(attrs.copy(url = it)) }, label = { Text("Webhook URL") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            "Mail" -> OutlinedTextField(value = attrs.email ?: "", onValueChange = { onAttrsChange(attrs.copy(email = it)) }, label = { Text("Email Address") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            "Mattermost" -> {
                OutlinedTextField(value = attrs.url ?: "", onValueChange = { onAttrsChange(attrs.copy(url = it)) }, label = { Text("Webhook URL") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                OutlinedTextField(value = attrs.username ?: "", onValueChange = { onAttrsChange(attrs.copy(username = it)) }, label = { Text("Username") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                OutlinedTextField(value = attrs.channel ?: "", onValueChange = { onAttrsChange(attrs.copy(channel = it)) }, label = { Text("Channel (optional)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            }
            "PagerDuty" -> {
                OutlinedTextField(value = attrs.service_key ?: "", onValueChange = { onAttrsChange(attrs.copy(service_key = it)) }, label = { Text("Service Key") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                OutlinedTextField(value = attrs.client_name ?: "", onValueChange = { onAttrsChange(attrs.copy(client_name = it)) }, label = { Text("Client Name") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            }
            "Telegram" -> {
                OutlinedTextField(value = attrs.bot_token ?: "", onValueChange = { onAttrsChange(attrs.copy(bot_token = it)) }, label = { Text("Bot Token") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                OutlinedTextField(
                    value = attrs.chat_ids?.joinToString(", ") ?: "",
                    onValueChange = { onAttrsChange(attrs.copy(chat_ids = it.split(",").mapNotNull { id -> id.trim().toIntOrNull() })) },
                    label = { Text("Chat IDs (comma-separated)") }, modifier = Modifier.fillMaxWidth(), singleLine = true
                )
            }
            "OpsGenie" -> {
                OutlinedTextField(value = attrs.api_key ?: "", onValueChange = { onAttrsChange(attrs.copy(api_key = it)) }, label = { Text("API Key") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                OutlinedTextField(value = attrs.api_url ?: "", onValueChange = { onAttrsChange(attrs.copy(api_url = it)) }, label = { Text("API URL (optional)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            }
            "VictorOps" -> {
                OutlinedTextField(value = attrs.api_key ?: "", onValueChange = { onAttrsChange(attrs.copy(api_key = it)) }, label = { Text("API Key") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                OutlinedTextField(value = attrs.routing_key ?: "", onValueChange = { onAttrsChange(attrs.copy(routing_key = it)) }, label = { Text("Routing Key") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            }
            "AWSSNS" -> {
                OutlinedTextField(value = attrs.region ?: "", onValueChange = { onAttrsChange(attrs.copy(region = it)) }, label = { Text("Region") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                OutlinedTextField(value = attrs.topic_arn ?: "", onValueChange = { onAttrsChange(attrs.copy(topic_arn = it)) }, label = { Text("Topic ARN") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                OutlinedTextField(value = attrs.aws_access_key_id ?: "", onValueChange = { onAttrsChange(attrs.copy(aws_access_key_id = it)) }, label = { Text("Access Key ID") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                OutlinedTextField(value = attrs.aws_secret_access_key ?: "", onValueChange = { onAttrsChange(attrs.copy(aws_secret_access_key = it)) }, label = { Text("Secret Access Key") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            }
            "InfluxDB" -> {
                OutlinedTextField(value = attrs.host ?: "", onValueChange = { onAttrsChange(attrs.copy(host = it)) }, label = { Text("Host") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                OutlinedTextField(value = attrs.username ?: "", onValueChange = { onAttrsChange(attrs.copy(username = it)) }, label = { Text("Username") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                OutlinedTextField(value = attrs.password ?: "", onValueChange = { onAttrsChange(attrs.copy(password = it)) }, label = { Text("Password") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                OutlinedTextField(value = attrs.database ?: "", onValueChange = { onAttrsChange(attrs.copy(database = it)) }, label = { Text("Database") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                OutlinedTextField(value = attrs.series_name ?: "", onValueChange = { onAttrsChange(attrs.copy(series_name = it)) }, label = { Text("Series Name") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            }
            "SNMPTrap" -> {
                OutlinedTextField(value = attrs.host ?: "", onValueChange = { onAttrsChange(attrs.copy(host = it)) }, label = { Text("Host") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                OutlinedTextField(value = attrs.port?.toString() ?: "", onValueChange = { onAttrsChange(attrs.copy(port = it.toIntOrNull())) }, label = { Text("Port") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                OutlinedTextField(value = attrs.community ?: "", onValueChange = { onAttrsChange(attrs.copy(community = it)) }, label = { Text("Community") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            }
            else -> Text("No editable fields for type: ${attrs.type}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .toggleable(
                    value = enabled,
                    role = Role.Switch,
                    onValueChange = onEnabledChange
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Enabled", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
            Switch(checked = enabled, onCheckedChange = null)
        }
    }
}

private fun alertServiceAttributeRows(attrs: Alerts.AlertServiceAttributes): List<Pair<String, String>> {
    return when (attrs.type) {
        "AWSSNS" -> listOfNotNull(
            attrs.region?.let { "Region" to it },
            attrs.topic_arn?.let { "Topic ARN" to it }
        )
        "InfluxDB" -> listOfNotNull(
            attrs.host?.let { "Host" to it },
            attrs.username?.let { "Username" to it },
            attrs.database?.let { "Database" to it },
            attrs.series_name?.let { "Series Name" to it }
        )
        "Mail" -> listOfNotNull(attrs.email?.let { "Email" to it })
        "Mattermost" -> listOfNotNull(
            attrs.url?.let { "URL" to it },
            attrs.username?.let { "Username" to it },
            attrs.channel?.let { "Channel" to it }
        )
        "OpsGenie" -> listOfNotNull(
            attrs.api_key?.let { "API Key" to it.take(8) + "..." },
            attrs.api_url?.let { "API URL" to it }
        )
        "PagerDuty" -> listOfNotNull(
            attrs.service_key?.let { "Service Key" to it.take(8) + "..." },
            attrs.client_name?.let { "Client Name" to it }
        )
        "Slack" -> listOfNotNull(attrs.url?.let { "Webhook URL" to it })
        "SNMPTrap" -> listOfNotNull(
            attrs.host?.let { "Host" to it },
            attrs.port?.let { "Port" to it.toString() },
            attrs.v3?.let { "v3" to it.toString() }
        )
        "Telegram" -> listOfNotNull(
            attrs.bot_token?.let { "Bot Token" to it.take(8) + "..." },
            attrs.chat_ids?.let { "Chat IDs" to it.joinToString(", ") }
        )
        "VictorOps" -> listOfNotNull(
            attrs.api_key?.let { "API Key" to it.take(8) + "..." },
            attrs.routing_key?.let { "Routing Key" to it }
        )
        else -> listOfNotNull("Type" to (attrs.type ?: "Unknown"))
    }
}
