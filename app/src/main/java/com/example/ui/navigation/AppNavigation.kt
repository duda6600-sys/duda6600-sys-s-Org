package com.example.ui.navigation

import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.GameProgressEntity
import com.example.data.GameRepository
import com.example.engine.GameEngine
import com.example.engine.SoundSynthesizer
import com.example.ui.screens.*
import kotlinx.coroutines.launch

enum class ScreenState {
    MAIN_MENU,
    STAGE_SELECT,
    GAME,
    CHARACTER_STATS,
    GDD_VIEWER
}

@Composable
fun AppNavigation(
    repository: GameRepository,
    soundSynthesizer: SoundSynthesizer
) {
    val progressState by repository.gameProgress.collectAsStateWithLifecycle(initialValue = null)
    val currentProgress = progressState ?: GameProgressEntity()

    var currentScreen by remember { mutableStateOf(ScreenState.MAIN_MENU) }
    var activeStageNumber by remember { mutableIntStateOf(1) }

    val scope = rememberCoroutineScope()
    val gameEngine = remember(repository, soundSynthesizer) {
        GameEngine(repository, soundSynthesizer)
    }

    when (currentScreen) {
        ScreenState.MAIN_MENU -> {
            MainMenuScreen(
                progress = currentProgress,
                onStartGame = { stageNum ->
                    activeStageNumber = stageNum
                    gameEngine.loadStage(stageNum, currentProgress)
                    currentScreen = ScreenState.GAME
                },
                onOpenStageSelect = { currentScreen = ScreenState.STAGE_SELECT },
                onOpenCharacterStats = { currentScreen = ScreenState.CHARACTER_STATS },
                onOpenGddViewer = { currentScreen = ScreenState.GDD_VIEWER },
                soundEnabled = soundSynthesizer.soundEnabled,
                onToggleSound = {
                    soundSynthesizer.soundEnabled = !soundSynthesizer.soundEnabled
                }
            )
        }

        ScreenState.STAGE_SELECT -> {
            StageSelectScreen(
                progress = currentProgress,
                onSelectStage = { stageNum ->
                    activeStageNumber = stageNum
                    gameEngine.loadStage(stageNum, currentProgress)
                    currentScreen = ScreenState.GAME
                },
                onBack = { currentScreen = ScreenState.MAIN_MENU }
            )
        }

        ScreenState.GAME -> {
            GameScreen(
                gameEngine = gameEngine,
                stageNumber = activeStageNumber,
                onBackToMenu = { currentScreen = ScreenState.MAIN_MENU },
                onOpenCharacterStats = { currentScreen = ScreenState.CHARACTER_STATS },
                onNextStage = { nextStageNum ->
                    // Save stage clear to database
                    scope.launch {
                        repository.saveStageClear(
                            stageNumber = activeStageNumber,
                            stars = 3,
                            timeSeconds = gameEngine.stageTime.value.toInt(),
                            combo = gameEngine.playerState.value.comboCount
                        )
                    }
                    activeStageNumber = nextStageNum
                    gameEngine.loadStage(nextStageNum, currentProgress)
                }
            )
        }

        ScreenState.CHARACTER_STATS -> {
            CharacterStatsScreen(
                progress = currentProgress,
                onSaveProgress = { updatedProgress ->
                    scope.launch {
                        repository.saveProgress(updatedProgress)
                    }
                },
                onBack = { currentScreen = ScreenState.MAIN_MENU }
            )
        }

        ScreenState.GDD_VIEWER -> {
            GddViewerScreen(
                onBack = { currentScreen = ScreenState.MAIN_MENU }
            )
        }
    }
}
