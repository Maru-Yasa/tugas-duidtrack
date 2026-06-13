package com.example.duidtrack.ui.screens.addexpense

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.duidtrack.data.database.entities.CategoryEntity
import com.example.duidtrack.data.repository.ExpenseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AddExpenseUiState(
    val amount: String = "",
    val selectedCategoryId: Long = 0,
    val note: String = "",
    val categories: List<CategoryEntity> = emptyList(),
    val isSaving: Boolean = false,
    val saveComplete: Boolean = false,
    val xpGain: Long = 0,
    val leveledUp: Boolean = false,
    val newAchievements: List<String> = emptyList(),
    val error: String? = null
)

class AddExpenseViewModel(
    private val repository: ExpenseRepository,
    private val expenseId: Long? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddExpenseUiState())
    val uiState: StateFlow<AddExpenseUiState> = _uiState.asStateFlow()

    init {
        loadCategories()
    }

    private fun loadCategories() {
        viewModelScope.launch {
            repository.getAllCategories().collect { categories ->
                _uiState.update {
                    it.copy(
                        categories = categories,
                        selectedCategoryId = categories.firstOrNull()?.id ?: 0
                    )
                }
            }
        }
    }

    fun onAmountChange(amount: String) {
        _uiState.update { it.copy(amount = amount) }
    }

    fun onCategorySelect(categoryId: Long) {
        _uiState.update { it.copy(selectedCategoryId = categoryId) }
    }

    fun onNoteChange(note: String) {
        _uiState.update { it.copy(note = note) }
    }

    fun saveExpense() {
        val amountStr = _uiState.value.amount.trim()
        if (amountStr.isBlank()) {
            _uiState.update { it.copy(error = "Amount is required") }
            return
        }

        val amount = amountStr.toDoubleOrNull()
        if (amount == null || amount <= 0) {
            _uiState.update { it.copy(error = "Enter a valid amount") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, error = null) }

            try {
                val result = repository.addExpense(
                    amount = amount,
                    categoryId = _uiState.value.selectedCategoryId,
                    note = _uiState.value.note.takeIf { it.isNotBlank() }
                )

                _uiState.update {
                    it.copy(
                        isSaving = false,
                        saveComplete = true,
                        xpGain = result.xpGain,
                        leveledUp = result.leveledUp,
                        newAchievements = result.newAchievements
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        error = "Failed to save expense: ${e.message}"
                    )
                }
            }
        }
    }

    fun resetSaveComplete() {
        _uiState.update {
            it.copy(
                saveComplete = false,
                xpGain = 0,
                leveledUp = false,
                newAchievements = emptyList(),
                amount = "",
                note = ""
            )
        }
    }
}
