package com.imnotndesh.truehub.ui.homepage.pools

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.EventRepeat
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Scanner
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ProgressIndicatorDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.imnotndesh.truehub.data.api.TrueNASApiManager
import com.imnotndesh.truehub.data.helpers.JobState
import com.imnotndesh.truehub.data.models.Storage
import com.imnotndesh.truehub.data.models.System.Pool
import com.imnotndesh.truehub.data.models.System.PoolScan
import com.imnotndesh.truehub.ui.components.CascadeItem
import com.imnotndesh.truehub.ui.components.CollapsingScreen
import com.imnotndesh.truehub.ui.components.ErrorState
import com.imnotndesh.truehub.ui.components.LoadingScreen
import com.imnotndesh.truehub.ui.components.expressive.ActionFab
import com.imnotndesh.truehub.ui.components.expressive.ExpressiveEntryCard
import com.imnotndesh.truehub.ui.components.expressive.ExpressiveInfoCard
import com.imnotndesh.truehub.ui.components.expressive.ExpressiveSection
import com.imnotndesh.truehub.ui.components.expressive.FloatingActionToolbar
import com.imnotndesh.truehub.ui.components.expressive.InfoRow
import com.imnotndesh.truehub.ui.components.expressive.StatusTone
import com.imnotndesh.truehub.ui.components.expressive.ToolbarAction
import com.imnotndesh.truehub.ui.components.expressive.ToolbarActionEmphasis
import com.imnotndesh.truehub.ui.components.expressive.color
import java.text.DecimalFormat
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun PoolDetailsScreen(
    manager: TrueNASApiManager,
    onNavigateBack: () -> Unit,
    onNavigateToFiles: (String) -> Unit
) {
    val viewModel: PoolDetailsViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()

    val successState = uiState as? PoolDetailsUiState.Success
    val pool = successState?.pool
    val poolId = pool?.id?.toLong() ?: -1L
    val scrubTask = successState?.scrubTasks?.find { it.pool == poolId }
    val jobState = scrubTask?.let { successState?.jobStates?.get("scrub_${it.id}") }

    var showCreateDialog by remember { mutableStateOf(false) }
    var taskToEdit by remember { mutableStateOf<Storage.PoolScrubQueryResponse?>(null) }
    var taskToDelete by remember { mutableStateOf<Storage.PoolScrubQueryResponse?>(null) }
    var taskToRun by remember { mutableStateOf<Storage.PoolScrubQueryResponse?>(null) }

    CollapsingScreen(
        title = pool?.name ?: "Pool Details",
        subtitle = when {
            pool == null -> "Storage pool"
            !pool.healthy -> "Degraded · ${pool.status}"
            pool.warning -> "Warning · ${pool.status}"
            else -> "Healthy · ${pool.status}"
        },
        onBack = onNavigateBack,
        onRefresh = { viewModel.refresh() },
        refreshing = successState?.isRefreshing == true,
        bottomBar = if (scrubTask != null) {
            {
                FloatingActionToolbar(
                    actions = listOf(
                        ToolbarAction(
                            icon = Icons.Default.PlayArrow,
                            contentDescription = "Run scrub now",
                            onClick = { taskToRun = scrubTask },
                            emphasis = ToolbarActionEmphasis.Primary
                        ),
                        ToolbarAction(
                            icon = Icons.Default.Edit,
                            contentDescription = "Edit scrub task",
                            onClick = { taskToEdit = scrubTask }
                        ),
                        ToolbarAction(
                            icon = Icons.Default.PowerSettingsNew,
                            contentDescription = if (scrubTask.enabled) {
                                "Disable scrub task"
                            } else {
                                "Enable scrub task"
                            },
                            onClick = {
                                val action = if (scrubTask.enabled) {
                                    Storage.PoolScrubAction.STOP
                                } else {
                                    Storage.PoolScrubAction.START
                                }
                                viewModel.switchScrubTaskState(
                                    pool?.name.orEmpty(),
                                    scrubTask.id,
                                    action
                                )
                            }
                        ),
                        ToolbarAction(
                            icon = Icons.Default.Delete,
                            contentDescription = "Delete scrub task",
                            onClick = { taskToDelete = scrubTask },
                            emphasis = ToolbarActionEmphasis.Destructive
                        )
                    )
                )
            }
        } else {
            null
        },
        fab = if (successState != null && scrubTask == null) {
            {
                ActionFab(
                    onClick = { showCreateDialog = true },
                    icon = Icons.Default.Add,
                    contentDescription = "Create scrub task"
                )
            }
        } else {
            null
        },
        content = {
            when (val state = uiState) {
                is PoolDetailsUiState.Loading -> LoadingScreen("Loading pool details...")
                is PoolDetailsUiState.Error -> ErrorState(
                    message = state.message,
                    onRetry = { viewModel.refresh() }
                )
                is PoolDetailsUiState.Success -> PoolDetailsContent(
                    pool = state.pool,
                    scrubTask = scrubTask,
                    jobState = jobState,
                    onBrowseDatasets = { onNavigateToFiles(state.pool.name) }
                )
            }
        }
    )

    if (showCreateDialog) {
        CreateScrubTaskDialog(
            poolId = poolId,
            onDismiss = { showCreateDialog = false },
            onConfirm = viewModel::createScrubTask
        )
    }

    taskToEdit?.let { task ->
        CreateScrubTaskDialog(
            poolId = poolId,
            existingTask = task,
            onDismiss = { taskToEdit = null },
            onConfirm = { updatedDetails -> viewModel.updateScrubTask(task.id.toInt(), updatedDetails) }
        )
    }

    taskToDelete?.let { task ->
        AlertDialog(
            onDismissRequest = { taskToDelete = null },
            title = { Text("Delete Scrub Task") },
            text = { Text("Are you sure you want to delete this scrub task?") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteScrubTask(task.id.toInt())
                        taskToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { taskToDelete = null }) { Text("Cancel") }
            }
        )
    }

    taskToRun?.let { task ->
        AlertDialog(
            onDismissRequest = { taskToRun = null },
            title = { Text("Run Scrub Task") },
            text = { Text("Are you sure you want to manually run the scrub task for pool '${task.pool_name}'?") },
            confirmButton = {
                Button(onClick = {
                    viewModel.runScrubTask(
                        Storage.RunPoolScrubArgs(name = task.pool_name, threshold = task.threshold)
                    )
                    taskToRun = null
                }) { Text("Run") }
            },
            dismissButton = {
                TextButton(onClick = { taskToRun = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun PoolDetailsContent(
    pool: Pool,
    scrubTask: Storage.PoolScrubQueryResponse?,
    jobState: JobState?,
    onBrowseDatasets: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        CascadeItem(index = 0) {
            PoolStorageUsageCard(pool = pool)
        }
        CascadeItem(index = 1) {
            ExpressiveEntryCard(
                icon = Icons.Default.Folder,
                title = "Browse datasets",
                onClick = onBrowseDatasets
            )
        }
        CascadeItem(index = 2) {
            PoolStatusSection(pool = pool)
        }
        pool.scan?.let { scan ->
            CascadeItem(index = 3) {
                PoolScanSection(scan = scan)
            }
        }
        CascadeItem(index = 4) {
            PoolScrubSection(scrubTask = scrubTask, jobState = jobState)
        }
    }
}

fun Long.toGigabytesString(): String {
    if (this == 0L) {
        return "0 GB"
    }

    val gibibyte = 1024.0 * 1024.0 * 1024.0
    val gbValue = this.toDouble() / gibibyte

    val decimalFormat = DecimalFormat("#.#")

    return "${decimalFormat.format(gbValue)} GB"
}

@Composable
private fun PoolStorageUsageCard(pool: Pool) {
    val size = pool.size ?: 0L
    val allocated = pool.allocated ?: 0L
    val usedPercentage = if (size > 0) allocated.toFloat() / size.toFloat() else 0f
    val progressColor = when {
        usedPercentage > 0.9f -> MaterialTheme.colorScheme.error
        usedPercentage > 0.75f -> StatusTone.WARNING.color()
        else -> MaterialTheme.colorScheme.primary
    }

    Card(
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Text(
                        text = "Storage usage",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${DecimalFormat("#.#").format(usedPercentage * 100)}%",
                        style = MaterialTheme.typography.headlineMedium,
                        color = progressColor
                    )
                }
                Text(
                    text = "${allocated.toGigabytesString()} of ${size.toGigabytesString()}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.End
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            LinearProgressIndicator(
                progress = { usedPercentage },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(16.dp)
                    .clip(RoundedCornerShape(8.dp)),
                color = progressColor,
                trackColor = MaterialTheme.colorScheme.primaryContainer,
                strokeCap = ProgressIndicatorDefaults.LinearStrokeCap
            )
            Spacer(modifier = Modifier.height(16.dp))
            InfoRow("Used", allocated.toGigabytesString())
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 12.dp),
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
            )
            InfoRow("Free", (pool.free ?: 0L).toGigabytesString())
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 12.dp),
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
            )
            InfoRow("Total", size.toGigabytesString())
        }
    }
}

