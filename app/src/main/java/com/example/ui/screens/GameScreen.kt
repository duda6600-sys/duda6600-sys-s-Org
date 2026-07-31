package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.engine.GameEngine
import com.example.engine.PixelRenderer
import com.example.ui.components.TouchOverlay
import kotlinx.coroutines.isActive

@Composable
fun GameScreen(
    gameEngine: GameEngine,
    stageNumber: Int,
    onBackToMenu: () -> Unit,
    onOpenCharacterStats: () -> Unit,
    onNextStage: (Int) -> Unit
) {
    val player by gameEngine.playerState.collectAsStateWithLifecycle()
    val enemies by gameEngine.enemies.collectAsStateWithLifecycle()
    val platforms by gameEngine.platforms.collectAsStateWithLifecycle()
    val projectiles by gameEngine.projectiles.collectAsStateWithLifecycle()
    val particles by gameEngine.particles.collectAsStateWithLifecycle()
    val damageNumbers by gameEngine.damageNumbers.collectAsStateWithLifecycle()
    val stage by gameEngine.currentStage.collectAsStateWithLifecycle()
    val cameraX by gameEngine.cameraX.collectAsStateWithLifecycle()
    val isGameOver by gameEngine.isGameOver.collectAsStateWithLifecycle()
    val isStageCleared by gameEngine.isStageCleared.collectAsStateWithLifecycle()
    val stageTime by gameEngine.stageTime.collectAsStateWithLifecycle()
    val earnedXp by gameEngine.earnedXpInStage.collectAsStateWithLifecycle()
    val earnedGold by gameEngine.earnedGoldInStage.collectAsStateWithLifecycle()

    var isPaused by remember { mutableStateOf(false) }
    val textMeasurer = rememberTextMeasurer()

    // 60 FPS Game Loop Driver
    LaunchedEffect(stageNumber, isPaused) {
        var lastTime = System.nanoTime()
        while (isActive && !isPaused) {
            val now = System.nanoTime()
            val deltaSeconds = ((now - lastTime) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
            lastTime = now
            gameEngine.updateFrame(deltaSeconds)
            kotlinx.coroutines.delay(16L) // ~60 fps
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F172A))
    ) {
        // 1. 2D Game World Canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            PixelRenderer.drawGameWorld(
                drawScope = this,
                stage = stage,
                cameraX = cameraX,
                player = player,
                enemies = enemies,
                platforms = platforms,
                projectiles = projectiles,
                particles = particles,
                damageNumbers = damageNumbers,
                textMeasurer = textMeasurer
            )
        }

        // 2. Top HUD Overlay
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 36.dp, start = 16.dp, end = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            // Player Stats HUD (HP Bar, Spirit, Level)
            Column(
                modifier = Modifier
                    .background(Color.Black.copy(alpha = 0.65f), RoundedCornerShape(12.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "SAMURAI LVL ${player.level}",
                    color = Color(0xFFF59E0B),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )

                // HP Bar
                val hpRatio = (player.hp / player.maxHp).coerceIn(0f, 1f)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = "Vida HP",
                        tint = Color(0xFFEF4444),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .width(140.dp)
                            .height(10.dp)
                            .background(Color.DarkGray, RoundedCornerShape(5.dp))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(hpRatio)
                                .background(Color(0xFFEF4444), RoundedCornerShape(5.dp))
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${player.hp.toInt()}/${player.maxHp.toInt()}",
                        color = Color.White,
                        fontSize = 11.sp
                    )
                }

                // Spirit / Ki Meter
                val spiritRatio = (player.spirit / player.maxSpirit).coerceIn(0f, 1f)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.FlashOn,
                        contentDescription = "Energia Espírito",
                        tint = Color(0xFF38BDF8),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .width(140.dp)
                            .height(8.dp)
                            .background(Color.DarkGray, RoundedCornerShape(4.dp))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(spiritRatio)
                                .background(Color(0xFF38BDF8), RoundedCornerShape(4.dp))
                        )
                    }
                }
            }

            // Stage Info & Pause
            Column(horizontalAlignment = Alignment.End) {
                IconButton(
                    onClick = { isPaused = true },
                    modifier = Modifier
                        .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                        .testTag("btn_pause_game")
                ) {
                    Icon(
                        imageVector = Icons.Default.Pause,
                        contentDescription = "Pausar Jogo",
                        tint = Color.White
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.Black.copy(alpha = 0.6f))
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(
                            text = "FASE ${stage.stageNumber}: ${stage.title}",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = stage.japaneseTitle,
                            color = Color(0xFFF472B6),
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }

        // 3. Virtual Touch Controls Overlay
        TouchOverlay(
            onMove = { gameEngine.handleMove(it) },
            onJump = { gameEngine.handleJump() },
            onAttack = { gameEngine.handleAttack() },
            onBlock = { gameEngine.handleBlock(it) },
            onDash = { gameEngine.handleDash() },
            onSpecialSkill = { gameEngine.handleSpecialSkill() },
            spiritRatio = player.spirit / player.maxSpirit
        )

        // 4. Pause Menu Modal
        if (isPaused) {
            AlertDialog(
                onDismissRequest = { isPaused = false },
                title = { Text("JOGO PAUSADO", fontWeight = FontWeight.Bold, color = Color(0xFFF59E0B)) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Deseja continuar a batalha do samurai?")
                        Text("Pontos De Atributo Disponíveis: ${player.attrPoints}", color = Color(0xFF38BDF8))
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { isPaused = false },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))
                    ) {
                        Text("CONTINUAR")
                    }
                },
                dismissButton = {
                    TextButton(onClick = onBackToMenu) {
                        Text("SAIR PARA O MENU", color = Color.LightGray)
                    }
                },
                containerColor = Color(0xFF1E293B)
            )
        }

        // 5. Stage Cleared Victory Modal
        if (isStageCleared) {
            AlertDialog(
                onDismissRequest = { },
                title = {
                    Text(
                        text = "VI TÓ R I A !",
                        fontWeight = FontWeight.Black,
                        fontSize = 24.sp,
                        color = Color(0xFFF59E0B)
                    )
                },
                text = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Fase ${stage.stageNumber} Concluída com Honra!",
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Default.Star, contentDescription = "Estrela", tint = Color(0xFFF59E0B))
                            Icon(Icons.Default.Star, contentDescription = "Estrela", tint = Color(0xFFF59E0B))
                            Icon(Icons.Default.Star, contentDescription = "Estrela", tint = Color(0xFFF59E0B))
                        }
                        Text("Recompensas Obtidas:", color = Color.LightGray, fontSize = 12.sp)
                        Text("+ $earnedXp XP  |  + $earnedGold Ryo (Ouro)", color = Color(0xFF38BDF8), fontWeight = FontWeight.Bold)
                        if (player.attrPoints > 0) {
                            Text("✨ Você possui ${player.attrPoints} Pontos de Atributo para distribuir!", color = Color(0xFFF472B6))
                        }
                    }
                },
                confirmButton = {
                    if (stage.stageNumber < 20) {
                        Button(
                            onClick = { onNextStage(stage.stageNumber + 1) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3B82F6))
                        ) {
                            Text("PRÓXIMA FASE")
                        }
                    } else {
                        Button(
                            onClick = onBackToMenu,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))
                        ) {
                            Text("ZEROU O JOGO!")
                        }
                    }
                },
                dismissButton = {
                    TextButton(onClick = onOpenCharacterStats) {
                        Text("Evoluir Personagem", color = Color(0xFFF59E0B))
                    }
                },
                containerColor = Color(0xFF0F172A)
            )
        }

        // 6. Game Over Defeat Modal
        if (isGameOver) {
            AlertDialog(
                onDismissRequest = { },
                title = {
                    Text(
                        text = "DERROTADO EM COMBATE",
                        fontWeight = FontWeight.Black,
                        fontSize = 20.sp,
                        color = Color(0xFFEF4444)
                    )
                },
                text = {
                    Text(
                        text = "Seu samurai caiu nesta batalha. Treine seus atributos e tente novamente!",
                        color = Color.White
                    )
                },
                confirmButton = {
                    Button(
                        onClick = { onNextStage(stage.stageNumber) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444))
                    ) {
                        Text("TENTAR NOVAMENTE")
                    }
                },
                dismissButton = {
                    TextButton(onClick = onBackToMenu) {
                        Text("MENU PRINCIPAL", color = Color.LightGray)
                    }
                },
                containerColor = Color(0xFF18181B)
            )
        }
    }
}
