package com.imnotndesh.truehub.ui.homepage.instancesettings.appimages

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.imnotndesh.truehub.data.ApiResult
import com.imnotndesh.truehub.data.api.TrueNASApiManager
import com.imnotndesh.truehub.data.models.Apps
import com.imnotndesh.truehub.ui.components.CollapsingScreen
import com.imnotndesh.truehub.ui.components.LoadingScreen
import kotlinx.coroutines.launch

@Composable
fun IxVolumeListScreen(
    manager: TrueNASApiManager,
    onNavigateBack: () -> Unit = {}
) {
    val cached = remember { manager.contentCache.get<List<Apps.AppIxVolumeQueryResultItem>>(IX_VOLUMES_CACHE_KEY) }
    var volumes by remember { mutableStateOf(cached) }
    var isLoading by remember { mutableStateOf(cached == null) }
    var error by remember { mutableStateOf<String?>(null) }
    val appScope = rememberCoroutineScope()

    suspend fun load() {
        isLoading = true
        error = null
        manager.contentCache.invalidate(IX_VOLUMES_CACHE_KEY)
        when (val result = manager.apps.queryIxVolumesWithResult()) {
            is ApiResult.Success -> {
                volumes = result.data
                manager.contentCache.put(IX_VOLUMES_CACHE_KEY, result.data)
            }
            is ApiResult.Error -> error = result.message ?: "Failed to load iX volumes"
            is ApiResult.Loading -> {}
        }
        isLoading = false
    }

    LaunchedEffect(Unit) {
        if (cached == null) load()
    }

    CollapsingScreen(
        title = "iX Volumes",
        subtitle = "${volumes?.size ?: 0} volume(s)",
        onBack = onNavigateBack,
        error = error,
        onDismissError = { error = null },
        onRefresh = { appScope.launch { load() } },
        refreshing = isLoading,
        lazyContent = {
            if (isLoading && volumes == null) {
                item {
                    Box(Modifier.fillParentMaxHeight(0.6f)) {
                        LoadingScreen("Loading iX volumes…")
                    }
                }
            } else {
                val items = volumes.orEmpty()
                if (items.isEmpty()) {
                    item {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 40.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                if (error != null) "Unable to load volumes." else "No iX volumes found.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (error != null) {
                                Spacer(Modifier.height(12.dp))
                                OutlinedButton(
                                    onClick = { appScope.launch { load() } }
                                ) { Text("Retry") }
                            }
                        }
                    }
                } else {
                    itemsIndexed(items, key = { i, _ -> "ixv_$i" }) { _, volume ->
                        IxVolumeRow(volume)
                    }
                }
            }
        }
    )
}

@Composable
private fun IxVolumeRow(volume: Apps.AppIxVolumeQueryResultItem) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Icon(
                Icons.Default.Storage,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    volume.name ?: "Unknown",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Medium
                )
                volume.appName?.let {
                    Text(
                        "App: $it",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

private const val IX_VOLUMES_CACHE_KEY = "instance-settings/ix-volumes"
