package com.imnotndesh.truehub.ui.homepage.instancesettings.appimages
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.widthIn

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
    var volumes by remember { mutableStateOf<List<Apps.AppIxVolumeQueryResultItem>?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    val appScope = rememberCoroutineScope()

    suspend fun load() {
        isLoading = true
        error = null
        when (val result = manager.apps.queryIxVolumesWithResult()) {
            is ApiResult.Success -> volumes = result.data
            is ApiResult.Error -> error = result.message ?: "Failed to load iX volumes"
            is ApiResult.Loading -> {}
        }
        isLoading = false
    }

    LaunchedEffect(Unit) { load() }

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
                                androidx.compose.material3.OutlinedButton(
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
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.Storage,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(volume.name ?: "Unknown", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Medium)
                volume.appName?.let { Text("App: $it", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            }
        }
}
