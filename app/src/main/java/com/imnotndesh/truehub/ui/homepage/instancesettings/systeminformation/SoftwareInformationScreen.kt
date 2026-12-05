package com.imnotndesh.truehub.ui.homepage.instancesettings.systeminformation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.imnotndesh.truehub.data.api.TrueNASApiManager
import com.imnotndesh.truehub.ui.components.CascadeItem
import com.imnotndesh.truehub.ui.components.CollapsingScreen

@Composable
fun SoftwareInformationScreen(
    manager: TrueNASApiManager,
    onNavigateBack: () -> Unit = {}
) {
    val vm: SystemInformationViewModel = hiltViewModel()
    val uiState by vm.uiState.collectAsState()

    LaunchedEffect(Unit) { vm.refresh() }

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
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OperatingSystemSection(uiState)
                }
            }
            CascadeItem(index = 1) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    FeaturesSection(uiState)
                }
            }
            CascadeItem(index = 2) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    ReleaseNotesSection(uiState)
                }
            }
        }
    )
}

@Composable
private fun SectionLabel(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = 12.dp, bottom = 4.dp)
    )
}

@Composable
private fun OperatingSystemSection(uiState: SystemInformationUiState) {
    SectionLabel("Operating System")
    InfoRow("Version", uiState.versionShort ?: uiState.version ?: "—")
    HorizontalDivider(Modifier.padding(vertical = 12.dp))
    InfoRow("Full Version", uiState.version ?: "—")
    HorizontalDivider(Modifier.padding(vertical = 12.dp))
    InfoRow("Product Type", uiState.productType ?: "—")
    HorizontalDivider(Modifier.padding(vertical = 12.dp))
    InfoRow("State", uiState.state ?: "—")
    HorizontalDivider(Modifier.padding(vertical = 12.dp))
    InfoRow("Ready", booleanLabel(uiState.ready))
}

@Composable
private fun FeaturesSection(uiState: SystemInformationUiState) {
    SectionLabel("Features")
    InfoRow("Deduplication", booleanLabel(uiState.dedupEnabled))
    HorizontalDivider(Modifier.padding(vertical = 12.dp))
    InfoRow("Fibre Channel", booleanLabel(uiState.fibreChannelEnabled))
    HorizontalDivider(Modifier.padding(vertical = 12.dp))
    InfoRow("Virtual Machines", booleanLabel(uiState.vmEnabled))
    HorizontalDivider(Modifier.padding(vertical = 12.dp))
    InfoRow("Production", booleanLabel(uiState.isProduction))
    HorizontalDivider(Modifier.padding(vertical = 12.dp))
    InfoRow("EULA Accepted", booleanLabel(uiState.isEulaAccepted))
    HorizontalDivider(Modifier.padding(vertical = 12.dp))
    InfoRow("Managed by TrueCommand", booleanLabel(uiState.managedByTruecommand))
}

@Composable
private fun ReleaseNotesSection(uiState: SystemInformationUiState) {
    val uriHandler = LocalUriHandler.current
    val releaseNotesUrl = uiState.releaseNotesUrl
    SectionLabel("Release Notes")
    Text(
        releaseNotesUrl ?: "—",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 3,
        overflow = TextOverflow.Ellipsis,
        modifier = if (releaseNotesUrl != null) {
            Modifier.clickable { uriHandler.openUri(releaseNotesUrl) }
        } else {
            Modifier
        }
    )
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.4f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(0.6f)
        )
    }
}

private fun booleanLabel(value: Boolean?): String = when (value) {
    true -> "Yes"
    false -> "No"
    null -> "—"
}
