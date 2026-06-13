package com.example.duidtrack.ui.screens.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.duidtrack.data.database.entities.CategoryEntity
import com.example.duidtrack.data.database.entities.ExpenseEntity
import com.example.duidtrack.data.repository.ExpenseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar

data class HistoryUiState(
    val expenses: List<ExpenseEntity> = emptyList(),
    val categories: List<CategoryEntity> = emptyList(),
    val totalAmount: Double = 0.0,
    val selectedCategoryId: Long? = null,
    val dateRange: DateRange = DateRange.WEEK,
    val isLoading: Boolean = true
)

enum class DateRange(val label: String, val days: Int) {
    WEEK("Week", 7),
    MONTH("Month", 30),
    ALL("All", 0)
}

class HistoryViewModel(
    private val repository: ExpenseRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HistoryUiState())
    val uiState: StateFlow<HistoryUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            repository.getAllCategories().collect { categories ->
                _uiState.update { it.copy(categories = categories) }
            }
        }
        loadExpenses()
    }

    private fun loadExpenses() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            val state = _uiState.value
            val now = System.currentTimeMillis()
            val calendar = Calendar.getInstance().apply { timeInMillis = now }

            val (startMillis, endMillis) = if (state.dateRange == DateRange.ALL) {
                0L to now
            } else {
                calendar.add(Calendar.DAY_OF_YEAR, -state.dateRange.days)
                calendar.timeInMillis to now
            }

            val expensesFlow = if (state.selectedCategoryId != null) {
                repository.getExpensesByCategory(state.selectedCategoryId)
            } else {
                repository.getExpensesInRange(startMillis, endMillis)
            }

            expensesFlow.collect { expenses ->
                repository.getTotalAmountInRange(startMillis, endMillis).collect { total ->
                    _uiState.update {
                        it.copy(
                            expenses = expenses,
                            totalAmount = total,
                            isLoading = false
                        )
                    }
                }
            }
        }
    }

    fun onCategoryFilterChange(categoryId: Long?) {
        _uiState.update { it.copy(selectedCategoryId = categoryId) }
        loadExpenses()
    }

    fun onDateRangeChange(dateRange: DateRange) {
        _uiState.update { it.copy(dateRange = dateRange) }
        loadExpenses()
    }
}
