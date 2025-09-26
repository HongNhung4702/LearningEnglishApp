package com.example.englishlearningapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.englishlearningapp.data.entity.LearningProgress
import com.example.englishlearningapp.data.repository.LearningProgressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class LearningProgressViewModel(private val repository: LearningProgressRepository) : ViewModel() {
    private val _progress = MutableStateFlow<LearningProgress?>(null)
    val progress: StateFlow<LearningProgress?> = _progress.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                repository.initializeProgress()
                repository.learningProgress.collect { progress ->
                    _progress.value = progress
                    println("Progress updated: $progress") // Log để debug
                }
            } catch (e: Exception) {
                println("Error collecting progress: ${e.message}") // Log lỗi
            }
        }
    }

    fun updateProgress(isCorrect: Boolean = false) {
        viewModelScope.launch {
            try {
                repository.incrementAttempts()
                if (isCorrect) {
                    repository.incrementCorrectAnswers()
                }
                repository.updateStudyStreak()
            } catch (e: Exception) {
                println("Error updating progress: ${e.message}")
            }
        }
    }

    fun incrementWordsLearned() {
        viewModelScope.launch {
            try {
                repository.incrementWordsLearned()
            } catch (e: Exception) {
                println("Error incrementing words learned: ${e.message}")
            }
        }
    }
}

class LearningProgressViewModelFactory(
    private val repository: LearningProgressRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(LearningProgressViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return LearningProgressViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}