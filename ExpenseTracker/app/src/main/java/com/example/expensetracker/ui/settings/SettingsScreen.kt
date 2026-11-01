package com.example.expensetracker.ui.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.expensetracker.util.CurrencyFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onLoggedOut: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenRecurring: () -> Unit,
    darkModeEnabled: Boolean,
    onToggleDarkMode: (Boolean) -> Unit,
    currencyCode: String,
    onChangeCurrency: (String) -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
    exportViewModel: ExportViewModel = hiltViewModel()
) {
    val exportState by exportViewModel.uiState.collectAsStateWithLifecycle()
    var exportMenuExpanded by remember { mutableStateOf(false) }
    var currencyMenuExpanded by remember { mutableStateOf(false) }

    Scaffold(topBar = { TopAppBar(title = { Text("Settings") }) }) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            ListItem(
                headlineContent = { Text("Profile") },
                supportingContent = { Text("Name, phone number") },
                modifier = Modifier.clickable { onOpenProfile() }
            )

            ListItem(
                headlineContent = { Text("Dark mode") },
                trailingContent = {
                    Switch(checked = darkModeEnabled, onCheckedChange = onToggleDarkMode)
                }
            )

            Row(modifier = Modifier.fillMaxWidth()) {
                ListItem(
                    headlineContent = { Text("Currency") },
                    supportingContent = {
                        val option = CurrencyFormatter.SUPPORTED.find { it.code == currencyCode }
                        Text("${option?.label ?: currencyCode} (${option?.symbol ?: ""})")
                    },
                    modifier = Modifier.fillMaxWidth().clickable { currencyMenuExpanded = true }
                )
                DropdownMenu(expanded = currencyMenuExpanded, onDismissRequest = { currencyMenuExpanded = false }) {
                    CurrencyFormatter.SUPPORTED.forEach { option ->
                        DropdownMenuItem(
                            text = { Text("${option.symbol}  ${option.label} (${option.code})") },
                            onClick = { currencyMenuExpanded = false; onChangeCurrency(option.code) }
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().clickable(enabled = !exportState.isExporting) { exportMenuExpanded = true },
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
            ) {
                ListItem(
                    headlineContent = { Text("Export expenses") },
                    supportingContent = { Text(exportState.errorMessage ?: "CSV or PDF, shared via any app") },
                    trailingContent = {
                        if (exportState.isExporting) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp))
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                DropdownMenu(expanded = exportMenuExpanded, onDismissRequest = { exportMenuExpanded = false }) {
                    DropdownMenuItem(
                        text = { Text("Export as CSV") },
                        onClick = { exportMenuExpanded = false; exportViewModel.exportCsv() }
                    )
                    DropdownMenuItem(
                        text = { Text("Export as PDF") },
                        onClick = { exportMenuExpanded = false; exportViewModel.exportPdf() }
                    )
                }
            }

            ListItem(
                headlineContent = { Text("Autopay & recurring expenses") },
                supportingContent = { Text("Subscriptions, rent, EMIs") },
                modifier = Modifier.clickable { onOpenRecurring() }
            )

            // Firestore already syncs everything to the cloud; this entry is really just
            // "your data restores automatically when you log in on a new device."
            ListItem(headlineContent = { Text("Backup & restore") }, supportingContent = { Text("Automatic via your account") })

            androidx.compose.foundation.layout.Spacer(modifier = Modifier.size(24.dp))

            Button(
                onClick = {
                    viewModel.logout()
                    onLoggedOut()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Log out")
            }
        }
    }
}
