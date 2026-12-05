package com.imnotndesh.truehub.ui.homepage.instancesettings.apikeys
import com.imnotndesh.truehub.ui.components.expressive.ExpressiveStatusText
import com.imnotndesh.truehub.ui.adaptive.LocalTrueHubWindow
import com.imnotndesh.truehub.ui.adaptive.ListDetailLayout

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButtonMenu
import androidx.compose.material3.FloatingActionButtonMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleFloatingActionButton
import androidx.compose.material3.ToggleFloatingActionButtonDefaults.animateIcon
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.animateFloatingActionButton
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.imnotndesh.truehub.ui.components.expressive.StatusTone
import com.imnotndesh.truehub.data.api.TrueNASApiManager
import com.imnotndesh.truehub.data.models.System
import com.imnotndesh.truehub.ui.components.CollapsingScreen
import com.imnotndesh.truehub.ui.components.LoadingScreen

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ApiKeyListScreen(
    manager: TrueNASApiManager,
    onNavigateBack: () -> Unit = {},
    onNavigateToDetail: (Int) -> Unit = {},
    onNavigateToCreate: () -> Unit = {}
) {
    val vm: ApiKeyViewModel = hiltViewModel()
    val uiState by vm.listState.collectAsState()
    val window = LocalTrueHubWindow.current
    var selectedKeyId by rememberSaveable { mutableStateOf<Int?>(null) }
    val showDetail = window.isAtLeastExpanded && selectedKeyId != null

    LaunchedEffect(Unit) { vm.loadKeys() }

    ListDetailLayout(
        showDetail = showDetail,
        modifier = Modifier.fillMaxSize(),
        list = {
            CollapsingScreen(
                title = "API Keys",
                subtitle = "${uiState.filteredKeys.size} / ${uiState.keys.size} key(s)",
                onBack = onNavigateBack,
                error = uiState.error,
                onDismissError = { vm.clearListError() },
                onRefresh = { vm.refreshKeys() },
                refreshing = uiState.isRefreshing,
                fab = {
                    ApiKeysFabMenu(
                        onAddClick = onNavigateToCreate,
                        onToggleMyKeys = { vm.toggleMyKeys() },
                        showMyKeys = uiState.showMyKeys
                    )
                },
                lazyContent = {
                    item {
                        OutlinedTextField(
                            value = uiState.searchQuery,
                            onValueChange = { vm.setSearchQuery(it) },
                            placeholder = { Text("Search keys…") },
                            leadingIcon = {
                                Icon(
                                    Icons.Default.Search,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            },
                            trailingIcon = {
                                if (uiState.searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { vm.setSearchQuery("") }) {
                                        Icon(Icons.Default.Clear, contentDescription = "Clear search")
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
                            shape = RoundedCornerShape(16.dp), singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                                unfocusedContainerColor = MaterialTheme.colorScheme.surface
                            )
                        )
                    }

                    item {
                        LazyRow(
                            Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val allSel = uiState.filterRevoked == null && uiState.filterLocal == null && !uiState.showMyKeys
                            item {
                                FilterChip(selected = allSel, onClick = {
                                    if (uiState.showMyKeys) vm.toggleMyKeys()
                                    vm.setFilterRevoked(null); vm.setFilterLocal(null)
                                }, label = { Text("All") })
                            }
                            item {
                                FilterChip(
                                    selected = uiState.showMyKeys,
                                    onClick = { vm.toggleMyKeys() },
                                    label = { Text("My Keys") }
                                )
                            }
                            item {
                                FilterChip(
                                    selected = uiState.filterRevoked == false && !uiState.showMyKeys,
                                    onClick = {
                                        if (uiState.showMyKeys) vm.toggleMyKeys()
                                        vm.setFilterRevoked(if (uiState.filterRevoked == false) null else false)
                                    }, label = { Text("Active") }, enabled = !uiState.showMyKeys
                                )
                            }
                            item {
                                FilterChip(
                                    selected = uiState.filterRevoked == true && !uiState.showMyKeys,
                                    onClick = {
                                        if (uiState.showMyKeys) vm.toggleMyKeys()
                                        vm.setFilterRevoked(if (uiState.filterRevoked == true) null else true)
                                    }, label = { Text("Revoked") }, enabled = !uiState.showMyKeys
                                )
                            }
                            item {
                                FilterChip(
                                    selected = uiState.filterLocal == true && !uiState.showMyKeys,
                                    onClick = {
                                        if (uiState.showMyKeys) vm.toggleMyKeys()
                                        vm.setFilterLocal(if (uiState.filterLocal == true) null else true)
                                    }, label = { Text("Local") }, enabled = !uiState.showMyKeys
                                )
                            }
                        }
                    }

                    if (uiState.isLoading) {
                        item {
                            Box(Modifier.fillParentMaxHeight(0.6f)) {
                                LoadingScreen("Loading API keys...")
                            }
                        }
                    } else {
                        items(uiState.filteredKeys, key = { it.id }) { key ->
                            KeyCard(key = key, onClick = { onNavigateToDetail(key.id) })
                        }
                    }
                }
            )
        },
        detail = {
            selectedKeyId?.let { keyId ->
                ApiKeyDetailScreen(
                    keyId = keyId,
                    manager = manager,
                    onNavigateBack = { selectedKeyId = null }
                )
            }
        }
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ApiKeysFabMenu(
    onAddClick: () -> Unit,
    onToggleMyKeys: () -> Unit,
    showMyKeys: Boolean
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    val cs = MaterialTheme.colorScheme
    BackHandler(expanded) { expanded = false }
    FloatingActionButtonMenu(
        expanded = expanded,
        horizontalAlignment = Alignment.End,
        button = {
            TooltipBox(
                positionProvider = TooltipDefaults.rememberTooltipPositionProvider(
                    if (expanded) TooltipAnchorPosition.Start else TooltipAnchorPosition.Above
                ),
                tooltip = { PlainTooltip { Text(if (expanded) "Close" else "Add key") } },
                state = rememberTooltipState()
            ) {
                ToggleFloatingActionButton(
                    modifier = Modifier.animateFloatingActionButton(true, Alignment.BottomEnd),
                    checked = expanded, onCheckedChange = { expanded = it },
                    containerColor = { androidx.compose.ui.graphics.lerp(cs.primaryContainer, cs.primaryContainer, it) }
                ) {
                    val v by remember { derivedStateOf { if (checkedProgress > 0.5f) Icons.Filled.Close else Icons.Filled.Add } }
                    Icon(rememberVectorPainter(v), contentDescription = null, tint = cs.primary, modifier = Modifier.animateIcon({ checkedProgress }))
                }
            }
        }
    ) {
        FloatingActionButtonMenuItem(
            onClick = { expanded = false; onAddClick() },
            icon = { Icon(Icons.Default.Add, contentDescription = null) },
            text = { Text("New API Key") }
        )
        FloatingActionButtonMenuItem(
            onClick = { expanded = false; onToggleMyKeys() },
            icon = { Icon(Icons.Default.Key, contentDescription = null) },
            text = { Text(if (showMyKeys) "All Keys" else "My Keys") }
        )
    }
}

@Composable
private fun KeyCard(key: System.ApiKeyEntry, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.Key,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp)
            )
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    key.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    key.username ?: "System",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(8.dp))
            ExpressiveStatusText(
                label = if (key.revoked) "Revoked" else "Active",
                tone = if (key.revoked) StatusTone.NEGATIVE else StatusTone.POSITIVE
            )
            Spacer(Modifier.width(4.dp))
            Icon(
                Icons.Default.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
