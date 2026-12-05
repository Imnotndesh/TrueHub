package com.imnotndesh.truehub.ui.services.apps.details.appdetails

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.imnotndesh.truehub.data.api.TrueNASApiManager
import com.imnotndesh.truehub.data.models.AppStats
import com.imnotndesh.truehub.ui.components.CascadeItem
import com.imnotndesh.truehub.ui.components.CollapsingScreen
import com.imnotndesh.truehub.ui.haptics.VibrationFeedback
import com.imnotndesh.truehub.ui.haptics.VibratorMode
import java.util.Locale

private val INTERVAL_OPTIONS = listOf(2, 5, 10)
private const val BAR_SAMPLE_COUNT = 24

@Composable
fun AppResourceUsageScreen(
    manager: TrueNASApiManager,
    appId: String,
    onNavigateBack: () -> Unit = {}
) {
    val viewModel: AppResourceUsageViewModel = hiltViewModel(key = appId)
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val haptics = remember(context) { VibrationFeedback(context) }
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> viewModel.setActive(true)
                Lifecycle.Event.ON_STOP -> viewModel.setActive(false)
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            viewModel.setActive(false)
        }
    }

    CollapsingScreen(
        title = "Resource Usage",
        subtitle = appId,
        onBack = onNavigateBack,
        onRefresh = { viewModel.retry() },
        refreshing = state.isLoading,
        error = state.error,
        onDismissError = { viewModel.dismissError() },
        content = {
            when {
                state.isLoading && state.current == null ->
                    AppResourceUsageSkeleton(Modifier.fillMaxWidth())
                state.current == null ->
                    EmptyUsage(
                        appId = appId,
                        onRetry = { viewModel.retry() },
                        modifier = Modifier.fillMaxWidth().padding(top = 40.dp)
                    )
                else -> UsageContent(
                    state = state,
                    onIntervalChange = {
                        haptics.play(VibratorMode.CONFIRM_TAP)
                        viewModel.setInterval(it)
                    }
                )
            }
        }
    )
}

