package com.example.duidtrack.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.duidtrack.data.database.entities.CategoryEntity
import com.example.duidtrack.data.repository.ExpenseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SettingsUiState(
    val isDarkTheme: Boolean = true,
    val categories: List<CategoryEntity> = emptyList(),
    val dailyBudget: String = "",
    val showAddCategory: Boolean = false,
    val newCategoryName: String = "",
    val isLoading: Boolean = true
)

class SettingsViewModel(
    private val repository: ExpenseRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        loadCategories()
    }

    private fun loadCategories() {
        viewModelScope.launch {
            repository.getAllCategories().collect { categories ->
                _uiState.update {
                    it.copy(categories = categories, isLoading = false)
                }
            }
        }
    }

    fun toggleTheme() {
        _uiState.update { it.copy(isDarkTheme = !it.isDarkTheme) }
    }

    fun showAddCategoryInput() {
        _uiState.update { it.copy(showAddCategory = true, newCategoryName = "") }
    }

    fun hideAddCategoryInput() {
        _uiState.update { it.copy(showAddCategory = false, newCategoryName = "") }
    }

    fun onNewCategoryNameChange(name: String) {
        _uiState.update { it.copy(newCategoryName = name) }
    }

    fun addCategory() {
        val name = _uiState.value.newCategoryName.trim()
        if (name.isBlank()) return

        viewModelScope.launch {
            repository.addCategory(name)
            _uiState.update { it.copy(showAddCategory = false, newCategoryName = "") }
        }
    }

    fun deleteCategory(category: CategoryEntity) {
        if (category.isDefault) return
        viewModelScope.launch {
            repository.deleteCategory(category)
        }
    }
}
