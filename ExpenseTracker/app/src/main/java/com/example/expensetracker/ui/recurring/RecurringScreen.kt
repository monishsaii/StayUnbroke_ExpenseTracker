package com.example.expensetracker.ui.recurring

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.expensetracker.ui.components.CategoryChip

private val frequencies = listOf("daily", "weekly", "monthly")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecurringScreen(
    onBack: () -> Unit,
    viewModel: RecurringViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Autopay & recurring") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { viewModel.openForm() }) {
                Icon(Icons.Default.Add, contentDescription = "Add autopay rule")
            }
        }
    ) { padding ->
        if (uiState.templates.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "No autopay rules yet. Add subscriptions, rent, or EMIs and they'll be logged automatically when due.",
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxSize().padding(padding)
            ) {
                items(uiState.templates, key = { it.id }) { template ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(text = template.category, style = MaterialTheme.typography.bodyLarge)
                                Text(
                                    text = "${com.example.expensetracker.ui.theme.formatMoney(template.amount)} · ${describeFrequency(template)}",
                                    style = MaterialTheme.typography.labelMedium
                                )
                                if (template.note.isNotBlank()) {
                                    Text(text = template.note, style = MaterialTheme.typography.labelMedium)
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Switch(checked = template.isActive, onCheckedChange = { viewModel.toggleActive(template) })
                                IconButton(onClick = { viewModel.deleteTemplate(template) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete rule")
                                }
                            }
                        }
                    }
                }
            }
        }

        if (uiState.isFormOpen) {
            AlertDialog(
                onDismissRequest = { viewModel.closeForm() },
                title = { Text("New autopay rule") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = uiState.form.amountText,
                            onValueChange = viewModel::onAmountChange,
                            label = { Text("Amount (${com.example.expensetracker.ui.theme.currencySymbol()})") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(uiState.categories) { category ->
                                CategoryChip(
                                    category = category,
                                    selected = category.name == uiState.form.category,
                                    onClick = { viewModel.onCategoryChange(category.name) }
                                )
                            }
                        }

                        OutlinedTextField(
                            value = uiState.form.note,
                            onValueChange = viewModel::onNoteChange,
                            label = { Text("Note (e.g. Netflix, Rent)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            frequencies.forEach { freq ->
                                FilterChip(
                                    selected = uiState.form.frequency == freq,
                                    onClick = { viewModel.onFrequencyChange(freq) },
                                    label = { Text(freq.replaceFirstChar { it.uppercase() }) }
                                )
                            }
                        }

                        if (uiState.form.frequency == "monthly") {
                            OutlinedTextField(
                                value = uiState.form.dayOfMonth.toString(),
                                onValueChange = { value -> value.toIntOrNull()?.let(viewModel::onDayOfMonthChange) },
                                label = { Text("Day of month (1-28)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        uiState.form.errorMessage?.let { message ->
                            Text(text = message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                },
                confirmButton = {
                    Button(onClick = { viewModel.saveTemplate() }, enabled = !uiState.isSaving) { Text("Save") }
                },
                dismissButton = {
                    Button(onClick = { viewModel.closeForm() }) { Text("Cancel") }
                }
            )
        }
    }
}

private fun describeFrequency(template: com.example.expensetracker.data.model.RecurringTemplate): String = when (template.frequency) {
    "daily" -> "Every day"
    "weekly" -> "Every week"
    "monthly" -> "Monthly, day ${template.dayOfMonth ?: 1}"
    else -> template.frequency
}