@Composable
private fun PoolStatusSection(pool: Pool) {
    val statusColor = when {
        !pool.healthy -> MaterialTheme.colorScheme.error
        pool.warning -> StatusTone.WARNING.color()
        else -> StatusTone.POSITIVE.color()
    }
    val statusIcon = when {
        !pool.healthy -> Icons.Default.Error
        pool.warning -> Icons.Default.Warning
        else -> Icons.Default.CheckCircle
    }
    val statusContainer = when {
        !pool.healthy -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f)
        pool.warning -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.35f)
        else -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
    }

    ExpressiveSection(title = "Status & Health", icon = Icons.Default.Info) {
        Card(
            colors = CardDefaults.cardColors(containerColor = statusContainer),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = statusIcon,
                    contentDescription = null,
                    tint = statusColor,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = pool.status,
                        style = MaterialTheme.typography.titleMedium,
                        color = statusColor
                    )
                    if (!pool.status_detail.isNullOrEmpty()) {
                        Text(
                            text = pool.status_detail,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        ExpressiveInfoCard {
            InfoRow("Fragmentation", pool.fragmentation ?: "N/A")
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 12.dp),
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
            )
            InfoRow("Autotrim", pool.autotrim?.value ?: "N/A")
        }
    }
}

@Composable
private fun PoolScanSection(scan: PoolScan) {
    fun formatEpoch(timeMap: Map<String, Long>?): String {
        val epochSeconds = timeMap?.get("\$date")?.div(1000) ?: return "N/A"
        val dateTime = LocalDateTime.ofInstant(Instant.ofEpochSecond(epochSeconds), ZoneId.systemDefault())
        return dateTime.format(DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm"))
    }

    var targetScanProgress by remember { mutableFloatStateOf(0f) }
    val animatedScanProgress by androidx.compose.animation.core.animateFloatAsState(
        targetValue = targetScanProgress,
        animationSpec = androidx.compose.animation.core.tween(durationMillis = 1000, delayMillis = 100),
        label = "scanProgress"
    )

    LaunchedEffect(scan.percentage) {
        targetScanProgress = (scan.percentage ?: 0.0).toFloat() / 100f
    }

    ExpressiveSection(title = "Last Scan", icon = Icons.Default.Scanner) {
        ExpressiveInfoCard {
            InfoRow("Function", scan.function ?: "None Found")
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 12.dp),
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
            )
            InfoRow("State", scan.state ?: "None Found")
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 12.dp),
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
            )
            InfoRow("Started", formatEpoch(scan.start_time))
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 12.dp),
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
            )
            InfoRow("Ended", formatEpoch(scan.end_time))
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 12.dp),
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
            )
            InfoRow("Errors", scan.errors.toString())

            if (scan.state == "SCANNING") {
                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 12.dp),
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                )
                if (scan.percentage != null) {
                    LinearProgressIndicator(
                        progress = { animatedScanProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.primaryContainer
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Progress: ${"%.2f".format(scan.percentage)}%",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        scan.total_secs_left?.let {
                            Text(
                                text = "Time left: ${it / 60}m ${it % 60}s",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    Text(
                        text = "Cannot find storage usage statistics",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
private fun PoolScrubSection(
    scrubTask: Storage.PoolScrubQueryResponse?,
    jobState: JobState?
) {
    ExpressiveSection(title = "Scrub Details", icon = Icons.Default.EventRepeat) {
        if (scrubTask == null) {
            ExpressiveInfoCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.EventRepeat,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "No scrub task for this pool yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            val schedule = "${scrubTask.schedule.minute} ${scrubTask.schedule.hour} " +
                "${scrubTask.schedule.dom} ${scrubTask.schedule.month} ${scrubTask.schedule.dow}"
            ExpressiveInfoCard {
                InfoRow("Status", if (scrubTask.enabled) "Enabled" else "Disabled")
                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 12.dp),
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                )
                InfoRow("Description", scrubTask.description)
                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 12.dp),
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                )
                InfoRow("Threshold", "${scrubTask.threshold} days")
                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 12.dp),
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                )
                InfoRow("Schedule", schedule)

                if (jobState != null) {
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 12.dp),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                    )
                    Text(
                        text = "Job ${jobState.state.lowercase().replaceFirstChar { it.uppercase() }}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { jobState.progress / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.primaryContainer
                    )
                    jobState.description?.let {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = it,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CreateScrubTaskDialog(
    poolId: Long,
    existingTask: Storage.PoolScrubQueryResponse? = null,
    onDismiss: () -> Unit,
    onConfirm: (Storage.UpdatePoolScrubDetails) -> Unit
) {
    var description by remember { mutableStateOf(existingTask?.description ?: "") }
    var threshold by remember { mutableStateOf(existingTask?.threshold?.toString() ?: "35") }
    var minute by remember { mutableStateOf(existingTask?.schedule?.minute ?: "00") }
    var hour by remember { mutableStateOf(existingTask?.schedule?.hour ?: "00") }
    var dayOfMonth by remember { mutableStateOf(existingTask?.schedule?.dom ?: "*") }
    var month by remember { mutableStateOf(existingTask?.schedule?.month ?: "*") }
    var dayOfWeek by remember { mutableStateOf(existingTask?.schedule?.dow ?: "7") }
    var enabled by remember { mutableStateOf(existingTask?.enabled ?: true) }

    val title = if (existingTask == null) "Create Scrub Task" else "Edit Scrub Task"

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = threshold,
                    onValueChange = { threshold = it },
                    label = { Text("Threshold (days)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Schedule (Cron)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = minute, onValueChange = { minute = it }, label = { Text("Min") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = hour, onValueChange = { hour = it }, label = { Text("Hour") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = dayOfMonth, onValueChange = { dayOfMonth = it }, label = { Text("Day (M)") }, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = month, onValueChange = { month = it }, label = { Text("Month") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = dayOfWeek, onValueChange = { dayOfWeek = it }, label = { Text("Day (W)") }, modifier = Modifier.weight(1f))
                }
                Row(
                    modifier = Modifier.toggleable(
                        value = enabled,
                        role = Role.Checkbox,
                        onValueChange = { enabled = it }
                    ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(checked = enabled, onCheckedChange = null)
                    Text("Enabled")
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val schedule = Storage.DeletionSchedule(
                    minute = minute,
                    hour = hour,
                    dom = dayOfMonth,
                    month = month,
                    dow = dayOfWeek
                )
                val details = Storage.UpdatePoolScrubDetails(
                    pool = poolId,
                    threshold = threshold.toIntOrNull() ?: 35,
                    description = description,
                    schedule = schedule,
                    enabled = enabled
                )
                onConfirm(details)
                onDismiss()
            }) {
                Text(if (existingTask == null) "Create" else "Update")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
