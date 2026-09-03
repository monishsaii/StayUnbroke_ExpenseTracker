package com.example.expensetracker.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.expensetracker.data.model.Expense
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun ExpenseCard(
    expense: Expense,
    categoryColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .background(color = categoryColor, shape = CircleShape)
                )
                Column(modifier = Modifier.padding(start = 12.dp)) {
                    Text(text = expense.category, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                    if (expense.note.isNotBlank()) {
                        Text(text = expense.note, style = MaterialTheme.typography.labelMedium)
                    }
                    Text(
                        text = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(expense.date),
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
            Text(text = "₹%.2f".format(expense.amount), style = MaterialTheme.typography.titleLarge)
        }
    }
}
