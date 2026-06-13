package com.example.duidtrack.ui.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.duidtrack.data.database.entities.AchievementEntity
import com.example.duidtrack.data.database.entities.PlayerStateEntity
import com.example.duidtrack.data.repository.ExpenseRepository
import com.example.duidtrack.domain.usecase.ProgressionEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfileUiState(
    val playerState: PlayerStateEntity = PlayerStateEntity(),
    val achievements: List<AchievementEntity> = emptyList(),
    val totalEntries: Int = 0,
    val rankTitle: String = "Novice",
    val isLoading: Boolean = true
)

class ProfileViewModel(
    private val repository: ExpenseRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        loadProfileData()
    }

    private fun loadProfileData() {
        viewModelScope.launch {
            combine(
                repository.getPlayerState(),
                repository.getAllAchievements(),
                repository.getAllExpenses()
            ) { playerState, achievements, expenses ->
                val state = playerState ?: PlayerStateEntity()
                val level = state.level
                val rankTitle = ProgressionEngine.getRankTitle(level)

                ProfileUiState(
                    playerState = state,
                    achievements = achievements,
                    totalEntries = expenses.size,
                    rankTitle = rankTitle,
                    isLoading = false
                )
            }.collect { uiState ->
                _uiState.update { uiState }
            }
        }
    }
}
