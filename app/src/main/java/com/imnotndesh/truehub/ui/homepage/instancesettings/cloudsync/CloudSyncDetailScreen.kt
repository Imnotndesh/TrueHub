package com.imnotndesh.truehub.ui.homepage.instancesettings.cloudsync
import com.imnotndesh.truehub.ui.components.expressive.DetailHeroIcon
import com.imnotndesh.truehub.ui.components.expressive.DetailHeroCard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.imnotndesh.truehub.data.ApiResult
import com.imnotndesh.truehub.data.api.TrueNASApiManager
import com.imnotndesh.truehub.data.models.Cloudsync
import com.imnotndesh.truehub.ui.components.CascadeItem
import com.imnotndesh.truehub.ui.components.CollapsingScreen
import com.imnotndesh.truehub.ui.components.ExpressiveIconButton
import com.imnotndesh.truehub.ui.components.LoadingScreen
import kotlinx.coroutines.launch

@Composable
fun CloudSyncDetailScreen(
    manager: TrueNASApiManager,
    taskId: Int,
    onNavigateBack: () -> Unit = {},
    onNavigateToEdit: (Int) -> Unit = {}
) {
    var task by remember { mutableStateOf<Cloudsync.Entry?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    fun reload() {
        scope.launch {
            isLoading = true
            error = null
            when (val result = manager.cloudsync.getTask(taskId)) {
                is ApiResult.Success -> task = result.data
                is ApiResult.Error -> error = result.message
                else -> Unit
            }
            isLoading = false
        }
    }

    LaunchedEffect(taskId) { reload() }

    CollapsingScreen(
        title = task?.description?.ifBlank { null } ?: "Task $taskId",
        subtitle = "Cloud Sync Task",
        onBack = onNavigateBack,
        error = error,
        onDismissError = { error = null },
        headerTrailing = {
            if (task != null) {
                ExpressiveIconButton(
                    onClick = { onNavigateToEdit(taskId) },
                    icon = Icons.Default.Edit,
                    contentDescription = "Edit task"
                )
            }
        },
        content = {
            if (isLoading) {
                Box(Modifier.fillMaxWidth().height(320.dp)) {
                    LoadingScreen("Loading cloud sync task")
                }
            } else {
                CascadeItem(index = 0) {
                DetailHeroCard(
                    title = task?.description?.ifBlank { null } ?: "Task $taskId",
                    leading = { DetailHeroIcon(icon = Icons.Default.Cloud) },
                    trailing = {
                        if (task != null) {
                            ExpressiveIconButton(
                                onClick = { onNavigateToEdit(taskId) },
                                icon = Icons.Default.Edit,
                                contentDescription = "Edit task"
                            )
                        }
                    }
                )
                }
                CascadeItem(index = 1) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(
                            Icons.Default.Cloud,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            "Task",
                            modifier = Modifier.semantics { heading() },
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    InfoRow(label = "Description", value = task?.description?.ifBlank { null } ?: "—")
                    TaskDivider()
                    InfoRow(label = "Path", value = task?.path ?: "—")
                    TaskDivider()
                    InfoRow(label = "Direction", value = task?.direction ?: "—")
                    TaskDivider()
                    InfoRow(label = "Transfer Mode", value = task?.transferMode ?: "—")
                    TaskDivider()
                    InfoRow(label = "Enabled", value = if (task?.enabled == true) "Yes" else "No")
                }
                }
            }
        }
    )
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
private fun TaskDivider() {
    HorizontalDivider(
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
    )
}
