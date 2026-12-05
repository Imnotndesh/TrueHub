package com.imnotndesh.truehub.ui.settings.screens

import android.annotation.SuppressLint
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import com.imnotndesh.truehub.R
import com.imnotndesh.truehub.data.api.TrueNASApiManager
import com.imnotndesh.truehub.data.helpers.LoggingPrefs
import com.imnotndesh.truehub.ui.components.CascadeItem
import com.imnotndesh.truehub.ui.components.CollapsingScreen
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

@SuppressLint("UseKtx")
@Composable
fun AboutScreen(
    manager: TrueNASApiManager,
    onNavigateBack: () -> Unit = {}
) {
    var tapCount by remember { mutableIntStateOf(0) }
    var showEasterEgg by remember { mutableStateOf(false) }
    val interactionSource = remember { MutableInteractionSource() }
    val context = LocalContext.current

    var loggingTapCount by remember { mutableIntStateOf(0) }
    var loggingVisible by remember { mutableStateOf(LoggingPrefs.isVisible(context)) }

    LaunchedEffect(tapCount) {
        if (tapCount > 0) {
            delay(2000.milliseconds)
            tapCount = 0
        }
    }

    CollapsingScreen(
        title = "About",
        onBack = onNavigateBack,
        content = {
            CascadeItem(index = 0) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val rotation by animateFloatAsState(
                    targetValue = if (showEasterEgg) 360f else 0f,
                    animationSpec = tween(durationMillis = 500),
                    label = "rotation"
                )

                Icon(
                    painter = painterResource(id = R.drawable.ic_server_rack),
                    contentDescription = "App Logo",
                    modifier = Modifier
                        .size(96.dp)
                        .rotate(rotation)
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null
                        ) {
                            tapCount++
                            if (tapCount >= 7) {
                                showEasterEgg = !showEasterEgg
                                tapCount = 0
                            }
                        },
                    tint = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "TrueHub",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )

                if (showEasterEgg) {
                    Text(
                        text = "You have unlocked the secret easter egg!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                } else {
                    Text(
                        text = "Your TrueNAS Companion",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
            }

            Spacer(modifier = Modifier.height(12.dp))

            CascadeItem(index = 1) {
            if (showEasterEgg) {
                AboutInfoSection(
                    title = "Secret Features",
                    icon = Icons.Default.Stars
                ) {
                    FeatureRow(
                        icon = Icons.Default.Celebration,
                        title = "Easter Egg Master",
                        description = "You've unlocked the hidden achievement!"
                    )
                    FeatureRow(
                        icon = Icons.Default.Favorite,
                        title = "Curious Explorer",
                        description = "Thanks for being awesome! 🚀"
                    )
                }
            } else {
                AboutInfoSection(
                    title = "Features",
                    icon = Icons.Default.Dashboard
                ) {
                    FeatureRow(
                        icon = Icons.Default.Storage,
                        title = "System Monitoring",
                        description = "Real-time monitoring of your TrueNAS system"
                    )
                    FeatureRow(
                        icon = Icons.Default.Speed,
                        title = "Performance Tracking",
                        description = "Track CPU, memory, and disk performance",
                        onClick = {
                            loggingTapCount++
                            if (loggingTapCount >= 5) {
                                loggingTapCount = 0
                                loggingVisible = !loggingVisible
                                LoggingPrefs.setVisible(context, loggingVisible)
                            }
                        }
                    )
                    FeatureRow(
                        icon = Icons.Default.Security,
                        title = "Secure Connection",
                        description = "Encrypted communication with your server"
                    )
                }
            }
            }

            CascadeItem(index = 2) {
            AboutInfoSection(
                title = "Developer",
                icon = Icons.Default.Code
            ) {
                DeveloperRow(
                    name = "Brian Njoroge",
                    year = "2026"
                )

                SupportButton(
                    onClick = {
                        val intent = android.content.Intent(
                            android.content.Intent.ACTION_VIEW,
                            "https://github.com/sponsors/Imnotndesh".toUri()
                        )
                        context.startActivity(intent)
                    }
                )
            }
            }

            CascadeItem(index = 3) {
            AboutInfoSection(
                title = "Legal",
                icon = Icons.Default.Gavel
            ) {
                Text(
                    text = "© 2025 Brian. All rights reserved.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "TrueHub is not affiliated with iXsystems or TrueNAS.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            }

            CascadeItem(index = 4) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Made with",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .size(16.dp)
                )
                Text(
                    text = "in Kenya",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            }
        }
    )
}
@Composable
private fun SupportButton(onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        )
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.Favorite,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Support Development",
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}

@Composable
private fun AboutInfoSection(
    title: String,
    icon: ImageVector,
    content: @Composable ColumnScope.() -> Unit
) {
    Column {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = title,
                modifier = Modifier.semantics { heading() },
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Column(
            content = content,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        )
    }
}

@Composable
private fun FeatureRow(
    icon: ImageVector,
    title: String,
    description: String,
    onClick: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 2.dp)
            )
        }
    }
}

@Composable
private fun DeveloperRow(
    name: String,
    year: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.Person,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = name,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Developer • $year",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 2.dp)
            )
        }
    }
}