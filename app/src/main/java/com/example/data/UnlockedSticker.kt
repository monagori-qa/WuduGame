package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "unlocked_stickers")
data class UnlockedSticker(
    @PrimaryKey val stickerId: String,
    val name: String,
    val imageUrl: String,
    val description: String,
    val unlockedAt: Long = System.currentTimeMillis()
)
