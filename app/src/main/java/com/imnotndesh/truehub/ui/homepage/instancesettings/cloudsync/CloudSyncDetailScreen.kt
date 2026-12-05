package com.imnotndesh.truehub.ui.homepage.instancesettings.cloudsync

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Edit
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.imnotndesh.truehub.data.ApiResult
import com.imnotndesh.truehub.data.api.TrueNASApiManager
import com.imnotndesh.truehub.data.models.Cloudsync
import com.imnotndesh.truehub.ui.components.CascadeItem
import com.imnotndesh.truehub.ui.components.CollapsingScreen
import com.imnotndesh.truehub.ui.components.LoadingScreen
import com.imnotndesh.truehub.ui.components.expressive.DetailHeroCard
import com.imnotndesh.truehub.ui.components.expressive.DetailHeroIcon
import com.imnotndesh.truehub.ui.components.expressive.ExpressiveDivider
import com.imnotndesh.truehub.ui.components.expressive.ExpressiveInfoCard
import com.imnotndesh.truehub.ui.components.expressive.ExpressiveSection
import com.imnotndesh.truehub.ui.components.expressive.FloatingActionToolbar
import com.imnotndesh.truehub.ui.components.expressive.InfoRow
import com.imnotndesh.truehub.ui.components.expressive.ToolbarAction
import com.imnotndesh.truehub.ui.components.expressive.ToolbarActionEmphasis
import kotlinx.coroutines.launch

@Composable
fun CloudSyncDetailScreen(
    manager: TrueNASApiManager,
    taskId: Int,
    onNavigateBack: () -> Unit = {},
    onNavigateToEdit: (Int) -> Unit = {}
) {
    val cacheKey = "instance-settings/cloud-sync-detail/$taskId"
    val cached = remember(taskId) { manager.contentCache.get<Cloudsync.Entry>(cacheKey) }
    var task by remember { mutableStateOf(cached) }
    var isLoading by remember { mutableStateOf(cached == null) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    fun reload() {
        scope.launch {
            isLoading = true
            error = null
            manager.contentCache.invalidate(cacheKey)
            when (val result = manager.cloudsync.getTask(taskId)) {
                is ApiResult.Success -> {
                    task = result.data
                    manager.contentCache.put(cacheKey, result.data)
                }
                is ApiResult.Error -> error = result.message
                else -> Unit
            }
            isLoading = false
        }
    }

    LaunchedEffect(taskId) {
        if (cached == null) reload()
    }

    CollapsingScreen(
        title = task?.description?.ifBlank { null } ?: "Task $taskId",
        subtitle = "Cloud Sync Task",
        onBack = onNavigateBack,
        error = error,
        onDismissError = { error = null },
        bottomBar = {
            if (task != null) {
                FloatingActionToolbar(
                    actions = listOf(
                        ToolbarAction(
                            icon = Icons.Default.Edit,
                            contentDescription = "Edit task",
                            onClick = { onNavigateToEdit(taskId) },
                            emphasis = ToolbarActionEmphasis.Primary
                        )
                    )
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
                        leading = { DetailHeroIcon(icon = Icons.Default.Cloud) }
                    )
                }
                CascadeItem(index = 1) {
                    ExpressiveSection(title = "Task", icon = Icons.Default.Cloud) {
                        ExpressiveInfoCard {
                            InfoRow(label = "Description", value = task?.description?.ifBlank { null } ?: "—")
                            ExpressiveDivider()
                            InfoRow(label = "Path", value = task?.path ?: "—")
                            ExpressiveDivider()
                            InfoRow(label = "Direction", value = task?.direction ?: "—")
                            ExpressiveDivider()
                            InfoRow(label = "Transfer Mode", value = task?.transferMode ?: "—")
                            ExpressiveDivider()
                            InfoRow(label = "Enabled", value = if (task?.enabled == true) "Yes" else "No")
                        }
                    }
                }
            }
        }
    )
}
