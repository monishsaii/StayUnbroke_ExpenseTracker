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
    val categoryTotals: Map<String, Double> = emptyMap(),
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
        _uiState.update { it.copy(categoryTotals = totals, total = totals.values.sum()) }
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
