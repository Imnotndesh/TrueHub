package com.imnotndesh.truehub.ui.services.apps.details.marketplace

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.imnotndesh.truehub.R
import com.imnotndesh.truehub.data.ApiResult
import com.imnotndesh.truehub.data.api.TrueNASApiManager
import com.imnotndesh.truehub.data.helpers.JobRepository
import com.imnotndesh.truehub.data.models.Apps
import com.imnotndesh.truehub.ui.components.CascadeItem
import com.imnotndesh.truehub.ui.components.CollapsingScreen
import com.imnotndesh.truehub.ui.components.HtmlDescription
import com.imnotndesh.truehub.ui.components.InAppWebViewDialog
import com.imnotndesh.truehub.ui.components.expressive.ExpressiveDivider
import com.imnotndesh.truehub.ui.components.expressive.ExpressiveInfoCard
import com.imnotndesh.truehub.ui.components.expressive.ExpressiveSection
import com.imnotndesh.truehub.ui.components.expressive.InfoRow
import com.imnotndesh.truehub.ui.homepage.instancesettings.boot.formatBytes
import com.imnotndesh.truehub.ui.services.apps.AppsScreenViewModel
import com.imnotndesh.truehub.ui.services.apps.details.appdetails.AppDetailsViewModel
import com.imnotndesh.truehub.ui.utils.ScreenshotViewer
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MarketplaceAppDetailsScreen(
    manager: TrueNASApiManager,
    app: Apps.AppAvailableItem,
    onNavigateBack: () -> Unit,
    onInstallClick: (String, String) -> Unit,
    onUninstallSuccess: () -> Unit = {}
) {
    val context = LocalContext.current

    val appsViewModel: AppsScreenViewModel = hiltViewModel()
    var activeScreenshotIndex by remember { mutableStateOf<Int?>(null) }
    val appDetailsViewModel: AppDetailsViewModel = hiltViewModel()

    val deletionJobId by appDetailsViewModel.deletionJobId.collectAsStateWithLifecycle()
    val activeJobs by JobRepository.activeJobs.collectAsStateWithLifecycle()
    val currentDeletionJob = deletionJobId?.let { activeJobs[it] }
    val deletionError by appDetailsViewModel.deletionError.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showUninstallDialog by remember { mutableStateOf(false) }
    var webUrl by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(currentDeletionJob?.state) {
        when (currentDeletionJob?.state) {
            "SUCCESS" -> onUninstallSuccess()
            "FAILED", "ABORTED" -> appDetailsViewModel.reportDeletionFailure(
                "Uninstall failed. Please try again."
            )
        }
    }
    LaunchedEffect(deletionError) {
        deletionError?.let {
            snackbarHostState.showSnackbar(it)
            appDetailsViewModel.clearDeletionError()
        }
    }

    LaunchedEffect(app.name) {
        delay(1500.milliseconds)
        appsViewModel.preloadCatalogDetails(app.name, app.train)
    }

    var availableAppStorage by remember { mutableStateOf<Long?>(null) }
    var availableStorageLoading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        when (val result = manager.apps.getAvailableSpaceWithResult()) {
            is ApiResult.Success -> availableAppStorage = result.data
            else -> availableAppStorage = null
        }
        availableStorageLoading = false
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { _ ->
        CollapsingScreen(
            title = app.title.ifBlank { app.name },
            subtitle = "${app.catalog ?: "Marketplace"} · ${app.train}",
            onBack = onNavigateBack,
            titleLeading = { AppIcon(app = app, size = 64.dp) },
            heroContent = if (!app.screenshots.isNullOrEmpty()) {
                {
                    FeatureScreenshots(
                        screenshots = app.screenshots,
                        onScreenshotClick = { activeScreenshotIndex = it }
                    )
                }
            } else null,
            lazyContent = {
                if (!app.categories.isNullOrEmpty()) {
                    item {
                        MarketplaceCascadeItem(index = 0) {
                            CategoriesRow(categories = app.categories)
                        }
                    }
                }

                item {
                    MarketplaceCascadeItem(index = 1) {
                        AppActionSection(
                            isInstalled = app.installed,
                            isDeleting = currentDeletionJob != null,
                            onInstallClick = { onInstallClick(app.name, app.train) },
                            onUninstallClick = { showUninstallDialog = true },
                            onInstallAnotherClick = { onInstallClick(app.name, app.train) }
                        )
                    }
                }

                item {
                    MarketplaceCascadeItem(index = 2) {
                        AppStatsCard(app = app)
                    }
                }

                item {
                    MarketplaceCascadeItem(index = 3) {
                        ExpressiveSection(
                            title = "About this app",
                            icon = Icons.Default.Description
                        ) {
                            ExpressiveInfoCard {
                                HtmlDescription(
                                    html = app.description,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }

                item {
                    MarketplaceCascadeItem(index = 4) {
                        TechnicalDetailsSection(
                            app = app,
                            onOpenHomepage = { webUrl = it }
                        )
                    }
                }

                item {
                    MarketplaceCascadeItem(index = 5) {
                        StorageSection(
                            availableBytes = availableAppStorage,
                            isLoading = availableStorageLoading
                        )
                    }
                }

                if (app.maintainers.isNotEmpty()) {
                    item {
                        MarketplaceCascadeItem(index = 6) {
                            MaintainersSection(maintainers = app.maintainers)
                        }
                    }
                }

                if (!app.app_readme.isNullOrBlank()) {
                    item {
                        MarketplaceCascadeItem(index = 7) {
                            ExpressiveSection(
                                title = "Application documentation",
                                icon = Icons.AutoMirrored.Filled.MenuBook
                            ) {
                                ExpressiveInfoCard {
                                    HtmlDescription(
                                        html = app.app_readme,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }
                }
            }
        )
    }

    if (activeScreenshotIndex != null && !app.screenshots.isNullOrEmpty()) {
        ScreenshotViewer(
            screenshots = app.screenshots,
            initialIndex = activeScreenshotIndex!!,
            onDismiss = { activeScreenshotIndex = null }
        )
    }

    webUrl?.let { url ->
        InAppWebViewDialog(url = url, onDismiss = { webUrl = null })
    }

    if (showUninstallDialog) {
        AlertDialog(
            onDismissRequest = { showUninstallDialog = false },
            title = { Text("Uninstall ${app.title.ifBlank { app.name }}?") },
            text = {
                Text("This removes the application and its configuration. This cannot be undone.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showUninstallDialog = false
                        appDetailsViewModel.deleteApp(context = context, appName = app.name)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) { Text("Uninstall") }
            },
            dismissButton = {
                TextButton(onClick = { showUninstallDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun MarketplaceCascadeItem(
    index: Int,
    content: @Composable ColumnScope.() -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp)
    ) {
        CascadeItem(index = index, content = content)
    }
}

@Composable
private fun CategoriesRow(categories: List<String>) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        categories.forEach { category ->
            SuggestionChip(
                onClick = {},
                label = { Text(category.replaceFirstChar { it.uppercase() }) },
                colors = SuggestionChipDefaults.suggestionChipColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                    labelColor = MaterialTheme.colorScheme.onSecondaryContainer
                ),
                border = null,
                shape = RoundedCornerShape(12.dp)
            )
        }
    }
}

@Composable
private fun AppIcon(app: Apps.AppAvailableItem, size: Dp) {
    val context = LocalContext.current
    val cornerRadius = size * 0.22f

    Box(
        modifier = Modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        if (!app.icon_url.isNullOrBlank()) {
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(app.icon_url)
                    .crossfade(true)
                    .build(),
                contentDescription = "${app.title} icon",
                contentScale = ContentScale.Fit,
                alignment = Alignment.Center,
                placeholder = painterResource(id = R.drawable.missing_app_icon),
                error = painterResource(id = R.drawable.missing_app_icon),
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(cornerRadius))
            )
        } else {
            Image(
                painter = painterResource(id = R.drawable.missing_app_icon),
                contentDescription = "${app.title} default icon",
                colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onSurfaceVariant),
                modifier = Modifier.size(size * 0.5f)
            )
        }
    }
}

@Composable
private fun AppStatsCard(app: Apps.AppAvailableItem) {
    ExpressiveInfoCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            StatBlock(
                label = "Version",
                value = shortVersion(app.latest_human_version ?: app.latest_version ?: "N/A"),
                modifier = Modifier.weight(1f)
            )
            StatDivider()
            StatBlock(
                label = "Updated",
                value = formattedUpdateDate(app.lastUpdateString),
                modifier = Modifier.weight(1f)
            )
            StatDivider()
            StatBlock(
                label = "Train",
                value = app.train.replaceFirstChar { it.uppercase() },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun StatBlock(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun StatDivider() {
    Box(
        modifier = Modifier
            .height(36.dp)
            .width(1.dp)
            .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
    )
}

@Composable
private fun FeatureScreenshots(
    screenshots: List<String>,
    onScreenshotClick: (Int) -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { screenshots.size })
    val screenHeight = LocalConfiguration.current.screenHeightDp.dp
    val mediaHeight = (screenHeight * 0.46f).coerceIn(300.dp, 460.dp)
    val backgroundColor = MaterialTheme.colorScheme.background

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(mediaHeight)
    ) {
        HorizontalPager(
            state = pagerState,
            key = { it },
            beyondViewportPageCount = 1,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(screenshots[page])
                    .crossfade(true)
                    .build(),
                contentDescription = "App Screenshot",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clickable { onScreenshotClick(page) }
            )
        }

        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .height(150.dp)
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0f to backgroundColor,
                            0.45f to backgroundColor.copy(alpha = 0.65f),
                            1f to Color.Transparent
                        )
                    )
                )
        )

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(96.dp)
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0f to Color.Transparent,
                            1f to backgroundColor
                        )
                    )
                )
        )

        if (screenshots.size > 1) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 20.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                screenshots.indices.forEach { index ->
                    val selected = pagerState.currentPage == index
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 3.dp)
                            .size(if (selected) 8.dp else 6.dp)
                            .clip(CircleShape)
                            .background(
                                if (selected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                            )
                    )
                }
            }
        }
    }
}

