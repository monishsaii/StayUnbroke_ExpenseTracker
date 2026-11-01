package com.example.expensetracker.ui.addexpense

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.expensetracker.data.local.ReceiptScanCache
import com.example.expensetracker.data.model.Category
import com.example.expensetracker.data.model.Expense
import com.example.expensetracker.data.repository.AuthRepository
import com.example.expensetracker.data.repository.CategoryRepository
import com.example.expensetracker.data.repository.ExpenseRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Date
import javax.inject.Inject

data class AddEditExpenseUiState(
    val amountText: String = "",
    val selectedCategory: String = "",
    val note: String = "",
    val date: Date = Date(),
    val categories: List<Category> = emptyList(),
    val isEditing: Boolean = false,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val isSaved: Boolean = false,
    val isPrefilledFromScan: Boolean = false
)

@HiltViewModel
class AddEditExpenseViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val expenseRepository: ExpenseRepository,
    private val categoryRepository: CategoryRepository,
    private val receiptScanCache: ReceiptScanCache
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddEditExpenseUiState())
    val uiState: StateFlow<AddEditExpenseUiState> = _uiState.asStateFlow()

    private var existingExpense: Expense? = null
    private val uid get() = authRepository.currentUserId

    init {
        uid?.let { id ->
            categoryRepository.observeCategories(id)
                .onEach { categories ->
                    _uiState.update {
                        it.copy(
                            categories = categories,
                            selectedCategory = it.selectedCategory.ifBlank { categories.firstOrNull()?.name.orEmpty() }
                        )
                    }
                }
                .launchIn(viewModelScope)
        }
    }

    /**
     * Called by the screen only when it opened with no expenseId (i.e. a brand-new
     * expense) — kept as an explicit call rather than an init-time check, since
     * whether we're editing isn't known until after this ViewModel is constructed
     * (loadForEdit() is called from a LaunchedEffect after the fact).
     */
    fun consumePendingScanIfAny() {
        receiptScanCache.consumePending()?.let { parsed ->
            _uiState.update {
                it.copy(
                    amountText = parsed.amount?.let { amt -> if (amt == amt.toLong().toDouble()) amt.toLong().toString() else amt.toString() }.orEmpty(),
                    selectedCategory = parsed.guessedCategory ?: it.selectedCategory,
                    note = parsed.guessedNote.orEmpty(),
                    isPrefilledFromScan = true
                )
            }
        }
    }

    /** Called once by the screen if an expenseId was passed in via navigation (edit mode). */
    fun loadForEdit(expenseId: String) {
        val id = uid ?: return
        viewModelScope.launch {
            val expense = expenseRepository.getExpenseById(id, expenseId) ?: return@launch
            existingExpense = expense
            _uiState.update {
                it.copy(
                    amountText = expense.amount.toString(),
                    selectedCategory = expense.category,
                    note = expense.note,
                    date = expense.date,
                    isEditing = true
                )
            }
        }
    }

    fun onAmountChange(value: String) = _uiState.update { it.copy(amountText = value, errorMessage = null) }
    fun onCategorySelected(name: String) = _uiState.update { it.copy(selectedCategory = name) }
    fun onNoteChange(value: String) = _uiState.update { it.copy(note = value) }
    fun onDateChange(date: Date) = _uiState.update { it.copy(date = date) }

    fun save() {
        val state = _uiState.value
        val amount = state.amountText.toDoubleOrNull()
        if (amount == null || amount <= 0.0) {
            _uiState.update { it.copy(errorMessage = "Enter a valid amount") }
            return
        }
        if (state.selectedCategory.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Choose a category") }
            return
        }
        val id = uid ?: return

        _uiState.update { it.copy(isSaving = true, errorMessage = null) }
        viewModelScope.launch {
            val newExpense = Expense(
                id = existingExpense?.id.orEmpty(),
                amount = amount,
                category = state.selectedCategory,
                note = state.note,
                date = state.date
            )

            val result = existingExpense?.let { old ->
                expenseRepository.updateExpense(id, old, newExpense)
            } ?: expenseRepository.addExpense(id, newExpense)

            result.onSuccess {
                _uiState.update { it.copy(isSaving = false, isSaved = true) }
            }.onFailure { e ->
                _uiState.update { it.copy(isSaving = false, errorMessage = e.message ?: "Failed to save expense") }
            }
        }
    }

    fun delete() {
        val id = uid ?: return
        val expense = existingExpense ?: return
        _uiState.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            expenseRepository.deleteExpense(id, expense).onSuccess {
                _uiState.update { it.copy(isSaving = false, isSaved = true) }
            }.onFailure { e ->
                _uiState.update { it.copy(isSaving = false, errorMessage = e.message ?: "Failed to delete expense") }
            }
        }
    }
}
