package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "game_progress")
data class GameProgressEntity(
    @PrimaryKey val id: Int = 1,
    val maxUnlockedStage: Int = 1,
    val playerLevel: Int = 1,
    val currentXp: Int = 0,
    val goldRyo: Int = 100,
    val attributePoints: Int = 0,
    val strengthStat: Int = 5,
    val defenseStat: Int = 5,
    val agilityStat: Int = 5,
    val spiritStat: Int = 5,
    val equippedKatanaId: String = "katana_default",
    val highScore: Int = 0
)

@Entity(tableName = "stage_records")
data class StageRecordEntity(
    @PrimaryKey val stageNumber: Int,
    val stars: Int = 0,
    val bestTimeSeconds: Int = 0,
    val highestCombo: Int = 0,
    val isCleared: Boolean = false
)
