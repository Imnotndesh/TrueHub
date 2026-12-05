package com.imnotndesh.truehub.ui.services.apps.details.appdetails

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.imnotndesh.truehub.ui.components.SkeletonBox
import com.imnotndesh.truehub.ui.components.SkeletonHost

private val BAR_HEIGHTS = listOf(
    0.35f, 0.6f, 0.45f, 0.8f, 0.55f, 0.7f, 0.4f, 0.9f,
    0.5f, 0.65f, 0.3f, 0.75f, 0.6f, 0.85f, 0.45f, 0.7f
)

@Composable
fun AppResourceUsageSkeleton(modifier: Modifier = Modifier) {
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val wide = maxWidth >= 600.dp
        SkeletonHost {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                OverviewSkeleton()
                IntervalSkeleton()

                if (wide) {
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        ChartSkeleton(Modifier.weight(1f))
                        ChartSkeleton(Modifier.weight(1f))
                    }
                } else {
                    ChartSkeleton(Modifier.fillMaxWidth())
                    ChartSkeleton(Modifier.fillMaxWidth())
                }
            }
        }
    }
}

@Composable
private fun OverviewSkeleton() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SkeletonBox(modifier = Modifier.width(78.dp).height(14.dp))
                SkeletonBox(modifier = Modifier.width(38.dp).height(12.dp))
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MetricCellSkeleton(Modifier.weight(1f))
                MetricCellSkeleton(Modifier.weight(1f))
            }
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 14.dp),
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MetricCellSkeleton(Modifier.weight(1f))
                MetricCellSkeleton(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun MetricCellSkeleton(modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SkeletonBox(modifier = Modifier.size(18.dp), shape = CircleShape)
            Spacer(modifier = Modifier.width(6.dp))
            SkeletonBox(modifier = Modifier.width(48.dp).height(12.dp))
        }
        SkeletonBox(modifier = Modifier.width(92.dp).height(22.dp))
    }
}

@Composable
private fun IntervalSkeleton() {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SkeletonBox(modifier = Modifier.width(96.dp).height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(0.dp)) {
            repeat(3) { index ->
                SkeletonBox(
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp),
                    shape = when (index) {
                        0 -> RoundedCornerShape(topStart = 20.dp, bottomStart = 20.dp)
                        2 -> RoundedCornerShape(topEnd = 20.dp, bottomEnd = 20.dp)
                        else -> RoundedCornerShape(0.dp)
                    }
                )
                if (index < 2) Spacer(modifier = Modifier.width(1.dp))
            }
        }
    }
}

@Composable
private fun ChartSkeleton(modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            SkeletonBox(modifier = Modifier.width(40.dp).height(12.dp))
            Spacer(modifier = Modifier.height(8.dp))
            SkeletonBox(modifier = Modifier.width(84.dp).height(24.dp))
            Spacer(modifier = Modifier.height(18.dp))
            Row(
                modifier = Modifier.fillMaxWidth().height(160.dp),
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                BAR_HEIGHTS.forEach { fraction ->
                    SkeletonBox(
                        modifier = Modifier
                            .weight(1f)
                            .height((160 * fraction).dp),
                        shape = RoundedCornerShape(100.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                SkeletonBox(modifier = Modifier.width(36.dp).height(10.dp))
                SkeletonBox(modifier = Modifier.width(24.dp).height(10.dp))
            }
        }
    }
}
