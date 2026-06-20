package com.example.data

import kotlinx.coroutines.flow.Flow

class TinyLearnersRepository(private val dao: TinyLearnersDao) {

    val userStats: Flow<UserStats?> = dao.getUserStatsFlow()
    val unlockedStickers: Flow<List<UnlockedSticker>> = dao.getUnlockedStickersFlow()

    suspend fun getOrInitializeStats(): UserStats {
        val current = dao.getUserStats()
        if (current == null) {
            val defaultStats = UserStats()
            dao.insertOrUpdateStats(defaultStats)
            return defaultStats
        }
        return current
    }

    suspend fun addStars(amount: Int) {
        val stats = getOrInitializeStats()
        dao.insertOrUpdateStats(stats.copy(stars = stats.stars + amount))
    }

    suspend fun incrementStreak() {
        val stats = getOrInitializeStats()
        dao.insertOrUpdateStats(stats.copy(streakDays = stats.streakDays + 1))
    }

    suspend fun completeRoutine() {
        val stats = getOrInitializeStats()
        dao.insertOrUpdateStats(stats.copy(
            completedRoutines = stats.completedRoutines + 1,
            // Automatically award 10 stars when routine is complete!
            stars = stats.stars + 10
        ))
    }

    suspend fun unlockNewSticker(stickerId: String, name: String, imageUrl: String, description: String) {
        dao.unlockSticker(UnlockedSticker(stickerId, name, imageUrl, description))
    }

    suspend fun clearStickers() {
        dao.clearUnlockedStickers()
    }
}
