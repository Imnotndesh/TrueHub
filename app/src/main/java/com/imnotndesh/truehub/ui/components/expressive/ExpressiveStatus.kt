package com.imnotndesh.truehub.ui.components.expressive

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * How a state is classified. Status is shown as words, never as a coloured dot or a pill, so the
 * tone only decides the text colour, and only an error takes colour: every other tone reads as
 * plain text. The enum keeps its values so callers can still say what a state means.
 */
enum class StatusTone {
    POSITIVE,
    NEGATIVE,
    WARNING,
    INFO,
    NEUTRAL,
    OUTLINE
}

/** Text colour for a tone. Only [StatusTone.NEGATIVE] is coloured; everything else is ink or muted. */
@Composable
fun StatusTone.color(): Color = when (this) {
    StatusTone.NEGATIVE -> MaterialTheme.colorScheme.error
    StatusTone.POSITIVE,
    StatusTone.WARNING,
    StatusTone.INFO -> MaterialTheme.colorScheme.onSurface
    StatusTone.NEUTRAL,
    StatusTone.OUTLINE -> MaterialTheme.colorScheme.onSurfaceVariant
}

/**
 * A state written as words: [label] in the tone's text colour, with an optional [icon] in front
 * when the icon adds meaning. There is no container, dot or border around it.
 */
@Composable
fun ExpressiveStatusChip(
    label: String,
    tone: StatusTone,
    icon: ImageVector? = null,
    modifier: Modifier = Modifier
) {
    val color by animateColorAsState(
        targetValue = tone.color(),
        animationSpec = MaterialTheme.motionScheme.fastEffectsSpec<Color>(),
        label = "statusColor"
    )
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(14.dp),
                tint = color
            )
            Spacer(modifier = Modifier.width(4.dp))
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = color,
            fontWeight = FontWeight.Medium
        )
    }
}
