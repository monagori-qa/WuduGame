package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface TinyLearnersDao {

    @Query("SELECT * FROM user_stats WHERE id = 1 LIMIT 1")
    fun getUserStatsFlow(): Flow<UserStats?>

    @Query("SELECT * FROM user_stats WHERE id = 1 LIMIT 1")
    suspend fun getUserStats(): UserStats?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateStats(stats: UserStats)

    @Query("SELECT * FROM unlocked_stickers ORDER BY unlockedAt DESC")
    fun getUnlockedStickersFlow(): Flow<List<UnlockedSticker>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun unlockSticker(sticker: UnlockedSticker)

    @Query("DELETE FROM unlocked_stickers")
    suspend fun clearUnlockedStickers()
}
