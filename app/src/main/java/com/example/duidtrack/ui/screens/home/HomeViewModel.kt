package com.example.duidtrack.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.duidtrack.data.database.entities.CategoryEntity
import com.example.duidtrack.data.database.entities.ExpenseEntity
import com.example.duidtrack.data.database.entities.PlayerStateEntity
import com.example.duidtrack.data.database.entities.QuestEntity
import com.example.duidtrack.data.repository.ExpenseRepository
import com.example.duidtrack.domain.usecase.ProgressionEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeUiState(
    val playerState: PlayerStateEntity = PlayerStateEntity(),
    val quests: List<QuestEntity> = emptyList(),
    val recentExpenses: List<ExpenseEntity> = emptyList(),
    val categories: List<CategoryEntity> = emptyList(),
    val currentXp: Long = 0,
    val requiredXp: Long = 0,
    val rankTitle: String = "Novice",
    val isLoading: Boolean = true
)

class HomeViewModel(
    private val repository: ExpenseRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadHomeData()
        viewModelScope.launch {
            repository.generateDailyQuestsIfNeeded()
        }
    }

    private fun loadHomeData() {
        viewModelScope.launch {
            repository.getHomeData().collect { homeData ->
                val level = homeData.playerState.level
                val (currentXp, requiredXp) = ProgressionEngine.xpProgressInCurrentLevel(
                    totalXp = homeData.playerState.totalXp,
                    level = level
                )

                _uiState.update {
                    HomeUiState(
                        playerState = homeData.playerState,
                        quests = homeData.quests,
                        recentExpenses = homeData.recentExpenses,
                        categories = homeData.categories,
                        currentXp = currentXp,
                        requiredXp = requiredXp,
                        rankTitle = ProgressionEngine.getRankTitle(level),
                        isLoading = false
                    )
                }
            }
        }
    }
}
