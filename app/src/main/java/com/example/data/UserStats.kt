package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_stats")
data class UserStats(
    @PrimaryKey val id: Int = 1,
    val stars: Int = 12,
    val streakDays: Int = 1,
    val completedRoutines: Int = 0
)
