package com.example.expensetracker.ui.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.expensetracker.data.model.BudgetAlertLevel
import com.example.expensetracker.ui.components.BudgetProgressBar
import com.example.expensetracker.ui.components.ExpenseCard
import com.example.expensetracker.ui.theme.BudgetAmber
import com.example.expensetracker.ui.theme.BudgetRed

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    onAddExpense: () -> Unit,
    onViewHistory: () -> Unit,
    onViewBudget: () -> Unit,
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = { TopAppBar(title = { Text("Dashboard") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddExpense) {
                Icon(Icons.Default.Add, contentDescription = "Add expense")
            }
        }
    ) { padding ->
        if (uiState.isLoading) {
            Column(
                modifier = Modifier.fillMaxSize().padding(padding),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxSize().padding(padding)
        ) {
            item {
                val budget = uiState.budget
                Card(
                    onClick = onViewBudget,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = "This Month", style = MaterialTheme.typography.titleLarge)
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.size(8.dp))
                        BudgetProgressBar(
                            spent = budget?.spent ?: 0.0,
                            limit = budget?.limit ?: 0.0,
                            alertLevel = budget?.alertLevel ?: BudgetAlertLevel.OK
                        )
                        when (budget?.alertLevel) {
                            BudgetAlertLevel.EXCEEDED -> AlertBanner("You've exceeded your monthly budget", BudgetRed)
                            BudgetAlertLevel.APPROACHING -> AlertBanner("You're approaching your monthly budget", BudgetAmber)
                            else -> Unit
                        }
                    }
                }
            }

            if (uiState.categoryTotals.isNotEmpty()) {
                item {
                    Card(modifier = Modifier.fillMaxSize()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(text = "Where it's going", style = MaterialTheme.typography.titleLarge)
                            androidx.compose.foundation.layout.Spacer(modifier = Modifier.size(8.dp))
                            uiState.categoryTotals.entries.sortedByDescending { it.value }.take(4).forEach { (category, total) ->
                                Text(text = "$category — ₹%.2f".format(total), style = MaterialTheme.typography.bodyLarge)
                            }
                        }
                    }
                }
            }

            item {
                androidx.compose.foundation.layout.Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Recent transactions", style = MaterialTheme.typography.titleLarge)
                    androidx.compose.material3.TextButton(onClick = onViewHistory) {
                        Text("View all")
                    }
                }
            }

            items(uiState.monthExpenses.take(5)) { expense ->
                ExpenseCard(
                    expense = expense,
                    categoryColor = MaterialTheme.colorScheme.primary,
                    onClick = onViewHistory
                )
            }

            if (uiState.monthExpenses.isEmpty()) {
                item {
                    Text(
                        text = "No expenses yet this month. Tap + to add your first one.",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun AlertBanner(message: String, color: androidx.compose.ui.graphics.Color) {
    androidx.compose.foundation.layout.Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(top = 8.dp)
    ) {
        Icon(Icons.Default.Warning, contentDescription = null, tint = color)
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.size(6.dp))
        Text(text = message, color = color, style = MaterialTheme.typography.bodyLarge)
    }
}
