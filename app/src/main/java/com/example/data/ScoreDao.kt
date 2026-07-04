package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ScoreDao {
    @Query("SELECT * FROM leaderboard ORDER BY scoreValue DESC, timestamp DESC LIMIT 20")
    fun getTopScores(): Flow<List<Score>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScore(score: Score)

    @Query("DELETE FROM leaderboard")
    suspend fun clearLeaderboard()
}
