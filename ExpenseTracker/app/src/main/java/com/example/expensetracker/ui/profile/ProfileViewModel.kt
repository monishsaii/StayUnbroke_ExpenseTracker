package com.example.expensetracker.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.expensetracker.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileUiState(
    val displayName: String = "",
    val phoneNumber: String = "",
    val email: String = "",
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val savedMessage: String? = null
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    private val uid get() = authRepository.currentUserId

    init {
        val id = uid
        if (id != null) {
            viewModelScope.launch {
                val profile = authRepository.getProfile(id)
                _uiState.update {
                    it.copy(
                        displayName = profile?.displayName.orEmpty(),
                        phoneNumber = profile?.phoneNumber.orEmpty(),
                        email = profile?.email.orEmpty(),
                        isLoading = false
                    )
                }
            }
        }
    }

    fun onNameChange(value: String) = _uiState.update { it.copy(displayName = value, savedMessage = null) }

    /** Keeps only digits, +, and spaces as the user types — full validation happens in save(). */
    fun onPhoneChange(value: String) {
        val filtered = value.filter { it.isDigit() || it == '+' || it == ' ' }
        _uiState.update { it.copy(phoneNumber = filtered, savedMessage = null) }
    }

    fun save() {
        val id = uid ?: return
        val state = _uiState.value

        if (state.displayName.isBlank()) {
            _uiState.update { it.copy(savedMessage = "Name can't be empty") }
            return
        }
        val digitsOnly = state.phoneNumber.filter { it.isDigit() }
        if (state.phoneNumber.isNotBlank() && digitsOnly.length < 7) {
            _uiState.update { it.copy(savedMessage = "Enter a valid phone number") }
            return
        }

        _uiState.update { it.copy(isSaving = true, savedMessage = null) }
        viewModelScope.launch {
            authRepository.updateProfile(id, state.displayName.trim(), state.phoneNumber.trim())
                .onSuccess { _uiState.update { it.copy(isSaving = false, savedMessage = "Profile updated") } }
                .onFailure { e -> _uiState.update { it.copy(isSaving = false, savedMessage = e.message ?: "Failed to save") } }
        }
    }
}
