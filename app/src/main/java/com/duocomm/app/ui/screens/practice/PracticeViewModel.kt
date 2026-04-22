package com.duocomm.app.ui.screens.practice

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.duocomm.app.data.repository.PracticeRepository
import com.duocomm.app.domain.model.PracticeType
import com.duocomm.app.ui.components.HapticManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class PracticeSessionState {
    data class Question(val prompt: String) : PracticeSessionState()
    data class Result(val isCorrect: Boolean, val xpEarned: Int) : PracticeSessionState()
    data class Finished(val totalXp: Int) : PracticeSessionState()
}

data class PracticeUiState(
    val practiceType: PracticeType = PracticeType.SPEECH,
    val currentQuestion: Int = 1,
    val totalQuestions: Int = 5,
    val streak: Int = 0,
    val currentPrompt: String = "",
    val sessionState: PracticeSessionState = PracticeSessionState.Question(""),
    val isComplete: Boolean = false
)

@HiltViewModel
class PracticeViewModel @Inject constructor(
    private val repository: PracticeRepository,
    val hapticManager: HapticManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(PracticeUiState())
    val uiState: StateFlow<PracticeUiState> = _uiState.asStateFlow()

    private var currentPrompt: String = ""
    private var totalXpEarned: Int = 0
    private var questionsAnswered: Int = 0

    init {
        loadStreak()
    }

    private fun loadStreak() {
        viewModelScope.launch {
            repository.getUserProgress().collect { progress ->
                _uiState.update { it.copy(streak = progress.currentStreak) }
            }
        }
    }

    fun setPracticeType(type: PracticeType) {
        currentPrompt = repository.getRandomPrompt(type)
        _uiState.update {
            it.copy(
                practiceType = type,
                currentQuestion = 1,
                currentPrompt = currentPrompt,
                sessionState = PracticeSessionState.Question(currentPrompt),
                isComplete = false
            )
        }
    }

    fun completeQuestion(completed: Boolean) {
        viewModelScope.launch {
            val xpEarned = if (completed) 10 else 0
            totalXpEarned += xpEarned
            questionsAnswered++
            
            if (completed) {
                repository.completeSession(_uiState.value.practiceType, xpEarned)
            }

            _uiState.update {
                it.copy(
                    sessionState = PracticeSessionState.Result(completed, xpEarned)
                )
            }
        }
    }

    fun nextQuestion() {
        if (questionsAnswered >= _uiState.value.totalQuestions) {
            _uiState.update {
                it.copy(
                    sessionState = PracticeSessionState.Finished(totalXpEarned),
                    isComplete = true
                )
            }
        } else {
            currentPrompt = repository.getRandomPrompt(_uiState.value.practiceType)
            _uiState.update {
                it.copy(
                    currentQuestion = it.currentQuestion + 1,
                    currentPrompt = currentPrompt,
                    sessionState = PracticeSessionState.Question(currentPrompt)
                )
            }
        }
    }

    fun finishSession() {
        _uiState.update { it.copy(isComplete = true) }
    }
}