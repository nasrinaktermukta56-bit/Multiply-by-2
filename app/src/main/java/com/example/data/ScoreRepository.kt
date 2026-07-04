package com.example.data

import kotlinx.coroutines.flow.Flow

class ScoreRepository(private val scoreDao: ScoreDao) {
    val topScores: Flow<List<Score>> = scoreDao.getTopScores()

    suspend fun saveScore(score: Score) {
        scoreDao.insertScore(score)
    }

    suspend fun clearAll() {
        scoreDao.clearLeaderboard()
    }
}
