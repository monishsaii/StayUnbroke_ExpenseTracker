package com.example.expensetracker.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.expensetracker.data.model.BudgetAlertLevel
import com.example.expensetracker.ui.theme.BudgetAmber
import com.example.expensetracker.ui.theme.BudgetGreen
import com.example.expensetracker.ui.theme.BudgetRed

@Composable
fun BudgetProgressBar(
    spent: Double,
    limit: Double,
    alertLevel: BudgetAlertLevel,
    modifier: Modifier = Modifier
) {
    val progress = if (limit <= 0.0) 0f else (spent / limit).toFloat().coerceIn(0f, 1f)
    val color = when (alertLevel) {
        BudgetAlertLevel.OK -> BudgetGreen
        BudgetAlertLevel.APPROACHING -> BudgetAmber
        BudgetAlertLevel.EXCEEDED -> BudgetRed
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth()) {
            Text(text = "₹%.0f spent".format(spent), style = MaterialTheme.typography.bodyLarge)
        }
        LinearProgressIndicator(
            progress = { progress },
            color = color,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(6.dp))
        )
        Text(
            text = if (limit > 0.0) "of ₹%.0f budget (%.0f%%)".format(limit, progress * 100)
                   else "No budget set for this month",
            style = MaterialTheme.typography.labelMedium
        )
    }
}
