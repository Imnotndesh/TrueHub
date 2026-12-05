package com.imnotndesh.truehub.ui.settings.screens

import android.annotation.SuppressLint
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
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
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import com.imnotndesh.truehub.BuildConfig
import com.imnotndesh.truehub.R
import com.imnotndesh.truehub.data.api.TrueNASApiManager
import com.imnotndesh.truehub.data.helpers.LoggingPrefs
import com.imnotndesh.truehub.ui.components.CascadeItem
import com.imnotndesh.truehub.ui.components.CollapsingScreen
import com.imnotndesh.truehub.ui.components.expressive.ExpressiveDivider
import com.imnotndesh.truehub.ui.components.expressive.ExpressiveInfoCard
import com.imnotndesh.truehub.ui.components.expressive.ExpressiveSection
import com.imnotndesh.truehub.ui.components.expressive.InfoRow
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

private data class LibraryLicense(
    val name: String,
    val license: String,
    val url: String
)

private val thirdPartyLicenses = listOf(
    LibraryLicense("AndroidX and Jetpack Compose", "Apache License 2.0", "https://cs.android.com/androidx/platform/frameworks/support"),
    LibraryLicense("Kotlin Coroutines", "Apache License 2.0", "https://github.com/Kotlin/kotlinx.coroutines"),
    LibraryLicense("Hilt and Dagger", "Apache License 2.0", "https://github.com/google/dagger"),
    LibraryLicense("OkHttp", "Apache License 2.0", "https://github.com/square/okhttp"),
    LibraryLicense("Moshi", "Apache License 2.0", "https://github.com/square/moshi"),
    LibraryLicense("Coil", "Apache License 2.0", "https://github.com/coil-kt/coil"),
    LibraryLicense("Material Components", "Apache License 2.0", "https://github.com/material-components/material-components-android"),
    LibraryLicense("Compose Markdown", "Apache License 2.0", "https://github.com/jeziellago/compose-markdown"),
    LibraryLicense("Accompanist", "Apache License 2.0", "https://github.com/google/accompanist"),
    LibraryLicense("Guava", "Apache License 2.0", "https://github.com/google/guava")
)

private const val APP_LICENSE_URL = "https://www.gnu.org/licenses/gpl-3.0.html"
private const val APACHE_LICENSE_URL = "https://www.apache.org/licenses/LICENSE-2.0"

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

    fun openUrl(url: String) {
        runCatching {
            context.startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW, url.toUri()))
        }
    }

    LaunchedEffect(tapCount) {
        if (tapCount > 0) {
            delay(2000.milliseconds)
            tapCount = 0
        }
    }

    CollapsingScreen(
        title = "About",
        subtitle = "TrueHub ${BuildConfig.VERSION_NAME}",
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
                        contentDescription = "App logo",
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
                        tint = MaterialTheme.colorScheme.primary
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "TrueHub",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Text(
                        text = if (showEasterEgg) {
                            "You have unlocked the secret easter egg!"
                        } else {
                            "Your TrueNAS Companion"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
                    )
                }
            }

            CascadeItem(index = 1) {
                ExpressiveSection(
                    title = if (showEasterEgg) "Secret Features" else "Features",
                    icon = if (showEasterEgg) Icons.Default.Stars else Icons.Default.Dashboard
                ) {
                    ExpressiveInfoCard {
                        if (showEasterEgg) {
                            FeatureRow(
                                icon = Icons.Default.Celebration,
                                title = "Easter Egg Master",
                                description = "You've unlocked the hidden achievement!"
                            )
                            ExpressiveDivider()
                            FeatureRow(
                                icon = Icons.Default.Favorite,
                                title = "Curious Explorer",
                                description = "Thanks for being awesome! 🚀"
                            )
                        } else {
                            FeatureRow(
                                icon = Icons.Default.Storage,
                                title = "System Monitoring",
                                description = "Real-time monitoring of your TrueNAS system"
                            )
                            ExpressiveDivider()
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
                            ExpressiveDivider()
                            FeatureRow(
                                icon = Icons.Default.Security,
                                title = "Secure Connection",
                                description = "Encrypted communication with your server"
                            )
                        }
                    }
                }
            }

            CascadeItem(index = 2) {
                ExpressiveSection(title = "Developer", icon = Icons.Default.Code) {
                    ExpressiveInfoCard {
                        DeveloperRow(name = "Brian Njoroge", year = "2026")
                        Spacer(modifier = Modifier.height(16.dp))
                        SupportButton(onClick = {
                            openUrl("https://github.com/sponsors/Imnotndesh")
                        })
                    }
                }
            }

            CascadeItem(index = 3) {
                ExpressiveSection(title = "Legal", icon = Icons.Default.Gavel) {
                    ExpressiveInfoCard {
                        InfoRow("Application", "TrueHub")
                        ExpressiveDivider()
                        InfoRow("Version", BuildConfig.VERSION_NAME)
                        ExpressiveDivider()
                        InfoRow("License", "GNU GPL v3.0")
                        ExpressiveDivider()
                        LicenseRow(
                            icon = Icons.Default.Gavel,
                            title = "GNU General Public License v3.0",
                            subtitle = "Free software — share and modify under the same terms",
                            onClick = { openUrl(APP_LICENSE_URL) }
                        )
                        ExpressiveDivider()
                        Text(
                            text = "TrueHub is not affiliated with iXsystems or TrueNAS.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Start,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            CascadeItem(index = 4) {
                ExpressiveSection(title = "Open source licenses", icon = Icons.Default.Code) {
                    ExpressiveInfoCard {
                        Text(
                            text = "TrueHub is built with these open source libraries. Each is " +
                                "distributed under the Apache License 2.0.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        thirdPartyLicenses.forEachIndexed { index, library ->
                            if (index > 0) ExpressiveDivider()
                            LicenseRow(
                                icon = Icons.Default.Code,
                                title = library.name,
                                subtitle = library.license,
                                onClick = { openUrl(library.url) }
                            )
                        }
                        ExpressiveDivider()
                        LicenseRow(
                            icon = Icons.AutoMirrored.Filled.OpenInNew,
                            title = "Full license texts",
                            subtitle = "Apache License 2.0",
                            onClick = { openUrl(APACHE_LICENSE_URL) }
                        )
                    }
                }
            }

            CascadeItem(index = 5) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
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
            .height(52.dp),
        shape = MaterialTheme.shapes.large,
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
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun LicenseRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
            modifier = Modifier.size(18.dp)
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
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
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
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = name,
                style = MaterialTheme.typography.titleSmall,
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
