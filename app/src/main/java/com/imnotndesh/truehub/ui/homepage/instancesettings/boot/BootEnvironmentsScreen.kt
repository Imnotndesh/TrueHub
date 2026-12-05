package com.imnotndesh.truehub.ui.homepage.instancesettings.boot

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.runtime.saveable.rememberSaveable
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
import com.imnotndesh.truehub.ui.adaptive.ListDetailLayout
import com.imnotndesh.truehub.ui.adaptive.LocalTrueHubWindow
import com.imnotndesh.truehub.ui.components.CollapsingScreen
import com.imnotndesh.truehub.ui.components.LoadingScreen
import com.imnotndesh.truehub.ui.components.expressive.ExpressiveSection
import com.imnotndesh.truehub.ui.components.expressive.FloatingActionToolbar
import com.imnotndesh.truehub.ui.components.expressive.ToolbarAction
import com.imnotndesh.truehub.ui.components.expressive.ToolbarActionEmphasis

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BootEnvironmentsScreen(
    manager: TrueNASApiManager,
    onNavigateBack: () -> Unit = {},
    onNavigateToDetail: (String) -> Unit = {}
) {
    val vm: BootEnvironmentsViewModel = hiltViewModel()
    val uiState by vm.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var cloneSourceId by remember { mutableStateOf<String?>(null) }
    var destroyTargetId by remember { mutableStateOf<String?>(null) }
    val window = LocalTrueHubWindow.current
    var selectedEnvId by rememberSaveable { mutableStateOf<String?>(null) }
    val showDetail = window.isAtLeastExpanded && selectedEnvId != null

    LaunchedEffect(Unit) { vm.loadEnvironments() }

    LaunchedEffect(uiState.actionMessage) {
        uiState.actionMessage?.let {
            snackbarHostState.showSnackbar(it)
            vm.clearActionMessage()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        ListDetailLayout(
            showDetail = showDetail,
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            list = {
                Box(modifier = Modifier.fillMaxSize()) {
                    CollapsingScreen(
                        title = "Boot Environments",
                        subtitle = "${uiState.environments.size} environments",
                        onBack = onNavigateBack,
                        error = uiState.error,
                        onDismissError = { vm.clearError() },
                        onRefresh = { vm.refresh() },
                        refreshing = uiState.isRefreshing,
                        bottomBar = {
                            FloatingActionToolbar(
                                listOf(
                                    ToolbarAction(
                                        icon = Icons.Default.Refresh,
                                        contentDescription = "Refresh",
                                        onClick = { vm.refresh() }
                                    ),
                                    ToolbarAction(
                                        icon = Icons.Default.Add,
                                        contentDescription = "Clone environment",
                                        onClick = {
                                            cloneSourceId = uiState.environments.firstOrNull()?.id
                                        },
                                        enabled = uiState.environments.isNotEmpty() && !uiState.isActing,
                                        emphasis = ToolbarActionEmphasis.Primary
                                    )
                                )
                            )
                        },
                        lazyContent = {
                            item {
                                Box(Modifier.padding(horizontal = 20.dp)) {
                                    ExpressiveSection(
                                        title = "Environments",
                                        icon = Icons.Default.PowerSettingsNew
                                    ) {}
                                }
                            }
                            when {
                                uiState.isLoading && uiState.environments.isEmpty() -> item {
                                    Box(Modifier.fillParentMaxHeight(0.6f)) {
                                        LoadingScreen("Loading boot environments...")
                                    }
                                }
                                uiState.environments.isEmpty() -> item {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(32.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Text(
                                            "No boot environments found.",
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Spacer(Modifier.size(16.dp))
                                        OutlinedButton(onClick = { vm.refresh() }) {
                                            Icon(Icons.Default.Refresh, null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("Retry")
                                        }
                                    }
                                }
                                else -> items(uiState.environments, key = { it.id ?: it.created ?: it.hashCode() }) { env ->
                                    Box(Modifier.padding(horizontal = 20.dp, vertical = 6.dp)) {
                                        BootEnvironmentCard(
                                            env = env,
                                            isActing = uiState.isActing,
                                            onClick = { onNavigateToDetail(env.id.orEmpty()) },
                                            onActivate = { vm.activate(env.id.orEmpty()) },
                                            onKeepChange = { value -> vm.keep(env.id.orEmpty(), value) },
                                            onClone = { cloneSourceId = env.id },
                                            onDestroy = { destroyTargetId = env.id }
                                        )
                                    }
                                }
                            }
                        }
                    )
                }
            },
            detail = {
                selectedEnvId?.let { envId ->
                    BootEnvironmentDetailScreen(
                        manager = manager,
                        environmentId = envId,
                        onNavigateBack = { selectedEnvId = null }
                    )
                }
            }
        )
    }

    cloneSourceId?.let { source ->
        CloneDialog(
            sourceId = source,
            onDismiss = { cloneSourceId = null },
            onConfirm = { target ->
                vm.clone(source, target)
                cloneSourceId = null
            }
        )
    }

    destroyTargetId?.let { id ->
        AlertDialog(
            onDismissRequest = { destroyTargetId = null },
            title = { Text("Destroy environment?") },
            text = { Text("Permanently destroy boot environment \"$id\"? This cannot be undone.") },
            confirmButton = {
                TextButton(onClick = {
                    vm.destroy(id)
                    destroyTargetId = null
                }) { Text("Destroy") }
            },
            dismissButton = {
                TextButton(onClick = { destroyTargetId = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun BootEnvironmentCard(
    env: System.BootEnvironmentQueryResultItem,
    isActing: Boolean,
    onClick: () -> Unit,
    onActivate: () -> Unit,
    onKeepChange: (Boolean) -> Unit,
    onClone: () -> Unit,
    onDestroy: () -> Unit
) {
    val isActive = env.active == true
    val keep = env.keep == true
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (isActive) Icons.Default.CheckCircle else Icons.Default.PowerSettingsNew,
                    contentDescription = if (isActive) "Active" else null,
                    tint = if (isActive) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = env.id ?: "Unknown",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    env.used?.let {
                        Text(
                            text = it,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (isActive) {
                    Text(
                        text = "RUNNING",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    enabled = !isActing && !isActive && env.canActivate == true,
                    onClick = onActivate,
                    shape = RoundedCornerShape(14.dp)
                ) { Text("Activate") }

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .toggleable(
                            value = keep,
                            enabled = !isActing,
                            role = Role.Switch,
                            onValueChange = onKeepChange
                        ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Keep",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = keep,
                        enabled = !isActing,
                        onCheckedChange = null
                    )
                }

                IconButton(
                    enabled = !isActing,
                    onClick = onClone,
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = "Clone",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                IconButton(
                    enabled = !isActing && !isActive,
                    onClick = onDestroy,
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Destroy",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
private fun CloneDialog(
    sourceId: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var target by remember(sourceId) { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Clone Environment") },
        text = {
            Column {
                Text(
                    "Source: $sourceId. Choose a name for the new boot environment.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.size(12.dp))
                OutlinedTextField(
                    value = target,
                    onValueChange = { target = it },
                    label = { Text("New environment name") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(enabled = target.isNotBlank(), onClick = { onConfirm(target.trim()) }) {
                Text("Clone")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
