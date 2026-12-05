package com.imnotndesh.truehub.ui.homepage.details

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.Label
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockPerson
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Stream
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.imnotndesh.truehub.data.api.TrueNASApiManager
import com.imnotndesh.truehub.data.models.Shares
import com.imnotndesh.truehub.ui.components.CascadeItem
import com.imnotndesh.truehub.ui.components.CollapsingScreen
import com.imnotndesh.truehub.ui.components.ExpressiveIconButton
import com.imnotndesh.truehub.ui.components.ToastManager
import com.imnotndesh.truehub.ui.components.expressive.ExpressiveDivider
import com.imnotndesh.truehub.ui.components.expressive.ExpressiveInfoCard
import com.imnotndesh.truehub.ui.components.expressive.ExpressiveSection
import com.imnotndesh.truehub.ui.components.expressive.InfoRow
import com.imnotndesh.truehub.ui.components.expressive.StatusTone
import com.imnotndesh.truehub.ui.components.expressive.color

sealed class ShareType {
    data class Smb(val share: Shares.SmbShare) : ShareType()
    data class Nfs(val share: Shares.NfsShare) : ShareType()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShareInfoScreen(
    shareType: ShareType,
    manager: TrueNASApiManager,
    onNavigateBack: () -> Unit
) {
    val viewModel: ShareInfoViewModel = hiltViewModel()
    val state by viewModel.uiState.collectAsState()
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(shareType) { viewModel.load(shareType) }
    LaunchedEffect(state.deleted) {
        if (state.deleted) {
            ToastManager.showSuccess("Share deleted")
            onNavigateBack()
        }
    }

    val smb = state.smbShare ?: (shareType as? ShareType.Smb)?.share
    val nfs = state.nfsShare ?: (shareType as? ShareType.Nfs)?.share

    val title = when {
        smb != null -> smb.name.orEmpty().ifBlank { "SMB Share" }
        nfs != null -> nfs.path.substringAfterLast('/').ifEmpty { "NFS Share" }
        else -> "Share"
    }
    val subtitle = if (smb != null) "SMB Share" else "NFS Share"

    CollapsingScreen(
        title = title,
        subtitle = subtitle,
        onBack = onNavigateBack,
        error = state.error,
        onDismissError = { viewModel.dismissError() },
        onRefresh = { viewModel.refresh() },
        refreshing = state.isLoading,
        headerTrailing = {
            ExpressiveIconButton(
                onClick = { showDeleteDialog = true },
                icon = Icons.Default.Delete,
                contentDescription = "Delete share",
                enabled = !state.isDeleting,
                tint = MaterialTheme.colorScheme.error
            )
        },
        lazyContent = {
            if (smb != null) {
                item(key = "smb-basic") {
                    ShareCascadeItem(index = 0) { SmbBasicSection(share = smb) }
                }
                item(key = "smb-access") {
                    ShareCascadeItem(index = 1) { SmbAccessSection(share = smb) }
                }
                item(key = "smb-advanced") {
                    ShareCascadeItem(index = 2) { SmbAdvancedSection(share = smb) }
                }
                if (!smb.hostsallow.isNullOrEmpty()) {
                    item(key = "smb-network") {
                        ShareCascadeItem(index = 3) { SmbNetworkSection(share = smb) }
                    }
                }
                if (smb.timemachine == true) {
                    item(key = "smb-timemachine") {
                        ShareCascadeItem(index = 4) { SmbTimeMachineSection(share = smb) }
                    }
                }
                if (smb.audit.enable) {
                    item(key = "smb-audit") {
                        ShareCascadeItem(index = 5) { SmbAuditSection(share = smb) }
                    }
                }
                if (!smb.auxsmbconf.isNullOrEmpty()) {
                    item(key = "smb-aux") {
                        ShareCascadeItem(index = 6) { SmbAuxSection(share = smb) }
                    }
                }
            }

            if (nfs != null) {
                item(key = "nfs-basic") {
                    ShareCascadeItem(index = 0) { NfsBasicSection(share = nfs) }
                }
                if (nfs.networks.isNotEmpty() || nfs.hosts.isNotEmpty()) {
                    item(key = "nfs-network") {
                        ShareCascadeItem(index = 1) { NfsNetworkSection(share = nfs) }
                    }
                }
                if (!nfs.maproot_user.isNullOrEmpty() || !nfs.mapall_user.isNullOrEmpty()) {
                    item(key = "nfs-mapping") {
                        ShareCascadeItem(index = 2) { NfsUserMappingSection(share = nfs) }
                    }
                }
                if (nfs.security.isNotEmpty()) {
                    item(key = "nfs-security") {
                        ShareCascadeItem(index = 3) { NfsSecuritySection(share = nfs) }
                    }
                }
                if (nfs.aliases.isNotEmpty()) {
                    item(key = "nfs-aliases") {
                        ShareCascadeItem(index = 4) { NfsAliasesSection(share = nfs) }
                    }
                }
            }

            state.smbAcl?.let { acl ->
                item(key = "share-acl") {
                    ShareCascadeItem(index = 7) { SmbAclSection(acl = acl) }
                }
            }

            item(key = "share-footer") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                ) {
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    )

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete share?") },
            text = { Text("This removes the share configuration. Data on disk is not deleted.") },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteDialog = false
                        viewModel.delete()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun ShareCascadeItem(
    index: Int,
    content: @Composable ColumnScope.() -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp)
    ) {
        CascadeItem(index = index, content = content)
    }
}

@Composable
private fun ShareListItem(
    icon: ImageVector,
    text: String,
    tint: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
            tint = tint
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun ShareListBlock(
    title: String,
    items: List<String>,
    icon: ImageVector,
    tint: Color
) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Medium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    items.forEach { item ->
        ExpressiveDivider()
        ShareListItem(icon = icon, text = item, tint = tint)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ShareFeatureRow(features: List<Pair<String, ImageVector>>) {
    if (features.isEmpty()) return
    ExpressiveDivider()
    Text(
        text = "Features",
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Medium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    FlowRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        features.forEach { (label, icon) ->
            FeatureChip(text = label, icon = icon)
        }
    }
}

@Composable
private fun FeatureChip(text: String, icon: ImageVector) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(8.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(14.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

private fun smbFeatures(share: Shares.SmbShare): List<Pair<String, ImageVector>> = buildList {
    if (share.browsable) add("Browsable" to Icons.Default.Visibility)
    if (share.guestok == true) add("Guest Access" to Icons.Default.PersonOutline)
    if (share.ro == true) add("Read-Only" to Icons.Default.Lock)
    if (share.home == true) add("Home Share" to Icons.Default.Home)
    if (share.recyclebin == true) add("Recycle Bin" to Icons.Default.Delete)
    if (share.shadowcopy == true) add("Shadow Copy" to Icons.Default.ContentCopy)
    if (share.acl == true) add("ACL" to Icons.Default.AdminPanelSettings)
    if (share.streams == true) add("Streams" to Icons.Default.Stream)
    if (share.durablehandle == true) add("Durable Handle" to Icons.Default.Link)
}

private fun nfsFeatures(share: Shares.NfsShare): List<Pair<String, ImageVector>> = buildList {
    if (share.ro) add("Read-Only" to Icons.Default.Lock)
    if (share.locked) add("Locked" to Icons.Default.LockPerson)
    if (share.expose_snapshots) add("Snapshots Exposed" to Icons.Default.CameraAlt)
}

@Composable
private fun SmbAclSection(acl: Shares.SmbAcl) {
    ExpressiveSection(title = "Share ACL", icon = Icons.Default.Security) {
        ExpressiveInfoCard {
            if (acl.shareAcl.isEmpty()) {
                Text(
                    text = "No ACL entries.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                acl.shareAcl.forEachIndexed { index, entry ->
                    if (index > 0) ExpressiveDivider()
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Column {
                            Text(
                                text = entry.aeWhoStr ?: entry.aeWhoSid ?: "Unknown",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = listOfNotNull(entry.aeType, entry.aePerm).joinToString(" · "),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SmbBasicSection(share: Shares.SmbShare) {
    ExpressiveSection(title = "Basic Information", icon = Icons.Default.Info) {
        ExpressiveInfoCard {
            InfoRow("Share Name", share.name.orEmpty())
            ExpressiveDivider()
            InfoRow("Path", share.path)
            if (!share.path_suffix.isNullOrEmpty()) {
                ExpressiveDivider()
                InfoRow("Path Suffix", share.path_suffix)
            }
            if (!share.comment.isNullOrEmpty()) {
                ExpressiveDivider()
                InfoRow("Description", share.comment)
            }
            ExpressiveDivider()
            InfoRow("Purpose", share.purpose.orEmpty().ifEmpty { "General" })
            ShareFeatureRow(features = smbFeatures(share))
        }
    }
}

@Composable
private fun SmbAccessSection(share: Shares.SmbShare) {
    ExpressiveSection(title = "Access Control", icon = Icons.Default.Security) {
        ExpressiveInfoCard {
            InfoRow("Read-Only", if (share.ro == true) "Yes" else "No")
            ExpressiveDivider()
            InfoRow("Guest Access", if (share.guestok == true) "Allowed" else "Not Allowed")
            ExpressiveDivider()
            InfoRow("Browsable", if (share.browsable) "Yes" else "No")
            if (!share.vuid.isNullOrEmpty()) {
                ExpressiveDivider()
                InfoRow("VUID", share.vuid)
            }
            ExpressiveDivider()
            InfoRow("Locked", if (share.locked) "Yes" else "No")
        }
    }
}

@Composable
private fun SmbAdvancedSection(share: Shares.SmbShare) {
    ExpressiveSection(title = "Advanced Settings", icon = Icons.Default.Settings) {
        ExpressiveInfoCard {
            InfoRow("ACL Support", if (share.acl == true) "Enabled" else "Disabled")
            ExpressiveDivider()
            InfoRow("Alternate Data Streams", if (share.streams == true) "Enabled" else "Disabled")
            ExpressiveDivider()
            InfoRow("Durable Handles", if (share.durablehandle == true) "Enabled" else "Disabled")
            ExpressiveDivider()
            InfoRow("Apple Name Mangling", if (share.aapl_name_mangling == true) "Enabled" else "Disabled")
            ExpressiveDivider()
            InfoRow("Access Based Enumeration", if (share.abe == true) "Enabled" else "Disabled")
            ExpressiveDivider()
            InfoRow("Shadow Copies", if (share.shadowcopy == true) "Enabled" else "Disabled")
            ExpressiveDivider()
            InfoRow("FSRVP", if (share.fsrvp == true) "Enabled" else "Disabled")
            ExpressiveDivider()
            InfoRow("Recycle Bin", if (share.recyclebin == true) "Enabled" else "Disabled")
        }
    }
}

@Composable
private fun SmbNetworkSection(share: Shares.SmbShare) {
    ExpressiveSection(title = "Network Access", icon = Icons.Default.NetworkCheck) {
        ExpressiveInfoCard {
            if (!share.hostsallow.isNullOrEmpty()) {
                ShareListBlock(
                    title = "Allowed Hosts",
                    items = share.hostsallow,
                    icon = Icons.Default.CheckCircle,
                    tint = StatusTone.POSITIVE.color()
                )
            }
            if (!share.hostsdeny.isNullOrEmpty()) {
                if (!share.hostsallow.isNullOrEmpty()) ExpressiveDivider()
                ShareListBlock(
                    title = "Denied Hosts",
                    items = share.hostsdeny,
                    icon = Icons.Default.Cancel,
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
private fun SmbTimeMachineSection(share: Shares.SmbShare) {
    ExpressiveSection(title = "Time Machine", icon = Icons.Default.Backup) {
        ExpressiveInfoCard {
            InfoRow("Time Machine", "Enabled")
            ExpressiveDivider()
            InfoRow(
                "Quota",
                if (share.timemachine_quota != null && share.timemachine_quota > 0) {
                    "${share.timemachine_quota} GB"
                } else {
                    "No limit"
                }
            )
        }
    }
}

@Composable
private fun SmbAuditSection(share: Shares.SmbShare) {
    ExpressiveSection(title = "Audit Settings", icon = Icons.AutoMirrored.Filled.Assignment) {
        ExpressiveInfoCard {
            InfoRow("Auditing", "Enabled")
            if (share.audit.watch_list.isNotEmpty()) {
                ExpressiveDivider()
                ShareListBlock(
                    title = "Watch List",
                    items = share.audit.watch_list,
                    icon = Icons.Default.Visibility,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            if (share.audit.ignore_list.isNotEmpty()) {
                ExpressiveDivider()
                ShareListBlock(
                    title = "Ignore List",
                    items = share.audit.ignore_list,
                    icon = Icons.Default.VisibilityOff,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun SmbAuxSection(share: Shares.SmbShare) {
    ExpressiveSection(title = "Additional Configuration", icon = Icons.Default.Code) {
        ExpressiveInfoCard {
            Text(
                text = share.auxsmbconf.orEmpty(),
                style = MaterialTheme.typography.bodySmall,
                fontFamily = FontFamily.Monospace,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NfsBasicSection(share: Shares.NfsShare) {
    ExpressiveSection(title = "Basic Information", icon = Icons.Default.Info) {
        ExpressiveInfoCard {
            InfoRow("Path", share.path)
            ExpressiveDivider()
            InfoRow("ID", share.id.toString())
            if (share.comment.isNotEmpty()) {
                ExpressiveDivider()
                InfoRow("Description", share.comment)
            }
            ShareFeatureRow(features = nfsFeatures(share))
        }
    }
}

@Composable
private fun NfsNetworkSection(share: Shares.NfsShare) {
    ExpressiveSection(title = "Network Access", icon = Icons.Default.NetworkCheck) {
        ExpressiveInfoCard {
            if (share.networks.isNotEmpty()) {
                ShareListBlock(
                    title = "Allowed Networks",
                    items = share.networks,
                    icon = Icons.Default.NetworkCheck,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            if (share.hosts.isNotEmpty()) {
                if (share.networks.isNotEmpty()) ExpressiveDivider()
                ShareListBlock(
                    title = "Allowed Hosts",
                    items = share.hosts,
                    icon = Icons.Default.Computer,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun NfsUserMappingSection(share: Shares.NfsShare) {
    ExpressiveSection(title = "User Mapping", icon = Icons.Default.Person) {
        ExpressiveInfoCard {
            val mappings = buildList {
                if (!share.maproot_user.isNullOrEmpty()) add("Map Root User" to share.maproot_user)
                if (!share.maproot_group.isNullOrEmpty()) add("Map Root Group" to share.maproot_group)
                if (!share.mapall_user.isNullOrEmpty()) add("Map All User" to share.mapall_user)
                if (!share.mapall_group.isNullOrEmpty()) add("Map All Group" to share.mapall_group)
            }
            mappings.forEachIndexed { index, (label, value) ->
                if (index > 0) ExpressiveDivider()
                InfoRow(label, value)
            }
        }
    }
}

@Composable
private fun NfsSecuritySection(share: Shares.NfsShare) {
    ExpressiveSection(title = "Security", icon = Icons.Default.Security) {
        ExpressiveInfoCard {
            share.security.forEachIndexed { index, flavor ->
                if (index > 0) ExpressiveDivider()
                ShareListItem(
                    icon = Icons.Default.Security,
                    text = flavor,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun NfsAliasesSection(share: Shares.NfsShare) {
    ExpressiveSection(title = "Aliases", icon = Icons.AutoMirrored.Filled.Label) {
        ExpressiveInfoCard {
            share.aliases.forEachIndexed { index, alias ->
                if (index > 0) ExpressiveDivider()
                ShareListItem(
                    icon = Icons.AutoMirrored.Filled.Label,
                    text = alias,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
