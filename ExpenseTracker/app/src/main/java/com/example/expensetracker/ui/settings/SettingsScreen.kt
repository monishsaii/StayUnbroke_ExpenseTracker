package com.example.expensetracker.ui.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onLoggedOut: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenRecurring: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    // TODO(Phase 2): back this with DataStore so the preference survives process death,
    // and read it in ExpenseTrackerNavGraph's root Composable to drive ExpenseTrackerTheme(darkTheme = ...).
    var darkModeEnabled by remember { mutableStateOf(false) }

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
                    Switch(checked = darkModeEnabled, onCheckedChange = { darkModeEnabled = it })
                }
            )

            // TODO(Phase 2): "Export to CSV/PDF" — query ExpenseRepository.observeExpenses(),
            // write via OpenCSV / PdfDocument, share through FileProvider.
            ListItem(headlineContent = { Text("Export expenses (CSV/PDF)") }, supportingContent = { Text("Coming soon") })

            ListItem(
                headlineContent = { Text("Autopay & recurring expenses") },
                supportingContent = { Text("Subscriptions, rent, EMIs") },
                modifier = Modifier.clickable { onOpenRecurring() }
            )

            // Firestore already syncs everything to the cloud; this entry is really just
            // "your data restores automatically when you log in on a new device."
            ListItem(headlineContent = { Text("Backup & restore") }, supportingContent = { Text("Automatic via your account") })

            Spacer(modifier = Modifier.size(24.dp))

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
