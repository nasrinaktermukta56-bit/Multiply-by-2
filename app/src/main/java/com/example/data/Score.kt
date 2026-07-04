package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "leaderboard")
data class Score(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val playerName: String,
    val level: Int,
    val finalNumber: String,
    val scoreValue: Long,
    val timestamp: Long = System.currentTimeMillis()
)
