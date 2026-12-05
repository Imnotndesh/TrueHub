package com.imnotndesh.truehub.ui.components.expressive

import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Undo
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumFloatingActionButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

enum class ToolbarActionEmphasis {
    Normal,
    Primary,
    Destructive,
}

data class ToolbarAction(
    val icon: ImageVector,
    val contentDescription: String,
    val onClick: () -> Unit,
    val enabled: Boolean = true,
    val emphasis: ToolbarActionEmphasis = ToolbarActionEmphasis.Normal,
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun FloatingActionToolbar(
    actions: List<ToolbarAction>,
    modifier: Modifier = Modifier,
) {
    HorizontalFloatingToolbar(
        expanded = true,
        modifier = modifier,
        content = {
            actions.forEachIndexed { index, action ->
                ToolbarActionButton(action)
                if (index < actions.lastIndex) {
                    Spacer(Modifier.width(6.dp))
                }
            }
        },
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun FormActionToolbar(
    onCancel: () -> Unit,
    onUndo: () -> Unit,
    onSave: () -> Unit,
    undoEnabled: Boolean,
    saveEnabled: Boolean,
    modifier: Modifier = Modifier,
    isSaving: Boolean = false,
    saveSuccess: Boolean = false,
    saveFailed: Boolean = false,
    cancelDescription: String = "Cancel",
    undoDescription: String = "Undo changes",
    saveDescription: String = "Save changes",
) {
    HorizontalFloatingToolbar(
        expanded = true,
        modifier = modifier,
        content = {
            IconButton(onClick = onCancel, enabled = !isSaving) {
                Icon(Icons.Default.Close, contentDescription = cancelDescription)
            }
            Spacer(Modifier.width(4.dp))
            IconButton(onClick = onUndo, enabled = undoEnabled && !isSaving) {
                Icon(Icons.Default.Undo, contentDescription = undoDescription)
            }
            Spacer(Modifier.width(8.dp))
            FilledIconButton(
                onClick = onSave,
                enabled = saveEnabled && !isSaving,
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                ),
            ) {
                when {
                    isSaving -> CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                    saveSuccess -> Icon(Icons.Default.Check, contentDescription = saveDescription)
                    saveFailed -> Icon(Icons.Default.Error, contentDescription = "Save failed, retry")
                    else -> Icon(Icons.Default.Save, contentDescription = saveDescription)
                }
            }
        },
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ActionFab(
    onClick: () -> Unit,
    icon: ImageVector,
    contentDescription: String,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
) {
    MediumFloatingActionButton(
        onClick = onClick,
        modifier = modifier,
        containerColor = containerColor,
        contentColor = contentColor,
    ) {
        Icon(icon, contentDescription = contentDescription)
    }
}

@Composable
private fun RowScope.ToolbarActionButton(action: ToolbarAction) {
    when (action.emphasis) {
        ToolbarActionEmphasis.Primary -> FilledIconButton(
            onClick = action.onClick,
            enabled = action.enabled,
            colors = IconButtonDefaults.filledIconButtonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
            ),
        ) {
            Icon(action.icon, contentDescription = action.contentDescription)
        }
        ToolbarActionEmphasis.Destructive -> FilledIconButton(
            onClick = action.onClick,
            enabled = action.enabled,
            colors = IconButtonDefaults.filledIconButtonColors(
                containerColor = MaterialTheme.colorScheme.errorContainer,
                contentColor = MaterialTheme.colorScheme.onErrorContainer,
                disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
            ),
        ) {
            Icon(action.icon, contentDescription = action.contentDescription)
        }
        ToolbarActionEmphasis.Normal -> IconButton(
            onClick = action.onClick,
            enabled = action.enabled,
        ) {
            Icon(
                imageVector = action.icon,
                contentDescription = action.contentDescription,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
