package com.example.expensetracker.ui.statistics

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.background
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

private val palette = listOf(
    Color(0xFFFF7043), Color(0xFF42A5F5), Color(0xFF7E57C2), Color(0xFFEC407A),
    Color(0xFFFFA726), Color(0xFF26A69A), Color(0xFF66BB6A), Color(0xFF78909C)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatisticsScreen(viewModel: StatisticsViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(topBar = { TopAppBar(title = { Text("Statistics") }) }) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                StatsRange.entries.forEachIndexed { index, range ->
                    SegmentedButton(
                        selected = uiState.range == range,
                        onClick = { viewModel.onRangeChange(range) },
                        shape = SegmentedButtonDefaults.itemShape(index = index, count = StatsRange.entries.size)
                    ) {
                        Text(range.name.lowercase().replaceFirstChar { it.uppercase() })
                    }
                }
            }

            androidx.compose.foundation.layout.Spacer(modifier = Modifier.size(24.dp))

            if (uiState.categoryTotals.isEmpty()) {
                Text(text = "No expenses in this range yet.", style = MaterialTheme.typography.bodyLarge)
            } else {
                PieChart(
                    totals = uiState.categoryTotals,
                    modifier = Modifier.fillMaxWidth().aspectRatio(1f).padding(24.dp)
                )

                androidx.compose.foundation.layout.Spacer(modifier = Modifier.size(16.dp))

                uiState.categoryTotals.entries.sortedByDescending { it.value }.forEachIndexed { index, (category, amount) ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row {
                            androidx.compose.foundation.layout.Box(
                                modifier = Modifier.size(12.dp).background(palette[index % palette.size], CircleShape)
                            )
                            Text(
                                text = "  $category",
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                        val pct = if (uiState.total > 0) amount / uiState.total * 100 else 0.0
                        Text(text = "₹%.0f (%.0f%%)".format(amount, pct), style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        }
    }
}

/**
 * Minimal custom pie chart drawn with Canvas — avoids pulling in a charting
 * library for a single chart. Swap for Vico/MPAndroidChart if richer
 * interactions (tooltips, animation, legends) are needed later.
 */
@Composable
private fun PieChart(totals: Map<String, Double>, modifier: Modifier = Modifier) {
    val total = totals.values.sum()
    val sorted = totals.entries.sortedByDescending { it.value }

    Canvas(modifier = modifier) {
        var startAngle = -90f
        sorted.forEachIndexed { index, entry ->
            val sweep = (entry.value / total * 360f).toFloat()
            drawArc(
                color = palette[index % palette.size],
                startAngle = startAngle,
                sweepAngle = sweep,
                useCenter = true
            )
            startAngle += sweep
        }
    }
}