@Composable
private fun TechnicalDetailsSection(
    app: Apps.AppAvailableItem,
    onOpenHomepage: (String) -> Unit
) {
    ExpressiveSection(title = "Technical details", icon = Icons.Default.Info) {
        ExpressiveInfoCard {
            InfoRow(label = "App ID", value = app.name)
            if (app.tagsString.isNotBlank()) {
                ExpressiveDivider()
                InfoRow(label = "Tags", value = app.tagsString)
            }
            if (app.home.isNotBlank()) {
                ExpressiveDivider()
                HomepageRow(url = app.home, onClick = { onOpenHomepage(app.home) })
            }
            if (app.healthy == false && !app.healthy_error.isNullOrBlank()) {
                ExpressiveDivider()
                Text(
                    text = app.healthy_error,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
private fun HomepageRow(url: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Homepage",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.4f)
        )
        Row(
            modifier = Modifier.weight(0.6f),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = url,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.End,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun StorageSection(
    availableBytes: Long?,
    isLoading: Boolean
) {
    ExpressiveSection(title = "Available app storage", icon = Icons.Default.Folder) {
        ExpressiveInfoCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Folder,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Space in the apps pool consumable by applications",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (isLoading) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Checking available space…",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else if (availableBytes == null) {
                Text(
                    text = "Unable to retrieve available space",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                val reference = APPS_POOL_REFERENCE_BYTES.coerceAtLeast(availableBytes)
                val fillFraction = (availableBytes.toFloat() / reference).coerceIn(0f, 1f)
                val barColor = storageBarColor(availableBytes = availableBytes)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = formatBytes(availableBytes),
                        style = MaterialTheme.typography.headlineSmall,
                        color = barColor
                    )
                    Text(
                        text = "available",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { fillFraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = barColor,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.5f)
                )
            }
        }
    }
}

@Composable
private fun MaintainersSection(maintainers: List<Apps.Maintainer>) {
    ExpressiveSection(title = "Maintainers", icon = Icons.Default.Person) {
        ExpressiveInfoCard {
            maintainers.forEachIndexed { index, maintainer ->
                if (index > 0) ExpressiveDivider()
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = maintainer.name,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        val contact = maintainer.email ?: maintainer.url
                        if (!contact.isNullOrBlank()) {
                            Text(
                                text = contact,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AppActionSection(
    isInstalled: Boolean,
    isDeleting: Boolean,
    onInstallClick: () -> Unit,
    onUninstallClick: () -> Unit,
    onInstallAnotherClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (!isInstalled) {
            Button(
                onClick = onInstallClick,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                Icon(Icons.Default.Download, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Install Application", style = MaterialTheme.typography.labelLarge)
            }
        } else {
            OutlinedButton(
                onClick = onUninstallClick,
                shape = RoundedCornerShape(16.dp),
                enabled = !isDeleting,
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                ),
                border = BorderStroke(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.error.copy(alpha = 0.5f)
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(54.dp)
            ) {
                if (isDeleting) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Uninstalling...")
                } else {
                    Icon(Icons.Default.DeleteOutline, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Uninstall")
                }
            }

            Button(
                onClick = onInstallAnotherClick,
                shape = RoundedCornerShape(16.dp),
                enabled = !isDeleting,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                ),
                modifier = Modifier
                    .weight(1.2f)
                    .height(54.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Install Another", maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FlowRow(
    modifier: Modifier = Modifier,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.Start,
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    content: @Composable () -> Unit
) {
    Layout(
        content = content,
        modifier = modifier
    ) { measurables, constraints ->
        val placeables = measurables.map { it.measure(constraints.copy(minWidth = 0, minHeight = 0)) }
        val rows = mutableListOf<List<Placeable>>()
        var currentRow = mutableListOf<Placeable>()
        var currentWidth = 0

        placeables.forEach { placeable ->
            if (currentWidth + placeable.width > constraints.maxWidth && currentRow.isNotEmpty()) {
                rows.add(currentRow)
                currentRow = mutableListOf()
                currentWidth = 0
            }
            currentRow.add(placeable)
            currentWidth += placeable.width + horizontalArrangement.spacing.roundToPx()
        }
        if (currentRow.isNotEmpty()) rows.add(currentRow)

        val rowHeights = rows.map { row -> row.maxOfOrNull { it.height } ?: 0 }
        val totalHeight = rowHeights.sum() + verticalArrangement.spacing.roundToPx() * (rows.size - 1)

        layout(constraints.maxWidth, totalHeight.coerceAtMost(constraints.maxHeight)) {
            var y = 0
            rows.forEachIndexed { index, row ->
                var x = 0
                row.forEach { placeable ->
                    placeable.placeRelative(x, y)
                    x += placeable.width + horizontalArrangement.spacing.roundToPx()
                }
                y += rowHeights[index] + verticalArrangement.spacing.roundToPx()
            }
        }
    }
}

private fun shortVersion(raw: String): String {
    val trimmed = raw.trim()
    return if (trimmed.length > 6) trimmed.take(6) + "…" else trimmed
}

private fun formattedUpdateDate(raw: String): String {
    val value = raw.toLongOrNull() ?: return raw
    val millis = if (value < 100_000_000_000L) value * 1000 else value
    return runCatching {
        java.text.SimpleDateFormat("MMM d, yyyy", java.util.Locale.getDefault())
            .format(java.util.Date(millis))
    }.getOrDefault(raw)
}

private const val APPS_POOL_REFERENCE_BYTES: Long = 1L shl 40

@Composable
private fun storageBarColor(availableBytes: Long): Color {
    return when {
        availableBytes <= 10L shl 30 -> MaterialTheme.colorScheme.error
        availableBytes <= 20L shl 30 -> MaterialTheme.colorScheme.tertiary
        else -> MaterialTheme.colorScheme.primary
    }
}
