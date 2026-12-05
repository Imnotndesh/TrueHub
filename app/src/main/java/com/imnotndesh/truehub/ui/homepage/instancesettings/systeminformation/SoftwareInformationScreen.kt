package com.imnotndesh.truehub.ui.homepage.instancesettings.systeminformation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.style.TextOverflow
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.imnotndesh.truehub.data.api.TrueNASApiManager
import com.imnotndesh.truehub.ui.components.CascadeItem
import com.imnotndesh.truehub.ui.components.CollapsingScreen
import com.imnotndesh.truehub.ui.components.expressive.ExpressiveDivider
import com.imnotndesh.truehub.ui.components.expressive.ExpressiveInfoCard
import com.imnotndesh.truehub.ui.components.expressive.ExpressiveSection
import com.imnotndesh.truehub.ui.components.expressive.InfoRow

@Composable
fun SoftwareInformationScreen(
    manager: TrueNASApiManager,
    onNavigateBack: () -> Unit = {}
) {
    val vm: SystemInformationViewModel = hiltViewModel()
    val uiState by vm.uiState.collectAsState()

    LaunchedEffect(Unit) { vm.load() }

    CollapsingScreen(
        title = "Software Information",
        subtitle = "Version and features",
        onBack = onNavigateBack,
        error = uiState.error,
        onDismissError = { vm.clearError() },
        onRefresh = { vm.refresh() },
        refreshing = uiState.isRefreshing,
        modifier = Modifier.fillMaxSize(),
        content = {
            CascadeItem(index = 0) {
                OperatingSystemSection(uiState)
            }
            CascadeItem(index = 1) {
                FeaturesSection(uiState)
            }
            CascadeItem(index = 2) {
                ReleaseNotesSection(uiState)
            }
        }
    )
}

@Composable
private fun OperatingSystemSection(uiState: SystemInformationUiState) {
    ExpressiveSection(title = "Operating System", icon = Icons.Default.Build) {
        ExpressiveInfoCard {
            InfoRow("Version", uiState.versionShort ?: uiState.version ?: "—")
            ExpressiveDivider()
            InfoRow("Full Version", uiState.version ?: "—")
            ExpressiveDivider()
            InfoRow("Product Type", uiState.productType ?: "—")
            ExpressiveDivider()
            InfoRow("State", uiState.state ?: "—")
            ExpressiveDivider()
            InfoRow("Ready", booleanLabel(uiState.ready))
        }
    }
}

@Composable
private fun FeaturesSection(uiState: SystemInformationUiState) {
    ExpressiveSection(title = "Features", icon = Icons.Default.CheckCircle) {
        ExpressiveInfoCard {
            InfoRow("Deduplication", booleanLabel(uiState.dedupEnabled))
            ExpressiveDivider()
            InfoRow("Fibre Channel", booleanLabel(uiState.fibreChannelEnabled))
            ExpressiveDivider()
            InfoRow("Virtual Machines", booleanLabel(uiState.vmEnabled))
            ExpressiveDivider()
            InfoRow("Production", booleanLabel(uiState.isProduction))
            ExpressiveDivider()
            InfoRow("EULA Accepted", booleanLabel(uiState.isEulaAccepted))
            ExpressiveDivider()
            InfoRow("Managed by TrueCommand", booleanLabel(uiState.managedByTruecommand))
        }
    }
}

@Composable
private fun ReleaseNotesSection(uiState: SystemInformationUiState) {
    val uriHandler = LocalUriHandler.current
    val releaseNotesUrl = uiState.releaseNotesUrl
    ExpressiveSection(title = "Release Notes", icon = Icons.Default.Description) {
        ExpressiveInfoCard {
            Text(
                text = releaseNotesUrl ?: "—",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                modifier = if (releaseNotesUrl != null) {
                    Modifier
                        .fillMaxWidth()
                        .clickable { uriHandler.openUri(releaseNotesUrl) }
                } else {
                    Modifier.fillMaxWidth()
                }
            )
        }
    }
}

private fun booleanLabel(value: Boolean?): String = when (value) {
    true -> "Yes"
    false -> "No"
    null -> "—"
}
