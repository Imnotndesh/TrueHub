package com.imnotndesh.truehub.ui.homepage.instancesettings.users
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PersonOff
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.traversalIndex
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.imnotndesh.truehub.data.api.TrueNASApiManager
import com.imnotndesh.truehub.data.models.System
import com.imnotndesh.truehub.ui.adaptive.ListDetailLayout
import com.imnotndesh.truehub.ui.adaptive.LocalTrueHubWindow
import com.imnotndesh.truehub.ui.components.CollapsingScreen
import com.imnotndesh.truehub.ui.components.LoadingScreen
import com.imnotndesh.truehub.ui.components.expressive.ExpressiveSection
import com.imnotndesh.truehub.ui.components.expressive.ExpressiveStatusText
import com.imnotndesh.truehub.ui.components.expressive.StatusTone
import com.imnotndesh.truehub.ui.components.expressive.color


@Composable
fun UserListScreen(
    manager: TrueNASApiManager,
    onNavigateBack: () -> Unit = {},
    onNavigateToUserDetail: (Int) -> Unit = {},
    onNavigateToCreateUser: () -> Unit = {},
    onNavigateToSetupAdmin: () -> Unit = {},
    ) {
    val viewModel: UserSettingsViewModel = hiltViewModel()
    val uiState by viewModel.listState.collectAsState()
    val window = LocalTrueHubWindow.current
    var selectedUserId by rememberSaveable { mutableStateOf<Int?>(null) }
    val showDetail = window.isAtLeastExpanded && selectedUserId != null

    LaunchedEffect(Unit) { viewModel.loadUsers() }

    ListDetailLayout(
        showDetail = showDetail,
        modifier = Modifier.fillMaxSize(),
        list = {
        CollapsingScreen(
            title = "Users",
            subtitle = "${uiState.filteredUsers.size} / ${uiState.users.size} user(s)",
            onBack = onNavigateBack,
            error = uiState.error,
            onDismissError = { viewModel.clearListError() },
            onRefresh = { viewModel.refreshUsers() },
            refreshing = uiState.isRefreshing,
            fab = {
                UserFabMenu(
                    onCreateUserClick = onNavigateToCreateUser,
                    onSetupAdminClick = onNavigateToSetupAdmin
                )
            },
            lazyContent = {
                    item {
                        Box(Modifier.padding(horizontal = 20.dp)) {
                            ExpressiveSection(title = "Users", icon = Icons.Default.Person) {}
                        }
                    }
                    item {
                    OutlinedTextField(
                        value = uiState.searchQuery,
                        onValueChange = { viewModel.setSearchQuery(it) },
                        placeholder = { Text("Search users…") },
                        leadingIcon = {
                            Icon(
                                Icons.Default.Search,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        trailingIcon = {
                            if (uiState.searchQuery.isNotEmpty()) {
                                IconButton(onClick = { viewModel.setSearchQuery("") }) {
                                    Icon(
                                        Icons.Default.Clear,
                                        contentDescription = "Clear",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 8.dp),
                        shape = RoundedCornerShape(16.dp),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface
                        )
                    )
                    }

                    item {
                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            FilterChip(
                                selected = uiState.filterLocked == null
                                        && uiState.filterSmb == null
                                        && uiState.filterBuiltin == null
                                        && uiState.filterRole == null,
                                onClick = {
                                    viewModel.setFilterLocked(null)
                                    viewModel.setFilterSmb(null)
                                    viewModel.setFilterBuiltin(null)
                                    viewModel.setFilterRole(null)
                                },
                                label = { Text("All") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer
                                )
                            )
                        }
                        item {
                            val sel = uiState.filterLocked == true
                            FilterChip(
                                selected = sel,
                                onClick = {
                                    viewModel.setFilterLocked(if (sel) null else true)
                                },
                                label = { Text("Locked") },
                                leadingIcon = if (sel) null else null,
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.errorContainer
                                )
                            )
                        }
                        item {
                            val sel = uiState.filterLocked == false
                            FilterChip(
                                selected = sel,
                                onClick = {
                                    viewModel.setFilterLocked(if (sel) null else false)
                                },
                                label = { Text("Unlocked") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.tertiaryContainer
                                )
                            )
                        }
                        item {
                            val sel = uiState.filterSmb == true
                            FilterChip(
                                selected = sel,
                                onClick = {
                                    viewModel.setFilterSmb(if (sel) null else true)
                                },
                                label = { Text("SMB") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer
                                )
                            )
                        }
                        item {
                            val sel = uiState.filterBuiltin == true
                            FilterChip(
                                selected = sel,
                                onClick = {
                                    viewModel.setFilterBuiltin(if (sel) null else true)
                                },
                                label = { Text("System") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.tertiaryContainer
                                )
                            )
                        }
                        item {
                            val sel = uiState.filterBuiltin == false
                            FilterChip(
                                selected = sel,
                                onClick = {
                                    viewModel.setFilterBuiltin(if (sel) null else false)
                                },
                                label = { Text("Local") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer
                                )
                            )
                        }
                        item {
                            val sel = uiState.filterRole == "FULL_ADMIN"
                            FilterChip(
                                selected = sel,
                                onClick = {
                                    viewModel.setFilterRole(if (sel) null else "FULL_ADMIN")
                                },
                                label = { Text("Admin") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.errorContainer
                                )
                            )
                        }
                    }
                    }

                    when {
                        uiState.isLoading -> item {
                            Box(Modifier.fillParentMaxHeight(0.6f)) {
                                LoadingScreen("Loading users...")
                            }
                        }
                        uiState.filteredUsers.isEmpty() -> item {
                            Box(Modifier.fillParentMaxHeight(0.6f)) {
                                EmptyUsersState(
                                    hasFilters = uiState.searchQuery.isNotBlank() ||
                                            uiState.filterLocked != null ||
                                            uiState.filterSmb != null ||
                                            uiState.filterBuiltin != null ||
                                            uiState.filterRole != null
                                )
                            }
                        }
                        else -> items(uiState.filteredUsers, key = { it.id!! }) { user ->
                            Box(Modifier.padding(horizontal = 20.dp, vertical = 6.dp)) {
                                UserCard(
                                    user = user,
                                    onClick = { onNavigateToUserDetail(user.id!!) }
                                )
                            }
                        }
                    }
            }
        )
            },
            detail = {
                selectedUserId?.let { userId ->
                    UserDetailScreen(
                        userId = userId,
                        manager = manager,
                        onNavigateBack = { selectedUserId = null }
                    )
                }
            }
        )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun UserFabMenu(
    onCreateUserClick: () -> Unit,
    onSetupAdminClick: () -> Unit
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    val colorScheme = MaterialTheme.colorScheme

    BackHandler(expanded) { expanded = false }

    FloatingActionButtonMenu(
        expanded = expanded,
        horizontalAlignment = Alignment.End,
        button = {
            TooltipBox(
                positionProvider = TooltipDefaults.rememberTooltipPositionProvider(
                    if (expanded) TooltipAnchorPosition.Start else TooltipAnchorPosition.Above
                ),
                tooltip = {
                    PlainTooltip(
                        modifier = Modifier.semantics {
                            liveRegion = LiveRegionMode.Assertive
                            paneTitle = "User creation options"
                        }
                    ) {
                        Text(if (expanded) "Close" else "Add user")
                    }
                },
                state = rememberTooltipState()
            ) {
                ToggleFloatingActionButton(
                    modifier = Modifier
                        .semantics {
                            traversalIndex = -1f
                            stateDescription = if (expanded) "Expanded" else "Collapsed"
                            contentDescription = "User creation options"
                        }
                        .animateFloatingActionButton(
                            visible = true,
                            alignment = Alignment.BottomEnd
                        ),
                    checked = expanded,
                    onCheckedChange = { expanded = it },
                    containerColor = { progress ->
                        androidx.compose.ui.graphics.lerp(
                            colorScheme.primaryContainer,
                            colorScheme.primaryContainer,
                            progress
                        )
                    }
                ) {
                    val imageVector by remember {
                        derivedStateOf {
                            if (checkedProgress > 0.5f) Icons.Filled.Close else Icons.Filled.Add
                        }
                    }
                    Icon(
                        painter = rememberVectorPainter(imageVector),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.animateIcon({ checkedProgress })
                    )
                }
            }
        }
    ) {
        FloatingActionButtonMenuItem(
            onClick = { expanded = false; onCreateUserClick() },
            icon = { Icon(Icons.Default.PersonAdd, contentDescription = null) },
            text = { Text("Create User") }
        )
        FloatingActionButtonMenuItem(
            onClick = { expanded = false; onSetupAdminClick() },
            icon = { Icon(Icons.Default.AdminPanelSettings, contentDescription = null) },
            text = { Text("Setup Local Admin") }
        )
    }
}

@Composable
private fun EmptyUsersState(hasFilters: Boolean) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.Person,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = if (hasFilters) "No users match your filters"
            else "No users found",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = if (hasFilters) "Try adjusting your search or filter criteria"
            else "Tap the + button to add a new user",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
        )
    }
}

@Composable
private fun UserCard(
    user: System.UserCreateUpdateResult,
    onClick: () -> Unit
) {
    val isLocked = user.locked
    val statusColor by animateColorAsState(
        targetValue = when {
            isLocked -> StatusTone.NEGATIVE.color()
            user.builtin -> StatusTone.INFO.color()
            user.roles.contains("FULL_ADMIN") -> MaterialTheme.colorScheme.tertiary
            else -> StatusTone.POSITIVE.color()
        },
        label = "statusColor"
    )

        Card(
            modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = androidx.compose.foundation.BorderStroke(
                1.dp,
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (user.builtin) Icons.Default.PersonOff
                else Icons.Default.Person,
                contentDescription = null,
                tint = if (isLocked) MaterialTheme.colorScheme.error
                else MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp)
            )

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    user.username,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    user.full_name,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            ExpressiveStatusText(
                label = when {
                    isLocked -> "Locked"
                    user.builtin -> "System"
                    user.roles.contains("FULL_ADMIN") -> "Admin"
                    else -> "Active"
                },
                tone = if (isLocked) StatusTone.NEGATIVE else StatusTone.NEUTRAL
            )

            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                modifier = Modifier.size(18.dp)
            )
        }
        }
}
