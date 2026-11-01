package com.example.expensetracker.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.expensetracker.data.model.Expense
import com.example.expensetracker.data.repository.AuthRepository
import com.example.expensetracker.data.repository.ExpenseRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import javax.inject.Inject

data class HistoryUiState(
    val allExpenses: List<Expense> = emptyList(),
    val filteredExpenses: List<Expense> = emptyList(),
    val categories: List<String> = emptyList(),
    val searchQuery: String = "",
    val selectedCategory: String? = null, // null = all categories
    val isLoading: Boolean = true
)

@HiltViewModel
class HistoryViewModel @Inject constructor(
    authRepository: AuthRepository,
    expenseRepository: ExpenseRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HistoryUiState())
    val uiState: StateFlow<HistoryUiState> = _uiState.asStateFlow()

    init {
        authRepository.currentUserId?.let { uid ->
            expenseRepository.observeExpenses(uid)
                .onEach { expenses ->
                    _uiState.update { state ->
                        val categories = expenses.map { it.category }.distinct()
                        state.copy(
                            allExpenses = expenses,
                            categories = categories,
                            isLoading = false
                        ).recalculateFiltered()
                    }
                }
                .launchIn(viewModelScope)
        }
    }

    fun onSearchQueryChange(query: String) = _uiState.update { it.copy(searchQuery = query).recalculateFiltered() }
    fun onCategoryFilterChange(category: String?) = _uiState.update { it.copy(selectedCategory = category).recalculateFiltered() }

    private fun HistoryUiState.recalculateFiltered(): HistoryUiState {
        val filtered = allExpenses
            .filter { selectedCategory == null || it.category == selectedCategory }
            .filter {
                searchQuery.isBlank() ||
                    it.note.contains(searchQuery, ignoreCase = true) ||
                    it.category.contains(searchQuery, ignoreCase = true)
            }
        return this.copy(filteredExpenses = filtered)
    }
}
