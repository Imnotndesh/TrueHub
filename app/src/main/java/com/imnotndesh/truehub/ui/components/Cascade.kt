package com.imnotndesh.truehub.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

@Composable
fun CascadeItem(
    index: Int,
    modifier: Modifier = Modifier,
    stepMillis: Long = 45L,
    content: @Composable ColumnScope.() -> Unit
) {
    var revealed by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(index * stepMillis)
        revealed = true
    }
    val progress by animateFloatAsState(
        targetValue = if (revealed) 1f else 0f,
        animationSpec = tween(durationMillis = 320),
        label = "cascade-$index"
    )
    Column(
        modifier = modifier.graphicsLayer {
            alpha = progress
            translationY = (1f - progress) * 22.dp.toPx()
            scaleX = 0.985f + 0.015f * progress
            scaleY = 0.985f + 0.015f * progress
        },
        content = content
    )
}
