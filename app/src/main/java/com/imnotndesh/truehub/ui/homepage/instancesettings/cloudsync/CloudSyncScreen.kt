package com.imnotndesh.truehub.ui.homepage.instancesettings.cloudsync

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.imnotndesh.truehub.data.api.TrueNASApiManager
import com.imnotndesh.truehub.data.models.Cloudsync
import com.imnotndesh.truehub.ui.adaptive.ListDetailLayout
import com.imnotndesh.truehub.ui.adaptive.LocalTrueHubWindow
import com.imnotndesh.truehub.ui.components.CascadeItem
import com.imnotndesh.truehub.ui.components.CollapsingScreen
import com.imnotndesh.truehub.ui.components.ToastManager
import com.imnotndesh.truehub.ui.components.expressive.ActionFab
import com.imnotndesh.truehub.ui.components.expressive.ExpressiveInfoCard
import com.imnotndesh.truehub.ui.components.expressive.ExpressiveSection
import com.imnotndesh.truehub.ui.components.expressive.ExpressiveStatusText
import com.imnotndesh.truehub.ui.components.expressive.StatusTone

@Composable
fun CloudSyncScreen(
    manager: TrueNASApiManager,
    onNavigateBack: () -> Unit = {},
    onNavigateToDetail: (Int) -> Unit = {},
    onNavigateToCreate: () -> Unit = {},
    onNavigateToEdit: (Int) -> Unit = {}
) {
    val viewModel: CloudSyncViewModel = hiltViewModel()
    val state by viewModel.uiState.collectAsState()
    var pendingDelete by remember { mutableStateOf<Cloudsync.Entry?>(null) }
    var selectedTaskId by rememberSaveable { mutableStateOf<Int?>(null) }
    val window = LocalTrueHubWindow.current
    val showDetail = window.isAtLeastExpanded && selectedTaskId != null

    LaunchedEffect(state.deleted) {
        if (state.deleted) {
            ToastManager.showSuccess("Task deleted")
            viewModel.clearDeleted()
        }
    }

    LaunchedEffect(Unit) { viewModel.loadTasks() }

    ListDetailLayout(
        showDetail = showDetail,
        modifier = Modifier.fillMaxSize(),
        list = {
            CollapsingScreen(
                title = "Cloud Sync",
                subtitle = "Backup and sync tasks",
                onBack = onNavigateBack,
                error = state.error,
                onDismissError = { viewModel.dismissError() },
                onRefresh = { viewModel.refresh() },
                refreshing = state.isLoading,
                fab = {
                    ActionFab(
                        onClick = onNavigateToCreate,
                        icon = Icons.Default.Add,
                        contentDescription = "New cloud sync task"
                    )
                },
                lazyContent = {
                    item(key = "beta") {
                        Box(Modifier.padding(horizontal = 20.dp)) {
                            CascadeItem(index = 0) { CloudSyncBetaBanner() }
                        }
                    }
                    if (state.tasks.isEmpty() && !state.isLoading) {
                        item(key = "empty") {
                            Box(
                                modifier = Modifier.fillParentMaxHeight(0.6f).fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.Default.Cloud,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(48.dp)
                                    )
                                    Spacer(Modifier.height(12.dp))
                                    Text(
                                        text = "No cloud sync tasks",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    } else {
                        item(key = "tasks") {
                            Box(Modifier.padding(horizontal = 20.dp, vertical = 6.dp)) {
                            CascadeItem(index = 1) {
                                ExpressiveSection(title = "Tasks", icon = Icons.Default.Cloud) {
                                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                        state.tasks.forEach { task ->
                                            CloudSyncTaskCard(
                                                task = task,
                                                onClick = { task.id?.let { onNavigateToDetail(it) } },
                                                onDelete = { pendingDelete = task }
                                            )
                                        }
                                    }
                                }
                            }
                            }
                        }
                    }
                }
            )
        },
        detail = {
            selectedTaskId?.let { taskId ->
                CloudSyncDetailScreen(
                    manager = manager,
                    taskId = taskId,
                    onNavigateBack = { selectedTaskId = null },
                    onNavigateToEdit = onNavigateToEdit
                )
            }
        }
    )

    pendingDelete?.let { task ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Delete task?") },
            text = { Text("This removes the cloud sync task configuration.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        task.id?.let(viewModel::deleteTask)
                        pendingDelete = null
                    }
                ) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun CloudSyncTaskCard(
    task: Cloudsync.Entry,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val enabled = task.enabled == true
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Cloud,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp)
            )
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.description?.ifBlank { null } ?: "Task ${task.id}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = listOfNotNull(task.direction, task.path).joinToString(" · ").ifBlank { "—" },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(6.dp))
                ExpressiveStatusText(
                    label = if (enabled) "Enabled" else "Disabled",
                    tone = if (enabled) StatusTone.POSITIVE else StatusTone.NEUTRAL
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete task",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
private fun CloudSyncBetaBanner() {
    ExpressiveInfoCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Science,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(12.dp))
            Text(
                text = "Cloud Sync is in beta. Some providers and options may be incomplete.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
