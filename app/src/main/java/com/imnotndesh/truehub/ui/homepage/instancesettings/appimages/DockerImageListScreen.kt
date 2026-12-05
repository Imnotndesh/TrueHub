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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.imnotndesh.truehub.data.ApiResult
import com.imnotndesh.truehub.ui.components.ToastManager
import com.imnotndesh.truehub.data.api.TrueNASApiManager
import com.imnotndesh.truehub.data.models.Apps
import com.imnotndesh.truehub.ui.components.CollapsingScreen
import com.imnotndesh.truehub.ui.components.LoadingScreen
import com.imnotndesh.truehub.ui.components.expressive.ActionFab
import kotlinx.coroutines.launch

@Composable
fun DockerImageListScreen(
    manager: TrueNASApiManager,
    onNavigateBack: () -> Unit = {}
) {
    val pageSize = 60
    val cached = remember { manager.contentCache.get<DockerImagesSnapshot>(DOCKER_IMAGES_CACHE_KEY) }
    var images by remember { mutableStateOf(cached?.images ?: emptyList()) }
    var isLoading by remember { mutableStateOf(cached == null) }
    var isLoadingMore by remember { mutableStateOf(false) }
    var hasMore by remember { mutableStateOf(cached?.hasMore ?: true) }
    var total by remember { mutableStateOf(cached?.total) }
    var searchQuery by remember { mutableStateOf("") }
    var rateLimit by remember { mutableStateOf(cached?.rateLimit) }
    var error by remember { mutableStateOf<String?>(null) }
    var showPullDialog by remember { mutableStateOf(false) }
    var selectedImageId by remember { mutableStateOf<String?>(null) }

    val appScope = rememberCoroutineScope()

    suspend fun loadImages(reset: Boolean) {
        val offset = if (reset) 0 else images.size
        when (val result = manager.apps.queryImagesWithResult(parseTags = true, offset = offset, limit = pageSize)) {
            is ApiResult.Success -> {
                val page = result.data
                images = if (reset) page else images + page
                hasMore = page.size >= pageSize
                if (reset) total = page.size
            }
            is ApiResult.Error -> error = result.message ?: "Failed to load images"
            is ApiResult.Loading -> {}
        }
    }

    suspend fun refresh() {
        error = null
        rateLimit = null
        isLoading = true
        manager.contentCache.invalidate(DOCKER_IMAGES_CACHE_KEY)
        loadImages(reset = true)
        when (val result = manager.apps.getDockerHubRateLimitWithResult()) {
            is ApiResult.Success -> rateLimit = result.data
            is ApiResult.Error -> error = result.message ?: "Failed to load rate limit"
            is ApiResult.Loading -> {}
        }
        isLoading = false
        manager.contentCache.put(
            DOCKER_IMAGES_CACHE_KEY,
            DockerImagesSnapshot(images = images, total = total, hasMore = hasMore, rateLimit = rateLimit)
        )
    }

    LaunchedEffect(Unit) {
        if (cached == null) refresh()
    }

    val filtered = remember(searchQuery, images) {
        if (searchQuery.isBlank()) images
        else images.filter { img ->
            val label = img.parsedRepoTags?.firstOrNull()?.completeTag
                ?: img.repoTags.firstOrNull() ?: img.id
            label.contains(searchQuery, ignoreCase = true) || img.id.contains(searchQuery, ignoreCase = true)
        }
    }

    CollapsingScreen(
        title = "Docker Images",
        subtitle = "${total ?: images.size} image(s) · ${images.size} loaded",
        onBack = onNavigateBack,
        error = error,
        onDismissError = { error = null },
        onRefresh = { appScope.launch { refresh() } },
        refreshing = isLoading,
        fab = {
            ActionFab(
                onClick = { showPullDialog = true },
                icon = Icons.Default.Add,
                contentDescription = "Pull image"
            )
        },
        lazyContent = {
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search images…") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) IconButton(onClick = { searchQuery = "" }) { Icon(Icons.Default.Clear, contentDescription = "Clear") }
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    shape = RoundedCornerShape(16.dp)
                )
            }
            rateLimit?.let { rl -> item { DockerHubRateLimitCard(rl) } }

            item {
                Text(
                    "Docker Images (${filtered.size})",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }
            when {
                isLoading && images.isEmpty() -> item {
                    Box(Modifier.fillParentMaxHeight(0.6f)) {
                        LoadingScreen("Loading images…")
                    }
                }
                filtered.isEmpty() -> item {
                    Text(
                        if (searchQuery.isBlank()) "No images found. Pull one from a registry." else "No images match your search.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                }
                else -> itemsIndexed(filtered, key = { i, image -> image.id.ifBlank { "img_$i" } }) { _, image ->
                    ImageRow(
                        image = image,
                        onDetail = { selectedImageId = image.id },
                        onDelete = { selectedImageId = image.id }
                    )
                }
            }
            if (hasMore) {
                item {
                    LaunchedEffect(filtered.size, hasMore) {
                        if (!isLoadingMore && filtered.isNotEmpty()) {
                            isLoadingMore = true
                            loadImages(reset = false)
                            isLoadingMore = false
                        }
                    }
                    Box(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
                        if (isLoadingMore) CircularProgressIndicator(modifier = Modifier.size(26.dp), strokeWidth = 2.dp)
                        else Text("Scroll for more image(s)…", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    )

    if (showPullDialog) {
        PullImageDialog(
            onSubmit = { ref ->
                showPullDialog = false
                if (ref.isNotBlank()) {
                    val reference = ref.trim()
                    ToastManager.showInfo("Pulling $reference…")
                    appScope.launch {
                        when (val result = manager.apps.pullImageWithResult(reference)) {
                            is ApiResult.Success -> ToastManager.showSuccess("Pulled $reference")
                            is ApiResult.Error -> {
                                error = result.message ?: "Pull failed"
                                ToastManager.showError(result.message ?: "Pull failed")
                            }
                            is ApiResult.Loading -> {}
                        }
                        refresh()
                    }
                }
            },
            onDismiss = { showPullDialog = false }
        )
    }

    selectedImageId?.let { id ->
        ImageDetailOrDeleteDialog(
            manager = manager,
            imageId = id,
            onDismiss = { selectedImageId = null },
            onDeleted = { selectedImageId = null; appScope.launch { refresh() } }
        )
    }
}

@Composable
private fun DockerHubRateLimitCard(rateLimit: Apps.ContainerImagesDockerhubRateLimitResult) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Docker Hub Rate Limit", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            }
            if (rateLimit.error != null) {
                Text(rateLimit.error.orEmpty(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            } else {
                rateLimit.totalPullLimit?.let { RateLimitRow("Total Pull Limit", it) }
                rateLimit.remainingPullLimit?.let {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                    RateLimitRow("Remaining Pull Limit", it)
                }
                rateLimit.totalTimeLimitInSecs?.let {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                    RateLimitRow("Resets in (secs)", it)
                }
                rateLimit.remainingTimeLimitInSecs?.let {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                    RateLimitRow("Remaining time (secs)", it)
                }
            }
        }
    }
}

@Composable
private fun RateLimitRow(label: String, value: Int) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value.toString(), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun ImageRow(image: Apps.AppImageQueryResultItem, onDetail: () -> Unit, onDelete: () -> Unit) {
    val label = image.parsedRepoTags?.firstOrNull()?.completeTag ?: image.repoTags.firstOrNull() ?: image.id.take(19)
    Card(
        onClick = onDetail,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    Icons.Default.Info,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                    Text(
                        "${formatSize(image.size)}  ·  ${if (image.dangling) "dangling" else image.id.take(19)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.DeleteOutline, contentDescription = "Delete image", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
private fun PullImageDialog(onSubmit: (String) -> Unit, onDismiss: () -> Unit) {
    var ref by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Pull Image") },
        text = {
            Column {
                Text("Enter the image reference, e.g. nginx:latest or ghcr.io/owner/repo:tag.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(value = ref, onValueChange = { ref = it }, label = { Text("Image reference") }, placeholder = { Text("nginx:latest") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = { Button(onClick = { onSubmit(ref) }, enabled = ref.isNotBlank()) { Text("Pull") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun ImageDetailOrDeleteDialog(manager: TrueNASApiManager, imageId: String, onDismiss: () -> Unit, onDeleted: () -> Unit) {
    var detail by remember { mutableStateOf<Apps.AppImageEntry?>(null) }
    var loading by remember { mutableStateOf(true) }
    var deleting by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val localScope = rememberCoroutineScope()

    LaunchedEffect(imageId) {
        when (val result = manager.apps.getImageWithResult(imageId)) {
            is ApiResult.Success -> detail = result.data
            is ApiResult.Error -> error = result.message ?: "Failed to load image"
            is ApiResult.Loading -> {}
        }
        loading = false
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Image Details") },
        text = {
            when {
                loading -> Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { CircularProgressIndicator(Modifier.size(32.dp)) }
                error != null -> Text(error.orEmpty(), color = MaterialTheme.colorScheme.error)
                detail != null -> Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    val d = detail!!
                    Text(d.parsedRepoTags?.firstOrNull()?.completeTag ?: d.repoTags.firstOrNull() ?: d.id, style = MaterialTheme.typography.titleMedium)
                    Text("ID: ${d.id}", style = MaterialTheme.typography.bodySmall, fontFamily = FontFamily.Monospace)
                    Text("Size: ${formatSize(d.size)}", style = MaterialTheme.typography.bodySmall)
                    d.created?.let { Text("Created: $it", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                    d.author?.takeIf { it.isNotBlank() }?.let { Text("Author: $it", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                    if (d.updateAvailable) Text("Update available", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                    if (d.repoTags.isNotEmpty()) Text("Tags: ${d.repoTags.joinToString(", ")}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        },
        confirmButton = {
            if (deleting) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
            else Button(onClick = {
                deleting = true
                localScope.launch {
                    when (val r = manager.apps.deleteImageWithResult(imageId, force = false)) {
                        is ApiResult.Error -> { error = r.message ?: "Delete failed"; deleting = false }
                        is ApiResult.Success -> onDeleted()
                        is ApiResult.Loading -> {}
                    }
                }
            }) { Text("Delete") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Close") } }
    )
}

private fun formatSize(bytes: Long): String {
    if (bytes <= 0) return "0 B"
    val units = arrayOf("B", "KB", "MB", "GB", "TB")
    var value = bytes.toDouble()
    var i = 0
    while (value >= 1024 && i < units.size - 1) { value /= 1024; i++ }
    return "%.1f %s".format(value, units[i])
}

private data class DockerImagesSnapshot(
    val images: List<Apps.AppImageQueryResultItem>,
    val total: Int?,
    val hasMore: Boolean,
    val rateLimit: Apps.ContainerImagesDockerhubRateLimitResult?
)

private const val DOCKER_IMAGES_CACHE_KEY = "instance-settings/docker-images"
