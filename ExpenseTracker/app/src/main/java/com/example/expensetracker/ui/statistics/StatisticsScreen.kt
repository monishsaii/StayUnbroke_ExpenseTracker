package com.example.expensetracker.ui.statistics

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.layout
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.expensetracker.ui.theme.CategoryPalette
import com.example.expensetracker.ui.theme.formatMoney
import com.example.expensetracker.ui.theme.formatMoneyCompact

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatisticsScreen(viewModel: StatisticsViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = { TopAppBar(title = { Text("Statistics") }) },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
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

            // Trend card — small day-by-day bars, echoing the reference's price-history mini-chart.
            if (uiState.dailyTotals.isNotEmpty()) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(text = "Trend", style = MaterialTheme.typography.titleLarge)
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.size(12.dp))
                        TrendBarChart(
                            dailyTotals = uiState.dailyTotals,
                            modifier = Modifier.fillMaxWidth().height(90.dp)
                        )
                    }
                }
            }

            if (uiState.sortedCategoryTotals.isEmpty()) {
                Text(
                    text = "No expenses in this range yet.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier.fillMaxWidth(0.62f).aspectRatio(1f).padding(8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            DonutChart(sortedTotals = uiState.sortedCategoryTotals, total = uiState.total, modifier = Modifier.fillMaxSize())
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(text = formatMoneyCompact(uiState.total), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                Text(text = "total", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }

                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.size(20.dp))

                        uiState.sortedCategoryTotals.forEachIndexed { index, (name, amount) ->
                            val pct = if (uiState.total > 0) amount / uiState.total * 100 else 0.0
                            LegendRow(
                                name = name,
                                amount = amount,
                                percent = pct,
                                color = CategoryPalette[index % CategoryPalette.size]
                            )
                            if (index < uiState.sortedCategoryTotals.size - 1) Spacer(modifier = Modifier.size(10.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendRow(name: String, amount: Double, percent: Double, color: Color) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(10.dp).background(color, CircleShape))
        Text(text = name, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f).padding(start = 10.dp))
        Text(text = formatMoney(amount), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
        Box(
            modifier = Modifier
                .padding(start = 8.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(color.copy(alpha = 0.16f))
                .padding(horizontal = 6.dp, vertical = 2.dp)
        ) {
            Text(text = "%.0f%%".format(percent), style = MaterialTheme.typography.labelSmall, color = color)
        }
    }
}

/** Donut (ring) chart — a stroked arc per category rather than a filled pie, reads as more "premium fintech". */
@Composable
private fun DonutChart(sortedTotals: List<Pair<String, Double>>, total: Double, modifier: Modifier = Modifier) {
    val strokeWidthDp = 20.dp

    Canvas(modifier = modifier) {
        val strokePx = strokeWidthDp.toPx()
        var startAngle = -90f
        val arcSize = Size(size.width - strokePx, size.height - strokePx)
        val topLeft = androidx.compose.ui.geometry.Offset(strokePx / 2, strokePx / 2)

        sortedTotals.forEachIndexed { index, (_, amount) ->
            val sweep = (amount / total * 360f).toFloat()
            drawArc(
                color = CategoryPalette[index % CategoryPalette.size],
                startAngle = startAngle,
                sweepAngle = sweep * 0.94f, // small gap between segments
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = androidx.compose.ui.graphics.StrokeCap.Round)
            )
            startAngle += sweep
        }
    }
}

/** Simple bar sparkline for the last N days' spend, styled after the reference's bottom price-history chart. */
@Composable
private fun TrendBarChart(dailyTotals: List<Pair<String, Double>>, modifier: Modifier = Modifier) {
    val maxValue = dailyTotals.maxOfOrNull { it.second }?.takeIf { it > 0 } ?: 1.0
    val barColor = MaterialTheme.colorScheme.primary
    val trackColor = MaterialTheme.colorScheme.surfaceVariant

    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        dailyTotals.forEach { (label, value) ->
            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(0.5f)
                        .clip(RoundedCornerShape(4.dp))
                        .background(trackColor),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    val heightFraction = (value / maxValue).toFloat().coerceIn(0.04f, 1f)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeightFraction(heightFraction)
                            .clip(RoundedCornerShape(4.dp))
                            .background(if (value > 0) barColor else trackColor)
                    )
                }
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.size(4.dp))
                Text(text = label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

private fun Modifier.fillMaxHeightFraction(fraction: Float): Modifier = this.then(
    layout { measurable, constraints ->
        val height = (constraints.maxHeight * fraction).toInt()
        val placeable = measurable.measure(constraints.copy(minHeight = height, maxHeight = height))
        layout(placeable.width, placeable.height) { placeable.placeRelative(0, 0) }
    }
)
