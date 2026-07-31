package com.example.data

import kotlinx.coroutines.flow.Flow

class GameRepository(private val dao: GameProgressDao) {
    val gameProgress: Flow<GameProgressEntity?> = dao.getGameProgress()
    val stageRecords: Flow<List<StageRecordEntity>> = dao.getAllStageRecords()

    suspend fun getProgressSync(): GameProgressEntity {
        return dao.getGameProgressSync() ?: GameProgressEntity()
    }

    suspend fun saveProgress(progress: GameProgressEntity) {
        dao.saveGameProgress(progress)
    }

    suspend fun saveStageClear(stageNumber: Int, stars: Int, timeSeconds: Int, combo: Int) {
        val currentProgress = getProgressSync()
        val nextUnlocked = maxOf(currentProgress.maxUnlockedStage, stageNumber + 1)
        
        dao.saveGameProgress(
            currentProgress.copy(
                maxUnlockedStage = minOf(20, nextUnlocked),
                highScore = currentProgress.highScore + (stars * 1000) + (combo * 50)
            )
        )

        dao.saveStageRecord(
            StageRecordEntity(
                stageNumber = stageNumber,
                stars = maxOf(stars, 1),
                bestTimeSeconds = if (timeSeconds > 0) timeSeconds else 60,
                highestCombo = combo,
                isCleared = true
            )
        )
    }
}
