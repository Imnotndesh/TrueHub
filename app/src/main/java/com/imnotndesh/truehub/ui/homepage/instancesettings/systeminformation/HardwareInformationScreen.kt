package com.imnotndesh.truehub.ui.homepage.instancesettings.systeminformation

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Hardware
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import java.text.DecimalFormat
import com.imnotndesh.truehub.data.api.TrueNASApiManager
import com.imnotndesh.truehub.ui.components.CascadeItem
import com.imnotndesh.truehub.ui.components.CollapsingScreen
import com.imnotndesh.truehub.ui.components.expressive.ExpressiveDivider
import com.imnotndesh.truehub.ui.components.expressive.ExpressiveInfoCard
import com.imnotndesh.truehub.ui.components.expressive.ExpressiveSection
import com.imnotndesh.truehub.ui.components.expressive.InfoRow
import com.imnotndesh.truehub.ui.services.apps.details.appdetails.AppDataHolder

@Composable
fun HardwareInformationScreen(
    manager: TrueNASApiManager,
    onNavigateBack: () -> Unit = {},
    onNavigateToDisks: () -> Unit = {}
) {
    val vm: HardwareInformationViewModel = hiltViewModel()
    val uiState by vm.uiState.collectAsState()

    LaunchedEffect(Unit) { vm.load() }

    CollapsingScreen(
        title = "Hardware Information",
        subtitle = "CPU, memory and platform",
        onBack = onNavigateBack,
        error = uiState.error,
        onDismissError = { vm.clearError() },
        onRefresh = { vm.refresh() },
        refreshing = uiState.isRefreshing,
        modifier = Modifier.fillMaxSize(),
        content = {
            val info = uiState.systemInfo

            if (info != null) {
                CascadeItem(index = 0) {
                    ExpressiveSection(title = "CPU", icon = Icons.Default.Build) {
                        ExpressiveInfoCard {
                            InfoRow("Model", info.model.ifEmpty { "—" })
                            ExpressiveDivider()
                            InfoRow("Physical Cores", info.physical_cores?.toString() ?: "—")
                            ExpressiveDivider()
                            InfoRow("Total Cores", info.cores.toInt().toString())
                        }
                    }
                }

                CascadeItem(index = 1) {
                    ExpressiveSection(title = "Memory", icon = Icons.Default.Memory) {
                        ExpressiveInfoCard {
                            InfoRow(
                                "Total Memory",
                                "${DecimalFormat("#.#").format(info.physmem / (1024.0 * 1024.0 * 1024.0))} GB"
                            )
                            ExpressiveDivider()
                            InfoRow("ECC", if (info.ecc_memory) "Yes" else "No")
                        }
                    }
                }
            }

            CascadeItem(index = 2) {
                ExpressiveSection(title = "Storage", icon = Icons.Default.Storage) {
                    ExpressiveInfoCard {
                        InfoRow("Disks", if (uiState.isLoading) "—" else uiState.diskCount.toString())
                        ExpressiveDivider()
                        InfoRow("Pools", if (uiState.poolsHealthy == null) "—" else if (uiState.poolsHealthy == true) "Healthy" else "Issues detected")
                        Spacer(Modifier.height(16.dp))
                        OutlinedButton(
                            onClick = {
                                AppDataHolder.disks = uiState.disks
                                onNavigateToDisks()
                            },
                            enabled = uiState.disks.isNotEmpty(),
                            modifier = Modifier.fillMaxWidth().height(52.dp),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Icon(Icons.Default.Storage, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("View Disks", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            CascadeItem(index = 3) {
                ExpressiveSection(title = "Platform", icon = Icons.Default.Hardware) {
                    ExpressiveInfoCard {
                        InfoRow("Chassis", uiState.chassisHardware ?: "—")
                        ExpressiveDivider()
                        InfoRow("iX Systems Hardware", booleanLabel(uiState.isIxHardware))
                        ExpressiveDivider()
                        InfoRow("Host ID", uiState.hostId ?: "—")
                        ExpressiveDivider()
                        InfoRow("Boot ID", uiState.bootId ?: "—")
                    }
                }
            }
        }
    )
}

private fun booleanLabel(value: Boolean?): String = when (value) {
    true -> "Yes"
    false -> "No"
    null -> "—"
}
