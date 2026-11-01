package com.example.expensetracker.ui.budget

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.expensetracker.ui.components.BudgetProgressBar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BudgetScreen(viewModel: BudgetViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(topBar = { TopAppBar(title = { Text("Budget") }) }) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = "Current month", style = MaterialTheme.typography.titleLarge)
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.size(8.dp))
                        BudgetProgressBar(
                            spent = uiState.currentBudget?.spent ?: 0.0,
                            limit = uiState.currentBudget?.limit ?: 0.0,
                            alertLevel = uiState.currentBudget?.alertLevel
                                ?: com.example.expensetracker.data.model.BudgetAlertLevel.OK
                        )
                    }
                }
            }

            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = "Set monthly limit", style = MaterialTheme.typography.titleLarge)
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.size(8.dp))
                        OutlinedTextField(
                            value = uiState.limitInput,
                            onValueChange = viewModel::onLimitInputChange,
                            label = { Text("Budget amount (${com.example.expensetracker.ui.theme.currencySymbol()})") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.size(12.dp))
                        Button(
                            onClick = { viewModel.saveLimit() },
                            enabled = !uiState.isSaving,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Save")
                        }
                        uiState.savedMessage?.let { message ->
                            Text(text = message, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }

            if (uiState.history.isNotEmpty()) {
                item { Text(text = "History", style = MaterialTheme.typography.titleLarge) }
                items(uiState.history, key = { it.month }) { budget ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(text = budget.month, style = MaterialTheme.typography.bodyLarge)
                            Text(text = "${com.example.expensetracker.ui.theme.formatMoney(budget.spent)} of ${com.example.expensetracker.ui.theme.formatMoney(budget.limit)}", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }
    }
}
