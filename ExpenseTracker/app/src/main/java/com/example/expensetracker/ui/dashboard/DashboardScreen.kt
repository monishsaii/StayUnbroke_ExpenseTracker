package com.example.expensetracker.ui.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DocumentScanner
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
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.expensetracker.data.model.BudgetAlertLevel
import com.example.expensetracker.ui.components.BudgetProgressBar
import com.example.expensetracker.ui.components.ExpenseCard
import com.example.expensetracker.ui.theme.AccentBlue
import com.example.expensetracker.ui.theme.AccentOrange
import com.example.expensetracker.ui.theme.AccentPurple
import com.example.expensetracker.ui.theme.AccentTeal
import com.example.expensetracker.ui.theme.BudgetAmber
import com.example.expensetracker.ui.theme.BudgetRed
import com.example.expensetracker.ui.theme.CategoryPalette
import com.example.expensetracker.ui.theme.formatMoney

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    onAddExpense: () -> Unit,
    onViewHistory: () -> Unit,
    onViewBudget: () -> Unit,
    onViewMonthlyReport: () -> Unit,
    onScanReceipt: () -> Unit,
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("StayUnBroke", fontWeight = FontWeight.Bold) },
                colors = androidx.compose.material3.TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddExpense, containerColor = MaterialTheme.colorScheme.primary) {
                Icon(Icons.Default.Add, contentDescription = "Add expense", tint = MaterialTheme.colorScheme.onPrimary)
            }
        },
        containerColor = MaterialTheme.colorScheme.background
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
            // Hero card — dark teal-tinted "glass" card echoing the reference's earn/portfolio card.
            item {
                val budget = uiState.budget
                Card(
                    onClick = onViewBudget,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    shape = MaterialTheme.shapes.large,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = "Spent this month",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.size(4.dp))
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

            // Quick actions — scrollable row so a 4th action doesn't crowd smaller screens.
            item {
                androidx.compose.foundation.lazy.LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        QuickAction(
                            label = "Add",
                            icon = Icons.Default.Add,
                            color = AccentTeal,
                            onClick = onAddExpense,
                            modifier = Modifier.width(84.dp)
                        )
                    }
                    item {
                        QuickAction(
                            label = "Scan Receipt",
                            icon = Icons.Default.DocumentScanner,
                            color = AccentOrange,
                            onClick = onScanReceipt,
                            modifier = Modifier.width(84.dp)
                        )
                    }
                    item {
                        QuickAction(
                            label = "History",
                            icon = Icons.Default.ChevronRight,
                            color = AccentBlue,
                            onClick = onViewHistory,
                            modifier = Modifier.width(84.dp)
                        )
                    }
                    item {
                        QuickAction(
                            label = "Review",
                            icon = Icons.Default.AutoAwesome,
                            color = AccentPurple,
                            onClick = onViewMonthlyReport,
                            modifier = Modifier.width(84.dp)
                        )
                    }
                }
            }

            if (uiState.topCategories.isNotEmpty()) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Text(text = "Where it's going", style = MaterialTheme.typography.titleLarge)
                            androidx.compose.foundation.layout.Spacer(modifier = Modifier.size(12.dp))
                            uiState.topCategories.forEachIndexed { index, (name, amount) ->
                                CategoryRow(
                                    name = name,
                                    amount = amount,
                                    color = CategoryPalette[index % CategoryPalette.size]
                                )
                                if (index < 3) androidx.compose.foundation.layout.Spacer(modifier = Modifier.size(10.dp))
                            }
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Recent transactions", style = MaterialTheme.typography.titleLarge)
                    TextButton(onClick = onViewHistory) { Text("View all") }
                }
            }

            items(uiState.monthExpenses.take(5), key = { it.id }) { expense ->
                ExpenseCard(
                    expense = expense,
                    categoryColor = CategoryPalette[expense.category.hashCode().mod(CategoryPalette.size)],
                    onClick = onViewHistory
                )
            }

            if (uiState.monthExpenses.isEmpty()) {
                item {
                    Text(
                        text = "No expenses yet this month. Tap + to add your first one.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickAction(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = MaterialTheme.shapes.medium,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier.size(40.dp).background(color.copy(alpha = 0.16f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = label, tint = color, modifier = Modifier.size(20.dp))
            }
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.size(8.dp))
            Text(text = label, style = MaterialTheme.typography.labelMedium, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        }
    }
}

@Composable
private fun CategoryRow(name: String, amount: Double, color: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(10.dp).background(color, CircleShape))
            Text(text = name, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(start = 10.dp))
        }
        Text(text = formatMoney(amount), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun AlertBanner(message: String, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(top = 10.dp)
    ) {
        Icon(Icons.Default.Warning, contentDescription = null, tint = color, modifier = Modifier.size(16.dp))
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.size(6.dp))
        Text(text = message, color = color, style = MaterialTheme.typography.bodyMedium)
    }
}