@Composable
private fun UsageContent(
    state: AppResourceUsageUiState,
    onIntervalChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val current = state.current ?: return

    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val wide = maxWidth >= 600.dp
        val cpuValues = state.history.map { it.cpuUsage.toFloat() }
        val memoryValues = state.history.map { it.memory / (1024f * 1024f) }
        val colors = MaterialTheme.colorScheme

        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            CascadeItem(index = 0) {
                OverviewCard(current)
            }

            CascadeItem(index = 1) {
                IntervalSelector(
                    selected = state.intervalSeconds,
                    onSelect = onIntervalChange
                )
            }

            if (wide) {
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    CascadeItem(index = 2, modifier = Modifier.weight(1f)) {
                        UsageChartCard(
                            title = "CPU",
                            currentLabel = String.format(Locale.US, "%.1f%%", current.cpuUsage),
                            values = cpuValues,
                            color = colors.primary,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    CascadeItem(index = 3, modifier = Modifier.weight(1f)) {
                        UsageChartCard(
                            title = "Memory",
                            currentLabel = formatBytes(current.memory),
                            values = memoryValues,
                            color = colors.tertiary,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            } else {
                CascadeItem(index = 2) {
                    UsageChartCard(
                        title = "CPU",
                        currentLabel = String.format(Locale.US, "%.1f%%", current.cpuUsage),
                        values = cpuValues,
                        color = colors.primary,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                CascadeItem(index = 3) {
                    UsageChartCard(
                        title = "Memory",
                        currentLabel = formatBytes(current.memory),
                        values = memoryValues,
                        color = colors.tertiary,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun OverviewCard(stats: AppStats) {
    val colors = MaterialTheme.colorScheme
    val rx = stats.networks.sumOf { it.rxBytes }
    val tx = stats.networks.sumOf { it.txBytes }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.4f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Live usage",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.onSurfaceVariant
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(colors.primary)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Live",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.primary
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MetricCell(
                    icon = Icons.Default.Speed,
                    label = "CPU",
                    value = String.format(Locale.US, "%.1f%%", stats.cpuUsage),
                    accent = colors.primary,
                    modifier = Modifier.weight(1f)
                )
                MetricCell(
                    icon = Icons.Default.Memory,
                    label = "Memory",
                    value = formatBytes(stats.memory),
                    accent = colors.tertiary,
                    modifier = Modifier.weight(1f)
                )
            }
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 14.dp),
                color = colors.outlineVariant.copy(alpha = 0.5f)
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MetricCell(
                    icon = Icons.Default.NetworkCheck,
                    label = "Network /s",
                    value = "↓ ${formatBytes(rx)}  ↑ ${formatBytes(tx)}",
                    accent = colors.secondary,
                    modifier = Modifier.weight(1f)
                )
                MetricCell(
                    icon = Icons.Default.Storage,
                    label = "Disk I/O",
                    value = "R ${formatBytes(stats.blkio.read)}  W ${formatBytes(stats.blkio.write)}",
                    accent = colors.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun MetricCell(
    icon: ImageVector,
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = colors.onSurfaceVariant
            )
        }
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            color = colors.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun IntervalSelector(selected: Int, onSelect: (Int) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Update interval",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            INTERVAL_OPTIONS.forEachIndexed { index, seconds ->
                SegmentedButton(
                    selected = selected == seconds,
                    onClick = { onSelect(seconds) },
                    shape = SegmentedButtonDefaults.itemShape(
                        index = index,
                        count = INTERVAL_OPTIONS.size
                    ),
                    colors = SegmentedButtonDefaults.colors(
                        activeContainerColor = MaterialTheme.colorScheme.primary,
                        activeContentColor = MaterialTheme.colorScheme.onPrimary,
                        activeBorderColor = MaterialTheme.colorScheme.primary,
                        inactiveContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        inactiveContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        inactiveBorderColor = MaterialTheme.colorScheme.outlineVariant
                    )
                ) {
                    Text("${seconds}s")
                }
            }
        }
    }
}

@Composable
private fun UsageChartCard(
    title: String,
    currentLabel: String,
    values: List<Float>,
    color: Color,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    Card(
        modifier = modifier.semantics {
            contentDescription = "$title chart. Current value $currentLabel"
        },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.4f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = colors.onSurfaceVariant
            )
            Text(
                text = currentLabel,
                style = MaterialTheme.typography.headlineSmall,
                color = colors.onSurface
            )
            Spacer(modifier = Modifier.height(16.dp))
            if (values.size >= 2) {
                StatsBarChart(
                    values = values,
                    color = color,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Earlier",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant.copy(alpha = 0.6f)
                    )
                    Text(
                        text = "Now",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant.copy(alpha = 0.6f)
                    )
                }
            } else {
                Text(
                    text = "Collecting samples…",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 60.dp)
                )
            }
        }
    }
}

@Composable
private fun StatsBarChart(
    values: List<Float>,
    color: Color,
    modifier: Modifier = Modifier
) {
    val samples = remember(values) { values.takeLast(BAR_SAMPLE_COUNT) }
    val reveal = remember { Animatable(0f) }
    var started by remember { mutableStateOf(false) }
    val gridColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)

    LaunchedEffect(samples.isNotEmpty()) {
        if (samples.isNotEmpty() && !started) {
            started = true
            reveal.animateTo(1f, tween(durationMillis = 560, easing = FastOutSlowInEasing))
        }
    }

    Canvas(modifier) {
        if (samples.isEmpty()) return@Canvas
        val gridStroke = 1.dp.toPx()
        repeat(3) { index ->
            val y = size.height * (index + 1) / 4f
            drawLine(
                color = gridColor,
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = gridStroke
            )
        }
        val maxValue = samples.max().coerceAtLeast(0.0001f)
        val gap = 3.dp.toPx()
        val barWidth = ((size.width - gap * (samples.size - 1)) / samples.size).coerceAtLeast(1f)
        val radius = CornerRadius(barWidth / 2f, barWidth / 2f)
        samples.forEachIndexed { index, value ->
            val fraction = (value / maxValue).coerceIn(0f, 1f)
            val barHeight = (size.height * fraction * reveal.value)
                .coerceAtLeast(if (fraction > 0f) barWidth else 0f)
            drawRoundRect(
                color = color.copy(alpha = 0.35f + 0.65f * (index + 1f) / samples.size),
                topLeft = Offset(index * (barWidth + gap), size.height - barHeight),
                size = Size(barWidth, barHeight),
                cornerRadius = radius
            )
        }
    }
}

@Composable
private fun EmptyUsage(
    appId: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Icon(
            imageVector = Icons.Default.MonitorHeart,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(48.dp)
        )
        Text(
            text = "No live stats for $appId right now.",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Button(onClick = onRetry) {
            Text("Retry")
        }
    }
}

private fun formatBytes(bytes: Long): String {
    if (bytes <= 0) return "0 B"
    val units = listOf("B", "KB", "MB", "GB", "TB")
    var value = bytes.toDouble()
    var unit = 0
    while (value >= 1024 && unit < units.lastIndex) {
        value /= 1024
        unit++
    }
    return if (unit == 0) {
        "${bytes} ${units[unit]}"
    } else {
        String.format(Locale.US, "%.1f %s", value, units[unit])
    }
}
