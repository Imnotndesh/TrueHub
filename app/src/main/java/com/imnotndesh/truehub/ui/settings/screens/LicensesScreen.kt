package com.imnotndesh.truehub.ui.settings.screens

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.imnotndesh.truehub.R
import com.imnotndesh.truehub.data.api.TrueNASApiManager
import com.imnotndesh.truehub.ui.components.CascadeItem
import com.imnotndesh.truehub.ui.components.CollapsingScreen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader

@SuppressLint("LocalContextResourcesRead")
@Composable
fun LicensesScreen(
    manager: TrueNASApiManager,
    onNavigateBack: () -> Unit = {},
) {
    var licenseText by remember { mutableStateOf("Loading...") }
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        licenseText = withContext(Dispatchers.IO) {
            try {
                val inputStream = context.resources.openRawResource(R.raw.gpl_v3)
                BufferedReader(InputStreamReader(inputStream)).use { reader ->
                    reader.readText()
                }
            } catch (e: Exception) {
                "Failed to load license."
            }
        }
    }

    CollapsingScreen(
        title = "Licenses",
        subtitle = "Open Source Licenses",
        onBack = onNavigateBack,
        content = {
            CascadeItem(index = 0) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "GNU General Public License v3.0",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "This application is licensed under GPL-3.0",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = licenseText,
                style = MaterialTheme.typography.bodySmall,
                fontFamily = FontFamily.Monospace,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            }
            }
        }
    )
}
