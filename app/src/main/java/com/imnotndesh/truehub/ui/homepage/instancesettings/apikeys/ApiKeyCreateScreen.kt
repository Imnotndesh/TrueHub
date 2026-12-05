package com.imnotndesh.truehub.ui.homepage.instancesettings.apikeys

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.imnotndesh.truehub.data.api.TrueNASApiManager
import com.imnotndesh.truehub.data.models.System
import com.imnotndesh.truehub.ui.adaptive.LocalTrueHubWindow
import com.imnotndesh.truehub.ui.adaptive.TrueHubWindow
import com.imnotndesh.truehub.ui.adaptive.fakeTrueHubWindow
import com.imnotndesh.truehub.ui.adaptive.ProvideTrueHubWindowForPreview
import com.imnotndesh.truehub.ui.adaptive.WidthClass
import com.imnotndesh.truehub.ui.components.CascadeItem
import com.imnotndesh.truehub.ui.components.CollapsingScreen
import com.imnotndesh.truehub.ui.components.expressive.ExpressiveInfoCard
import com.imnotndesh.truehub.ui.components.expressive.ExpressiveSection
import com.imnotndesh.truehub.ui.components.expressive.FormActionToolbar
import androidx.compose.ui.tooling.preview.Preview
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ApiKeyCreateScreen(
    manager: TrueNASApiManager,
    onNavigateBack: () -> Unit = {}
) {
    val vm: ApiKeyViewModel = hiltViewModel()
    val uiState by vm.createState.collectAsState()
    val clipboard = LocalClipboardManager.current
    val window = LocalTrueHubWindow.current

    var name by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var expiresAt by remember { mutableStateOf("") }

    LaunchedEffect(Unit) { vm.loadEligibleUsers() }

    LaunchedEffect(uiState.createResult) {
        if (uiState.createResult != null) {
            uiState.createResult?.key?.let {
                clipboard.setText(AnnotatedString(it))
            }
        }
    }

    val canCreate = uiState.eligibleUsers.any { it.username == username }
    val onCancel: () -> Unit = onNavigateBack
    val onCreate: () -> Unit = {
        if (canCreate) {
            vm.createKey(
                System.ApiKeyCreate(
                    name = name.ifBlank { "nobody" },
                    username = username,
                    expires_at = expiresAt.ifBlank { null }
                )
            )
        }
    }
    val hasChanges = name.isNotEmpty() || username.isNotEmpty() || expiresAt.isNotEmpty()

    CollapsingScreen(
        title = "Create API Key",
        subtitle = "Generate a new API access key",
        onBack = onNavigateBack,
        error = uiState.error,
        onDismissError = { vm.clearCreateError() },
        bottomBar = {
            if (uiState.createResult == null) {
                FormActionToolbar(
                    onCancel = onCancel,
                    onUndo = {
                        name = ""
                        username = ""
                        expiresAt = ""
                    },
                    onSave = onCreate,
                    undoEnabled = hasChanges,
                    saveEnabled = canCreate && !uiState.isCreating,
                    isSaving = uiState.isCreating,
                    saveDescription = "Create key"
                )
            }
        },
        content = {
            ApiKeyCreateContent(
                window = window,
                name = name,
                onNameChange = { name = it },
                username = username,
                onUsernameChange = { username = it },
                users = uiState.eligibleUsers,
                isLoadingUsers = uiState.isLoadingUsers,
                expiresAt = expiresAt,
                onExpiresAtChange = { expiresAt = it },
                canCreate = canCreate,
                createResult = uiState.createResult,
                onCreate = onCreate,
                onDismissReveal = { vm.clearCreateResult(); onNavigateBack() }
            )
        }
    )
}

