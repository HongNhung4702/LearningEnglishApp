package com.example.englishlearningapp.data.repository

import com.example.englishlearningapp.data.dao.LearningProgressDao
import com.example.englishlearningapp.data.entity.LearningProgress
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class LearningProgressRepository(private val learningProgressDao: LearningProgressDao) {
    val learningProgress: Flow<LearningProgress?> = learningProgressDao.getLearningProgress()

    suspend fun initializeProgress() {
        val currentProgress = learningProgressDao.getLearningProgress().firstOrNull()
        if (currentProgress == null) {
            learningProgressDao.insertOrUpdate(LearningProgress())
            println("Initialized progress with default values")
        }
    }

    suspend fun incrementWordsLearned() {
        learningProgressDao.incrementWordsLearned()
    }

    suspend fun incrementCorrectAnswers() {
        learningProgressDao.incrementCorrectAnswers()
    }

    suspend fun incrementAttempts() {
        learningProgressDao.incrementAttempts()
    }

    suspend fun updateStudyStreak() {
        learningProgressDao.updateStudyStreak()
    }
}