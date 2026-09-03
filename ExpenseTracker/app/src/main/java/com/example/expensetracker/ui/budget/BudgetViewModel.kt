package com.example.expensetracker.ui.budget

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.expensetracker.data.model.Budget
import com.example.expensetracker.data.repository.AuthRepository
import com.example.expensetracker.data.repository.BudgetRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

data class BudgetUiState(
    val currentBudget: Budget? = null,
    val limitInput: String = "",
    val history: List<Budget> = emptyList(),
    val isSaving: Boolean = false,
    val savedMessage: String? = null
)

@HiltViewModel
class BudgetViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val budgetRepository: BudgetRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(BudgetUiState())
    val uiState: StateFlow<BudgetUiState> = _uiState.asStateFlow()

    private val monthKey = SimpleDateFormat("yyyy-MM", Locale.US).format(Date())
    private val uid get() = authRepository.currentUserId

    init {
        uid?.let { id ->
            budgetRepository.observeBudget(id, monthKey)
                .onEach { budget ->
                    _uiState.update {
                        it.copy(
                            currentBudget = budget,
                            limitInput = it.limitInput.ifBlank { budget?.limit?.takeIf { l -> l > 0 }?.toString().orEmpty() }
                        )
                    }
                }
                .launchIn(viewModelScope)

            viewModelScope.launch {
                _uiState.update { it.copy(history = budgetRepository.getBudgetHistory(id)) }
            }
        }
    }

    fun onLimitInputChange(value: String) = _uiState.update { it.copy(limitInput = value, savedMessage = null) }

    fun saveLimit() {
        val id = uid ?: return
        val limit = _uiState.value.limitInput.toDoubleOrNull()
        if (limit == null || limit <= 0.0) {
            _uiState.update { it.copy(savedMessage = "Enter a valid budget amount") }
            return
        }
        _uiState.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            budgetRepository.setBudgetLimit(id, monthKey, limit).onSuccess {
                _uiState.update { it.copy(isSaving = false, savedMessage = "Budget updated") }
            }.onFailure { e ->
                _uiState.update { it.copy(isSaving = false, savedMessage = e.message ?: "Failed to save") }
            }
        }
    }
}
