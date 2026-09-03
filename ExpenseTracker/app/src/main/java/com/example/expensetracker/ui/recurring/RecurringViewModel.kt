package com.example.expensetracker.ui.recurring

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.expensetracker.data.model.Category
import com.example.expensetracker.data.model.RecurringTemplate
import com.example.expensetracker.data.repository.AuthRepository
import com.example.expensetracker.data.repository.CategoryRepository
import com.example.expensetracker.data.repository.RecurringRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RecurringFormState(
    val amountText: String = "",
    val category: String = "",
    val note: String = "",
    val frequency: String = "monthly",
    val dayOfMonth: Int = 1,
    val errorMessage: String? = null
)

data class RecurringUiState(
    val templates: List<RecurringTemplate> = emptyList(),
    val categories: List<Category> = emptyList(),
    val isFormOpen: Boolean = false,
    val form: RecurringFormState = RecurringFormState(),
    val isSaving: Boolean = false
)

@HiltViewModel
class RecurringViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val recurringRepository: RecurringRepository,
    categoryRepository: CategoryRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RecurringUiState())
    val uiState: StateFlow<RecurringUiState> = _uiState.asStateFlow()

    private val uid get() = authRepository.currentUserId

    init {
        uid?.let { id ->
            recurringRepository.observeTemplates(id)
                .onEach { templates -> _uiState.update { it.copy(templates = templates) } }
                .launchIn(viewModelScope)

            categoryRepository.observeCategories(id)
                .onEach { categories ->
                    _uiState.update {
                        it.copy(
                            categories = categories,
                            form = it.form.copy(category = it.form.category.ifBlank { categories.firstOrNull()?.name.orEmpty() })
                        )
                    }
                }
                .launchIn(viewModelScope)
        }
    }

    fun openForm() = _uiState.update { it.copy(isFormOpen = true, form = RecurringFormState(category = it.categories.firstOrNull()?.name.orEmpty())) }
    fun closeForm() = _uiState.update { it.copy(isFormOpen = false) }

    fun onAmountChange(value: String) = _uiState.update { it.copy(form = it.form.copy(amountText = value, errorMessage = null)) }
    fun onCategoryChange(value: String) = _uiState.update { it.copy(form = it.form.copy(category = value)) }
    fun onNoteChange(value: String) = _uiState.update { it.copy(form = it.form.copy(note = value)) }
    fun onFrequencyChange(value: String) = _uiState.update { it.copy(form = it.form.copy(frequency = value)) }
    fun onDayOfMonthChange(value: Int) = _uiState.update { it.copy(form = it.form.copy(dayOfMonth = value.coerceIn(1, 28))) }

    fun saveTemplate() {
        val id = uid ?: return
        val form = _uiState.value.form
        val amount = form.amountText.toDoubleOrNull()
        if (amount == null || amount <= 0.0) {
            _uiState.update { it.copy(form = it.form.copy(errorMessage = "Enter a valid amount")) }
            return
        }
        if (form.category.isBlank()) {
            _uiState.update { it.copy(form = it.form.copy(errorMessage = "Choose a category")) }
            return
        }

        _uiState.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            val template = RecurringTemplate(
                amount = amount,
                category = form.category,
                note = form.note,
                frequency = form.frequency,
                dayOfMonth = if (form.frequency == "monthly") form.dayOfMonth else null
            )
            recurringRepository.addTemplate(id, template)
            _uiState.update { it.copy(isSaving = false, isFormOpen = false) }
        }
    }

    fun toggleActive(template: RecurringTemplate) {
        val id = uid ?: return
        viewModelScope.launch { recurringRepository.setActive(id, template.id, !template.isActive) }
    }

    fun deleteTemplate(template: RecurringTemplate) {
        val id = uid ?: return
        viewModelScope.launch { recurringRepository.deleteTemplate(id, template.id) }
    }
}
