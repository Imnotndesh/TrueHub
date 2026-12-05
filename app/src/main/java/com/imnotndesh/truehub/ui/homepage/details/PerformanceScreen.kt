package com.imnotndesh.truehub.ui.homepage.details

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeviceThermostat
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.imnotndesh.truehub.data.api.TrueNASApiManager
import com.imnotndesh.truehub.data.models.System
import com.imnotndesh.truehub.ui.components.CascadeItem
import com.imnotndesh.truehub.ui.components.CollapsingScreen
import com.imnotndesh.truehub.ui.components.expressive.ExpressiveInfoCard
import com.imnotndesh.truehub.ui.components.expressive.ExpressiveSection
import kotlinx.coroutines.delay
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class MetricType {
    CPU,
    MEMORY,
    TEMPERATURE,
    ALL
}

private enum class TimeRange(val title: String, val durationSeconds: Long) {
    FIVE_MINS("5m", 5 * 60),
    TEN_MINS("10m", 10 * 60),
    THIRTY_MINS("30m", 30 * 60),
    ALL("All", Long.MAX_VALUE)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PerformanceScreen(
    cpuData: List<System.ReportingGraphResponse>?,
    memoryData: List<System.ReportingGraphResponse>?,
    temperatureData: List<System.ReportingGraphResponse>?,
    initialMetricType: MetricType = MetricType.ALL,
    isLoading: Boolean,
    manager: TrueNASApiManager,
    onNavigateBack: () -> Unit,
    onRefresh: () -> Unit
) {
    LaunchedEffect(Unit) {
        while (true) {
            delay(10000)
            onRefresh()
        }
    }

    val availableMetrics = mutableListOf<MetricType>()
    if (cpuData?.isNotEmpty() == true) availableMetrics.add(MetricType.CPU)
    if (memoryData?.isNotEmpty() == true) availableMetrics.add(MetricType.MEMORY)
    if (temperatureData?.isNotEmpty() == true) availableMetrics.add(MetricType.TEMPERATURE)

    var selectedTab by remember {
        mutableIntStateOf(
            when (initialMetricType) {
                MetricType.CPU -> availableMetrics.indexOf(MetricType.CPU).takeIf { it >= 0 } ?: 0
                MetricType.MEMORY -> availableMetrics.indexOf(MetricType.MEMORY).takeIf { it >= 0 } ?: 0
                MetricType.TEMPERATURE -> availableMetrics.indexOf(MetricType.TEMPERATURE).takeIf { it >= 0 } ?: 0
                MetricType.ALL -> 0
            }
        )
    }

    val displayMetric = availableMetrics.getOrNull(selectedTab) ?: MetricType.CPU

    val currentCpu = remember(cpuData) { cpuData?.firstOrNull()?.let(::processCpuData) }
    val currentMemory = memoryData?.firstOrNull()
    val currentTemp = remember(temperatureData) { temperatureData?.firstOrNull()?.let(::processTemperatureData) }

    val headerSubtitle = when (displayMetric) {
        MetricType.CPU -> {
            val value = currentCpu?.data?.lastOrNull()?.getOrNull(1) ?: 0.0
            "${DecimalFormat("#.#").format(value)}% latest"
        }
        MetricType.MEMORY -> {
            val value = currentMemory?.data?.lastOrNull()?.getOrNull(1) ?: 0.0
            "${DecimalFormat("#.#").format(value / (1024.0 * 1024.0 * 1024.0))} GB latest"
        }
        MetricType.TEMPERATURE -> {
            val value = currentTemp?.data?.lastOrNull()?.getOrNull(1) ?: 0.0
            "${DecimalFormat("#.#").format(value)}°C latest"
        }
        MetricType.ALL -> "System metrics"
    }

    val headerTitle = when (initialMetricType) {
        MetricType.CPU -> "CPU Metrics"
        MetricType.MEMORY -> "Memory Metrics"
        MetricType.TEMPERATURE -> "Temperature Metrics"
        MetricType.ALL -> "Metrics"
    }

    CollapsingScreen(
        title = headerTitle,
        subtitle = headerSubtitle,
        onBack = onNavigateBack,
        onRefresh = onRefresh,
        refreshing = isLoading,
        lazyContent = {
            if (availableMetrics.size > 1) {
                item(key = "metric-selector") {
                    CascadeItem(index = 0) {
                        Box(Modifier.padding(horizontal = 20.dp, vertical = 6.dp)) {
                            MetricSelectorRow(
                                metrics = availableMetrics,
                                selectedIndex = selectedTab,
                                onMetricSelected = { selectedTab = it }
                            )
                        }
                    }
                }
            }

            item(key = "metric-current") {
                CascadeItem(index = 1) {
                    Box(Modifier.padding(horizontal = 20.dp, vertical = 6.dp)) {
                        CurrentMetricSection(
                            metricType = displayMetric,
                            cpuData = currentCpu,
                            memoryData = currentMemory,
                            temperatureData = currentTemp
                        )
                    }
                }
            }

            item(key = "metric-chart") {
                CascadeItem(index = 2) {
                    Box(Modifier.padding(horizontal = 20.dp, vertical = 6.dp)) {
                        when (displayMetric) {
                            MetricType.CPU -> {
                                currentCpu?.let { cpu ->
                                    ExpressiveSection(
                                        title = "CPU usage over time",
                                        icon = Icons.Default.Timeline
                                    ) {
                                        MetricChartCard(
                                            data = cpu,
                                            color = MaterialTheme.colorScheme.primary,
                                            unit = "%"
                                        )
                                    }
                                }
                            }
                            MetricType.MEMORY -> {
                                currentMemory?.let { memory ->
                                    ExpressiveSection(
                                        title = "Memory usage over time",
                                        icon = Icons.Default.Timeline
                                    ) {
                                        MetricChartCard(
                                            data = memory,
                                            color = MaterialTheme.colorScheme.secondary,
                                            unit = "GB",
                                            isMemory = true
                                        )
                                    }
                                }
                            }
                            MetricType.TEMPERATURE -> {
                                currentTemp?.let { temp ->
                                    ExpressiveSection(
                                        title = "CPU temperature over time",
                                        icon = Icons.Default.Timeline
                                    ) {
                                        MetricChartCard(
                                            data = temp,
                                            color = MaterialTheme.colorScheme.error,
                                            unit = "°C"
                                        )
                                    }
                                }
                            }
                            MetricType.ALL -> Unit
                        }
                    }
                }
            }

            item(key = "metric-footer") { Spacer(modifier = Modifier.height(24.dp)) }
        }
    )
}

@Composable
private fun MetricSelectorRow(
    metrics: List<MetricType>,
    selectedIndex: Int,
    onMetricSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(metrics.size) { index ->
            val metric = metrics[index]
            val isSelected = selectedIndex == index
            FilterChip(
                selected = isSelected,
                onClick = { onMetricSelected(index) },
                label = {
                    Text(
                        text = when (metric) {
                            MetricType.CPU -> "CPU"
                            MetricType.MEMORY -> "Memory"
                            MetricType.TEMPERATURE -> "Temperature"
                            MetricType.ALL -> "All"
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                leadingIcon = if (isSelected) {
                    {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            modifier = Modifier.size(FilterChipDefaults.IconSize)
                        )
                    }
                } else null,
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                    selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary
                ),
                border = if (isSelected) {
                    BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                } else {
                    BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                },
                shape = RoundedCornerShape(12.dp)
            )
        }
    }
}

@Composable
private fun CurrentMetricSection(
    metricType: MetricType,
    cpuData: System.ReportingGraphResponse?,
    memoryData: System.ReportingGraphResponse?,
    temperatureData: System.ReportingGraphResponse?
) {
    when (metricType) {
        MetricType.CPU -> {
            val values = cpuData?.data?.mapNotNull { it.getOrNull(1) }
            val latest = values?.lastOrNull() ?: 0.0
            ExpressiveSection(title = "Current reading", icon = Icons.Default.Info) {
                MetricCurrentCard(
                    label = "CPU usage",
                    value = formatDataValue(latest, "%", false),
                    progress = (latest / 100.0).toFloat(),
                    color = MaterialTheme.colorScheme.primary,
                    status = if (latest >= 85.0) "High" else "Normal"
                )
            }
        }
        MetricType.MEMORY -> {
            val values = memoryData?.data?.mapNotNull { it.getOrNull(1) }
            val latest = values?.lastOrNull() ?: 0.0
            val peak = values?.maxOrNull() ?: 0.0
            ExpressiveSection(title = "Current reading", icon = Icons.Default.Info) {
                MetricCurrentCard(
                    label = "Memory used",
                    value = formatDataValue(latest, "GB", true),
                    progress = if (peak > 0.0) (latest / peak).toFloat() else 0f,
                    color = MaterialTheme.colorScheme.secondary,
                    status = "In use"
                )
            }
        }
        MetricType.TEMPERATURE -> {
            val values = temperatureData?.data?.mapNotNull { it.getOrNull(1) }
            val latest = values?.lastOrNull() ?: 0.0
            ExpressiveSection(title = "Current reading", icon = Icons.Default.Info) {
                MetricCurrentCard(
                    label = "CPU temperature",
                    value = formatDataValue(latest, "°C", false),
                    progress = (latest / 100.0).toFloat(),
                    color = MaterialTheme.colorScheme.error,
                    status = if (latest >= 80.0) "High" else "Normal"
                )
            }
        }
        MetricType.ALL -> Unit
    }
}

@Composable
private fun MetricCurrentCard(
    label: String,
    value: String,
    progress: Float,
    color: Color,
    status: String
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = MaterialTheme.motionScheme.slowSpatialSpec(),
        label = "metricProgress"
    )
    ExpressiveInfoCard {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.displayMedium,
            color = color
        )
        Spacer(modifier = Modifier.height(16.dp))
        LinearProgressIndicator(
            progress = { animatedProgress },
            modifier = Modifier
                .fillMaxWidth()
                .height(12.dp)
                .clip(CircleShape),
            color = color,
            trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
            strokeCap = StrokeCap.Round
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = status,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MetricChartCard(
    data: System.ReportingGraphResponse,
    color: Color,
    unit: String,
    isMemory: Boolean = false
) {
    var selectedRangeIndex by remember { mutableIntStateOf(0) }
    val timeRanges = TimeRange.entries

    val filteredData = remember(data, selectedRangeIndex) {
        val selectedRange = timeRanges[selectedRangeIndex]
        if (selectedRange == TimeRange.ALL) {
            data
        } else {
            val cutoffTimestamp = (java.lang.System.currentTimeMillis() / 1000) - selectedRange.durationSeconds
            data.copy(
                data = data.data.filter {
                    (it.getOrNull(0)?.toLong() ?: 0L) >= cutoffTimestamp
                }
            )
        }
    }

    val points = remember(filteredData) {
        filteredData.data.mapNotNull { point ->
            val time = point.getOrNull(0)?.toLong() ?: return@mapNotNull null
            val value = point.getOrNull(1) ?: return@mapNotNull null
            time to value
        }
    }

    ExpressiveInfoCard {
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            timeRanges.forEachIndexed { index, timeRange ->
                SegmentedButton(
                    selected = index == selectedRangeIndex,
                    onClick = { selectedRangeIndex = index },
                    shape = SegmentedButtonDefaults.itemShape(
                        index = index,
                        count = timeRanges.size,
                        baseShape = SegmentedButtonDefaults.baseShape
                    ),
                    colors = SegmentedButtonDefaults.colors(
                        activeContainerColor = MaterialTheme.colorScheme.primary,
                        activeContentColor = MaterialTheme.colorScheme.onPrimary,
                        activeBorderColor = MaterialTheme.colorScheme.primary,
                        inactiveContainerColor = MaterialTheme.colorScheme.surface,
                        inactiveContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        inactiveBorderColor = MaterialTheme.colorScheme.outlineVariant
                    )
                ) {
                    Text(timeRange.title)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (points.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No data in this range",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            val values = points.map { it.second }
            val minValue = values.minOrNull() ?: 0.0
            val maxValue = values.maxOrNull() ?: 0.0
            val averageValue = values.average()

            MetricLineChart(
                points = points,
                color = color,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            )

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 12.dp),
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ChartStat(
                    label = "Min",
                    value = formatDataValue(minValue, unit, isMemory),
                    alignment = Alignment.Start,
                    modifier = Modifier.weight(1f)
                )
                ChartStat(
                    label = "Avg",
                    value = formatDataValue(averageValue, unit, isMemory),
                    alignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                )
                ChartStat(
                    label = "Max",
                    value = formatDataValue(maxValue, unit, isMemory),
                    alignment = Alignment.End,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = formatTime(points.first().first),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "${points.size} points",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                )
                Text(
                    text = formatTime(points.last().first),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ChartStat(
    label: String,
    value: String,
    alignment: Alignment.Horizontal,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, horizontalAlignment = alignment) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun MetricLineChart(
    points: List<Pair<Long, Double>>,
    color: Color,
    modifier: Modifier = Modifier
) {
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    var revealed by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { revealed = true }
    val reveal by animateFloatAsState(
        targetValue = if (revealed) 1f else 0f,
        animationSpec = MaterialTheme.motionScheme.slowSpatialSpec(),
        label = "metricLineReveal"
    )

    Canvas(modifier = modifier) {
        if (points.isEmpty()) return@Canvas

        val horizontalInset = 6.dp.toPx()
        val topInset = 12.dp.toPx()
        val bottomInset = 10.dp.toPx()
        val plotLeft = horizontalInset
        val plotRight = size.width - horizontalInset
        val plotTop = topInset
        val plotBottom = size.height - bottomInset
        val plotWidth = (plotRight - plotLeft).coerceAtLeast(1f)
        val plotHeight = (plotBottom - plotTop).coerceAtLeast(1f)

        val minTime = points.minOf { it.first }
        val maxTime = points.maxOf { it.first }
        val timeSpan = (maxTime - minTime).coerceAtLeast(1L).toDouble()

        val minValue = points.minOf { it.second }
        val maxValue = points.maxOf { it.second }
        val valueSpan = maxValue - minValue
        val isFlat = valueSpan <= 0.0001

        repeat(4) { index ->
            val y = plotTop + plotHeight * (index / 3f)
            drawLine(
                color = gridColor.copy(alpha = 0.18f),
                start = Offset(plotLeft, y),
                end = Offset(plotRight, y),
                strokeWidth = 1.dp.toPx()
            )
        }

        val coordinates = points.map { (time, value) ->
            val fractionX = if (points.size == 1) {
                0.5f
            } else {
                ((time - minTime).toDouble() / timeSpan).toFloat()
            }
            val fractionY = if (isFlat) {
                0.5f
            } else {
                ((value - minValue) / valueSpan).toFloat()
            }
            Offset(
                x = plotLeft + plotWidth * fractionX.coerceIn(0f, 1f),
                y = plotBottom - plotHeight * fractionY.coerceIn(0f, 1f)
            )
        }

        val linePath = Path().apply {
            moveTo(coordinates.first().x, coordinates.first().y)
            for (index in 1 until coordinates.size) {
                val previous = coordinates[index - 1]
                val current = coordinates[index]
                val controlOffset = (current.x - previous.x) / 3f
                cubicTo(
                    previous.x + controlOffset,
                    previous.y,
                    current.x - controlOffset,
                    current.y,
                    current.x,
                    current.y
                )
            }
        }

        val areaPath = Path().apply {
            addPath(linePath)
            lineTo(coordinates.last().x, plotBottom)
            lineTo(coordinates.first().x, plotBottom)
            close()
        }

        clipRect(right = size.width * reveal) {
            drawPath(
                path = areaPath,
                brush = Brush.verticalGradient(
                    listOf(color.copy(alpha = 0.35f), Color.Transparent),
                    startY = plotTop,
                    endY = plotBottom
                )
            )
            drawPath(
                path = linePath,
                color = color,
                style = Stroke(
                    width = 3.dp.toPx(),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )
        }

        if (reveal >= 0.99f) {
            drawCircle(
                color = color,
                radius = 4.dp.toPx(),
                center = coordinates.last()
            )
        }
    }
}

private fun processCpuData(response: System.ReportingGraphResponse): System.ReportingGraphResponse {
    return response.copy(
        data = response.data.map { point ->
            val timestamp = point.getOrNull(0) ?: 0.0
            val value = if (point.size > 1) point.drop(1).average() else 0.0
            listOf(timestamp, value)
        }
    )
}

private fun processTemperatureData(response: System.ReportingGraphResponse): System.ReportingGraphResponse {
    return response.copy(
        data = response.data.map { point ->
            val timestamp = point.getOrNull(0) ?: 0.0
            val value = point.getOrNull(1) ?: 0.0
            listOf(timestamp, value)
        }
    )
}

private fun formatDataValue(value: Double, unit: String, isMemory: Boolean): String {
    return if (isMemory) {
        "${DecimalFormat("#.##").format(value / (1024.0 * 1024.0 * 1024.0))} $unit"
    } else {
        "${DecimalFormat("#.##").format(value)} $unit"
    }
}

private fun formatTime(timestampSeconds: Long): String {
    return try {
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(timestampSeconds * 1000))
    } catch (_: Exception) {
        "--:--"
    }
}
