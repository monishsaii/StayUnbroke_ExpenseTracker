package com.example.expensetracker.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.expensetracker.data.model.Budget
import com.example.expensetracker.data.model.Expense
import com.example.expensetracker.data.repository.AuthRepository
import com.example.expensetracker.data.repository.BudgetRepository
import com.example.expensetracker.data.repository.ExpenseRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

data class DashboardUiState(
    val budget: Budget? = null,
    val monthExpenses: List<Expense> = emptyList(),
    val topCategories: List<Pair<String, Double>> = emptyList(),
    val isLoading: Boolean = true
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val expenseRepository: ExpenseRepository,
    private val budgetRepository: BudgetRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    private val currentMonthKey: String = SimpleDateFormat("yyyy-MM", Locale.US).format(Date())

    init {
        val uid = authRepository.currentUserId
        if (uid != null) {
            combine(
                expenseRepository.observeExpensesForMonth(uid, currentMonthKey),
                budgetRepository.observeBudget(uid, currentMonthKey)
            ) { expenses, budget ->
                DashboardUiState(
                    budget = budget,
                    monthExpenses = expenses,
                    topCategories = expenses.groupBy { it.category }
                        .mapValues { (_, list) -> list.sumOf { it.amount } }
                        .toList()
                        .sortedByDescending { it.second }
                        .take(4),
                    isLoading = false
                )
            }.onEach { _uiState.value = it }.launchIn(viewModelScope)
        }
    }
}