@Composable
private fun ApiKeyCreateContent(
    window: TrueHubWindow,
    name: String,
    onNameChange: (String) -> Unit,
    username: String,
    onUsernameChange: (String) -> Unit,
    users: List<System.UserCreateUpdateResult>,
    isLoadingUsers: Boolean,
    expiresAt: String,
    onExpiresAtChange: (String) -> Unit,
    canCreate: Boolean,
    createResult: System.ApiKeyEntryWithKey?,
    onCreate: () -> Unit,
    onDismissReveal: () -> Unit,
) {
    if (createResult != null) {
        CreditCardKeyDialog(
            keyName = createResult.name,
            keyValue = createResult.key,
            onDismiss = onDismissReveal
        )
    } else {
        val fullWidth = window.isCompactWidth

        Column(
            modifier = Modifier
                .onPreviewKeyEvent { event ->
                    if (event.type == KeyEventType.KeyDown && event.isCtrlPressed && event.key == Key.Enter && canCreate) {
                        onCreate()
                        true
                    } else {
                        false
                    }
                },
            verticalArrangement = Arrangement.spacedBy(if (fullWidth) 16.dp else 12.dp)
        ) {
            CascadeItem(index = 0) {
                ExpressiveSection(title = "Key Details", icon = Icons.Default.VpnKey) {
                    ExpressiveInfoCard {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedTextField(
                                value = name,
                                onValueChange = onNameChange,
                                label = { Text("Key Name") },
                                placeholder = { Text("e.g. My App Key") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )
                            UserPickerField(
                                users = users,
                                selectedUsername = username,
                                isLoading = isLoadingUsers,
                                onSelected = onUsernameChange
                            )
                            ExpiryDateField(
                                value = expiresAt,
                                onValueChange = onExpiresAtChange
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun UserPickerField(
    users: List<System.UserCreateUpdateResult>,
    selectedUsername: String,
    isLoading: Boolean,
    onSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    val selected = users.firstOrNull { it.username == selectedUsername }
    val displayValue = selected?.let { user ->
        if (user.full_name.isNotBlank()) "${user.username} · ${user.full_name}" else user.username
    } ?: selectedUsername

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { if (!isLoading) expanded = it },
        modifier = modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = displayValue,
            onValueChange = {},
            readOnly = true,
            label = { Text("Username *") },
            placeholder = {
                Text(if (isLoading) "Loading users…" else "Select a user")
            },
            trailingIcon = {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                } else {
                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                }
            },
            supportingText = {
                Text("System accounts are not eligible.")
            },
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled = !isLoading),
            singleLine = true
        )
        ExposedDropdownMenu(
            expanded = expanded && !isLoading,
            onDismissRequest = { expanded = false }
        ) {
            if (users.isEmpty()) {
                DropdownMenuItem(
                    text = { Text(if (isLoading) "Loading users…" else "No eligible users") },
                    onClick = {},
                    enabled = false
                )
            }
            users.forEach { user ->
                DropdownMenuItem(
                    text = {
                        Column {
                            Text(user.username, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            if (user.full_name.isNotBlank()) {
                                Text(
                                    user.full_name,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    },
                    onClick = {
                        onSelected(user.username)
                        expanded = false
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExpiryDateField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showPicker by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = value,
            onValueChange = {},
            readOnly = true,
            label = { Text("Expires At (optional)") },
            placeholder = { Text("No expiry") },
            trailingIcon = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (value.isNotBlank()) {
                        IconButton(onClick = { onValueChange("") }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear expiry")
                        }
                    }
                    IconButton(onClick = { showPicker = true }) {
                        Icon(Icons.Default.CalendarMonth, contentDescription = "Pick expiry date")
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        // Make the text area open the calendar while keeping the trailing
        // icons (clear / picker) tappable.
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(end = 96.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { showPicker = true }
        )
    }

    if (showPicker) {
        val todayUtc = remember {
            LocalDate.now(ZoneOffset.UTC).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        }
        val state = rememberDatePickerState(
            initialSelectedDateMillis = parseApiDate(value),
            selectableDates = remember(todayUtc) {
                object : SelectableDates {
                    override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                        utcTimeMillis >= todayUtc

                    override fun isSelectableYear(year: Int): Boolean =
                        year >= LocalDate.now(ZoneOffset.UTC).year
                }
            }
        )
        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        state.selectedDateMillis?.let { onValueChange(formatApiDate(it)) }
                        showPicker = false
                    }
                ) { Text("Set") }
            },
            dismissButton = {
                TextButton(onClick = { showPicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(
                state = state,
                title = {
                    Text(
                        text = "Expiry date",
                        modifier = Modifier.padding(start = 24.dp, top = 16.dp)
                    )
                },
                showModeToggle = false
            )
        }
    }
}

/** API keys expect an ISO `yyyy-MM-dd` date. */
private fun formatApiDate(utcMillis: Long): String =
    Instant.ofEpochMilli(utcMillis).atZone(ZoneOffset.UTC).toLocalDate().toString()

private fun parseApiDate(value: String): Long? = runCatching {
    LocalDate.parse(value).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
}.getOrNull()

@Preview(name = "Create API Key — compact", widthDp = 400, heightDp = 800)
@Composable
private fun ApiKeyCreateFormCompactPreview() {
    PreviewShell(WidthClass.Compact)
}

@Preview(name = "Create API Key — medium", widthDp = 800, heightDp = 1000)
@Composable
private fun ApiKeyCreateFormMediumPreview() {
    PreviewShell(WidthClass.Medium)
}

@Preview(name = "Create API Key — expanded", widthDp = 1200, heightDp = 900)
@Composable
private fun ApiKeyCreateFormExpandedPreview() {
    PreviewShell(WidthClass.Expanded)
}

@Preview(name = "API Key created — reveal", widthDp = 400, heightDp = 800)
@Composable
private fun ApiKeyRevealPreview() {
    ProvideTrueHubWindowForPreview(WidthClass.Compact) {
        CreditCardKeyDialog(
            keyName = "My App Key",
            keyValue = "1-abcdef0123456789abcdef0123456789abcdef0123456789abcdef0123456789",
            onDismiss = {}
        )
    }
}

private val previewUsers = listOf(
    System.UserCreateUpdateResult(
        id = 1,
        uid = 3000,
        username = "media",
        full_name = "Media User",
        builtin = false,
        groups = emptyList(),
        local = true,
        immutable = false,
        twofactor_auth_configured = false,
        password_change_required = false,
        roles = listOf("READONLY_ADMIN"),
        api_keys = emptyList()
    ),
    System.UserCreateUpdateResult(
        id = 2,
        uid = 3001,
        username = "backup",
        full_name = "Backup Runner",
        builtin = false,
        groups = emptyList(),
        local = true,
        immutable = false,
        twofactor_auth_configured = false,
        password_change_required = false,
        roles = emptyList(),
        api_keys = emptyList()
    )
)

@Composable
private fun PreviewShell(width: WidthClass) {
    val window = fakeTrueHubWindow(width)
    ProvideTrueHubWindowForPreview {
        var name by remember { mutableStateOf("") }
        var username by remember { mutableStateOf("") }
        var expiresAt by remember { mutableStateOf("") }
        CollapsingScreen(
            title = "Create API Key",
            subtitle = "Generate a new API access key",
            onBack = {},
            content = {
                ApiKeyCreateContent(
                    window = window,
                    name = name,
                    onNameChange = { name = it },
                    username = username,
                    onUsernameChange = { username = it },
                    users = previewUsers,
                    isLoadingUsers = false,
                    expiresAt = expiresAt,
                    onExpiresAtChange = { expiresAt = it },
                    canCreate = previewUsers.any { it.username == username },
                    createResult = null,
                    onCreate = {},
                    onDismissReveal = {}
                )
            }
        )
    }
}
