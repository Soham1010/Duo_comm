package com.duocomm.app.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.duocomm.app.data.repository.PracticeRepository
import com.duocomm.app.domain.model.DailyGoal
import com.duocomm.app.domain.model.UserProgress
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val userProgress: UserProgress = UserProgress(),
    val dailyGoal: DailyGoal = DailyGoal(),
    val isLoading: Boolean = true
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: PracticeRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            repository.initializeUserProgress()
            
            launch {
                repository.getUserProgress().collect { progress ->
                    _uiState.update { it.copy(userProgress = progress) }
                }
            }
            
            launch {
                repository.getTodaySessions().collect { sessions ->
                    val completedCount = sessions.count { it.completed }
                    _uiState.update {
                        it.copy(
                            dailyGoal = DailyGoal(
                                targetSessions = 3,
                                completedSessions = completedCount
                            ),
                            isLoading = false
                        )
                    }
                }
            }
        }
    }
}