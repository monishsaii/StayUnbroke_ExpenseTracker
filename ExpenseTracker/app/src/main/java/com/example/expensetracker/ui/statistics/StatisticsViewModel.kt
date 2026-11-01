package com.example.expensetracker.ui.statistics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.expensetracker.data.repository.AuthRepository
import com.example.expensetracker.data.repository.ExpenseRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import javax.inject.Inject

enum class StatsRange { DAILY, WEEKLY, MONTHLY }

data class StatisticsUiState(
    val range: StatsRange = StatsRange.MONTHLY,
    val sortedCategoryTotals: List<Pair<String, Double>> = emptyList(),
    val dailyTotals: List<Pair<String, Double>> = emptyList(), // last 7 days, for the trend chart
    val total: Double = 0.0
)

@HiltViewModel
class StatisticsViewModel @Inject constructor(
    authRepository: AuthRepository,
    private val expenseRepository: ExpenseRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(StatisticsUiState())
    val uiState: StateFlow<StatisticsUiState> = _uiState.asStateFlow()

    private val allExpenses = MutableStateFlow<List<com.example.expensetracker.data.model.Expense>>(emptyList())

    init {
        authRepository.currentUserId?.let { uid ->
            expenseRepository.observeExpenses(uid)
                .onEach { expenses ->
                    allExpenses.value = expenses
                    recompute()
                }
                .launchIn(viewModelScope)
        }
    }

    fun onRangeChange(range: StatsRange) {
        _uiState.update { it.copy(range = range) }
        recompute()
    }

    private fun recompute() {
        val cutoff = cutoffDateFor(_uiState.value.range)
        val inRange = allExpenses.value.filter { it.date.after(cutoff) }
        val totals = inRange.groupBy { it.category }.mapValues { (_, list) -> list.sumOf { it.amount } }
        val sortedTotals = totals.toList().sortedByDescending { it.second }
        _uiState.update { it.copy(sortedCategoryTotals = sortedTotals, total = totals.values.sum(), dailyTotals = computeDailyTotals()) }
    }

    /** Last 7 calendar days (oldest first), labeled with a single-letter weekday, for the trend sparkline. */
    private fun computeDailyTotals(): List<Pair<String, Double>> {
        val dayFormat = SimpleDateFormat("EEEEE", Locale.getDefault())
        val cal = Calendar.getInstance()
        val days = (6 downTo 0).map { offset ->
            val dayCal = cal.clone() as Calendar
            dayCal.add(Calendar.DAY_OF_YEAR, -offset)
            dayCal
        }

        return days.map { dayCal ->
            val total = allExpenses.value.filter { expense ->
                val expenseCal = Calendar.getInstance().apply { time = expense.date }
                expenseCal.get(Calendar.YEAR) == dayCal.get(Calendar.YEAR) &&
                    expenseCal.get(Calendar.DAY_OF_YEAR) == dayCal.get(Calendar.DAY_OF_YEAR)
            }.sumOf { it.amount }
            dayFormat.format(dayCal.time) to total
        }
    }

    private fun cutoffDateFor(range: StatsRange): Date {
        val cal = Calendar.getInstance()
        when (range) {
            StatsRange.DAILY -> cal.add(Calendar.DAY_OF_YEAR, -1)
            StatsRange.WEEKLY -> cal.add(Calendar.DAY_OF_YEAR, -7)
            StatsRange.MONTHLY -> cal.add(Calendar.MONTH, -1)
        }
        return cal.time
    }
}
