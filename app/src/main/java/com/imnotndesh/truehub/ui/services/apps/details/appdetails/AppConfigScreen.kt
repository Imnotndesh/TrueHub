package com.imnotndesh.truehub.ui.services.apps.details.appdetails
import com.imnotndesh.truehub.ui.components.ErrorState

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Undo
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.imnotndesh.truehub.data.api.TrueNASApiManager
import com.imnotndesh.truehub.data.helpers.JobRepository
import com.imnotndesh.truehub.ui.components.CascadeItem
import com.imnotndesh.truehub.ui.components.CollapsingScreen
import com.imnotndesh.truehub.ui.services.apps.AppsScreenViewModel
import com.imnotndesh.truehub.ui.services.apps.details.marketplace.SchemaGroupSection
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.launch

data class AppConfigPageValues (
    val appName: String = "",
    val appTrain : String = ""
)
object AppConfigEditCache {
    private val cache = mutableMapOf<String, Map<String, Any?>>()
    fun save(appName: String, state: Map<String, Any?>) {
        cache[appName] = state.toMap()
    }
    fun load(appName: String): Map<String, Any?>? = cache[appName]

    fun clear(appName: String) { cache.remove(appName) }
}
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AppConfigScreen(
    manager: TrueNASApiManager,
    appValues: AppConfigPageValues,
    onNavigateBack: () -> Unit
) {
    val viewModel: AppsScreenViewModel = hiltViewModel()
    val configState by viewModel.appConfigState.collectAsState()
    val uiState by viewModel.uiState.collectAsState()
    val scope = rememberCoroutineScope()
    val formState = remember { mutableStateMapOf<String, Any?>() }
    var formReady by remember { mutableStateOf(false) }
    var baseline by remember { mutableStateOf<Map<String, Any?>>(emptyMap()) }
    val context = LocalContext.current
    val activeJobsMap by JobRepository.activeJobs.collectAsState()
    val trackedJob = configState.saveJobId?.let { gid -> activeJobsMap[gid] }
    val editCacheKey = remember(appValues.appName, manager) {
        "${manager.boundProfileKey() ?: "unknown"}|${appValues.appName}"
    }

    LaunchedEffect(appValues.appName) {
        formReady = false
        viewModel.clearAppConfigError()
        viewModel.loadAppConfig(appValues.appName)
        viewModel.loadCatalogAppDetails(appValues.appName, appValues.appTrain)
    }
    LaunchedEffect(formReady) {
        if (!formReady) return@LaunchedEffect
        snapshotFlow { formState.toMap() }
            .debounce(500)
            .collect { snapshot ->
                AppConfigEditCache.save(editCacheKey, snapshot)
            }
    }
    LaunchedEffect(trackedJob) {
        if (trackedJob != null) {
            when (trackedJob.state.uppercase()) {
                "SUCCESS" -> {
                    AppConfigEditCache.clear(editCacheKey)
                    viewModel.clearAppConfigError()
                    onNavigateBack()
                }
                "FAILED", "ABORTED" -> {
                    viewModel.reportConfigSaveFailure(
                        trackedJob.description?.takeIf { it.isNotBlank() }
                            ?: "The update job failed."
                    )
                }
            }
        }
    }

    LaunchedEffect(uiState.catalogAppDetails, configState.config) {
        val details = uiState.catalogAppDetails ?: return@LaunchedEffect
        val liveConfig = configState.config ?: return@LaunchedEffect
        val versionKey = details.versions?.keys?.firstOrNull() ?: return@LaunchedEffect
        val versionData = details.versions[versionKey]

        formState.clear()
        flattenDefaults(versionData?.values ?: emptyMap(), formState)
        flattenDefaults(liveConfig, formState)
        baseline = formState.toMap()
        AppConfigEditCache.load(editCacheKey)?.forEach { (k, v) ->
            formState[k] = v
        }
        formReady = true
    }

    DisposableEffect(Unit) {
        onDispose { viewModel.clearCatalogAppDetails() }
    }

    val hasChanges = formReady && formState.toMap() != baseline

    Box(modifier = Modifier.fillMaxSize()) {
        CollapsingScreen(
            title = "App Configuration",
            subtitle = appValues.appName,
            onBack = onNavigateBack,
            error = configState.error,
            onDismissError = { viewModel.clearAppConfigError() },
            bottomBar = {
                if (formReady) {
                    HorizontalFloatingToolbar(
                        expanded = true,
                        content = {
                            IconButton(
                                onClick = {
                                    AppConfigEditCache.clear(editCacheKey)
                                    formState.clear()
                                    baseline.forEach { (key, value) -> formState[key] = value }
                                    onNavigateBack()
                                },
                                enabled = !configState.isSaving
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Cancel editing"
                                )
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                            IconButton(
                                onClick = {
                                    formState.clear()
                                    baseline.forEach { (key, value) -> formState[key] = value }
                                },
                                enabled = hasChanges && !configState.isSaving
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Undo,
                                    contentDescription = "Undo changes"
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            FilledIconButton(
                                onClick = {
                                    scope.launch {
                                        viewModel.updateAppConfig(
                                            context,
                                            appValues.appName,
                                            unflattenMap(formState)
                                        )
                                    }
                                },
                                enabled = !configState.isSaving &&
                                    configState.config != null &&
                                    configState.error == null,
                                colors = IconButtonDefaults.filledIconButtonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary,
                                    disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                    disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                                )
                            ) {
                                when {
                                    configState.isSaving -> CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        strokeWidth = 2.dp,
                                        color = MaterialTheme.colorScheme.onPrimary
                                    )
                                    configState.saveSuccess -> Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Saved"
                                    )
                                    configState.saveFailed -> Icon(
                                        imageVector = Icons.Default.Error,
                                        contentDescription = "Save failed, retry"
                                    )
                                    else -> Icon(
                                        imageVector = Icons.Default.Save,
                                        contentDescription = "Save changes"
                                    )
                                }
                            }
                        }
                    )
                }
            },
            lazyContent = {
                val schema = uiState.catalogAppDetails?.versions
                    ?.get(uiState.catalogAppDetails?.versions?.keys?.firstOrNull())?.schema

                when {
                    configState.isLoading || uiState.isLoadingCatalogDetails || !formReady -> {
                        item(key = "loading") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 120.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        }
                    }

                    configState.config == null && configState.error == null -> {
                        item(key = "empty") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 120.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("No configuration available")
                            }
                        }
                    }

                    configState.config == null && configState.error != null -> {
                        item(key = "error") {
                            ErrorState(
                                message = configState.error ?: "Failed to load configuration",
                                onRetry = {
                                    viewModel.clearAppConfigError()
                                    viewModel.loadAppConfig(appValues.appName)
                                }
                            )
                        }
                    }

                    else -> {
                        if (schema?.groups != null && schema.questions != null) {
                            schema.groups.forEachIndexed { groupIndex, group ->
                                val groupQuestions =
                                    schema.questions.filter { it.group == group.name }
                                if (groupQuestions.isNotEmpty()) {
                                    item(key = group.name) {
                                        CascadeItem(index = groupIndex) {
                                            SchemaGroupSection(
                                                group = group,
                                                questions = groupQuestions,
                                                formState = formState,
                                                manager = manager,
                                                modifier = Modifier.padding(
                                                    horizontal = 20.dp,
                                                    vertical = 8.dp
                                                ),
                                                flat = true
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

        if (configState.isSaving || configState.saveFailed || configState.saveJobId != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.97f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    if (configState.saveFailed) {
                        Icon(
                            imageVector = Icons.Default.Error,
                            contentDescription = "Error",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Update Failed",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = configState.saveError ?: "Unknown error occurred.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        Button(
                            onClick = { viewModel.clearAppConfigError() },
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("Dismiss")
                        }
                    } else {
                        val progressValue = (trackedJob?.progress ?: 0) / 100f
                        val progressPercent = trackedJob?.progress ?: 0
                        val stepDescription =
                            trackedJob?.description ?: "Applying configuration changes..."

                        CircularProgressIndicator(
                            progress = { progressValue },
                            modifier = Modifier.size(84.dp),
                            strokeWidth = 8.dp,
                            trackColor = MaterialTheme.colorScheme.primaryContainer
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        Text(
                            text = "Updating Application",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "$progressPercent%",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Black
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stepDescription,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }
            }
        }
    }
}

private fun flattenDefaults(source: Map<String, Any?>, target: MutableMap<String, Any?>, prefix: String = "") {
    source.forEach { (key, value) ->
        val path = if (prefix.isBlank()) key else "$prefix.$key"
        @Suppress("UNCHECKED_CAST")
        if (value is Map<*, *>) flattenDefaults(value as Map<String, Any?>, target, path)
        else target[path] = value
    }
}

private fun unflattenMap(flatMap: Map<String, Any?>): Map<String, Any?> {
    val result = mutableMapOf<String, Any?>()
    for ((key, value) in flatMap) {
        if (value == null) continue
        val parts = key.split(".")
        var currentMap = result
        for (i in 0 until parts.lastIndex) {
            val part = parts[i]
            @Suppress("UNCHECKED_CAST")
            val nextMap = currentMap[part] as? MutableMap<String, Any?>
                ?: mutableMapOf<String, Any?>().also { currentMap[part] = it }
            currentMap = nextMap
        }
        currentMap[parts.last()] = value
    }
    return result
}